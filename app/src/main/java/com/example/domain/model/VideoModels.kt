package com.example.domain.model

import java.util.Locale

enum class VideoSourceKind(val label: String) {
    LOCAL_FILE("Local File"),
    DIRECT_URL("Direct Video URL"),
    YOUTUBE("YouTube");

    companion object {
        fun fromRaw(raw: String?): VideoSourceKind {
            return entries.firstOrNull { it.name == raw } ?: DIRECT_URL
        }
    }
}

data class StudyVideoItem(
    val id: String,
    val title: String,
    val sourceUri: String,
    val kind: VideoSourceKind,
    val component: BleptComponent = BleptComponent.PROFESSIONAL_EDUCATION,
    val notes: String = "",
    val durationMs: Long = 0L,
    val lastPositionMs: Long = 0L,
    val isBookmarked: Boolean = false,
    val isWatched: Boolean = false,
    val isOfflineSaved: Boolean = false,
    val offlineSavedAt: Long = 0L,
    val offlineFileName: String = "",
    val offlineFileSizeBytes: Long = 0L,
    val addedAt: Long = System.currentTimeMillis(),
    val lastPlayedAt: Long = 0L
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) {
            (lastPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

    val hasResumePosition: Boolean
        get() = kind != VideoSourceKind.YOUTUBE &&
            lastPositionMs >= 2_000L &&
            (durationMs <= 0L || lastPositionMs < durationMs - 2_000L)

    val canMakeOffline: Boolean
        get() = kind == VideoSourceKind.DIRECT_URL

    val hasOfflineCopy: Boolean
        get() = isOfflineSaved && offlineFileName.isNotBlank()
}

fun formatVideoTimestamp(millis: Long): String {
    val totalSeconds = (millis.coerceAtLeast(0L) / 1000L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

fun formatVideoFileSize(bytes: Long): String {
    val safe = bytes.coerceAtLeast(0L)
    return when {
        safe < 1024L -> "$safe B"
        safe < 1024L * 1024L -> "${safe / 1024L} KB"
        safe < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.1f MB", safe / (1024.0 * 1024.0))
        else -> String.format(Locale.US, "%.2f GB", safe / (1024.0 * 1024.0 * 1024.0))
    }
}
