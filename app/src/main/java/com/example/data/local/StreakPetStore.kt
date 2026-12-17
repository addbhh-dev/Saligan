package com.example.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class DailyQuestType(
    val id: String,
    val title: String,
    val subtitle: String,
    val targetCount: Int,
    val coinReward: Int
) {
    STUDY_LESSON(
        id = "quest_lesson",
        title = "Study a Lesson",
        subtitle = "Open or review 1 BLEPT topic in Learn mode",
        targetCount = 1,
        coinReward = 20
    ),
    ANSWER_QUESTIONS(
        id = "quest_questions",
        title = "Practice 5 Questions",
        subtitle = "Answer 5 items in Practice Drill, Quiz, or Mock",
        targetCount = 5,
        coinReward = 25
    ),
    REVIEW_FLASHCARDS(
        id = "quest_flashcards",
        title = "Review 5 Flashcards",
        subtitle = "Rate 5 cards in Flashcard Sprint",
        targetCount = 5,
        coinReward = 20
    )
}

data class DailyQuestProgress(
    val type: DailyQuestType,
    val currentCount: Int,
    val targetCount: Int = type.targetCount
) {
    val clampedCount: Int get() = currentCount.coerceIn(0, targetCount)
    val isCompleted: Boolean get() = currentCount >= targetCount
    val progressFraction: Float get() = if (targetCount <= 0) 1f else (clampedCount.toFloat() / targetCount.toFloat())
}

enum class PetStage(
    val title: String,
    val badgeLabel: String,
    val description: String
) {
    DORMANT_EGG(
        title = "Golden Owl Egg",
        badgeLabel = "Incubating",
        description = "Complete all 3 daily quests each day to warm your scholar egg toward Day 7."
    ),
    CRACKING_EGG(
        title = "Awakening Owl Egg",
        badgeLabel = "Almost Ready",
        description = "The filigree shell is glowing! Keep your streak alive to hatch Tala on Day 7."
    ),
    UNLOCKED_OWL(
        title = "Tala the Licensure Owl",
        badgeLabel = "Unlocked",
        description = "Your 7-day BLEPT study companion! Feed Tala treats and equip scholar rewards."
    )
}

data class StreakMilestoneReward(
    val day: Int,
    val title: String,
    val subtitle: String,
    val coinReward: Int,
    val unlocksPet: Boolean = false,
    val grantedAccessoryId: String? = null
)

data class PetAccessory(
    val id: String,
    val name: String,
    val description: String,
    val costCoins: Int
)

object StreakPetCatalog {
    const val PET_UNLOCK_DAY = 7
    const val DAILY_STREAK_BONUS_COINS = 50
    const val FEED_COST_COINS = 30
    const val FEED_BOND_XP = 35

    val milestones: List<StreakMilestoneReward> = listOf(
        StreakMilestoneReward(
            day = 1,
            title = "Study Spark",
            subtitle = "First quest day counted • Warms the Golden Egg",
            coinReward = 25
        ),
        StreakMilestoneReward(
            day = 2,
            title = "Scholar's Lantern",
            subtitle = "Two consecutive quest days • Steady study rhythm",
            coinReward = 35
        ),
        StreakMilestoneReward(
            day = 3,
            title = "Shell Awakening",
            subtitle = "Halfway milestone • Your egg begins to stir",
            coinReward = 50
        ),
        StreakMilestoneReward(
            day = 4,
            title = "Focus Tome",
            subtitle = "Four days strong • Deep review consistency",
            coinReward = 60
        ),
        StreakMilestoneReward(
            day = 5,
            title = "Strategist Ribbon",
            subtitle = "Five-day streak • Unlocks Scholar Ribbon accessory",
            coinReward = 75,
            grantedAccessoryId = "acc_ribbon"
        ),
        StreakMilestoneReward(
            day = 6,
            title = "Golden Feather",
            subtitle = "One day left before Tala hatches!",
            coinReward = 100
        ),
        StreakMilestoneReward(
            day = 7,
            title = "Tala the Licensure Owl",
            subtitle = "Day 7 Grand Reward • Unlocks your Streak Pet + Topnotcher Cap",
            coinReward = 250,
            unlocksPet = true,
            grantedAccessoryId = "acc_mortarboard"
        )
    )

