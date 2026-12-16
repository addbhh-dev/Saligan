package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.domain.VideoUrlClassifier
import com.example.domain.VideoUrlResult
import com.example.domain.model.BleptComponent
import com.example.domain.model.StudyVideoItem
import com.example.domain.model.VideoSourceKind
import com.example.domain.model.formatVideoFileSize
import com.example.domain.model.formatVideoTimestamp
import com.example.media.VideoPlaybackUiState
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.VideosUiState

@Composable
fun VideosScreen(
    state: VideosUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectComponentFilter: (BleptComponent?) -> Unit,
    onSelectKindFilter: (VideoSourceKind?) -> Unit,
    onToggleOnlyBookmarked: () -> Unit,
    onToggleOnlyOffline: () -> Unit,
    onAddLocalVideo: (String, String, BleptComponent, String) -> Unit,
    onOpenAddUrlDialog: () -> Unit,
    onStartEditVideo: (StudyVideoItem) -> Unit,
    onDismissAddEditDialog: () -> Unit,
    onSaveVideoDialog: (String, String, BleptComponent, String) -> String?,
    onRequestDeleteVideo: (StudyVideoItem) -> Unit,
    onDismissDeleteVideo: () -> Unit,
    onConfirmDeleteVideo: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleWatched: (String) -> Unit,
    onMakeOffline: (String) -> Unit,
    onCancelOfflineDownload: (String) -> Unit,
    onRemoveOfflineCopy: (String) -> Unit,
    onPlayVideo: (StudyVideoItem) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onExpandPlayer: () -> Unit,
    onMinimizePlayer: () -> Unit,
    onStopAndDismissPlayer: () -> Unit,
    onClearPlaybackError: () -> Unit,
    onClearStatusMessage: () -> Unit,
    onNotifyMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var pendingPlayAfterPermission by remember { mutableStateOf<StudyVideoItem?>(null) }
    var pendingLocalVideoUpload by remember { mutableStateOf<Pair<String, String>?>(null) }
    var promptedNotificationsThisSession by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val queued = pendingPlayAfterPermission
        pendingPlayAfterPermission = null
        if (!granted) {
            onNotifyMessage("Notifications disabled — background playback still works, without status bar controls.")
        }
        if (queued != null) {
            onPlayVideo(queued)
        }
    }

    val localVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val displayName = resolveDocumentDisplayName(context, uri)
            pendingLocalVideoUpload = uri.toString() to displayName
        }
    }

    fun handlePlayRequested(video: StudyVideoItem) {
        if (video.kind == VideoSourceKind.YOUTUBE || VideoUrlClassifier.isYouTubeUrl(video.sourceUri)) {
            onPlayVideo(video)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !promptedNotificationsThisSession) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPermission) {
                promptedNotificationsThisSession = true
                pendingPlayAfterPermission = video
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        onPlayVideo(video)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                VideosHeaderCard(
                    totalCount = state.allVideosCount,
                    bookmarkedCount = state.bookmarkedCount,
                    watchedCount = state.watchedCount,
                    offlineSavedCount = state.offlineSavedCount
                )
            }

            if (state.statusMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = state.statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onClearStatusMessage,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Dismiss message"
                                )
                            }
                        }
                    }
                }
            }

            val activeVideo = state.playbackState.activeVideo
            if (activeVideo != null &&
                activeVideo.kind != VideoSourceKind.YOUTUBE &&
                state.playbackState.isPlayerExpanded
            ) {
                val activeVideoLatest = state.videos.firstOrNull { it.id == activeVideo.id } ?: activeVideo
                val isDownloadingActive = state.isDownloading(activeVideoLatest.id)
                val activeDownloadProgress = state.downloadingProgress[activeVideoLatest.id]
                item(key = "expanded_video_player") {
                    ExpandedVideoPlayerCard(
                        playbackState = state.playbackState,
                        activeVideoItem = activeVideoLatest,
                        player = state.player,
                        isDownloading = isDownloadingActive,
                        downloadProgress = activeDownloadProgress,
                        onMakeOffline = { onMakeOffline(activeVideoLatest.id) },
                        onCancelOfflineDownload = { onCancelOfflineDownload(activeVideoLatest.id) },
                        onRemoveOfflineCopy = { onRemoveOfflineCopy(activeVideoLatest.id) },
                        onTogglePlayPause = onTogglePlayPause,
                        onSeekBy = onSeekBy,
                        onSetPlaybackSpeed = onSetPlaybackSpeed,
                        onRetry = { handlePlayRequested(activeVideoLatest) },
                        onDismissError = onClearPlaybackError,
                        onMinimize = onMinimizePlayer,
                        onStopAndClose = onStopAndDismissPlayer
                    )
                }
            } else if (activeVideo != null && activeVideo.kind != VideoSourceKind.YOUTUBE) {
                item(key = "minimized_notice") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Playing in mini-player",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = activeVideo.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            FilledTonalButton(
                                onClick = onExpandPlayer,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Expand")
                            }
                        }
                    }
                }
            }

            item {
                AddVideoActionsCard(
                    onPickLocalVideo = {
                        localVideoPicker.launch(arrayOf("video/*"))
                    },
                    onAddVideoUrl = onOpenAddUrlDialog
                )
            }

            item {
                VideoSearchAndFilters(
                    searchQuery = state.searchQuery,
                    onSearchQueryChange = onSearchQueryChange,
                    onlyBookmarked = state.onlyBookmarked,
                    onToggleOnlyBookmarked = onToggleOnlyBookmarked,
                    onlyOffline = state.onlyOffline,
                    onToggleOnlyOffline = onToggleOnlyOffline,
                    selectedKindFilter = state.selectedKindFilter,
                    onSelectKindFilter = onSelectKindFilter,
                    selectedComponentFilter = state.selectedComponentFilter,
                    onSelectComponentFilter = onSelectComponentFilter,
                    allVideosCount = state.allVideosCount,
                    folderCounts = state.folderCounts
                )
            }

            if (state.videos.isEmpty()) {
                item {
                    EmptyVideosCard(hasAnyVideos = state.allVideosCount > 0)
                }
            } else {
                items(state.videos, key = { it.id }) { video ->
                    val isCurrentlyActive = state.playbackState.activeVideo?.id == video.id
                    val isDownloading = state.isDownloading(video.id)
                    val downloadProgress = state.downloadingProgress[video.id]
                    StudyVideoCard(
                        video = video,
                        isCurrentlyActive = isCurrentlyActive,
                        isCurrentlyPlaying = isCurrentlyActive && state.playbackState.isPlaying,
                        isDownloading = isDownloading,
                        downloadProgress = downloadProgress,
                        onPlay = { handlePlayRequested(video) },
                        onMakeOffline = { onMakeOffline(video.id) },
                        onCancelOfflineDownload = { onCancelOfflineDownload(video.id) },
                        onRemoveOfflineCopy = { onRemoveOfflineCopy(video.id) },
                        onToggleBookmark = { onToggleBookmark(video.id) },
                        onToggleWatched = { onToggleWatched(video.id) },
                        onEdit = { onStartEditVideo(video) },
                        onDelete = { onRequestDeleteVideo(video) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (state.showAddUrlDialog) {
        AddEditVideoDialog(
            editingVideo = state.editingVideo,
            initialFolder = state.selectedComponentFilter ?: BleptComponent.GENERAL_EDUCATION,
            onDismiss = onDismissAddEditDialog,
            onSave = onSaveVideoDialog
        )
    }

    val pendingLocal = pendingLocalVideoUpload
    if (pendingLocal != null) {
        AddLocalVideoDialog(
            uriString = pendingLocal.first,
            suggestedTitle = pendingLocal.second,
            initialFolder = state.selectedComponentFilter ?: BleptComponent.GENERAL_EDUCATION,
            onConfirm = { title, folder, notes ->
                onAddLocalVideo(pendingLocal.first, title, folder, notes)
                pendingLocalVideoUpload = null
            },
            onDismiss = { pendingLocalVideoUpload = null }
        )
    }

    val pendingDelete = state.pendingDeleteVideo
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = onDismissDeleteVideo,
            title = { Text("Remove Video") },
            text = {
                Text("Remove \"${pendingDelete.title}\" from your Saligan video list? Local files on your device will not be deleted.")
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDeleteVideo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteVideo) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun VideosHeaderCard(
    totalCount: Int,
    bookmarkedCount: Int,
    watchedCount: Int,
    offlineSavedCount: Int
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VideoLibrary,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Study Videos",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Play local lectures & direct streams in the background, save direct links offline, or open YouTube lessons.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SaliganPillBadge(
                    text = "$totalCount Videos",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    monospace = true
                )
                SaliganPillBadge(
                    text = "$offlineSavedCount Offline",
                    containerColor = if (offlineSavedCount > 0) {
                        correctGreenContainerColor()
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = if (offlineSavedCount > 0) {
                        correctGreenOnContainerColor()
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    monospace = true
                )
                SaliganPillBadge(
                    text = "$bookmarkedCount Saved",
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    monospace = true
                )
                SaliganPillBadge(
                    text = "$watchedCount Watched",
                    containerColor = correctGreenContainerColor(),
                    contentColor = correctGreenOnContainerColor(),
                    monospace = true
                )
            }
        }
    }
}

@Composable
private fun ExpandedVideoPlayerCard(
    playbackState: VideoPlaybackUiState,
    activeVideoItem: StudyVideoItem,
    player: Player?,
    isDownloading: Boolean,
    downloadProgress: Float?,
    onMakeOffline: () -> Unit,
    onCancelOfflineDownload: () -> Unit,
    onRemoveOfflineCopy: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onMinimize: () -> Unit,
    onStopAndClose: () -> Unit
) {
    val video = activeVideoItem
    val palette = componentAccentPalette(video.component)
    val durationMs = playbackState.durationMs.takeIf { it > 0L } ?: video.durationMs
    val speeds = listOf(1.0f, 1.25f, 1.5f, 2.0f)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("expanded_video_player")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val sourceSubtitle = buildString {
                        append(video.kind.label)
                        append(" • ")
                        append(video.component.shortTitle)
                        if (playbackState.isPlayingOfflineCopy) {
                            append(" • Playing offline")
                        }
                    }
                    Text(
                        text = sourceSubtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accent
                    )
                }

                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("video_player_minimize")
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Minimize to mini-player"
                    )
                }

                IconButton(
                    onClick = onStopAndClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("video_player_close")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Stop and close player"
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = true
                            keepScreenOn = true
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            this.player = player
                        }
                    },
                    update = { view ->
                        if (view.player !== player) {
                            view.player = player
                        }
                    },
                    onRelease = { view ->
                        view.player = null
                    },
                    modifier = Modifier.fillMaxSize()
                )

                if (playbackState.isBuffering && playbackState.playbackError == null) {
                    CircularProgressIndicator(
                        color = palette.accent,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            if (playbackState.playbackError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null
                            )
                            Text(
                                text = playbackState.playbackError,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = onRetry,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Retry")
                            }
                            TextButton(
                                onClick = onDismissError,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (durationMs > 0L) {
                        "${formatVideoTimestamp(playbackState.currentPositionMs)} / ${formatVideoTimestamp(durationMs)}"
                    } else {
                        formatVideoTimestamp(playbackState.currentPositionMs)
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFamily
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onSeekBy(-10_000L) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("video_seek_back")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay10,
                            contentDescription = "Rewind 10 seconds"
                        )
                    }

                    FilledTonalButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("video_player_play_pause")
                    ) {
                        Icon(
                            imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(if (playbackState.isPlaying) "Pause" else "Play")
                    }

                    IconButton(
                        onClick = { onSeekBy(10_000L) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("video_seek_forward")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forward10,
                            contentDescription = "Forward 10 seconds"
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        val currentIndex = speeds.indexOfFirst { kotlin.math.abs(it - playbackState.playbackSpeed) < 0.05f }
                        val nextSpeed = speeds[(currentIndex + 1) % speeds.size]
                        onSetPlaybackSpeed(nextSpeed)
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("video_speed_button"),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Speed,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("${playbackState.playbackSpeed}x")
                }
            }

            if (video.canMakeOffline) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isDownloading) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val pctLabel = downloadProgress?.let { "${(it * 100).toInt()}%" } ?: "..."
                                Text(
                                    text = "Saving offline ($pctLabel)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(
                                    onClick = onCancelOfflineDownload,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("player_cancel_offline_button")
                                ) {
                                    Text("Cancel")
                                }
                            }
                            if (downloadProgress != null) {
                                LinearProgressIndicator(
                                    progress = { downloadProgress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    } else if (video.hasOfflineCopy) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OfflinePin,
                                    contentDescription = null,
                                    tint = correctGreenColor(),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Offline ready",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = correctGreenColor()
                                    )
                                    if (video.offlineFileSizeBytes > 0L) {
                                        Text(
                                            text = formatVideoFileSize(video.offlineFileSizeBytes),
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = onRemoveOfflineCopy,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("player_remove_offline_button")
                            ) {
                                Text("Remove offline")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Watch anytime without internet",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(
                                onClick = onMakeOffline,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("player_make_offline_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DownloadForOffline,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Make offline")
                            }
                        }
                    }
                }
            }

            Text(
                text = "Background audio continues with controls in your notification shade when minimized or screen-off.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AddVideoActionsCard(
    onPickLocalVideo: () -> Unit,
    onAddVideoUrl: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Add Video Lecture",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onPickLocalVideo,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("add_local_video_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.VideoFile,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Local File", maxLines = 1)
                }

                Button(
                    onClick = onAddVideoUrl,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("add_video_url_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddLink,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("URL / YouTube", maxLines = 1)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VideoSearchAndFilters(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onlyBookmarked: Boolean,
    onToggleOnlyBookmarked: () -> Unit,
    onlyOffline: Boolean,
    onToggleOnlyOffline: () -> Unit,
    selectedKindFilter: VideoSourceKind?,
    onSelectKindFilter: (VideoSourceKind?) -> Unit,
    selectedComponentFilter: BleptComponent?,
    onSelectComponentFilter: (BleptComponent?) -> Unit,
    allVideosCount: Int,
    folderCounts: Map<BleptComponent, Int>
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search video title, notes, or link...") },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("video_search_input")
        )

        Text(
            text = "Folders",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val folderColors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                selectedLeadingIconColor = MaterialTheme.colorScheme.secondary
            )
            FilterChip(
                selected = selectedComponentFilter == null,
                onClick = {
                    if (selectedComponentFilter != null) {
                        onSelectComponentFilter(selectedComponentFilter)
                    }
                },
                label = { Text("All ($allVideosCount)") },
                colors = folderColors,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("video_folder_all")
            )
            BleptComponent.entries.forEach { comp ->
                FilterChip(
                    selected = selectedComponentFilter == comp,
                    onClick = { onSelectComponentFilter(comp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Folder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("${comp.folderLabel()} (${folderCounts[comp] ?: 0})") },
                    colors = folderColors,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("video_folder_${comp.name.lowercase()}")
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = onlyBookmarked,
                onClick = onToggleOnlyBookmarked,
                label = { Text("Saved") },
                leadingIcon = {
                    Icon(
                        imageVector = if (onlyBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp)
            )

            FilterChip(
                selected = onlyOffline,
                onClick = onToggleOnlyOffline,
                label = { Text("Offline") },
                leadingIcon = {
                    Icon(
                        imageVector = if (onlyOffline) Icons.Filled.OfflinePin else Icons.Filled.DownloadForOffline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("video_filter_offline")
            )

            VideoSourceKind.entries.forEach { kind ->
                FilterChip(
                    selected = selectedKindFilter == kind,
                    onClick = { onSelectKindFilter(kind) },
                    label = { Text(kind.label) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyVideosCard(hasAnyVideos: Boolean) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PlayCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(42.dp)
            )
            Text(
                text = if (hasAnyVideos) "No videos match your filters" else "No study videos yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (hasAnyVideos) {
                    "Clear your search or filter chips to view all saved videos."
                } else {
                    "Pick a local MP4/MKV file from your device, paste a direct video URL for background playback, or save a YouTube lecture to watch right inside Saligan."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudyVideoCard(
    video: StudyVideoItem,
    isCurrentlyActive: Boolean,
    isCurrentlyPlaying: Boolean,
    isDownloading: Boolean,
    downloadProgress: Float?,
    onPlay: () -> Unit,
    onMakeOffline: () -> Unit,
    onCancelOfflineDownload: () -> Unit,
    onRemoveOfflineCopy: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleWatched: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = componentAccentPalette(video.component)
    val isYouTube = video.kind == VideoSourceKind.YOUTUBE

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isCurrentlyActive) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (isCurrentlyActive) 1.5.dp else 1.dp,
            color = if (isCurrentlyActive) palette.accent else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("video_card_${video.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SaliganPillBadge(
                    text = video.kind.label,
                    containerColor = if (video.kind == VideoSourceKind.YOUTUBE) {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (video.kind == VideoSourceKind.YOUTUBE) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    icon = when (video.kind) {
                        VideoSourceKind.LOCAL_FILE -> Icons.Filled.VideoFile
                        VideoSourceKind.DIRECT_URL -> Icons.Filled.Link
                        VideoSourceKind.YOUTUBE -> Icons.Filled.PlayCircle
                    }
                )

                SaliganPillBadge(
                    text = video.component.folderLabel(),
                    containerColor = palette.chipContainer,
                    contentColor = palette.chipText,
                    borderColor = palette.border
                )

                if (video.hasOfflineCopy) {
                    val offlineLabel = if (video.offlineFileSizeBytes > 0L) {
                        "Offline • ${formatVideoFileSize(video.offlineFileSizeBytes)}"
                    } else {
                        "Offline"
                    }
                    SaliganPillBadge(
                        text = offlineLabel,
                        containerColor = correctGreenContainerColor(),
                        contentColor = correctGreenOnContainerColor(),
                        icon = Icons.Filled.OfflinePin
                    )
                }

                if (video.isWatched) {
                    SaliganPillBadge(
                        text = "Watched",
                        containerColor = correctGreenContainerColor(),
                        contentColor = correctGreenOnContainerColor()
                    )
                }
            }

            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (video.notes.isNotBlank()) {
                Text(
                    text = video.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!isYouTube && video.durationMs > 0L) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { video.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = palette.progress,
                        trackColor = palette.track
                    )
                    Text(
                        text = if (video.hasResumePosition) {
                            "Resume at ${formatVideoTimestamp(video.lastPositionMs)} of ${formatVideoTimestamp(video.durationMs)}"
                        } else {
                            "Duration ${formatVideoTimestamp(video.durationMs)}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (!isYouTube && video.hasResumePosition) {
                Text(
                    text = "Resume at ${formatVideoTimestamp(video.lastPositionMs)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFamily
                    ),
                    color = palette.accent
                )
            } else if (isYouTube) {
                Text(
                    text = "Opens inside Saligan (requires internet)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isDownloading) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val pctText = downloadProgress?.let { "${(it * 100).toInt()}%" } ?: "..."
                    Text(
                        text = "Saving offline ($pctText)...",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (downloadProgress != null) {
                        LinearProgressIndicator(
                            progress = { downloadProgress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val playLabel = when {
                    isYouTube -> "Watch in Saligan"
                    isCurrentlyPlaying -> "Playing"
                    video.hasResumePosition -> "Resume ${formatVideoTimestamp(video.lastPositionMs)}"
                    else -> "Play"
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onPlay,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("play_video_${video.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(playLabel, maxLines = 1)
                    }

                    if (video.canMakeOffline) {
                        when {
                            isDownloading -> {
                                OutlinedButton(
                                    onClick = onCancelOfflineDownload,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("cancel_offline_${video.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Cancel", maxLines = 1)
                                }
                            }
                            video.hasOfflineCopy -> {
                                OutlinedButton(
                                    onClick = onRemoveOfflineCopy,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("remove_offline_${video.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.OfflinePin,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = correctGreenColor()
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Offline", maxLines = 1)
                                }
                            }
                            else -> {
                                FilledTonalButton(
                                    onClick = onMakeOffline,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("make_offline_${video.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DownloadForOffline,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Make offline", maxLines = 1)
                                }
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (video.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (video.isBookmarked) "Remove bookmark" else "Bookmark video",
                            tint = if (video.isBookmarked) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onToggleWatched,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (video.isWatched) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = if (video.isWatched) "Mark unwatched" else "Mark watched",
                            tint = if (video.isWatched) correctGreenColor() else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit video details"
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Remove video"
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditVideoDialog(
    editingVideo: StudyVideoItem?,
    initialFolder: BleptComponent = BleptComponent.GENERAL_EDUCATION,
    onDismiss: () -> Unit,
    onSave: (String, String, BleptComponent, String) -> String?
) {
    val isLocalEdit = editingVideo?.kind == VideoSourceKind.LOCAL_FILE
    var urlInput by remember(editingVideo) { mutableStateOf(editingVideo?.sourceUri.orEmpty()) }
    var titleInput by remember(editingVideo) { mutableStateOf(editingVideo?.title.orEmpty()) }
    var notesInput by remember(editingVideo) { mutableStateOf(editingVideo?.notes.orEmpty()) }
    var selectedComponent by remember(editingVideo, initialFolder) {
        mutableStateOf(editingVideo?.component ?: initialFolder)
    }
    var validationError by remember(editingVideo) { mutableStateOf<String?>(null) }

    val previewClassification = remember(urlInput, isLocalEdit) {
        if (isLocalEdit || urlInput.isBlank()) null else VideoUrlClassifier.classifyWebVideoUrl(urlInput)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (editingVideo != null) "Edit Study Video" else "Add Video URL / YouTube")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isLocalEdit) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = {
                            urlInput = it
                            validationError = null
                        },
                        label = { Text("Direct Video URL or YouTube Link") },
                        placeholder = { Text("https://example.com/lecture.mp4 or youtu.be/...") },
                        singleLine = true,
                        isError = validationError != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("video_url_input")
                    )

                    if (previewClassification is VideoUrlResult.Valid) {
                        val detectedText = if (previewClassification.kind == VideoSourceKind.YOUTUBE) {
                            "Detected: YouTube (opens inside Saligan)"
                        } else {
                            "Detected: Direct stream (plays in-app + background)"
                        }
                        Text(
                            text = detectedText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Text(
                        text = "Local device video file",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Title (optional for URLs)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_title_input")
                )

                Text(
                    text = "Folder",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BleptComponent.entries.forEach { comp ->
                        FilterChip(
                            selected = selectedComponent == comp,
                            onClick = { selectedComponent = comp },
                            label = { Text(comp.folderLabel()) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("video_dialog_folder_${comp.name.lowercase()}")
                        )
                    }
                }

                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("Study notes (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val err = onSave(urlInput, titleInput, selectedComponent, notesInput)
                    if (err != null) {
                        validationError = err
                    }
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_video_dialog_button")
            ) {
                Text(if (editingVideo != null) "Save" else "Add Video")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AddLocalVideoDialog(
    uriString: String,
    suggestedTitle: String,
    initialFolder: BleptComponent,
    onConfirm: (title: String, folder: BleptComponent, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    var titleInput by remember(uriString) {
        val clean = suggestedTitle
            .substringBeforeLast('.')
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
            .ifBlank { suggestedTitle }
        mutableStateOf(clean)
    }
    var selectedFolder by remember(uriString, initialFolder) { mutableStateOf(initialFolder) }
    var notesInput by remember(uriString) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Choose Folder",
                modifier = Modifier.testTag("local_video_folder_dialog_title")
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Video title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_video_title_input")
                )

                Text(
                    text = "Folder",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                BleptComponent.entries.forEach { folder ->
                    val isSelected = selectedFolder == folder
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedFolder = folder }
                            .testTag("local_video_folder_${folder.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedFolder = folder }
                            )
                            Text(
                                text = folder.folderLabel(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("Study notes (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(titleInput, selectedFolder, notesInput) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_local_video_upload_button")
            ) {
                Text("Add Video")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

private fun resolveDocumentDisplayName(context: Context, uri: Uri): String {
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val value = cursor.getString(idx)?.trim()
                        if (!value.isNullOrEmpty()) return value
                    }
                }
            }
    }
    return uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
        ?: "Local Study Video"
}
