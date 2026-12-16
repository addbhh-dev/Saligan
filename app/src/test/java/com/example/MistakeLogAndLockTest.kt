package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.OfflinePageStorage
import com.example.data.local.QuestionAttemptLogEntity
import com.example.data.local.SaliganDatabase
import com.example.data.repository.DomainScoreBreakdown
import com.example.data.repository.ExamAttemptSummary
import com.example.data.repository.RecordedAnswerDetail
import com.example.data.repository.SaliganRepository
import com.example.domain.model.AssessmentMode
import com.example.domain.model.BleptComponent
import com.example.domain.model.MistakeReason
import com.example.ui.screens.AssessmentResultScreen
import com.example.ui.screens.AssessmentSessionScreen
import com.example.ui.screens.MistakeLogScreen
import com.example.ui.theme.SaliganTheme
import com.example.ui.theme.ThemePreference
import com.example.ui.viewmodel.ActiveSessionUiState
import com.example.ui.viewmodel.AssessmentViewModel
import com.example.ui.viewmodel.MistakeLogUiState
import com.example.ui.viewmodel.MistakeLogViewModel
import com.example.ui.viewmodel.MistakeReasonFilter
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MistakeLogAndLockTest {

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

    private suspend fun awaitSession(
        vm: AssessmentViewModel,
        predicate: (ActiveSessionUiState) -> Boolean
    ): ActiveSessionUiState = withTimeout(5_000) {
        while (!predicate(vm.sessionState.value)) {
            shadowOf(Looper.getMainLooper()).idle()
            delay(15)
        }
        vm.sessionState.value
    }

    private suspend fun awaitMistakeState(
        vm: MistakeLogViewModel,
        predicate: (MistakeLogUiState) -> Boolean
    ): MistakeLogUiState = withTimeout(5_000) {
        while (!predicate(vm.uiState.value)) {
            shadowOf(Looper.getMainLooper()).idle()
            delay(15)
        }
        vm.uiState.value
    }

    @Test
    fun migration9To10CreatesQuestionAttemptLogsAndPreservesExistingData() = runBlocking {
        val dbName = "saligan_v9_to_v10_test.db"
        val dbFile = context.getDatabasePath(dbName)
        if (dbFile.exists()) dbFile.delete()

        val v9Config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(9) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `topic_progress` (
                            `topicId` TEXT NOT NULL,
                            `isReviewed` INTEGER NOT NULL,
                            `isBookmarked` INTEGER NOT NULL,
                            `personalNote` TEXT NOT NULL,
                            `lastReviewedAt` INTEGER NOT NULL,
                            PRIMARY KEY(`topicId`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `question_stats` (
                            `questionId` TEXT NOT NULL,
                            `domainId` TEXT NOT NULL,
                            `attempts` INTEGER NOT NULL,
                            `correctCount` INTEGER NOT NULL,
                            `isBookmarked` INTEGER NOT NULL,
                            `lastAnsweredCorrect` INTEGER,
                            `lastAttemptedAt` INTEGER NOT NULL,
                            `topicId` TEXT NOT NULL DEFAULT '',
                            PRIMARY KEY(`questionId`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `source_bookmarks` (
                            `sourceId` TEXT NOT NULL,
                            `savedAt` INTEGER NOT NULL,
                            PRIMARY KEY(`sourceId`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `exam_attempts` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `mode` TEXT NOT NULL,
                            `title` TEXT NOT NULL,
                            `totalQuestions` INTEGER NOT NULL,
                            `correctCount` INTEGER NOT NULL,
                            `elapsedSeconds` INTEGER NOT NULL,
                            `passed` INTEGER NOT NULL,
                            `domainBreakdownSerialized` TEXT NOT NULL,
                            `answerDetailsSerialized` TEXT NOT NULL,
                            `completedAt` INTEGER NOT NULL,
                            `topicId` TEXT NOT NULL DEFAULT '',
                            `topicIdsSerialized` TEXT NOT NULL DEFAULT ''
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `app_settings` (
                            `id` INTEGER NOT NULL,
                            `themePreference` TEXT NOT NULL,
                            `textSizePreference` TEXT NOT NULL,
                            `expandedSettingsSections` TEXT NOT NULL,
                            `lastOpenedAt` INTEGER NOT NULL,
                            `lastActivityType` TEXT NOT NULL,
                            `lastActivityId` TEXT NOT NULL,
                            `lastActivityTitle` TEXT NOT NULL,
                            `lastActivitySubtitle` TEXT NOT NULL,
                            `lastAttemptId` INTEGER NOT NULL,
                            `reminderEnabled` INTEGER NOT NULL,
                            `reminderAwayDays` INTEGER NOT NULL,
                            `reminderHour` INTEGER NOT NULL,
                            `reminderMinute` INTEGER NOT NULL,
                            `reminderFrequency` TEXT NOT NULL,
                            `lastNotifiedAt` INTEGER NOT NULL,
                            `practiceSelectedAreas` TEXT NOT NULL,
                            `quizSelectedAreas` TEXT NOT NULL,
                            `mockSelectedAreas` TEXT NOT NULL,
                            PRIMARY KEY(`id`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `linked_apps` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `title` TEXT NOT NULL,
                            `url` TEXT NOT NULL,
                            `openIn` TEXT NOT NULL,
                            `sortOrder` INTEGER NOT NULL,
                            `archiveFileName` TEXT,
                            `archiveSavedAt` INTEGER,
                            `createdAt` INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `saved_pdfs` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `linkedAppId` INTEGER,
                            `title` TEXT NOT NULL,
                            `sourceUrl` TEXT NOT NULL,
                            `fileName` TEXT NOT NULL,
                            `pageCount` INTEGER NOT NULL,
                            `savedAt` INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `imported_sources` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `title` TEXT NOT NULL,
                            `fileName` TEXT NOT NULL,
                            `sourceType` TEXT NOT NULL,
                            `mimeType` TEXT NOT NULL,
                            `fileSizeBytes` INTEGER NOT NULL,
                            `extractedText` TEXT NOT NULL,
                            `pageCount` INTEGER NOT NULL,
                            `importedAt` INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `imported_lessons` (
                            `id` TEXT NOT NULL,
                            `domainId` TEXT NOT NULL,
                            `componentName` TEXT NOT NULL,
                            `subjectName` TEXT NOT NULL,
                            `tosTopic` TEXT NOT NULL,
                            `code` TEXT NOT NULL,
                            `title` TEXT NOT NULL,
                            `summary` TEXT NOT NULL,
                            `overview` TEXT NOT NULL,
                            `sectionsJson` TEXT NOT NULL,
                            `keyTermsJson` TEXT NOT NULL,
                            `boardTipsJson` TEXT NOT NULL,
                            `estimatedMinutes` INTEGER NOT NULL,
                            `importedAt` INTEGER NOT NULL,
                            `richContentJson` TEXT NOT NULL DEFAULT '',
                            `topicId` TEXT NOT NULL DEFAULT '',
                            PRIMARY KEY(`id`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `imported_questions` (
                            `id` TEXT NOT NULL,
                            `domainId` TEXT NOT NULL,
                            `topicId` TEXT NOT NULL,
                            `componentName` TEXT NOT NULL,
                            `subjectName` TEXT NOT NULL,
                            `tosTopic` TEXT NOT NULL,
                            `stem` TEXT NOT NULL,
                            `choicesJson` TEXT NOT NULL,
                            `correctIndex` INTEGER NOT NULL,
                            `rationale` TEXT NOT NULL,
                            `difficulty` TEXT NOT NULL,
                            `referenceHint` TEXT NOT NULL,
                            `importedAt` INTEGER NOT NULL,
                            `competencyCode` TEXT NOT NULL DEFAULT '',
                            `cognitiveLevel` TEXT NOT NULL DEFAULT 'UNTAGGED',
                            `reviewStatus` TEXT NOT NULL DEFAULT 'APPROVED',
                            PRIMARY KEY(`id`)
                        )
                        """.trimIndent()
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()

        val helper = FrameworkSQLiteOpenHelperFactory().create(v9Config)
        val writable = helper.writableDatabase
        writable.execSQL("INSERT INTO `topic_progress` VALUES ('top_fnd_nature', 1, 0, 'Keep studying', 1700000000000)")
        writable.close()
        helper.close()

        val migratedDb = Room.databaseBuilder(context, SaliganDatabase::class.java, dbName)
            .addMigrations(
                SaliganDatabase.MIGRATION_9_10,
                SaliganDatabase.MIGRATION_10_11
            )
            .allowMainThreadQueries()
            .build()

        try {
            assertEquals(11, migratedDb.openHelper.readableDatabase.version)
            val dao = migratedDb.saliganDao()
            assertEquals("Keep studying", dao.getTopicProgressOnce("top_fnd_nature")?.personalNote)

            val insertedId = dao.insertQuestionAttemptLog(
                QuestionAttemptLogEntity(
                    questionId = "q_sample",
                    topicId = "top_fnd_nature",
                    domainId = "dom_foundations",
                    component = BleptComponent.SOCIAL_STUDIES.name,
                    subject = "Foundations & Teaching",
                    mode = AssessmentMode.PRACTICE_DRILL.name,
                    selectedIndex = 1,
                    selectedAnswer = "Sample answer",
                    correctIndex = 0,
                    isCorrect = false,
                    timeSpentSeconds = 12,
                    answeredAt = 1700000001000L,
                    mistakeReason = MistakeReason.MISREAD.name,
                    rememberRule = "Read qualifiers carefully"
                )
            )
            assertTrue(insertedId > 0L)
            val logs = dao.getAllQuestionAttemptLogsOnce()
            assertEquals(1, logs.size)
            assertEquals(MistakeReason.MISREAD.name, logs.single().mistakeReason)
        } finally {
            migratedDb.close()
            File(dbFile.absolutePath).delete()
        }
    }

    @Test
    fun practiceDrillEvaluatesAndLocksOnSelectBeforeShowingRationale() = runBlocking {
        val vm = AssessmentViewModel(repo, random = Random(11))
        val collector = launch(Dispatchers.Main.immediate) { vm.sessionState.collect {} }

        vm.startPracticeDrill(domainId = "dom_foundations", itemCount = 2)
        val started = awaitSession(vm) { it.isActive && it.questions.size == 2 }
        val q = started.questions.first()
        val displayOrder = started.displayOrderFor(q)
        val firstPickOriginal = displayOrder[0]

        // 1. Selecting an answer in Practice Drill immediately evaluates/locks it, logs it, and keeps rationale hidden
        vm.selectAnswer(q.id, displayChoiceIndex = 0)
        val afterSelect = awaitSession(vm) {
            it.selectedAnswers[q.id] == firstPickOriginal && it.isQuestionLocked(q.id)
        }
        assertFalse(q.id in afterSelect.revealedQuestionIds)
        assertTrue((afterSelect.questionTimeSpentSeconds[q.id] ?: 0) >= 1)

        // 2. Attempting to select another choice after lock is ignored
        vm.selectAnswer(q.id, displayChoiceIndex = 1)
        shadowOf(Looper.getMainLooper()).idle()
        delay(50)
        assertEquals(firstPickOriginal, vm.sessionState.value.selectedAnswers[q.id])

        // Verify immediate log exists in Room with all required metadata
        withTimeout(5_000) {
            while (db.saliganDao().getAllQuestionAttemptLogsOnce().isEmpty()) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
        }
        val logged = db.saliganDao().getAllQuestionAttemptLogsOnce().single()
        assertEquals(q.id, logged.questionId)
        assertEquals(q.topicId, logged.topicId)
        assertEquals(BleptComponent.SOCIAL_STUDIES.name, logged.component)
        assertEquals(
            SaliganContentCatalog.findDomain(
                SaliganContentCatalog.resolveDomainId(q.domainId, q.topicId)
            )!!.shortTitle,
            logged.subject
        )
        assertEquals(AssessmentMode.PRACTICE_DRILL.name, logged.mode)
        assertEquals(firstPickOriginal, logged.selectedIndex)
        assertEquals(q.choices[firstPickOriginal], logged.selectedAnswer)
        assertEquals(firstPickOriginal == q.correctIndex, logged.isCorrect)
        assertTrue(logged.timeSpentSeconds >= 1)
        assertTrue(logged.answeredAt > 0L)

        // 3. Tapping View Rationale reveals rationale without duplicating logs
        vm.viewRationale(q.id)
        val afterReveal = awaitSession(vm) { q.id in it.revealedQuestionIds }
        assertTrue(afterReveal.isQuestionLocked(q.id))

        // Submitting attaches examAttemptId without duplicating the already-locked log
        vm.submitAssessment()
        val completed = awaitSession(vm) { it.completedAttemptId != null }
        val allLogsAfterSubmit = db.saliganDao().getAllQuestionAttemptLogsOnce()
        assertEquals(1, allLogsAfterSubmit.size)
        assertEquals(completed.completedAttemptId, allLogsAfterSubmit.single().examAttemptId)

        collector.cancel()
    }

    @Test
    fun quizLogsEveryAnsweredQuestionAndReflectionPersistsThroughBackup() = runBlocking {
        val vm = AssessmentViewModel(repo, random = Random(5))
        val collector = launch(Dispatchers.Main.immediate) { vm.sessionState.collect {} }

        val genEdArea = SaliganContentCatalog.subjectAreasForComponent(BleptComponent.GENERAL_EDUCATION).first()
        vm.startFocusedQuiz(selectedAreaIds = setOf(genEdArea.id), itemCount = 3)
        val quiz = awaitSession(vm) { it.isActive && it.questions.size == 3 }
        val q0 = quiz.questions[0]
        val q1 = quiz.questions[1]
        // Leave q2 unanswered to verify only answered questions are logged
        val q0WrongDisplay = quiz.displayOrderFor(q0).indexOfFirst { it != q0.correctIndex }
        val q1CorrectDisplay = quiz.displayOrderFor(q1).indexOf(q1.correctIndex)

        vm.selectAnswer(q0.id, q0WrongDisplay)
        vm.goToQuestion(1)
        vm.selectAnswer(q1.id, q1CorrectDisplay)
        vm.submitAssessment()

        val completed = awaitSession(vm) { it.completedAttemptId != null }
        val attemptId = completed.completedAttemptId!!

        val logsForAttempt = repo.observeQuestionAttemptLogsByExamId(attemptId).first()
        assertEquals(2, logsForAttempt.size)

        val wrongLog = logsForAttempt.first { it.questionId == q0.id }
        val rightLog = logsForAttempt.first { it.questionId == q1.id }
        assertFalse(wrongLog.isCorrect)
        assertTrue(rightLog.isCorrect)
        assertEquals(AssessmentMode.TOPIC_QUIZ.name, wrongLog.mode)
        assertEquals(BleptComponent.GENERAL_EDUCATION.name, wrongLog.component)
        assertEquals(genEdArea.title, wrongLog.subject)
        assertEquals(q0.topicId, wrongLog.topicId)

        // Save mistake reflection on wrong answer
        vm.saveMistakeReflection(
            examAttemptId = attemptId,
            questionId = q0.id,
            logId = wrongLog.id,
            reason = MistakeReason.CONCEPT_GAP,
            rememberRule = "Always check the constitutional provision first"
        )
        withTimeout(5_000) {
            while (db.saliganDao().getQuestionAttemptLogForExamAndQuestionOnce(attemptId, q0.id)?.mistakeReason != MistakeReason.CONCEPT_GAP.name) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
        }

        // Export and restore into a fresh database
        val backupJson = repo.exportAllDataJson()
        val freshDb = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val freshRepo = SaliganRepository(freshDb.saliganDao(), OfflinePageStorage(context))
            val importedCount = freshRepo.importAllDataJson(backupJson)
            assertTrue(importedCount > 0)

            val restoredMistakes = freshRepo.observeMistakeAttemptLogs().first()
            assertEquals(1, restoredMistakes.size)
            val restoredWrong = restoredMistakes.single()
            assertEquals(q0.id, restoredWrong.questionId)
            assertEquals(MistakeReason.CONCEPT_GAP.name, restoredWrong.mistakeReason)
            assertEquals("Always check the constitutional provision first", restoredWrong.rememberRule)
        } finally {
            freshDb.close()
        }

        collector.cancel()
    }

    @Test
    fun mistakeLogViewModelFiltersByComponentSubjectAndReason() = runBlocking {
        val genEdQ = SaliganContentCatalog.allQuestions.first {
            SaliganContentCatalog.findDomain(it.domainId)?.component == BleptComponent.GENERAL_EDUCATION
        }
        val profEdQ = SaliganContentCatalog.allQuestions.first {
            SaliganContentCatalog.findDomain(it.domainId)?.component == BleptComponent.PROFESSIONAL_EDUCATION
        }
        val specQ = SaliganContentCatalog.allQuestions.first {
            SaliganContentCatalog.findDomain(it.domainId)?.component == BleptComponent.SOCIAL_STUDIES
        }

        val genWrongIdx = (0 until genEdQ.choices.size).first { it != genEdQ.correctIndex }
        val profWrongIdx = (0 until profEdQ.choices.size).first { it != profEdQ.correctIndex }
        val specWrongIdx = (0 until specQ.choices.size).first { it != specQ.correctIndex }

        val id1 = repo.logQuestionAttempt(genEdQ, AssessmentMode.PRACTICE_DRILL, genWrongIdx, 9)
        val id2 = repo.logQuestionAttempt(profEdQ, AssessmentMode.TOPIC_QUIZ, profWrongIdx, 14)
        val id3 = repo.logQuestionAttempt(specQ, AssessmentMode.MOCK_EXAM, specWrongIdx, 22)
        // Correct attempt should NOT appear in Mistake Log
        repo.logQuestionAttempt(specQ, AssessmentMode.PRACTICE_DRILL, specQ.correctIndex, 5)

        repo.saveMistakeReflection(id1, MistakeReason.MISREAD, "Watch out for NOT/EXCEPT")
        repo.saveMistakeReflection(id2, MistakeReason.CARELESS, "Double-check choice letters")
        // Leave id3 unassigned

        val mistakeVm = MistakeLogViewModel(repo)
        val collector = launch(Dispatchers.Main.immediate) { mistakeVm.uiState.collect {} }

        val allState = awaitMistakeState(mistakeVm) { it.allMistakeCount == 3 && it.items.size == 3 }
        assertEquals(3, allState.items.size)
        assertEquals(1, allState.reasonCounts[MistakeReason.MISREAD])
        assertEquals(1, allState.reasonCounts[MistakeReason.CARELESS])
        assertEquals(1, allState.unassignedCount)

        // Filter by Component
        mistakeVm.setComponentFilter(BleptComponent.GENERAL_EDUCATION)
        val genState = awaitMistakeState(mistakeVm) {
            it.selectedComponent == BleptComponent.GENERAL_EDUCATION && it.items.size == 1
        }
        assertEquals(genEdQ.id, genState.items.single().log.questionId)

        // Filter by Subject
        val genSubject = SaliganContentCatalog.findDomain(genEdQ.domainId)!!.shortTitle
        mistakeVm.setSubjectFilter(genSubject)
        val subjState = awaitMistakeState(mistakeVm) { it.selectedSubject == genSubject }
        assertEquals(1, subjState.items.size)

        // Switching Component resets incompatible Subject automatically
        mistakeVm.setComponentFilter(BleptComponent.PROFESSIONAL_EDUCATION)
        val profState = awaitMistakeState(mistakeVm) {
            it.selectedComponent == BleptComponent.PROFESSIONAL_EDUCATION && it.selectedSubject == null
        }
        assertEquals(1, profState.items.size)
        assertEquals(profEdQ.id, profState.items.single().log.questionId)

        // Filter by Reason across all components
        mistakeVm.clearFilters()
        mistakeVm.setReasonFilter(MistakeReasonFilter.UNASSIGNED)
        val unassignedState = awaitMistakeState(mistakeVm) {
            it.selectedReasonFilter == MistakeReasonFilter.UNASSIGNED && it.items.size == 1
        }
        assertEquals(specQ.id, unassignedState.items.single().log.questionId)

        mistakeVm.setReasonFilter(MistakeReasonFilter.MISREAD)
        val misreadState = awaitMistakeState(mistakeVm) {
            it.selectedReasonFilter == MistakeReasonFilter.MISREAD && it.items.size == 1
        }
        assertEquals(id1, misreadState.items.single().log.id)

        collector.cancel()
    }

    @Test
    fun sessionScreenLocksBeforeRationaleAndHidesMistakeReflection() {
        val qWrong = SaliganContentCatalog.allQuestions.first()
        var selectedAnswers = emptyMap<String, Int>()

        composeRule.setContent {
            SaliganTheme(themePreference = ThemePreference.LIGHT) {
                var state by remember {
                    mutableStateOf(
                        ActiveSessionUiState(
                            isActive = true,
                            mode = AssessmentMode.PRACTICE_DRILL,
                            title = "Lock Flow Test",
                            questions = listOf(qWrong),
                            shuffledChoiceIndicesByQuestionId = mapOf(
                                qWrong.id to qWrong.choices.indices.toList()
                            )
                        )
                    )
                }
                AssessmentSessionScreen(
                    state = state,
                    onSelectAnswer = { qId, idx ->
                        if (qId !in state.lockedQuestionIds) {
                            selectedAnswers = state.selectedAnswers + (qId to idx)
                            state = state.copy(
                                selectedAnswers = selectedAnswers,
                                lockedQuestionIds = state.lockedQuestionIds + qId
                            )
                        }
                    },
                    onLockAnswer = { qId ->
                        state = state.copy(
                            lockedQuestionIds = state.lockedQuestionIds + qId,
                            revealedQuestionIds = state.revealedQuestionIds + qId
                        )
                    },
                    onViewRationale = { qId ->
                        val nextRevealed = if (qId in state.revealedQuestionIds) {
                            state.revealedQuestionIds - qId
                        } else {
                            state.revealedQuestionIds + qId
                        }
                        state = state.copy(
                            lockedQuestionIds = state.lockedQuestionIds + qId,
                            revealedQuestionIds = nextRevealed
                        )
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

        // Before selecting an answer: no feedback banner, no View Rationale/Finish buttons, no rationale card
        composeRule.onNodeWithTag("session_answer_feedback").assertDoesNotExist()
        composeRule.onNodeWithTag("session_view_rationale_button").assertDoesNotExist()
        composeRule.onNodeWithTag("session_finish_button").assertDoesNotExist()
        composeRule.onNodeWithTag("session_rationale_card").assertDoesNotExist()
        composeRule.onNodeWithText("Why did you miss this?").assertDoesNotExist()

        // Pick a wrong choice -> shows Wrong feedback banner AND View Rationale + Finish buttons, while keeping rationale card hidden
        val wrongIdx = (0 until qWrong.choices.size).first { it != qWrong.correctIndex }
        val otherIdx = (0 until qWrong.choices.size).first { it != wrongIdx }
        composeRule.onNodeWithTag("session_choice_$wrongIdx").performScrollTo().performClick()
        assertEquals(wrongIdx, selectedAnswers[qWrong.id])
        composeRule.onNodeWithTag("session_answer_feedback").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Wrong Answer").assertIsDisplayed()
        composeRule.onNodeWithTag("session_view_rationale_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("session_finish_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("session_rationale_card").assertDoesNotExist()

        // Attempting to change choice after evaluation is ignored
        composeRule.onNodeWithTag("session_choice_$otherIdx").performScrollTo().performClick()
        assertEquals(wrongIdx, selectedAnswers[qWrong.id])

        // Tap View Rationale -> per-choice analysis appears for all choices
        composeRule.onNodeWithTag("session_view_rationale_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("session_rationale_card").performScrollTo().assertIsDisplayed()
        qWrong.choices.indices.forEach { idx ->
            composeRule.onNodeWithTag("session_choice_rationale_$idx").performScrollTo().assertIsDisplayed()
        }
        composeRule.onNodeWithText("Why did you miss this?").assertDoesNotExist()
        composeRule.onNodeWithText("Rule I'll remember (optional)").assertDoesNotExist()
    }

    @Test
    fun reviewScreenPromptsReasonAndRememberRuleOnlyForWrongAnswers() {
        val questions = SaliganContentCatalog.allQuestions.take(2)
        val qWrong = questions[0]
        val qRight = questions[1]
        val wrongIdx = (0 until qWrong.choices.size).first { it != qWrong.correctIndex }

        val attempt = ExamAttemptSummary(
            id = 42L,
            mode = AssessmentMode.TOPIC_QUIZ,
            title = "Quiz Review",
            totalQuestions = 2,
            correctCount = 1,
            elapsedSeconds = 30,
            passed = false,
            domainBreakdowns = listOf(DomainScoreBreakdown(qWrong.domainId, 1, 2)),
            answerDetails = listOf(
                RecordedAnswerDetail(
                    questionId = qWrong.id,
                    selectedIndex = wrongIdx,
                    correctIndex = qWrong.correctIndex,
                    topicId = qWrong.topicId
                ),
                RecordedAnswerDetail(
                    questionId = qRight.id,
                    selectedIndex = qRight.correctIndex,
                    correctIndex = qRight.correctIndex,
                    topicId = qRight.topicId
                )
            ),
            completedAt = 1700000000000L
        )
        var capturedReason: MistakeReason? = null
        var capturedRule = ""

        composeRule.setContent {
            SaliganTheme(themePreference = ThemePreference.LIGHT) {
                AssessmentResultScreen(
                    attempt = attempt,
                    questionStats = emptyMap(),
                    onToggleBookmark = { _, _ -> },
                    onBack = {},
                    attemptLogs = listOf(
                        QuestionAttemptLogEntity(
                            id = 9L,
                            examAttemptId = 42L,
                            questionId = qWrong.id,
                            topicId = qWrong.topicId,
                            domainId = qWrong.domainId,
                            component = BleptComponent.SOCIAL_STUDIES.name,
                            subject = "Foundations & Teaching",
                            mode = AssessmentMode.TOPIC_QUIZ.name,
                            selectedIndex = wrongIdx,
                            selectedAnswer = qWrong.choices[wrongIdx],
                            correctIndex = qWrong.correctIndex,
                            isCorrect = false,
                            timeSpentSeconds = 12
                        )
                    ),
                    onSaveMistakeReflection = { _, _, _, reason, rule ->
                        capturedReason = reason
                        capturedRule = rule
                    }
                )
            }
        }

        composeRule.onNodeWithTag("result_lazy_column")
            .performScrollToNode(hasTestTag("mistake_reflection_box_${qWrong.id}"))
        composeRule.onNodeWithTag("mistake_reflection_box_${qWrong.id}")
            .assertIsDisplayed()
        composeRule.onNodeWithTag("result_lazy_column")
            .performScrollToNode(hasTestTag("mistake_reason_misread_${qWrong.id}"))
        composeRule.onNodeWithTag("mistake_reason_misread_${qWrong.id}")
            .performClick()
        assertEquals(MistakeReason.MISREAD, capturedReason)
        assertEquals("", capturedRule)

        composeRule.onNodeWithTag("result_lazy_column")
            .performScrollToNode(hasText(qRight.stem))
        composeRule.onNodeWithTag("mistake_reflection_box_${qRight.id}")
            .assertDoesNotExist()
    }

    @Test
    fun mistakeLogScreenDisplaysEntriesAndFilterChips() {
        val qWrong = SaliganContentCatalog.allQuestions.first()
        val wrongIdx = (0 until qWrong.choices.size).first { it != qWrong.correctIndex }

        composeRule.setContent {
            SaliganTheme(themePreference = ThemePreference.LIGHT) {
                MistakeLogScreen(
                    state = MistakeLogUiState(
                        allMistakeCount = 1,
                        items = listOf(
                            com.example.ui.viewmodel.MistakeLogItem(
                                log = QuestionAttemptLogEntity(
                                    id = 9L,
                                    examAttemptId = 42L,
                                    questionId = qWrong.id,
                                    topicId = qWrong.topicId,
                                    domainId = qWrong.domainId,
                                    component = BleptComponent.SOCIAL_STUDIES.name,
                                    subject = "Foundations & Teaching",
                                    mode = AssessmentMode.TOPIC_QUIZ.name,
                                    selectedIndex = wrongIdx,
                                    selectedAnswer = qWrong.choices[wrongIdx],
                                    correctIndex = qWrong.correctIndex,
                                    isCorrect = false,
                                    timeSpentSeconds = 12,
                                    mistakeReason = MistakeReason.MISREAD.name,
                                    rememberRule = "Read every word carefully"
                                ),
                                component = BleptComponent.SOCIAL_STUDIES,
                                subject = "Foundations & Teaching",
                                topicTitle = "Nature & Scope",
                                stem = qWrong.stem,
                                selectedAnswerDisplay = "A. ${qWrong.choices[wrongIdx]}",
                                correctAnswerDisplay = "B. ${qWrong.choices[qWrong.correctIndex]}",
                                rationale = qWrong.rationale,
                                modeTitle = "Focused Quiz",
                                reason = MistakeReason.MISREAD
                            )
                        ),
                        selectedComponent = null,
                        selectedSubject = null,
                        availableSubjects = listOf("Foundations & Teaching"),
                        selectedReasonFilter = MistakeReasonFilter.ALL,
                        reasonCounts = mapOf(MistakeReason.MISREAD to 1)
                    ),
                    onBack = {},
                    onSelectComponent = {},
                    onSelectSubject = {},
                    onSelectReasonFilter = {},
                    onClearFilters = {},
                    onSaveMistakeReflection = { _, _, _ -> },
                    onOpenTopic = {}
                )
            }
        }

        composeRule.onNodeWithTag("mistake_filter_component_all").assertIsDisplayed()
        composeRule.onNodeWithTag("mistake_filter_subject_Foundations & Teaching").assertIsDisplayed()
        composeRule.onNodeWithTag("mistake_filter_reason_misread").assertIsDisplayed()
        composeRule.onNodeWithTag("mistake_log_lazy_column")
            .performScrollToNode(hasTestTag("mistake_log_item_9"))
        composeRule.onNodeWithTag("mistake_log_item_9").assertIsDisplayed()
        composeRule.onNodeWithTag("mistake_log_lazy_column")
            .performScrollToNode(hasText("Read every word carefully"))
        composeRule.onNodeWithText("Read every word carefully").assertIsDisplayed()
    }
}
