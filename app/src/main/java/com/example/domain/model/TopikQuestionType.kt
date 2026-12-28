package com.example.domain.model

/**
 * Strictly typed 10 canonical TOPIK reading question categories.
 */
enum class TopikQuestionType(
    val categoryNameRu: String,
    val categoryNameKo: String,
    val description: String
) {
    /** 1. Определение главной мысли / эвристика */
    MAIN_IDEA(
        categoryNameRu = "Определение главной мысли",
        categoryNameKo = "Main Idea",
        description = "Выбор предложения, наиболее точно выражающего основную идею текста."
    ),

    /** 2. Поиск конкретной информации и проверка соответствия */
    DETAIL_MATCH(
        categoryNameRu = "Поиск информации",
        categoryNameKo = "Detail Check",
        description = "Проверка фактов и совпадений содержания текста с вариантами ответа."
    ),

    /** 3. Порядок следования предложений */
    SENTENCE_ORDERING(
        categoryNameRu = "Порядок предложений",
        categoryNameKo = "Sentence Order",
        description = "Расстановка предложений (A, B, C, D) в логической последовательности."
    ),

    /** 4. Вставка предложения в текст */
    SENTENCE_INSERTION(
        categoryNameRu = "Вставка предложения",
        categoryNameKo = "Sentence Insertion",
        description = "Определение правильного места (1, 2, 3, 4) для вставки заданного предложения."
    ),

    /** 5. Грамматика и фразеологизмы */
    GRAMMAR_AND_EXPRESSION(
        categoryNameRu = "Грамматика и выражения",
        categoryNameKo = "Grammar & Idiom",
        description = "Проверка грамматических конструкций, идиом и пословиц в контексте."
    ),

    /** 6. Контекстное заполнение пропусков */
    BLANK_INFERENCE(
        categoryNameRu = "Заполнение пропусков",
        categoryNameKo = "Blank Inference",
        description = "Подбор подходящего слова, словосочетания или фразы в пропуск ( ... )."
    ),

    /** 7. Настроение, эмоции и отношение автора */
    MOOD_AND_ATTITUDE(
        categoryNameRu = "Настроение и отношение",
        categoryNameKo = "Tone & Attitude",
        description = "Определение тональности текста, переживаний или позиции автора."
    ),

    /** 8. Цель и замысел автора */
    WRITER_PURPOSE(
        categoryNameRu = "Цель написания",
        categoryNameKo = "Purpose & Intent",
        description = "Определение причины написания текста (информирование, критика, призыв к действию)."
    ),

    /** 9. Смысл подчеркнутого фрагмента */
    UNDERLINED_MEANING(
        categoryNameRu = "Смысл фрагмента",
        categoryNameKo = "Underlined Meaning",
        description = "Интерпретация переносного или глубинного смысла выделенной фразы."
    ),

    /** 10. Логический вывод и умозаключение */
    LOGICAL_REASONING(
        categoryNameRu = "Логический вывод",
        categoryNameKo = "Logical Conclusion",
        description = "Эвристический вывод на основе скрытых предпосылок и аргументации текста."
    );

    companion object {
        fun fromString(value: String): TopikQuestionType {
            val normalized = value.trim().uppercase()
            return entries.firstOrNull { 
                it.name.equals(normalized, ignoreCase = true) ||
                it.categoryNameRu.equals(value.trim(), ignoreCase = true) ||
                it.categoryNameKo.contains(value.trim(), ignoreCase = true)
            } ?: MAIN_IDEA
        }
    }
}
