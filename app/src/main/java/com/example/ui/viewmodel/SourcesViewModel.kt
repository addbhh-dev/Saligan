package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.data.local.ImportedSourceEntity
import com.example.data.local.LinkOpenTarget
import com.example.data.local.LinkedAppEntity
import com.example.data.local.SavedPdfEntity
import com.example.data.repository.ContentImportSummary
import com.example.data.repository.ImportedSourceResult
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.ContentImportAnalysis
import com.example.domain.model.CuratedSource
import com.example.domain.model.Question
import com.example.domain.model.SourceCategory
import com.example.domain.model.SyllabusTopic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class LibraryTab(val label: String) {
    CURATED_SOURCES("Sources"),
    SAVED_BOOKMARKS("Saved"),
    LINKED_APPS("Linked apps")
}

data class ContentImportDialogState(
    val fileName: String,
    val rawJson: String,
    val analysis: ContentImportAnalysis,
    val replaceDuplicates: Boolean = false,
    val isImporting: Boolean = false,
    val summary: ContentImportSummary? = null
)

sealed interface ImportedContentDeleteTarget {
    data class Question(val entity: ImportedQuestionEntity) : ImportedContentDeleteTarget
    data class Lesson(val entity: ImportedLessonEntity, val linkedQuestionsCount: Int) : ImportedContentDeleteTarget
}

data class SourcesUiState(
    val activeTab: LibraryTab = LibraryTab.CURATED_SOURCES,
    val selectedCategory: SourceCategory? = null,
    val searchQuery: String = "",
    val sources: List<CuratedSource> = emptyList(),
    val bookmarkedSourceIds: Set<String> = emptySet(),
    val savedTopics: List<SyllabusTopic> = emptyList(),
    val savedQuestions: List<Question> = emptyList(),
    val savedSources: List<CuratedSource> = emptyList(),
    val linkedApps: List<LinkedAppEntity> = emptyList(),
    val savedCopyStatus: Map<Long, Boolean> = emptyMap(),
    val savedPdfs: List<SavedPdfEntity> = emptyList(),
    val importedSources: List<ImportedSourceEntity> = emptyList(),
    val importedLessons: List<ImportedLessonEntity> = emptyList(),
    val importedQuestions: List<ImportedQuestionEntity> = emptyList(),
    val contentImportDialog: ContentImportDialogState? = null,
    val pendingDeleteContent: ImportedContentDeleteTarget? = null,
    val statusMessage: String? = null
)

class SourcesViewModel(private val repository: SaliganRepository) : ViewModel() {

