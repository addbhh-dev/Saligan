package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.ImportSkippedItem
import com.example.domain.importer.ItemQualityChecker
import com.example.domain.importer.ParsedImportedLesson
import com.example.domain.importer.ParsedImportedQuestion
import com.example.domain.importer.SaliganContentImporter
import com.example.domain.model.BleptComponent
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.CommonlyConfusedEntry
import com.example.domain.model.FlashcardItem
import com.example.domain.model.HighYieldTipItem
import com.example.domain.model.KeyTerm
import com.example.domain.model.LessonSourceClaim
import com.example.domain.model.MythFactItem
import com.example.domain.model.NoteSection
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichQuickCheck
import com.example.domain.model.RichSectionType
import com.example.domain.model.SituationalTrap
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic
import com.example.domain.model.UnitKeyFactsTable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CustomContentEditorMode {
    QUESTION_EDITOR,
    LESSON_EDITOR
}

data class QuestionDraftState(
    val editingId: String? = null,
    val component: BleptComponent = BleptComponent.SOCIAL_STUDIES,
    val domainId: String = SaliganContentCatalog.findDomain("dom_ss_g")?.id
        ?: SaliganContentCatalog.domainsForComponent(BleptComponent.SOCIAL_STUDIES).first().id,
    val subjectName: String = SaliganContentCatalog.findDomain("dom_ss_g")?.shortTitle
        ?: SaliganContentCatalog.domainsForComponent(BleptComponent.SOCIAL_STUDIES).first().shortTitle,
    val topicId: String = SaliganContentCatalog.findDomain("dom_ss_g")?.topics?.firstOrNull()?.id.orEmpty(),
    val tosTopic: String = SaliganContentCatalog.findDomain("dom_ss_g")?.topics?.firstOrNull()?.title.orEmpty(),
    val competencyCode: String = "",
    val cognitiveLevel: CognitiveLevel = CognitiveLevel.UNTAGGED,
    val reviewStatus: ReviewStatus = ReviewStatus.APPROVED,
    val stem: String = "",
    val choices: List<String> = List(4) { "" },
    val correctIndex: Int = 0,
    val rationales: List<String> = List(4) { "" },
    val difficulty: QuestionDifficulty = QuestionDifficulty.INTERMEDIATE,
    val referenceHint: String = "",
    val validationError: String? = null,
    val returnToLessonEditor: Boolean = false
)

data class RichLessonSectionDraft(
    val type: RichSectionType = RichSectionType.DEFINE,
    val heading: String = "",
    val paragraphs: List<String> = listOf(""),
    val example: String = "",
    val quickCheckQuestion: String = "",
    val quickCheckAnswer: String = ""
)

data class LessonDraftState(
    val id: String = "",
    val topicId: String = "",
    val isNew: Boolean = true,
    val component: BleptComponent = BleptComponent.SOCIAL_STUDIES,
    val domainId: String = SaliganContentCatalog.findDomain("dom_ss_g")?.id
        ?: SaliganContentCatalog.domainsForComponent(BleptComponent.SOCIAL_STUDIES).first().id,
    val subjectName: String = SaliganContentCatalog.findDomain("dom_ss_g")?.shortTitle
        ?: SaliganContentCatalog.domainsForComponent(BleptComponent.SOCIAL_STUDIES).first().shortTitle,
    val tosTopic: String = "",
    val code: String = "CUSTOM",
    val title: String = "",
    val summary: String = "",
    val overview: String = "",
    val sections: List<NoteSection> = defaultLessonSections(),
    val keyTerms: List<KeyTerm> = emptyList(),
    val boardTips: List<String> = emptyList(),
    val estimatedMinutes: Int = 10,
    val upgradesTopicId: String = "",
    val hook: String = "",
    val objectives: List<String> = emptyList(),
    val richSections: List<RichLessonSectionDraft> = emptyList(),
    val myths: List<MythFactItem> = emptyList(),
    val traps: List<SituationalTrap> = emptyList(),
    val keyPoints: List<String> = emptyList(),
    val learningOutcome: String = "",
    val part: String = "",
    val commonlyConfused: List<CommonlyConfusedEntry> = emptyList(),
    val highYieldTips: List<HighYieldTipItem> = emptyList(),
    val flashcards: List<FlashcardItem> = emptyList(),
    val mnemonic: String = "",
    val unitKeyFacts: UnitKeyFactsTable? = null,
    val sources: List<LessonSourceClaim> = emptyList(),
    val verifyFlags: List<String> = emptyList(),
    val reviewStatus: ReviewStatus = ReviewStatus.APPROVED,
    val validationError: String? = null
)

fun defaultLessonSections(): List<NoteSection> = listOf(
    NoteSection(heading = "Key ideas", bulletPoints = listOf("")),
    NoteSection(heading = "Classroom application", bulletPoints = listOf("")),
    NoteSection(heading = "Commonly confused with", bulletPoints = listOf(""))
)

data class CustomContentUiState(
    val editorMode: CustomContentEditorMode = CustomContentEditorMode.QUESTION_EDITOR,
    val questionDraft: QuestionDraftState = QuestionDraftState(),
    val lessonDraft: LessonDraftState = LessonDraftState(),
    val questionLiveWarnings: List<ImportSkippedItem> = emptyList(),
    val lessonLiveWarnings: List<ImportSkippedItem> = emptyList(),
    val lessonLinkedCheckQuestionsCount: Int = 0,
    val editorStatusMessage: String? = null,
    val completedExitMessage: String? = null,
    val customContentRevision: Int = 0
)

class CustomContentViewModel(private val repository: SaliganRepository) : ViewModel() {

    private val editorMode = MutableStateFlow(CustomContentEditorMode.QUESTION_EDITOR)
    private val questionDraft = MutableStateFlow(QuestionDraftState())
    private val lessonDraft = MutableStateFlow(LessonDraftState())
    private val editorStatusMessage = MutableStateFlow<String?>(null)
    private val completedExitMessage = MutableStateFlow<String?>(null)

    private data class EditorLocalState(
        val editorMode: CustomContentEditorMode,
        val questionDraft: QuestionDraftState,
        val lessonDraft: LessonDraftState,
        val editorStatusMessage: String?,
        val completedExitMessage: String?
    )

    private val localCombined = combine(
        editorMode,
        questionDraft,
        lessonDraft,
        editorStatusMessage,
        completedExitMessage
    ) { mode, qDraft, lDraft, statusMsg, exitMsg ->
        EditorLocalState(
            editorMode = mode,
            questionDraft = qDraft,
            lessonDraft = lDraft,
            editorStatusMessage = statusMsg,
            completedExitMessage = exitMsg
        )
    }

