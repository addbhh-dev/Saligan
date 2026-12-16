package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import com.example.data.local.OfflinePageStorage
import com.example.data.local.VideoLibraryStore
import com.example.data.local.VideoOfflineDownloader
import com.example.domain.VideoUrlClassifier
import com.example.domain.VideoUrlResult
import com.example.domain.model.BleptComponent
import com.example.domain.model.StudyVideoItem
import com.example.domain.model.VideoSourceKind
import com.example.domain.model.formatVideoFileSize
import com.example.media.VideoPlaybackManager
import com.example.media.VideoPlaybackUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private data class VideoFilterState(
    val searchQuery: String = "",
    val selectedComponentFilter: BleptComponent? = null,
    val selectedKindFilter: VideoSourceKind? = null,
    val onlyBookmarked: Boolean = false,
    val onlyOffline: Boolean = false
)

private data class VideoDialogState(
    val showAddUrlDialog: Boolean = false,
    val editingVideo: StudyVideoItem? = null,
    val pendingDeleteVideo: StudyVideoItem? = null,
    val statusMessage: String? = null,
    val downloadingProgress: Map<String, Float?> = emptyMap()
)

data class VideosUiState(
    val videos: List<StudyVideoItem> = emptyList(),
    val allVideosCount: Int = 0,
    val folderCounts: Map<BleptComponent, Int> = emptyMap(),
    val bookmarkedCount: Int = 0,
    val watchedCount: Int = 0,
    val offlineSavedCount: Int = 0,
    val downloadingProgress: Map<String, Float?> = emptyMap(),
    val playbackState: VideoPlaybackUiState = VideoPlaybackUiState(),
    val player: Player? = null,
    val searchQuery: String = "",
    val selectedComponentFilter: BleptComponent? = null,
    val selectedKindFilter: VideoSourceKind? = null,
    val onlyBookmarked: Boolean = false,
    val onlyOffline: Boolean = false,
    val showAddUrlDialog: Boolean = false,
    val editingVideo: StudyVideoItem? = null,
    val pendingDeleteVideo: StudyVideoItem? = null,
    val statusMessage: String? = null
) {
    fun isDownloading(videoId: String): Boolean = downloadingProgress.containsKey(videoId)
}

