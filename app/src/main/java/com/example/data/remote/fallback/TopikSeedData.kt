package com.example.data.remote.fallback

import com.example.data.local.AppLanguage
import com.example.domain.model.ExportStatus
import com.example.domain.model.LearningStatus
import com.example.domain.model.Question
import com.example.domain.model.Reading
import com.example.domain.model.ReadingWithQuestions
import com.example.domain.model.TopikLevel
import com.example.domain.model.TopikQuestionType
import com.example.domain.model.TranslationStatus
import com.example.domain.model.Vocabulary
import java.util.UUID

/**
 * Curated offline English reading data (CEFR A2 / B1 / B2).
 * Used for the built-in first-launch sample article and as an offline fallback.
 */
object TopikSeedData {

    fun createFallbackReadingWithQuestions(
        topic: String,
        level: TopikLevel,
        language: AppLanguage = AppLanguage.ENGLISH
    ): Pair<ReadingWithQuestions, List<Vocabulary>> {
        val readingId = "reading-seed-${UUID.randomUUID()}"
        val now = System.currentTimeMillis()
        val isRussian = language == AppLanguage.RUSSIAN

        val passage = """
            Most of us spend hours each day staring at phones and laptops. Instant messages and smart apps make everyday life convenient, yet they also create a quiet form of mental fatigue. Because our brains constantly react to alerts and fresh headlines, deep rest becomes harder to find.

            To push back against this overload, many people try a "digital detox." This simply means stepping away from screens for short, planned periods to give your mind room to breathe. [ 1 ] In one university study, participants who cut their daily phone use in half for a single week reported noticeably lower stress and deeper sleep. [ 2 ]

            Still, throwing away every device overnight rarely works. [ 3 ] People who quit all technology abruptly often feel anxious or disconnected from friends. Psychologists usually suggest starting with small, realistic rules [ A ] trying to achieve perfection on day one. Simple habits like leaving your phone outside the bedroom or enjoying screen-free meals are far more <u>sustainable</u>. Ultimately, a healthy digital reset is not about rejecting technology—it is about [ B ] over your own attention. [ 4 ]
        """.trimIndent()

        val reading = Reading(
            id = readingId,
            title = if (topic.isNotBlank()) "Digital Balance: $topic" else "Taking a Break from Endless Scrolling",
            topic = topic.ifBlank { "Digital Balance & Focus" },
            level = level,
            passage = passage,
            createdAt = now
        )

        val questions = listOf(
            Question(
                id = "$readingId-q1",
                readingId = readingId,
                type = TopikQuestionType.MAIN_IDEA,
                text = "What is the main idea of the passage?",
                options = listOf(
                    "New smartphone features are the best solution to mental fatigue.",
                    "Small, realistic screen habits work better than extreme digital bans.",
                    "People should stop using computers and phones completely to stay calm.",
                    "University students sleep better when they use messaging apps late at night."
                ),
                correctAnswer = 1,
                explanation = if (isRussian) {
                    "Автор подчёркивает, что небольшие реалистичные правила для экранного времени работают гораздо лучше, чем полный отказ от гаджетов."
                } else {
                    "The author argues that realistic, everyday rules around screen time are much more effective than quitting devices completely."
                },
                evidence = "Psychologists usually suggest starting with small, realistic rules..."
            ),
            Question(
                id = "$readingId-q2",
                readingId = readingId,
                type = TopikQuestionType.DETAIL_MATCH,
                text = "Which statement matches the information in the passage?",
                options = listOf(
                    "Cutting phone use in half for a week improved sleep in a university study.",
                    "Participants felt more stressed after reducing their screen time.",
                    "A digital detox requires permanently selling all personal electronics.",
                    "Constant alerts help the brain recover from long workdays."
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Во втором абзаце прямо сказано, что участники, сократившие использование телефона вдвое на неделю, отметили меньше стресса и более глубокий сон."
                } else {
                    "The second paragraph explicitly states that participants who halved phone use for a week experienced lower stress and deeper sleep."
                },
                evidence = "participants who cut their daily phone use in half for a single week reported noticeably lower stress and deeper sleep."
            ),
            Question(
                id = "$readingId-q3",
                readingId = readingId,
                type = TopikQuestionType.SENTENCE_ORDERING,
                text = "Put the following sentences in the most logical order.\n(A) As a result, many people look for practical ways to rest their minds.\n(B) Smartphones keep us constantly connected to news, messages, and alerts.\n(C) One simple approach is setting small daily limits instead of quitting screens entirely.\n(D) This nonstop stream of signals can leave the brain tired and unfocused.",
                options = listOf(
                    "(B) - (D) - (A) - (C)",
                    "(B) - (A) - (D) - (C)",
                    "(D) - (B) - (C) - (A)",
                    "(A) - (B) - (C) - (D)"
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Причина (B) приводит к следствию (D), это побуждает искать способы отдыха (A), а завершает цепочку практический пример (C)."
                } else {
                    "Cause (B) leads to effect (D), which prompts people to seek solutions (A), illustrated by a practical approach (C)."
                },
                evidence = "Smartphones keep us connected -> nonstop signals tire the brain -> seek rest -> set small limits."
            ),
            Question(
                id = "$readingId-q4",
                readingId = readingId,
                type = TopikQuestionType.SENTENCE_INSERTION,
                text = "Where is the best place to insert the following sentence?\n\"Putting your phone down an hour before bed can even help your body prepare naturally for rest.\"",
                options = listOf("1", "2", "3", "4"),
                correctAnswer = 1,
                explanation = if (isRussian) {
                    "Позиция [ 2 ] следует сразу за упоминанием исследования о более глубоком сне и дополняет его конкретным советом перед сном."
                } else {
                    "Position [ 2 ] immediately follows the research finding about deeper sleep, adding a concrete bedtime explanation."
                },
                evidence = "...reported noticeably lower stress and deeper sleep. [ 2 ]"
            ),
            Question(
                id = "$readingId-q5",
                readingId = readingId,
                type = TopikQuestionType.GRAMMAR_AND_EXPRESSION,
                text = "Choose the best phrase for [ A ] in the sentence below.\n\"Psychologists usually suggest starting with small, realistic rules [ A ] trying to achieve perfection on day one.\"",
                options = listOf(
                    "because of",
                    "instead of",
                    "in addition to",
                    "according to"
                ),
                correctAnswer = 1,
                explanation = if (isRussian) {
                    "Фраза \"instead of\" (вместо) точно противопоставляет небольшие шаги попытке достичь идеала в первый же день."
                } else {
                    "\"Instead of\" cleanly contrasts starting small with trying to be perfect immediately."
                },
                evidence = "starting with small, realistic rules [ A ] trying to achieve perfection on day one."
            ),
            Question(
                id = "$readingId-q6",
                readingId = readingId,
                type = TopikQuestionType.BLANK_INFERENCE,
                text = "Choose the best phrase for [ B ] in the final sentence.\n\"Ultimately, a healthy digital reset is not about rejecting technology—it is about [ B ] over your own attention.\"",
                options = listOf(
                    "regaining control",
                    "losing interest",
                    "hiding mistakes",
                    "giving advice"
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Контраст «не отказ от технологий, а...» прямо указывает на возвращение контроля над собственным вниманием."
                } else {
                    "The contrast \"not about rejecting technology—it is about...\" points directly to taking back control of one's focus."
                },
                evidence = "it is about [ B ] over your own attention."
            ),
            Question(
                id = "$readingId-q7",
                readingId = readingId,
                type = TopikQuestionType.MOOD_AND_ATTITUDE,
                text = "How would you best describe the author's tone?",
                options = listOf(
                    "Angry and strongly anti-technology",
                    "Balanced, practical, and encouraging",
                    "Indifferent and doubtful about sleep research",
                    "Nostalgic about life without electricity"
                ),
                correctAnswer = 1,
                explanation = if (isRussian) {
                    "Автор ценит удобство технологий и одновременно мягко предлагает сбалансированные, выполнимые привычки."
                } else {
                    "The writer values technology's convenience while warmly recommending balanced, doable habits."
                },
                evidence = "a healthy digital reset is not about rejecting technology"
            ),
            Question(
                id = "$readingId-q8",
                readingId = readingId,
                type = TopikQuestionType.WRITER_PURPOSE,
                text = "What is the author's main purpose in writing this article?",
                options = listOf(
                    "To encourage healthier, more manageable screen habits",
                    "To advertise a new sleep-tracking smartphone app",
                    "To criticize universities for studying phone usage",
                    "To argue that governments should limit Wi-Fi at night"
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Статья объясняет умственную усталость от экранов и предлагает простые, реалистичные способы перезагрузки."
                } else {
                    "The article explains mental fatigue from screens and offers simple, realistic ways to reset."
                },
                evidence = "Simple habits like leaving your phone outside the bedroom or enjoying screen-free meals..."
            ),
            Question(
                id = "$readingId-q9",
                readingId = readingId,
                type = TopikQuestionType.UNDERLINED_MEANING,
                text = "What does the underlined word \"sustainable\" mean in context?",
                options = listOf(
                    "Easy to keep doing over the long term",
                    "Expensive to buy or replace",
                    "Hard to explain to other people",
                    "Designed only for short vacations"
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "В противопоставление резкому отказу за один день, слово \"sustainable\" означает привычки, которых легко придерживаться долго."
                } else {
                    "In contrast to quitting overnight (which fails), simple habits are sustainable—meaning you can stick with them long term."
                },
                evidence = "Simple habits... are far more sustainable."
            ),
            Question(
                id = "$readingId-q10",
                readingId = readingId,
                type = TopikQuestionType.LOGICAL_REASONING,
                text = "What can be reasonably inferred from the passage?",
                options = listOf(
                    "Quitting every device suddenly can backfire emotionally.",
                    "Cutting screen time always eliminates all stress forever.",
                    "People who read notifications sleep faster than others.",
                    "Bedtime habits have no connection to attention span."
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Автор отмечает, что люди, резко отказывающиеся от технологий, часто испытывают тревогу или чувство оторванности, то есть крайности могут навредить."
                } else {
                    "The author notes that people who quit technology abruptly often feel anxious or disconnected, showing extreme bans can backfire."
                },
                evidence = "People who quit all technology abruptly often feel anxious or disconnected from friends."
            )
        )

        val vocabulary = listOf(
            Vocabulary(
                id = "vocab-seed-1",
                word = "fatigue",
                translation = if (isRussian) "усталость, переутомление" else "extreme tiredness from mental or physical effort",
                transcription = "/fəˈtiːɡ/",
                example = "Instant messages and smart apps create a quiet form of mental fatigue.",
                exampleTranslation = if (isRussian) {
                    "Мгновенные сообщения и умные приложения создают тихую умственную усталость."
                } else {
                    "Constant alerts and apps cause a subtle kind of mental tiredness."
                },
                translationStatus = TranslationStatus.Translated,
                learningStatus = LearningStatus.NotStarted,
                exportStatus = ExportStatus.NeedsExport,
                sourceReadingId = readingId,
                createdAt = now,
                updatedAt = now
            ),
            Vocabulary(
                id = "vocab-seed-2",
                word = "noticeably",
                translation = if (isRussian) "заметно, ощутимо" else "in a way that is easy to see or feel",
                transcription = "/ˈnoʊtɪsəbli/",
                example = "Participants reported noticeably lower stress and deeper sleep.",
                exampleTranslation = if (isRussian) {
                    "Участники отметили заметное снижение стресса и более глубокий сон."
                } else {
                    "Participants experienced clearly lower stress and deeper sleep."
                },
                translationStatus = TranslationStatus.Translated,
                learningStatus = LearningStatus.Learning,
                exportStatus = ExportStatus.NeedsExport,
                sourceReadingId = readingId,
                createdAt = now,
                updatedAt = now
            ),
            Vocabulary(
                id = "vocab-seed-3",
                word = "abruptly",
                translation = if (isRussian) "резко, внезапно" else "suddenly and without warning",
                transcription = "/əˈbrʌptli/",
                example = "People who quit all technology abruptly often feel anxious.",
                exampleTranslation = if (isRussian) {
                    "Люди, которые резко отказываются от всех гаджетов, часто чувствуют тревогу."
                } else {
                    "People who suddenly drop all devices often feel anxious."
                },
                translationStatus = TranslationStatus.Translated,
                learningStatus = LearningStatus.NotStarted,
                exportStatus = ExportStatus.NeedsExport,
                sourceReadingId = readingId,
                createdAt = now,
                updatedAt = now
            ),
            Vocabulary(
                id = "vocab-seed-4",
                word = "sustainable",
                translation = if (isRussian) "устойчивый, выполнимый надолго" else "able to be maintained over the long term",
                transcription = "/səˈsteɪnəbl/",
                example = "Simple daily habits are far more sustainable than strict bans.",
                exampleTranslation = if (isRussian) {
                    "Простые ежедневные привычки гораздо устойчивее, чем строгие запреты."
                } else {
                    "Easy everyday habits last much longer than strict bans."
                },
                translationStatus = TranslationStatus.Translated,
                learningStatus = LearningStatus.NotStarted,
                exportStatus = ExportStatus.NeedsExport,
                sourceReadingId = readingId,
                createdAt = now,
                updatedAt = now
            ),
            Vocabulary(
                id = "vocab-seed-5",
                word = "regain",
                translation = if (isRussian) "вернуть, восстановить" else "to get back something lost",
                transcription = "/rɪˈɡeɪn/",
                example = "A digital reset helps you regain control over your attention.",
                exampleTranslation = if (isRussian) {
                    "Цифровая перезагрузка помогает вернуть контроль над вниманием."
                } else {
                    "A digital break helps you take back control of your focus."
                },
                translationStatus = TranslationStatus.Translated,
                learningStatus = LearningStatus.Learned,
                exportStatus = ExportStatus.Exported,
                sourceReadingId = readingId,
                createdAt = now,
                updatedAt = now
            )
        )

        return Pair(ReadingWithQuestions(reading, questions), vocabulary)
    }