    private val activeTab = MutableStateFlow(LibraryTab.CURATED_SOURCES)
    private val selectedCategory = MutableStateFlow<SourceCategory?>(null)
    private val searchQuery = MutableStateFlow("")
    private val contentImportDialog = MutableStateFlow<ContentImportDialogState?>(null)
    private val pendingDeleteContent = MutableStateFlow<ImportedContentDeleteTarget?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)

    private val libraryFlow = combine(
        repository.observeBookmarkedSourceIds(),
        repository.observeTopicProgressMap(),
        repository.observeQuestionStatsMap(),
        repository.observeLinkedApps(),
        repository.observeSavedPdfs()
    ) { bookmarkedIds, topicProgress, questionStats, linkedApps, savedPdfs ->
        LibraryDataSnapshot(
            bookmarkedIds = bookmarkedIds,
            topicProgress = topicProgress,
            questionStats = questionStats,
            linkedApps = linkedApps,
            savedPdfs = savedPdfs
        )
    }

    private val importedFlow = combine(
        repository.observeImportedSources(),
        repository.observeImportedLessons(),
        repository.observeImportedQuestions(),
        repository.observeCustomContentRevision()
    ) { importedSources, importedLessons, importedQuestions, _ ->
        ImportedContentSnapshot(
            importedSources = importedSources,
            importedLessons = importedLessons,
            importedQuestions = importedQuestions
        )
    }

    private val dialogAndMessageFlow = combine(
        contentImportDialog,
        pendingDeleteContent,
        statusMessage
    ) { importDialog, pendingDelete, message ->
        Triple(importDialog, pendingDelete, message)
    }

    val uiState: StateFlow<SourcesUiState> = combine(
        activeTab,
        selectedCategory,
        searchQuery,
        libraryFlow,
        importedFlow,
        dialogAndMessageFlow
    ) { args ->
        val tab = args[0] as LibraryTab
        val category = args[1] as SourceCategory?
        val rawQuery = args[2] as String
        val snapshot = args[3] as LibraryDataSnapshot
        val imported = args[4] as ImportedContentSnapshot
        @Suppress("UNCHECKED_CAST")
        val uiOverlay = args[5] as Triple<ContentImportDialogState?, ImportedContentDeleteTarget?, String?>

        val query = rawQuery.trim().lowercase()
        val filteredSources = repository.allSources.filter { src ->
            val matchesCategory = category == null || src.category == category
            val matchesQuery = query.isEmpty() ||
                src.title.lowercase().contains(query) ||
                src.authorOrAgency.lowercase().contains(query) ||
                src.summary.lowercase().contains(query)
            matchesCategory && matchesQuery
        }

        val savedTopics = repository.allTopics.filter { snapshot.topicProgress[it.id]?.isBookmarked == true }
        val savedQuestions = repository.allQuestions.filter { snapshot.questionStats[it.id]?.isBookmarked == true }
        val savedSources = repository.allSources.filter { it.id in snapshot.bookmarkedIds }
        val savedCopyMap = snapshot.linkedApps.associate { link ->
            link.id to repository.hasOfflineArchive(link)
        }

        SourcesUiState(
            activeTab = tab,
            selectedCategory = category,
            searchQuery = rawQuery,
            sources = filteredSources,
            bookmarkedSourceIds = snapshot.bookmarkedIds,
            savedTopics = savedTopics,
            savedQuestions = savedQuestions,
            savedSources = savedSources,
            linkedApps = snapshot.linkedApps,
            savedCopyStatus = savedCopyMap,
            savedPdfs = snapshot.savedPdfs,
            importedSources = imported.importedSources,
            importedLessons = imported.importedLessons,
            importedQuestions = imported.importedQuestions,
            contentImportDialog = uiOverlay.first,
            pendingDeleteContent = uiOverlay.second,
            statusMessage = uiOverlay.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SourcesUiState(sources = repository.allSources)
    )

    fun selectTab(tab: LibraryTab) {
        activeTab.value = tab
    }

    fun selectCategory(category: SourceCategory?) {
        selectedCategory.value = category
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }

    fun setStatusMessage(message: String?) {
        statusMessage.value = message
    }

    fun handlePickedSourceFile(fileName: String, mimeType: String?, bytes: ByteArray) {
        viewModelScope.launch {
            val result = repository.importSourceFile(fileName, mimeType, bytes)
            result.onSuccess { res ->
                when (res) {
                    is ImportedSourceResult.StoredSource -> {
                        statusMessage.value = res.message
                    }
                    is ImportedSourceResult.JsonDetected -> {
                        inspectContentJsonInternal(res.rawJson, res.fileName)
                    }
                }
            }.onFailure { err ->
                statusMessage.value = err.message ?: "Could not import selected file."
            }
        }
    }

    fun inspectContentJson(rawJson: String, fileName: String = "content.json") {
        viewModelScope.launch {
            inspectContentJsonInternal(rawJson, fileName)
        }
    }

    private suspend fun inspectContentJsonInternal(rawJson: String, fileName: String) {
        val analysis = repository.inspectContentImport(rawJson)
        contentImportDialog.value = ContentImportDialogState(
            fileName = fileName,
            rawJson = rawJson,
            analysis = analysis,
            replaceDuplicates = false
        )
    }

    fun setReplaceDuplicates(replace: Boolean) {
        val current = contentImportDialog.value ?: return
        contentImportDialog.value = current.copy(replaceDuplicates = replace)
    }

    fun confirmContentImport() {
        val current = contentImportDialog.value ?: return
        if (current.isImporting || !current.analysis.canImport) return
        contentImportDialog.value = current.copy(isImporting = true)
        viewModelScope.launch {
            val summary = repository.commitContentImport(
                analysis = current.analysis,
                replaceDuplicates = current.replaceDuplicates
            )
            contentImportDialog.value = current.copy(
                isImporting = false,
                summary = summary
            )
        }
    }

    fun dismissContentImportDialog() {
        contentImportDialog.value = null
    }

    fun deleteImportedSource(sourceId: Long) {
        viewModelScope.launch {
            repository.deleteImportedSource(sourceId)
        }
    }

    fun requestDeleteImportedLesson(lesson: ImportedLessonEntity) {
        val linkedCount = uiState.value.importedQuestions.count { q ->
            q.topicId == lesson.id ||
                (lesson.title.isNotBlank() && q.tosTopic.equals(lesson.title, ignoreCase = true))
        }
        pendingDeleteContent.value = ImportedContentDeleteTarget.Lesson(lesson, linkedCount)
    }

    fun requestDeleteImportedQuestion(question: ImportedQuestionEntity) {
        pendingDeleteContent.value = ImportedContentDeleteTarget.Question(question)
    }

    fun dismissDeleteImportedContent() {
        pendingDeleteContent.value = null
    }

    fun confirmDeleteImportedContent() {
        val target = pendingDeleteContent.value ?: return
        pendingDeleteContent.value = null
        viewModelScope.launch {
            when (target) {
                is ImportedContentDeleteTarget.Lesson -> {
                    repository.deleteImportedLesson(target.entity.id)
                    statusMessage.value = "Removed module \"${target.entity.title}\""
                }
                is ImportedContentDeleteTarget.Question -> {
                    repository.deleteImportedQuestion(target.entity.id)
                    statusMessage.value = "Removed question"
                }
            }
        }
    }

    fun toggleSourceBookmark(sourceId: String, currentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSourceBookmark(sourceId, currentlySaved)
        }
    }

    fun toggleQuestionBookmark(question: Question) {
        viewModelScope.launch {
            repository.toggleQuestionBookmark(question.id, question.domainId)
        }
    }

    fun toggleTopicBookmark(topicId: String) {
        viewModelScope.launch {
            repository.toggleTopicBookmark(topicId)
        }
    }

    fun saveLinkedApp(
        editingId: Long?,
        title: String,
        url: String,
        openIn: LinkOpenTarget,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = if (editingId == null) {
                repository.addLinkedApp(title, url, openIn).map { }
            } else {
                repository.updateLinkedApp(editingId, title, url, openIn)
            }
            onResult(result)
        }
    }

    fun deleteLinkedApp(linkId: Long) {
        viewModelScope.launch {
            repository.deleteLinkedApp(linkId)
        }
    }

    fun moveLinkedAppUp(linkId: Long) {
        viewModelScope.launch {
            repository.moveLinkedApp(linkId, moveUp = true)
        }
    }

    fun moveLinkedAppDown(linkId: Long) {
        viewModelScope.launch {
            repository.moveLinkedApp(linkId, moveUp = false)
        }
    }

    fun deleteSavedPdf(pdfId: Long) {
        viewModelScope.launch {
            repository.deleteSavedPdf(pdfId)
        }
    }

    fun pdfFileFor(fileName: String): File? {
        return repository.offlineStorage?.pdfFileFor(fileName)
    }

    fun importedSourceFileFor(fileName: String): File? {
        return repository.importedSourceFileFor(fileName)
    }

    private data class LibraryDataSnapshot(
        val bookmarkedIds: Set<String>,
        val topicProgress: Map<String, com.example.data.local.TopicProgressEntity>,
        val questionStats: Map<String, com.example.data.local.QuestionStatEntity>,
        val linkedApps: List<LinkedAppEntity>,
        val savedPdfs: List<SavedPdfEntity>
    )

    private data class ImportedContentSnapshot(
        val importedSources: List<ImportedSourceEntity>,
        val importedLessons: List<ImportedLessonEntity>,
        val importedQuestions: List<ImportedQuestionEntity>
    )
}