class VideosViewModel(
    private val videoStore: VideoLibraryStore,
    private val playbackManager: VideoPlaybackManager,
    private val offlineStorage: OfflinePageStorage = playbackManager.offlineStorage,
    private val downloader: VideoOfflineDownloader = VideoOfflineDownloader(offlineStorage)
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedComponentFilter = MutableStateFlow<BleptComponent?>(null)
    private val selectedKindFilter = MutableStateFlow<VideoSourceKind?>(null)
    private val onlyBookmarked = MutableStateFlow(false)
    private val onlyOffline = MutableStateFlow(false)

    private val showAddUrlDialog = MutableStateFlow(false)
    private val editingVideo = MutableStateFlow<StudyVideoItem?>(null)
    private val pendingDeleteVideo = MutableStateFlow<StudyVideoItem?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val downloadingProgress = MutableStateFlow<Map<String, Float?>>(emptyMap())

    private val downloadJobs = mutableMapOf<String, Job>()

    init {
        reconcileOfflineFiles()
    }

    private val filterFlow = combine(
        searchQuery,
        selectedComponentFilter,
        selectedKindFilter,
        onlyBookmarked,
        onlyOffline
    ) { query, component, kind, bookmarked, offlineOnly ->
        VideoFilterState(
            searchQuery = query,
            selectedComponentFilter = component,
            selectedKindFilter = kind,
            onlyBookmarked = bookmarked,
            onlyOffline = offlineOnly
        )
    }

    private val dialogFlow = combine(
        showAddUrlDialog,
        editingVideo,
        pendingDeleteVideo,
        statusMessage,
        downloadingProgress
    ) { showAdd, editing, pendingDelete, message, downloads ->
        VideoDialogState(
            showAddUrlDialog = showAdd,
            editingVideo = editing,
            pendingDeleteVideo = pendingDelete,
            statusMessage = message,
            downloadingProgress = downloads
        )
    }

    val uiState: StateFlow<VideosUiState> = combine(
        videoStore.videos,
        filterFlow,
        playbackManager.playbackState,
        playbackManager.player,
        dialogFlow
    ) { allVideos, filters, playback, player, dialogs ->
        val query = filters.searchQuery.trim()
        val filtered = allVideos.filter { video ->
            val matchesComponent = filters.selectedComponentFilter == null ||
                video.component == filters.selectedComponentFilter
            val matchesKind = filters.selectedKindFilter == null ||
                video.kind == filters.selectedKindFilter
            val matchesBookmark = !filters.onlyBookmarked || video.isBookmarked
            val matchesOffline = !filters.onlyOffline || video.hasOfflineCopy || video.kind == VideoSourceKind.LOCAL_FILE
            val matchesQuery = query.isEmpty() ||
                video.title.contains(query, ignoreCase = true) ||
                video.notes.contains(query, ignoreCase = true) ||
                video.sourceUri.contains(query, ignoreCase = true) ||
                video.component.title.contains(query, ignoreCase = true)
            matchesComponent && matchesKind && matchesBookmark && matchesOffline && matchesQuery
        }

        val folderCounts = BleptComponent.entries.associateWith { comp ->
            allVideos.count { it.component == comp }
        }

        VideosUiState(
            videos = filtered,
            allVideosCount = allVideos.size,
            folderCounts = folderCounts,
            bookmarkedCount = allVideos.count { it.isBookmarked },
            watchedCount = allVideos.count { it.isWatched },
            offlineSavedCount = allVideos.count { it.hasOfflineCopy },
            downloadingProgress = dialogs.downloadingProgress,
            playbackState = playback,
            player = player,
            searchQuery = filters.searchQuery,
            selectedComponentFilter = filters.selectedComponentFilter,
            selectedKindFilter = filters.selectedKindFilter,
            onlyBookmarked = filters.onlyBookmarked,
            onlyOffline = filters.onlyOffline,
            showAddUrlDialog = dialogs.showAddUrlDialog,
            editingVideo = dialogs.editingVideo,
            pendingDeleteVideo = dialogs.pendingDeleteVideo,
            statusMessage = dialogs.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VideosUiState()
    )

    private fun reconcileOfflineFiles() {
        videoStore.getAll().forEach { item ->
            if (item.isOfflineSaved && !offlineStorage.videoExists(item.offlineFileName)) {
                videoStore.clearOfflineSaved(item.id)
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onSelectComponentFilter(component: BleptComponent?) {
        selectedComponentFilter.value = if (selectedComponentFilter.value == component) null else component
    }

    fun onSelectKindFilter(kind: VideoSourceKind?) {
        selectedKindFilter.value = if (selectedKindFilter.value == kind) null else kind
    }

    fun toggleOnlyBookmarked() {
        onlyBookmarked.value = !onlyBookmarked.value
    }

    fun toggleOnlyOffline() {
        onlyOffline.value = !onlyOffline.value
    }

    fun openAddUrlDialog() {
        editingVideo.value = null
        showAddUrlDialog.value = true
    }

    fun findVideoById(videoId: String): StudyVideoItem? = videoStore.getVideoById(videoId)

    fun startEditVideo(video: StudyVideoItem) {
        editingVideo.value = video
        showAddUrlDialog.value = true
    }

    fun dismissAddEditDialog() {
        showAddUrlDialog.value = false
        editingVideo.value = null
    }

    fun requestDeleteVideo(video: StudyVideoItem) {
        pendingDeleteVideo.value = video
    }

    fun dismissDeleteVideo() {
        pendingDeleteVideo.value = null
    }

    fun confirmDeleteVideo() {
        val target = pendingDeleteVideo.value ?: return
        pendingDeleteVideo.value = null
        downloadJobs.remove(target.id)?.cancel()
        downloadingProgress.update { it - target.id }
        offlineStorage.deleteVideoFile(target.offlineFileName)
        if (playbackManager.playbackState.value.activeVideo?.id == target.id) {
            playbackManager.stopAndDismissPlayer()
        }
        videoStore.deleteVideo(target.id)
        statusMessage.value = "Removed \"${target.title}\""
    }

    fun addLocalVideo(
        uriString: String,
        displayTitle: String,
        component: BleptComponent = BleptComponent.PROFESSIONAL_EDUCATION,
        notes: String = ""
    ): StudyVideoItem {
        val existing = videoStore.findBySourceUri(uriString)
        if (existing != null) {
            statusMessage.value = "\"${existing.title}\" is already in your video library."
            return existing
        }
        val cleanTitle = displayTitle
            .substringBeforeLast('.')
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
            .ifBlank { displayTitle.trim().ifBlank { "Local Study Video" } }
        val item = StudyVideoItem(
            id = "vid_${UUID.randomUUID()}",
            title = cleanTitle,
            sourceUri = uriString,
            kind = VideoSourceKind.LOCAL_FILE,
            component = component,
            notes = notes.trim()
        )
        videoStore.addOrUpdateVideo(item)
        statusMessage.value = "Added local video: \"$cleanTitle\""
        return item
    }

    fun saveVideoDialog(
        rawUrl: String,
        customTitle: String,
        component: BleptComponent,
        notes: String
    ): String? {
        val existing = editingVideo.value
        if (existing != null && existing.kind == VideoSourceKind.LOCAL_FILE) {
            val cleanTitle = customTitle.trim().ifBlank { existing.title }
            val updated = existing.copy(
                title = cleanTitle,
                component = component,
                notes = notes.trim()
            )
            videoStore.addOrUpdateVideo(updated)
            dismissAddEditDialog()
            statusMessage.value = "Updated \"$cleanTitle\""
            return null
        }

        when (val classified = VideoUrlClassifier.classifyWebVideoUrl(rawUrl)) {
            is VideoUrlResult.Invalid -> return classified.message
            is VideoUrlResult.Valid -> {
                val cleanTitle = customTitle.trim().ifBlank { classified.suggestedTitle }
                val sourceChanged = existing != null && existing.sourceUri != classified.normalizedUrl
                if (sourceChanged && existing != null) {
                    downloadJobs.remove(existing.id)?.cancel()
                    downloadingProgress.update { it - existing.id }
                    offlineStorage.deleteVideoFile(existing.offlineFileName)
                }
                val item = if (existing != null) {
                    existing.copy(
                        title = cleanTitle,
                        sourceUri = classified.normalizedUrl,
                        kind = classified.kind,
                        component = component,
                        notes = notes.trim(),
                        durationMs = if (sourceChanged || classified.kind == VideoSourceKind.YOUTUBE) 0L else existing.durationMs,
                        lastPositionMs = if (sourceChanged || classified.kind == VideoSourceKind.YOUTUBE) 0L else existing.lastPositionMs,
                        isOfflineSaved = if (sourceChanged || classified.kind == VideoSourceKind.YOUTUBE) false else existing.isOfflineSaved,
                        offlineSavedAt = if (sourceChanged || classified.kind == VideoSourceKind.YOUTUBE) 0L else existing.offlineSavedAt,
                        offlineFileName = if (sourceChanged || classified.kind == VideoSourceKind.YOUTUBE) "" else existing.offlineFileName,
                        offlineFileSizeBytes = if (sourceChanged || classified.kind == VideoSourceKind.YOUTUBE) 0L else existing.offlineFileSizeBytes
                    )
                } else {
                    StudyVideoItem(
                        id = "vid_${UUID.randomUUID()}",
                        title = cleanTitle,
                        sourceUri = classified.normalizedUrl,
                        kind = classified.kind,
                        component = component,
                        notes = notes.trim()
                    )
                }
                videoStore.addOrUpdateVideo(item)
                dismissAddEditDialog()
                statusMessage.value = when (classified.kind) {
                    VideoSourceKind.YOUTUBE -> "Saved YouTube link: \"$cleanTitle\" (opens in Saligan)"
                    VideoSourceKind.DIRECT_URL -> "Saved video stream: \"$cleanTitle\""
                    VideoSourceKind.LOCAL_FILE -> "Saved \"$cleanTitle\""
                }
                return null
            }
        }
    }

    fun toggleBookmark(videoId: String) {
        videoStore.toggleBookmark(videoId)
    }

    fun toggleWatched(videoId: String) {
        videoStore.toggleWatched(videoId)
    }

    fun toggleOfflineSaved(videoId: String) {
        val video = videoStore.getVideoById(videoId) ?: return
        if (downloadJobs.containsKey(videoId)) {
            cancelOfflineDownload(videoId)
        } else if (video.hasOfflineCopy && offlineStorage.videoExists(video.offlineFileName)) {
            removeOfflineCopy(videoId)
        } else {
            makeVideoOffline(videoId)
        }
    }

    fun makeVideoOffline(videoId: String) {
        val video = videoStore.getVideoById(videoId) ?: return
        when (video.kind) {
            VideoSourceKind.LOCAL_FILE -> {
                statusMessage.value = "Local device videos are already stored offline."
                return
            }
            VideoSourceKind.YOUTUBE -> {
                statusMessage.value = "YouTube links stream inside Saligan and cannot be downloaded offline here."
                return
            }
            VideoSourceKind.DIRECT_URL -> Unit
        }

        if (video.hasOfflineCopy && offlineStorage.videoExists(video.offlineFileName)) {
            statusMessage.value = "\"${video.title}\" is already saved offline."
            return
        }
        if (downloadJobs[videoId]?.isActive == true) {
            return
        }

        downloadingProgress.update { it + (videoId to 0f) }
        val job = viewModelScope.launch {
            try {
                val result = downloader.downloadVideo(video.id, video.sourceUri) { fraction ->
                    downloadingProgress.update { it + (videoId to fraction) }
                }
                result
                    .onSuccess { downloaded ->
                        videoStore.markOfflineSaved(
                            videoId = video.id,
                            fileName = downloaded.fileName,
                            fileSizeBytes = downloaded.fileSizeBytes
                        )
                        playbackManager.refreshActiveVideo(video.id)
                        statusMessage.value = "Saved \"${video.title}\" offline (${formatVideoFileSize(downloaded.fileSizeBytes)})."
                    }
                    .onFailure { err ->
                        statusMessage.value = err.message ?: "Could not save \"${video.title}\" offline."
                    }
            } catch (_: CancellationException) {
                statusMessage.value = "Cancelled offline download for \"${video.title}\"."
            } finally {
                downloadJobs.remove(videoId)
                downloadingProgress.update { it - videoId }
            }
        }
        downloadJobs[videoId] = job
    }

    fun cancelOfflineDownload(videoId: String) {
        downloadJobs.remove(videoId)?.cancel()
        downloadingProgress.update { it - videoId }
    }

    fun removeOfflineCopy(videoId: String) {
        val video = videoStore.getVideoById(videoId) ?: return
        downloadJobs.remove(videoId)?.cancel()
        downloadingProgress.update { it - videoId }
        offlineStorage.deleteVideoFile(video.offlineFileName)
        videoStore.clearOfflineSaved(videoId)
        playbackManager.refreshActiveVideo(videoId)
        statusMessage.value = "Removed offline copy for \"${video.title}\"."
    }

    fun saveVideoLinkAndMakeOffline(
        rawUrl: String,
        suggestedTitle: String? = null,
        component: BleptComponent = BleptComponent.GENERAL_EDUCATION
    ): Result<StudyVideoItem> {
        return when (val classified = VideoUrlClassifier.classifyWebVideoUrl(rawUrl)) {
            is VideoUrlResult.Invalid -> {
                statusMessage.value = classified.message
                Result.failure(IllegalArgumentException(classified.message))
            }
            is VideoUrlResult.Valid -> {
                if (classified.kind == VideoSourceKind.YOUTUBE) {
                    val msg = "YouTube links stream inside Saligan and cannot be downloaded offline."
                    statusMessage.value = msg
                    return Result.failure(IllegalArgumentException(msg))
                }
                val existing = videoStore.findBySourceUri(classified.normalizedUrl)
                val item = existing ?: StudyVideoItem(
                    id = "vid_${UUID.randomUUID()}",
                    title = suggestedTitle?.trim()?.takeIf { it.isNotBlank() } ?: classified.suggestedTitle,
                    sourceUri = classified.normalizedUrl,
                    kind = VideoSourceKind.DIRECT_URL,
                    component = component
                ).also { videoStore.addOrUpdateVideo(it) }

                makeVideoOffline(item.id)
                Result.success(item)
            }
        }
    }

    fun onPlayVideo(context: Context, video: StudyVideoItem) {
        if (video.kind == VideoSourceKind.YOUTUBE || VideoUrlClassifier.isYouTubeUrl(video.sourceUri)) {
            playbackManager.openYouTubeExternally(context, video)
                .onFailure { err ->
                    statusMessage.value = err.message ?: "Unable to open YouTube link."
                }
        } else {
            playbackManager.playInApp(video, expandPlayer = true)
        }
    }

    fun openYouTubeExternally(context: Context, video: StudyVideoItem) {
        playbackManager.openYouTubeExternally(context, video)
            .onFailure { err ->
                statusMessage.value = err.message ?: "Unable to open YouTube link."
            }
    }

    fun togglePlayPause() = playbackManager.togglePlayPause()

    fun seekTo(positionMs: Long) = playbackManager.seekTo(positionMs)

    fun seekBy(deltaMs: Long) = playbackManager.seekBy(deltaMs)

    fun setPlaybackSpeed(speed: Float) = playbackManager.setPlaybackSpeed(speed)

    fun expandPlayer() = playbackManager.expandPlayer()

    fun minimizePlayer() = playbackManager.minimizePlayer()

    fun stopAndDismissPlayer() = playbackManager.stopAndDismissPlayer()

    fun clearPlaybackError() = playbackManager.clearError()

    fun clearStatusMessage() {
        statusMessage.value = null
    }

    fun setStatusMessage(message: String) {
        statusMessage.value = message
    }
}
