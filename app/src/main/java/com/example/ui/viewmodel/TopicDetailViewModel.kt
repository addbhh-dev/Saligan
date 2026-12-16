package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.SourceFolderStore
import com.example.data.local.TopicProgressEntity
import com.example.data.repository.SaliganRepository
import com.example.domain.ai.TopicDeepSynthesisBrief
import com.example.domain.ai.TopicDeepSynthesisEngine
import com.example.domain.analysis.IntegratedTopicResources
import com.example.domain.analysis.LearningResourceIntegrator
import com.example.domain.model.Question
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TopicDetailUiState(
    val topic: SyllabusTopic? = null,
    val domain: SyllabusDomain? = null,
    val progress: TopicProgressEntity? = null,
    val questionCountForTopic: Int = 0,
    val checkQuestionsForTopic: List<Question> = emptyList(),
    val integratedResources: IntegratedTopicResources = IntegratedTopicResources(),
    val deepSynthesis: TopicDeepSynthesisBrief? = null,
    val isSynthesizing: Boolean = false,
    val synthesisError: String? = null
)

private data class SynthesisOverlayState(
    val briefsByTopic: Map<String, TopicDeepSynthesisBrief> = emptyMap(),
    val loadingTopicId: String? = null,
    val errorsByTopic: Map<String, String> = emptyMap()
)

