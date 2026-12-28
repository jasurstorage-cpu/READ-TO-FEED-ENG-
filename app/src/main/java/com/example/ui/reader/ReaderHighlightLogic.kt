package com.example.ui.reader

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextLayoutResult

@Immutable
internal data class TextSelection(
    val paragraphIndex: Int,
    val start: Int,
    val end: Int,
    val text: String,
    val contextSentence: String
) {
    val range: IntRange get() = start..end
}

@Stable
internal class ReaderSelectionState {
    var activeSelection by mutableStateOf<TextSelection?>(null)
        private set

    var pinnedHighlights by mutableStateOf<Map<Int, List<IntRange>>>(emptyMap())
        private set

    fun selectRange(
        paragraphIndex: Int,
        start: Int,
        end: Int,
        paragraph: String
    ) {
        val normalized = normalizeCharRange(paragraph, start, end)
        if (normalized == null) {
            clearSelection()
            return
        }
        val current = activeSelection
        if (current != null &&
            current.paragraphIndex == paragraphIndex &&
            current.start == normalized.first &&
            current.end == normalized.last
        ) {
            return
        }
        val fragment = paragraph.substring(normalized.first, normalized.last + 1)
        activeSelection = TextSelection(
            paragraphIndex = paragraphIndex,
            start = normalized.first,
            end = normalized.last,
            text = fragment,
            contextSentence = extractContainingSentence(paragraph, normalized.first, normalized.last)
        )
    }

    fun clearSelection() {
        if (activeSelection != null) {
            activeSelection = null
        }
    }

    fun isSelectionHighlighted(selection: TextSelection): Boolean {
        val ranges = pinnedHighlights[selection.paragraphIndex] ?: return false
        return isRangeFullyHighlighted(ranges, selection.start, selection.end)
    }

    fun toggleHighlight(selection: TextSelection) {
        val currentRanges = pinnedHighlights[selection.paragraphIndex].orEmpty()
        val target = selection.start..selection.end
        val updated = if (isRangeFullyHighlighted(currentRanges, selection.start, selection.end)) {
            subtractHighlightRange(currentRanges, target)
        } else {
            mergeHighlightRange(currentRanges, target)
        }
        pinnedHighlights = if (updated.isEmpty()) {
            pinnedHighlights - selection.paragraphIndex
        } else {
            pinnedHighlights + (selection.paragraphIndex to updated)
        }
        activeSelection = null
    }

    companion object {
        val Saver: Saver<ReaderSelectionState, Any> = listSaver(
            save = { state ->
                val active = state.activeSelection
                val flatPinned = ArrayList<Int>(state.pinnedHighlights.values.sumOf { it.size } * 3)
                state.pinnedHighlights.forEach { (paragraphIdx, ranges) ->
                    ranges.forEach { range ->
                        flatPinned.add(paragraphIdx)
                        flatPinned.add(range.first)
                        flatPinned.add(range.last)
                    }
                }
                listOf(
                    active != null,
                    active?.paragraphIndex ?: 0,
                    active?.start ?: 0,
                    active?.end ?: 0,
                    active?.text.orEmpty(),
                    active?.contextSentence.orEmpty(),
                    flatPinned
                )
            },
            restore = { saved ->
                val state = ReaderSelectionState()
                val hasActive = saved[0] as Boolean
                if (hasActive) {
                    state.activeSelection = TextSelection(
                        paragraphIndex = saved[1] as Int,
                        start = saved[2] as Int,
                        end = saved[3] as Int,
                        text = saved[4] as String,
                        contextSentence = saved[5] as String
                    )
                }
                @Suppress("UNCHECKED_CAST")
                val flatPinned = saved[6] as List<Int>
                val restoredMap = linkedMapOf<Int, List<IntRange>>()
                var i = 0
                while (i + 2 < flatPinned.size) {
                    val pIdx = flatPinned[i]
                    val start = flatPinned[i + 1]
                    val end = flatPinned[i + 2]
                    restoredMap[pIdx] = mergeHighlightRange(restoredMap[pIdx].orEmpty(), start..end)
                    i += 3
                }
                state.pinnedHighlights = restoredMap
                state
            }
        )
    }
}

