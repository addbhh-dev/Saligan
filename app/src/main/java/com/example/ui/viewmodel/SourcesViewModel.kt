package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.data.local.ImportedSourceEntity
import com.example.data.local.ImportedSourceType
import com.example.data.local.LinkOpenTarget
import com.example.data.local.LinkedAppEntity
import com.example.data.local.SavedPdfEntity
import com.example.data.local.SourceFolderStore
import com.example.data.repository.ContentImportSummary
import com.example.data.repository.ImportedSourceResult
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.ContentImportAnalysis
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.ExtractedPage
import com.example.domain.importer.ExtractionProgress
import com.example.domain.importer.ImportConflictMode
import com.example.domain.importer.ReviewerGenerationResult
import com.example.domain.importer.SourceExtractionResult
import com.example.domain.importer.SourceStudyGenerator
import com.example.domain.importer.SourceTextChunk
import com.example.domain.importer.SourceTextExtractor
import com.example.domain.importer.StudyGenerationProgress
import com.example.domain.model.BleptComponent
import com.example.domain.model.CuratedSource
import com.example.domain.model.Question
import com.example.domain.model.ReviewStatus
import com.example.domain.model.SourceCategory
import com.example.domain.model.SyllabusTopic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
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

enum class ContentReviewFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    REJECTED("Rejected"),
    APPROVED("Approved");

    fun matches(status: ReviewStatus): Boolean = when (this) {
        ALL -> true
        PENDING -> status == ReviewStatus.PENDING
        REJECTED -> status == ReviewStatus.REJECTED
        APPROVED -> status == ReviewStatus.APPROVED
    }
}

data class ContentImportDialogState(
    val fileName: String,
    val rawJson: String,
    val analysis: ContentImportAnalysis,
    val conflictMode: ImportConflictMode = ImportConflictMode.MERGE_BY_TOPIC,
    val replaceDuplicates: Boolean = false,
    val isImporting: Boolean = false,
    val summary: ContentImportSummary? = null
)

sealed interface ImportedContentDeleteTarget {
    data class Question(val entity: ImportedQuestionEntity) : ImportedContentDeleteTarget
    data class Lesson(val entity: ImportedLessonEntity, val linkedQuestionsCount: Int) : ImportedContentDeleteTarget
}

data class ExtractedSourcePreviewState(
    val source: ImportedSourceEntity,
    val sourceName: String,
    val pages: List<ExtractedPage>,
    val chunks: List<SourceTextChunk>,
    val removedRepeatedLines: List<String>,
    val cropMargins: Boolean = false,
    val isSaving: Boolean = false
) {
    val totalWordCount: Int
        get() = chunks.sumOf { it.wordCount }

    val overallOcrConfidence: Float?
        get() {
            val scores = pages.mapNotNull { it.ocrConfidence }
            return if (scores.isEmpty()) null else scores.average().toFloat()
        }
}