    val uiState: StateFlow<CustomContentUiState> = combine(
        repository.observeImportedQuestions(),
        repository.observeCustomContentRevision(),
        localCombined
    ) { questions, revision, local ->
        val questionWarnings = computeQuestionWarnings(
            draft = local.questionDraft,
            existingQuestions = questions
        )
        val (lessonWarnings, linkedCount) = computeLessonWarnings(
            draft = local.lessonDraft,
            customQuestions = questions
        )
        CustomContentUiState(
            editorMode = local.editorMode,
            questionDraft = local.questionDraft,
            lessonDraft = local.lessonDraft,
            questionLiveWarnings = questionWarnings,
            lessonLiveWarnings = lessonWarnings,
            lessonLinkedCheckQuestionsCount = linkedCount,
            editorStatusMessage = local.editorStatusMessage,
            completedExitMessage = local.completedExitMessage,
            customContentRevision = revision
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CustomContentUiState()
    )

    fun clearEditorStatusMessage() {
        editorStatusMessage.value = null
    }

    fun consumeCompletedExitMessage() {
        completedExitMessage.value = null
    }

    fun returnToLessonEditorFromQuestion() {
        if (editorMode.value == CustomContentEditorMode.QUESTION_EDITOR &&
            questionDraft.value.returnToLessonEditor
        ) {
            editorMode.value = CustomContentEditorMode.LESSON_EDITOR
        }
    }

    // --- Question Editor CRUD ---

    fun startNewQuestion(
        presetComponent: BleptComponent? = null,
        presetDomainId: String? = null,
        presetSubjectName: String? = null,
        presetTopicId: String? = null,
        presetTosTopic: String? = null,
        returnToLessonEditor: Boolean = false
    ) {
        val comp = presetComponent ?: BleptComponent.SOCIAL_STUDIES
        val domains = SaliganContentCatalog.domainsForComponent(comp)
        val domain = domains.firstOrNull { it.id == presetDomainId }
            ?: domains.firstOrNull { it.topics.isNotEmpty() }
            ?: domains.first()
        val firstTopic = domain.topics.firstOrNull { it.id == presetTopicId } ?: domain.topics.firstOrNull()
        val topicId = presetTopicId?.takeIf { it.isNotBlank() } ?: firstTopic?.id ?: domain.id
        val subject = presetSubjectName?.takeIf { it.isNotBlank() } ?: domain.shortTitle
        val tosTopic = presetTosTopic?.takeIf { it.isNotBlank() } ?: firstTopic?.title ?: domain.shortTitle

        completedExitMessage.value = null
        editorStatusMessage.value = null
        questionDraft.value = QuestionDraftState(
            editingId = null,
            component = comp,
            domainId = domain.id,
            subjectName = subject,
            topicId = topicId,
            tosTopic = tosTopic,
            competencyCode = "",
            cognitiveLevel = CognitiveLevel.UNTAGGED,
            reviewStatus = ReviewStatus.APPROVED,
            stem = "",
            choices = List(4) { "" },
            correctIndex = 0,
            rationales = List(4) { "" },
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = tosTopic,
            validationError = null,
            returnToLessonEditor = returnToLessonEditor
        )
        editorMode.value = CustomContentEditorMode.QUESTION_EDITOR
    }

    fun editQuestion(entity: ImportedQuestionEntity) {
        loadQuestionIntoEditor(entity = entity, asDuplicate = false)
    }

    fun duplicateQuestion(entity: ImportedQuestionEntity) {
        loadQuestionIntoEditor(entity = entity, asDuplicate = true)
    }

    fun cloneBuiltInQuestion(question: Question) {
        val domain = SaliganContentCatalog.findDomain(question.domainId)
        val topic = SaliganContentCatalog.findTopic(question.topicId)
        val component = domain?.component ?: BleptComponent.SOCIAL_STUDIES
        val paddedChoices = List(4) { idx -> question.choices.getOrElse(idx) { "" } }
        val safeCorrect = question.correctIndex.coerceIn(0, 3)
        val parsedRationales = CustomContentCodec.parsePerChoiceRationales(
            rawRationale = question.rationale,
            correctIndex = safeCorrect,
            choiceCount = 4
        )
        val subject = domain?.shortTitle ?: component.shortTitle

        completedExitMessage.value = null
        editorStatusMessage.value = null
        questionDraft.value = QuestionDraftState(
            editingId = null,
            component = component,
            domainId = domain?.id ?: question.domainId,
            subjectName = subject,
            topicId = question.topicId,
            tosTopic = topic?.title ?: domain?.shortTitle ?: "",
            competencyCode = question.competencyCode,
            cognitiveLevel = question.cognitiveLevel,
            reviewStatus = ReviewStatus.APPROVED,
            stem = "${question.stem.trim()} (Custom Copy)",
            choices = paddedChoices,
            correctIndex = safeCorrect,
            rationales = parsedRationales,
            difficulty = question.difficulty,
            referenceHint = question.referenceHint,
            validationError = null,
            returnToLessonEditor = false
        )
        editorMode.value = CustomContentEditorMode.QUESTION_EDITOR
    }

    private fun loadQuestionIntoEditor(entity: ImportedQuestionEntity, asDuplicate: Boolean) {
        val domain = SaliganContentCatalog.findDomain(entity.domainId)
        val component = domain?.component ?: inferComponentFromName(entity.componentName)
        val parsedChoices = SaliganContentImporter.deserializeStringList(entity.choicesJson)
        val paddedChoices = List(4) { idx -> parsedChoices.getOrElse(idx) { "" } }
        val safeCorrect = entity.correctIndex.coerceIn(0, 3)
        val parsedRationales = CustomContentCodec.parsePerChoiceRationales(
            rawRationale = entity.rationale,
            correctIndex = safeCorrect,
            choiceCount = 4
        )
        val difficulty = runCatching { QuestionDifficulty.valueOf(entity.difficulty) }
            .getOrDefault(QuestionDifficulty.INTERMEDIATE)

        completedExitMessage.value = null
        editorStatusMessage.value = null
        questionDraft.value = QuestionDraftState(
            editingId = if (asDuplicate) null else entity.id,
            component = component,
            domainId = domain?.id ?: entity.domainId,
            subjectName = entity.subjectName.ifBlank { domain?.shortTitle ?: component.shortTitle },
            topicId = entity.topicId,
            tosTopic = entity.tosTopic,
            competencyCode = CustomContentCodec.normalizeCompetencyCode(entity.competencyCode),
            cognitiveLevel = CustomContentCodec.normalizeCognitiveLevel(entity.cognitiveLevel),
            reviewStatus = if (asDuplicate) {
                ReviewStatus.APPROVED
            } else {
                CustomContentCodec.normalizeReviewStatus(entity.reviewStatus)
            },
            stem = if (asDuplicate) "${entity.stem.trim()} (Copy)" else entity.stem,
            choices = paddedChoices,
            correctIndex = safeCorrect,
            rationales = parsedRationales,
            difficulty = difficulty,
            referenceHint = entity.referenceHint,
            validationError = null,
            returnToLessonEditor = false
        )
        editorMode.value = CustomContentEditorMode.QUESTION_EDITOR
    }

    fun updateQuestionComponent(component: BleptComponent) {
        val domains = SaliganContentCatalog.domainsForComponent(component)
        val domain = domains.firstOrNull { it.topics.isNotEmpty() } ?: domains.first()
        val firstTopic = domain.topics.firstOrNull()
        val subject = domain.shortTitle
        val tosTopic = firstTopic?.title ?: domain.shortTitle
        questionDraft.update {
            it.copy(
                component = component,
                domainId = domain.id,
                subjectName = subject,
                topicId = firstTopic?.id ?: domain.id,
                tosTopic = tosTopic,
                validationError = null
            )
        }
    }

    fun selectQuestionDomain(domain: SyllabusDomain) {
        val firstTopic = domain.topics.firstOrNull()
        questionDraft.update {
            it.copy(
                component = domain.component,
                domainId = domain.id,
                subjectName = domain.shortTitle,
                topicId = firstTopic?.id ?: domain.id,
                tosTopic = firstTopic?.title ?: domain.shortTitle,
                validationError = null
            )
        }
    }

    fun selectQuestionSyllabusTopic(topic: SyllabusTopic) {
        questionDraft.update { draft ->
            val updatedSubject = SaliganContentCatalog.findDomain(topic.domainId)?.shortTitle ?: draft.subjectName
            draft.copy(
                domainId = topic.domainId,
                subjectName = updatedSubject,
                topicId = topic.id,
                tosTopic = topic.title,
                validationError = null
            )
        }
    }

    fun updateQuestionSubjectName(value: String) {
        questionDraft.update { it.copy(subjectName = value, validationError = null) }
    }

    fun updateQuestionTosTopic(value: String) {
        questionDraft.update { it.copy(tosTopic = value, validationError = null) }
    }

    fun updateQuestionCompetencyCode(value: String) {
        questionDraft.update { it.copy(competencyCode = value, validationError = null) }
    }

    fun updateQuestionCognitiveLevel(level: CognitiveLevel) {
        questionDraft.update { it.copy(cognitiveLevel = level, validationError = null) }
    }

    fun updateQuestionReviewStatus(status: ReviewStatus) {
        questionDraft.update { it.copy(reviewStatus = status, validationError = null) }
    }

    fun updateQuestionStem(value: String) {
        questionDraft.update { it.copy(stem = value, validationError = null) }
    }

    fun updateQuestionChoice(index: Int, value: String) {
        if (index !in 0..3) return
        questionDraft.update { draft ->
            val next = draft.choices.toMutableList()
            next[index] = value
            draft.copy(choices = next, validationError = null)
        }
    }

    fun updateQuestionCorrectIndex(index: Int) {
        if (index !in 0..3) return
        questionDraft.update { it.copy(correctIndex = index, validationError = null) }
    }

    fun updateQuestionRationale(index: Int, value: String) {
        if (index !in 0..3) return
        questionDraft.update { draft ->
            val next = draft.rationales.toMutableList()
            next[index] = value
            draft.copy(rationales = next, validationError = null)
        }
    }

    fun updateQuestionDifficulty(difficulty: QuestionDifficulty) {
        questionDraft.update { it.copy(difficulty = difficulty) }
    }

    fun updateQuestionReferenceHint(value: String) {
        questionDraft.update { it.copy(referenceHint = value) }
    }

    fun saveQuestionDraft() {
        val draft = questionDraft.value
        val cleanStem = draft.stem.trim()
        if (cleanStem.isEmpty()) {
            questionDraft.update { it.copy(validationError = "Enter a question stem before saving.") }
            return
        }

        val filledEntries = draft.choices.mapIndexedNotNull { index, text ->
            val trimmed = text.trim()
            if (trimmed.isEmpty()) null else index to trimmed
        }
        if (filledEntries.size < 2) {
            questionDraft.update { it.copy(validationError = "Enter at least 2 answer choices.") }
            return
        }
        val selectedEntryIdx = filledEntries.indexOfFirst { it.first == draft.correctIndex }
        if (selectedEntryIdx < 0) {
            val letter = ('A' + draft.correctIndex)
            questionDraft.update {
                it.copy(validationError = "Choice $letter is selected as the correct answer, so it cannot be blank.")
            }
            return
        }

        val serializedChoices = filledEntries.map { it.second }
        val filteredRationales = filledEntries.map { (origIdx, _) ->
            draft.rationales.getOrElse(origIdx) { "" }
        }
        val formattedRationale = CustomContentCodec.formatPerChoiceRationales(
            rationales = filteredRationales,
            correctIndex = selectedEntryIdx
        )

        val now = System.currentTimeMillis()
        val id = draft.editingId ?: "custom_q_$now"
        val cleanTosTopic = draft.tosTopic.trim().ifBlank { draft.subjectName.trim().ifBlank { "Custom Topic" } }
        val cleanSubject = draft.subjectName.trim().ifBlank {
            SaliganContentCatalog.findDomain(draft.domainId)?.shortTitle ?: draft.component.shortTitle
        }
        val cleanRefHint = draft.referenceHint.trim().ifBlank { cleanTosTopic }

        val entity = ImportedQuestionEntity(
            id = id,
            domainId = draft.domainId,
            topicId = draft.topicId.ifBlank { draft.domainId },
            componentName = draft.component.title,
            subjectName = cleanSubject,
            tosTopic = cleanTosTopic,
            stem = cleanStem,
            choicesJson = SaliganContentImporter.serializeStringList(serializedChoices),
            correctIndex = selectedEntryIdx,
            rationale = formattedRationale,
            difficulty = draft.difficulty.name,
            referenceHint = cleanRefHint,
            competencyCode = CustomContentCodec.normalizeCompetencyCode(draft.competencyCode),
            cognitiveLevel = draft.cognitiveLevel.name,
            reviewStatus = draft.reviewStatus.name,
            importedAt = now
        )

        val returnToLesson = draft.returnToLessonEditor
        viewModelScope.launch {
            repository.saveCustomQuestion(entity)
            if (returnToLesson) {
                editorMode.value = CustomContentEditorMode.LESSON_EDITOR
                editorStatusMessage.value = "Added check question to module."
            } else {
                completedExitMessage.value = if (draft.editingId != null) {
                    "Updated custom question."
                } else {
                    "Saved custom question."
                }
            }
        }
    }

    fun saveAndApproveQuestionDraft() {
        questionDraft.update { it.copy(reviewStatus = ReviewStatus.APPROVED, validationError = null) }
        saveQuestionDraft()
    }

    // --- Lesson Editor CRUD ---

    fun startNewLesson() {
        val defaultComp = BleptComponent.SOCIAL_STUDIES
        val defaultDomains = SaliganContentCatalog.domainsForComponent(defaultComp)
        val defaultDomain = defaultDomains.firstOrNull { it.id == "dom_ss_g" }
            ?: defaultDomains.firstOrNull { it.topics.isNotEmpty() }
            ?: defaultDomains.first()
        val newId = "custom_lesson_${System.currentTimeMillis()}"
        completedExitMessage.value = null
        editorStatusMessage.value = null
        lessonDraft.value = LessonDraftState(
            id = newId,
            isNew = true,
            component = defaultComp,
            domainId = defaultDomain.id,
            subjectName = defaultDomain.shortTitle,
            tosTopic = "",
            code = "CUSTOM",
            title = "",
            summary = "",
            overview = "",
            sections = defaultLessonSections(),
            keyTerms = emptyList(),
            boardTips = emptyList(),
            estimatedMinutes = 10,
            validationError = null
        )
        editorMode.value = CustomContentEditorMode.LESSON_EDITOR
    }

    fun editLesson(entity: ImportedLessonEntity) {
        loadLessonIntoEditor(entity = entity, asDuplicate = false)
    }

    fun duplicateLesson(entity: ImportedLessonEntity) {
        loadLessonIntoEditor(entity = entity, asDuplicate = true)
    }

    private fun loadLessonIntoEditor(entity: ImportedLessonEntity, asDuplicate: Boolean) {
        val domain = SaliganContentCatalog.findDomain(entity.domainId)
        val component = domain?.component ?: inferComponentFromName(entity.componentName)
        val existingSections = SaliganContentImporter.deserializeSections(entity.sectionsJson)
        val sections = if (existingSections.isEmpty()) defaultLessonSections() else existingSections
        val terms = SaliganContentImporter.deserializeKeyTerms(entity.keyTermsJson)
        val tips = SaliganContentImporter.deserializeStringList(entity.boardTipsJson)
        val rich = CustomContentCodec.deserializeRichContent(entity.richContentJson)

        completedExitMessage.value = null
        editorStatusMessage.value = null
        val newId = "custom_lesson_${System.currentTimeMillis()}"
        lessonDraft.value = LessonDraftState(
            id = if (asDuplicate) newId else entity.id,
            topicId = if (asDuplicate) newId else entity.topicId.ifBlank { rich?.topicId.orEmpty() }.ifBlank { entity.id },
            isNew = asDuplicate,
            component = component,
            domainId = domain?.id ?: entity.domainId,
            subjectName = entity.subjectName.ifBlank { domain?.shortTitle ?: component.shortTitle },
            tosTopic = entity.tosTopic,
            code = entity.code.ifBlank { "CUSTOM" },
            title = if (asDuplicate) "${entity.title.trim()} (Copy)" else entity.title,
            summary = entity.summary,
            overview = entity.overview,
            sections = sections,
            keyTerms = terms,
            boardTips = tips,
            estimatedMinutes = entity.estimatedMinutes.coerceIn(3, 90),
            upgradesTopicId = if (asDuplicate) "" else rich?.upgradesTopicId.orEmpty(),
            hook = rich?.hook.orEmpty(),
            objectives = rich?.objectives.orEmpty(),
            richSections = rich?.sections.orEmpty().map { sec ->
                RichLessonSectionDraft(
                    type = sec.type,
                    heading = sec.heading,
                    paragraphs = sec.paragraphs.ifEmpty { listOf("") },
                    example = sec.example,
                    quickCheckQuestion = sec.quickCheck?.question.orEmpty(),
                    quickCheckAnswer = sec.quickCheck?.answer.orEmpty()
                )
            },
            myths = rich?.myths.orEmpty(),
            traps = rich?.traps.orEmpty(),
            keyPoints = rich?.keyPoints.orEmpty(),
            learningOutcome = rich?.learningOutcome.orEmpty(),
            part = rich?.part.orEmpty(),
            commonlyConfused = rich?.commonlyConfused.orEmpty(),
            highYieldTips = rich?.highYieldTips.orEmpty(),
            flashcards = rich?.flashcards.orEmpty(),
            mnemonic = rich?.mnemonic.orEmpty(),
            unitKeyFacts = rich?.unitKeyFacts,
            sources = rich?.sources.orEmpty(),
            verifyFlags = rich?.verifyFlags.orEmpty(),
            reviewStatus = if (asDuplicate) {
                ReviewStatus.APPROVED
            } else {
                CustomContentCodec.lessonReviewStatus(entity)
            },
            validationError = null
        )
        editorMode.value = CustomContentEditorMode.LESSON_EDITOR
    }

    fun updateLessonReviewStatus(status: ReviewStatus) {
        lessonDraft.update { it.copy(reviewStatus = status, validationError = null) }
    }

    fun updateLessonComponent(component: BleptComponent) {
        val domain = SaliganContentCatalog.domainsForComponent(component).first()
        lessonDraft.update {
            it.copy(
                component = component,
                domainId = domain.id,
                subjectName = domain.shortTitle,
                validationError = null
            )
        }
    }

    fun selectLessonDomain(domain: SyllabusDomain) {
        lessonDraft.update {
            it.copy(
                component = domain.component,
                domainId = domain.id,
                subjectName = domain.shortTitle,
                validationError = null
            )
        }
    }

    fun updateLessonSubjectName(value: String) {
        lessonDraft.update { it.copy(subjectName = value) }
    }

    fun updateLessonTosTopic(value: String) {
        lessonDraft.update { it.copy(tosTopic = value) }
    }

    fun updateLessonTitle(value: String) {
        lessonDraft.update { it.copy(title = value, validationError = null) }
    }

    fun updateLessonSummary(value: String) {
        lessonDraft.update { it.copy(summary = value, validationError = null) }
    }

    fun updateLessonOverview(value: String) {
        lessonDraft.update { it.copy(overview = value, validationError = null) }
    }

    fun updateLessonEstimatedMinutes(minutes: Int) {
        lessonDraft.update { it.copy(estimatedMinutes = minutes.coerceIn(3, 90)) }
    }

    fun addLessonSection() {
        lessonDraft.update { draft ->
            draft.copy(
                sections = draft.sections + NoteSection(heading = "", bulletPoints = listOf(""))
            )
        }
    }

    fun removeLessonSection(index: Int) {
        lessonDraft.update { draft ->
            if (index !in draft.sections.indices) return@update draft
            val next = draft.sections.toMutableList()
            next.removeAt(index)
            draft.copy(sections = next)
        }
    }

    fun updateLessonSectionHeading(index: Int, heading: String) {
        lessonDraft.update { draft ->
            if (index !in draft.sections.indices) return@update draft
            val next = draft.sections.toMutableList()
            next[index] = next[index].copy(heading = heading)
            draft.copy(sections = next)
        }
    }

    fun addLessonSectionBullet(sectionIndex: Int) {
        lessonDraft.update { draft ->
            if (sectionIndex !in draft.sections.indices) return@update draft
            val next = draft.sections.toMutableList()
            val sec = next[sectionIndex]
            next[sectionIndex] = sec.copy(bulletPoints = sec.bulletPoints + "")
            draft.copy(sections = next)
        }
    }

    fun updateLessonSectionBullet(sectionIndex: Int, bulletIndex: Int, text: String) {
        lessonDraft.update { draft ->
            if (sectionIndex !in draft.sections.indices) return@update draft
            val next = draft.sections.toMutableList()
            val sec = next[sectionIndex]
            if (bulletIndex !in sec.bulletPoints.indices) return@update draft
            val nextBullets = sec.bulletPoints.toMutableList()
            nextBullets[bulletIndex] = text
            next[sectionIndex] = sec.copy(bulletPoints = nextBullets)
            draft.copy(sections = next)
        }
    }

    fun removeLessonSectionBullet(sectionIndex: Int, bulletIndex: Int) {
        lessonDraft.update { draft ->
            if (sectionIndex !in draft.sections.indices) return@update draft
            val next = draft.sections.toMutableList()
            val sec = next[sectionIndex]
            if (bulletIndex !in sec.bulletPoints.indices) return@update draft
            val nextBullets = sec.bulletPoints.toMutableList()
            nextBullets.removeAt(bulletIndex)
            next[sectionIndex] = sec.copy(bulletPoints = nextBullets.ifEmpty { listOf("") })
            draft.copy(sections = next)
        }
    }

    fun addLessonKeyTerm() {
        lessonDraft.update { draft ->
            draft.copy(keyTerms = draft.keyTerms + KeyTerm(term = "", definition = ""))
        }
    }

    fun updateLessonKeyTerm(index: Int, term: String, definition: String) {
        lessonDraft.update { draft ->
            if (index !in draft.keyTerms.indices) return@update draft
            val next = draft.keyTerms.toMutableList()
            next[index] = KeyTerm(term = term, definition = definition)
            draft.copy(keyTerms = next)
        }
    }

    fun removeLessonKeyTerm(index: Int) {
        lessonDraft.update { draft ->
            if (index !in draft.keyTerms.indices) return@update draft
            val next = draft.keyTerms.toMutableList()
            next.removeAt(index)
            draft.copy(keyTerms = next)
        }
    }

    fun addLessonBoardTip() {
        lessonDraft.update { draft ->
            draft.copy(boardTips = draft.boardTips + "")
        }
    }

    fun updateLessonBoardTip(index: Int, text: String) {
        lessonDraft.update { draft ->
            if (index !in draft.boardTips.indices) return@update draft
            val next = draft.boardTips.toMutableList()
            next[index] = text
            draft.copy(boardTips = next)
        }
    }

    fun removeLessonBoardTip(index: Int) {
        lessonDraft.update { draft ->
            if (index !in draft.boardTips.indices) return@update draft
            val next = draft.boardTips.toMutableList()
            next.removeAt(index)
            draft.copy(boardTips = next)
        }
    }

    fun updateLessonUpgradesTopicId(topicId: String) {
        lessonDraft.update { it.copy(upgradesTopicId = topicId) }
    }

    fun updateLessonHook(value: String) {
        lessonDraft.update { it.copy(hook = value) }
    }

    fun addLessonObjective() {
        lessonDraft.update { it.copy(objectives = it.objectives + "") }
    }

    fun updateLessonObjective(index: Int, value: String) {
        lessonDraft.update { draft ->
            if (index !in draft.objectives.indices) return@update draft
            val next = draft.objectives.toMutableList()
            next[index] = value
            draft.copy(objectives = next)
        }
    }

    fun removeLessonObjective(index: Int) {
        lessonDraft.update { draft ->
            if (index !in draft.objectives.indices) return@update draft
            val next = draft.objectives.toMutableList()
            next.removeAt(index)
            draft.copy(objectives = next)
        }
    }

    fun prefillFourPartRichSections() {
        lessonDraft.update { draft ->
            val existingTypes = draft.richSections.map { it.type }.toSet()
            val missing = RichSectionType.entries.filter { it !in existingTypes }.map { type ->
                val defaultHeading = when (type) {
                    RichSectionType.DEFINE -> "Core Definition & Scope"
                    RichSectionType.EXPLAIN -> "Classroom Application & Mechanics"
                    RichSectionType.DISCUSS -> "Commonly Confused vs Related Concepts"
                    RichSectionType.SYNTHESIZE -> "Synthesis & Board Exam Perspective"
                }
                RichLessonSectionDraft(type = type, heading = defaultHeading, paragraphs = listOf(""))
            }
            draft.copy(richSections = draft.richSections + missing)
        }
    }

    fun addRichSection(type: RichSectionType = RichSectionType.DEFINE) {
        lessonDraft.update { draft ->
            draft.copy(
                richSections = draft.richSections + RichLessonSectionDraft(
                    type = type,
                    heading = type.label,
                    paragraphs = listOf("")
                )
            )
        }
    }

    fun removeRichSection(index: Int) {
        lessonDraft.update { draft ->
            if (index !in draft.richSections.indices) return@update draft
            val next = draft.richSections.toMutableList()
            next.removeAt(index)
            draft.copy(richSections = next)
        }
    }

    fun updateRichSectionType(index: Int, type: RichSectionType) {
        lessonDraft.update { draft ->
            if (index !in draft.richSections.indices) return@update draft
            val next = draft.richSections.toMutableList()
            next[index] = next[index].copy(type = type)
            draft.copy(richSections = next)
        }
    }

    fun updateRichSectionHeading(index: Int, heading: String) {
        lessonDraft.update { draft ->
            if (index !in draft.richSections.indices) return@update draft
            val next = draft.richSections.toMutableList()
            next[index] = next[index].copy(heading = heading)
            draft.copy(richSections = next)
        }
    }

    fun addRichSectionParagraph(sectionIndex: Int) {
        lessonDraft.update { draft ->
            if (sectionIndex !in draft.richSections.indices) return@update draft
            val next = draft.richSections.toMutableList()
            val sec = next[sectionIndex]
            next[sectionIndex] = sec.copy(paragraphs = sec.paragraphs + "")
            draft.copy(richSections = next)
        }
    }

    fun updateRichSectionParagraph(sectionIndex: Int, paragraphIndex: Int, text: String) {
        lessonDraft.update { draft ->
            if (sectionIndex !in draft.richSections.indices) return@update draft
            val next = draft.richSections.toMutableList()
            val sec = next[sectionIndex]
            if (paragraphIndex !in sec.paragraphs.indices) return@update draft
            val nextP = sec.paragraphs.toMutableList()
            nextP[paragraphIndex] = text
            next[sectionIndex] = sec.copy(paragraphs = nextP)
            draft.copy(richSections = next)
        }
    }

    fun removeRichSectionParagraph(sectionIndex: Int, paragraphIndex: Int) {
        lessonDraft.update { draft ->
            if (sectionIndex !in draft.richSections.indices) return@update draft
            val next = draft.richSections.toMutableList()
            val sec = next[sectionIndex]
            if (paragraphIndex !in sec.paragraphs.indices) return@update draft
            val nextP = sec.paragraphs.toMutableList()
            nextP.removeAt(paragraphIndex)
            next[sectionIndex] = sec.copy(paragraphs = nextP.ifEmpty { listOf("") })
            draft.copy(richSections = next)
        }
    }

    fun updateRichSectionExample(sectionIndex: Int, example: String) {
        lessonDraft.update { draft ->
            if (sectionIndex !in draft.richSections.indices) return@update draft
            val next = draft.richSections.toMutableList()
            next[sectionIndex] = next[sectionIndex].copy(example = example)
            draft.copy(richSections = next)
        }
    }

    fun updateRichSectionQuickCheck(sectionIndex: Int, question: String, answer: String) {
        lessonDraft.update { draft ->
            if (sectionIndex !in draft.richSections.indices) return@update draft
            val next = draft.richSections.toMutableList()
            next[sectionIndex] = next[sectionIndex].copy(
                quickCheckQuestion = question,
                quickCheckAnswer = answer
            )
            draft.copy(richSections = next)
        }
    }

    fun addLessonMyth() {
        lessonDraft.update { draft ->
            draft.copy(myths = draft.myths + MythFactItem(statement = "", isMyth = true, explanation = ""))
        }
    }

    fun updateLessonMyth(index: Int, statement: String, isMyth: Boolean, explanation: String) {
        lessonDraft.update { draft ->
            if (index !in draft.myths.indices) return@update draft
            val next = draft.myths.toMutableList()
            next[index] = MythFactItem(statement = statement, isMyth = isMyth, explanation = explanation)
            draft.copy(myths = next)
        }
    }

    fun removeLessonMyth(index: Int) {
        lessonDraft.update { draft ->
            if (index !in draft.myths.indices) return@update draft
            val next = draft.myths.toMutableList()
            next.removeAt(index)
            draft.copy(myths = next)
        }
    }

    fun addLessonTrap() {
        lessonDraft.update { draft ->
            draft.copy(
                traps = draft.traps + SituationalTrap(
                    scenario = "",
                    temptingChoice = "",
                    whyWrong = "",
                    cue = "",
                    bestResponse = ""
                )
            )
        }
    }

    fun updateLessonTrap(
        index: Int,
        scenario: String,
        temptingChoice: String,
        whyWrong: String,
        cue: String,
        bestResponse: String
    ) {
        lessonDraft.update { draft ->
            if (index !in draft.traps.indices) return@update draft
            val next = draft.traps.toMutableList()
            next[index] = SituationalTrap(
                scenario = scenario,
                temptingChoice = temptingChoice,
                whyWrong = whyWrong,
                cue = cue,
                bestResponse = bestResponse
            )
            draft.copy(traps = next)
        }
    }

    fun removeLessonTrap(index: Int) {
        lessonDraft.update { draft ->
            if (index !in draft.traps.indices) return@update draft
            val next = draft.traps.toMutableList()
            next.removeAt(index)
            draft.copy(traps = next)
        }
    }

    fun addLessonKeyPoint() {
        lessonDraft.update { draft ->
            draft.copy(keyPoints = draft.keyPoints + "")
        }
    }

    fun updateLessonKeyPoint(index: Int, text: String) {
        lessonDraft.update { draft ->
            if (index !in draft.keyPoints.indices) return@update draft
            val next = draft.keyPoints.toMutableList()
            next[index] = text
            draft.copy(keyPoints = next)
        }
    }

    fun removeLessonKeyPoint(index: Int) {
        lessonDraft.update { draft ->
            if (index !in draft.keyPoints.indices) return@update draft
            val next = draft.keyPoints.toMutableList()
            next.removeAt(index)
            draft.copy(keyPoints = next)
        }
    }

    fun saveLessonDraft() {
        val draft = lessonDraft.value
        val cleanTitle = draft.title.trim()
        if (cleanTitle.isEmpty()) {
            lessonDraft.update { it.copy(validationError = "Enter a module title before saving.") }
            return
        }
        val entity = buildLessonEntityFromDraft(draft, cleanTitle)
        viewModelScope.launch {
            repository.saveCustomLesson(entity)
            completedExitMessage.value = if (draft.isNew) {
                "Saved study module \"$cleanTitle\"."
            } else {
                "Updated study module \"$cleanTitle\"."
            }
        }
    }

    fun saveAndApproveLessonDraft() {
        lessonDraft.update { it.copy(reviewStatus = ReviewStatus.APPROVED, validationError = null) }
        saveLessonDraft()
    }

    fun addCheckQuestionFromLessonEditor() {
        val draft = lessonDraft.value
        val cleanTitle = draft.title.trim()
        val effectiveTopicName = cleanTitle.ifBlank {
            draft.tosTopic.trim().ifBlank { draft.subjectName }
        }
        val effectiveSubject = when (draft.component) {
            BleptComponent.GENERAL_EDUCATION, BleptComponent.PROFESSIONAL_EDUCATION ->
                cleanTitle.ifBlank { draft.subjectName }
            BleptComponent.SOCIAL_STUDIES -> draft.subjectName
        }

        if (cleanTitle.isNotEmpty()) {
            val entity = buildLessonEntityFromDraft(draft, cleanTitle)
            lessonDraft.update { it.copy(isNew = false, validationError = null) }
            viewModelScope.launch {
                repository.saveCustomLesson(entity)
            }
        }

        val targetTopicId = draft.upgradesTopicId.trim().ifBlank { draft.id }
        startNewQuestion(
            presetComponent = draft.component,
            presetDomainId = draft.domainId,
            presetSubjectName = effectiveSubject,
            presetTopicId = targetTopicId,
            presetTosTopic = effectiveTopicName,
            returnToLessonEditor = true
        )
    }

    private fun draftToRichContentOrNull(draft: LessonDraftState): RichLessonContent? {
        val cleanHook = draft.hook.trim()
        val cleanObjectives = draft.objectives.map { it.trim() }.filter { it.isNotEmpty() }
        val cleanRichSections = draft.richSections.mapNotNull { sec ->
            val heading = sec.heading.trim()
            val paragraphs = sec.paragraphs.map { it.trim() }.filter { it.isNotEmpty() }
            val example = sec.example.trim()
            val q = sec.quickCheckQuestion.trim()
            val a = sec.quickCheckAnswer.trim()
            val qc = if (q.isNotEmpty() && a.isNotEmpty()) RichQuickCheck(q, a) else null
            if (heading.isEmpty() && paragraphs.isEmpty() && example.isEmpty() && qc == null) {
                null
            } else {
                RichLessonSection(
                    type = sec.type,
                    heading = heading.ifBlank { sec.type.label },
                    paragraphs = paragraphs,
                    example = example,
                    quickCheck = qc
                )
            }
        }
        val cleanMyths = draft.myths.mapNotNull { m ->
            val st = m.statement.trim()
            if (st.isEmpty()) null else m.copy(statement = st, explanation = m.explanation.trim())
        }
        val cleanTraps = draft.traps.mapNotNull { t ->
            val sc = t.scenario.trim()
            if (sc.isEmpty()) null else SituationalTrap(
                scenario = sc,
                temptingChoice = t.temptingChoice.trim(),
                whyWrong = t.whyWrong.trim(),
                cue = t.cue.trim(),
                bestResponse = t.bestResponse.trim()
            )
        }
        val cleanKeyPoints = draft.keyPoints.map { it.trim() }.filter { it.isNotEmpty() }
        val cleanUpgrades = draft.upgradesTopicId.trim()
        val effectiveTopicId = draft.topicId.trim().ifBlank { cleanUpgrades }.ifBlank { draft.id }

        val hasAnyRich = cleanHook.isNotEmpty() ||
            cleanObjectives.isNotEmpty() ||
            cleanRichSections.isNotEmpty() ||
            cleanMyths.isNotEmpty() ||
            cleanTraps.isNotEmpty() ||
            cleanKeyPoints.isNotEmpty() ||
            cleanUpgrades.isNotEmpty() ||
            draft.learningOutcome.isNotBlank() ||
            draft.part.isNotBlank() ||
            draft.commonlyConfused.isNotEmpty() ||
            draft.highYieldTips.isNotEmpty() ||
            draft.flashcards.isNotEmpty() ||
            draft.mnemonic.isNotBlank() ||
            draft.unitKeyFacts != null ||
            draft.sources.isNotEmpty() ||
            draft.verifyFlags.isNotEmpty()

        return if (hasAnyRich) {
            RichLessonContent(
                topicId = effectiveTopicId,
                objectives = cleanObjectives,
                hook = cleanHook,
                sections = cleanRichSections,
                myths = cleanMyths,
                traps = cleanTraps,
                keyPoints = cleanKeyPoints,
                upgradesTopicId = cleanUpgrades,
                learningOutcome = draft.learningOutcome.trim(),
                part = draft.part.trim(),
                commonlyConfused = draft.commonlyConfused,
                highYieldTips = draft.highYieldTips,
                flashcards = draft.flashcards,
                mnemonic = draft.mnemonic.trim(),
                unitKeyFacts = draft.unitKeyFacts,
                sources = draft.sources,
                verifyFlags = draft.verifyFlags
            )
        } else {
            null
        }
    }

    private fun buildLessonEntityFromDraft(
        draft: LessonDraftState,
        cleanTitle: String
    ): ImportedLessonEntity {
        val cleanSections = draft.sections.mapNotNull { sec ->
            val bullets = sec.bulletPoints.map { it.trim() }.filter { it.isNotEmpty() }
            if (bullets.isEmpty()) null else NoteSection(sec.heading.trim().ifBlank { "Study Notes" }, bullets)
        }
        val cleanTerms = draft.keyTerms.mapNotNull { kt ->
            val term = kt.term.trim()
            val def = kt.definition.trim()
            if (term.isEmpty() || def.isEmpty()) null else KeyTerm(term, def)
        }
        val cleanTips = draft.boardTips.map { it.trim() }.filter { it.isNotEmpty() }
        val rich = draftToRichContentOrNull(draft)
        val cleanSummary = draft.summary.trim().ifBlank {
            draft.overview.trim().ifBlank {
                rich?.hook?.takeIf { it.isNotBlank() }
                    ?: cleanSections.firstOrNull()?.bulletPoints?.firstOrNull().orEmpty().ifBlank { cleanTitle }
            }
        }
        val cleanOverview = draft.overview.trim().ifBlank { cleanSummary }
        val cleanSubject = draft.subjectName.trim().ifBlank {
            SaliganContentCatalog.findDomain(draft.domainId)?.shortTitle ?: draft.component.shortTitle
        }
        val cleanTosTopic = draft.tosTopic.trim().ifBlank { cleanTitle }
        val effectiveTopicId = draft.topicId.trim().ifBlank { draft.upgradesTopicId.trim() }.ifBlank { draft.id }

        return ImportedLessonEntity(
            id = draft.id,
            domainId = draft.domainId,
            componentName = draft.component.title,
            subjectName = cleanSubject,
            tosTopic = cleanTosTopic,
            code = draft.code.ifBlank { "CUSTOM" },
            title = cleanTitle,
            summary = cleanSummary,
            overview = cleanOverview,
            sectionsJson = SaliganContentImporter.serializeSections(cleanSections),
            keyTermsJson = SaliganContentImporter.serializeKeyTerms(cleanTerms),
            boardTipsJson = SaliganContentImporter.serializeStringList(cleanTips),
            estimatedMinutes = draft.estimatedMinutes.coerceIn(3, 90),
            importedAt = System.currentTimeMillis(),
            richContentJson = CustomContentCodec.serializeRichContent(rich, draft.reviewStatus),
            topicId = effectiveTopicId
        )
    }

    private fun computeQuestionWarnings(
        draft: QuestionDraftState,
        existingQuestions: List<ImportedQuestionEntity>
    ): List<ImportSkippedItem> {
        val draftId = draft.editingId ?: "__draft_question__"
        val filledEntries = draft.choices.mapIndexedNotNull { idx, raw ->
            val clean = raw.trim()
            if (clean.isEmpty()) null else idx to clean
        }
        val choicesForCheck = filledEntries.map { it.second }
        val mappedCorrect = filledEntries.indexOfFirst { it.first == draft.correctIndex }
            .let { if (it >= 0) it else 0 }
        val filteredRationales = filledEntries.map { (origIdx, _) ->
            draft.rationales.getOrElse(origIdx) { "" }
        }
        val formattedRationale = CustomContentCodec.formatPerChoiceRationales(
            rationales = filteredRationales,
            correctIndex = mappedCorrect
        )

        val draftParsed = ParsedImportedQuestion(
            id = draftId,
            domainId = draft.domainId,
            topicId = draft.topicId,
            componentName = draft.component.title,
            subjectName = draft.subjectName,
            tosTopic = draft.tosTopic,
            stem = draft.stem,
            choices = choicesForCheck,
            correctIndex = mappedCorrect,
            rationale = formattedRationale,
            difficulty = draft.difficulty,
            referenceHint = draft.referenceHint,
            competencyCode = CustomContentCodec.normalizeCompetencyCode(draft.competencyCode),
            cognitiveLevel = draft.cognitiveLevel,
            reviewStatus = draft.reviewStatus
        )

        val otherParsed = existingQuestions
            .filter { it.id != draft.editingId }
            .map { CustomContentCodec.toParsedQuestion(it, SaliganContentImporter.deserializeStringList(it.choicesJson)) }

        val allWarnings = ItemQualityChecker.check(
            lessons = emptyList(),
            questions = otherParsed + draftParsed
        )
        return allWarnings.filter {
            it.label == draftId ||
                it.label.startsWith("Answer key") ||
                it.label == "Cognitive balance"
        }
    }

    private fun computeLessonWarnings(
        draft: LessonDraftState,
        customQuestions: List<ImportedQuestionEntity>
    ): Pair<List<ImportSkippedItem>, Int> {
        val effectiveLabel = draft.title.trim().ifBlank { "Untitled module" }
        val sectionsForCheck = draft.sections.mapNotNull { sec ->
            val heading = sec.heading.trim()
            val bullets = sec.bulletPoints.map { it.trim() }.filter { it.isNotEmpty() }
            if (heading.isEmpty() || bullets.isEmpty()) null else NoteSection(heading, bullets)
        }
        val termsForCheck = draft.keyTerms.filter {
            it.term.isNotBlank() && it.definition.isNotBlank()
        }
        val tipsForCheck = draft.boardTips.filter { it.isNotBlank() }

        val richForCheck = draftToRichContentOrNull(draft) ?: RichLessonContent()
        val parsedLesson = ParsedImportedLesson(
            id = draft.id,
            domainId = draft.domainId,
            componentName = draft.component.title,
            subjectName = draft.subjectName,
            tosTopic = draft.tosTopic,
            code = draft.code,
            title = effectiveLabel,
            summary = draft.summary,
            overview = draft.overview,
            sections = sectionsForCheck,
            keyTerms = termsForCheck,
            boardTips = tipsForCheck,
            estimatedMinutes = draft.estimatedMinutes,
            richContent = richForCheck
        )

        val customById = customQuestions.associateBy { it.id }
        val customParsed = customQuestions.map {
            CustomContentCodec.toParsedQuestion(it, SaliganContentImporter.deserializeStringList(it.choicesJson))
        }
        val catalogParsed = SaliganContentCatalog.allQuestions
            .filter { it.id !in customById }
            .map { q ->
                ParsedImportedQuestion(
                    id = q.id,
                    domainId = q.domainId,
                    topicId = q.topicId,
                    componentName = "",
                    subjectName = "",
                    tosTopic = SaliganContentCatalog.findTopic(q.topicId)?.title ?: q.referenceHint,
                    stem = q.stem,
                    choices = q.choices,
                    correctIndex = q.correctIndex,
                    rationale = q.rationale,
                    difficulty = q.difficulty,
                    referenceHint = q.referenceHint,
                    competencyCode = q.competencyCode,
                    cognitiveLevel = q.cognitiveLevel,
                    reviewStatus = q.reviewStatus
                )
            }

        val allQsForCheck = customParsed + catalogParsed
        val upId = draft.upgradesTopicId.trim()
        val linkedCount = allQsForCheck.count { q ->
            q.topicId == parsedLesson.id ||
                (upId.isNotEmpty() && q.topicId == upId) ||
                (draft.title.isNotBlank() && q.tosTopic.equals(draft.title.trim(), ignoreCase = true))
        }
        val warnings = ItemQualityChecker.check(
            lessons = listOf(parsedLesson),
            questions = allQsForCheck
        ).filter { it.label == effectiveLabel }

        return warnings to linkedCount
    }

    private fun inferComponentFromName(name: String): BleptComponent {
        val lower = name.lowercase()
        return when {
            "gen" in lower -> BleptComponent.GENERAL_EDUCATION
            "prof" in lower -> BleptComponent.PROFESSIONAL_EDUCATION
            else -> BleptComponent.SOCIAL_STUDIES
        }
    }
}
