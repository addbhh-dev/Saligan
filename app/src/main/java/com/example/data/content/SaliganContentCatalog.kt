package com.example.data.content

import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.SaliganContentImporter
import com.example.domain.model.BleptComponent
import com.example.domain.model.CuratedSource
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.domain.model.StudyNoteContent
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic

data class TosSubjectArea(
    val id: String,
    val component: BleptComponent,
    val code: String,
    val title: String,
    val subtitle: String,
    val domainId: String,
    val topicId: String?
)

object SaliganContentCatalog {
    // 3 General Education + 5 Professional Education + 8 Social Studies Specialization = 16 TOS domains
    val builtInGenEdDomains: List<SyllabusDomain> = GenEdProfEdData.genEdDomains
    val builtInProfEdDomains: List<SyllabusDomain> = GenEdProfEdData.profEdDomains
    val builtInDomains: List<SyllabusDomain> =
        SyllabusDataDomains1To3.domains + SyllabusDataDomains4To7.domains

    val builtInAllBleptDomains: List<SyllabusDomain> =
        builtInGenEdDomains + builtInProfEdDomains + builtInDomains

    val builtInTopics: List<SyllabusTopic> = builtInAllBleptDomains.flatMap { it.topics }

    val builtInQuestions: List<Question> =
        QuestionBankPart1.questions +
            QuestionBankPart2.questions +
            QuestionBankPart3.questions +
            GenEdProfEdData.questions +
            PpstDrillPackData.questions +
            ConstiLawDrillPackData.questions

    val allSources: List<CuratedSource> = CuratedSourcesData.sources

    private val builtInDomainIds: Set<String> = builtInAllBleptDomains.map { it.id }.toSet()
    private val builtInTopicDomainMap: Map<String, String> = builtInTopics.associate { it.id to it.domainId }
    private val legacyDomainAlias: Map<String, String> = mapOf(
        "dom_gen_ed" to "dom_ge_a",
        "gen_ed" to "dom_ge_a",
        "general_education" to "dom_ge_a",
        "general education" to "dom_ge_a",
        "ge" to "dom_ge_a",
        "dom_prof_ed" to "dom_pe_a",
        "prof_ed" to "dom_pe_a",
        "professional_education" to "dom_pe_a",
        "professional education" to "dom_pe_a",
        "prof ed" to "dom_pe_a",
        "pe" to "dom_pe_a",
        "ped" to "dom_pe_a",
        "dom_ppst" to "dom_pe_a",
        "ppst" to "dom_pe_a",
        "dom_social_studies" to "dom_ss_f",
        "social_studies" to "dom_ss_f",
        "social studies" to "dom_ss_f",
        "social science" to "dom_ss_f",
        "ss" to "dom_ss_f",
        "dom_foundations" to "dom_ss_g",
        "dom_ph_history" to "dom_ge_b",
        "dom_world_asian" to "dom_ss_d",
        "dom_world_history" to "dom_ss_d",
        "dom_geography" to "dom_ss_b",
        "dom_economics" to "dom_ss_c",
        "dom_culture_society" to "dom_ss_e",
        "dom_culture" to "dom_ss_e",
        "dom_politics_gov" to "dom_ss_f",
        "dom_constitution" to "dom_ss_f",
        "consti" to "dom_ss_f",
        "constitution" to "dom_ss_f",
        "consti_law" to "dom_ss_f",
        "law" to "dom_ss_f",
        "jurisprudence" to "dom_ss_f",
        "dom_philosophy" to "dom_ss_e"
    )

    @Volatile
    private var mergedDomains: List<SyllabusDomain> = builtInDomains

    @Volatile
    private var mergedAllBleptDomains: List<SyllabusDomain> = builtInAllBleptDomains

    @Volatile
    private var mergedTopics: List<SyllabusTopic> = builtInTopics

    @Volatile
    private var mergedQuestions: List<Question> = builtInQuestions

    @Volatile
    private var cachedTosSubjectAreas: List<TosSubjectArea> = computeTosSubjectAreas(
        allBlept = builtInAllBleptDomains,
        questions = builtInQuestions
    )

    @Volatile
    private var cachedImportedApprovedQuestions: List<Question> = emptyList()

    @Volatile
    private var cachedImportedPendingQuestionCount: Int = 0

    val domains: List<SyllabusDomain>
        get() = mergedDomains

    val allBleptDomains: List<SyllabusDomain>
        get() = mergedAllBleptDomains

    val allTopics: List<SyllabusTopic>
        get() = mergedTopics