    val accessories: List<PetAccessory> = listOf(
        PetAccessory(
            id = "acc_mortarboard",
            name = "Topnotcher Cap",
            description = "Antique-gold tassel mortarboard unlocked on Day 7.",
            costCoins = 0
        ),
        PetAccessory(
            id = "acc_ribbon",
            name = "Strategist Ribbon",
            description = "Deep navy honor ribbon earned at Day 5.",
            costCoins = 60
        ),
        PetAccessory(
            id = "acc_laurel",
            name = "Golden Laurel Wreath",
            description = "Classic emblem of BLEPT academic excellence.",
            costCoins = 120
        ),
        PetAccessory(
            id = "acc_scroll",
            name = "1987 Law Scroll",
            description = "Illuminated constitutional charter for Social Studies mastery.",
            costCoins = 180
        ),
        PetAccessory(
            id = "acc_starlight",
            name = "Starlight Cape",
            description = "Midnight scholar cloak woven with constellations.",
            costCoins = 240
        )
    )

    val petAffirmations: List<String> = listOf(
        "Tala hoots softly: \"One solid principle mastered today beats ten crammed tomorrow!\"",
        "Tala adjusts her spectacles: \"Check the stem first, then eliminate distractors with calm precision.\"",
        "Tala ruffles her golden feathers: \"Your 7-day consistency is how future LPTs are built!\"",
        "Tala perches proudly on your notes: \"Deep understanding turns tricky situational items into free points.\"",
        "Tala blinks warmly: \"Every quest completed today keeps your BLEPT momentum unstoppable.\""
    )
}

data class StreakPetState(
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val lastCompletedDate: String = "",
    val todayDate: String = "",
    val todayLessonsCount: Int = 0,
    val todayQuestionsCount: Int = 0,
    val todayFlashcardsCount: Int = 0,
    val todayStreakCounted: Boolean = false,
    val petUnlocked: Boolean = false,
    val petName: String = "Tala",
    val petBondXp: Int = 0,
    val petMessage: String = "Complete today's 3 quests to warm the Golden Egg and count Day 1!",
    val studyCoins: Int = 0,
    val claimedMilestoneDays: Set<Int> = emptySet(),
    val ownedAccessoryIds: Set<String> = emptySet(),
    val equippedAccessoryId: String? = null
) {
    val dailyQuests: List<DailyQuestProgress>
        get() = listOf(
            DailyQuestProgress(DailyQuestType.STUDY_LESSON, todayLessonsCount),
            DailyQuestProgress(DailyQuestType.ANSWER_QUESTIONS, todayQuestionsCount),
            DailyQuestProgress(DailyQuestType.REVIEW_FLASHCARDS, todayFlashcardsCount)
        )

    val completedQuestsCount: Int
        get() = dailyQuests.count { it.isCompleted }

    val allQuestsCompletedToday: Boolean
        get() = dailyQuests.all { it.isCompleted }

    val daysTowardUnlock: Int
        get() = if (petUnlocked) StreakPetCatalog.PET_UNLOCK_DAY else currentStreakDays.coerceIn(0, StreakPetCatalog.PET_UNLOCK_DAY)

    val daysRemainingToUnlock: Int
        get() = (StreakPetCatalog.PET_UNLOCK_DAY - daysTowardUnlock).coerceAtLeast(0)

    val highestReachedMilestoneDay: Int
        get() = maxOf(currentStreakDays, bestStreakDays).coerceAtMost(StreakPetCatalog.PET_UNLOCK_DAY)

    val claimableMilestoneDays: Set<Int>
        get() = StreakPetCatalog.milestones
            .map { it.day }
            .filter { it <= highestReachedMilestoneDay && it !in claimedMilestoneDays }
            .toSet()

    val petStage: PetStage
        get() = when {
            petUnlocked -> PetStage.UNLOCKED_OWL
            daysTowardUnlock >= 3 -> PetStage.CRACKING_EGG
            else -> PetStage.DORMANT_EGG
        }

    val petBondLevel: Int
        get() = 1 + (petBondXp / 100)

    val petBondProgressInLevel: Int
        get() = petBondXp % 100

    val equippedAccessory: PetAccessory?
        get() = StreakPetCatalog.accessories.firstOrNull { it.id == equippedAccessoryId }
}

