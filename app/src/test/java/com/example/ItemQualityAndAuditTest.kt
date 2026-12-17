package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedQuestionEntity
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.DomainScoreBreakdown
import com.example.data.repository.ExamAttemptSummary
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.BankAuditAnalyzer
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.ItemQualityChecker
import com.example.domain.importer.ParsedImportedQuestion
import com.example.domain.importer.QualityWarningCategory
import com.example.domain.model.AssessmentMode
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.ui.viewmodel.ActiveSessionUiState
import com.example.ui.viewmodel.AssessmentViewModel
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ItemQualityAndAuditTest {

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
    ): ActiveSessionUiState = withTimeout(5000) {
        while (!predicate(vm.sessionState.value)) {
            shadowOf(Looper.getMainLooper()).idle()
            delay(15)
        }
        vm.sessionState.value
    }

    @Test
    fun migration5To6PreservesExistingQuestionsAndProgressWithSafeDefaults() = runBlocking {
        val dbName = "migration_5_to_6_test_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)
        if (dbFile.exists()) dbFile.delete()

        val v5Helper = object : SQLiteOpenHelper(context, dbName, null, 5) {
            override fun onCreate(sqlite: SQLiteDatabase) {
                sqlite.execSQL(
                    "CREATE TABLE IF NOT EXISTS `topic_progress` (`topicId` TEXT NOT NULL, `isReviewed` INTEGER NOT NULL, `isBookmarked` INTEGER NOT NULL, `personalNote` TEXT NOT NULL, `lastReviewedAt` INTEGER NOT NULL, PRIMARY KEY(`topicId`))"
                )
                sqlite.execSQL(
                    "CREATE TABLE IF NOT EXISTS `question_stats` (`questionId` TEXT NOT NULL, `domainId` TEXT NOT NULL, `attempts` INTEGER NOT NULL, `correctCount` INTEGER NOT NULL, `isBookmarked` INTEGER NOT NULL, `lastAnsweredCorrect` INTEGER, `lastAttemptedAt` INTEGER NOT NULL, PRIMARY KEY(`questionId`))"
                )
                sqlite.execSQL(
                    "CREATE TABLE IF NOT EXISTS `source_bookmarks` (`sourceId` TEXT NOT NULL, `savedAt` INTEGER NOT NULL, PRIMARY KEY(`sourceId`))"
                )
                sqlite.execSQL(
                    "CREATE TABLE IF NOT EXISTS `exam_attempts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `mode` TEXT NOT NULL, `title` TEXT NOT NULL, `totalQuestions` INTEGER NOT NULL, `correctCount` INTEGER NOT NULL, `elapsedSeconds` INTEGER NOT NULL, `passed` INTEGER NOT NULL, `domainBreakdownSerialized` TEXT NOT NULL, `answerDetailsSerialized` TEXT NOT NULL, `completedAt` INTEGER NOT NULL)"
                )
                sqlite.execSQL(
                    "CREATE TABLE IF NOT EXISTS `app_settings` (`id` INTEGER NOT NULL, `themePreference` TEXT NOT NULL, `expandedSettingsSections` TEXT NOT NULL, `lastOpenedAt` INTEGER NOT NULL, `lastActivityType` TEXT NOT NULL, `lastActivityId` TEXT NOT NULL, `lastActivityTitle` TEXT NOT NULL, `lastActivitySubtitle` TEXT NOT NULL, `lastAttemptId` INTEGER NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderAwayDays` INTEGER NOT NULL, `reminderHour` INTEGER NOT NULL, `reminderMinute` INTEGER NOT NULL, `reminderFrequency` TEXT NOT NULL, `lastNotifiedAt` INTEGER NOT NULL, `practiceSelectedAreas` TEXT NOT NULL, `quizSelectedAreas` TEXT NOT NULL, `mockSelectedAreas` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
                sqlite.execSQL(
                    "CREATE TABLE IF NOT EXISTS `linked_apps` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `url` TEXT NOT NULL, `openIn` TEXT NOT NULL, `sortOrder` INTEGER NOT NULL, `archiveFileName` TEXT, `archiveSavedAt` INTEGER, `createdAt` INTEGER NOT NULL)"
                )
                sqlite.execSQL(
                    "CREATE TABLE IF NOT EXISTS `saved_pdfs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `linkedAppId` INTEGER, `title` TEXT NOT NULL, `sourceUrl` TEXT NOT NULL, `fileName` TEXT NOT NULL, `pageCount` INTEGER NOT NULL, `savedAt` INTEGER NOT NULL)"
                )
                sqlite.execSQL(
                    "CREATE TABLE IF NOT EXISTS `imported_sources` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `fileName` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `mimeType` TEXT NOT NULL, `fileSizeBytes` INTEGER NOT NULL, `extractedText` TEXT NOT NULL, `pageCount` INTEGER NOT NULL, `importedAt` INTEGER NOT NULL)"
                )
                sqlite.execSQL(
                    "CREATE TABLE IF NOT EXISTS `imported_lessons` (`id` TEXT NOT NULL, `domainId` TEXT NOT NULL, `componentName` TEXT NOT NULL, `subjectName` TEXT NOT NULL, `tosTopic` TEXT NOT NULL, `code` TEXT NOT NULL, `title` TEXT NOT NULL, `summary` TEXT NOT NULL, `overview` TEXT NOT NULL, `sectionsJson` TEXT NOT NULL, `keyTermsJson` TEXT NOT NULL, `boardTipsJson` TEXT NOT NULL, `estimatedMinutes` INTEGER NOT NULL, `importedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                sqlite.execSQL(
                    "CREATE TABLE IF NOT EXISTS `imported_questions` (`id` TEXT NOT NULL, `domainId` TEXT NOT NULL, `topicId` TEXT NOT NULL, `componentName` TEXT NOT NULL, `subjectName` TEXT NOT NULL, `tosTopic` TEXT NOT NULL, `stem` TEXT NOT NULL, `choicesJson` TEXT NOT NULL, `correctIndex` INTEGER NOT NULL, `rationale` TEXT NOT NULL, `difficulty` TEXT NOT NULL, `referenceHint` TEXT NOT NULL, `importedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }

            override fun onUpgrade(sqlite: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }

        val writable = v5Helper.writableDatabase
        writable.execSQL(
            """
            INSERT INTO `topic_progress` VALUES ('top_fnd_nature', 1, 1, 'Important note', 1700000000000)
            """.trimIndent()
        )
        writable.execSQL(
            """
            INSERT INTO `question_stats` VALUES ('q_v5_legacy', 'dom_foundations', 4, 3, 1, 1, 1700000000000)
            """.trimIndent()
        )
        writable.execSQL(
            """
            INSERT INTO `imported_questions` VALUES (
                'q_v5_legacy',
                'dom_foundations',
                'top_fnd_nature',
                'Specialization: Social Studies',
                'Foundations & Teaching',
                'Nature, Scope & Curriculum Frameworks',
                'Which principle guides spiral progression in Araling Panlipunan?',
                '["Grade-appropriate depth","Single-grade isolation","Pure memorization","Random sequencing"]',
                0,
                '[A - Correct] Concepts deepen across grades.',
                'INTERMEDIATE',
                'MATATAG Guide',
                1700000000000
            )
            """.trimIndent()
        )
        writable.close()
        v5Helper.close()

        val migratedDb = Room.databaseBuilder(context, SaliganDatabase::class.java, dbName)
            .addMigrations(
                SaliganDatabase.MIGRATION_5_6,
                SaliganDatabase.MIGRATION_6_7,
                SaliganDatabase.MIGRATION_7_8,
                SaliganDatabase.MIGRATION_8_9,
                SaliganDatabase.MIGRATION_9_10,
                SaliganDatabase.MIGRATION_10_11
            )
            .allowMainThreadQueries()
            .build()

        try {
            val dao = migratedDb.saliganDao()
            val migratedQuestion = dao.getAllImportedQuestionsOnce().single()
            assertEquals("q_v5_legacy", migratedQuestion.id)
            assertEquals("Which principle guides spiral progression in Araling Panlipunan?", migratedQuestion.stem)
            assertEquals("", migratedQuestion.competencyCode)
            assertEquals("UNTAGGED", migratedQuestion.cognitiveLevel)
            assertEquals("APPROVED", migratedQuestion.reviewStatus)

            val topicProgress = dao.getTopicProgressOnce("top_fnd_nature")
            assertNotNull(topicProgress)
            assertTrue(topicProgress!!.isReviewed)
            assertEquals("Important note", topicProgress.personalNote)

            val qStat = dao.getQuestionStatOnce("q_v5_legacy")
            assertNotNull(qStat)
            assertEquals(4, qStat!!.attempts)
            assertEquals(3, qStat.correctCount)
        } finally {
            migratedDb.close()
            File(dbFile.absolutePath).delete()
        }
    }

    @Test
    fun jsonImportBackupAndReviewStatusFilteringWorkAcrossAssessments() = runBlocking {
        val json = """
            [
              {
                "id": "q_status_approved",
                "component": "Social Studies",
                "subject": "Foundations & Teaching",
                "tosTopic": "Nature, Scope & Curriculum Frameworks",
                "competencyCode": "SS-1.1",
                "cognitiveLevel": "APPLY",
                "reviewStatus": "APPROVED",
                "stem": "How should a teacher design a spiral progression activity on civic duties?",
                "choices": [
                  "Revisit core duties with deeper inquiry each grade",
                  "Skip civic duties until senior high school",
                  "Repeat identical worksheets without progression",
                  "Focus solely on memorizing dates"
                ],
                "answerIndex": 0,
                "rationales": [
                  "[A - Correct] Spiral progression builds depth across grade levels.",
                  "[B] Delaying civic duties violates K-12 alignment.",
                  "[C] Identical repetition lacks cognitive progression.",
                  "[D] Dates alone do not build civic competence."
                ]
              },
              {
                "id": "q_status_pending",
                "component": "Social Studies",
                "subject": "Foundations & Teaching",
                "tosTopic": "Nature, Scope & Curriculum Frameworks",
                "competencyCode": "SS-1.2",
                "cognitiveLevel": "ANALYZE",
                "reviewStatus": "PENDING",
                "stem": "Which classroom activity best illustrates reflective inquiry on local issues?",
                "choices": [
                  "Analyzing multiple primary sources on community ordinances",
                  "Copying textbook definitions verbatim",
                  "Reciting dates in unison",
                  "Skipping class discussion"
                ],
                "answerIndex": 0,
                "rationales": ["[A - Correct] Uses evidence-based inquiry.", "[B] Passive.", "[C] Rote.", "[D] Incomplete."]
              },
              {
                "id": "q_status_rejected",
                "component": "Social Studies",
                "subject": "Foundations & Teaching",
                "tosTopic": "Nature, Scope & Curriculum Frameworks",
                "competencyCode": "SS-1.3",
                "cognitiveLevel": "REMEMBER",
                "reviewStatus": "REJECTED",
                "stem": "Which item was rejected during quality review and must stay excluded?",
                "choices": ["Option One", "Option Two", "Option Three", "Option Four"],
                "answerIndex": 2,
                "rationales": ["[A] No", "[B] No", "[C - Correct] Yes", "[D] No"]
              }
            ]
        """.trimIndent()

        val analysis = repo.inspectContentImport(json)
        assertTrue(analysis.canImport)
        assertEquals(3, analysis.validQuestions.size)

        val approvedParsed = analysis.validQuestions.first { it.id == "q_status_approved" }
        assertEquals("SS-1.1", approvedParsed.competencyCode)
        assertEquals(CognitiveLevel.APPLY, approvedParsed.cognitiveLevel)
        assertEquals(ReviewStatus.APPROVED, approvedParsed.reviewStatus)

        repo.commitContentImport(analysis, replaceDuplicates = true)
        repo.syncCustomContentCache()

        // Only APPROVED item appears in catalog / assessments; PENDING and REJECTED stay hidden
        assertNotNull(SaliganContentCatalog.findQuestion("q_status_approved"))
        assertNull(SaliganContentCatalog.findQuestion("q_status_pending"))
        assertNull(SaliganContentCatalog.findQuestion("q_status_rejected"))

        val foundationsPool = SaliganContentCatalog.questionsForDomain("dom_foundations")
        assertTrue(foundationsPool.any { it.id == "q_status_approved" })
        assertFalse(foundationsPool.any { it.id == "q_status_pending" || it.id == "q_status_rejected" })

        // Backup export & restore preserves competencyCode, cognitiveLevel, reviewStatus
        val backupJson = repo.exportAllDataJson()
        db.saliganDao().deleteImportedQuestionById("q_status_approved")
        db.saliganDao().deleteImportedQuestionById("q_status_pending")
        db.saliganDao().deleteImportedQuestionById("q_status_rejected")
        repo.syncCustomContentCache()
        assertEquals(0, repo.observeImportedQuestions().first().size)

        repo.importAllDataJson(backupJson)
        val restored = repo.observeImportedQuestions().first().associateBy { it.id }
        assertEquals(3, restored.size)
        assertEquals("SS-1.1", restored["q_status_approved"]!!.competencyCode)
        assertEquals("APPLY", restored["q_status_approved"]!!.cognitiveLevel)
        assertEquals("APPROVED", restored["q_status_approved"]!!.reviewStatus)
        assertEquals("PENDING", restored["q_status_pending"]!!.reviewStatus)
        assertEquals("REJECTED", restored["q_status_rejected"]!!.reviewStatus)

        // Even after restore, only APPROVED stays in assessment pool
        assertNotNull(SaliganContentCatalog.findQuestion("q_status_approved"))
        assertNull(SaliganContentCatalog.findQuestion("q_status_pending"))
        assertNull(SaliganContentCatalog.findQuestion("q_status_rejected"))
    }

    @Test
    fun choiceShufflingMapsDisplaySelectionBackToOriginalIndexAcrossDrillQuizAndMock() = runBlocking {
        // Test all three modes: PRACTICE_DRILL, TOPIC_QUIZ, MOCK_EXAM
        val vm = AssessmentViewModel(repo, random = Random(42))
        val collector = launch(Dispatchers.Main.immediate) { vm.sessionState.collect {} }

        // 1. Practice Drill
        vm.startPracticeDrill(domainId = "dom_foundations", itemCount = 10)
        val drillState = awaitSession(vm) { it.isActive && it.questions.isNotEmpty() }
        assertEquals(AssessmentMode.PRACTICE_DRILL, drillState.mode)

        // Verify at least one question has a non-identity shuffle order
        val hasShuffledOrder = drillState.questions.any { q ->
            val order = drillState.displayOrderFor(q)
            order.size == q.choices.size && order != q.choices.indices.toList()
        }
        assertTrue("Expected shuffled choice display order across questions", hasShuffledOrder)

        // Answer every question correctly by picking the DISPLAYED index corresponding to q.correctIndex
        drillState.questions.forEachIndexed { idx, q ->
            val order = drillState.displayOrderFor(q)
            val displayCorrectIdx = order.indexOf(q.correctIndex)
            assertTrue(displayCorrectIdx in order.indices)
            vm.goToQuestion(idx)
            vm.selectAnswer(q.id, displayCorrectIdx)
        }

        val answeredDrill = awaitSession(vm) {
            it.selectedAnswers.size == drillState.questions.size
        }
        drillState.questions.forEach { q ->
            assertEquals(q.correctIndex, answeredDrill.selectedAnswers[q.id])
        }

        vm.submitAssessment()
        val drillCompleted = awaitSession(vm) { it.completedAttemptId != null }
        val drillAttempt = repo.observeExamAttemptById(drillCompleted.completedAttemptId!!).first()!!
        assertEquals(drillState.questions.size, drillAttempt.correctCount)
        assertEquals(100, drillAttempt.scorePercent)
        vm.clearCompletedNavigation()

        // 2. Topic Quiz
        val genEdArea = SaliganContentCatalog.subjectAreasForComponent(
            com.example.domain.model.BleptComponent.GENERAL_EDUCATION
        ).first().id
        vm.startFocusedQuiz(selectedAreaIds = setOf(genEdArea), itemCount = 5)
        val quizState = awaitSession(vm) { it.isActive && it.mode == AssessmentMode.TOPIC_QUIZ }
        quizState.questions.forEach { q ->
            val displayCorrectIdx = quizState.displayOrderFor(q).indexOf(q.correctIndex)
            vm.selectAnswer(q.id, displayCorrectIdx)
        }
        vm.submitAssessment()
        val quizCompleted = awaitSession(vm) { it.completedAttemptId != null }
        val quizAttempt = repo.observeExamAttemptById(quizCompleted.completedAttemptId!!).first()!!
        assertEquals(quizState.questions.size, quizAttempt.correctCount)
        vm.clearCompletedNavigation()

        // 3. Mock Exam
        vm.startMockExam(
            preset = com.example.domain.model.MockExamPreset.EXPRESS_20,
            selectedAreaIds = setOf("dom_foundations", "dom_ph_history")
        )
        val mockState = awaitSession(vm) { it.isActive && it.mode == AssessmentMode.MOCK_EXAM }
        mockState.questions.forEach { q ->
            val displayCorrectIdx = mockState.displayOrderFor(q).indexOf(q.correctIndex)
            vm.selectAnswer(q.id, displayCorrectIdx)
        }
        vm.submitAssessment()
        val mockCompleted = awaitSession(vm) { it.completedAttemptId != null }
        val mockAttempt = repo.observeExamAttemptById(mockCompleted.completedAttemptId!!).first()!!
        assertEquals(mockState.questions.size, mockAttempt.correctCount)
        assertTrue(mockAttempt.passed)

        collector.cancel()
    }

    @Test
    fun itemQualityCheckerCatchesAllSixNewQualityRules() {
        val sampleQuestions = mutableListOf(
            // 1. Distinctive stem word ("sovereignty") appears only in correct choice
            // 2. Ends with "an" and only some choices match
            // 3. Distractor uses absolute word ("always") while correct doesn't
            // 4. Wide choice length variance (shortest under half of longest)
            // 5. Missing competencyCode and UNTAGGED cognitiveLevel
            ParsedImportedQuestion(
                id = "q_new_checks_1",
                domainId = "dom_politics_gov",
                topicId = "top_pol_consti",
                componentName = "Specialization",
                subjectName = "Politics & Governance",
                tosTopic = "Philippine Constitution",
                stem = "Which constitutional doctrine preserves national sovereignty as an",
                choices = listOf(
                    "absolute always rule",
                    "exclusive sovereignty shield for democratic republics",
                    "never granted duty",
                    "tax"
                ),
                correctIndex = 1,
                rationale = "[A] Bad.\n[B - Correct] Good.\n[C] Bad.\n[D] Bad.",
                difficulty = QuestionDifficulty.INTERMEDIATE,
                referenceHint = "Art II",
                competencyCode = "",
                cognitiveLevel = CognitiveLevel.UNTAGGED
            )
        )

        // Add 9 more REMEMBER items so batch is 10 items with <50% APPLY+ (10% APPLY+)
        repeat(9) { idx ->
            sampleQuestions += ParsedImportedQuestion(
                id = "q_batch_${idx + 2}",
                domainId = "dom_politics_gov",
                topicId = "top_pol_consti",
                componentName = "Specialization",
                subjectName = "Politics & Governance",
                tosTopic = "Philippine Constitution",
                stem = "Which article of the constitution defines bill of rights item number ${idx + 2}?",
                choices = listOf("Article Two", "Article Three", "Article Four", "Article Five"),
                correctIndex = idx % 4,
                rationale = "[A] No\n[B] Yes\n[C] No\n[D] No",
                difficulty = QuestionDifficulty.FOUNDATIONAL,
                referenceHint = "1987 Constitution",
                competencyCode = "SS-POL-${idx + 2}",
                cognitiveLevel = CognitiveLevel.REMEMBER
            )
        }

        val warnings = ItemQualityChecker.check(emptyList(), sampleQuestions)
        val q1Reasons = warnings.filter { it.label == "q_new_checks_1" }.map { it.reason }

        assertTrue(q1Reasons.any { "Distinctive stem word 'sovereignty'" in it })
        assertTrue(q1Reasons.any { "Stem ends with 'an'" in it })
        assertTrue(q1Reasons.any { "Distractor uses absolute wording" in it })
        assertTrue(q1Reasons.any { "Choice lengths vary widely" in it })
        assertTrue(q1Reasons.any { "Missing competencyCode" in it })
        assertTrue(q1Reasons.any { "Missing cognitiveLevel" in it })

        val batchCogWarning = warnings.filter { it.label == "Cognitive balance" }
        assertEquals(1, batchCogWarning.size)
        assertTrue(batchCogWarning.single().reason.contains("Under 50%"))
    }

    @Test
    fun bankAuditAnalyzerInspectsAllItemsIncludingPendingRejectedAndComputesBreakdowns() {
        val customEntities = listOf(
            ImportedQuestionEntity(
                id = "audit_custom_apply",
                domainId = "dom_foundations",
                topicId = "top_fnd_nature",
                componentName = "Specialization: Social Studies",
                subjectName = "Foundations & Teaching",
                tosTopic = "Nature, Scope & Curriculum Frameworks",
                stem = "How would a teacher apply reflective inquiry when examining a local ordinance?",
                choicesJson = "[\"Guide primary-source debate\",\"Read definitions aloud\",\"Assign silent copying\",\"Skip local examples\"]",
                correctIndex = 0,
                rationale = "[A - Correct] Promotes inquiry.\n[B] Passive.\n[C] Rote.\n[D] Disconnected.",
                difficulty = "INTERMEDIATE",
                referenceHint = "NCSS",
                competencyCode = "SS-1.1",
                cognitiveLevel = CognitiveLevel.APPLY.name,
                reviewStatus = ReviewStatus.APPROVED.name
            ),
            ImportedQuestionEntity(
                id = "audit_custom_pending",
                domainId = "dom_gen_ed",
                topicId = "top_ge_comm_lit",
                componentName = "General Education",
                subjectName = "Purposive Communication",
                tosTopic = "Purposive Communication",
                stem = "Short stem",
                choicesJson = "[\"Only A\",\"All of the above\"]",
                correctIndex = 0,
                rationale = "",
                difficulty = "FOUNDATIONAL",
                referenceHint = "GE",
                competencyCode = "",
                cognitiveLevel = CognitiveLevel.UNTAGGED.name,
                reviewStatus = ReviewStatus.PENDING.name
            ),
            ImportedQuestionEntity(
                id = "audit_custom_rejected",
                domainId = "dom_prof_ed",
                topicId = "top_pe_child_adol",
                componentName = "Professional Education",
                subjectName = "Child & Adolescent Learners",
                tosTopic = "Child & Adolescent Learners",
                stem = "Which developmental theorist emphasized the zone of proximal development?",
                choicesJson = "[\"Lev Vygotsky\",\"Jean Piaget\",\"Erik Erikson\",\"B.F. Skinner\"]",
                correctIndex = 0,
                rationale = "[A - Correct] Vygotsky.\n[B] Piaget.\n[C] Erikson.\n[D] Skinner.",
                difficulty = "FOUNDATIONAL",
                referenceHint = "Prof Ed",
                competencyCode = "PE-1.1",
                cognitiveLevel = CognitiveLevel.REMEMBER.name,
                reviewStatus = ReviewStatus.REJECTED.name
            )
        )

        val report = BankAuditAnalyzer.analyze(
            builtInQuestions = SaliganContentCatalog.builtInQuestions,
            importedQuestions = customEntities,
            bleptDomains = SaliganContentCatalog.builtInAllBleptDomains,
            allDomainsWithCustom = SaliganContentCatalog.allBleptDomains
        )

        assertEquals(SaliganContentCatalog.builtInQuestions.size + 3, report.totalQuestions)
        assertEquals(1, report.pendingCount)
        assertEquals(1, report.rejectedCount)
        assertEquals(SaliganContentCatalog.builtInQuestions.size + 1, report.approvedCount)
        assertTrue(report.warningGroups.isNotEmpty())
        assertTrue(report.flaggedItems.any { it.id == "audit_custom_pending" })
        assertTrue(report.allItems.any { it.id == "audit_custom_rejected" })

        // Verify warning categorization includes both missing competency/cognitive and fewer than 4 choices
        val groupCategories = report.warningGroups.map { it.category }.toSet()
        assertTrue(QualityWarningCategory.MISSING_COMPETENCY_CODE in groupCategories)
        assertTrue(QualityWarningCategory.FEWER_THAN_4_CHOICES in groupCategories)

        // Cognitive breakdown sums to totalQuestions and includes newly tagged built-in Apply+ items
        assertEquals(report.totalQuestions, report.cognitiveBreakdown.sumOf { it.count })
        assertTrue(report.applyOrHigherCount >= 180)
        assertTrue(report.meetsApplyTarget)

        // TOS topic weights sum to ~100% across built-in BLEPT topics
        val totalTargetWeight = report.topicCoverage.sumOf { it.targetTosPercent }
        assertTrue(totalTargetWeight in 99.5..100.5)
        assertEquals(report.totalQuestions, report.topicCoverage.sumOf { it.itemCount })
    }

    @Test
    fun builtInBankMeetsBleptBptRes11WritingStandards() {
        val report = BankAuditAnalyzer.analyze(
            builtInQuestions = SaliganContentCatalog.builtInQuestions,
            importedQuestions = emptyList(),
            bleptDomains = SaliganContentCatalog.builtInAllBleptDomains,
            allDomainsWithCustom = SaliganContentCatalog.builtInAllBleptDomains
        )

        assertEquals(362, report.totalQuestions)
        assertTrue(report.meetsApplyTarget)

        // Even key distribution across A, B, C, D (~90-91 each)
        (0..3).forEach { letterIdx ->
            val count = report.keyDistribution[letterIdx] ?: 0
            assertTrue("Letter $letterIdx count=$count out of expected range", count in 88..93)
        }

        // Longest choice is key in ~25% of items (Rule 5)
        assertTrue(
            "Longest-choice-as-key=${report.longestChoiceIsKeyCount}/${report.totalQuestions}",
            report.longestChoiceIsKeyPercent in 20.0..30.0
        )

        // Zero writing-rule defects across all 362 built-in questions
        val defectCategories = setOf(
            QualityWarningCategory.MISSING_COMPETENCY_CODE,
            QualityWarningCategory.MISSING_COGNITIVE_LEVEL,
            QualityWarningCategory.BANNED_CHOICE_PHRASE,
            QualityWarningCategory.LONG_CORRECT_CHOICE,
            QualityWarningCategory.CHOICE_LENGTH_VARIANCE,
            QualityWarningCategory.STEM_WORD_ECHO,
            QualityWarningCategory.ARTICLE_CLUE,
            QualityWarningCategory.ABSOLUTE_DISTRACTOR,
            QualityWarningCategory.DOUBLE_NEGATIVE,
            QualityWarningCategory.LOWERCASE_NEGATIVE_CUE,
            QualityWarningCategory.ANSWER_KEY_SKEW,
            QualityWarningCategory.LONGEST_KEY_BIAS,
            QualityWarningCategory.DUPLICATE_STEM
        )
        val presentDefects = report.warningGroups
            .map { it.category }
            .filter { it in defectCategories }
        assertEquals("Expected zero BLEPT writing-rule defects", emptyList<QualityWarningCategory>(), presentDefects)
    }

    @Test
    fun mockWeightedSummaryComputesOfficialBleptRatingAndThresholdFlags() {
        val passingAttempt = ExamAttemptSummary(
            id = 1L,
            mode = AssessmentMode.MOCK_EXAM,
            title = "Full Mock",
            totalQuestions = 150,
            correctCount = 120,
            elapsedSeconds = 3600,
            passed = true,
            domainBreakdowns = listOf(
                DomainScoreBreakdown("dom_ge_a", 32, 40), // GE = 80%
                DomainScoreBreakdown("dom_pe_b", 40, 50), // PE = 80%
                DomainScoreBreakdown("dom_ss_e", 48, 60)  // SS = 80%
            ),
            answerDetails = emptyList(),
            completedAt = 1000L
        )
        val passingSummary = repo.computeMockWeightedSummary(passingAttempt)
        assertEquals(80, passingSummary.weightedAveragePercent)
        assertFalse(passingSummary.hasComponentBelow50)
        assertFalse(passingSummary.isBelowPassing)

        // Weighted avg >= 75 (0.2*45 + 0.4*85 + 0.4*85 = 77%), but GE < 50% -> component floor triggered!
        val componentFailAttempt = passingAttempt.copy(
            domainBreakdowns = listOf(
                DomainScoreBreakdown("dom_ge_a", 9, 20),  // GE = 45% (<50%)
                DomainScoreBreakdown("dom_pe_b", 34, 40), // PE = 85%
                DomainScoreBreakdown("dom_ss_e", 34, 40)  // SS = 85%
            )
        )
        val failSummary = repo.computeMockWeightedSummary(componentFailAttempt)
        assertEquals(77, failSummary.weightedAveragePercent)
        assertTrue(failSummary.hasComponentBelow50)
        assertFalse(failSummary.isBelowPassing)
        assertEquals(11, db.openHelper.readableDatabase.version)
    }
}