internal fun resolveCharIndexAtPosition(
    layout: TextLayoutResult,
    text: String,
    position: Offset,
    allowWhitespace: Boolean = false,
    edgeSlopPx: Float = 12f
): Int? {
    if (text.isEmpty()) return null
    if (position.y < -edgeSlopPx || position.y > layout.size.height + edgeSlopPx) return null

    val clampedY = position.y.coerceIn(0f, (layout.size.height - 1).coerceAtLeast(0).toFloat())
    val line = layout.getLineForVerticalPosition(clampedY)
    val lineTop = layout.getLineTop(line)
    val lineBottom = layout.getLineBottom(line)
    if (position.y < lineTop - edgeSlopPx || position.y > lineBottom + edgeSlopPx) return null

    val lineStart = layout.getLineStart(line)
    val lineEndExclusive = layout.getLineEnd(line, visibleEnd = false).coerceAtMost(text.length)
    if (lineStart >= lineEndExclusive) return null

    val lineLeft = layout.getLineLeft(line)
    val lineRight = layout.getLineRight(line)
    if (position.x < lineLeft - edgeSlopPx || position.x > lineRight + edgeSlopPx) return null

    val approx = layout.getOffsetForPosition(
        Offset(position.x.coerceIn(lineLeft, lineRight), clampedY)
    ).coerceIn(lineStart, lineEndExclusive - 1)

    var matchedIndex: Int? = null
    for (delta in -1..1) {
        val candidate = approx + delta
        if (candidate in lineStart until lineEndExclusive) {
            val box = layout.getBoundingBox(candidate)
            if (box.width > 0f && position.x >= box.left && position.x <= box.right) {
                matchedIndex = candidate
                break
            }
        }
    }
    if (matchedIndex == null) {
        for (candidate in lineStart until lineEndExclusive) {
            val box = layout.getBoundingBox(candidate)
            if (box.width > 0f && position.x >= box.left && position.x <= box.right) {
                matchedIndex = candidate
                break
            }
        }
    }

    val resolved = matchedIndex ?: approx
    if (!allowWhitespace && text[resolved].isWhitespace()) {
        return null
    }
    return resolved
}

internal fun resolveDragFocusIndex(
    layout: TextLayoutResult,
    text: String,
    position: Offset
): Int? {
    if (text.isEmpty()) return null
    val clampedY = position.y.coerceIn(0f, (layout.size.height - 1).coerceAtLeast(0).toFloat())
    val line = layout.getLineForVerticalPosition(clampedY)
    val lineStart = layout.getLineStart(line)
    val lineEndExclusive = layout.getLineEnd(line, visibleEnd = false).coerceAtMost(text.length)
    if (lineStart >= lineEndExclusive) return null

    val lineLeft = layout.getLineLeft(line)
    val lineRight = layout.getLineRight(line)
    val clampedX = position.x.coerceIn(lineLeft, lineRight)
    val approx = layout.getOffsetForPosition(Offset(clampedX, clampedY))
        .coerceIn(lineStart, lineEndExclusive - 1)

    for (delta in -1..1) {
        val candidate = approx + delta
        if (candidate in lineStart until lineEndExclusive) {
            val box = layout.getBoundingBox(candidate)
            if (box.width > 0f && clampedX >= box.left && clampedX <= box.right) {
                return candidate
            }
        }
    }
    for (candidate in lineStart until lineEndExclusive) {
        val box = layout.getBoundingBox(candidate)
        if (box.width > 0f && clampedX >= box.left && clampedX <= box.right) {
            return candidate
        }
    }
    return approx
}

private val OUTER_TRIM_PUNCTUATION = setOf(
    '"', '“', '”', '(', ')', '[', ']', ',', '.', ';', ':', '!', '?',
    '\'', '’', '‘', '-', '–', '—'
)