    const val SAMPLE_READING_ID = "sample_topik_level_4_reading"

    fun isSampleReadingId(id: String): Boolean = id == SAMPLE_READING_ID

    fun createSampleReadingWithQuestions(
        language: AppLanguage = AppLanguage.RUSSIAN,
        now: Long = System.currentTimeMillis()
    ): Pair<ReadingWithQuestions, List<Vocabulary>> {
        val readingId = SAMPLE_READING_ID
        val isRussian = language == AppLanguage.RUSSIAN

        val passage = """
            Many of us are so used to short videos and quick summaries that finishing a longer article feels surprisingly hard. Scrolling rapidly and scanning only for keywords works well when you need a fast answer, [ A ] it slowly weakens your ability to follow a writer's full line of thought.

            In response to this shift, an older habit called "slow reading" is gaining new fans. [ 1 ] Slow reading is not about finishing a book as quickly as possible. Instead, it invites you to pause after a paragraph, notice how ideas connect, and question the author's claims. [ 2 ] In a recent classroom study, students who read carefully for twenty minutes a day and jotted down short notes understood complex arguments far better than classmates who rushed through twice as many pages.

            Slow reading also turns you from a passive reader into an active thinker. When you meet an unfamiliar word, guessing its meaning from context helps your brain lock it into memory. Underlining memorable expressions and imagining an opposing point of view naturally build critical thinking. [ 3 ]

            At first, slowing down in a busy schedule can feel <u>easier said than done</u>. Still, if you give yourself just ten quiet minutes each day to savor every sentence, reading becomes much more than collecting facts—it becomes a reliable way to [ B ] your own ideas. [ 4 ]
        """.trimIndent()

        val reading = Reading(
            id = readingId,
            title = "Slow Reading in a Fast-Scrolling World",
            topic = if (isRussian) "Медленное чтение и фокус · B1" else "Slow Reading & Deep Focus · B1",
            level = TopikLevel.LEVEL_4,
            passage = passage,
            createdAt = now
        )

        val questions = listOf(
            Question(
                id = "$readingId-q1",
                readingId = readingId,
                type = TopikQuestionType.MAIN_IDEA,
                text = "What is the central idea of the passage?",
                options = listOf(
                    "Short video summaries are the fastest way to build critical thinking.",
                    "Reading slowly and actively strengthens comprehension and independent thought.",
                    "Students should finish as many pages as possible every evening.",
                    "Checking a dictionary for every word is better than using context."
                ),
                correctAnswer = 1,
                explanation = if (isRussian) {
                    "Автор подчёркивает, что вдумчивое, неспешное чтение развивает понимание логики текста и самостоятельное мышление сильнее, чем быстрое пролистывание."
                } else {
                    "The writer argues that pausing to read slowly and actively builds stronger comprehension and critical thinking than skimming quickly."
                },
                evidence = "students who read carefully for twenty minutes a day and jotted down short notes understood complex arguments far better..."
            ),
            Question(
                id = "$readingId-q2",
                readingId = readingId,
                type = TopikQuestionType.DETAIL_MATCH,
                text = "According to the passage, which statement is true?",
                options = listOf(
                    "Fast keyword scanning improves your ability to follow long arguments.",
                    "Slow reading focuses on finishing a set number of pages every hour.",
                    "Students who read carefully and took notes grasped complex ideas better.",
                    "Thinking of opposing opinions makes a text harder to remember."
                ),
                correctAnswer = 2,
                explanation = if (isRussian) {
                    "Во втором абзаце прямо сказано, что студенты, которые читали внимательно по 20 минут и делали краткие заметки, понимали сложные аргументы заметно лучше."
                } else {
                    "Paragraph 2 explicitly states that students who read carefully for 20 minutes and took short notes understood complex arguments better."
                },
                evidence = "students who read carefully for twenty minutes a day and jotted down short notes understood complex arguments far better than classmates who rushed through twice as many pages."
            ),
            Question(
                id = "$readingId-q3",
                readingId = readingId,
                type = TopikQuestionType.SENTENCE_ORDERING,
                text = "Arrange the following sentences into the most natural order.\n(A) In contrast, slow reading encourages you to examine how ideas connect.\n(B) Today, short clips and summaries make long articles feel exhausting.\n(C) As a result, many readers skim quickly and miss the bigger picture.\n(D) Spending even ten focused minutes a day can rebuild deeper attention.",
                options = listOf(
                    "(B) - (C) - (A) - (D)",
                    "(B) - (A) - (C) - (D)",
                    "(C) - (B) - (D) - (A)",
                    "(A) - (C) - (B) - (D)"
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Логика текста: проблема (B) → её следствие (C) → контрастная альтернатива (A) → простой вывод и совет (D)."
                } else {
                    "Problem (B) leads to result (C), contrasted with the alternative approach (A), followed by a practical takeaway (D)."
                },
                evidence = "short clips make long reading hard -> readers skim and miss context -> slow reading examines connections -> ten minutes rebuilds focus."
            ),
            Question(
                id = "$readingId-q4",
                readingId = readingId,
                type = TopikQuestionType.SENTENCE_INSERTION,
                text = "Where does the following sentence fit best?\n\"It puts depth of understanding ahead of raw reading speed.\"",
                options = listOf("1", "2", "3", "4"),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Местоимение \"It\" указывает на \"slow reading\" в конце предыдущего предложения, а следующее предложение уточняет эту мысль."
                } else {
                    "\"It\" refers directly to \"slow reading\" in the preceding sentence, introducing the definition that follows."
                },
                evidence = "...an older habit called \"slow reading\" is gaining new fans. [ 1 ] Slow reading is not about finishing a book as quickly as possible."
            ),
            Question(
                id = "$readingId-q5",
                readingId = readingId,
                type = TopikQuestionType.GRAMMAR_AND_EXPRESSION,
                text = "Choose the best connector for [ A ] in the sentence below.\n\"Scrolling rapidly and scanning only for keywords works well when you need a fast answer, [ A ] it slowly weakens your ability to follow a writer's full line of thought.\"",
                options = listOf(
                    "because",
                    "but",
                    "therefore",
                    "unless"
                ),
                correctAnswer = 1,
                explanation = if (isRussian) {
                    "Здесь противопоставляются польза быстрого поиска (\"works well\") и его минус (\"weakens your ability\"), поэтому нужен союз \"but\"."
                } else {
                    "The sentence contrasts an upside (\"works well\") with a downside (\"weakens your ability\"), requiring \"but\"."
                },
                evidence = "works well when you need a fast answer, [ A ] it slowly weakens your ability"
            ),
            Question(
                id = "$readingId-q6",
                readingId = readingId,
                type = TopikQuestionType.BLANK_INFERENCE,
                text = "Choose the best word for [ B ] in the final sentence.\n\"...reading becomes much more than collecting facts—it becomes a reliable way to [ B ] your own ideas.\"",
                options = listOf(
                    "sharpen",
                    "forget",
                    "ignore",
                    "borrow"
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Глагол \"sharpen\" (оттачивать, развивать) лучше всего подходит к идее статьи о том, что медленное чтение тренирует собственное мышление."
                } else {
                    "\"Sharpen\" fits the passage's theme of training and strengthening your own thinking skills."
                },
                evidence = "it becomes a reliable way to [ B ] your own ideas."
            ),
            Question(
                id = "$readingId-q7",
                readingId = readingId,
                type = TopikQuestionType.MOOD_AND_ATTITUDE,
                text = "What is the author's attitude toward slow reading?",
                options = listOf(
                    "Warm, realistic, and encouraging",
                    "Dismissive of all modern classrooms",
                    "Anxious and deeply pessimistic",
                    "Neutral and skeptical about its benefits"
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Автор признаёт, что начать в плотном графике непросто, но мягко и убедительно советует уделять хотя бы 10 минут в день."
                } else {
                    "The author admits slowing down feels challenging at first, yet warmly encourages readers to try just ten minutes a day."
                },
                evidence = "At first, slowing down in a busy schedule can feel easier said than done. Still, if you give yourself just ten quiet minutes..."
            ),
            Question(
                id = "$readingId-q8",
                readingId = readingId,
                type = TopikQuestionType.WRITER_PURPOSE,
                text = "Why did the author most likely write this passage?",
                options = listOf(
                    "To introduce slow reading and encourage more thoughtful daily habits",
                    "To promote a paid online speed-reading course",
                    "To warn readers against taking notes while studying",
                    "To compare different genres of modern fiction"
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Весь текст объясняет суть медленного чтения, его пользу и простые приёмы (догадка по контексту, подчёркивания, заметки)."
                } else {
                    "The article explains what slow reading is, shares research supporting it, and gives simple habits to try."
                },
                evidence = "Underlining memorable expressions and imagining an opposing point of view naturally build critical thinking."
            ),
            Question(
                id = "$readingId-q9",
                readingId = readingId,
                type = TopikQuestionType.UNDERLINED_MEANING,
                text = "What does the underlined idiom \"easier said than done\" mean?",
                options = listOf(
                    "Simple to talk about, but harder to actually put into practice",
                    "Much faster to speak aloud than to write on paper",
                    "Too boring to explain to anyone else",
                    "Impossible to finish even with help"
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Идиома \"easier said than done\" означает «легче сказать, чем сделать» — на словах просто, а на деле требует усилий."
                } else {
                    "\"Easier said than done\" describes something that sounds simple in theory but takes effort to do in real life."
                },
                evidence = "At first, slowing down in a busy schedule can feel easier said than done."
            ),
            Question(
                id = "$readingId-q10",
                readingId = readingId,
                type = TopikQuestionType.LOGICAL_REASONING,
                text = "What can be inferred from the third paragraph?",
                options = listOf(
                    "Actively engaging with a text helps you remember words and think critically.",
                    "Unfamiliar words should always be skipped to protect reading speed.",
                    "Underlining phrases prevents readers from forming personal opinions.",
                    "Reading twice as many pages guarantees better test results."
                ),
                correctAnswer = 0,
                explanation = if (isRussian) {
                    "Из третьего абзаца следует, что активные действия (догадка по контексту, подчёркивание выражений и разбор контраргументов) укрепляют память и критическое мышление."
                } else {
                    "Paragraph 3 connects active habits—guessing from context, underlining, and weighing opposing views—with stronger memory and critical thinking."
                },
                evidence = "guessing its meaning from context helps your brain lock it into memory. Underlining memorable expressions... build critical thinking."
            )
        )

