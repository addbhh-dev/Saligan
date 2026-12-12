package com.example

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedQuestionEntity
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.DomainScoreBreakdown
import com.example.data.repository.ExamAttemptSummary
import com.example.data.repository.RecordedAnswerDetail
import com.example.data.repository.SaliganRepository
import com.example.domain.analysis.AnalysisModeFilter
import com.example.domain.analysis.AnalysisTimeFilter
import com.example.domain.analysis.ItemAnalysisAnalyzer
import com.example.domain.analysis.ItemAnalysisFlag
import com.example.domain.model.AssessmentMode
import com.example.domain.model.BleptComponent
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.ui.viewmodel.ActiveSessionUiState
import com.example.ui.viewmodel.AssessmentViewModel
import com.example.ui.viewmodel.ItemAnalysisTab
import com.example.ui.viewmodel.ItemAnalysisViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ItemAnalysisTest {

    private lateinit var context: Context
    private lateinit var db: SaliganDatabase
    private lateinit var repo: SaliganRepository

    private val sampleQuestion1 = Question(
        id = "q_easy",
        domainId = "dom_geography",
        topicId = "top_geo_physical",
        stem = "What is the capital of the Philippines?",
        choices = listOf("Manila", "Cebu", "Davao", "Iloilo"),
        correctIndex = 0,
        rationale = "Manila is the designated capital of the Philippines.",
        difficulty = QuestionDifficulty.FOUNDATIONAL,
        referenceHint = "Geography of PH",
        competencyCode = "GEO-01",
        cognitiveLevel = CognitiveLevel.REMEMBER,
        reviewStatus = ReviewStatus.APPROVED
    )

    private val sampleQuestion2 = Question(
        id = "q_hard_distractor",
        domainId = "dom_economics",
        topicId = "top_econ_micro",
        stem = "Which monetary policy tool impacts the money supply most directly?",
        choices = listOf("Reserve requirement", "Open market operations", "Discount rate", "Moral suasion"),
        correctIndex = 1,
        rationale = "Open market operations are conducted daily and directly impact reserve balances.",
        difficulty = QuestionDifficulty.BOARD_CHALLENGE,
        referenceHint = "Macroeconomics Reviewer",
        competencyCode = "ECON-04",
        cognitiveLevel = CognitiveLevel.ANALYZE,
        reviewStatus = ReviewStatus.APPROVED
    )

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
    fun emptyAttemptsProducesEmptyAnalysisReport() {
        val report = ItemAnalysisAnalyzer.analyze(
            attempts = emptyList(),
            allQuestions = listOf(sampleQuestion1, sampleQuestion2),
            importedQuestions = emptyList(),
            bookmarkedQuestionIds = emptySet()
        )
        assertTrue(report.isEmpty)
        assertEquals(0, report.totalQuestionsAnalyzed)
        assertEquals(0, report.totalAttemptsConsidered)
    }

    @Test
    fun flagsTriggerCorrectlyBasedOnSeenCountAndDistractorPicks() {
        val now = System.currentTimeMillis()

        // Attempt 1: q_easy answered correctly (index 0), q_hard answered wrongly (index 0)
        val attempt1 = ExamAttemptSummary(
            id = 1L,
            mode = AssessmentMode.PRACTICE_DRILL,
            title = "Practice 1",
            totalQuestions = 2,
            correctCount = 1,
            elapsedSeconds = 60,
            passed = false,
            domainBreakdowns = emptyList(),
            answerDetails = listOf(
                RecordedAnswerDetail("q_easy", selectedIndex = 0, correctIndex = 0),
                RecordedAnswerDetail("q_hard_distractor", selectedIndex = 0, correctIndex = 1)
            ),
            completedAt = now - 10000
        )

        // Attempt 2: q_easy answered correctly (index 0), q_hard answered wrongly (index 0)
        val attempt2 = ExamAttemptSummary(
            id = 2L,
            mode = AssessmentMode.PRACTICE_DRILL,
            title = "Practice 2",
            totalQuestions = 2,
            correctCount = 1,
            elapsedSeconds = 60,
            passed = false,
            domainBreakdowns = emptyList(),
            answerDetails = listOf(
                RecordedAnswerDetail("q_easy", selectedIndex = 0, correctIndex = 0),
                RecordedAnswerDetail("q_hard_distractor", selectedIndex = 0, correctIndex = 1)
            ),
            completedAt = now - 8000
        )

        // Attempt 3: q_easy answered correctly (index 0), q_hard answered wrongly (index 0)
        val attempt3 = ExamAttemptSummary(
            id = 3L,
            mode = AssessmentMode.PRACTICE_DRILL,
            title = "Practice 3",
            totalQuestions = 2,
            correctCount = 1,
            elapsedSeconds = 60,
            passed = false,
            domainBreakdowns = emptyList(),
            answerDetails = listOf(
                RecordedAnswerDetail("q_easy", selectedIndex = 0, correctIndex = 0),
                RecordedAnswerDetail("q_hard_distractor", selectedIndex = 0, correctIndex = 1)
            ),
            completedAt = now - 6000
        )

        // Attempt 4: q_hard answered correctly (index 1)
        val attempt4 = ExamAttemptSummary(
            id = 4L,
            mode = AssessmentMode.TOPIC_QUIZ,
            title = "Quiz 1",
            totalQuestions = 1,
            correctCount = 1,
            elapsedSeconds = 30,
            passed = true,
            domainBreakdowns = emptyList(),
            answerDetails = listOf(
                RecordedAnswerDetail("q_hard_distractor", selectedIndex = 1, correctIndex = 1)
            ),
            completedAt = now - 4000
        )

        // Attempt 5: q_hard answered wrongly (index 2)
        // Notice choice 3 is never picked across 5 attempts!
        val attempt5 = ExamAttemptSummary(
            id = 5L,
            mode = AssessmentMode.MOCK_EXAM,
            title = "Mock Exam 1",
            totalQuestions = 1,
            correctCount = 0,
            elapsedSeconds = 45,
            passed = false,
            domainBreakdowns = emptyList(),
            answerDetails = listOf(
                RecordedAnswerDetail("q_hard_distractor", selectedIndex = 2, correctIndex = 1)
            ),
            completedAt = now - 2000
        )

        val report = ItemAnalysisAnalyzer.analyze(
            attempts = listOf(attempt1, attempt2, attempt3, attempt4, attempt5),
            allQuestions = listOf(sampleQuestion1, sampleQuestion2),
            importedQuestions = emptyList(),
            bookmarkedQuestionIds = setOf("q_easy"),
            modeFilter = AnalysisModeFilter.ALL_MODES,
            timeFilter = AnalysisTimeFilter.ALL_TIME,
            nowTimestamp = now
        )

        assertFalse(report.isEmpty)
        assertEquals(2, report.totalQuestionsAnalyzed)
        assertEquals(5, report.totalAttemptsConsidered)

        val analyzedEasy = report.analyzedItems.first { it.question.id == "q_easy" }
        assertEquals(3, analyzedEasy.timesSeen)
        assertEquals(3, analyzedEasy.correctCount)
        assertEquals(100, analyzedEasy.accuracyPercent)
        assertTrue(analyzedEasy.isBookmarked)
        // 100% correct across 3 times seen -> Too easy flag
        assertTrue(analyzedEasy.flags.contains(ItemAnalysisFlag.TOO_EASY))

        val analyzedHard = report.analyzedItems.first { it.question.id == "q_hard_distractor" }
        assertEquals(5, analyzedHard.timesSeen)
        assertEquals(1, analyzedHard.correctCount) // 1 out of 5 = 20%
        assertEquals(20, analyzedHard.accuracyPercent)

        // Accuracy is 20% (< 30%) -> Too hard flag
        assertTrue(analyzedHard.flags.contains(ItemAnalysisFlag.TOO_HARD))

        // Choice 0 was picked 3 times, while key Choice 1 was picked only 1 time -> Strong distractor flag!
        assertTrue(analyzedHard.flags.contains(ItemAnalysisFlag.STRONG_DISTRACTOR))

        // Seen 5 times, and Choice 3 was never picked (0 picks) -> Unused distractor flag!
        assertTrue(analyzedHard.flags.contains(ItemAnalysisFlag.UNUSED_DISTRACTOR))

        // Cognitive accuracy check
        val rememberRow = report.cognitiveAccuracies.firstOrNull { it.level == CognitiveLevel.REMEMBER }
        assertNotNull(rememberRow)
        assertEquals(100, rememberRow?.accuracyPercent)

        val analyzeRow = report.cognitiveAccuracies.firstOrNull { it.level == CognitiveLevel.ANALYZE }
        assertNotNull(analyzeRow)
        assertEquals(20, analyzeRow?.accuracyPercent)

        // Competency code check
        val geoComp = report.competencyAccuracies.firstOrNull { it.code == "GEO-01" }
        assertNotNull(geoComp)
        assertEquals(100, geoComp?.accuracyPercent)

        val econComp = report.competencyAccuracies.firstOrNull { it.code == "ECON-04" }
        assertNotNull(econComp)
        assertEquals(20, econComp?.accuracyPercent)

        // Mock exam trend check
        assertEquals(1, report.mockExamTrend.size)
        assertEquals(0, report.mockExamTrend.first().scorePercent)
    }

    @Test
    fun filtersByModeAndTimestampProperly() {
        val now = System.currentTimeMillis()

        val oldAttempt = ExamAttemptSummary(
            id = 10L,
            mode = AssessmentMode.PRACTICE_DRILL,
            title = "Old Drill",
            totalQuestions = 1,
            correctCount = 1,
            elapsedSeconds = 20,
            passed = true,
            domainBreakdowns = emptyList(),
            answerDetails = listOf(
                RecordedAnswerDetail("q_easy", selectedIndex = 0, correctIndex = 0)
            ),
            completedAt = now - TimeUnit.DAYS.toMillis(40) // 40 days ago
        )

        val recentMock = ExamAttemptSummary(
            id = 11L,
            mode = AssessmentMode.MOCK_EXAM,
            title = "Recent Mock",
            totalQuestions = 1,
            correctCount = 1,
            elapsedSeconds = 30,
            passed = true,
            domainBreakdowns = emptyList(),
            answerDetails = listOf(
                RecordedAnswerDetail("q_easy", selectedIndex = 0, correctIndex = 0)
            ),
            completedAt = now - TimeUnit.DAYS.toMillis(2) // 2 days ago
        )

        // 1. Last 7 days filter should exclude 40-day old attempt
        val report7Days = ItemAnalysisAnalyzer.analyze(
            attempts = listOf(oldAttempt, recentMock),
            allQuestions = listOf(sampleQuestion1),
            importedQuestions = emptyList(),
            bookmarkedQuestionIds = emptySet(),
            timeFilter = AnalysisTimeFilter.LAST_7_DAYS,
            nowTimestamp = now
        )
        assertEquals(1, report7Days.totalAttemptsConsidered)
        assertEquals(1, report7Days.analyzedItems.first().timesSeen)

        // 2. Mock only filter should exclude practice drill
        val reportMockOnly = ItemAnalysisAnalyzer.analyze(
            attempts = listOf(oldAttempt, recentMock),
            allQuestions = listOf(sampleQuestion1),
            importedQuestions = emptyList(),
            bookmarkedQuestionIds = emptySet(),
            modeFilter = AnalysisModeFilter.MOCK_ONLY,
            nowTimestamp = now
        )
        assertEquals(1, reportMockOnly.totalAttemptsConsidered)
    }

    @Test
    fun viewModelInitializesWithCorrectDefaults() {
        val vm = ItemAnalysisViewModel(repo)
        val initial = vm.uiState.value
        assertEquals(ItemAnalysisTab.ITEMS, initial.activeTab)
        assertEquals(AnalysisModeFilter.ALL_MODES, initial.modeFilter)
        assertEquals(AnalysisTimeFilter.ALL_TIME, initial.timeFilter)
    }

    @Test
    fun repositoryBookmarkToggleUpdatesStats() = runBlocking {
        repo.toggleQuestionBookmark("q_sample", "dom_geography")
        val stat = repo.observeQuestionStatsMap().first()
        assertTrue(stat["q_sample"]?.isBookmarked == true)
    }

    @Test
    fun ratingCheckEvaluates50PercentFloorAnd75PercentWeightedGeneralAverage() {
        val geQ = Question(
            id = "q_ge",
            domainId = "dom_ge_a",
            topicId = "top_ge_comm_lit",
            stem = "GE stem",
            choices = listOf("A", "B", "C", "D"),
            correctIndex = 0,
            rationale = "GE rationale",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE",
            cognitiveLevel = CognitiveLevel.UNTAGGED
        )
        val peQ = Question(
            id = "q_pe",
            domainId = "dom_pe_b",
            topicId = "top_pe_curriculum",
            stem = "PE stem",
            choices = listOf("A", "B", "C", "D"),
            correctIndex = 1,
            rationale = "PE rationale",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE",
            cognitiveLevel = CognitiveLevel.APPLY
        )
        val ssQ = Question(
            id = "q_ss",
            domainId = "dom_ss_e",
            topicId = "top_cul_concepts",
            stem = "SS stem",
            choices = listOf("A", "B", "C", "D"),
            correctIndex = 2,
            rationale = "SS rationale",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "SS",
            cognitiveLevel = CognitiveLevel.UNTAGGED
        )

        // GE: 2/5 = 40% (<50% floor!), PE: 9/10 = 90%, SS: 9/10 = 90%
        // Weighted general avg = 0.20*40 + 0.40*90 + 0.40*90 = 8 + 36 + 36 = 80% (>= 75%),
        // yet passesOfficialCriteria is FALSE because GE is below the 50% floor!
        val details = buildList {
            repeat(2) { add(RecordedAnswerDetail("q_ge", selectedIndex = 0, correctIndex = 0)) }
            repeat(3) { add(RecordedAnswerDetail("q_ge", selectedIndex = 1, correctIndex = 0)) }
            repeat(9) { add(RecordedAnswerDetail("q_pe", selectedIndex = 1, correctIndex = 1)) }
            add(RecordedAnswerDetail("q_pe", selectedIndex = 0, correctIndex = 1))
            repeat(9) { add(RecordedAnswerDetail("q_ss", selectedIndex = 2, correctIndex = 2)) }
            add(RecordedAnswerDetail("q_ss", selectedIndex = 0, correctIndex = 2))
        }
        val attempt = ExamAttemptSummary(
            id = 20L,
            mode = AssessmentMode.MOCK_EXAM,
            title = "Weighted Rating Mock",
            totalQuestions = details.size,
            correctCount = 20,
            elapsedSeconds = 300,
            passed = false,
            domainBreakdowns = emptyList(),
            answerDetails = details,
            completedAt = System.currentTimeMillis()
        )

        val report = ItemAnalysisAnalyzer.analyze(
            attempts = listOf(attempt),
            allQuestions = listOf(geQ, peQ, ssQ),
            importedQuestions = emptyList(),
            bookmarkedQuestionIds = emptySet()
        )

        assertEquals(80, report.ratingCheck.weightedGeneralAveragePercent)
        assertTrue(report.ratingCheck.allComponentsAttempted)
        assertTrue(report.ratingCheck.meets75GeneralAverage)
        assertTrue(report.ratingCheck.anyBelow50Floor)
        assertFalse(report.ratingCheck.passesOfficialCriteria)

        val geStatus = report.ratingCheck.componentStatuses.first { it.component == BleptComponent.GENERAL_EDUCATION }
        assertEquals(40, geStatus.accuracyPercent)
        assertTrue(geStatus.isBelow50Floor)

        // UNTAGGED cognitive levels are excluded; only APPLY is reported
        assertEquals(1, report.cognitiveAccuracies.size)
        assertEquals(CognitiveLevel.APPLY, report.cognitiveAccuracies.single().level)

        // Domain & component accuracies are sorted weakest first
        assertEquals(BleptComponent.GENERAL_EDUCATION.title, report.componentAccuracies.first().title)
        assertEquals("GE-A: Intellectual Competencies", report.domainAccuracies.first().title)
    }

    @Test
    fun shuffledAttemptMapsDisplaySelectionBackToOriginalIndexInItemAnalysis() = runBlocking {
        val vm = AssessmentViewModel(repo, random = Random(7))
        val collector = launch(Dispatchers.Main.immediate) { vm.sessionState.collect {} }

        vm.startPracticeDrill(domainId = "dom_ss_b", itemCount = 5)
        val session = withTimeout(5000) {
            while (!vm.sessionState.value.isActive || vm.sessionState.value.questions.isEmpty()) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
            vm.sessionState.value
        }

        // Force-select shuffled display index 0 for every question, then record its ORIGINAL choice index
        val expectedOriginalPicks = mutableMapOf<String, Int>()
        session.questions.forEachIndexed { qIdx, q ->
            val displayOrder = session.displayOrderFor(q)
            val originalAtDisplay0 = displayOrder[0]
            expectedOriginalPicks[q.id] = originalAtDisplay0
            vm.goToQuestion(qIdx)
            vm.selectAnswer(q.id, displayChoiceIndex = 0)
        }

        vm.submitAssessment()
        val completed = withTimeout(5000) {
            while (vm.sessionState.value.completedAttemptId == null) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
            vm.sessionState.value
        }
        assertNotNull(completed.completedAttemptId)

        val savedAttempts = repo.observeExamAttempts().first()
        val report = ItemAnalysisAnalyzer.analyze(
            attempts = savedAttempts,
            allQuestions = repo.allQuestions,
            importedQuestions = emptyList(),
            bookmarkedQuestionIds = emptySet()
        )

        expectedOriginalPicks.forEach { (qId, originalIdx) ->
            val analyzed = report.analyzedItems.first { it.question.id == qId }
            assertEquals(1, analyzed.choicePickCounts[originalIdx])
            assertEquals(1, analyzed.choicePickCounts.sum())
        }

        collector.cancel()
    }
}