    val allQuestions: List<Question>
        get() = mergedQuestions

    val tosSubjectAreas: List<TosSubjectArea>
        get() = cachedTosSubjectAreas

    val importedApprovedQuestions: List<Question>
        get() = cachedImportedApprovedQuestions

    val importedPendingQuestionCount: Int
        get() = cachedImportedPendingQuestionCount

    fun resolveDomainId(rawDomainId: String, topicId: String = ""): String {
        val cleanTopic = topicId.trim()
        if (cleanTopic.isNotEmpty()) {
            builtInTopicDomainMap[cleanTopic]?.let { return it }
        }
        val cleanDomain = rawDomainId.trim()
        if (cleanDomain in builtInDomainIds) return cleanDomain
        legacyDomainAlias[cleanDomain.lowercase()]?.let { return it }

        // Comprehensive domain mapping based on semantic keywords & prefixes
        val domainLower = cleanDomain.lowercase()
        val norm = "$cleanDomain $cleanTopic".lowercase()
        return when {
            // General Education domains
            "purposive" in norm || "comm" in norm || "filipino" in norm || "math" in norm ||
                "science" in norm || "sts" in norm || "intellectual" in norm || "english" in norm ||
                domainLower.startsWith("ge_") || domainLower.startsWith("dom_ge") -> "dom_ge_a"
            "reading" in norm || "history" in norm || "contemporary" in norm || "art" in norm ||
                "ethics" in norm || "kasaysayan" in norm -> "dom_ge_b"
            "rizal" in norm || "self" in norm -> "dom_ge_c"

            // Professional Education domains
            "child" in norm || "adolesc" in norm || "learner" in norm || "facilitat" in norm ||
                "development" in norm -> "dom_pe_b"
            "assess" in norm || "evaluat" in norm || "measurement" in norm || "tos" in norm ||
                "rubric" in norm -> "dom_pe_c"
            "tech" in norm || "ict" in norm || "media" in norm || "educational technology" in norm -> "dom_pe_d"
            "curric" in norm || "syllabus" in norm || "special topic" in norm -> "dom_pe_e"
            "teach" in norm || "prof" in norm || "ped" in norm || "ppst" in norm ||
                "legal" in norm || "ra 7836" in norm || "ra 4670" in norm || "code of ethics" in norm ||
                "culture" in norm || "community" in norm || "leadership" in norm ||
                domainLower.startsWith("pe_") || domainLower.startsWith("dom_pe") -> "dom_pe_a"

            // Social Studies domains
            "trend" in norm || "issue" in norm -> "dom_ss_a"
            "geog" in norm || "environ" in norm || "map" in norm -> "dom_ss_b"
            "econ" in norm || "macro" in norm || "micro" in norm || "finance" in norm -> "dom_ss_c"
            "asia" in norm || "world history" in norm || "oriental" in norm -> "dom_ss_d"
            "cultur" in norm || "anthrop" in norm || "socio" in norm -> "dom_ss_e"
            "politi" in norm || "gov" in norm || "consti" in norm || "law" in norm ||
                "bill of rights" in norm || "state" in norm || "jurisp" in norm || "treaty" in norm -> "dom_ss_f"
            "found" in norm || "philosophy" in norm -> "dom_ss_g"
            "research" in norm || "material" in norm -> "dom_ss_h"

            // Component-level fallbacks
            "gen" in norm -> "dom_ge_a"
            "prof" in norm || "ped" in norm || "pe" in norm -> "dom_pe_a"
            else -> "dom_ss_f"
        }
    }

    fun isSupplementaryTopic(topicId: String): Boolean {
        val topic = findTopic(topicId)
        return topic?.isSupplementary == true || topicId == "top_ge_lit"
    }

    @Synchronized
    fun clearCustomContent() {
        updateCustomContent(emptyList(), emptyList())
    }

