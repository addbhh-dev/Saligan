package com.example.domain.flashcards

import kotlin.math.roundToInt

enum class ConfidenceRating(
    val label: String,
    val sm2Quality: Int
) {
    AGAIN("Again", 1),
    HARD("Hard", 3),
    GOOD("Good", 4),
    EASY("Easy", 5)
}

data class FlashcardSrsState(
    val cardId: String,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val dueAtMillis: Long = 0L,
    val lastReviewedAtMillis: Long = 0L,
    val lapses: Int = 0
) {
    fun isDue(nowMillis: Long): Boolean = dueAtMillis <= nowMillis
}

object Sm2Scheduler {
    const val DAY_MILLIS: Long = 24L * 60L * 60L * 1000L

    fun schedule(
        current: FlashcardSrsState?,
        cardId: String,
        rating: ConfidenceRating,
        nowMillis: Long = System.currentTimeMillis()
    ): FlashcardSrsState {
        val prev = current ?: FlashcardSrsState(cardId = cardId)
        val q = rating.sm2Quality
        val rawEf = prev.easeFactor + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        val nextEf = ((rawEf.coerceIn(1.3, 3.0)) * 100.0).roundToInt() / 100.0

        if (q < 3) {
            return prev.copy(
                cardId = cardId,
                repetitions = 0,
                intervalDays = 0,
                easeFactor = nextEf,
                dueAtMillis = nowMillis,
                lastReviewedAtMillis = nowMillis,
                lapses = prev.lapses + 1
            )
        }

        val nextRep = prev.repetitions + 1
        val nextIntervalDays = when (rating) {
            ConfidenceRating.HARD -> when (nextRep) {
                1 -> 1
                2 -> 3
                else -> (prev.intervalDays * 1.2).roundToInt().coerceAtLeast(prev.intervalDays + 1)
            }
            ConfidenceRating.GOOD -> when (nextRep) {
                1 -> 1
                2 -> 6
                else -> (prev.intervalDays * nextEf).roundToInt().coerceAtLeast(prev.intervalDays + 1)
            }
            ConfidenceRating.EASY -> when (nextRep) {
                1 -> 4
                2 -> 8
                else -> (prev.intervalDays * nextEf * 1.3).roundToInt().coerceAtLeast(prev.intervalDays + 2)
            }
            ConfidenceRating.AGAIN -> 0
        }

        return prev.copy(
            cardId = cardId,
            repetitions = nextRep,
            intervalDays = nextIntervalDays,
            easeFactor = nextEf,
            dueAtMillis = nowMillis + nextIntervalDays * DAY_MILLIS,
            lastReviewedAtMillis = nowMillis
        )
    }

    fun previewIntervals(
        current: FlashcardSrsState?,
        cardId: String
    ): Map<ConfidenceRating, String> {
        return ConfidenceRating.entries.associateWith { rating ->
            val next = schedule(
                current = current,
                cardId = cardId,
                rating = rating,
                nowMillis = 0L
            )
            formatInterval(next.intervalDays)
        }
    }

    fun formatInterval(intervalDays: Int): String = when {
        intervalDays <= 0 -> "Soon"
        intervalDays < 365 -> "${intervalDays}d"
        else -> "1y+"
    }
}
