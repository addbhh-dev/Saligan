package com.example.domain.analysis

import com.example.data.content.BuiltInDeepResearchData
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedSourceEntity
import com.example.data.local.QuestionAttemptLogEntity
import com.example.data.local.SavedPdfEntity
import com.example.domain.importer.CustomContentCodec
import com.example.domain.model.BleptComponent
import com.example.domain.model.CuratedSource
import com.example.domain.model.HighYieldTipItem
import com.example.domain.model.MistakeReason
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichQuickCheck
import com.example.domain.model.RichSectionType
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic

data class IntegratedUserSourceMatch(
    val sourceId: Long,
    val title: String,
    val fileName: String,
    val sourceType: String,
    val componentLabel: String,
    val pageCount: Int,
    val relevanceScore: Int,
    val matchingExcerpts: List<String>
)

data class IntegratedPdfMatch(
    val pdfId: Long,
    val title: String,
    val sourceUrl: String,
    val fileName: String,
    val pageCount: Int,
    val relevanceScore: Int
)

data class IntegratedCustomModuleMatch(
    val lessonId: String,
    val title: String,
    val summary: String,
    val componentName: String,
    val questionCount: Int,
    val relevanceScore: Int
)

data class QuestionBankAnalytics(
    val totalCount: Int = 0,
    val hotsCount: Int = 0,
    val decisionRules: List<String> = emptyList()
)

data class MistakeRadarItem(
    val questionId: String,
    val stemSnippet: String,
    val mistakeReason: String,
    val rememberRule: String
)

data class IntegratedTopicResources(
    val curatedSources: List<CuratedSource> = emptyList(),
    val userSourceMatches: List<IntegratedUserSourceMatch> = emptyList(),
    val savedPdfMatches: List<IntegratedPdfMatch> = emptyList(),
    val relatedModules: List<IntegratedCustomModuleMatch> = emptyList(),
    val questionAnalytics: QuestionBankAnalytics = QuestionBankAnalytics(),
    val mistakeRadar: List<MistakeRadarItem> = emptyList(),
    val totalMatchedResourceCount: Int = 0
)

/**
 * Unifies Saligan's non-mutating built-in Deep Research, curated primary references,
 * user-imported files/notes, saved offline PDFs, custom modules, question rationales,
 * and logged mistake reflections for any Learning Mode topic.
 */
object LearningResourceIntegrator {

    private val stopWords = setOf(
        "the", "and", "for", "with", "that", "this", "from", "into", "under", "over",
        "philippine", "philippines", "social", "studies", "education", "general",
        "professional", "part", "unit", "module", "topic", "lesson", "study", "about",
        "their", "there", "these", "those", "which", "where", "when", "what", "how",
        "between", "within", "through", "across", "during", "after", "before", "more",
        "most", "some", "such", "only", "both", "each", "other", "than", "then",
        "have", "has", "had", "will", "would", "could", "should", "must", "can",
        "are", "was", "were", "been", "being", "also", "not", "but", "its"
    )

    private val tokenSplitRegex = Regex("[^\\p{L}\\p{N}]+")
    private val whitespaceRegex = Regex("\\s+")
    private val correctRationaleLineRegex = Regex("^\\s*\\[[A-Za-z]\\s*-\\s*Correct]\\s*", RegexOption.IGNORE_CASE)
    private val anyBracketPrefixRegex = Regex("^\\s*\\[[A-Za-z](?:\\s*-\\s*[^\\]]+)?]\\s*")

    fun resolveEnrichedTopic(
        topicId: String,
        catalogTopic: SyllabusTopic?,
        importedPreview: SyllabusTopic?
    ): SyllabusTopic? {
        if (catalogTopic != null) {
            return ensureAnalyticalRichContent(BuiltInDeepResearchData.enrichTopic(catalogTopic))
        }
        if (topicId == "dom_ss_a") {
            return BuiltInDeepResearchData.trendsAndIssuesTopic()
        }
        if (importedPreview != null) {
            return ensureAnalyticalRichContent(BuiltInDeepResearchData.enrichTopic(importedPreview))
        }
        return null
    }