class TopicDetailViewModel(
    private val repository: SaliganRepository,
    private val synthesisEngine: TopicDeepSynthesisEngine = TopicDeepSynthesisEngine()
) : ViewModel() {

    private val currentTopicId = MutableStateFlow<String?>(null)
    private val synthesisState = MutableStateFlow(SynthesisOverlayState())

    @Suppress("OPT_IN_USAGE")
    val uiState: StateFlow<TopicDetailUiState> = currentTopicId
        .flatMapLatest { topicId ->
            if (topicId == null) {
                flowOf(TopicDetailUiState())
            } else {
                val baseFlow = combine(
                    repository.observeTopicProgress(topicId),
                    repository.observeCustomContentRevision(),
                    repository.observeImportedSources(),
                    repository.observeSavedPdfs()
                ) { progress, _, importedSources, savedPdfs ->
                    Triple(progress, importedSources, savedPdfs)
                }

                val secondaryFlow = combine(
                    repository.observeImportedLessons(),
                    repository.observeMistakeAttemptLogs(),
                    synthesisState
                ) { importedLessons, mistakeLogs, overlay ->
                    Triple(importedLessons, mistakeLogs, overlay)
                }

                combine(baseFlow, secondaryFlow) { base, secondary ->
                    val (progress, importedSources, savedPdfs) = base
                    val (importedLessons, mistakeLogs, overlay) = secondary

                    val catalogTopic = SaliganContentCatalog.findTopic(topicId)
                    val importedPreview = if (catalogTopic == null) {
                        repository.getImportedLessonPreviewTopic(topicId)
                    } else {
                        null
                    }
                    val resolvedTopic = LearningResourceIntegrator.resolveEnrichedTopic(
                        topicId = topicId,
                        catalogTopic = catalogTopic,
                        importedPreview = importedPreview
                    )
                    val resolvedDomain = resolvedTopic?.let { SaliganContentCatalog.findDomain(it.domainId) }
                    val questions = SaliganContentCatalog.questionsForTopic(topicId)

                    val integrated = if (resolvedTopic != null) {
                        LearningResourceIntegrator.integrateResources(
                            topic = resolvedTopic,
                            domain = resolvedDomain,
                            allCuratedSources = repository.allSources,
                            importedSources = importedSources,
                            savedPdfs = savedPdfs,
                            importedLessons = importedLessons,
                            sourceFolderResolver = { src ->
                                repository.sourceFolderStore?.resolveSourceFolder(src)
                                    ?: SourceFolderStore.inferFromText(src.title)
                            },
                            pdfFolderResolver = { pdf ->
                                repository.sourceFolderStore?.resolveSavedPdfFolder(pdf)
                                    ?: SourceFolderStore.inferFromText(pdf.title)
                            },
                            topicQuestions = questions,
                            mistakeLogs = mistakeLogs
                        )
                    } else {
                        IntegratedTopicResources()
                    }

                    TopicDetailUiState(
                        topic = resolvedTopic,
                        domain = resolvedDomain,
                        progress = progress,
                        questionCountForTopic = questions.size,
                        checkQuestionsForTopic = questions,
                        integratedResources = integrated,
                        deepSynthesis = overlay.briefsByTopic[topicId],
                        isSynthesizing = overlay.loadingTopicId == topicId,
                        synthesisError = overlay.errorsByTopic[topicId]
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TopicDetailUiState()
        )

    fun loadTopic(topicId: String) {
        if (currentTopicId.value != topicId) {
            currentTopicId.value = topicId
            viewModelScope.launch {
                repository.markTopicVisited(topicId)
                if (!synthesisState.value.briefsByTopic.containsKey(topicId)) {
                    val cachedJson = repository.loadCachedDeepSynthesisJson(topicId)
                    val cachedBrief = TopicDeepSynthesisEngine.deserializeBrief(cachedJson)
                    if (cachedBrief != null) {
                        synthesisState.update { state ->
                            state.copy(briefsByTopic = state.briefsByTopic + (topicId to cachedBrief))
                        }
                    }
                }
            }
        }
    }

    fun synthesizeDeepAnalysis() {
        val snapshot = uiState.value
        val topic = snapshot.topic ?: return
        val targetTopicId = currentTopicId.value ?: topic.id
        if (synthesisState.value.loadingTopicId == targetTopicId) return

        synthesisState.update { state ->
            state.copy(
                loadingTopicId = targetTopicId,
                errorsByTopic = state.errorsByTopic - targetTopicId
            )
        }

        viewModelScope.launch {
            val result = synthesisEngine.synthesizeTopic(
                topic = topic,
                domain = snapshot.domain,
                resources = snapshot.integratedResources,
                topicQuestions = snapshot.checkQuestionsForTopic
            )
            result.onSuccess { brief ->
                repository.saveCachedDeepSynthesisJson(
                    targetTopicId,
                    TopicDeepSynthesisEngine.serializeBrief(brief)
                )
                synthesisState.update { state ->
                    state.copy(
                        loadingTopicId = if (state.loadingTopicId == targetTopicId) null else state.loadingTopicId,
                        briefsByTopic = state.briefsByTopic + (targetTopicId to brief),
                        errorsByTopic = state.errorsByTopic - targetTopicId
                    )
                }
            }.onFailure { err ->
                synthesisState.update { state ->
                    state.copy(
                        loadingTopicId = if (state.loadingTopicId == targetTopicId) null else state.loadingTopicId,
                        errorsByTopic = state.errorsByTopic + (
                            targetTopicId to (err.localizedMessage ?: "Failed to generate deep brief.")
                            )
                    )
                }
            }
        }
    }

    fun dismissSynthesisError() {
        val topicId = currentTopicId.value ?: return
        synthesisState.update { state ->
            state.copy(errorsByTopic = state.errorsByTopic - topicId)
        }
    }

    fun toggleReviewed() {
        val topicId = currentTopicId.value ?: return
        viewModelScope.launch {
            repository.toggleTopicReviewed(topicId)
        }
    }

    fun toggleBookmark() {
        val topicId = currentTopicId.value ?: return
        viewModelScope.launch {
            repository.toggleTopicBookmark(topicId)
        }
    }

    fun savePersonalNote(note: String) {
        val topicId = currentTopicId.value ?: return
        viewModelScope.launch {
            repository.savePersonalNote(topicId, note)
        }
    }

    fun appendToPersonalNote(extra: String) {
        val topicId = currentTopicId.value ?: return
        val addition = extra.trim()
        if (addition.isEmpty()) return
        viewModelScope.launch {
            val current = uiState.value.progress?.personalNote.orEmpty().trim()
            val combined = if (current.isEmpty()) addition else "$current\n\n$addition"
            repository.savePersonalNote(topicId, combined)
        }
    }

    fun saveScrollPosition(index: Int, offset: Int) {
        val topicId = currentTopicId.value ?: return
        viewModelScope.launch {
            repository.saveTopicScrollPosition(topicId, index, offset)
        }
    }

    fun setCheckpointPassed(level: Int, passed: Boolean) {
        val topicId = currentTopicId.value ?: return
        viewModelScope.launch {
            repository.setTopicCheckpointPassed(topicId, level, passed)
        }
    }
}
