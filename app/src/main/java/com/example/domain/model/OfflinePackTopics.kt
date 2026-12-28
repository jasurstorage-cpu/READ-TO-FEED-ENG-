package com.example.domain.model

/**
 * Curated, distinct English topic pools (CEFR A2 / B1 / B2) for Offline Pack batch generation.
 */
object OfflinePackTopics {

    private val level3Topics = listOf(
        "Why coffee became the world's favorite morning ritual",
        "A rainy afternoon inside a neighborhood bookshop",
        "How street food connects people in different cities",
        "Simple habits for sleeping better without expensive gadgets",
        "The surprising history of the bicycle",
        "Why dogs understand more human words than we think",
        "A small seaside town that loves cycling",
        "How playlists change the way we exercise",
        "Learning to cook one dish from scratch",
        "The quiet joy of keeping a paper notebook",
        "How public parks make busy cities feel calmer",
        "Weekend hiking tips for first-time beginners"
    )

    private val level4Topics = listOf(
        "Slow reading in a world of short videos",
        "Why daydreaming can make your brain more creative",
        "The psychology of procrastination and the five-minute rule",
        "How modern cities are turning rooftops into green gardens",
        "What esports athletes and chess players have in common",
        "The science behind why we remember song lyrics for years",
        "How remote work is reshaping small cafes and libraries",
        "Why getting bored occasionally is good for your focus",
        "Inside the world of amateur astronomy in your backyard",
        "How tiny design choices change everyday decisions",
        "The surprising teamwork inside a busy restaurant kitchen",
        "How people in different cultures celebrate starting a new year"
    )

    private val level56Topics = listOf(
        "Why our brains struggle to tell urgent news from important news",
        "The hidden physics of how athletes break long-standing records",
        "How recommendation algorithms quietly shape modern taste",
        "Can walkable neighborhoods actually make strangers friendlier?",
        "The paradox of choice: why endless options leave us less satisfied",
        "How citizen scientists are helping track wildlife migrations",
        "The comeback of analog hobbies in a hyper-digital era",
        "What deep-sea exploration reveals about life in extreme places",
        "Why bilingual speakers often switch personalities with languages",
        "The subtle art of writing emails people actually want to read",
        "How sports analytics changed basketball, soccer, and baseball",
        "Memory myths: why eyewitnesses can feel certain and still be wrong"
    )

    fun poolFor(level: TopikLevel): List<String> = when (level) {
        TopikLevel.LEVEL_3 -> level3Topics
        TopikLevel.LEVEL_4 -> level4Topics
        TopikLevel.LEVEL_5_6 -> level56Topics
    }

    /**
     * Selects [count] distinct English topics for [level].
     * If [userTopic] is non-blank, it occupies the first slot and the remaining slots avoid duplicates.
     * Any topics present in [recentTopics] are deprioritized so repeated packs feel fresh.
     */
    fun selectTopics(
        level: TopikLevel,
        count: Int,
        userTopic: String,
        recentTopics: Set<String> = emptySet(),
        shuffle: Boolean = true
    ): List<String> {
        val safeCount = count.coerceAtLeast(1)
        val result = ArrayList<String>(safeCount)
        val used = LinkedHashSet<String>()

        val trimmedUser = userTopic.trim()
        if (trimmedUser.isNotEmpty()) {
            result.add(trimmedUser)
            used.add(trimmedUser)
        }

        val normalizedRecent = recentTopics.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val basePool = poolFor(level)
        val fresh = basePool.filter { it !in normalizedRecent }.let { if (shuffle) it.shuffled() else it }
        val older = basePool.filter { it in normalizedRecent }.let { if (shuffle) it.shuffled() else it }
        val orderedPool = fresh + older

        for (candidate in orderedPool) {
            if (result.size >= safeCount) break
            if (used.add(candidate)) {
                result.add(candidate)
            }
        }

        var fallbackIndex = 1
        while (result.size < safeCount) {
            val fallback = "${basePool.first()} ($fallbackIndex)"
            fallbackIndex++
            if (used.add(fallback)) {
                result.add(fallback)
            }
        }

        return result
    }
}