    /**
     * Guarantees even custom/imported modules without explicit 4-stage richContent
     * present a logical DEFINE -> EXPLAIN -> DISCUSS -> SYNTHESIZE reading flow.
     */
    fun ensureAnalyticalRichContent(topic: SyllabusTopic): SyllabusTopic {
        val existingRich = topic.richContent
        if (existingRich != null && existingRich.sections.size >= 4 && existingRich.sections.sumOf { it.paragraphs.sumOf { p -> p.length } } > 500) {
            return topic
        }

        val noteSections = topic.studyNotes.sections
        val existingStages = existingRich?.sections?.associateBy { it.type }.orEmpty()

        val defineSection = existingStages[RichSectionType.DEFINE] ?: RichLessonSection(
            type = RichSectionType.DEFINE,
            heading = noteSections.getOrNull(0)?.heading ?: "Comprehensive Conceptual Foundations & Scope",
            paragraphs = buildList {
                if (topic.studyNotes.overview.isNotBlank()) {
                    add("Foundational Overview: ${topic.studyNotes.overview}")
                } else {
                    add("In-Depth Contextual Framing: ${topic.summary} represents a pivotal domain within Philippine professional education and Licensure Examination for Professional Teachers (BLEPT) competencies. Mastery requires rigorous understanding of both theoretical antecedents and practical statutory mandates.")
                }
                add("Conceptual Boundaries: Establishing precise definitions prevents common misinterpretations in situational board items. Every principle within ${topic.title} operates under strict normative, pedagogical, and legislative frameworks designed to uphold educational quality and ethical standards.")
                noteSections.getOrNull(0)?.bulletPoints?.forEach { add("• $it") }
            },
            example = topic.keyTerms.firstOrNull()?.let { "${it.term}: ${it.definition}" } ?: "Core Tenet: Applied mastery of ${topic.title} requires analyzing root causes rather than rote memorization."
        )

        val explainSection = existingStages[RichSectionType.EXPLAIN] ?: RichLessonSection(
            type = RichSectionType.EXPLAIN,
            heading = noteSections.getOrNull(1)?.heading ?: "Causal Mechanisms & Theoretical Dynamics",
            paragraphs = buildList {
                add("Causal Chain & Operational Logic: The underlying mechanisms governing ${topic.title} dictate how educational policies, cognitive structures, or historical events translate into classroom and institutional realities. Understanding the 'why' behind each principle is essential for resolving complex, multi-variable board questions.")
                add("Theoretical Interaction: By examining how sub-components interact under varying conditions, examinees can isolate the primary variable driving specific outcomes, bypassing deceptive distractors designed to test superficial knowledge.")
                noteSections.getOrNull(1)?.bulletPoints?.takeIf { it.isNotEmpty() }?.forEach { add("• $it") }
                    ?: topic.keyTerms.take(3).forEach { add("${it.term} — Operational Mechanism: ${it.definition}") }
            },
            quickCheck = topic.keyTerms.firstOrNull()?.let { kt ->
                RichQuickCheck(
                    question = "How does ${kt.term} drive the core mechanism in ${topic.title}?",
                    answer = kt.definition
                )
            }
        )

        val discussSection = existingStages[RichSectionType.DISCUSS] ?: RichLessonSection(
            type = RichSectionType.DISCUSS,
            heading = noteSections.getOrNull(2)?.heading ?: "Analytical Distinctions & Applied Pedagogical Cases",
            paragraphs = buildList {
                add("Applied Case Analysis: In real-world educational environments and high-stakes BLEPT situations, examinees frequently encounter competing paradigms. Differentiating between surface-level compliance and deep pedagogical intent is critical.")
                add("Comparative Contrasts: Careful examination of contrasting principles within ${topic.title} ensures clarity when evaluating ambiguous stem conditions. Focus on institutional jurisdiction, learner-centered vs teacher-centered orientations, and statutory compliance hierarchies.")
                noteSections.drop(2).flatMap { sec ->
                    if (sec.bulletPoints.isEmpty()) listOf(sec.heading) else sec.bulletPoints
                }.forEach { add("• $it") }
            }
        )

        val synthesizeSection = existingStages[RichSectionType.SYNTHESIZE] ?: RichLessonSection(
            type = RichSectionType.SYNTHESIZE,
            heading = "Board Exam Analytical Synthesis & Decision Heuristics",
            paragraphs = buildList {
                add("BLEPT Item Deconstruction Strategy: Board items evaluating ${topic.title} typically test application over recall. First, identify the governing statutory or pedagogical principle. Second, eliminate choices that violate professional ethics, learner welfare, or legal jurisdiction.")
                add("High-Yield Board Decision Rules: Always prioritize student-centered holistic development, adherence to constitutional mandates (e.g., Article XIV), and research-backed instructional scaffolding when answering situational stems.")
                topic.boardTips.forEach { add("• $it") }
            }
        )

        val mergedSections = listOf(defineSection, explainSection, discussSection, synthesizeSection)
        val mergedRich = RichLessonContent(
            topicId = existingRich?.topicId?.ifBlank { topic.id } ?: topic.id,
            objectives = existingRich?.objectives?.takeIf { it.isNotEmpty() }
                ?: listOf(
                    "Master the comprehensive theoretical and statutory foundations of ${topic.title}.",
                    "Analyze causal mechanisms and operational dynamics in educational settings.",
                    "Evaluate complex BLEPT situational stems using robust decision heuristics."
                ),
            hook = existingRich?.hook?.ifBlank { topic.summary } ?: topic.summary,
            sections = mergedSections,
            myths = existingRich?.myths.orEmpty(),
            traps = existingRich?.traps.orEmpty(),
            keyPoints = existingRich?.keyPoints?.takeIf { it.isNotEmpty() }
                ?: (topic.boardTips + listOf("Master conceptual mechanics over memorization for ${topic.title}.")),
            upgradesTopicId = existingRich?.upgradesTopicId.orEmpty(),
            learningOutcome = existingRich?.learningOutcome?.ifBlank { "Comprehensive mastery of ${topic.title} for LET/BLEPT excellence." }
                ?: "Comprehensive mastery of ${topic.title} for LET/BLEPT excellence.",
            part = existingRich?.part.orEmpty(),
            commonlyConfused = existingRich?.commonlyConfused.orEmpty(),
            highYieldTips = existingRich?.highYieldTips?.takeIf { it.isNotEmpty() }
                ?: topic.boardTips.map { HighYieldTipItem(topicId = topic.id, text = it) },
            flashcards = existingRich?.flashcards.orEmpty(),
            mnemonic = existingRich?.mnemonic.orEmpty(),
            unitKeyFacts = existingRich?.unitKeyFacts,
            sources = existingRich?.sources.orEmpty(),
            verifyFlags = existingRich?.verifyFlags.orEmpty()
        )
        return topic.copy(richContent = mergedRich)
    }

