package com.example.data.local

import android.content.Context
import com.example.domain.flashcards.ConfidenceRating
import com.example.domain.flashcards.FlashcardSrsState
import com.example.domain.flashcards.Sm2Scheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class FlashcardRank(
    val level: Int,
    val title: String,
    val xpIntoLevel: Int,
    val xpForNextLevel: Int
)

data class FlashcardLifetimeStats(
    val totalXp: Int = 0,
    val bestStreak: Int = 0,
    val totalCardsMastered: Int = 0,
    val completedSprints: Int = 0
) {
    val rank: FlashcardRank
        get() {
            val thresholds = listOf(
                0 to "Apprentice",
                100 to "Scholar",
                250 to "Mentor",
                500 to "Master",
                900 to "Topnotcher"
            )
            var currentIdx = 0
            for (i in thresholds.indices) {
                if (totalXp >= thresholds[i].first) {
                    currentIdx = i
                }
            }
            val currentFloor = thresholds[currentIdx].first
            val nextFloor = thresholds.getOrNull(currentIdx + 1)?.first ?: (currentFloor + 500)
            val span = (nextFloor - currentFloor).coerceAtLeast(1)
            val intoLevel = (totalXp - currentFloor).coerceAtLeast(0).coerceAtMost(span)
            return FlashcardRank(
                level = currentIdx + 1,
                title = thresholds[currentIdx].second,
                xpIntoLevel = intoLevel,
                xpForNextLevel = span
            )
        }
}

class FlashcardStatsStore internal constructor(
    private val storageFile: File?
) {
    constructor() : this(null)

    private val srsStorageFile: File? = storageFile?.parentFile?.let {
        File(it, "saligan_flashcard_srs.json")
    }

    private val lock = Any()
    private val _stats = MutableStateFlow(loadFromDisk())
    val stats: StateFlow<FlashcardLifetimeStats> = _stats.asStateFlow()

    private val _srsMap = MutableStateFlow(loadSrsFromDisk())
    val srsMap: StateFlow<Map<String, FlashcardSrsState>> = _srsMap.asStateFlow()

    fun recordCardProgress(xpEarned: Int, streak: Int, masteredDelta: Int) {
        synchronized(lock) {
            val current = _stats.value
            val updated = current.copy(
                totalXp = (current.totalXp + xpEarned.coerceAtLeast(0)).coerceAtLeast(0),
                bestStreak = maxOf(current.bestStreak, streak),
                totalCardsMastered = (current.totalCardsMastered + masteredDelta.coerceAtLeast(0)).coerceAtLeast(0)
            )
            persistToDisk(updated)
            _stats.value = updated
        }
    }

    fun recordSrsReview(
        cardId: String,
        rating: ConfidenceRating,
        nowMillis: Long = System.currentTimeMillis()
    ): FlashcardSrsState {
        synchronized(lock) {
            val currentMap = _srsMap.value
            val nextState = Sm2Scheduler.schedule(
                current = currentMap[cardId],
                cardId = cardId,
                rating = rating,
                nowMillis = nowMillis
            )
            val updatedMap = currentMap.toMutableMap().apply {
                put(cardId, nextState)
            }
            persistSrsToDisk(updatedMap)
            _srsMap.value = updatedMap
            return nextState
        }
    }

    fun recordSprintCompleted(bonusXp: Int) {
        synchronized(lock) {
            val current = _stats.value
            val updated = current.copy(
                totalXp = (current.totalXp + bonusXp.coerceAtLeast(0)).coerceAtLeast(0),
                completedSprints = current.completedSprints + 1
            )
            persistToDisk(updated)
            _stats.value = updated
        }
    }

    private fun loadFromDisk(): FlashcardLifetimeStats {
        val file = storageFile ?: return FlashcardLifetimeStats()
        if (!file.exists()) return FlashcardLifetimeStats()
        return runCatching {
            val raw = file.readText(Charsets.UTF_8)
            if (raw.isBlank()) return FlashcardLifetimeStats()
            val obj = JSONObject(raw)
            FlashcardLifetimeStats(
                totalXp = obj.optInt("totalXp", 0).coerceAtLeast(0),
                bestStreak = obj.optInt("bestStreak", 0).coerceAtLeast(0),
                totalCardsMastered = obj.optInt("totalCardsMastered", 0).coerceAtLeast(0),
                completedSprints = obj.optInt("completedSprints", 0).coerceAtLeast(0)
            )
        }.getOrDefault(FlashcardLifetimeStats())
    }

    private fun persistToDisk(value: FlashcardLifetimeStats) {
        val file = storageFile ?: return
        runCatching {
            file.parentFile?.mkdirs()
            val obj = JSONObject().apply {
                put("totalXp", value.totalXp)
                put("bestStreak", value.bestStreak)
                put("totalCardsMastered", value.totalCardsMastered)
                put("completedSprints", value.completedSprints)
            }
            atomicWriteText(file, obj.toString())
        }
    }

    private fun loadSrsFromDisk(): Map<String, FlashcardSrsState> {
        val file = srsStorageFile ?: return emptyMap()
        if (!file.exists()) return emptyMap()
        return runCatching {
            val raw = file.readText(Charsets.UTF_8)
            if (raw.isBlank()) return emptyMap()
            val arr = JSONArray(raw)
            val result = LinkedHashMap<String, FlashcardSrsState>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val cardId = obj.optString("cardId").trim()
                if (cardId.isNotEmpty()) {
                    result[cardId] = FlashcardSrsState(
                        cardId = cardId,
                        repetitions = obj.optInt("repetitions", 0).coerceAtLeast(0),
                        intervalDays = obj.optInt("intervalDays", 0).coerceAtLeast(0),
                        easeFactor = obj.optDouble("easeFactor", 2.5).coerceIn(1.3, 3.0),
                        dueAtMillis = obj.optLong("dueAtMillis", 0L),
                        lastReviewedAtMillis = obj.optLong("lastReviewedAtMillis", 0L),
                        lapses = obj.optInt("lapses", 0).coerceAtLeast(0)
                    )
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun persistSrsToDisk(map: Map<String, FlashcardSrsState>) {
        val file = srsStorageFile ?: return
        runCatching {
            file.parentFile?.mkdirs()
            val arr = JSONArray()
            map.values.forEach { state ->
                arr.put(
                    JSONObject().apply {
                        put("cardId", state.cardId)
                        put("repetitions", state.repetitions)
                        put("intervalDays", state.intervalDays)
                        put("easeFactor", state.easeFactor)
                        put("dueAtMillis", state.dueAtMillis)
                        put("lastReviewedAtMillis", state.lastReviewedAtMillis)
                        put("lapses", state.lapses)
                    }
                )
            }
            atomicWriteText(file, arr.toString())
        }
    }

    private fun atomicWriteText(file: File, content: String) {
        val tmpFile = File(file.parentFile, "${file.name}.tmp")
        tmpFile.writeText(content, Charsets.UTF_8)
        if (!tmpFile.renameTo(file)) {
            file.writeText(content, Charsets.UTF_8)
            tmpFile.delete()
        }
    }

    companion object {
        @Volatile
        private var instance: FlashcardStatsStore? = null

        fun getInstance(context: Context): FlashcardStatsStore {
            return instance ?: synchronized(this) {
                instance ?: FlashcardStatsStore(
                    File(context.applicationContext.filesDir, "saligan_flashcard_stats.json")
                ).also { instance = it }
            }
        }
    }
}