private val COMMON_ABBREVIATIONS = setOf(
    "mr", "mrs", "ms", "dr", "prof", "st", "jr", "sr", "vs", "etc",
    "e.g", "i.e", "u.s", "u.k", "a.m", "p.m", "fig", "vol"
)

private fun isWordConnector(ch: Char): Boolean = ch == '\'' || ch == '’' || ch == '-'

private fun isWordCharAt(text: String, index: Int): Boolean {
    if (index !in text.indices) return false
    val ch = text[index]
    if (ch.isLetterOrDigit()) return true
    if (isWordConnector(ch)) {
        val left = index > 0 && text[index - 1].isLetterOrDigit()
        val right = index < text.lastIndex && text[index + 1].isLetterOrDigit()
        return left && right
    }
    return false
}

private fun isTrimmableBoundaryChar(ch: Char): Boolean =
    ch.isWhitespace() || ch in OUTER_TRIM_PUNCTUATION

private fun isSentenceBoundaryDot(text: String, dotIndex: Int): Boolean {
    if (dotIndex !in text.indices || text[dotIndex] != '.') return false
    // Skip decimal numbers like 3.5
    if (dotIndex > 0 && text[dotIndex - 1].isDigit() &&
        dotIndex + 1 < text.length && text[dotIndex + 1].isDigit()
    ) {
        return false
    }
    // Extract token ending at dotIndex to check abbreviations (e.g., Mr., Dr., e.g., i.e., U.S.)
    var tokenStart = dotIndex
    while (tokenStart > 0 && (text[tokenStart - 1].isLetter() || text[tokenStart - 1] == '.')) {
        tokenStart--
    }
    val rawToken = text.substring(tokenStart, dotIndex).lowercase(java.util.Locale.ROOT)
    if (rawToken in COMMON_ABBREVIATIONS) return false
    // Single uppercase initial (e.g., "J. Smith")
    if (rawToken.length == 1 && text[tokenStart].isUpperCase()) {
        val after = dotIndex + 1
        if (after < text.length && text[after].isWhitespace()) return false
    }
    // Dotted abbreviation like "e.g." or "U.S." where the next char is not end/whitespace
    val after = dotIndex + 1
    if (after < text.length && !text[after].isWhitespace() &&
        text[after] !in setOf('"', '”', '’', '\'', ')', ']')
    ) {
        return false
    }
    return true
}

private fun isSentenceTerminator(text: String, index: Int): Boolean {
    if (index !in text.indices) return false
    return when (text[index]) {
        '\n', '!', '?' -> true
        '.' -> isSentenceBoundaryDot(text, index)
        else -> false
    }
}

internal fun extractContainingSentence(
    paragraph: String,
    selectionStart: Int,
    selectionEnd: Int
): String {
    if (paragraph.isBlank()) return ""
    val safeStart = minOf(selectionStart, selectionEnd).coerceIn(0, paragraph.lastIndex)
    val safeEnd = maxOf(selectionStart, selectionEnd).coerceIn(0, paragraph.lastIndex)

    var sentenceStart = 0
    for (i in (safeStart - 1) downTo 0) {
        if (isSentenceTerminator(paragraph, i)) {
            sentenceStart = i + 1
            break
        }
    }
    // Skip leading closing quotes/whitespace left after the previous terminator
    while (sentenceStart < safeStart &&
        (paragraph[sentenceStart].isWhitespace() || paragraph[sentenceStart] in setOf('"', '”', '’', '\'', ')', ']'))
    ) {
        sentenceStart++
    }

    var sentenceEndExclusive = paragraph.length
    for (i in safeEnd until paragraph.length) {
        if (isSentenceTerminator(paragraph, i)) {
            sentenceEndExclusive = if (paragraph[i] == '\n') i else i + 1
            break
        }
    }
    // Keep trailing closing quotes/parens attached to the sentence
    while (sentenceEndExclusive < paragraph.length &&
        paragraph[sentenceEndExclusive] in setOf('"', '”', '’', '\'', ')', ']')
    ) {
        sentenceEndExclusive++
    }

    val extracted = paragraph.substring(sentenceStart, sentenceEndExclusive).trim()
    return extracted.ifEmpty { paragraph.trim() }
}

