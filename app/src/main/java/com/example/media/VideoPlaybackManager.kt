package com.example.media

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.local.OfflinePageStorage
import com.example.data.local.VideoLibraryStore
import com.example.domain.VideoUrlClassifier
import com.example.domain.model.StudyVideoItem
import com.example.domain.model.VideoSourceKind
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class VideoPlaybackUiState(
    val activeVideo: StudyVideoItem? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val isPlayerExpanded: Boolean = false,
    val isPlayingOfflineCopy: Boolean = false,
    val playbackError: String? = null
)

class VideoPlaybackManager(
    context: Context,
    private val videoStore: VideoLibraryStore,
    internal val offlineStorage: OfflinePageStorage = OfflinePageStorage(context.applicationContext)
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _playbackState = MutableStateFlow(VideoPlaybackUiState())
    val playbackState: StateFlow<VideoPlaybackUiState> = _playbackState.asStateFlow()

    private val _player = MutableStateFlow<Player?>(null)
    val player: StateFlow<Player?> = _player.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var pendingPlayRequest: Pair<StudyVideoItem, Boolean>? = null
    private var positionTickerJob: Job? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncFromController()
            if (isPlaying) startTicker() else stopTicker()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncFromController()
            if (playbackState == Player.STATE_ENDED) {
                stopTicker()
                val ctrl = controller
                val videoId = ctrl?.currentMediaItem?.mediaId
                if (ctrl != null && !videoId.isNullOrBlank()) {
                    val dur = if (ctrl.duration != C.TIME_UNSET && ctrl.duration > 0L) ctrl.duration else 0L
                    videoStore.updatePlaybackProgress(videoId, dur, dur)
                }
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncFromController()
        }

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
            _playbackState.update { it.copy(playbackSpeed = playbackParameters.speed) }
        }

        override fun onPlayerError(error: PlaybackException) {
            stopTicker()
            val friendly = when (error.errorCode) {
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                    "Network error while streaming video. Check your connection and retry."
                PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND,
                PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE,
                PlaybackException.ERROR_CODE_IO_NO_PERMISSION ->
                    "Could not open this local video file. Re-select it to play."
                PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED,
                PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
                PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ->
                    "This video format is unsupported or corrupted."
                else -> error.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Playback error (${error.errorCodeName})."
            }
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    playbackError = friendly
                )
            }
        }
    }

    fun connect() {
        if (controller != null || controllerFuture != null) return
        val sessionToken = SessionToken(
            appContext,
            ComponentName(appContext, VideoPlaybackService::class.java)
        )
        val future = MediaController.Builder(appContext, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching { future.get() }
                    .onSuccess { built ->
                        if (controllerFuture !== future) {
                            built.release()
                            return@onSuccess
                        }
                        controller = built
                        _player.value = built
                        built.addListener(playerListener)
                        syncFromController()
                        if (built.isPlaying) startTicker()
                        val queued = pendingPlayRequest
                        if (queued != null) {
                            pendingPlayRequest = null
                            startPlaybackOnController(built, queued.first, queued.second)
                        }
                    }
                    .onFailure { err ->
                        controllerFuture = null
                        controller = null
                        _player.value = null
                        pendingPlayRequest = null
                        _playbackState.update {
                            it.copy(
                                isBuffering = false,
                                isPlaying = false,
                                playbackError = err.message ?: "Unable to connect to video player service."
                            )
                        }
                    }
            },
            ContextCompat.getMainExecutor(appContext)
        )
    }

    fun disconnect() {
        stopTicker()
        pendingPlayRequest = null
        controller?.removeListener(playerListener)
        controller = null
        _player.value = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
    }

    fun playInApp(video: StudyVideoItem, expandPlayer: Boolean = true) {
        if (video.kind == VideoSourceKind.YOUTUBE || VideoUrlClassifier.isYouTubeUrl(video.sourceUri)) {
            _playbackState.update {
                it.copy(playbackError = "YouTube links open in the YouTube app and are not played in the background.")
            }
            return
        }

        val latest = videoStore.getVideoById(video.id) ?: video
        val resolved = resolveVideoPlaybackUri(latest)
        if (resolved == null) {
            _playbackState.update {
                it.copy(
                    activeVideo = latest,
                    isPlayerExpanded = expandPlayer,
                    isPlaying = false,
                    isBuffering = false,
                    isPlayingOfflineCopy = false,
                    playbackError = "Video source is missing or invalid."
                )
            }
            return
        }

        if ((latest.kind == VideoSourceKind.LOCAL_FILE || resolved.second) && !isLocalUriReadable(resolved.first)) {
            _playbackState.update {
                it.copy(
                    activeVideo = latest,
                    isPlayerExpanded = expandPlayer,
                    isPlaying = false,
                    isBuffering = false,
                    isPlayingOfflineCopy = false,
                    playbackError = "Cannot access this local video file. Re-select it to play."
                )
            }
            return
        }

        _playbackState.update {
            it.copy(
                activeVideo = latest,
                isPlayerExpanded = expandPlayer,
                isPlayingOfflineCopy = resolved.second,
                playbackError = null
            )
        }

        val currentController = controller
        if (currentController != null) {
            startPlaybackOnController(currentController, latest, expandPlayer)
        } else {
            pendingPlayRequest = latest to expandPlayer
            connect()
        }
    }

    private fun startPlaybackOnController(
        ctrl: MediaController,
        video: StudyVideoItem,
        expandPlayer: Boolean
    ) {
        val resolved = resolveVideoPlaybackUri(video) ?: return
        val playableUri = resolved.first
        val usingOfflineCopy = resolved.second
        val resumeMs = VideoLibraryStore.computeResumePositionMs(video)
        val mediaItem = MediaItem.Builder()
            .setMediaId(video.id)
            .setUri(playableUri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(video.title)
                    .setDisplayTitle(video.title)
                    .setArtist(video.component.title)
                    .build()
            )
            .build()

        runCatching {
            ctrl.setMediaItem(mediaItem, resumeMs)
            ctrl.prepare()
            ctrl.play()
            videoStore.markPlayedNow(video.id)
            _playbackState.update {
                it.copy(
                    activeVideo = video,
                    currentPositionMs = resumeMs,
                    durationMs = video.durationMs,
                    isPlayerExpanded = expandPlayer,
                    isPlayingOfflineCopy = usingOfflineCopy,
                    playbackError = null
                )
            }
        }.onFailure { err ->
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    playbackError = err.message ?: "Failed to start video playback."
                )
            }
        }
    }

    fun togglePlayPause() {
        val ctrl = controller
        if (ctrl == null) {
            _playbackState.value.activeVideo?.let { playInApp(it, _playbackState.value.isPlayerExpanded) }
            return
        }
        if (ctrl.playerError != null) {
            _playbackState.value.activeVideo?.let { playInApp(it, _playbackState.value.isPlayerExpanded) }
            return
        }
        if (ctrl.isPlaying) {
            ctrl.pause()
        } else {
            if (ctrl.playbackState == Player.STATE_ENDED) {
                ctrl.seekTo(0L)
            }
            if (ctrl.playbackState == Player.STATE_IDLE) {
                ctrl.prepare()
            }
            ctrl.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val ctrl = controller ?: return
        val safePos = positionMs.coerceAtLeast(0L)
        ctrl.seekTo(safePos)
        _playbackState.update { it.copy(currentPositionMs = safePos) }
    }

    fun seekBy(deltaMs: Long) {
        val ctrl = controller ?: return
        val duration = if (ctrl.duration != C.TIME_UNSET && ctrl.duration > 0L) ctrl.duration else Long.MAX_VALUE
        val target = (ctrl.currentPosition + deltaMs).coerceIn(0L, duration)
        seekTo(target)
    }

    fun setPlaybackSpeed(speed: Float) {
        val safeSpeed = speed.coerceIn(0.5f, 2.0f)
        controller?.setPlaybackSpeed(safeSpeed)
        _playbackState.update { it.copy(playbackSpeed = safeSpeed) }
    }

    fun expandPlayer() {
        if (_playbackState.value.activeVideo != null) {
            _playbackState.update { it.copy(isPlayerExpanded = true) }
        }
    }

    fun minimizePlayer() {
        _playbackState.update { it.copy(isPlayerExpanded = false) }
    }

    fun stopAndDismissPlayer() {
        stopTicker()
        val ctrl = controller
        if (ctrl != null) {
            val activeId = ctrl.currentMediaItem?.mediaId
            if (!activeId.isNullOrBlank()) {
                val dur = if (ctrl.duration != C.TIME_UNSET && ctrl.duration > 0L) ctrl.duration else 0L
                videoStore.updatePlaybackProgress(activeId, ctrl.currentPosition.coerceAtLeast(0L), dur)
            }
            ctrl.stop()
            ctrl.clearMediaItems()
        }
        _playbackState.value = VideoPlaybackUiState()
    }

    fun clearError() {
        _playbackState.update { it.copy(playbackError = null) }
    }

    fun refreshActiveVideo(videoId: String) {
        val updated = videoStore.getVideoById(videoId) ?: return
        _playbackState.update { current ->
            if (current.activeVideo?.id == videoId) {
                val usingOffline = updated.hasOfflineCopy && offlineStorage.videoExists(updated.offlineFileName)
                current.copy(
                    activeVideo = updated,
                    isPlayingOfflineCopy = current.isPlayingOfflineCopy && usingOffline
                )
            } else {
                current
            }
        }
    }

    fun openYouTubeExternally(context: Context, video: StudyVideoItem): Result<Unit> {
        // Pause any in-app video so audio does not overlap with YouTube.
        if (controller?.isPlaying == true) {
            controller?.pause()
        }
        videoStore.markPlayedNow(video.id)

        val uri = runCatching { Uri.parse(video.sourceUri) }.getOrNull()
            ?: return Result.failure(IllegalArgumentException("Invalid YouTube link."))

        val ytIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage(YOUTUBE_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(ytIntent)
            Result.success(Unit)
        } catch (_: ActivityNotFoundException) {
            val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(fallbackIntent)
                Result.success(Unit)
            } catch (_: ActivityNotFoundException) {
                Result.failure(IllegalStateException("No YouTube or browser app found to open this video."))
            } catch (e: Exception) {
                Result.failure(e)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun syncFromController() {
        val ctrl = controller ?: return
        val mediaId = ctrl.currentMediaItem?.mediaId
        val matchedVideo = if (!mediaId.isNullOrBlank()) {
            videoStore.getVideoById(mediaId)
        } else {
            null
        }
        val duration = if (ctrl.duration != C.TIME_UNSET && ctrl.duration > 0L) {
            ctrl.duration
        } else {
            matchedVideo?.durationMs ?: 0L
        }
        val position = ctrl.currentPosition.coerceAtLeast(0L)
        _playbackState.update { current ->
            current.copy(
                activeVideo = matchedVideo ?: current.activeVideo,
                isPlaying = ctrl.isPlaying,
                isBuffering = ctrl.playbackState == Player.STATE_BUFFERING,
                currentPositionMs = position,
                durationMs = duration,
                playbackSpeed = ctrl.playbackParameters.speed
            )
        }
    }

    private fun startTicker() {
        if (positionTickerJob?.isActive == true) return
        positionTickerJob = scope.launch {
            while (isActive) {
                val ctrl = controller ?: break
                val duration = if (ctrl.duration != C.TIME_UNSET && ctrl.duration > 0L) {
                    ctrl.duration
                } else {
                    _playbackState.value.durationMs
                }
                _playbackState.update {
                    it.copy(
                        currentPositionMs = ctrl.currentPosition.coerceAtLeast(0L),
                        durationMs = duration,
                        isPlaying = ctrl.isPlaying,
                        isBuffering = ctrl.playbackState == Player.STATE_BUFFERING
                    )
                }
                delay(500L)
            }
        }
    }

    private fun stopTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = null
    }

    internal fun resolveVideoPlaybackUri(video: StudyVideoItem): Pair<Uri, Boolean>? {
        if (video.isOfflineSaved && video.offlineFileName.isNotBlank()) {
            val offlineFile = offlineStorage.videoFileFor(video.offlineFileName)
            if (offlineFile != null && offlineFile.exists() && offlineFile.length() > 0L) {
                return Uri.fromFile(offlineFile) to true
            }
        }
        val remoteOrLocal = resolvePlayableUri(video.sourceUri) ?: return null
        return remoteOrLocal to false
    }

    private fun resolvePlayableUri(raw: String): Uri? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return if (trimmed.startsWith("/")) {
            Uri.fromFile(File(trimmed))
        } else {
            runCatching { Uri.parse(trimmed) }.getOrNull()
        }
    }

    private fun isLocalUriReadable(uri: Uri): Boolean {
        return when (uri.scheme?.lowercase()) {
            "file" -> {
                val path = uri.path ?: return false
                File(path).let { it.exists() && it.canRead() }
            }
            "content" -> runCatching {
                appContext.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
            }.getOrDefault(false)
            else -> true
        }
    }

    companion object {
        const val YOUTUBE_PACKAGE = "com.google.android.youtube"
    }
}
