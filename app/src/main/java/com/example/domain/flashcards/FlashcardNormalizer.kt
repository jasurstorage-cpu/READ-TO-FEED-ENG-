package com.example.domain.flashcards

import java.text.Normalizer
import java.util.Locale

/**
 * Normalizes English and mixed headwords for duplicate prevention in the `flashcards` table.
 * - Applies NFC Unicode normalization and lowercases with [Locale.ROOT].
 * - Strips trailing parenthetical notes when non-empty content remains.
 * - Preserves internal apostrophes (`don't`, `it's`) and hyphens (`well-known`).
 * - Strips surrounding punctuation and collapses internal whitespace.
 */
object FlashcardNormalizer {
    private val TRAILING_PARENTHETICAL_REGEX = Regex("(?:\\s*[\\(（][^\\)）]*[\\)）])+\\s*$")
    private val MULTI_WHITESPACE_REGEX = Regex("\\s+")

    fun normalize(raw: String): String {
        val nfc = Normalizer.normalize(raw, Normalizer.Form.NFC).trim()
        if (nfc.isEmpty()) return ""

        val withoutTrailingParens = nfc.replace(TRAILING_PARENTHETICAL_REGEX, "").trim()
        val base = if (withoutTrailingParens.isNotEmpty()) withoutTrailingParens else nfc
        val standardized = buildString(base.length) {
            for (ch in base.lowercase(Locale.ROOT)) {
                when (ch) {
                    '\u2018', '\u2019', '\u02BC', '\u2032' -> append('\'')
                    '\u2010', '\u2011', '\u2012', '\u2013', '\u2014' -> append('-')
                    else -> append(ch)
                }
            }
        }.trim()

        if (standardized.isEmpty()) return ""

        // Preserve leading grammar-ending marker (`~` or `-`) when unpaired with a trailing marker
        val firstChar = standardized.first()
        val grammarPrefix = if ((firstChar == '~' || firstChar == '-') && standardized.last() != firstChar) {
            firstChar
        } else {
            null
        }

        // Collapse whitespace and keep word chars plus internal apostrophes and hyphens
        val collapsed = standardized.replace(MULTI_WHITESPACE_REGEX, " ")
        val filtered = buildString(collapsed.length) {
            for (i in collapsed.indices) {
                val ch = collapsed[i]
                when {
                    isWordChar(ch) -> append(ch)
                    ch == ' ' -> append(' ')
                    ch == '\'' || ch == '-' -> {
                        val prevIsWord = i > 0 && isWordChar(collapsed[i - 1])
                        val nextIsWord = i + 1 < collapsed.length && isWordChar(collapsed[i + 1])
                        if (prevIsWord && nextIsWord) {
                            append(ch)
                        }
                    }
                }
            }
        }.replace(MULTI_WHITESPACE_REGEX, " ").trim()

        if (filtered.isEmpty()) return ""
        return if (grammarPrefix != null && !filtered.startsWith(grammarPrefix)) {
            "$grammarPrefix$filtered"
        } else {
            filtered
        }
    }

    fun normalizeExampleSentence(raw: String): String {
        return Normalizer.normalize(raw, Normalizer.Form.NFC)
            .trim()
            .replace(MULTI_WHITESPACE_REGEX, " ")
            .lowercase(Locale.ROOT)
    }

    private fun isWordChar(ch: Char): Boolean {
        return ch.isLetterOrDigit() || isHangulSyllableOrJamo(ch)
    }

    private fun isHangulSyllableOrJamo(ch: Char): Boolean {
        val code = ch.code
        return code in 0xAC00..0xD7A3 || // Hangul Syllables
            code in 0x1100..0x11FF ||    // Hangul Jamo
            code in 0x3130..0x318F       // Hangul Compatibility Jamo
    }
}