    fun integrateResources(
        topic: SyllabusTopic,
        domain: SyllabusDomain?,
        allCuratedSources: List<CuratedSource>,
        importedSources: List<ImportedSourceEntity>,
        savedPdfs: List<SavedPdfEntity>,
        importedLessons: List<ImportedLessonEntity>,
        sourceFolderResolver: (ImportedSourceEntity) -> BleptComponent,
        pdfFolderResolver: (SavedPdfEntity) -> BleptComponent,
        topicQuestions: List<Question>,
        mistakeLogs: List<QuestionAttemptLogEntity>
    ): IntegratedTopicResources {
        val keywords = buildTopicKeywords(topic, domain)

        val curated = rankCuratedSources(
            topic = topic,
            domain = domain,
            keywords = keywords,
            allSources = allCuratedSources
        )

        val userSources = rankImportedSources(
            domain = domain,
            keywords = keywords,
            importedSources = importedSources,
            folderResolver = sourceFolderResolver
        )

        val pdfs = rankSavedPdfs(
            domain = domain,
            keywords = keywords,
            savedPdfs = savedPdfs,
            folderResolver = pdfFolderResolver
        )

        val relatedModules = rankRelatedModules(
            topic = topic,
            keywords = keywords,
            importedLessons = importedLessons,
            questionCountsByTopic = SaliganContentCatalog.allQuestions.groupingBy { it.topicId }.eachCount()
        )

        val questionAnalytics = analyzeTopicQuestions(topicQuestions)
        val mistakeRadar = buildMistakeRadar(
            topic = topic,
            topicQuestions = topicQuestions,
            mistakeLogs = mistakeLogs
        )

        val totalCount = curated.size + userSources.size + pdfs.size + relatedModules.size
        return IntegratedTopicResources(
            curatedSources = curated,
            userSourceMatches = userSources,
            savedPdfMatches = pdfs,
            relatedModules = relatedModules,
            questionAnalytics = questionAnalytics,
            mistakeRadar = mistakeRadar,
            totalMatchedResourceCount = totalCount
        )
    }