class StreakPetStore internal constructor(
    private val storageFile: File?,
    private val todayProvider: () -> String = { currentLocalDateString() }
) {
    constructor() : this(null)

    private val lock = Any()
    private val _state = MutableStateFlow(normalizeForDate(loadFromDisk(), todayProvider()))
    val state: StateFlow<StreakPetState> = _state.asStateFlow()

    fun refreshForToday(todayDate: String = todayProvider()) {
        synchronized(lock) {
            val normalized = normalizeForDate(_state.value, todayDate)
            if (normalized != _state.value) {
                persistToDisk(normalized)
                _state.value = normalized
            }
        }
    }

    fun recordLessonStudied(todayDate: String = todayProvider()) {
        synchronized(lock) {
            val base = normalizeForDate(_state.value, todayDate)
            val prevCompleted = base.todayLessonsCount >= DailyQuestType.STUDY_LESSON.targetCount
            val nextLessons = base.todayLessonsCount + 1
            val nowCompleted = nextLessons >= DailyQuestType.STUDY_LESSON.targetCount
            val questCoinDelta = if (!prevCompleted && nowCompleted) DailyQuestType.STUDY_LESSON.coinReward else 0
            val updated = finalizeQuestUpdate(
                base.copy(
                    todayLessonsCount = nextLessons,
                    studyCoins = base.studyCoins + questCoinDelta
                ),
                todayDate
            )
            persistToDisk(updated)
            _state.value = updated
        }
    }

    fun recordQuestionAnswered(count: Int = 1, todayDate: String = todayProvider()) {
        if (count <= 0) return
        synchronized(lock) {
            val base = normalizeForDate(_state.value, todayDate)
            val prevCompleted = base.todayQuestionsCount >= DailyQuestType.ANSWER_QUESTIONS.targetCount
            val nextQuestions = base.todayQuestionsCount + count
            val nowCompleted = nextQuestions >= DailyQuestType.ANSWER_QUESTIONS.targetCount
            val questCoinDelta = if (!prevCompleted && nowCompleted) DailyQuestType.ANSWER_QUESTIONS.coinReward else 0
            val updated = finalizeQuestUpdate(
                base.copy(
                    todayQuestionsCount = nextQuestions,
                    studyCoins = base.studyCoins + questCoinDelta
                ),
                todayDate
            )
            persistToDisk(updated)
            _state.value = updated
        }
    }

    fun recordFlashcardReviewed(count: Int = 1, todayDate: String = todayProvider()) {
        if (count <= 0) return
        synchronized(lock) {
            val base = normalizeForDate(_state.value, todayDate)
            val prevCompleted = base.todayFlashcardsCount >= DailyQuestType.REVIEW_FLASHCARDS.targetCount
            val nextCards = base.todayFlashcardsCount + count
            val nowCompleted = nextCards >= DailyQuestType.REVIEW_FLASHCARDS.targetCount
            val questCoinDelta = if (!prevCompleted && nowCompleted) DailyQuestType.REVIEW_FLASHCARDS.coinReward else 0
            val updated = finalizeQuestUpdate(
                base.copy(
                    todayFlashcardsCount = nextCards,
                    studyCoins = base.studyCoins + questCoinDelta
                ),
                todayDate
            )
            persistToDisk(updated)
            _state.value = updated
        }
    }

    fun claimMilestoneReward(day: Int): String? {
        synchronized(lock) {
            val current = normalizeForDate(_state.value, todayProvider())
            val milestone = StreakPetCatalog.milestones.firstOrNull { it.day == day } ?: return null
            if (day > current.highestReachedMilestoneDay || day in current.claimedMilestoneDays) {
                return null
            }
            val nextOwned = buildSet {
                addAll(current.ownedAccessoryIds)
                milestone.grantedAccessoryId?.let { add(it) }
            }
            val unlocksPetNow = milestone.unlocksPet && !current.petUnlocked
            val nextUnlocked = current.petUnlocked || milestone.unlocksPet
            val nextEquipped = current.equippedAccessoryId ?: milestone.grantedAccessoryId
            val updated = current.copy(
                studyCoins = current.studyCoins + milestone.coinReward,
                claimedMilestoneDays = current.claimedMilestoneDays + day,
                petUnlocked = nextUnlocked,
                ownedAccessoryIds = nextOwned,
                equippedAccessoryId = if (nextUnlocked) nextEquipped else current.equippedAccessoryId,
                petMessage = if (unlocksPetNow) {
                    "Tala the Licensure Owl has hatched and joined your study desk!"
                } else {
                    "Claimed Day $day reward: ${milestone.title} (+${milestone.coinReward} Study Coins)!"
                }
            )
            persistToDisk(updated)
            _state.value = updated
            return updated.petMessage
        }
    }

    fun feedPet(): Result<String> {
        synchronized(lock) {
            val current = normalizeForDate(_state.value, todayProvider())
            if (!current.petUnlocked) {
                return Result.failure(IllegalStateException("Reach a 7-day streak to unlock Tala first."))
            }
            if (current.studyCoins < StreakPetCatalog.FEED_COST_COINS) {
                return Result.failure(
                    IllegalStateException("Need ${StreakPetCatalog.FEED_COST_COINS} Study Coins to buy a scholar treat.")
                )
            }
            val nextXp = current.petBondXp + StreakPetCatalog.FEED_BOND_XP
            val nextLevel = 1 + (nextXp / 100)
            val leveledUp = nextLevel > current.petBondLevel
            val message = if (leveledUp) {
                "Tala loved the scholar treat and reached Bond Level $nextLevel!"
            } else {
                "Tala happily nibbled a golden study treat (+${StreakPetCatalog.FEED_BOND_XP} Bond XP)!"
            }
            val updated = current.copy(
                studyCoins = current.studyCoins - StreakPetCatalog.FEED_COST_COINS,
                petBondXp = nextXp,
                petMessage = message
            )
            persistToDisk(updated)
            _state.value = updated
            return Result.success(message)
        }
    }

    fun petCompanion(): String {
        synchronized(lock) {
            val current = normalizeForDate(_state.value, todayProvider())
            if (!current.petUnlocked) {
                val msg = "The Golden Egg glows warmly! ${current.daysRemainingToUnlock} day(s) left to hatch Tala."
                val updated = current.copy(petMessage = msg)
                persistToDisk(updated)
                _state.value = updated
                return msg
            }
            val idx = ((current.petBondXp / 5) + current.currentStreakDays + current.todayQuestionsCount)
                .mod(StreakPetCatalog.petAffirmations.size)
            val quote = StreakPetCatalog.petAffirmations[idx]
            val updated = current.copy(petMessage = quote)
            persistToDisk(updated)
            _state.value = updated
            return quote
        }
    }

    fun buyOrEquipAccessory(accessoryId: String): Result<String> {
        synchronized(lock) {
            val current = normalizeForDate(_state.value, todayProvider())
            if (!current.petUnlocked) {
                return Result.failure(IllegalStateException("Unlock Tala on Day 7 to equip scholar accessories."))
            }
            val accessory = StreakPetCatalog.accessories.firstOrNull { it.id == accessoryId }
                ?: return Result.failure(IllegalArgumentException("Accessory not found."))

            if (accessory.id in current.ownedAccessoryIds) {
                val nextEquipped = if (current.equippedAccessoryId == accessory.id) null else accessory.id
                val msg = if (nextEquipped != null) {
                    "Tala is now wearing ${accessory.name}!"
                } else {
                    "Removed ${accessory.name}."
                }
                val updated = current.copy(equippedAccessoryId = nextEquipped, petMessage = msg)
                persistToDisk(updated)
                _state.value = updated
                return Result.success(msg)
            }

            if (current.studyCoins < accessory.costCoins) {
                return Result.failure(
                    IllegalStateException("Need ${accessory.costCoins} Study Coins to unlock ${accessory.name}.")
                )
            }
            val msg = "Unlocked and equipped ${accessory.name} for Tala!"
            val updated = current.copy(
                studyCoins = current.studyCoins - accessory.costCoins,
                ownedAccessoryIds = current.ownedAccessoryIds + accessory.id,
                equippedAccessoryId = accessory.id,
                petMessage = msg
            )
            persistToDisk(updated)
            _state.value = updated
            return Result.success(msg)
        }
    }

    private fun finalizeQuestUpdate(candidate: StreakPetState, todayDate: String): StreakPetState {
        if (!candidate.allQuestsCompletedToday || candidate.todayStreakCounted) {
            return candidate
        }
        val nextStreak = if (candidate.lastCompletedDate.isNotBlank() && isYesterday(candidate.lastCompletedDate, todayDate)) {
            candidate.currentStreakDays + 1
        } else if (candidate.lastCompletedDate == todayDate) {
            candidate.currentStreakDays.coerceAtLeast(1)
        } else {
            1
        }
        val nextBest = maxOf(candidate.bestStreakDays, nextStreak)
        val unlockedNow = nextStreak >= StreakPetCatalog.PET_UNLOCK_DAY
        val nextPetUnlocked = candidate.petUnlocked || unlockedNow
        val nextOwned = if (unlockedNow) {
            candidate.ownedAccessoryIds + "acc_mortarboard"
        } else {
            candidate.ownedAccessoryIds
        }
        val nextEquipped = if (unlockedNow && candidate.equippedAccessoryId == null) {
            "acc_mortarboard"
        } else {
            candidate.equippedAccessoryId
        }
        val msg = when {
            unlockedNow && !candidate.petUnlocked ->
                "7-Day Streak reached! Tala the Licensure Owl is now UNLOCKED — claim your Day 7 Grand Reward!"
            nextPetUnlocked ->
                "All 3 daily quests done! Day $nextStreak streak counted (+${StreakPetCatalog.DAILY_STREAK_BONUS_COINS} Study Coins)!"
            else ->
                "All 3 daily quests done! Day $nextStreak/7 counted (+${StreakPetCatalog.DAILY_STREAK_BONUS_COINS} Study Coins)!"
        }
        return candidate.copy(
            currentStreakDays = nextStreak,
            bestStreakDays = nextBest,
            lastCompletedDate = todayDate,
            todayDate = todayDate,
            todayStreakCounted = true,
            petUnlocked = nextPetUnlocked,
            ownedAccessoryIds = nextOwned,
            equippedAccessoryId = nextEquipped,
            studyCoins = candidate.studyCoins + StreakPetCatalog.DAILY_STREAK_BONUS_COINS,
            petMessage = msg
        )
    }

    private fun normalizeForDate(state: StreakPetState, todayDate: String): StreakPetState {
        if (state.todayDate == todayDate) {
            return state
        }
        val streakStillAlive = state.lastCompletedDate == todayDate ||
            (state.lastCompletedDate.isNotBlank() && isYesterday(state.lastCompletedDate, todayDate))
        val nextStreak = if (streakStillAlive) state.currentStreakDays else 0
        val nextCounted = state.lastCompletedDate == todayDate
        val resetMessage = when {
            state.petUnlocked -> "New study day! Complete all 3 quests with Tala to keep your streak going."
            nextStreak > 0 -> "Day $nextStreak streak active! Finish all 3 quests today to reach Day ${nextStreak + 1}/7."
            else -> "Complete today's 3 quests to warm the Golden Egg and count Day 1!"
        }
        return state.copy(
            currentStreakDays = nextStreak,
            todayDate = todayDate,
            todayLessonsCount = if (nextCounted) state.todayLessonsCount else 0,
            todayQuestionsCount = if (nextCounted) state.todayQuestionsCount else 0,
            todayFlashcardsCount = if (nextCounted) state.todayFlashcardsCount else 0,
            todayStreakCounted = nextCounted,
            petMessage = resetMessage
        )
    }

    private fun loadFromDisk(): StreakPetState {
        val file = storageFile ?: return StreakPetState()
        if (!file.exists()) return StreakPetState()
        return runCatching {
            val raw = file.readText(Charsets.UTF_8)
            if (raw.isBlank()) return StreakPetState()
            val obj = JSONObject(raw)
            val claimed = mutableSetOf<Int>()
            obj.optJSONArray("claimedMilestoneDays")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val d = arr.optInt(i, -1)
                    if (d in 1..StreakPetCatalog.PET_UNLOCK_DAY) claimed += d
                }
            }
            val owned = mutableSetOf<String>()
            obj.optJSONArray("ownedAccessoryIds")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val id = arr.optString(i, "").trim()
                    if (id.isNotEmpty()) owned += id
                }
            }
            StreakPetState(
                currentStreakDays = obj.optInt("currentStreakDays", 0).coerceAtLeast(0),
                bestStreakDays = obj.optInt("bestStreakDays", 0).coerceAtLeast(0),
                lastCompletedDate = obj.optString("lastCompletedDate", ""),
                todayDate = obj.optString("todayDate", ""),
                todayLessonsCount = obj.optInt("todayLessonsCount", 0).coerceAtLeast(0),
                todayQuestionsCount = obj.optInt("todayQuestionsCount", 0).coerceAtLeast(0),
                todayFlashcardsCount = obj.optInt("todayFlashcardsCount", 0).coerceAtLeast(0),
                todayStreakCounted = obj.optBoolean("todayStreakCounted", false),
                petUnlocked = obj.optBoolean("petUnlocked", false),
                petName = obj.optString("petName", "Tala").ifBlank { "Tala" },
                petBondXp = obj.optInt("petBondXp", 0).coerceAtLeast(0),
                petMessage = obj.optString("petMessage", "").ifBlank {
                    "Complete today's 3 quests to warm the Golden Egg and count Day 1!"
                },
                studyCoins = obj.optInt("studyCoins", 0).coerceAtLeast(0),
                claimedMilestoneDays = claimed,
                ownedAccessoryIds = owned,
                equippedAccessoryId = obj.optString("equippedAccessoryId", "").ifBlank { null }
            )
        }.getOrDefault(StreakPetState())
    }

    private fun persistToDisk(value: StreakPetState) {
        val file = storageFile ?: return
        runCatching {
            file.parentFile?.mkdirs()
            val obj = JSONObject().apply {
                put("currentStreakDays", value.currentStreakDays)
                put("bestStreakDays", value.bestStreakDays)
                put("lastCompletedDate", value.lastCompletedDate)
                put("todayDate", value.todayDate)
                put("todayLessonsCount", value.todayLessonsCount)
                put("todayQuestionsCount", value.todayQuestionsCount)
                put("todayFlashcardsCount", value.todayFlashcardsCount)
                put("todayStreakCounted", value.todayStreakCounted)
                put("petUnlocked", value.petUnlocked)
                put("petName", value.petName)
                put("petBondXp", value.petBondXp)
                put("petMessage", value.petMessage)
                put("studyCoins", value.studyCoins)
                put("claimedMilestoneDays", JSONArray(value.claimedMilestoneDays.sorted()))
                put("ownedAccessoryIds", JSONArray(value.ownedAccessoryIds.sorted()))
                put("equippedAccessoryId", value.equippedAccessoryId ?: "")
            }
            val tmpFile = File(file.parentFile, "${file.name}.tmp")
            tmpFile.writeText(obj.toString(), Charsets.UTF_8)
            if (!tmpFile.renameTo(file)) {
                file.writeText(obj.toString(), Charsets.UTF_8)
                tmpFile.delete()
            }
        }
    }

    companion object {
        @Volatile
        private var instance: StreakPetStore? = null

        fun getInstance(context: Context): StreakPetStore {
            return instance ?: synchronized(this) {
                instance ?: StreakPetStore(
                    File(context.applicationContext.filesDir, "saligan_streak_pet.json")
                ).also { instance = it }
            }
        }

        fun currentLocalDateString(nowMillis: Long = System.currentTimeMillis()): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return fmt.format(Date(nowMillis))
        }

        internal fun isYesterday(candidateDate: String, todayDate: String): Boolean {
            return runCatching {
                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
                val todayParsed = fmt.parse(todayDate) ?: return false
                val cal = Calendar.getInstance().apply {
                    time = todayParsed
                    add(Calendar.DAY_OF_YEAR, -1)
                }
                fmt.format(cal.time) == candidateDate
            }.getOrDefault(false)
        }
    }
}
