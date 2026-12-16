package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.SaliganRepository
import com.example.domain.assessment.ChoiceRationalizer
import com.example.domain.importer.QuestionRationaleValidator
import com.example.domain.model.AssessmentMode
import com.example.ui.screens.AssessmentSessionScreen
import com.example.ui.theme.SaliganTheme
import com.example.ui.theme.ThemePreference
import com.example.ui.viewmodel.ActiveSessionUiState
import com.example.ui.viewmodel.AssessmentViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PracticeChoiceRationaleTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: SaliganDatabase
    private lateinit var repo: SaliganRepository

    @Before
    fun setUp() {
        SaliganContentCatalog.clearCustomContent()
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = SaliganRepository(db.saliganDao(), OfflinePageStorage(context))
    }

    @After
    fun tearDown() {
        SaliganContentCatalog.clearCustomContent()
        db.close()
    }

    @Test
    fun allCatalogQuestionsProduceValidDistinctLogicalRationalesForEveryChoice() {
        val questions = SaliganContentCatalog.allQuestions
        assertTrue(questions.isNotEmpty())

        questions.forEach { q ->
            val perChoice = ChoiceRationalizer.buildPerOriginalChoiceRationales(q)
            assertEquals("Expected ${q.choices.size} rationales for ${q.id}", q.choices.size, perChoice.size)
            if (q.choices.size == 4) {
                val result = QuestionRationaleValidator.validateQuestionRationales(
                    choices = q.choices,
                    rationales = perChoice,
                    correctIndex = q.correctIndex
                )
                assertTrue(
                    "Invalid per-choice rationale for ${q.id}: ${result.reasons}",
                    result.isValid
                )
            } else {
                perChoice.forEach { text ->
                    assertTrue(text.isNotBlank())
                    assertFalse(QuestionRationaleValidator.containsBannedFiller(text))
                }
            }
        }
    }

    @Test
    fun allBuiltInQuestionsHaveComprehensiveRationalesInCatalogWithoutCircularPhrasing() {
        val builtIn = SaliganContentCatalog.builtInQuestions
        assertEquals(362, builtIn.size)

        val ppstCount = builtIn.count { it.id.startsWith("q_ppst") }
        val lawCount = builtIn.count { it.id.startsWith("q_law") }
        assertEquals(25, ppstCount)
        assertEquals(25, lawCount)

        val circularPatterns = listOf(
            Regex("points toward the keyed", RegexOption.IGNORE_CASE),
            Regex("because the answer is", RegexOption.IGNORE_CASE),
            Regex("misses the specific mechanism tested in", RegexOption.IGNORE_CASE),
            Regex("conflates a secondary aspect of", RegexOption.IGNORE_CASE)
        )

        builtIn.forEach { q ->
            val builtInRationales = ChoiceRationalizer.findBuiltInRationales(q.id)
            assertTrue("Question ${q.id} must have built-in comprehensive rationales", builtInRationales != null)
            assertEquals("Question ${q.id} must have 4 rationales", 4, builtInRationales!!.size)

            val perChoice = ChoiceRationalizer.buildPerOriginalChoiceRationales(q)
            assertEquals(4, perChoice.size)

            perChoice.forEachIndexed { idx, explanation ->
                circularPatterns.forEach { pattern ->
                    assertFalse(
                        "Question ${q.id} choice $idx rationale should not be shallow/circular: '$explanation'",
                        pattern.containsMatchIn(explanation)
                    )
                }
                assertTrue(
                    "Question ${q.id} choice $idx rationale must be substantive: '$explanation'",
                    QuestionRationaleValidator.countWords(explanation) >= QuestionRationaleValidator.MIN_RATIONALE_WORDS
                )
            }
        }
    }

    @Test
    fun practiceDrillSelectEvaluatesImmediatelyThenViewRationaleTogglesAnalysis() = runBlocking {
        val vm = AssessmentViewModel(repo, random = Random(42))
        val collector = launch(Dispatchers.Main.immediate) { vm.sessionState.collect {} }

        vm.startPracticeDrill(itemCount = 2)
        withTimeout(5_000) {
            while (!vm.sessionState.value.isActive) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
        }

        val firstQ = vm.sessionState.value.questions[0]
        // Selecting a choice immediately locks/evaluates and logs it while keeping rationale hidden
        vm.selectAnswer(firstQ.id, 0)
        withTimeout(5_000) {
            while (!vm.sessionState.value.isQuestionLocked(firstQ.id)) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
        }
        assertFalse(firstQ.id in vm.sessionState.value.revealedQuestionIds)
        withTimeout(5_000) {
            while (db.saliganDao().getAllQuestionAttemptLogsOnce().isEmpty()) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
        }

        // Tapping View Rationale reveals rationale without creating a duplicate attempt log
        vm.viewRationale(firstQ.id)
        withTimeout(5_000) {
            while (firstQ.id !in vm.sessionState.value.revealedQuestionIds) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
        }
        assertEquals(1, db.saliganDao().getAllQuestionAttemptLogsOnce().size)

        // Tapping View Rationale again hides it cleanly
        vm.viewRationale(firstQ.id)
        withTimeout(5_000) {
            while (firstQ.id in vm.sessionState.value.revealedQuestionIds) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
        }
        assertEquals(1, db.saliganDao().getAllQuestionAttemptLogsOnce().size)

        // Direct viewRationale without selection on second question still works cleanly without logging a guess
        vm.nextQuestion()
        val secondQ = vm.sessionState.value.questions[1]
        vm.viewRationale(secondQ.id)
        withTimeout(5_000) {
            while (secondQ.id !in vm.sessionState.value.revealedQuestionIds) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
        }
        assertEquals(1, db.saliganDao().getAllQuestionAttemptLogsOnce().size)

        collector.cancel()
    }

    @Test
    fun practiceDrillShowsCorrectOrWrongFeedbackFirstThenViewRationaleAndNextQuestion() {
        val twoQuestions = SaliganContentCatalog.allQuestions.take(2)
        val firstQ = twoQuestions[0]
        composeRule.setContent {
            SaliganTheme(themePreference = ThemePreference.LIGHT) {
                var state by remember {
                    mutableStateOf(
                        ActiveSessionUiState(
                            isActive = true,
                            mode = AssessmentMode.PRACTICE_DRILL,
                            title = "Practice Drill",
                            questions = twoQuestions,
                            shuffledChoiceIndicesByQuestionId = twoQuestions.associate {
                                it.id to it.choices.indices.toList()
                            },
                            currentIndex = 0
                        )
                    )
                }
                AssessmentSessionScreen(
                    state = state,
                    onSelectAnswer = { qId, idx ->
                        if (qId !in state.lockedQuestionIds) {
                            state = state.copy(
                                selectedAnswers = state.selectedAnswers + (qId to idx),
                                lockedQuestionIds = state.lockedQuestionIds + qId
                            )
                        }
                    },
                    onLockAnswer = {},
                    onViewRationale = { qId ->
                        val next = if (qId in state.revealedQuestionIds) {
                            state.revealedQuestionIds - qId
                        } else {
                            state.revealedQuestionIds + qId
                        }
                        state = state.copy(revealedQuestionIds = next)
                    },
                    onGoToQuestion = {},
                    onNextQuestion = {},
                    onPreviousQuestion = {},
                    onToggleFlag = {},
                    onToggleBookmark = {},
                    onTogglePause = {},
                    onSubmit = {},
                    onAbandon = {}
                )
            }
        }

        // Before answering: feedback banner, View Rationale, and Next Question are hidden
        composeRule.onNodeWithTag("session_answer_feedback").assertDoesNotExist()
        composeRule.onNodeWithTag("session_view_rationale_button").assertDoesNotExist()
        composeRule.onNodeWithTag("session_next_question_button").assertDoesNotExist()
        composeRule.onNodeWithTag("session_rationale_card").assertDoesNotExist()

        // Tap the correct choice -> Correct feedback + View Rationale (left) + Next Question (right) appear
        composeRule.onNodeWithTag("session_choice_${firstQ.correctIndex}").performScrollTo().performClick()
        composeRule.onNodeWithTag("session_answer_feedback").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Correct!").assertIsDisplayed()
        composeRule.onNodeWithTag("session_view_rationale_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("session_next_question_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("session_rationale_card").assertDoesNotExist()

        // Tap View Rationale -> per-choice analysis card appears
        composeRule.onNodeWithTag("session_view_rationale_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("session_rationale_card").performScrollTo().assertIsDisplayed()
    }
}