    @Synchronized
    fun updateCustomContent(
        importedLessons: List<ImportedLessonEntity>,
        importedQuestions: List<ImportedQuestionEntity>
    ) {
        if (importedLessons.isEmpty() && importedQuestions.isEmpty()) {
            mergedDomains = builtInDomains
            mergedAllBleptDomains = builtInAllBleptDomains
            mergedTopics = builtInTopics
            mergedQuestions = builtInQuestions
            cachedTosSubjectAreas = computeTosSubjectAreas(builtInAllBleptDomains, builtInQuestions)
            cachedImportedApprovedQuestions = emptyList()
            cachedImportedPendingQuestionCount = 0
            return
        }

        val customTopics = importedLessons
            .filter { CustomContentCodec.lessonReviewStatus(it) == ReviewStatus.APPROVED }
            .map { entity ->
                val effectiveTopicId = entity.topicId.trim().ifBlank { entity.id }
                val resolvedDomainId = resolveDomainId(entity.domainId, effectiveTopicId)
                val rich = CustomContentCodec.deserializeRichContent(entity.richContentJson)?.let { r ->
                    if (r.topicId.isBlank()) r.copy(topicId = effectiveTopicId) else r
                }
                SyllabusTopic(
                    id = entity.id,
                    domainId = resolvedDomainId,
                    code = entity.code,
                    title = entity.title,
                    summary = entity.summary,
                    estimatedMinutes = entity.estimatedMinutes,
                    studyNotes = StudyNoteContent(
                        overview = entity.overview,
                        sections = SaliganContentImporter.deserializeSections(entity.sectionsJson)
                    ),
                    keyTerms = SaliganContentImporter.deserializeKeyTerms(entity.keyTermsJson),
                    boardTips = SaliganContentImporter.deserializeStringList(entity.boardTipsJson),
                    richContent = rich
                )
            }
        val customTopicById = customTopics.associateBy { it.id }
        val builtInTopicIdSet = builtInTopics.map { it.id }.toSet()
        val entityTopicIdById = importedLessons.associate { it.id to it.topicId.trim().ifBlank { it.id } }
        val upgradeByBuiltInId = customTopics
            .mapNotNull { topic ->
                val explicitUpgradeId = topic.richContent?.upgradesTopicId?.trim().orEmpty()
                val topicIdLink = entityTopicIdById[topic.id].orEmpty()
                val targetId = when {
                    explicitUpgradeId.isNotEmpty() && explicitUpgradeId in builtInTopicIdSet -> explicitUpgradeId
                    topicIdLink != topic.id && topicIdLink in builtInTopicIdSet -> topicIdLink
                    else -> ""
                }
                if (targetId.isNotEmpty()) targetId to topic else null
            }
            .toMap()
        val consumedAsUpgradeIds = upgradeByBuiltInId.values.map { it.id }.toSet()

        val nonApprovedOverrideIds = importedQuestions
            .filter { CustomContentCodec.normalizeReviewStatus(it.reviewStatus) != ReviewStatus.APPROVED }
            .map { it.id }
            .toSet()

        val customQs = importedQuestions.mapNotNull { entity ->
            val status = CustomContentCodec.normalizeReviewStatus(entity.reviewStatus)
            if (status != ReviewStatus.APPROVED) return@mapNotNull null
            val choices = SaliganContentImporter.deserializeStringList(entity.choicesJson)
            if (choices.size < 2 || entity.correctIndex !in choices.indices) {
                null
            } else {
                val difficulty = runCatching { QuestionDifficulty.valueOf(entity.difficulty) }
                    .getOrDefault(QuestionDifficulty.INTERMEDIATE)
                val resolvedDomainId = resolveDomainId(entity.domainId, entity.topicId)
                Question(
                    id = entity.id,
                    domainId = resolvedDomainId,
                    topicId = entity.topicId,
                    stem = entity.stem,
                    choices = choices,
                    correctIndex = entity.correctIndex,
                    rationale = entity.rationale,
                    difficulty = difficulty,
                    referenceHint = entity.referenceHint,
                    competencyCode = CustomContentCodec.normalizeCompetencyCode(entity.competencyCode),
                    cognitiveLevel = CustomContentCodec.normalizeCognitiveLevel(entity.cognitiveLevel),
                    reviewStatus = status
                )
            }
        }
        val customQById = customQs.associateBy { it.id }

        val nextAllBlept = builtInAllBleptDomains.map { domain ->
            val replacedBuiltIns = domain.topics.map { builtInTopic ->
                val directOverride = customTopicById[builtInTopic.id]
                val upgradeSource = upgradeByBuiltInId[builtInTopic.id]
                when {
                    directOverride != null -> directOverride
                    upgradeSource != null -> builtInTopic.copy(
                        estimatedMinutes = if (upgradeSource.estimatedMinutes > 0) {
                            upgradeSource.estimatedMinutes
                        } else {
                            builtInTopic.estimatedMinutes
                        },
                        keyTerms = (builtInTopic.keyTerms + upgradeSource.keyTerms)
                            .distinctBy { it.term.lowercase() },
                        boardTips = (builtInTopic.boardTips + upgradeSource.boardTips).distinct(),
                        richContent = upgradeSource.richContent
                    )
                    else -> builtInTopic
                }
            }
            val builtInIds = domain.topics.map { it.id }.toSet()
            val extraForDomain = customTopics.filter {
                it.domainId == domain.id &&
                    it.id !in builtInIds &&
                    it.id !in consumedAsUpgradeIds
            }
            if (extraForDomain.isEmpty() && domain.topics.none { it.id in customTopicById || it.id in upgradeByBuiltInId }) {
                domain
            } else {
                domain.copy(topics = replacedBuiltIns + extraForDomain)
            }
        }

        val nextSpecDomains = nextAllBlept.filter { it.component == BleptComponent.SOCIAL_STUDIES }
        val nextTopics = nextAllBlept.flatMap { it.topics }
        val builtInQIds = builtInQuestions.map { it.id }.toSet()
        val nextQuestions = builtInQuestions
            .filter { it.id !in nonApprovedOverrideIds }
            .map { customQById[it.id] ?: it } +
            customQs.filter { it.id !in builtInQIds }

        val pendingCount = importedQuestions.count {
            CustomContentCodec.normalizeReviewStatus(it.reviewStatus) == ReviewStatus.PENDING
        }

        mergedDomains = nextSpecDomains
        mergedAllBleptDomains = nextAllBlept
        mergedTopics = nextTopics
        mergedQuestions = nextQuestions
        cachedTosSubjectAreas = computeTosSubjectAreas(nextAllBlept, nextQuestions)
        cachedImportedApprovedQuestions = customQs
        cachedImportedPendingQuestionCount = pendingCount
    }

