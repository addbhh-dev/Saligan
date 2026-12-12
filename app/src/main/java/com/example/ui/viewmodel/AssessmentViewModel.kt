package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.QuestionStatEntity
import com.example.data.repository.ExamAttemptSummary
import com.example.data.repository.SaliganRepository
import com.example.domain.model.AssessmentMode
import com.example.domain.model.BleptComponent
import com.example.domain.model.MockExamPreset
import com.example.domain.model.Question
import com.example.domain.model.SyllabusDomain
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class AssessmentHubUiState(
    val domains: List<SyllabusDomain> = emptyList(),
    val questionStats: Map<String, QuestionStatEntity> = emptyMap(),
    val bookmarkedQuestionsCount: Int = 0,
    val weakQuestionsCount: Int = 0,
    val attempts: List<ExamAttemptSummary> = emptyList(),
    val practiceSelectedIds: Set<String> = emptySet(),
    val quizSelectedIds: Set<String> = emptySet(),
    val mockSelectedIds: Set<String> = SaliganContentCatalog.tosSubjectAreas.map { it.id }.toSet(),
    val customContentRevision: Int = 0
) {
    fun selectedIdsFor(mode: AssessmentMode): Set<String> = when (mode) {
        AssessmentMode.PRACTICE_DRILL -> practiceSelectedIds
        AssessmentMode.TOPIC_QUIZ -> quizSelectedIds
        AssessmentMode.MOCK_EXAM -> mockSelectedIds
    }
}

data class ActiveSessionUiState(
    val isActive: Boolean = false,
    val mode: AssessmentMode = AssessmentMode.PRACTICE_DRILL,
    val title: String = "",
    val questions: List<Question> = emptyList(),
    val shuffledChoiceIndicesByQuestionId: Map<String, List<Int>> = emptyMap(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = emptyMap(),
    val revealedQuestionIds: Set<String> = emptySet(),
    val flaggedQuestionIds: Set<String> = emptySet(),
    val bookmarkedQuestionIds: Set<String> = emptySet(),
    val remainingSeconds: Int? = null,
    val totalDurationSeconds: Int? = null,
    val elapsedSeconds: Int = 0,
    val isPaused: Boolean = false,
    val drillStreak: Int = 0,
    val completedAttemptId: Long? = null
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentIndex)

    fun displayOrderFor(question: Question): List<Int> {
        val mapped = shuffledChoiceIndicesByQuestionId[question.id]
        return if (mapped != null && mapped.size == question.choices.size) {
            mapped
        } else {
            question.choices.indices.toList()
        }
    }
}