    internal fun buildTopicKeywords(
        topic: SyllabusTopic,
        domain: SyllabusDomain?
    ): Set<String> {
        val rawPool = buildList {
            add(topic.title)
            add(topic.summary)
            domain?.title?.let { add(it) }
            domain?.shortTitle?.let { add(it) }
            topic.keyTerms.forEach { kt ->
                add(kt.term)
                add(kt.definition)
            }
            topic.boardTips.forEach { add(it) }
            topic.richContent?.objectives?.forEach { add(it) }
        }
        return rawPool
            .flatMap { text ->
                text.lowercase()
                    .split(tokenSplitRegex)
                    .filter { token -> token.length >= 4 && token !in stopWords }
            }
            .toSet()
    }

    private fun rankCuratedSources(
        topic: SyllabusTopic,
        domain: SyllabusDomain?,
        keywords: Set<String>,
        allSources: List<CuratedSource>
    ): List<CuratedSource> {
        return allSources
            .map { src ->
                val directDomainBonus = if (src.domainId == topic.domainId) 50 else 0
                val componentBonus = if (
                    domain != null &&
                    SaliganContentCatalog.findDomain(src.domainId)?.component == domain.component
                ) 8 else 0
                val haystack = "${src.title} ${src.authorOrAgency} ${src.summary} ${src.letFocusPoints.joinToString(" ")}".lowercase()
                val keywordHits = keywords.count { kw -> kw in haystack }
                src to (directDomainBonus + componentBonus + keywordHits * 4)
            }
            .filter { (_, score) -> score >= 16 }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(5)
    }

