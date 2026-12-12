package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ImportedQuestionEntity
import com.example.data.local.QuestionStatEntity
import com.example.data.repository.ExamAttemptSummary
import com.example.data.repository.SaliganRepository
import com.example.domain.analysis.AnalysisModeFilter
import com.example.domain.analysis.AnalysisTimeFilter
import com.example.domain.analysis.AnalyzedQuestionItem
import com.example.domain.analysis.ItemAnalysisAnalyzer
import com.example.domain.analysis.ItemAnalysisFlag
import com.example.domain.analysis.ItemAnalysisReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ItemAnalysisTab(val label: String) {
    ITEMS("Item Level"),
    TOPICS_AND_TRENDS("Topic Level & Trends")
}

enum class ItemSortOption(val label: String) {
    WEAKEST_FIRST("Weakest accuracy"),
    STRONGEST_FIRST("Highest accuracy"),
    MOST_ATTEMPTED("Most attempts")
}

data class ItemAnalysisUiState(
    val report: ItemAnalysisReport = ItemAnalysisReport(),
    val modeFilter: AnalysisModeFilter = AnalysisModeFilter.ALL_MODES,
    val timeFilter: AnalysisTimeFilter = AnalysisTimeFilter.ALL_TIME,
    val searchQuery: String = "",
    val selectedFlagFilter: ItemAnalysisFlag? = null,
    val sortOption: ItemSortOption = ItemSortOption.WEAKEST_FIRST,
    val activeTab: ItemAnalysisTab = ItemAnalysisTab.ITEMS,
    val selectedDetailItem: AnalyzedQuestionItem? = null,
    val filteredItems: List<AnalyzedQuestionItem> = emptyList()
)

private data class DomainDataSnapshot(
    val attempts: List<ExamAttemptSummary>,
    val imported: List<ImportedQuestionEntity>,
    val stats: Map<String, QuestionStatEntity>
)

private data class FilterTuple(
    val mode: AnalysisModeFilter,
    val time: AnalysisTimeFilter,
    val query: String,
    val flag: ItemAnalysisFlag?,
    val sort: ItemSortOption
)

private data class TabDetailTuple(
    val tab: ItemAnalysisTab,
    val selectedId: String?
)

class ItemAnalysisViewModel(
    private val repository: SaliganRepository
) : ViewModel() {

    private val modeFilter = MutableStateFlow(AnalysisModeFilter.ALL_MODES)
    private val timeFilter = MutableStateFlow(AnalysisTimeFilter.ALL_TIME)
    private val searchQuery = MutableStateFlow("")
    private val selectedFlagFilter = MutableStateFlow<ItemAnalysisFlag?>(null)
    private val sortOption = MutableStateFlow(ItemSortOption.WEAKEST_FIRST)
    private val activeTab = MutableStateFlow(ItemAnalysisTab.ITEMS)
    private val selectedDetailItemId = MutableStateFlow<String?>(null)

    private val dataFlow = combine(
        repository.observeExamAttempts(),
        repository.observeImportedQuestions(),
        repository.observeQuestionStatsMap(),
        repository.observeCustomContentRevision()
    ) { attempts, imported, stats, _ ->
        DomainDataSnapshot(attempts, imported, stats)
    }

    private val filterFlow = combine(
        modeFilter,
        timeFilter,
        searchQuery,
        selectedFlagFilter,
        sortOption
    ) { mode, time, query, flag, sort ->
        FilterTuple(mode, time, query, flag, sort)
    }

    private val navFlow = combine(activeTab, selectedDetailItemId) { tab, selectedId ->
        TabDetailTuple(tab, selectedId)
    }

    val uiState: StateFlow<ItemAnalysisUiState> = combine(
        dataFlow,
        filterFlow,
        navFlow
    ) { data, filters, tabDetail ->
        val bookmarkedIds = data.stats.filter { it.value.isBookmarked }.keys

        val report = ItemAnalysisAnalyzer.analyze(
            attempts = data.attempts,
            allQuestions = repository.allQuestions,
            importedQuestions = data.imported,
            bookmarkedQuestionIds = bookmarkedIds,
            modeFilter = filters.mode,
            timeFilter = filters.time
        )

        // Filter & sort analyzed items
        val query = filters.query.trim().lowercase()
        val flag = filters.flag

        val filtered = report.analyzedItems.filter { item ->
            val matchesQuery = if (query.isBlank()) {
                true
            } else {
                item.question.stem.lowercase().contains(query) ||
                    item.subjectTitle.lowercase().contains(query) ||
                    item.topicTitle.lowercase().contains(query) ||
                    item.question.choices.any { it.lowercase().contains(query) }
            }
            val matchesFlag = if (flag == null) {
                true
            } else {
                flag in item.flags
            }
            matchesQuery && matchesFlag
        }.let { list ->
            when (filters.sort) {
                ItemSortOption.WEAKEST_FIRST -> list.sortedWith(
                    compareBy<AnalyzedQuestionItem> { it.accuracyPercent }
                        .thenByDescending { it.timesSeen }
                )
                ItemSortOption.STRONGEST_FIRST -> list.sortedWith(
                    compareByDescending<AnalyzedQuestionItem> { it.accuracyPercent }
                        .thenByDescending { it.timesSeen }
                )
                ItemSortOption.MOST_ATTEMPTED -> list.sortedWith(
                    compareByDescending<AnalyzedQuestionItem> { it.timesSeen }
                        .thenBy { it.accuracyPercent }
                )
            }
        }

        val detailItem = tabDetail.selectedId?.let { id ->
            report.analyzedItems.firstOrNull { it.question.id == id }
        }

        ItemAnalysisUiState(
            report = report,
            modeFilter = filters.mode,
            timeFilter = filters.time,
            searchQuery = filters.query,
            selectedFlagFilter = filters.flag,
            sortOption = filters.sort,
            activeTab = tabDetail.tab,
            selectedDetailItem = detailItem,
            filteredItems = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ItemAnalysisUiState()
    )

    fun setModeFilter(filter: AnalysisModeFilter) {
        modeFilter.value = filter
    }

    fun setTimeFilter(filter: AnalysisTimeFilter) {
        timeFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setFlagFilter(flag: ItemAnalysisFlag?) {
        selectedFlagFilter.update { current ->
            if (current == flag) null else flag
        }
    }

    fun setSortOption(sort: ItemSortOption) {
        sortOption.value = sort
    }

    fun setActiveTab(tab: ItemAnalysisTab) {
        activeTab.value = tab
    }

    fun openItemDetail(item: AnalyzedQuestionItem) {
        selectedDetailItemId.value = item.question.id
    }

    fun dismissItemDetail() {
        selectedDetailItemId.value = null
    }

    fun toggleBookmark(questionId: String, domainId: String) {
        viewModelScope.launch {
            repository.toggleQuestionBookmark(questionId, domainId)
        }
    }
}