        val vocabulary = listOf(
            Vocabulary(
                id = "sample-vocab-1",
                word = "weaken",
                translation = if (isRussian) "ослаблять" else "to make less strong",
                transcription = "/ˈwiːkən/",
                example = "Scrolling only for keywords slowly weakens your ability to follow long ideas.",
                exampleTranslation = if (isRussian) {
                    "Пролистывание только ради ключевых слов постепенно ослабляет умение следить за длинной мыслью."
                } else {
                    "Scanning only for keywords gradually makes deep comprehension weaker."
                },
                translationStatus = TranslationStatus.Translated,
                learningStatus = LearningStatus.NotStarted,
                exportStatus = ExportStatus.NeedsExport,
                sourceReadingId = readingId,
                createdAt = now,
                updatedAt = now
            ),
            Vocabulary(
                id = "sample-vocab-2",
                word = "jot down",
                translation = if (isRussian) "быстро записать, набросать заметку" else "to write down quickly",
                transcription = "/ˌdʒɑːt ˈdaʊn/",
                example = "Students who jotted down short notes understood the article far better.",
                exampleTranslation = if (isRussian) {
                    "Студенты, которые делали короткие заметки, понимали статью гораздо лучше."
                } else {
                    "Students who took quick notes grasped the article much more clearly."
                },
                translationStatus = TranslationStatus.Translated,
                learningStatus = LearningStatus.NotStarted,
                exportStatus = ExportStatus.NeedsExport,
                sourceReadingId = readingId,
                createdAt = now,
                updatedAt = now
            ),
            Vocabulary(
                id = "sample-vocab-3",
                word = "opposing",
                translation = if (isRussian) "противоположный" else "completely different or opposite",
                transcription = "/əˈpoʊzɪŋ/",
                example = "Imagining an opposing point of view naturally builds critical thinking.",
                exampleTranslation = if (isRussian) {
                    "Размышление о противоположной точке зрения естественно развивает критическое мышление."
                } else {
                    "Considering the opposite perspective helps develop critical thinking."
                },
                translationStatus = TranslationStatus.Translated,
                learningStatus = LearningStatus.NotStarted,
                exportStatus = ExportStatus.NeedsExport,
                sourceReadingId = readingId,
                createdAt = now,
                updatedAt = now
            ),
            Vocabulary(
                id = "sample-vocab-4",
                word = "savor",
                translation = if (isRussian) "смаковать, вдумчиво наслаждаться" else "to enjoy slowly and fully",
                transcription = "/ˈseɪvər/",
                example = "Give yourself ten quiet minutes each day to savor every sentence.",
                exampleTranslation = if (isRussian) {
                    "Уделяйте себе десять спокойных минут в день, чтобы вдумчиво прочувствовать каждое предложение."
                } else {
                    "Take ten calm minutes daily to appreciate each sentence slowly."
                },
                translationStatus = TranslationStatus.Translated,
                learningStatus = LearningStatus.NotStarted,
                exportStatus = ExportStatus.NeedsExport,
                sourceReadingId = readingId,
                createdAt = now,
                updatedAt = now
            ),
            Vocabulary(
                id = "sample-vocab-5",
                word = "reliable",
                translation = if (isRussian) "надёжный, проверенный" else "consistently good and dependable",
                transcription = "/rɪˈlaɪəbl/",
                example = "Slow reading becomes a reliable way to sharpen your own ideas.",
                exampleTranslation = if (isRussian) {
                    "Медленное чтение становится надёжным способом отточить собственные идеи."
                } else {
                    "Slow reading turns into a dependable habit for improving your thinking."
                },
                translationStatus = TranslationStatus.Translated,
                learningStatus = LearningStatus.NotStarted,
                exportStatus = ExportStatus.NeedsExport,
                sourceReadingId = readingId,
                createdAt = now,
                updatedAt = now
            )
        )

        return Pair(ReadingWithQuestions(reading, questions), vocabulary)
    }
}