    private fun rankImportedSources(
        domain: SyllabusDomain?,
        keywords: Set<String>,
        importedSources: List<ImportedSourceEntity>,
        folderResolver: (ImportedSourceEntity) -> BleptComponent
    ): List<IntegratedUserSourceMatch> {
        val targetComponent = domain?.component
        return importedSources
            .mapNotNull { src ->
                val folderComp = folderResolver(src)
                val sameComponent = targetComponent == null || folderComp == targetComponent
                val titleTokens = src.title.lowercase().split(tokenSplitRegex).filter { it.length >= 4 }.toSet()
                val textLower = src.extractedText.lowercase()
                val titleHits = keywords.count { kw -> kw in titleTokens || kw in src.title.lowercase() }
                val textHits = if (textLower.isBlank()) 0 else keywords.count { kw -> kw in textLower }
                val score = (if (sameComponent) 12 else 0) + titleHits * 8 + textHits.coerceAtMost(10) * 3

                // Require either strong keyword alignment or same-component with usable extracted text/title
                if (score < 12 || (titleHits == 0 && textHits == 0 && !sameComponent)) {
                    return@mapNotNull null
                }
                if (titleHits == 0 && textHits == 0 && src.extractedText.isBlank()) {
                    return@mapNotNull null
                }

                val excerpts = extractRelevantExcerpts(src.extractedText, keywords, maxExcerpts = 2)
                IntegratedUserSourceMatch(
                    sourceId = src.id,
                    title = src.title,
                    fileName = src.fileName,
                    sourceType = src.sourceType,
                    componentLabel = folderComp.shortTitle,
                    pageCount = src.pageCount,
                    relevanceScore = score,
                    matchingExcerpts = excerpts
                )
            }
            .sortedByDescending { it.relevanceScore }
            .take(5)
    }

    private fun rankSavedPdfs(
        domain: SyllabusDomain?,
        keywords: Set<String>,
        savedPdfs: List<SavedPdfEntity>,
        folderResolver: (SavedPdfEntity) -> BleptComponent
    ): List<IntegratedPdfMatch> {
        val targetComponent = domain?.component
        return savedPdfs
            .mapNotNull { pdf ->
                val folderComp = folderResolver(pdf)
                val sameComponent = targetComponent == null || folderComp == targetComponent
                val haystack = "${pdf.title} ${pdf.sourceUrl}".lowercase()
                val hits = keywords.count { kw -> kw in haystack }
                val score = (if (sameComponent) 10 else 0) + hits * 8
                if (score < 10 || (hits == 0 && !sameComponent)) return@mapNotNull null
                IntegratedPdfMatch(
                    pdfId = pdf.id,
                    title = pdf.title,
                    sourceUrl = pdf.sourceUrl,
                    fileName = pdf.fileName,
                    pageCount = pdf.pageCount,
                    relevanceScore = score
                )
            }
            .sortedByDescending { it.relevanceScore }
            .take(4)
    }

    private fun rankRelatedModules(
        topic: SyllabusTopic,
        keywords: Set<String>,
        importedLessons: List<ImportedLessonEntity>,
        questionCountsByTopic: Map<String, Int>
    ): List<IntegratedCustomModuleMatch> {
        return importedLessons
            .filter { entity ->
                entity.id != topic.id &&
                    entity.topicId != topic.id &&
                    CustomContentCodec.lessonReviewStatus(entity) != com.example.domain.model.ReviewStatus.REJECTED
            }
            .mapNotNull { entity ->
                val domainMatch = entity.domainId == topic.domainId
                val haystack = "${entity.title} ${entity.summary} ${entity.tosTopic} ${entity.overview}".lowercase()
                val hits = keywords.count { kw -> kw in haystack }
                val score = (if (domainMatch) 20 else 0) + hits * 5
                if (score < 15) return@mapNotNull null
                val linkedTopicKey = entity.topicId.ifBlank { entity.id }
                val qCount = (questionCountsByTopic[entity.id] ?: 0) +
                    if (linkedTopicKey != entity.id) (questionCountsByTopic[linkedTopicKey] ?: 0) else 0
                IntegratedCustomModuleMatch(
                    lessonId = entity.id,
                    title = entity.title,
                    summary = entity.summary.ifBlank { entity.overview.take(140) },
                    componentName = entity.componentName,
                    questionCount = qCount,
                    relevanceScore = score
                )
            }
            .sortedByDescending { it.relevanceScore }
            .take(4)
    }