class AssessmentViewModel(
    private val repository: SaliganRepository,
    private val random: Random = Random.Default
) : ViewModel() {

    val hubState: StateFlow<AssessmentHubUiState> = combine(
        repository.observeQuestionStatsMap(),
        repository.observeExamAttempts(),
        repository.observeSettings(),
        repository.observeCustomContentRevision()
    ) { stats, attempts, settings, revision ->
        val bookmarked = stats.values.count { it.isBookmarked }
        val weak = stats.values.count { it.lastAnsweredCorrect == false }
        AssessmentHubUiState(
            domains = repository.domains,
            questionStats = stats,
            bookmarkedQuestionsCount = bookmarked,
            weakQuestionsCount = weak,
            attempts = attempts,
            practiceSelectedIds = repository.selectedAreaIdsForMode(settings, AssessmentMode.PRACTICE_DRILL),
            quizSelectedIds = repository.selectedAreaIdsForMode(settings, AssessmentMode.TOPIC_QUIZ),
            mockSelectedIds = repository.selectedAreaIdsForMode(settings, AssessmentMode.MOCK_EXAM),
            customContentRevision = revision
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AssessmentHubUiState(domains = repository.domains)
    )

    private val _sessionState = MutableStateFlow(ActiveSessionUiState())
    val sessionState: StateFlow<ActiveSessionUiState> = _sessionState.asStateFlow()

    private var timerJob: Job? = null

    fun observeAttemptById(attemptId: Long) = repository.observeExamAttemptById(attemptId)

    fun computeMockWeightedSummary(attempt: ExamAttemptSummary) =
        repository.computeMockWeightedSummary(attempt)

    fun toggleComponentAll(mode: AssessmentMode, component: BleptComponent) {
        val componentIds = SaliganContentCatalog.subjectAreasForComponent(component).map { it.id }.toSet()
        val current = hubState.value.selectedIdsFor(mode)
        val allSelected = componentIds.isNotEmpty() && componentIds.all { it in current }
        val updated = if (allSelected) current - componentIds else current + componentIds
        viewModelScope.launch {
            repository.saveModeSelection(mode, updated)
        }
    }

    fun toggleSubjectArea(mode: AssessmentMode, areaId: String) {
        val current = hubState.value.selectedIdsFor(mode)
        val updated = if (areaId in current) current - areaId else current + areaId
        viewModelScope.launch {
            repository.saveModeSelection(mode, updated)
        }
    }

    fun selectAllForMode(mode: AssessmentMode) {
        val allIds = SaliganContentCatalog.tosSubjectAreas.map { it.id }.toSet()
        viewModelScope.launch {
            repository.saveModeSelection(mode, allIds)
        }
    }

    fun clearSelectionForMode(mode: AssessmentMode) {
        viewModelScope.launch {
            repository.saveModeSelection(mode, emptySet())
        }
    }

    fun startPracticeDrill(
        domainId: String? = null,
        topicId: String? = null,
        selectedAreaIds: Set<String>? = null,
        onlyBookmarked: Boolean = false,
        onlyWeakest: Boolean = false,
        itemCount: Int = 15
    ) {
        val stats = hubState.value.questionStats
        val scopedPool = when {
            topicId != null -> SaliganContentCatalog.questionsForTopic(topicId)
            domainId != null -> SaliganContentCatalog.questionsForDomain(domainId)
            selectedAreaIds != null && selectedAreaIds.isNotEmpty() ->
                SaliganContentCatalog.questionsForSelectedAreaIds(selectedAreaIds)
            else -> repository.allQuestions
        }

        val pool = when {
            onlyBookmarked -> scopedPool.filter { stats[it.id]?.isBookmarked == true }
                .ifEmpty { repository.allQuestions.filter { stats[it.id]?.isBookmarked == true } }
            onlyWeakest -> scopedPool.filter { stats[it.id]?.lastAnsweredCorrect == false }
                .ifEmpty { repository.allQuestions.filter { stats[it.id]?.lastAnsweredCorrect == false } }
            else -> scopedPool
        }.ifEmpty { repository.allQuestions }

        val targetSize = if (itemCount <= 0) pool.size else itemCount.coerceAtMost(pool.size)
        val selected = pool.shuffled().take(targetSize)
        val title = when {
            topicId != null -> SaliganContentCatalog.findTopic(topicId)?.title ?: "Topic Drill"
            domainId != null -> "${SaliganContentCatalog.findDomain(domainId)?.shortTitle ?: "Domain"} Drill"
            onlyBookmarked -> "Bookmarked Items Drill"
            onlyWeakest -> "Weakest Items Drill"
            selectedAreaIds != null && selectedAreaIds.isNotEmpty() ->
                buildSelectionTitle(selectedAreaIds, "Practice Drill")
            else -> "Mixed BLEPT Drill"
        }

        startSession(
            mode = AssessmentMode.PRACTICE_DRILL,
            title = title,
            questions = selected,
            durationMinutes = null
        )
    }

    fun startFocusedQuiz(domainId: String?, itemCount: Int) {
        val pool = if (domainId != null) {
            SaliganContentCatalog.questionsForDomain(domainId)
        } else {
            repository.allQuestions
        }
        val selected = pool.shuffled().take(itemCount.coerceAtMost(pool.size))
        val domainLabel = domainId?.let { SaliganContentCatalog.findDomain(it)?.shortTitle } ?: "Comprehensive"
        startSession(
            mode = AssessmentMode.TOPIC_QUIZ,
            title = "$domainLabel Quiz (${selected.size} Items)",
            questions = selected,
            durationMinutes = null
        )
    }

    fun startFocusedQuiz(selectedAreaIds: Set<String>, itemCount: Int) {
        val pool = SaliganContentCatalog.questionsForSelectedAreaIds(selectedAreaIds)
            .ifEmpty { repository.allQuestions }
        val selected = pool.shuffled().take(itemCount.coerceAtMost(pool.size))
        val label = buildSelectionTitle(selectedAreaIds, "Quiz")
        startSession(
            mode = AssessmentMode.TOPIC_QUIZ,
            title = "$label (${selected.size} Items)",
            questions = selected,
            durationMinutes = null
        )
    }

    fun startMockExam(
        preset: MockExamPreset,
        selectedAreaIds: Set<String> = hubState.value.mockSelectedIds
    ) {
        val selected = buildTosWeightedMockQuestions(
            targetCount = preset.questionCount,
            selectedAreaIds = selectedAreaIds
        )
        val selectionNote = buildSelectionTitle(selectedAreaIds, "")
        val sessionTitle = if (selectionNote.isBlank() || selectedAreaIds.size == SaliganContentCatalog.tosSubjectAreas.size) {
            preset.title
        } else {
            "${preset.title} • $selectionNote"
        }
        startSession(
            mode = AssessmentMode.MOCK_EXAM,
            title = sessionTitle,
            questions = selected,
            durationMinutes = preset.durationMinutes
        )
    }

    private fun buildSelectionTitle(selectedAreaIds: Set<String>, suffix: String): String {
        val allAreas = SaliganContentCatalog.tosSubjectAreas
        if (selectedAreaIds.isEmpty() || selectedAreaIds.size == allAreas.size) {
            return if (suffix.isEmpty()) "All BLEPT" else "Comprehensive $suffix"
        }
        val selectedAreas = allAreas.filter { it.id in selectedAreaIds }
        if (selectedAreas.size == 1) {
            val single = selectedAreas.first()
            return if (suffix.isEmpty()) single.title else "${single.title} $suffix"
        }
        val matchedComponents = BleptComponent.entries.filter { comp ->
            val compIds = SaliganContentCatalog.subjectAreasForComponent(comp).map { it.id }.toSet()
            compIds.isNotEmpty() && compIds.all { it in selectedAreaIds } &&
                selectedAreas.all { it.component == comp }
        }
        if (matchedComponents.size == 1) {
            val compName = matchedComponents.first().shortTitle
            return if (suffix.isEmpty()) compName else "$compName $suffix"
        }
        return if (suffix.isEmpty()) "${selectedAreas.size} Subjects" else "${selectedAreas.size} Subjects $suffix"
    }

    private fun buildTosWeightedMockQuestions(
        targetCount: Int,
        selectedAreaIds: Set<String>
    ): List<Question> {
        val effectivePool = SaliganContentCatalog.questionsForMockExamPool(selectedAreaIds)
        val actualTarget = targetCount.coerceAtMost(effectivePool.size)
        if (actualTarget <= 0) return emptyList()

        val chosen = mutableListOf<Question>()
        val usedIds = mutableSetOf<String>()

        val areas = if (selectedAreaIds.isEmpty()) {
            SaliganContentCatalog.tosSubjectAreas
        } else {
            SaliganContentCatalog.tosSubjectAreas.filter { it.id in selectedAreaIds }
                .ifEmpty { SaliganContentCatalog.tosSubjectAreas }
        }

        val activeComponents = areas.map { it.component }.distinct()
        val totalComponentShare = activeComponents.sumOf { it.examSharePercent }.coerceAtLeast(1)

        // Allocate component quotas proportionally to examSharePercent (sum == actualTarget)
        val rawCompQuotas = activeComponents.associateWith { comp ->
            (comp.examSharePercent.toDouble() / totalComponentShare) * actualTarget
        }
        val compQuotas = activeComponents.associateWith { comp ->
            rawCompQuotas.getValue(comp).toInt()
        }.toMutableMap()
        var compRemainder = actualTarget - compQuotas.values.sum()
        val compSortedByFrac = activeComponents.sortedByDescending { comp ->
            rawCompQuotas.getValue(comp) - compQuotas.getValue(comp)
        }
        for (comp in compSortedByFrac) {
            if (compRemainder <= 0) break
            compQuotas[comp] = compQuotas.getValue(comp) + 1
            compRemainder--
        }

        for (component in activeComponents) {
            val compQuota = compQuotas.getValue(component)
            if (compQuota <= 0) continue

            val compAreas = areas.filter { it.component == component }
            val totalDomainWeight = compAreas.sumOf {
                SaliganContentCatalog.findDomain(it.domainId)?.tosWeightPercent ?: 10
            }.coerceAtLeast(1)

            val rawAreaQuotas = compAreas.associateWith { area ->
                val w = SaliganContentCatalog.findDomain(area.domainId)?.tosWeightPercent ?: 10
                (w.toDouble() / totalDomainWeight) * compQuota
            }
            val areaQuotas = compAreas.associateWith { area ->
                rawAreaQuotas.getValue(area).toInt()
            }.toMutableMap()
            var areaRemainder = compQuota - areaQuotas.values.sum()
            val areaSortedByFrac = compAreas.sortedByDescending { area ->
                rawAreaQuotas.getValue(area) - areaQuotas.getValue(area)
            }
            for (area in areaSortedByFrac) {
                if (areaRemainder <= 0) break
                areaQuotas[area] = areaQuotas.getValue(area) + 1
                areaRemainder--
            }

            var pickedInComponent = 0
            for (area in compAreas) {
                val domainQuota = areaQuotas.getValue(area)
                if (domainQuota <= 0) continue
                val picked = SaliganContentCatalog.questionsForSubjectArea(area)
                    .filterNot { SaliganContentCatalog.isSupplementaryTopic(it.topicId) }
                    .filterNot { it.id in usedIds }
                    .shuffled(random)
                    .take(domainQuota)
                picked.forEach { q ->
                    if (chosen.size < actualTarget) {
                        chosen.add(q)
                        usedIds.add(q.id)
                        pickedInComponent++
                    }
                }
            }

            // Backfill component shortfall (e.g., PE-E or SS-A empty domains) within the same component
            val compShortfall = (compQuota - pickedInComponent).coerceAtMost(actualTarget - chosen.size)
            if (compShortfall > 0) {
                val sameComponentExtras = effectivePool
                    .filter { q ->
                        q.id !in usedIds &&
                            SaliganContentCatalog.findDomain(
                                SaliganContentCatalog.resolveDomainId(q.domainId, q.topicId)
                            )?.component == component
                    }
                    .shuffled(random)
                    .take(compShortfall)
                sameComponentExtras.forEach { q ->
                    chosen.add(q)
                    usedIds.add(q.id)
                }
            }
        }

        if (chosen.size < actualTarget) {
            val remaining = effectivePool
                .filterNot { it.id in usedIds }
                .shuffled(random)
                .take(actualTarget - chosen.size)
            chosen.addAll(remaining)
        }

        return chosen.take(actualTarget).shuffled(random)
    }

    private fun startSession(
        mode: AssessmentMode,
        title: String,
        questions: List<Question>,
        durationMinutes: Int?
    ) {
        timerJob?.cancel()
        val bookmarkedIds = hubState.value.questionStats
            .filterValues { it.isBookmarked }
            .keys

        val shuffledChoicesMap = questions.associate { q ->
            q.id to q.choices.indices.toList().shuffled(random)
        }
        val totalSeconds = durationMinutes?.times(60)
        _sessionState.value = ActiveSessionUiState(
            isActive = true,
            mode = mode,
            title = title,
            questions = questions,
            shuffledChoiceIndicesByQuestionId = shuffledChoicesMap,
            currentIndex = 0,
            selectedAnswers = emptyMap(),
            revealedQuestionIds = emptySet(),
            flaggedQuestionIds = emptySet(),
            bookmarkedQuestionIds = bookmarkedIds,
            remainingSeconds = totalSeconds,
            totalDurationSeconds = totalSeconds,
            elapsedSeconds = 0,
            isPaused = false,
            drillStreak = 0,
            completedAttemptId = null
        )

        startTimerLoop()
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _sessionState.value
                if (!current.isActive || current.completedAttemptId != null) break
                if (current.isPaused) continue

                val nextElapsed = current.elapsedSeconds + 1
                val currentRemaining = current.remainingSeconds
                if (currentRemaining != null) {
                    val nextRemaining = (currentRemaining - 1).coerceAtLeast(0)
                    _sessionState.update {
                        it.copy(elapsedSeconds = nextElapsed, remainingSeconds = nextRemaining)
                    }
                    if (nextRemaining == 0) {
                        submitAssessment()
                        break
                    }
                } else {
                    _sessionState.update { it.copy(elapsedSeconds = nextElapsed) }
                }
            }
        }
    }

    fun selectAnswer(questionId: String, displayChoiceIndex: Int) {
        val current = _sessionState.value
        val question = current.questions.firstOrNull { it.id == questionId } ?: return
        val displayOrder = current.displayOrderFor(question)
        val originalIndex = displayOrder.getOrElse(displayChoiceIndex) { displayChoiceIndex }
        if (originalIndex !in question.choices.indices) return

        if (current.mode == AssessmentMode.PRACTICE_DRILL) {
            if (questionId in current.revealedQuestionIds) return
            val isCorrect = originalIndex == question.correctIndex
            _sessionState.update { state ->
                state.copy(
                    selectedAnswers = state.selectedAnswers + (questionId to originalIndex),
                    revealedQuestionIds = state.revealedQuestionIds + questionId,
                    drillStreak = if (isCorrect) state.drillStreak + 1 else 0
                )
            }
            viewModelScope.launch {
                repository.recordQuestionResult(question, isCorrect)
            }
        } else {
            _sessionState.update { state ->
                state.copy(selectedAnswers = state.selectedAnswers + (questionId to originalIndex))
            }
        }
    }

    fun goToQuestion(index: Int) {
        _sessionState.update { state ->
            if (index in state.questions.indices) state.copy(currentIndex = index) else state
        }
    }

    fun nextQuestion() {
        _sessionState.update { state ->
            val next = (state.currentIndex + 1).coerceAtMost(state.questions.lastIndex.coerceAtLeast(0))
            state.copy(currentIndex = next)
        }
    }

    fun previousQuestion() {
        _sessionState.update { state ->
            val prev = (state.currentIndex - 1).coerceAtLeast(0)
            state.copy(currentIndex = prev)
        }
    }

    fun toggleFlagQuestion(questionId: String) {
        _sessionState.update { state ->
            val updated = if (questionId in state.flaggedQuestionIds) {
                state.flaggedQuestionIds - questionId
            } else {
                state.flaggedQuestionIds + questionId
            }
            state.copy(flaggedQuestionIds = updated)
        }
    }

    fun toggleBookmarkQuestion(question: Question) {
        _sessionState.update { state ->
            val updated = if (question.id in state.bookmarkedQuestionIds) {
                state.bookmarkedQuestionIds - question.id
            } else {
                state.bookmarkedQuestionIds + question.id
            }
            state.copy(bookmarkedQuestionIds = updated)
        }
        viewModelScope.launch {
            repository.toggleQuestionBookmark(question.id, question.domainId)
        }
    }

    fun toggleBookmarkById(questionId: String, domainId: String) {
        viewModelScope.launch {
            repository.toggleQuestionBookmark(questionId, domainId)
        }
    }

    fun togglePause() {
        _sessionState.update { it.copy(isPaused = !it.isPaused) }
    }

    fun submitAssessment() {
        val current = _sessionState.value
        if (!current.isActive || current.completedAttemptId != null) return
        timerJob?.cancel()

        viewModelScope.launch {
            val attemptId = repository.saveExamAttempt(
                mode = current.mode,
                title = current.title,
                questions = current.questions,
                selectedAnswers = current.selectedAnswers,
                elapsedSeconds = current.elapsedSeconds
            )
            _sessionState.update {
                it.copy(isActive = false, completedAttemptId = attemptId)
            }
        }
    }

    fun abandonSession() {
        timerJob?.cancel()
        _sessionState.value = ActiveSessionUiState()
    }

    fun clearCompletedNavigation() {
        _sessionState.update { it.copy(completedAttemptId = null) }
    }
}
