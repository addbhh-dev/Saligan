package com.example.media

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.R
import com.example.data.local.VideoLibraryStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class VideoPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private lateinit var videoStore: VideoLibraryStore
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressSaveJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        videoStore = VideoLibraryStore.getInstance(applicationContext)
        ensurePlaybackNotificationChannel()

        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(PLAYBACK_CHANNEL_ID)
            .setChannelName(R.string.video_playback_channel_name)
            .build()
        notificationProvider.setSmallIcon(R.drawable.ic_saligan_notification)
        setMediaNotificationProvider(notificationProvider)

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                persistCurrentPosition(player)
                if (isPlaying) {
                    startPeriodicPositionSave(player)
                } else {
                    stopPeriodicPositionSave()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                persistCurrentPosition(player)
                if (playbackState == Player.STATE_ENDED || playbackState == Player.STATE_IDLE) {
                    stopPeriodicPositionSave()
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                persistCurrentPosition(player)
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                persistCurrentPosition(player)
            }

            override fun onPlayerError(error: PlaybackException) {
                stopPeriodicPositionSave()
                persistCurrentPosition(player)
            }
        })

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ROUTE, "videos")
        }
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            SESSION_ACTIVITY_REQUEST_CODE,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivityPendingIntent)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player != null) {
            persistCurrentPosition(player)
            val isActivelyPlaying = player.playWhenReady &&
                player.mediaItemCount > 0 &&
                player.playbackState != Player.STATE_ENDED
            if (!isActivelyPlaying) {
                stopSelf()
            }
        } else {
            stopSelf()
        }
    }

    override fun onDestroy() {
        stopPeriodicPositionSave()
        mediaSession?.run {
            persistCurrentPosition(player)
            player.release()
            release()
        }
        mediaSession = null
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startPeriodicPositionSave(player: Player) {
        if (progressSaveJob?.isActive == true) return
        progressSaveJob = serviceScope.launch {
            while (isActive) {
                persistCurrentPosition(player)
                delay(2_000L)
            }
        }
    }

    private fun stopPeriodicPositionSave() {
        progressSaveJob?.cancel()
        progressSaveJob = null
    }

    private fun persistCurrentPosition(player: Player) {
        val videoId = player.currentMediaItem?.mediaId?.takeIf { it.isNotBlank() } ?: return
        val positionMs = player.currentPosition.coerceAtLeast(0L)
        val durationMs = if (player.duration != C.TIME_UNSET && player.duration > 0L) {
            player.duration
        } else {
            0L
        }
        videoStore.updatePlaybackProgress(
            videoId = videoId,
            positionMs = positionMs,
            durationMs = durationMs
        )
    }

    private fun ensurePlaybackNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(PLAYBACK_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    PLAYBACK_CHANNEL_ID,
                    getString(R.string.video_playback_channel_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Controls and title for background study video playback."
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    companion object {
        const val PLAYBACK_CHANNEL_ID = "saligan_video_playback"
        const val EXTRA_OPEN_ROUTE = "open_route"
        private const val SESSION_ACTIVITY_REQUEST_CODE = 5201
    }
}
