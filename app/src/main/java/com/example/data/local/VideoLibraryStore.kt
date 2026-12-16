package com.example.data.local

import android.content.Context
import com.example.domain.model.BleptComponent
import com.example.domain.model.StudyVideoItem
import com.example.domain.model.VideoSourceKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class VideoLibraryStore internal constructor(
    private val storageFile: File
) {
    private val lock = Any()
    private val _videos = MutableStateFlow<List<StudyVideoItem>>(emptyList())
    val videos: StateFlow<List<StudyVideoItem>> = _videos.asStateFlow()

    init {
        _videos.value = loadFromDisk()
    }

    fun getAll(): List<StudyVideoItem> = _videos.value

    fun getVideoById(videoId: String): StudyVideoItem? =
        _videos.value.firstOrNull { it.id == videoId }

    fun findBySourceUri(sourceUri: String): StudyVideoItem? =
        _videos.value.firstOrNull { it.sourceUri == sourceUri }

    fun addOrUpdateVideo(item: StudyVideoItem): StudyVideoItem {
        synchronized(lock) {
            val current = _videos.value.toMutableList()
            val idx = current.indexOfFirst { it.id == item.id }
            if (idx >= 0) {
                current[idx] = item
            } else {
                current.add(0, item)
            }
            val sorted = sortItems(current)
            persistToDisk(sorted)
            _videos.value = sorted
            return item
        }
    }

    fun deleteVideo(videoId: String) {
        synchronized(lock) {
            val next = _videos.value.filterNot { it.id == videoId }
            persistToDisk(next)
            _videos.value = next
        }
    }

    fun toggleBookmark(videoId: String) {
        synchronized(lock) {
            val next = _videos.value.map { item ->
                if (item.id == videoId) item.copy(isBookmarked = !item.isBookmarked) else item
            }
            persistToDisk(next)
            _videos.value = next
        }
    }

    fun toggleWatched(videoId: String) {
        synchronized(lock) {
            val next = _videos.value.map { item ->
                if (item.id == videoId) item.copy(isWatched = !item.isWatched) else item
            }
            persistToDisk(next)
            _videos.value = next
        }
    }

    fun markOfflineSaved(
        videoId: String,
        fileName: String,
        fileSizeBytes: Long,
        savedAt: Long = System.currentTimeMillis()
    ) {
        synchronized(lock) {
            val next = _videos.value.map { item ->
                if (item.id == videoId) {
                    item.copy(
                        isOfflineSaved = true,
                        offlineSavedAt = savedAt,
                        offlineFileName = fileName,
                        offlineFileSizeBytes = fileSizeBytes.coerceAtLeast(0L)
                    )
                } else {
                    item
                }
            }
            persistToDisk(next)
            _videos.value = next
        }
    }

    fun clearOfflineSaved(videoId: String) {
        synchronized(lock) {
            val next = _videos.value.map { item ->
                if (item.id == videoId) {
                    item.copy(
                        isOfflineSaved = false,
                        offlineSavedAt = 0L,
                        offlineFileName = "",
                        offlineFileSizeBytes = 0L
                    )
                } else {
                    item
                }
            }
            persistToDisk(next)
            _videos.value = next
        }
    }

    fun toggleOfflineSaved(videoId: String) {
        synchronized(lock) {
            val next = _videos.value.map { item ->
                if (item.id == videoId) {
                    val nextSaved = !item.isOfflineSaved
                    item.copy(
                        isOfflineSaved = nextSaved,
                        offlineSavedAt = if (nextSaved) System.currentTimeMillis() else 0L,
                        offlineFileName = if (nextSaved) item.offlineFileName else "",
                        offlineFileSizeBytes = if (nextSaved) item.offlineFileSizeBytes else 0L
                    )
                } else {
                    item
                }
            }
            persistToDisk(next)
            _videos.value = next
        }
    }

    fun updateNotes(videoId: String, notes: String) {
        synchronized(lock) {
            val next = _videos.value.map { item ->
                if (item.id == videoId) item.copy(notes = notes.trim()) else item
            }
            persistToDisk(next)
            _videos.value = next
        }
    }

    fun markPlayedNow(videoId: String, timestampMs: Long = System.currentTimeMillis()) {
        synchronized(lock) {
            val next = _videos.value.map { item ->
                if (item.id == videoId) item.copy(lastPlayedAt = timestampMs) else item
            }
            persistToDisk(next)
            _videos.value = next
        }
    }

    fun updatePlaybackProgress(
        videoId: String,
        positionMs: Long,
        durationMs: Long,
        timestampMs: Long = System.currentTimeMillis()
    ) {
        synchronized(lock) {
            val safeDuration = durationMs.coerceAtLeast(0L)
            val safePosition = positionMs.coerceAtLeast(0L).let { pos ->
                if (safeDuration > 0L) pos.coerceAtMost(safeDuration) else pos
            }
            var changed = false
            val next = _videos.value.map { item ->
                if (item.id == videoId) {
                    val effectiveDuration = if (safeDuration > 0L) safeDuration else item.durationMs
                    val reachedEnd = effectiveDuration > 0L && safePosition >= (effectiveDuration * 0.95f).toLong()
                    changed = true
                    item.copy(
                        lastPositionMs = safePosition,
                        durationMs = effectiveDuration,
                        isWatched = item.isWatched || reachedEnd,
                        lastPlayedAt = timestampMs
                    )
                } else {
                    item
                }
            }
            if (changed) {
                persistToDisk(next)
                _videos.value = next
            }
        }
    }

    private fun sortItems(items: List<StudyVideoItem>): List<StudyVideoItem> {
        return items.sortedWith(
            compareByDescending<StudyVideoItem> { it.isBookmarked }
                .thenByDescending { it.addedAt }
        )
    }

    private fun loadFromDisk(): List<StudyVideoItem> {
        if (!storageFile.exists()) return emptyList()
        return runCatching {
            val raw = storageFile.readText(Charsets.UTF_8)
            if (raw.isBlank()) return emptyList()
            val arr = JSONArray(raw)
            val items = mutableListOf<StudyVideoItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id", "").trim()
                val sourceUri = obj.optString("sourceUri", "").trim()
                if (id.isEmpty() || sourceUri.isEmpty()) continue
                val title = obj.optString("title", "Study Video").ifBlank { "Study Video" }
                val kind = VideoSourceKind.fromRaw(obj.optString("kind"))
                val component = runCatching {
                    BleptComponent.valueOf(obj.optString("component"))
                }.getOrDefault(BleptComponent.PROFESSIONAL_EDUCATION)
                items.add(
                    StudyVideoItem(
                        id = id,
                        title = title,
                        sourceUri = sourceUri,
                        kind = kind,
                        component = component,
                        notes = obj.optString("notes", ""),
                        durationMs = obj.optLong("durationMs", 0L).coerceAtLeast(0L),
                        lastPositionMs = obj.optLong("lastPositionMs", 0L).coerceAtLeast(0L),
                        isBookmarked = obj.optBoolean("isBookmarked", false),
                        isWatched = obj.optBoolean("isWatched", false),
                        isOfflineSaved = obj.optBoolean("isOfflineSaved", false),
                        offlineSavedAt = obj.optLong("offlineSavedAt", 0L),
                        offlineFileName = obj.optString("offlineFileName", ""),
                        offlineFileSizeBytes = obj.optLong("offlineFileSizeBytes", 0L).coerceAtLeast(0L),
                        addedAt = obj.optLong("addedAt", System.currentTimeMillis()),
                        lastPlayedAt = obj.optLong("lastPlayedAt", 0L)
                    )
                )
            }
            sortItems(items)
        }.getOrDefault(emptyList())
    }

    private fun persistToDisk(items: List<StudyVideoItem>) {
        runCatching {
            storageFile.parentFile?.mkdirs()
            val arr = JSONArray()
            items.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("title", item.title)
                        put("sourceUri", item.sourceUri)
                        put("kind", item.kind.name)
                        put("component", item.component.name)
                        put("notes", item.notes)
                        put("durationMs", item.durationMs)
                        put("lastPositionMs", item.lastPositionMs)
                        put("isBookmarked", item.isBookmarked)
                        put("isWatched", item.isWatched)
                        put("isOfflineSaved", item.isOfflineSaved)
                        put("offlineSavedAt", item.offlineSavedAt)
                        put("offlineFileName", item.offlineFileName)
                        put("offlineFileSizeBytes", item.offlineFileSizeBytes)
                        put("addedAt", item.addedAt)
                        put("lastPlayedAt", item.lastPlayedAt)
                    }
                )
            }
            val tmpFile = File(storageFile.parentFile, "${storageFile.name}.tmp")
            tmpFile.writeText(arr.toString(), Charsets.UTF_8)
            if (!tmpFile.renameTo(storageFile)) {
                storageFile.writeText(arr.toString(), Charsets.UTF_8)
                tmpFile.delete()
            }
        }
    }

    companion object {
        @Volatile
        private var instance: VideoLibraryStore? = null

        fun getInstance(context: Context): VideoLibraryStore {
            return instance ?: synchronized(this) {
                instance ?: VideoLibraryStore(
                    File(context.applicationContext.filesDir, "saligan_videos.json")
                ).also { instance = it }
            }
        }

        fun computeResumePositionMs(video: StudyVideoItem): Long {
            if (video.kind == VideoSourceKind.YOUTUBE) return 0L
            val pos = video.lastPositionMs.coerceAtLeast(0L)
            if (pos < 2_000L) return 0L
            if (video.durationMs > 0L && pos >= video.durationMs - 2_000L) return 0L
            return pos
        }
    }
}
