package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.QuestionAttemptLogEntity
import com.example.data.local.QuestionStatEntity
import com.example.data.repository.ExamAttemptSummary
import com.example.data.repository.SaliganRepository
import com.example.domain.model.AssessmentMode
import com.example.domain.model.BleptComponent
import com.example.domain.model.MistakeReason
import com.example.domain.model.MockExamPreset
import com.example.domain.model.Question
import com.example.domain.model.SyllabusDomain
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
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
    val customContentRevision: Int = 0,
    val importedQuestionsCount: Int = 0,
    val pendingImportedQuestionsCount: Int = 0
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
    val lockedQuestionIds: Set<String> = emptySet(),
    val revealedQuestionIds: Set<String> = emptySet(),
    val flaggedQuestionIds: Set<String> = emptySet(),
    val bookmarkedQuestionIds: Set<String> = emptySet(),
    val remainingSeconds: Int? = null,
    val totalDurationSeconds: Int? = null,
    val elapsedSeconds: Int = 0,
    val questionTimeSpentSeconds: Map<String, Int> = emptyMap(),
    val isPaused: Boolean = false,
    val drillStreak: Int = 0,
    val completedAttemptId: Long? = null
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentIndex)

    fun isQuestionLocked(questionId: String): Boolean = questionId in lockedQuestionIds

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
            customContentRevision = revision,
            importedQuestionsCount = SaliganContentCatalog.importedApprovedQuestions.size,
            pendingImportedQuestionsCount = SaliganContentCatalog.importedPendingQuestionCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AssessmentHubUiState(domains = repository.domains)
    )

    private val _sessionState = MutableStateFlow(ActiveSessionUiState())
    val sessionState: StateFlow<ActiveSessionUiState> = _sessionState.asStateFlow()

    private var timerJob: Job? = null
    private var activeQuestionStartedAtMs: Long = 0L
    private val accumulatedQuestionMs = mutableMapOf<String, Long>()
    private val loggedQuestionLogIds = mutableMapOf<String, Long>()
    private val pendingLogJobs = mutableListOf<Job>()

    fun observeAttemptById(attemptId: Long) = repository.observeExamAttemptById(attemptId)

    fun observeAttemptLogsByExamId(attemptId: Long): Flow<List<QuestionAttemptLogEntity>> =
        repository.observeQuestionAttemptLogsByExamId(attemptId)

    fun saveMistakeReflection(
        examAttemptId: Long,
        questionId: String,
        logId: Long?,
        reason: MistakeReason?,
        rememberRule: String
    ) {
        viewModelScope.launch {
            repository.saveMistakeReflectionForExamQuestion(
                examAttemptId = examAttemptId,
                questionId = questionId,
                logId = logId,
                reason = reason,
                rememberRule = rememberRule
            )
        }
    }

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
        onlyImported: Boolean = false,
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
            onlyImported -> {
                val imported = SaliganContentCatalog.importedApprovedQuestions
                if (imported.isEmpty()) {
                    scopedPool
                } else if (selectedAreaIds != null && selectedAreaIds.isNotEmpty()) {
                    val scopedIds = scopedPool.map { it.id }.toSet()
                    imported.filter { it.id in scopedIds }.ifEmpty { imported }
                } else {
                    imported
                }
            }
            onlyBookmarked -> scopedPool.filter { stats[it.id]?.isBookmarked == true }
                .ifEmpty { repository.allQuestions.filter { stats[it.id]?.isBookmarked == true } }
            onlyWeakest -> scopedPool.filter { stats[it.id]?.lastAnsweredCorrect == false }
                .ifEmpty { repository.allQuestions.filter { stats[it.id]?.lastAnsweredCorrect == false } }
            else -> scopedPool
        }.ifEmpty { repository.allQuestions }

        val targetSize = if (itemCount <= 0) pool.size else itemCount.coerceAtMost(pool.size)
        val selected = pool.shuffled(random).take(targetSize)
        val title = when {
            onlyImported -> "Imported Questions Drill"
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
        val selected = pool.shuffled(random).take(itemCount.coerceAtMost(pool.size))
        val domainLabel = domainId?.let { SaliganContentCatalog.findDomain(it)?.shortTitle } ?: "Comprehensive"
        startSession(
            mode = AssessmentMode.TOPIC_QUIZ,
            title = "$domainLabel Quiz (${selected.size} Items)",
            questions = selected,
            durationMinutes = null
        )
    }

    fun startFocusedQuiz(
        selectedAreaIds: Set<String>,
        itemCount: Int,
        onlyImported: Boolean = false
    ) {
        val pool = if (onlyImported) {
            val imported = SaliganContentCatalog.importedApprovedQuestions
            if (imported.isEmpty()) {
                SaliganContentCatalog.questionsForSelectedAreaIds(selectedAreaIds).ifEmpty { repository.allQuestions }
            } else if (selectedAreaIds.isNotEmpty()) {
                val scopedIds = SaliganContentCatalog.questionsForSelectedAreaIds(selectedAreaIds).map { it.id }.toSet()
                imported.filter { it.id in scopedIds }.ifEmpty { imported }
            } else {
                imported
            }
        } else {
            SaliganContentCatalog.questionsForSelectedAreaIds(selectedAreaIds)
                .ifEmpty { repository.allQuestions }
        }
        val targetSize = if (itemCount <= 0) pool.size else itemCount.coerceAtMost(pool.size)
        val selected = pool.shuffled(random).take(targetSize)
        val label = if (onlyImported) {
            "Imported Questions Quiz"
        } else {
            buildSelectionTitle(selectedAreaIds, "Quiz")
        }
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
        pendingLogJobs.clear()
        accumulatedQuestionMs.clear()
        loggedQuestionLogIds.clear()
        activeQuestionStartedAtMs = System.currentTimeMillis()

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
            lockedQuestionIds = emptySet(),
            revealedQuestionIds = emptySet(),
            flaggedQuestionIds = emptySet(),
            bookmarkedQuestionIds = bookmarkedIds,
            remainingSeconds = totalSeconds,
            totalDurationSeconds = totalSeconds,
            elapsedSeconds = 0,
            questionTimeSpentSeconds = emptyMap(),
            isPaused = false,
            drillStreak = 0,
            completedAttemptId = null
        )

        startTimerLoop()
    }

    private fun flushCurrentQuestionTime(nowMs: Long = System.currentTimeMillis()) {
        val current = _sessionState.value
        val q = current.currentQuestion ?: run {
            activeQuestionStartedAtMs = nowMs
            return
        }
        if (current.isActive && !current.isPaused && current.completedAttemptId == null && q.id !in current.lockedQuestionIds) {
            val delta = (nowMs - activeQuestionStartedAtMs).coerceAtLeast(0L)
            accumulatedQuestionMs[q.id] = (accumulatedQuestionMs[q.id] ?: 0L) + delta
        }
        activeQuestionStartedAtMs = nowMs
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
                val activeQ = current.currentQuestion
                val updatedTimes = if (activeQ != null && activeQ.id !in current.lockedQuestionIds) {
                    val prev = current.questionTimeSpentSeconds[activeQ.id] ?: 0
                    current.questionTimeSpentSeconds + (activeQ.id to (prev + 1))
                } else {
                    current.questionTimeSpentSeconds
                }

                val currentRemaining = current.remainingSeconds
                if (currentRemaining != null) {
                    val nextRemaining = (currentRemaining - 1).coerceAtLeast(0)
                    _sessionState.update {
                        it.copy(
                            elapsedSeconds = nextElapsed,
                            remainingSeconds = nextRemaining,
                            questionTimeSpentSeconds = updatedTimes
                        )
                    }
                    if (nextRemaining == 0) {
                        submitAssessment()
                        break
                    }
                } else {
                    _sessionState.update {
                        it.copy(
                            elapsedSeconds = nextElapsed,
                            questionTimeSpentSeconds = updatedTimes
                        )
                    }
                }
            }
        }
    }

    fun selectAnswer(questionId: String, displayChoiceIndex: Int) {
        val current = _sessionState.value
        if (!current.isActive || current.completedAttemptId != null) return
        if (questionId in current.lockedQuestionIds || questionId in current.revealedQuestionIds) return

        val question = current.questions.firstOrNull { it.id == questionId } ?: return
        val displayOrder = current.displayOrderFor(question)
        val originalIndex = displayOrder.getOrElse(displayChoiceIndex) { displayChoiceIndex }
        if (originalIndex !in question.choices.indices) return

        if (current.mode == AssessmentMode.PRACTICE_DRILL) {
            gradeAndLockAnswer(
                current = current,
                question = question,
                selectedOriginalIndex = originalIndex,
                revealRationale = false
            )
            return
        }

        _sessionState.update { state ->
            if (questionId in state.lockedQuestionIds || questionId in state.revealedQuestionIds) {
                state
            } else {
                state.copy(selectedAnswers = state.selectedAnswers + (questionId to originalIndex))
            }
        }
    }

    fun lockAnswer(questionId: String) {
        val current = _sessionState.value
        if (!current.isActive || current.completedAttemptId != null) return
        if (questionId in current.lockedQuestionIds) return

        val selectedOriginalIndex = current.selectedAnswers[questionId] ?: return
        val question = current.questions.firstOrNull { it.id == questionId } ?: return

        gradeAndLockAnswer(
            current = current,
            question = question,
            selectedOriginalIndex = selectedOriginalIndex,
            revealRationale = current.mode == AssessmentMode.PRACTICE_DRILL
        )
    }

    private fun gradeAndLockAnswer(
        current: ActiveSessionUiState,
        question: Question,
        selectedOriginalIndex: Int,
        revealRationale: Boolean
    ) {
        val questionId = question.id
        flushCurrentQuestionTime()
        val accumulatedSeconds = ((accumulatedQuestionMs[questionId] ?: 0L) / 1000L).toInt()
        val tickedSeconds = current.questionTimeSpentSeconds[questionId] ?: 0
        val timeSpentSeconds = maxOf(1, accumulatedSeconds, tickedSeconds)
        val isCorrect = selectedOriginalIndex == question.correctIndex

        var didLock = false
        _sessionState.update { state ->
            if (questionId in state.lockedQuestionIds) {
                state
            } else {
                didLock = true
                state.copy(
                    selectedAnswers = state.selectedAnswers + (questionId to selectedOriginalIndex),
                    lockedQuestionIds = state.lockedQuestionIds + questionId,
                    revealedQuestionIds = if (revealRationale) {
                        state.revealedQuestionIds + questionId
                    } else {
                        state.revealedQuestionIds
                    },
                    drillStreak = if (state.mode == AssessmentMode.PRACTICE_DRILL) {
                        if (isCorrect) state.drillStreak + 1 else 0
                    } else {
                        state.drillStreak
                    },
                    questionTimeSpentSeconds = state.questionTimeSpentSeconds + (questionId to timeSpentSeconds)
                )
            }
        }

        if (!didLock) return

        val logJob = viewModelScope.launch {
            repository.recordQuestionResult(question, isCorrect)
            val logId = repository.logQuestionAttempt(
                question = question,
                mode = current.mode,
                selectedIndex = selectedOriginalIndex,
                timeSpentSeconds = timeSpentSeconds
            )
            loggedQuestionLogIds[questionId] = logId
        }
        pendingLogJobs.add(logJob)
    }

    fun viewRationale(questionId: String) {
        val current = _sessionState.value
        if (!current.isActive || current.completedAttemptId != null) return

        if (questionId in current.lockedQuestionIds) {
            _sessionState.update { state ->
                val updatedRevealed = if (questionId in state.revealedQuestionIds) {
                    state.revealedQuestionIds - questionId
                } else {
                    state.revealedQuestionIds + questionId
                }
                state.copy(revealedQuestionIds = updatedRevealed)
            }
            return
        }

        val selected = current.selectedAnswers[questionId]
        if (selected != null) {
            val question = current.questions.firstOrNull { it.id == questionId } ?: return
            gradeAndLockAnswer(
                current = current,
                question = question,
                selectedOriginalIndex = selected,
                revealRationale = true
            )
        } else {
            flushCurrentQuestionTime()
            _sessionState.update { state ->
                state.copy(
                    lockedQuestionIds = state.lockedQuestionIds + questionId,
                    revealedQuestionIds = state.revealedQuestionIds + questionId
                )
            }
        }
    }

    fun goToQuestion(index: Int) {
        flushCurrentQuestionTime()
        _sessionState.update { state ->
            if (index in state.questions.indices) state.copy(currentIndex = index) else state
        }
    }

    fun nextQuestion() {
        flushCurrentQuestionTime()
        _sessionState.update { state ->
            val next = (state.currentIndex + 1).coerceAtMost(state.questions.lastIndex.coerceAtLeast(0))
            state.copy(currentIndex = next)
        }
    }

    fun previousQuestion() {
        flushCurrentQuestionTime()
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
        val currentlyPaused = _sessionState.value.isPaused
        if (!currentlyPaused) {
            flushCurrentQuestionTime()
        } else {
            activeQuestionStartedAtMs = System.currentTimeMillis()
        }
        _sessionState.update { it.copy(isPaused = !it.isPaused) }
    }

    fun submitAssessment() {
        val current = _sessionState.value
        if (!current.isActive || current.completedAttemptId != null) return
        flushCurrentQuestionTime()
        timerJob?.cancel()

        val finalTimeByQuestion = buildMap {
            current.questions.forEach { q ->
                if (current.selectedAnswers[q.id] != null) {
                    val accSec = ((accumulatedQuestionMs[q.id] ?: 0L) / 1000L).toInt()
                    val tickSec = current.questionTimeSpentSeconds[q.id] ?: 0
                    put(q.id, maxOf(1, accSec, tickSec))
                }
            }
        }
        val jobsSnapshot = pendingLogJobs.toList()

        viewModelScope.launch {
            jobsSnapshot.forEach { it.join() }
            val attemptId = repository.saveExamAttempt(
                mode = current.mode,
                title = current.title,
                questions = current.questions,
                selectedAnswers = current.selectedAnswers,
                elapsedSeconds = current.elapsedSeconds,
                questionTimeSpentSeconds = finalTimeByQuestion,
                alreadyLoggedQuestionLogIds = loggedQuestionLogIds.toMap()
            )
            _sessionState.update {
                it.copy(
                    isActive = false,
                    lockedQuestionIds = it.lockedQuestionIds + it.selectedAnswers.keys,
                    completedAttemptId = attemptId
                )
            }
        }
    }

    fun abandonSession() {
        timerJob?.cancel()
        pendingLogJobs.clear()
        accumulatedQuestionMs.clear()
        loggedQuestionLogIds.clear()
        _sessionState.value = ActiveSessionUiState()
    }

    fun clearCompletedNavigation() {
        _sessionState.update { it.copy(completedAttemptId = null) }
    }
}
