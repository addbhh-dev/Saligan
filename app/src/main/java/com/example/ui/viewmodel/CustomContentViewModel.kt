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
import com.example.domain.model.KeyTerm
import com.example.domain.model.NoteSection
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic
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
    val domainId: String = SaliganContentCatalog.domainsForComponent(BleptComponent.SOCIAL_STUDIES).first().id,
    val subjectName: String = SaliganContentCatalog.domainsForComponent(BleptComponent.SOCIAL_STUDIES).first().shortTitle,
    val topicId: String = SaliganContentCatalog.domainsForComponent(BleptComponent.SOCIAL_STUDIES).first().topics.firstOrNull()?.id.orEmpty(),
    val tosTopic: String = SaliganContentCatalog.domainsForComponent(BleptComponent.SOCIAL_STUDIES).first().topics.firstOrNull()?.title.orEmpty(),
    val stem: String = "",
    val choices: List<String> = List(4) { "" },
    val correctIndex: Int = 0,
    val rationales: List<String> = List(4) { "" },
    val difficulty: QuestionDifficulty = QuestionDifficulty.INTERMEDIATE,
    val referenceHint: String = "",
    val validationError: String? = null,
    val returnToLessonEditor: Boolean = false
)

data class LessonDraftState(
    val id: String = "",
    val isNew: Boolean = true,
    val component: BleptComponent = BleptComponent.SOCIAL_STUDIES,
    val domainId: String = SaliganContentCatalog.domainsForComponent(BleptComponent.SOCIAL_STUDIES).first().id,
    val subjectName: String = SaliganContentCatalog.domainsForComponent(BleptComponent.SOCIAL_STUDIES).first().shortTitle,
    val tosTopic: String = "",
    val code: String = "CUSTOM",
    val title: String = "",
    val summary: String = "",
    val overview: String = "",
    val sections: List<NoteSection> = defaultLessonSections(),
    val keyTerms: List<KeyTerm> = emptyList(),
    val boardTips: List<String> = emptyList(),
    val estimatedMinutes: Int = 10,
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
        val domain = domains.firstOrNull { it.id == presetDomainId } ?: domains.first()
        val firstTopic = domain.topics.firstOrNull { it.id == presetTopicId } ?: domain.topics.firstOrNull()
        val topicId = presetTopicId?.takeIf { it.isNotBlank() } ?: firstTopic?.id ?: domain.id
        val subject = presetSubjectName?.takeIf { it.isNotBlank() } ?: when (comp) {
            BleptComponent.GENERAL_EDUCATION, BleptComponent.PROFESSIONAL_EDUCATION -> firstTopic?.title ?: domain.shortTitle
            BleptComponent.SOCIAL_STUDIES -> domain.shortTitle
        }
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
        val domain = domains.first()
        val firstTopic = domain.topics.firstOrNull()
        val subject = when (component) {
            BleptComponent.GENERAL_EDUCATION, BleptComponent.PROFESSIONAL_EDUCATION ->
                firstTopic?.title ?: domain.shortTitle
            BleptComponent.SOCIAL_STUDIES -> domain.shortTitle
        }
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
            val updatedSubject = when (draft.component) {
                BleptComponent.GENERAL_EDUCATION, BleptComponent.PROFESSIONAL_EDUCATION -> topic.title
                BleptComponent.SOCIAL_STUDIES ->
                    SaliganContentCatalog.findDomain(topic.domainId)?.shortTitle ?: draft.subjectName
            }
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

    // --- Lesson Editor CRUD ---

    fun startNewLesson() {
        val defaultComp = BleptComponent.SOCIAL_STUDIES
        val defaultDomain = SaliganContentCatalog.domainsForComponent(defaultComp).first()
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

        completedExitMessage.value = null
        editorStatusMessage.value = null
        lessonDraft.value = LessonDraftState(
            id = if (asDuplicate) "custom_lesson_${System.currentTimeMillis()}" else entity.id,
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
            validationError = null
        )
        editorMode.value = CustomContentEditorMode.LESSON_EDITOR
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

        startNewQuestion(
            presetComponent = draft.component,
            presetDomainId = draft.domainId,
            presetSubjectName = effectiveSubject,
            presetTopicId = draft.id,
            presetTosTopic = effectiveTopicName,
            returnToLessonEditor = true
        )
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
        val cleanSummary = draft.summary.trim().ifBlank {
            draft.overview.trim().ifBlank {
                cleanSections.firstOrNull()?.bulletPoints?.firstOrNull().orEmpty().ifBlank { cleanTitle }
            }
        }
        val cleanOverview = draft.overview.trim().ifBlank { cleanSummary }
        val cleanSubject = draft.subjectName.trim().ifBlank {
            SaliganContentCatalog.findDomain(draft.domainId)?.shortTitle ?: draft.component.shortTitle
        }
        val cleanTosTopic = draft.tosTopic.trim().ifBlank { cleanTitle }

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
            importedAt = System.currentTimeMillis()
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
            referenceHint = draft.referenceHint
        )

        val otherParsed = existingQuestions
            .filter { it.id != draft.editingId }
            .map { it.toParsedQuestion() }

        val allWarnings = ItemQualityChecker.check(
            lessons = emptyList(),
            questions = otherParsed + draftParsed
        )
        return allWarnings.filter { it.label == draftId || it.label.startsWith("Answer key") }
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
            estimatedMinutes = draft.estimatedMinutes
        )

        val customById = customQuestions.associateBy { it.id }
        val customParsed = customQuestions.map { it.toParsedQuestion() }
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
                    referenceHint = q.referenceHint
                )
            }

        val allQsForCheck = customParsed + catalogParsed
        val linkedCount = allQsForCheck.count { q ->
            q.topicId == parsedLesson.id ||
                (draft.title.isNotBlank() && q.tosTopic.equals(draft.title.trim(), ignoreCase = true))
        }
        val warnings = ItemQualityChecker.check(
            lessons = listOf(parsedLesson),
            questions = allQsForCheck
        ).filter { it.label == effectiveLabel }

        return warnings to linkedCount
    }

    private fun ImportedQuestionEntity.toParsedQuestion(): ParsedImportedQuestion {
        val parsedChoices = SaliganContentImporter.deserializeStringList(choicesJson)
        return ParsedImportedQuestion(
            id = id,
            domainId = domainId,
            topicId = topicId,
            componentName = componentName,
            subjectName = subjectName,
            tosTopic = tosTopic,
            stem = stem,
            choices = parsedChoices,
            correctIndex = correctIndex,
            rationale = rationale,
            difficulty = runCatching { QuestionDifficulty.valueOf(difficulty) }
                .getOrDefault(QuestionDifficulty.INTERMEDIATE),
            referenceHint = referenceHint
        )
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