data class PendingSourceUpload(
    val fileName: String,
    val mimeType: String?,
    val bytes: ByteArray,
    val initialFolder: BleptComponent = BleptComponent.GENERAL_EDUCATION
)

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
    val selectedFolder: BleptComponent? = null,
    val sourceFolders: Map<String, BleptComponent> = emptyMap(),
    val pendingSourceUpload: PendingSourceUpload? = null,
    val contentImportDialog: ContentImportDialogState? = null,
    val pendingDeleteContent: ImportedContentDeleteTarget? = null,
    val extractionProgress: ExtractionProgress? = null,
    val extractedPreview: ExtractedSourcePreviewState? = null,
    val generationProgress: StudyGenerationProgress? = null,
    val generationSummary: ReviewerGenerationResult? = null,
    val extractionOrGenerationError: String? = null,
    val contentReviewFilter: ContentReviewFilter = ContentReviewFilter.ALL,
    val showNeedsReviewQueue: Boolean = false,
    val queueFilter: ContentReviewFilter = ContentReviewFilter.PENDING,
    val selectedQueueLessonIds: Set<String> = emptySet(),
    val selectedQueueQuestionIds: Set<String> = emptySet(),
    val showPasteTextDialog: Boolean = false,
    val statusMessage: String? = null
) {
    fun folderForSource(source: ImportedSourceEntity): BleptComponent =
        sourceFolders[source.fileName] ?: SourceFolderStore.inferFromText(source.title)

    fun folderForLesson(lesson: ImportedLessonEntity): BleptComponent =
        SourceFolderStore.resolveLessonFolder(lesson)

    fun folderForQuestion(question: ImportedQuestionEntity): BleptComponent =
        SourceFolderStore.resolveQuestionFolder(question)

    fun countSourcesInFolder(folder: BleptComponent): Int =
        importedSources.count { folderForSource(it) == folder }

    val folderFilteredImportedSources: List<ImportedSourceEntity>
        get() = importedSources.filter { selectedFolder == null || folderForSource(it) == selectedFolder }

    private val folderScopedLessons: List<ImportedLessonEntity>
        get() = importedLessons.filter { selectedFolder == null || folderForLesson(it) == selectedFolder }

    private val folderScopedQuestions: List<ImportedQuestionEntity>
        get() = importedQuestions.filter { selectedFolder == null || folderForQuestion(it) == selectedFolder }

    val pendingLessonsCount: Int
        get() = folderScopedLessons.count { CustomContentCodec.lessonReviewStatus(it) == ReviewStatus.PENDING }

    val rejectedLessonsCount: Int
        get() = folderScopedLessons.count { CustomContentCodec.lessonReviewStatus(it) == ReviewStatus.REJECTED }

    val approvedLessonsCount: Int
        get() = folderScopedLessons.count { CustomContentCodec.lessonReviewStatus(it) == ReviewStatus.APPROVED }

    val pendingQuestionsCount: Int
        get() = folderScopedQuestions.count {
            CustomContentCodec.normalizeReviewStatus(it.reviewStatus) == ReviewStatus.PENDING
        }

    val rejectedQuestionsCount: Int
        get() = folderScopedQuestions.count {
            CustomContentCodec.normalizeReviewStatus(it.reviewStatus) == ReviewStatus.REJECTED
        }

    val approvedQuestionsCount: Int
        get() = folderScopedQuestions.count {
            CustomContentCodec.normalizeReviewStatus(it.reviewStatus) == ReviewStatus.APPROVED
        }

    val pendingTotalCount: Int
        get() = pendingLessonsCount + pendingQuestionsCount

    val rejectedTotalCount: Int
        get() = rejectedLessonsCount + rejectedQuestionsCount

    val approvedTotalCount: Int
        get() = approvedLessonsCount + approvedQuestionsCount

    val filteredImportedLessons: List<ImportedLessonEntity>
        get() = folderScopedLessons.filter {
            contentReviewFilter.matches(CustomContentCodec.lessonReviewStatus(it))
        }

    val filteredImportedQuestions: List<ImportedQuestionEntity>
        get() = folderScopedQuestions.filter {
            contentReviewFilter.matches(CustomContentCodec.normalizeReviewStatus(it.reviewStatus))
        }

    val queueLessons: List<ImportedLessonEntity>
        get() = importedLessons.filter {
            queueFilter.matches(CustomContentCodec.lessonReviewStatus(it))
        }

    val queueQuestions: List<ImportedQuestionEntity>
        get() = importedQuestions.filter {
            queueFilter.matches(CustomContentCodec.normalizeReviewStatus(it.reviewStatus))
        }

    val selectedQueueTotalCount: Int
        get() = selectedQueueLessonIds.size + selectedQueueQuestionIds.size
}

