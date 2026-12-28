package com.example.ui.review

import com.example.domain.flashcards.FlashcardNormalizer

/**
 * Returns [candidateWord] when persisting Agent 2's canonical base form will not duplicate
 * another vocabulary entry already saved for the same reading; otherwise keeps [originalWord].
 *
 * Updates [occupiedWords] in place so batch updates cannot collapse two distinct entries
 * onto the same canonical word.
 */
internal fun resolveNonDuplicateWord(
    originalWord: String,
    candidateWord: String,
    occupiedWords: MutableSet<String>
): String {
    val cleanOriginal = originalWord.trim()
    val cleanCandidate = candidateWord.trim()
    val normalizedOriginal = FlashcardNormalizer.normalize(cleanOriginal)
    val normalizedCandidate = FlashcardNormalizer.normalize(cleanCandidate)
    if (normalizedCandidate.isEmpty() || normalizedCandidate == normalizedOriginal) {
        return cleanOriginal
    }
    if (occupiedWords.any { FlashcardNormalizer.normalize(it) == normalizedCandidate }) {
        return cleanOriginal
    }
    occupiedWords.removeAll { FlashcardNormalizer.normalize(it) == normalizedOriginal }
    occupiedWords.add(cleanCandidate)
    return cleanCandidate
}
