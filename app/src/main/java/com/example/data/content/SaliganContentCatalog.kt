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
            GenEdProfEdData.questions

    val allSources: List<CuratedSource> = CuratedSourcesData.sources

    private val builtInDomainIds: Set<String> = builtInAllBleptDomains.map { it.id }.toSet()
    private val builtInTopicDomainMap: Map<String, String> = builtInTopics.associate { it.id to it.domainId }
    private val legacyDomainAlias: Map<String, String> = mapOf(
        "dom_gen_ed" to "dom_ge_a",
        "dom_prof_ed" to "dom_pe_c",
        "dom_foundations" to "dom_ss_g",
        "dom_ph_history" to "dom_ge_b",
        "dom_world_asian" to "dom_ss_d",
        "dom_world_history" to "dom_ss_d",
        "dom_geography" to "dom_ss_b",
        "dom_economics" to "dom_ss_c",
        "dom_culture_society" to "dom_ss_e",
        "dom_culture" to "dom_ss_e",
        "dom_politics_gov" to "dom_ss_f",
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

    fun resolveDomainId(rawDomainId: String, topicId: String = ""): String {
        val cleanTopic = topicId.trim()
        if (cleanTopic.isNotEmpty()) {
            builtInTopicDomainMap[cleanTopic]?.let { return it }
        }
        val cleanDomain = rawDomainId.trim()
        if (cleanDomain in builtInDomainIds) return cleanDomain
        legacyDomainAlias[cleanDomain]?.let { return it }
        return cleanDomain.ifBlank { "dom_ss_g" }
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
            return
        }

        val customTopics = importedLessons.map { entity ->
            val resolvedDomainId = resolveDomainId(entity.domainId, entity.id)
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
                richContent = CustomContentCodec.deserializeRichContent(entity.richContentJson)
            )
        }
        val customTopicById = customTopics.associateBy { it.id }
        val builtInTopicIdSet = builtInTopics.map { it.id }.toSet()
        val upgradeByBuiltInId = customTopics
            .mapNotNull { topic ->
                val targetId = topic.richContent?.upgradesTopicId?.trim().orEmpty()
                if (targetId.isNotEmpty() && targetId in builtInTopicIdSet) targetId to topic else null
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

        mergedDomains = nextSpecDomains
        mergedAllBleptDomains = nextAllBlept
        mergedTopics = nextTopics
        mergedQuestions = nextQuestions
        cachedTosSubjectAreas = computeTosSubjectAreas(nextAllBlept, nextQuestions)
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
        if (selectedIds.isEmpty()) return emptyList()
        val validDomainIds = allBleptDomains.map { it.id }.toSet()
        val domainIds = mutableSetOf<String>()
        val topicIds = mutableSetOf<String>()
        selectedIds.forEach { rawId ->
            val resolvedDomain = resolveDomainId(rawId)
            if (rawId in validDomainIds || rawId in legacyDomainAlias) {
                domainIds += resolvedDomain
            } else {
                topicIds += rawId
            }
        }
        return allQuestions.filter { q ->
            q.topicId in topicIds || q.domainId in domainIds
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
