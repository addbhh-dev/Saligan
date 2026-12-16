package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.FlashcardLifetimeStats
import com.example.data.local.FlashcardStatsStore
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.SaliganRepository
import com.example.domain.flashcards.ConfidenceRating
import com.example.domain.flashcards.FlashcardSrsState
import com.example.domain.flashcards.Sm2Scheduler
import com.example.domain.model.BleptComponent
import com.example.ui.viewmodel.FlashcardsUiState
import com.example.ui.viewmodel.FlashcardsViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FlashcardsGameTest {

    private lateinit var context: Context
    private lateinit var db: SaliganDatabase
    private lateinit var repo: SaliganRepository
    private lateinit var statsStore: FlashcardStatsStore

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = SaliganRepository(db.saliganDao(), OfflinePageStorage(context))
        statsStore = FlashcardStatsStore()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun deckBuildsAndFiltersByComponent() {
        val vm = FlashcardsViewModel(repo, statsStore)
        val initial = vm.uiState.value
        assertTrue(initial.totalAvailableCount > 0)
        assertEquals(10, initial.sprintTargetCount)
        assertNotNull(initial.currentCard)

        vm.selectComponent(BleptComponent.GENERAL_EDUCATION)
        val geState = vm.uiState.value
        assertEquals(BleptComponent.GENERAL_EDUCATION, geState.selectedComponent)
        assertTrue(geState.queue.isNotEmpty())
        assertTrue(geState.queue.all { it.component == BleptComponent.GENERAL_EDUCATION })
    }

    @Test
    fun sm2SchedulerAdjustsIntervalsAndEaseByConfidence() {
        val baseTime = 1_700_000_000_000L
        val firstGood = Sm2Scheduler.schedule(null, "c1", ConfidenceRating.GOOD, baseTime)
        assertEquals(1, firstGood.repetitions)
        assertEquals(1, firstGood.intervalDays)
        assertEquals(2.5, firstGood.easeFactor, 0.001)

        val secondGood = Sm2Scheduler.schedule(firstGood, "c1", ConfidenceRating.GOOD, baseTime)
        assertEquals(2, secondGood.repetitions)
        assertEquals(6, secondGood.intervalDays)

        val thirdGood = Sm2Scheduler.schedule(secondGood, "c1", ConfidenceRating.GOOD, baseTime)
        assertEquals(3, thirdGood.repetitions)
        assertEquals(15, thirdGood.intervalDays)

        val easyFromNew = Sm2Scheduler.schedule(null, "c2", ConfidenceRating.EASY, baseTime)
        assertEquals(4, easyFromNew.intervalDays)
        assertEquals(2.6, easyFromNew.easeFactor, 0.001)

        val lapsed = Sm2Scheduler.schedule(thirdGood, "c1", ConfidenceRating.AGAIN, baseTime)
        assertEquals(0, lapsed.repetitions)
        assertEquals(0, lapsed.intervalDays)
        assertEquals(1, lapsed.lapses)
        assertTrue(lapsed.easeFactor < thirdGood.easeFactor)
    }

    @Test
    fun twoOptionChoicesFlipCardOnWrongOrRightAndAwardBonusOnlyForRight() {
        val vm = FlashcardsViewModel(repo, statsStore)
        vm.setSprintSize(30)

        val quizCards = vm.uiState.value.queue.filter { it.twoOptionQuiz != null }
        val plainCards = vm.uiState.value.queue.filter { it.twoOptionQuiz == null }
        assertTrue("Expected some cards to include 2-option choices", quizCards.isNotEmpty())
        assertTrue("Expected some cards to remain classic flip cards", plainCards.isNotEmpty())

        // Advance to a card with 2-option choices
        while (vm.uiState.value.currentCard?.twoOptionQuiz == null && !vm.uiState.value.sprintComplete) {
            vm.rateCard(ConfidenceRating.GOOD)
        }
        val quizCard = vm.uiState.value.currentCard!!
        val quiz = quizCard.twoOptionQuiz!!
        assertEquals(2, quiz.choices.size)
        assertEquals(1, quiz.choices.count { it.isCorrect })

        val wrongIndex = quiz.choices.indexOfFirst { !it.isCorrect }
        val xpBeforeWrong = vm.uiState.value.sessionXp
        assertFalse(vm.uiState.value.isFlipped)

        // Tapping the WRONG option still flips the card and awards no choice bonus
        vm.selectTwoOptionChoice(wrongIndex)
        assertTrue(vm.uiState.value.isFlipped)
        assertEquals(wrongIndex, vm.uiState.value.selectedChoiceIndex)
        assertEquals(xpBeforeWrong, vm.uiState.value.sessionXp)

        // Rate AGAIN so we advance to next card and find another 2-option card
        vm.rateCard(ConfidenceRating.AGAIN)
        assertNull(vm.uiState.value.selectedChoiceIndex)
        assertFalse(vm.uiState.value.isFlipped)

        while (vm.uiState.value.currentCard?.twoOptionQuiz == null && !vm.uiState.value.sprintComplete) {
            vm.rateCard(ConfidenceRating.GOOD)
        }
        val secondQuizCard = vm.uiState.value.currentCard!!
        val rightIndex = secondQuizCard.twoOptionQuiz!!.choices.indexOfFirst { it.isCorrect }
        val xpBeforeRight = vm.uiState.value.sessionXp

        // Tapping the RIGHT option flips the card and awards TWO_OPTION_BONUS_XP
        vm.selectTwoOptionChoice(rightIndex)
        assertTrue(vm.uiState.value.isFlipped)
        assertEquals(rightIndex, vm.uiState.value.selectedChoiceIndex)
        assertEquals(xpBeforeRight + FlashcardsUiState.TWO_OPTION_BONUS_XP, vm.uiState.value.sessionXp)
    }

    @Test
    fun comboMultiplierAndSprintCompletionAwardBonusXpWithSm2() {
        val vm = FlashcardsViewModel(repo, statsStore)
        vm.setSprintSize(5)
        assertEquals(5, vm.uiState.value.sprintTargetCount)

        // Card 1: hint used -> Good (8 * 1.0 = 8 XP), streak 1, interval 1d
        val card1Id = vm.uiState.value.currentCard!!.id
        vm.revealHint()
        assertTrue(vm.uiState.value.hintRevealed)
        vm.flipCard()
        assertTrue(vm.uiState.value.isFlipped)
        vm.rateCard(ConfidenceRating.GOOD)
        assertEquals(1, vm.uiState.value.currentStreak)
        assertEquals(8, vm.uiState.value.sessionXp)
        assertEquals(1, vm.uiState.value.srsMap[card1Id]?.intervalDays)

        // Card 2: Easy at streak 2 -> 16 * 1.5 = 24 XP, interval 4d
        val card2Id = vm.uiState.value.currentCard!!.id
        vm.rateCard(ConfidenceRating.EASY)
        assertEquals(2, vm.uiState.value.currentStreak)
        assertEquals(32, vm.uiState.value.sessionXp)
        assertEquals(4, vm.uiState.value.srsMap[card2Id]?.intervalDays)

        // Card 3: Again resets streak and awards +5 XP, queues card again
        val retriedCard = vm.uiState.value.currentCard!!
        val sizeBeforeRetry = vm.uiState.value.queue.size
        vm.rateCard(ConfidenceRating.AGAIN)
        assertEquals(0, vm.uiState.value.currentStreak)
        assertEquals(37, vm.uiState.value.sessionXp)
        assertEquals(sizeBeforeRetry + 1, vm.uiState.value.queue.size)
        assertTrue(vm.uiState.value.missedCards.any { it.id == retriedCard.id })
        assertEquals(0, vm.uiState.value.srsMap[retriedCard.id]?.intervalDays)

        // Master remaining cards until sprint complete
        while (!vm.uiState.value.sprintComplete) {
            vm.rateCard(ConfidenceRating.GOOD)
        }

        val completed = vm.uiState.value
        assertTrue(completed.sprintComplete)
        assertEquals(5, completed.masteredCardIds.size)
        assertEquals(1, completed.lifetimeStats.completedSprints)
        assertTrue(completed.sessionXp >= 37 + FlashcardsUiState.SPRINT_BONUS_XP)
        assertEquals(80, completed.firstTryAccuracyPercent)

        // Practice missed cards only
        vm.startNewSprint(onlyMissed = true)
        val missedRound = vm.uiState.value
        assertFalse(missedRound.sprintComplete)
        assertEquals(1, missedRound.sprintTargetCount)
        assertEquals(retriedCard.id, missedRound.currentCard?.id)
    }

    @Test
    fun dueCardsArePrioritizedFirstWhenStartingSprint() {
        val probeVm = FlashcardsViewModel(repo, statsStore)
        val seededCardId = probeVm.uiState.value.queue.last().id
        val pastDueTime = System.currentTimeMillis() - Sm2Scheduler.DAY_MILLIS
        // Force a card to be overdue in statsStore
        statsStore.recordSrsReview(seededCardId, ConfidenceRating.AGAIN, nowMillis = pastDueTime)
        val srs = statsStore.srsMap.value[seededCardId]
        assertNotNull(srs)
        assertTrue(srs!!.isDue(System.currentTimeMillis()))

        val vm = FlashcardsViewModel(repo, statsStore)
        val state = vm.uiState.value
        assertTrue(state.dueCount >= 1)
        assertEquals(seededCardId, state.queue.first().id)
    }

    @Test
    fun rankProgressesWithLifetimeXp() {
        assertEquals(1, FlashcardLifetimeStats(0).rank.level)
        assertEquals("Apprentice", FlashcardLifetimeStats(0).rank.title)
        assertEquals(2, FlashcardLifetimeStats(100).rank.level)
        assertEquals("Scholar", FlashcardLifetimeStats(100).rank.title)
        assertEquals(3, FlashcardLifetimeStats(250).rank.level)
        assertEquals("Mentor", FlashcardLifetimeStats(250).rank.title)
        assertEquals(4, FlashcardLifetimeStats(500).rank.level)
        assertEquals("Master", FlashcardLifetimeStats(500).rank.title)
        assertEquals(5, FlashcardLifetimeStats(900).rank.level)
        assertEquals("Topnotcher", FlashcardLifetimeStats(900).rank.title)
    }
}