    internal fun extractRelevantExcerpts(
        extractedText: String,
        keywords: Set<String>,
        maxExcerpts: Int = 2
    ): List<String> {
        val cleanText = extractedText.trim()
        if (cleanText.isEmpty()) return emptyList()

        // Split into readable segments (paragraphs or sentence pairs)
        val rawSegments = cleanText
            .split(Regex("(?:\\r?\\n){2,}|(?<=[.!?])\\s+(?=[A-Z0-9])"))
            .map { it.replace(whitespaceRegex, " ").trim() }
            .filter { it.length >= 35 }

        if (rawSegments.isEmpty()) {
            return listOf(cleanText.replace(whitespaceRegex, " ").take(240))
        }

        val scored = rawSegments.mapIndexed { idx, seg ->
            val lower = seg.lowercase()
            val hits = keywords.count { kw -> kw in lower }
            Triple(idx, hits, seg)
        }

        val bestMatches = scored
            .filter { it.second > 0 }
            .sortedWith(compareByDescending<Triple<Int, Int, String>> { it.second }.thenBy { it.first })
            .take(maxExcerpts)
            .map { trimExcerpt(it.third, 240) }

        if (bestMatches.isNotEmpty()) return bestMatches
        return listOf(trimExcerpt(rawSegments.first(), 240))
    }

    private fun trimExcerpt(text: String, maxLen: Int): String {
        if (text.length <= maxLen) return text
        val cut = text.lastIndexOf(' ', maxLen).takeIf { it > maxLen / 2 } ?: maxLen
        return text.substring(0, cut).trimEnd() + "…"
    }

    internal fun analyzeTopicQuestions(questions: List<Question>): QuestionBankAnalytics {
        if (questions.isEmpty()) return QuestionBankAnalytics()
        val hotsCount = questions.count { q ->
            q.cognitiveLevel.isApplyOrHigher ||
                q.difficulty == QuestionDifficulty.BOARD_CHALLENGE ||
                q.difficulty == QuestionDifficulty.INTERMEDIATE
        }

        val rules = questions.mapNotNull { q ->
            val lines = q.rationale.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val bestLine = lines.firstOrNull { correctRationaleLineRegex.containsMatchIn(it) }
                ?: lines.firstOrNull()
                ?: return@mapNotNull null
            val cleaned = bestLine
                .replace(correctRationaleLineRegex, "")
                .replace(anyBracketPrefixRegex, "")
                .trim()
            cleaned.takeIf { it.length >= 24 }
        }
            .distinctBy { it.lowercase() }
            .take(5)

        return QuestionBankAnalytics(
            totalCount = questions.size,
            hotsCount = hotsCount,
            decisionRules = rules
        )
    }

    private fun buildMistakeRadar(
        topic: SyllabusTopic,
        topicQuestions: List<Question>,
        mistakeLogs: List<QuestionAttemptLogEntity>
    ): List<MistakeRadarItem> {
        val questionMap = topicQuestions.associateBy { it.id }
        return mistakeLogs
            .filter { log ->
                !log.isCorrect && (
                    log.topicId == topic.id ||
                        (log.topicId.isBlank() && log.domainId == topic.domainId)
                    )
            }
            .sortedByDescending { it.answeredAt }
            .distinctBy { it.questionId }
            .take(4)
            .mapNotNull { log ->
                val q = questionMap[log.questionId] ?: SaliganContentCatalog.findQuestion(log.questionId)
                    ?: return@mapNotNull null
                val reasonLabel = MistakeReason.fromRaw(log.mistakeReason)?.label
                    ?: "Needs review"
                val rememberRule = log.rememberRule.trim().ifBlank {
                    q.rationale.lines()
                        .firstOrNull { correctRationaleLineRegex.containsMatchIn(it) }
                        ?.replace(correctRationaleLineRegex, "")
                        ?.trim()
                        .orEmpty()
                        .ifBlank { q.rationale.take(180) }
                }
                MistakeRadarItem(
                    questionId = log.questionId,
                    stemSnippet = trimExcerpt(q.stem, 110),
                    mistakeReason = reasonLabel,
                    rememberRule = rememberRule
                )
            }
    }
}