    private fun computeTosSubjectAreas(
        allBlept: List<SyllabusDomain>,
        questions: List<Question>
    ): List<TosSubjectArea> {
        return allBlept.map { domain ->
            val qCount = questions.count { it.domainId == domain.id }
            val mockSuffix = if (domain.mockItemCount > 0) " • ${domain.mockItemCount} mock items" else ""
            TosSubjectArea(
                id = domain.id,
                component = domain.component,
                code = domain.code,
                title = domain.shortTitle,
                subtitle = "${domain.tosWeightPercent}% weight$mockSuffix • $qCount items",
                domainId = domain.id,
                topicId = null
            )
        }
    }

    fun subjectAreasForComponent(component: BleptComponent): List<TosSubjectArea> =
        tosSubjectAreas.filter { it.component == component }

    fun questionsForSubjectArea(area: TosSubjectArea): List<Question> {
        return if (area.topicId != null) {
            questionsForTopic(area.topicId)
        } else {
            questionsForDomain(area.domainId)
        }
    }

    fun questionsForSelectedAreaIds(selectedIds: Set<String>): List<Question> {
        if (selectedIds.isEmpty()) return allQuestions
        val validDomainIds = allBleptDomains.map { it.id }.toSet()
        val domainIds = mutableSetOf<String>()
        val topicIds = mutableSetOf<String>()
        selectedIds.forEach { rawId ->
            val resolvedDomain = resolveDomainId(rawId)
            if (rawId in validDomainIds || rawId.lowercase() in legacyDomainAlias) {
                domainIds += resolvedDomain
            } else {
                topicIds += rawId
            }
        }
        return allQuestions.filter { q ->
            q.topicId in topicIds || q.domainId in domainIds || resolveDomainId(q.domainId, q.topicId) in domainIds
        }
    }

    fun questionsForMockExamPool(selectedAreaIds: Set<String>): List<Question> {
        val base = if (selectedAreaIds.isEmpty()) {
            allQuestions
        } else {
            questionsForSelectedAreaIds(selectedAreaIds).ifEmpty { allQuestions }
        }
        return base.filterNot { isSupplementaryTopic(it.topicId) }
    }

    fun domainsForComponent(component: BleptComponent): List<SyllabusDomain> =
        allBleptDomains.filter { it.component == component }

    fun findDomain(domainId: String): SyllabusDomain? {
        val resolved = resolveDomainId(domainId)
        return allBleptDomains.firstOrNull { it.id == domainId || it.id == resolved }
    }

    fun findTopic(topicId: String): SyllabusTopic? =
        allTopics.firstOrNull { it.id == topicId }

    fun questionsForDomain(domainId: String): List<Question> {
        val resolved = resolveDomainId(domainId)
        return allQuestions.filter { it.domainId == domainId || it.domainId == resolved }
    }

    fun questionsForTopic(topicId: String): List<Question> =
        allQuestions.filter { it.topicId == topicId }

    fun findQuestion(questionId: String): Question? =
        allQuestions.firstOrNull { it.id == questionId }
}
