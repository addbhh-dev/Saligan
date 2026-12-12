package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.TopicProgressEntity
import com.example.data.repository.SaliganRepository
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
import kotlinx.coroutines.launch

data class TopicDetailUiState(
    val topic: SyllabusTopic? = null,
    val domain: SyllabusDomain? = null,
    val progress: TopicProgressEntity? = null,
    val questionCountForTopic: Int = 0,
    val checkQuestionsForTopic: List<Question> = emptyList()
)

class TopicDetailViewModel(private val repository: SaliganRepository) : ViewModel() {

    private val currentTopicId = MutableStateFlow<String?>(null)

    @Suppress("OPT_IN_USAGE")
    val uiState: StateFlow<TopicDetailUiState> = currentTopicId
        .flatMapLatest { topicId ->
            if (topicId == null) {
                flowOf(TopicDetailUiState())
            } else {
                combine(
                    repository.observeTopicProgress(topicId),
                    repository.observeCustomContentRevision()
                ) { progress, _ ->
                    val topic = SaliganContentCatalog.findTopic(topicId)
                    val domain = topic?.let { SaliganContentCatalog.findDomain(it.domainId) }
                    val questions = SaliganContentCatalog.questionsForTopic(topicId)
                    TopicDetailUiState(
                        topic = topic,
                        domain = domain,
                        progress = progress,
                        questionCountForTopic = questions.size,
                        checkQuestionsForTopic = questions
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
            }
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
}
