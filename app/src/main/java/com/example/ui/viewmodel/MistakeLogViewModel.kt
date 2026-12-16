package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.QuestionAttemptLogEntity
import com.example.data.repository.SaliganRepository
import com.example.domain.model.AssessmentMode
import com.example.domain.model.BleptComponent
import com.example.domain.model.MistakeReason
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MistakeReasonFilter(
    val label: String,
    val mappedReason: MistakeReason? = null
) {
    ALL("All"),
    CONCEPT_GAP("Concept gap", MistakeReason.CONCEPT_GAP),
    MISREAD("Misread", MistakeReason.MISREAD),
    CARELESS("Careless", MistakeReason.CARELESS),
    UNASSIGNED("Needs reason")
}

data class MistakeLogItem(
    val log: QuestionAttemptLogEntity,
    val component: BleptComponent,
    val subject: String,
    val topicTitle: String,
    val stem: String,
    val selectedAnswerDisplay: String,
    val correctAnswerDisplay: String,
    val rationale: String,
    val modeTitle: String,
    val reason: MistakeReason?
)

data class MistakeLogUiState(
    val allMistakeCount: Int = 0,
    val items: List<MistakeLogItem> = emptyList(),
    val selectedComponent: BleptComponent? = null,
    val selectedSubject: String? = null,
    val availableSubjects: List<String> = emptyList(),
    val selectedReasonFilter: MistakeReasonFilter = MistakeReasonFilter.ALL,
    val reasonCounts: Map<MistakeReason, Int> = emptyMap(),
    val unassignedCount: Int = 0
)

private data class MistakeFilterSelection(
    val component: BleptComponent? = null,
    val subject: String? = null,
    val reasonFilter: MistakeReasonFilter = MistakeReasonFilter.ALL
)

class MistakeLogViewModel(
    private val repository: SaliganRepository
) : ViewModel() {

    private val filterState = MutableStateFlow(MistakeFilterSelection())

    val uiState: StateFlow<MistakeLogUiState> = combine(
        repository.observeMistakeAttemptLogs(),
        filterState,
        repository.observeCustomContentRevision()
    ) { logs, filters, _ ->
        val enriched = logs.map { log -> enrichLog(log) }

        val catalogSubjectsForComponent = repository.allBleptDomains
            .filter { filters.component == null || it.component == filters.component }
            .map { it.shortTitle }
        val loggedSubjectsForComponent = enriched
            .filter { filters.component == null || it.component == filters.component }
            .map { it.subject }
        val availableSubjects = (loggedSubjectsForComponent + catalogSubjectsForComponent)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        val activeSubject = filters.subject?.takeIf { s ->
            availableSubjects.any { it.equals(s, ignoreCase = true) }
        }

        val reasonCounts = MistakeReason.entries.associateWith { reason ->
            enriched.count { it.reason == reason }
        }
        val unassignedCount = enriched.count { it.reason == null }

        val filtered = enriched.filter { item ->
            val componentMatch = filters.component == null || item.component == filters.component
            val subjectMatch = activeSubject == null || item.subject.equals(activeSubject, ignoreCase = true)
            val reasonMatch = when (filters.reasonFilter) {
                MistakeReasonFilter.ALL -> true
                MistakeReasonFilter.UNASSIGNED -> item.reason == null
                else -> item.reason == filters.reasonFilter.mappedReason
            }
            componentMatch && subjectMatch && reasonMatch
        }

        MistakeLogUiState(
            allMistakeCount = enriched.size,
            items = filtered,
            selectedComponent = filters.component,
            selectedSubject = activeSubject,
            availableSubjects = availableSubjects,
            selectedReasonFilter = filters.reasonFilter,
            reasonCounts = reasonCounts,
            unassignedCount = unassignedCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MistakeLogUiState()
    )

    fun setComponentFilter(component: BleptComponent?) {
        filterState.update { current ->
            val validSubjects = repository.allBleptDomains
                .filter { component == null || it.component == component }
                .map { it.shortTitle.lowercase() }
                .toSet()
            val nextSubject = if (current.subject != null && current.subject.lowercase() in validSubjects) {
                current.subject
            } else {
                null
            }
            current.copy(component = component, subject = nextSubject)
        }
    }

    fun setSubjectFilter(subject: String?) {
        filterState.update { it.copy(subject = subject) }
    }

    fun setReasonFilter(reasonFilter: MistakeReasonFilter) {
        filterState.update { it.copy(reasonFilter = reasonFilter) }
    }

    fun clearFilters() {
        filterState.value = MistakeFilterSelection()
    }

    fun saveMistakeReflection(logId: Long, reason: MistakeReason?, rememberRule: String) {
        viewModelScope.launch {
            repository.saveMistakeReflection(logId, reason, rememberRule)
        }
    }

    private fun enrichLog(log: QuestionAttemptLogEntity): MistakeLogItem {
        val question = SaliganContentCatalog.findQuestion(log.questionId)
        val resolvedDomainId = SaliganContentCatalog.resolveDomainId(
            log.domainId.ifBlank { question?.domainId.orEmpty() },
            log.topicId.ifBlank { question?.topicId.orEmpty() }
        )
        val domain = SaliganContentCatalog.findDomain(resolvedDomainId)
        val component = runCatching { BleptComponent.valueOf(log.component) }
            .getOrElse { domain?.component ?: BleptComponent.SOCIAL_STUDIES }
        val subject = log.subject.takeIf { it.isNotBlank() }
            ?: domain?.shortTitle
            ?: resolvedDomainId
        val topicTitle = SaliganContentCatalog.findTopic(log.topicId)?.title
            ?: log.topicId.ifBlank { subject }
        val letters = listOf("A", "B", "C", "D")
        val selectedChoiceText = log.selectedAnswer.takeIf { it.isNotBlank() }
            ?: question?.choices?.getOrNull(log.selectedIndex)
            ?: "Option ${log.selectedIndex + 1}"
        val selectedAnswerDisplay = "${letters.getOrElse(log.selectedIndex) { "" }}. $selectedChoiceText".trimStart('.', ' ')
        val correctChoiceText = question?.choices?.getOrNull(log.correctIndex)
            ?: "Option ${log.correctIndex + 1}"
        val correctAnswerDisplay = "${letters.getOrElse(log.correctIndex) { "" }}. $correctChoiceText".trimStart('.', ' ')
        val modeTitle = runCatching { AssessmentMode.valueOf(log.mode).title }
            .getOrDefault(log.mode)

        return MistakeLogItem(
            log = log,
            component = component,
            subject = subject,
            topicTitle = topicTitle,
            stem = question?.stem ?: "Question (${log.questionId})",
            selectedAnswerDisplay = selectedAnswerDisplay,
            correctAnswerDisplay = correctAnswerDisplay,
            rationale = question?.rationale.orEmpty(),
            modeTitle = modeTitle,
            reason = MistakeReason.fromRaw(log.mistakeReason)
        )
    }
}
