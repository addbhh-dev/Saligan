package com.example

import com.example.data.local.PetStage
import com.example.data.local.StreakPetCatalog
import com.example.data.local.StreakPetStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StreakPetStoreTest {

    @Test
    fun streakOnlyCountsOnceAllThreeDailyQuestsAreCompleted() {
        var currentDay = "2026-06-01"
        val store = StreakPetStore(storageFile = null, todayProvider = { currentDay })

        // Complete quest 1 (1 lesson) and quest 2 (5 questions) — streak must NOT count yet
        store.recordLessonStudied(currentDay)
        store.recordQuestionAnswered(5, currentDay)

        val partial = store.state.value
        assertEquals(2, partial.completedQuestsCount)
        assertFalse(partial.todayStreakCounted)
        assertEquals(0, partial.currentStreakDays)
        assertEquals(45, partial.studyCoins) // 20 + 25 quest coins

        // Complete 4 of 5 flashcards — still not counted
        store.recordFlashcardReviewed(4, currentDay)
        assertFalse(store.state.value.todayStreakCounted)
        assertEquals(0, store.state.value.currentStreakDays)

        // 5th flashcard finishes all 3 quests -> Day 1 streak counts!
        store.recordFlashcardReviewed(1, currentDay)
        val completed = store.state.value
        assertTrue(completed.todayStreakCounted)
        assertEquals(1, completed.currentStreakDays)
        assertEquals(1, completed.bestStreakDays)
        assertEquals(115, completed.studyCoins) // 20 + 25 + 20 + 50 daily streak bonus
        assertTrue(1 in completed.claimableMilestoneDays)
        assertFalse(completed.petUnlocked)
        assertEquals(PetStage.DORMANT_EGG, completed.petStage)
    }

    @Test
    fun completingAllQuestsForSevenConsecutiveDaysUnlocksTalaPetAndRewards() {
        val days = listOf(
            "2026-06-01",
            "2026-06-02",
            "2026-06-03",
            "2026-06-04",
            "2026-06-05",
            "2026-06-06",
            "2026-06-07"
        )
        var currentDay = days.first()
        val store = StreakPetStore(storageFile = null, todayProvider = { currentDay })

        days.forEachIndexed { idx, day ->
            currentDay = day
            store.refreshForToday(day)
            store.recordLessonStudied(day)
            store.recordQuestionAnswered(5, day)
            store.recordFlashcardReviewed(5, day)
            assertEquals(idx + 1, store.state.value.currentStreakDays)
            if (idx < 6) {
                assertFalse("Pet should stay locked before Day 7", store.state.value.petUnlocked)
            }
            if (idx == 2) {
                assertEquals(PetStage.CRACKING_EGG, store.state.value.petStage)
            }
        }

        val day7 = store.state.value
        assertTrue(day7.petUnlocked)
        assertEquals(PetStage.UNLOCKED_OWL, day7.petStage)
        assertEquals(StreakPetCatalog.PET_UNLOCK_DAY, day7.currentStreakDays)
        assertTrue("acc_mortarboard" in day7.ownedAccessoryIds)
        assertEquals((1..7).toSet(), day7.claimableMilestoneDays)

        // Claim Day 7 Grand Reward (+250 coins) and feed Tala
        val coinsBeforeClaim = day7.studyCoins
        val claimMsg = store.claimMilestoneReward(7)
        assertNotNull(claimMsg)
        assertEquals(coinsBeforeClaim + 250, store.state.value.studyCoins)
        assertTrue(7 in store.state.value.claimedMilestoneDays)

        val feedResult = store.feedPet()
        assertTrue(feedResult.isSuccess)
        assertEquals(StreakPetCatalog.FEED_BOND_XP, store.state.value.petBondXp)
        assertEquals(coinsBeforeClaim + 250 - StreakPetCatalog.FEED_COST_COINS, store.state.value.studyCoins)

        // Missing a day resets active streak to 0 while keeping Tala unlocked permanently
        currentDay = "2026-06-10"
        store.refreshForToday(currentDay)
        val afterMiss = store.state.value
        assertEquals(0, afterMiss.currentStreakDays)
        assertEquals(7, afterMiss.bestStreakDays)
        assertTrue(afterMiss.petUnlocked)
    }
}