internal fun expandToWord(text: String, index: Int): IntRange? {
    if (text.isEmpty() || index !in text.indices) return null
    if (!isWordCharAt(text, index)) {
        return expandToCodePoint(text, index)
    }
    var start = index
    var end = index
    while (start > 0 && isWordCharAt(text, start - 1)) {
        start--
    }
    while (end < text.lastIndex && isWordCharAt(text, end + 1)) {
        end++
    }
    if (Character.isLowSurrogate(text[start]) && start > 0) {
        start--
    }
    if (Character.isHighSurrogate(text[end]) && end < text.lastIndex) {
        end++
    }
    return start..end
}

internal fun expandToCodePoint(text: String, index: Int): IntRange? {
    if (text.isEmpty() || index !in text.indices) return null
    var start = index
    var end = index
    if (Character.isLowSurrogate(text[start]) && start > 0) {
        start--
    }
    if (Character.isHighSurrogate(text[end]) && end < text.lastIndex) {
        end++
    }
    return start..end
}

internal fun normalizeCharRange(text: String, rawStart: Int, rawEnd: Int): IntRange? {
    if (text.isEmpty()) return null
    var start = minOf(rawStart, rawEnd).coerceIn(0, text.lastIndex)
    var end = maxOf(rawStart, rawEnd).coerceIn(0, text.lastIndex)

    while (start < end && isTrimmableBoundaryChar(text[start])) start++
    while (end > start && isTrimmableBoundaryChar(text[end])) end--
    if (isTrimmableBoundaryChar(text[start])) return null

    if (Character.isLowSurrogate(text[start]) && start > 0) {
        start--
    }
    if (Character.isHighSurrogate(text[end]) && end < text.lastIndex) {
        end++
    }
    return start..end
}

internal fun isRangeFullyHighlighted(
    ranges: List<IntRange>,
    start: Int,
    end: Int
): Boolean {
    if (ranges.isEmpty() || start > end) return false
    var cursor = start
    for (range in ranges) {
        if (range.last < cursor) continue
        if (range.first > cursor) return false
        cursor = range.last + 1
        if (cursor > end) return true
    }
    return cursor > end
}

internal fun mergeHighlightRange(
    existing: List<IntRange>,
    newRange: IntRange
): List<IntRange> {
    if (newRange.first > newRange.last) return existing
    if (existing.isEmpty()) return listOf(newRange)

    val result = ArrayList<IntRange>(existing.size + 1)
    var mergedStart = newRange.first
    var mergedEnd = newRange.last
    var inserted = false

    for (range in existing) {
        when {
            range.last.toLong() + 1L < mergedStart.toLong() -> result.add(range)
            range.first.toLong() - 1L > mergedEnd.toLong() -> {
                if (!inserted) {
                    result.add(mergedStart..mergedEnd)
                    inserted = true
                }
                result.add(range)
            }
            else -> {
                mergedStart = minOf(mergedStart, range.first)
                mergedEnd = maxOf(mergedEnd, range.last)
            }
        }
    }
    if (!inserted) {
        result.add(mergedStart..mergedEnd)
    }
    return result
}

internal fun subtractHighlightRange(
    existing: List<IntRange>,
    removeRange: IntRange
): List<IntRange> {
    if (existing.isEmpty() || removeRange.first > removeRange.last) return existing

    val result = ArrayList<IntRange>(existing.size + 1)
    for (range in existing) {
        if (range.last < removeRange.first || range.first > removeRange.last) {
            result.add(range)
        } else {
            if (range.first < removeRange.first) {
                result.add(range.first until removeRange.first)
            }
            if (range.last > removeRange.last) {
                result.add((removeRange.last + 1)..range.last)
            }
        }
    }
    return result
}
