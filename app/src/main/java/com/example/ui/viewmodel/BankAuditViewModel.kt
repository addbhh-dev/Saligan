package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.SaliganContentCatalog
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.AuditQuestionItem
import com.example.domain.importer.BankAuditAnalyzer
import com.example.domain.importer.BankAuditReport
import com.example.domain.importer.QualityWarningCategory
import com.example.domain.model.BleptComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class BankAuditUiState(
    val report: BankAuditReport = BankAuditReport(),
    val expandedCategories: Set<QualityWarningCategory> = emptySet(),
    val selectedComponentFilter: BleptComponent? = null,
    val selectedFlaggedItem: AuditQuestionItem? = null
)

class BankAuditViewModel(private val repository: SaliganRepository) : ViewModel() {

    private val expandedCategories = MutableStateFlow<Set<QualityWarningCategory>>(emptySet())
    private val selectedComponentFilter = MutableStateFlow<BleptComponent?>(null)
    private val selectedFlaggedItemId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BankAuditUiState> = combine(
        repository.observeImportedQuestions(),
        repository.observeCustomContentRevision(),
        expandedCategories,
        selectedComponentFilter,
        selectedFlaggedItemId
    ) { importedQuestions, _, expanded, compFilter, selectedId ->
        val report = BankAuditAnalyzer.analyze(
            builtInQuestions = SaliganContentCatalog.builtInQuestions,
            importedQuestions = importedQuestions,
            bleptDomains = SaliganContentCatalog.builtInAllBleptDomains,
            allDomainsWithCustom = SaliganContentCatalog.allBleptDomains
        )
        val activeExpanded = if (expanded.isEmpty() && report.warningGroups.isNotEmpty()) {
            setOf(report.warningGroups.first().category)
        } else {
            expanded
        }
        val selectedItem = selectedId?.let { id ->
            report.allItems.firstOrNull { it.id == id }
        }
        BankAuditUiState(
            report = report,
            expandedCategories = activeExpanded,
            selectedComponentFilter = compFilter,
            selectedFlaggedItem = selectedItem
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BankAuditUiState()
    )

    fun toggleWarningCategory(category: QualityWarningCategory) {
        expandedCategories.update { current ->
            val effective = if (current.isEmpty()) {
                val first = uiState.value.report.warningGroups.firstOrNull()?.category
                if (first != null) setOf(first) else emptySet()
            } else {
                current
            }
            if (category in effective) effective - category else effective + category
        }
    }

    fun selectComponentFilter(component: BleptComponent?) {
        selectedComponentFilter.value = component
    }

    fun openFlaggedItem(item: AuditQuestionItem) {
        selectedFlaggedItemId.value = item.id
    }

    fun dismissFlaggedItem() {
        selectedFlaggedItemId.value = null
    }
}
