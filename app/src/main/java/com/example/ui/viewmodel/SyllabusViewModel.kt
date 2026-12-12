package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.TopicProgressEntity
import com.example.data.repository.SaliganRepository
import com.example.domain.model.SyllabusDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SyllabusFilter(val label: String) {
    ALL("All Topics"),
    PENDING("To Review"),
    REVIEWED("Reviewed"),
    BOOKMARKED("Bookmarked")
}

data class SyllabusUiState(
    val searchQuery: String = "",
    val selectedFilter: SyllabusFilter = SyllabusFilter.ALL,
    val expandedDomainIds: Set<String> = setOf("dom_ge_a", "dom_ss_g"),
    val domains: List<SyllabusDomain> = emptyList(),
    val progressMap: Map<String, TopicProgressEntity> = emptyMap()
)

class SyllabusViewModel(private val repository: SaliganRepository) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(SyllabusFilter.ALL)
    private val expandedDomains = MutableStateFlow(setOf("dom_ge_a", "dom_ss_g"))

    val uiState: StateFlow<SyllabusUiState> = combine(
        searchQuery,
        selectedFilter,
        expandedDomains,
        repository.observeTopicProgressMap(),
        repository.observeCustomContentRevision()
    ) { query, filter, expanded, progressMap, _ ->
        val trimmed = query.trim().lowercase()
        val filteredDomains = repository.allBleptDomains.mapNotNull { domain ->
            val matchingTopics = domain.topics.filter { topic ->
                val progress = progressMap[topic.id]
                val matchesFilter = when (filter) {
                    SyllabusFilter.ALL -> true
                    SyllabusFilter.PENDING -> progress?.isReviewed != true
                    SyllabusFilter.REVIEWED -> progress?.isReviewed == true
                    SyllabusFilter.BOOKMARKED -> progress?.isBookmarked == true
                }
                val matchesQuery = trimmed.isEmpty() ||
                    topic.title.lowercase().contains(trimmed) ||
                    topic.summary.lowercase().contains(trimmed) ||
                    topic.keyTerms.any { it.term.lowercase().contains(trimmed) } ||
                    domain.title.lowercase().contains(trimmed) ||
                    domain.code.lowercase().contains(trimmed)

                matchesFilter && matchesQuery
            }
            val domainMatchesQuery = trimmed.isNotEmpty() && (
                domain.title.lowercase().contains(trimmed) ||
                    domain.shortTitle.lowercase().contains(trimmed) ||
                    domain.description.lowercase().contains(trimmed) ||
                    domain.code.lowercase().contains(trimmed)
                )
            when {
                matchingTopics.isNotEmpty() -> domain.copy(topics = matchingTopics)
                filter == SyllabusFilter.ALL && domain.topics.isEmpty() && (trimmed.isEmpty() || domainMatchesQuery) ->
                    domain.copy(topics = emptyList())
                else -> null
            }
        }

        val effectiveExpanded = if (trimmed.isNotEmpty() || filter != SyllabusFilter.ALL) {
            filteredDomains.map { it.id }.toSet()
        } else {
            expanded
        }

        SyllabusUiState(
            searchQuery = query,
            selectedFilter = filter,
            expandedDomainIds = effectiveExpanded,
            domains = filteredDomains,
            progressMap = progressMap
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SyllabusUiState(domains = repository.allBleptDomains)
    )

    fun onSearchQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onFilterChange(filter: SyllabusFilter) {
        selectedFilter.value = filter
    }

    fun toggleDomainExpanded(domainId: String) {
        expandedDomains.update { current ->
            if (domainId in current) current - domainId else current + domainId
        }
    }

    fun toggleTopicBookmark(topicId: String) {
        viewModelScope.launch {
            repository.toggleTopicBookmark(topicId)
        }
    }
}
