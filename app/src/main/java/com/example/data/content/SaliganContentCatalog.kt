package com.example.data.content

import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.domain.importer.SaliganContentImporter
import com.example.domain.model.BleptComponent
import com.example.domain.model.CuratedSource
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty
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
    // 7 Social Studies Specialization domains (TOS weights sum to 100%)
    val builtInDomains: List<SyllabusDomain> =
        SyllabusDataDomains1To3.domains + SyllabusDataDomains4To7.domains

    val genEdDomain: SyllabusDomain = GenEdProfEdData.genEdDomain
    val profEdDomain: SyllabusDomain = GenEdProfEdData.profEdDomain

    val builtInAllBleptDomains: List<SyllabusDomain> =
        listOf(genEdDomain, profEdDomain) + builtInDomains

    val builtInTopics: List<SyllabusTopic> = builtInAllBleptDomains.flatMap { it.topics }

    val builtInQuestions: List<Question> =
        QuestionBankPart1.questions +
            QuestionBankPart2.questions +
            QuestionBankPart3.questions +
            GenEdProfEdData.questions

    val allSources: List<CuratedSource> = CuratedSourcesData.sources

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
            SyllabusTopic(
                id = entity.id,
                domainId = entity.domainId,
                code = entity.code,
                title = entity.title,
                summary = entity.summary,
                estimatedMinutes = entity.estimatedMinutes,
                studyNotes = StudyNoteContent(
                    overview = entity.overview,
                    sections = SaliganContentImporter.deserializeSections(entity.sectionsJson)
                ),
                keyTerms = SaliganContentImporter.deserializeKeyTerms(entity.keyTermsJson),
                boardTips = SaliganContentImporter.deserializeStringList(entity.boardTipsJson)
            )
        }
        val customTopicById = customTopics.associateBy { it.id }

        val customQs = importedQuestions.mapNotNull { entity ->
            val choices = SaliganContentImporter.deserializeStringList(entity.choicesJson)
            if (choices.size < 2 || entity.correctIndex !in choices.indices) {
                null
            } else {
                val difficulty = runCatching { QuestionDifficulty.valueOf(entity.difficulty) }
                    .getOrDefault(QuestionDifficulty.INTERMEDIATE)
                Question(
                    id = entity.id,
                    domainId = entity.domainId,
                    topicId = entity.topicId,
                    stem = entity.stem,
                    choices = choices,
                    correctIndex = entity.correctIndex,
                    rationale = entity.rationale,
                    difficulty = difficulty,
                    referenceHint = entity.referenceHint
                )
            }
        }
        val customQById = customQs.associateBy { it.id }

        val nextAllBlept = builtInAllBleptDomains.map { domain ->
            val replacedBuiltIns = domain.topics.map { builtInTopic ->
                customTopicById[builtInTopic.id] ?: builtInTopic
            }
            val builtInIds = domain.topics.map { it.id }.toSet()
            val extraForDomain = customTopics.filter { it.domainId == domain.id && it.id !in builtInIds }
            if (extraForDomain.isEmpty() && domain.topics.none { it.id in customTopicById }) {
                domain
            } else {
                domain.copy(topics = replacedBuiltIns + extraForDomain)
            }
        }

        val nextSpecDomains = nextAllBlept.filter { it.component == BleptComponent.SOCIAL_STUDIES }
        val nextTopics = nextAllBlept.flatMap { it.topics }
        val builtInQIds = builtInQuestions.map { it.id }.toSet()
        val nextQuestions = builtInQuestions.map { customQById[it.id] ?: it } +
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
        val currentGenEd = allBlept.firstOrNull { it.id == genEdDomain.id } ?: genEdDomain
        val currentProfEd = allBlept.firstOrNull { it.id == profEdDomain.id } ?: profEdDomain
        val currentSpec = allBlept.filter { it.component == BleptComponent.SOCIAL_STUDIES }

        val genEdAreas = currentGenEd.topics.map { topic ->
            val qCount = questions.count { it.topicId == topic.id }
            TosSubjectArea(
                id = topic.id,
                component = BleptComponent.GENERAL_EDUCATION,
                code = topic.code,
                title = topic.title,
                subtitle = "$qCount items • General Education TOS",
                domainId = currentGenEd.id,
                topicId = topic.id
            )
        }
        val profEdAreas = currentProfEd.topics.map { topic ->
            val qCount = questions.count { it.topicId == topic.id }
            TosSubjectArea(
                id = topic.id,
                component = BleptComponent.PROFESSIONAL_EDUCATION,
                code = topic.code,
                title = topic.title,
                subtitle = "$qCount items • Prof Ed TOS",
                domainId = currentProfEd.id,
                topicId = topic.id
            )
        }
        val specAreas = currentSpec.map { domain ->
            val qCount = questions.count { it.domainId == domain.id }
            TosSubjectArea(
                id = domain.id,
                component = BleptComponent.SOCIAL_STUDIES,
                code = domain.code,
                title = domain.shortTitle,
                subtitle = "${domain.tosWeightPercent}% TOS weight • $qCount items",
                domainId = domain.id,
                topicId = null
            )
        }
        return genEdAreas + profEdAreas + specAreas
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
        val selectedAreas = tosSubjectAreas.filter { it.id in selectedIds }
        val topicIds = selectedAreas.mapNotNull { it.topicId }.toSet()
        val domainIds = selectedAreas.filter { it.topicId == null }.map { it.domainId }.toSet()
        return allQuestions.filter { q ->
            q.topicId in topicIds || q.domainId in domainIds
        }
    }

    fun domainsForComponent(component: BleptComponent): List<SyllabusDomain> =
        allBleptDomains.filter { it.component == component }

    fun findDomain(domainId: String): SyllabusDomain? =
        allBleptDomains.firstOrNull { it.id == domainId }

    fun findTopic(topicId: String): SyllabusTopic? =
        allTopics.firstOrNull { it.id == topicId }

    fun questionsForDomain(domainId: String): List<Question> =
        allQuestions.filter { it.domainId == domainId }

    fun questionsForTopic(topicId: String): List<Question> =
        allQuestions.filter { it.topicId == topicId }

    fun findQuestion(questionId: String): Question? =
        allQuestions.firstOrNull { it.id == questionId }
}