class SourcesViewModel(
    private val repository: SaliganRepository,
    private val sourceTextExtractor: SourceTextExtractor = SourceTextExtractor(),
    private val sourceStudyGenerator: SourceStudyGenerator = SourceStudyGenerator(),
    private val sourceFolderStore: SourceFolderStore = repository.sourceFolderStore ?: SourceFolderStore()
) : ViewModel() {

    private val activeTab = MutableStateFlow(LibraryTab.CURATED_SOURCES)
    private val selectedCategory = MutableStateFlow<SourceCategory?>(null)
    private val searchQuery = MutableStateFlow("")
    private val contentImportDialog = MutableStateFlow<ContentImportDialogState?>(null)
    private val pendingDeleteContent = MutableStateFlow<ImportedContentDeleteTarget?>(null)
    private val extractionProgress = MutableStateFlow<ExtractionProgress?>(null)
    private val extractedPreview = MutableStateFlow<ExtractedSourcePreviewState?>(null)
    private val generationProgress = MutableStateFlow<StudyGenerationProgress?>(null)
    private val generationSummary = MutableStateFlow<ReviewerGenerationResult?>(null)
    private val extractionOrGenerationError = MutableStateFlow<String?>(null)
    private val contentReviewFilter = MutableStateFlow(ContentReviewFilter.ALL)
    private val showNeedsReviewQueue = MutableStateFlow(false)
    private val queueFilter = MutableStateFlow(ContentReviewFilter.PENDING)
    private val selectedQueueLessonIds = MutableStateFlow<Set<String>>(emptySet())
    private val selectedQueueQuestionIds = MutableStateFlow<Set<String>>(emptySet())
    private val showPasteTextDialog = MutableStateFlow(false)
    private val selectedFolder = MutableStateFlow<BleptComponent?>(null)
    private val pendingSourceUpload = MutableStateFlow<PendingSourceUpload?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)

    private var extractionJob: Job? = null
    private var generationJob: Job? = null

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
        repository.observeCustomContentRevision(),
        sourceFolderStore.folders
    ) { importedSources, importedLessons, importedQuestions, _, sourceFolders ->
        ImportedContentSnapshot(
            importedSources = importedSources,
            importedLessons = importedLessons,
            importedQuestions = importedQuestions,
            sourceFolders = sourceFolders
        )
    }

    private val studyPipelineOverlayFlow = combine(
        extractionProgress,
        extractedPreview,
        generationProgress,
        generationSummary,
        extractionOrGenerationError
    ) { extProgress, preview, genProgress, genSummary, err ->
        StudyPipelineOverlaySnapshot(
            extractionProgress = extProgress,
            extractedPreview = preview,
            generationProgress = genProgress,
            generationSummary = genSummary,
            extractionOrGenerationError = err
        )
    }

    private val reviewQueueOverlayFlow = combine(
        contentReviewFilter,
        showNeedsReviewQueue,
        queueFilter,
        selectedQueueLessonIds,
        selectedQueueQuestionIds
    ) { filter, showQueue, qFilter, selLessons, selQuestions ->
        ReviewQueueOverlaySnapshot(
            contentReviewFilter = filter,
            showNeedsReviewQueue = showQueue,
            queueFilter = qFilter,
            selectedQueueLessonIds = selLessons,
            selectedQueueQuestionIds = selQuestions
        )
    }

    private val folderOverlayFlow = combine(
        selectedFolder,
        pendingSourceUpload
    ) { folder, pendingUpload ->
        folder to pendingUpload
    }

    private val dialogAndMessageFlow = combine(
        contentImportDialog,
        pendingDeleteContent,
        statusMessage,
        studyPipelineOverlayFlow,
        reviewQueueOverlayFlow,
        showPasteTextDialog,
        folderOverlayFlow
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val folderPair = args[6] as Pair<BleptComponent?, PendingSourceUpload?>
        UiOverlaySnapshot(
            contentImportDialog = args[0] as ContentImportDialogState?,
            pendingDeleteContent = args[1] as ImportedContentDeleteTarget?,
            statusMessage = args[2] as String?,
            pipeline = args[3] as StudyPipelineOverlaySnapshot,
            reviewQueue = args[4] as ReviewQueueOverlaySnapshot,
            showPasteTextDialog = args[5] as Boolean,
            selectedFolder = folderPair.first,
            pendingSourceUpload = folderPair.second
        )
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
        val uiOverlay = args[5] as UiOverlaySnapshot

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
        val existingLessonIds = imported.importedLessons.map { it.id }.toSet()
        val existingQuestionIds = imported.importedQuestions.map { it.id }.toSet()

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
            selectedFolder = uiOverlay.selectedFolder,
            sourceFolders = imported.sourceFolders,
            pendingSourceUpload = uiOverlay.pendingSourceUpload,
            contentImportDialog = uiOverlay.contentImportDialog,
            pendingDeleteContent = uiOverlay.pendingDeleteContent,
            extractionProgress = uiOverlay.pipeline.extractionProgress,
            extractedPreview = uiOverlay.pipeline.extractedPreview,
            generationProgress = uiOverlay.pipeline.generationProgress,
            generationSummary = uiOverlay.pipeline.generationSummary,
            extractionOrGenerationError = uiOverlay.pipeline.extractionOrGenerationError,
            contentReviewFilter = uiOverlay.reviewQueue.contentReviewFilter,
            showNeedsReviewQueue = uiOverlay.reviewQueue.showNeedsReviewQueue,
            queueFilter = uiOverlay.reviewQueue.queueFilter,
            selectedQueueLessonIds = uiOverlay.reviewQueue.selectedQueueLessonIds.intersect(existingLessonIds),
            selectedQueueQuestionIds = uiOverlay.reviewQueue.selectedQueueQuestionIds.intersect(existingQuestionIds),
            showPasteTextDialog = uiOverlay.showPasteTextDialog,
            statusMessage = uiOverlay.statusMessage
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

    fun selectFolder(folder: BleptComponent?) {
        selectedFolder.value = folder
    }

    fun setSourceFolder(source: ImportedSourceEntity, folder: BleptComponent) {
        sourceFolderStore.setFolder(source.fileName, folder)
        statusMessage.value = "Moved \"${source.title}\" to ${folder.folderLabel()}"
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

    fun handlePickedSourceFile(
        fileName: String,
        mimeType: String?,
        bytes: ByteArray,
        folder: BleptComponent? = null
    ) {
        if (bytes.isEmpty()) {
            statusMessage.value = "The selected file is empty."
            return
        }
        val cleanName = fileName.trim().ifBlank { "imported_file" }
        val ext = cleanName.substringAfterLast('.', "").lowercase()
        val normalizedMime = mimeType.orEmpty().lowercase()
        val looksLikeJson = ext == "json" ||
            normalizedMime.contains("json") ||
            (ext == "txt" && bytes.decodeToString().trimStart().let { it.startsWith("{") || it.startsWith("[") })

        if (looksLikeJson) {
            viewModelScope.launch {
                inspectContentJsonInternal(bytes.decodeToString(), cleanName)
            }
            return
        }

        if (folder == null) {
            pendingSourceUpload.value = PendingSourceUpload(
                fileName = cleanName,
                mimeType = mimeType,
                bytes = bytes,
                initialFolder = selectedFolder.value ?: BleptComponent.GENERAL_EDUCATION
            )
            return
        }

        viewModelScope.launch {
            importSourceWithFolderInternal(cleanName, mimeType, bytes, folder)
        }
    }

    fun confirmPendingSourceUpload(folder: BleptComponent) {
        val pending = pendingSourceUpload.value ?: return
        pendingSourceUpload.value = null
        viewModelScope.launch {
            importSourceWithFolderInternal(pending.fileName, pending.mimeType, pending.bytes, folder)
        }
    }

    fun dismissPendingSourceUpload() {
        pendingSourceUpload.value = null
    }

    private suspend fun importSourceWithFolderInternal(
        fileName: String,
        mimeType: String?,
        bytes: ByteArray,
        folder: BleptComponent
    ) {
        val result = repository.importSourceFile(fileName, mimeType, bytes)
        result.onSuccess { res ->
            when (res) {
                is ImportedSourceResult.StoredSource -> {
                    sourceFolderStore.setFolder(res.entity.fileName, folder)
                    statusMessage.value = "${res.message} (${folder.folderLabel()})"
                }
                is ImportedSourceResult.JsonDetected -> {
                    inspectContentJsonInternal(res.rawJson, res.fileName)
                }
            }
        }.onFailure { err ->
            statusMessage.value = err.message ?: "Could not import selected file."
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
            conflictMode = ImportConflictMode.MERGE_BY_TOPIC,
            replaceDuplicates = false
        )
    }

    fun setReplaceDuplicates(replace: Boolean) {
        val current = contentImportDialog.value ?: return
        contentImportDialog.value = current.copy(
            replaceDuplicates = replace,
            conflictMode = if (replace) ImportConflictMode.REPLACE else ImportConflictMode.SKIP
        )
    }

    fun setConflictMode(mode: ImportConflictMode) {
        val current = contentImportDialog.value ?: return
        contentImportDialog.value = current.copy(
            conflictMode = mode,
            replaceDuplicates = (mode == ImportConflictMode.REPLACE)
        )
    }

    fun confirmContentImport() {
        val current = contentImportDialog.value ?: return
        if (current.isImporting || !current.analysis.canImport) return
        contentImportDialog.value = current.copy(isImporting = true)
        viewModelScope.launch {
            val summary = repository.commitContentImport(
                analysis = current.analysis,
                conflictMode = current.conflictMode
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

    fun extractTextFromSource(
        source: ImportedSourceEntity,
        cropMargins: Boolean = false
    ) {
        extractionJob?.cancel()
        extractionOrGenerationError.value = null
        extractionJob = viewModelScope.launch {
            try {
                val result = extractSourceInternal(source, cropMargins)
                result.onSuccess { extraction ->
                    val storedText = SourceTextExtractor.formatPagesForStorage(extraction.pages)
                    val updatedEntity = if (source.id > 0L) {
                        repository.updateImportedSourceExtractedText(
                            sourceId = source.id,
                            extractedText = storedText,
                            pageCount = extraction.pages.size
                        ) ?: source
                    } else {
                        source
                    }
                    extractedPreview.value = ExtractedSourcePreviewState(
                        source = updatedEntity,
                        sourceName = extraction.sourceName,
                        pages = extraction.pages,
                        chunks = extraction.chunks,
                        removedRepeatedLines = extraction.removedRepeatedLines,
                        cropMargins = cropMargins
                    )
                }.onFailure { err ->
                    extractionOrGenerationError.value = err.message
                        ?: "Could not extract text from '${source.title}'."
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                extractionProgress.value = null
            }
        }
    }

    fun cancelSourceExtraction() {
        extractionJob?.cancel()
        extractionJob = null
        extractionProgress.value = null
    }

    fun updateExtractedPageText(pageNumber: Int, newText: String) {
        val current = extractedPreview.value ?: return
        val updatedPages = current.pages.map { page ->
            if (page.pageNumber == pageNumber) page.copy(text = newText) else page
        }
        val updatedChunks = SourceTextExtractor.chunkPages(
            sourceName = current.sourceName,
            pages = updatedPages
        )
        extractedPreview.value = current.copy(
            pages = updatedPages,
            chunks = updatedChunks
        )
    }

    fun saveEditedExtractedText() {
        val current = extractedPreview.value ?: return
        if (current.isSaving) return
        extractedPreview.value = current.copy(isSaving = true)
        viewModelScope.launch {
            val formatted = SourceTextExtractor.formatPagesForStorage(current.pages)
            val updated = if (current.source.id > 0L) {
                repository.updateImportedSourceExtractedText(
                    sourceId = current.source.id,
                    extractedText = formatted,
                    pageCount = current.pages.size.coerceAtLeast(1)
                ) ?: current.source.copy(extractedText = formatted)
            } else {
                current.source.copy(extractedText = formatted)
            }
            extractedPreview.value = current.copy(
                source = updated,
                isSaving = false
            )
            statusMessage.value = "Saved extracted text for \"${current.source.title}\""
        }
    }

    fun dismissExtractedPreview() {
        extractedPreview.value = null
    }

    fun generateReviewerFromPreview() {
        val current = extractedPreview.value ?: return
        val nonBlankChunks = SourceTextExtractor.chunkPages(
            sourceName = current.sourceName,
            pages = current.pages
        )
        if (nonBlankChunks.isEmpty()) {
            extractionOrGenerationError.value = "No readable text left in '${current.sourceName}' to generate a reviewer."
            return
        }

        generationJob?.cancel()
        extractionOrGenerationError.value = null
        val formatted = SourceTextExtractor.formatPagesForStorage(current.pages)
        val sourceId = current.source.id
        val pageCount = current.pages.size.coerceAtLeast(1)
        extractedPreview.value = null

        generationJob = viewModelScope.launch {
            try {
                if (sourceId > 0L) {
                    repository.updateImportedSourceExtractedText(
                        sourceId = sourceId,
                        extractedText = formatted,
                        pageCount = pageCount
                    )
                }
                generateReviewerInternal(current.sourceName, nonBlankChunks)
            } catch (e: CancellationException) {
                throw e
            } finally {
                generationProgress.value = null
            }
        }
    }

    fun generateReviewerFromSource(source: ImportedSourceEntity) {
        generationJob?.cancel()
        extractionJob?.cancel()
        extractionOrGenerationError.value = null

        generationJob = viewModelScope.launch {
            try {
                val type = ImportedSourceType.fromRaw(source.sourceType)
                val hasRealSavedText = source.extractedText.isNotBlank() &&
                    !(type == ImportedSourceType.IMAGE && imageDimensionsRegex.matches(source.extractedText.trim()))

                val chunks = if (hasRealSavedText) {
                    sourceTextExtractor.extractFromText(source.title, source.extractedText)
                        .getOrElse { err ->
                            extractionOrGenerationError.value = err.message
                                ?: "Could not prepare text chunks for '${source.title}'."
                            return@launch
                        }
                        .chunks
                } else {
                    val extraction = extractSourceInternal(source, cropMargins = false)
                        .getOrElse { err ->
                            extractionOrGenerationError.value = err.message
                                ?: "Could not extract text from '${source.title}'."
                            return@launch
                        }
                    extractionProgress.value = null
                    if (source.id > 0L) {
                        repository.updateImportedSourceExtractedText(
                            sourceId = source.id,
                            extractedText = SourceTextExtractor.formatPagesForStorage(extraction.pages),
                            pageCount = extraction.pages.size
                        )
                    }
                    extraction.chunks
                }

                generateReviewerInternal(source.title, chunks)
            } catch (e: CancellationException) {
                throw e
            } finally {
                extractionProgress.value = null
                generationProgress.value = null
            }
        }
    }

    fun cancelReviewerGeneration() {
        generationJob?.cancel()
        generationJob = null
        generationProgress.value = null
    }

    fun dismissGenerationSummary() {
        generationSummary.value = null
    }

    fun dismissExtractionOrGenerationError() {
        extractionOrGenerationError.value = null
    }

    fun approveImportedQuestion(question: ImportedQuestionEntity) {
        viewModelScope.launch {
            repository.saveCustomQuestion(
                question.copy(reviewStatus = ReviewStatus.APPROVED.name)
            )
            statusMessage.value = "Approved question for practice bank"
        }
    }

    fun rejectImportedQuestion(question: ImportedQuestionEntity) {
        viewModelScope.launch {
            repository.saveCustomQuestion(
                question.copy(reviewStatus = ReviewStatus.REJECTED.name)
            )
            statusMessage.value = "Marked question as Rejected"
        }
    }

    fun approveImportedLesson(lesson: ImportedLessonEntity) {
        viewModelScope.launch {
            repository.saveCustomLesson(
                CustomContentCodec.withLessonReviewStatus(lesson, ReviewStatus.APPROVED)
            )
            statusMessage.value = "Approved module \"${lesson.title}\" for syllabus"
        }
    }

    fun rejectImportedLesson(lesson: ImportedLessonEntity) {
        viewModelScope.launch {
            repository.saveCustomLesson(
                CustomContentCodec.withLessonReviewStatus(lesson, ReviewStatus.REJECTED)
            )
            statusMessage.value = "Marked module \"${lesson.title}\" as Rejected"
        }
    }

    fun selectContentReviewFilter(filter: ContentReviewFilter) {
        contentReviewFilter.value = filter
    }

    fun openNeedsReviewQueue(initialFilter: ContentReviewFilter = ContentReviewFilter.PENDING) {
        queueFilter.value = initialFilter
        selectedQueueLessonIds.value = emptySet()
        selectedQueueQuestionIds.value = emptySet()
        showNeedsReviewQueue.value = true
    }

    fun dismissNeedsReviewQueue() {
        showNeedsReviewQueue.value = false
        selectedQueueLessonIds.value = emptySet()
        selectedQueueQuestionIds.value = emptySet()
    }

    fun selectQueueFilter(filter: ContentReviewFilter) {
        queueFilter.value = filter
        selectedQueueLessonIds.value = emptySet()
        selectedQueueQuestionIds.value = emptySet()
    }

    fun toggleQueueLessonSelection(lessonId: String) {
        selectedQueueLessonIds.value = selectedQueueLessonIds.value.let { current ->
            if (lessonId in current) current - lessonId else current + lessonId
        }
    }

    fun toggleQueueQuestionSelection(questionId: String) {
        selectedQueueQuestionIds.value = selectedQueueQuestionIds.value.let { current ->
            if (questionId in current) current - questionId else current + questionId
        }
    }

    fun selectAllInQueue() {
        val currentState = uiState.value
        selectedQueueLessonIds.value = currentState.queueLessons.map { it.id }.toSet()
        selectedQueueQuestionIds.value = currentState.queueQuestions.map { it.id }.toSet()
    }

    fun clearQueueSelection() {
        selectedQueueLessonIds.value = emptySet()
        selectedQueueQuestionIds.value = emptySet()
    }

    fun bulkUpdateSelectedReviewStatus(targetStatus: ReviewStatus) {
        val lessonIds = selectedQueueLessonIds.value
        val questionIds = selectedQueueQuestionIds.value
        if (lessonIds.isEmpty() && questionIds.isEmpty()) return
        selectedQueueLessonIds.value = emptySet()
        selectedQueueQuestionIds.value = emptySet()
        viewModelScope.launch {
            val (lCount, qCount) = repository.bulkUpdateReviewStatus(
                lessonIds = lessonIds,
                questionIds = questionIds,
                targetStatus = targetStatus
            )
            val total = lCount + qCount
            if (total > 0) {
                statusMessage.value = when (targetStatus) {
                    ReviewStatus.APPROVED -> "Approved $total item(s) into live reviewer bank"
                    ReviewStatus.REJECTED -> "Rejected $total item(s)"
                    ReviewStatus.PENDING -> "Moved $total item(s) to Pending review"
                }
            }
        }
    }

    fun bulkApproveAllPendingInQueue() {
        val currentState = uiState.value
        val pendingLessonIds = currentState.importedLessons
            .filter { CustomContentCodec.lessonReviewStatus(it) == ReviewStatus.PENDING }
            .map { it.id }
            .toSet()
        val pendingQuestionIds = currentState.importedQuestions
            .filter { CustomContentCodec.normalizeReviewStatus(it.reviewStatus) == ReviewStatus.PENDING }
            .map { it.id }
            .toSet()
        if (pendingLessonIds.isEmpty() && pendingQuestionIds.isEmpty()) return
        selectedQueueLessonIds.value = emptySet()
        selectedQueueQuestionIds.value = emptySet()
        viewModelScope.launch {
            val (lCount, qCount) = repository.bulkUpdateReviewStatus(
                lessonIds = pendingLessonIds,
                questionIds = pendingQuestionIds,
                targetStatus = ReviewStatus.APPROVED
            )
            statusMessage.value = "Approved all ${lCount + qCount} pending item(s)"
        }
    }

    fun openPasteTextDialog() {
        showPasteTextDialog.value = true
    }

    fun dismissPasteTextDialog() {
        showPasteTextDialog.value = false
    }

    fun importPastedTextAndExtract(
        title: String,
        rawText: String,
        folder: BleptComponent = BleptComponent.GENERAL_EDUCATION
    ) {
        extractionJob?.cancel()
        extractionOrGenerationError.value = null
        extractionJob = viewModelScope.launch {
            try {
                val saved = repository.importPastedText(title, rawText)
                    .getOrElse { err ->
                        extractionOrGenerationError.value = err.message ?: "Could not save pasted notes."
                        return@launch
                    }
                sourceFolderStore.setFolder(saved.fileName, folder)
                showPasteTextDialog.value = false
                val extraction = sourceTextExtractor.extractFromText(saved.title, saved.extractedText)
                    .getOrElse { err ->
                        extractionOrGenerationError.value = err.message ?: "Could not prepare pasted notes."
                        return@launch
                    }
                val formatted = SourceTextExtractor.formatPagesForStorage(extraction.pages)
                val updated = repository.updateImportedSourceExtractedText(
                    sourceId = saved.id,
                    extractedText = formatted,
                    pageCount = extraction.pages.size
                ) ?: saved
                extractedPreview.value = ExtractedSourcePreviewState(
                    source = updated,
                    sourceName = extraction.sourceName,
                    pages = extraction.pages,
                    chunks = extraction.chunks,
                    removedRepeatedLines = extraction.removedRepeatedLines,
                    cropMargins = false
                )
            } catch (e: CancellationException) {
                throw e
            } finally {
                extractionProgress.value = null
            }
        }
    }

    fun importPastedTextAndGenerate(
        title: String,
        rawText: String,
        folder: BleptComponent = BleptComponent.GENERAL_EDUCATION
    ) {
        generationJob?.cancel()
        extractionJob?.cancel()
        extractionOrGenerationError.value = null
        generationJob = viewModelScope.launch {
            try {
                val saved = repository.importPastedText(title, rawText)
                    .getOrElse { err ->
                        extractionOrGenerationError.value = err.message ?: "Could not save pasted notes."
                        return@launch
                    }
                sourceFolderStore.setFolder(saved.fileName, folder)
                showPasteTextDialog.value = false
                val extraction = sourceTextExtractor.extractFromText(saved.title, saved.extractedText)
                    .getOrElse { err ->
                        extractionOrGenerationError.value = err.message ?: "Could not prepare text chunks."
                        return@launch
                    }
                val formatted = SourceTextExtractor.formatPagesForStorage(extraction.pages)
                repository.updateImportedSourceExtractedText(
                    sourceId = saved.id,
                    extractedText = formatted,
                    pageCount = extraction.pages.size
                )
                generateReviewerInternal(saved.title, extraction.chunks)
            } catch (e: CancellationException) {
                throw e
            } finally {
                extractionProgress.value = null
                generationProgress.value = null
            }
        }
    }

    private suspend fun extractSourceInternal(
        source: ImportedSourceEntity,
        cropMargins: Boolean
    ): Result<SourceExtractionResult> {
        val type = ImportedSourceType.fromRaw(source.sourceType)
        val file = repository.importedSourceFileFor(source.fileName)
        return if (file != null && file.exists()) {
            sourceTextExtractor.extractFromFile(
                file = file,
                sourceName = source.title,
                sourceType = type,
                cropMarginsPercent = if (cropMargins) 0.05f else 0f,
                onProgress = { progress -> extractionProgress.value = progress }
            )
        } else if (
            source.extractedText.isNotBlank() &&
            !(type == ImportedSourceType.IMAGE && imageDimensionsRegex.matches(source.extractedText.trim()))
        ) {
            sourceTextExtractor.extractFromText(
                sourceName = source.title,
                rawText = source.extractedText
            )
        } else {
            Result.failure(
                IllegalStateException("Source file '${source.title}' could not be found on disk.")
            )
        }
    }

    private suspend fun generateReviewerInternal(
        sourceName: String,
        chunks: List<SourceTextChunk>
    ) {
        val result = sourceStudyGenerator.generateFromChunks(
            chunks = chunks,
            onProgress = { progress -> generationProgress.value = progress }
        )
        result.onSuccess { generated ->
            repository.saveGeneratedReviewer(
                lessons = generated.lessons,
                questions = generated.questions
            )
            generationSummary.value = generated
            statusMessage.value = "Generated ${generated.lessons.size} lesson(s) and " +
                "${generated.questions.size} check question(s) (Pending review)"
        }.onFailure { err ->
            extractionOrGenerationError.value = err.message
                ?: "Failed to generate reviewer for '$sourceName'."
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

    private data class StudyPipelineOverlaySnapshot(
        val extractionProgress: ExtractionProgress?,
        val extractedPreview: ExtractedSourcePreviewState?,
        val generationProgress: StudyGenerationProgress?,
        val generationSummary: ReviewerGenerationResult?,
        val extractionOrGenerationError: String?
    )

    private data class ReviewQueueOverlaySnapshot(
        val contentReviewFilter: ContentReviewFilter,
        val showNeedsReviewQueue: Boolean,
        val queueFilter: ContentReviewFilter,
        val selectedQueueLessonIds: Set<String>,
        val selectedQueueQuestionIds: Set<String>
    )

    private data class UiOverlaySnapshot(
        val contentImportDialog: ContentImportDialogState?,
        val pendingDeleteContent: ImportedContentDeleteTarget?,
        val statusMessage: String?,
        val pipeline: StudyPipelineOverlaySnapshot,
        val reviewQueue: ReviewQueueOverlaySnapshot,
        val showPasteTextDialog: Boolean,
        val selectedFolder: BleptComponent?,
        val pendingSourceUpload: PendingSourceUpload?
    )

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
        val importedQuestions: List<ImportedQuestionEntity>,
        val sourceFolders: Map<String, BleptComponent>
    )

    private companion object {
        val imageDimensionsRegex = Regex("^\\d+\\s*[×x]\\s*\\d+\\s*px$", RegexOption.IGNORE_CASE)
    }
}
