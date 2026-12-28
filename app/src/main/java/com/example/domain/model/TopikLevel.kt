package com.example.domain.model

/**
 * Supported CEFR proficiency levels for English reading passages.
 * Enum names are preserved for database and migration compatibility.
 */
enum class TopikLevel(val displayName: String, val topikTier: String) {
    LEVEL_3("A2", "CEFR A2 - Elementary"),
    LEVEL_4("B1", "CEFR B1 - Intermediate"),
    LEVEL_5_6("B2", "CEFR B2 - Upper-Intermediate");

    companion object {
        fun fromDisplayName(value: String): TopikLevel {
            val trimmed = value.trim()
            val normalized = trimmed.replace('-', '–')
            return when {
                normalized.equals("A2", ignoreCase = true) ||
                    normalized.equals("3급", ignoreCase = true) ||
                    trimmed.equals(LEVEL_3.name, ignoreCase = true) -> LEVEL_3
                normalized.equals("B1", ignoreCase = true) ||
                    normalized.equals("4급", ignoreCase = true) ||
                    trimmed.equals(LEVEL_4.name, ignoreCase = true) -> LEVEL_4
                normalized.equals("B2", ignoreCase = true) ||
                    normalized.equals("5–6급", ignoreCase = true) ||
                    trimmed.equals(LEVEL_5_6.name, ignoreCase = true) -> LEVEL_5_6
                else -> entries.firstOrNull {
                    it.displayName.equals(normalized, ignoreCase = true) ||
                        it.name.equals(trimmed, ignoreCase = true)
                } ?: LEVEL_3
            }
        }
    }
}
