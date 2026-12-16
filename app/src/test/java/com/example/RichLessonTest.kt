package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.ItemQualityChecker
import com.example.domain.model.RichSectionType
import com.example.ui.viewmodel.CustomContentEditorMode
import com.example.ui.viewmodel.CustomContentUiState
import com.example.ui.viewmodel.CustomContentViewModel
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
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RichLessonTest {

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

    private suspend fun awaitEditorState(
        vm: CustomContentViewModel,
        predicate: (CustomContentUiState) -> Boolean
    ): CustomContentUiState = withTimeout(5000) {
        while (!predicate(vm.uiState.value)) {
            shadowOf(Looper.getMainLooper()).idle()
            delay(15)
        }
        vm.uiState.value
    }

    @Test
    fun migration7To8PreservesExistingLessonsAndDefaultsRichContentJson() = runBlocking {
        val dbName = "migration_7_to_8_test_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)
        if (dbFile.exists()) dbFile.delete()

        val v7Helper = object : SQLiteOpenHelper(context, dbName, null, 7) {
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
                    "CREATE TABLE IF NOT EXISTS `app_settings` (`id` INTEGER NOT NULL, `themePreference` TEXT NOT NULL, `expandedSettingsSections` TEXT NOT NULL, `lastOpenedAt` INTEGER NOT NULL, `lastActivityType` TEXT NOT NULL, `lastActivityId` TEXT NOT NULL, `lastActivityTitle` TEXT NOT NULL, `lastActivitySubtitle` TEXT NOT NULL, `lastAttemptId` INTEGER NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderAwayDays` INTEGER NOT NULL, `reminderHour` INTEGER NOT NULL, `reminderMinute` INTEGER NOT NULL, `reminderFrequency` TEXT NOT NULL, `lastNotifiedAt` INTEGER NOT NULL, `practiceSelectedAreas` TEXT NOT NULL, `quizSelectedAreas` TEXT NOT NULL, `mockSelectedAreas` TEXT NOT NULL, `textSizePreference` TEXT NOT NULL, PRIMARY KEY(`id`))"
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
                    "CREATE TABLE IF NOT EXISTS `imported_questions` (`id` TEXT NOT NULL, `domainId` TEXT NOT NULL, `topicId` TEXT NOT NULL, `componentName` TEXT NOT NULL, `subjectName` TEXT NOT NULL, `tosTopic` TEXT NOT NULL, `stem` TEXT NOT NULL, `choicesJson` TEXT NOT NULL, `correctIndex` INTEGER NOT NULL, `rationale` TEXT NOT NULL, `difficulty` TEXT NOT NULL, `referenceHint` TEXT NOT NULL, `importedAt` INTEGER NOT NULL, `competencyCode` TEXT NOT NULL, `cognitiveLevel` TEXT NOT NULL, `reviewStatus` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
            }

            override fun onUpgrade(sqlite: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }

        val writable = v7Helper.writableDatabase
        writable.execSQL(
            """
            INSERT INTO `imported_lessons` VALUES (
                'v7_lesson_1',
                'dom_foundations',
                'Specialization: Social Studies',
                'Foundations & Teaching',
                'Nature, Scope & Curriculum Frameworks',
                'CUS',
                'Legacy V7 Lesson',
                'Summary',
                'Overview',
                '[]',
                '[]',
                '[]',
                12,
                1700000000000
            )
            """.trimIndent()
        )
        writable.close()
        v7Helper.close()

        val migratedDb = Room.databaseBuilder(context, SaliganDatabase::class.java, dbName)
            .addMigrations(
                SaliganDatabase.MIGRATION_7_8,
                SaliganDatabase.MIGRATION_8_9,
                SaliganDatabase.MIGRATION_9_10,
                SaliganDatabase.MIGRATION_10_11
            )
            .allowMainThreadQueries()
            .build()

        try {
            val lesson = migratedDb.saliganDao().getAllImportedLessonsOnce().single()
            assertEquals("v7_lesson_1", lesson.id)
            assertEquals("Legacy V7 Lesson", lesson.title)
            assertEquals("", lesson.richContentJson)
        } finally {
            migratedDb.close()
            File(dbFile.absolutePath).delete()
        }
    }

    @Test
    fun richLessonImportUpgradesBuiltInTopicAndRoundTripsThroughBackup() = runBlocking {
        val builtInTopicId = SaliganContentCatalog.builtInTopics.first().id
        val builtInTotalTopics = SaliganContentCatalog.builtInTopics.size
        val builtInQuestionsBefore = SaliganContentCatalog.questionsForTopic(builtInTopicId).size

        val json = """
            {
              "lessons": [
                {
                  "id": "rich_upgrade_nature",
                  "upgradesTopicId": "$builtInTopicId",
                  "title": "Nature & Scope Guided Module",
                  "estimatedMinutes": 14,
                  "keyTerms": [
                    { "term": "Spiral Progression", "definition": "Revisits foundational concepts with increasing complexity across grade levels." }
                  ],
                  "boardTips": [
                    "Connect Araling Panlipunan competencies to Makabansa civic goals."
                  ],
                  "richContent": {
                    "hook": "A Grade 7 teacher asks why students still struggle with civic duties they discussed in Grade 4. What framework explains how depth grows each year?",
                    "objectives": [
                      "Explain the integrative nature of Social Studies under MATATAG.",
                      "Apply Spiral Progression to vertically align classroom tasks."
                    ],
                    "sections": [
                      {
                        "type": "DEFINE",
                        "heading": "Core Definition of Social Studies",
                        "paragraphs": [
                          "Social Studies integrates history, geography, civics, and economics to cultivate civic competence.",
                          "Under Spiral Progression, big ideas return at deeper levels every grade."
                        ],
                        "example": "Grade 4 maps barangay leaders; Grade 10 evaluates fiscal policy.",
                        "quickCheck": {
                          "question": "What is the ultimate goal of Philippine Social Studies?",
                          "answer": "Informed, engaged, and critically thinking democratic citizenship."
                        }
                      },
                      {
                        "type": "EXPLAIN",
                        "heading": "Classroom Application in Inquiry",
                        "paragraphs": [
                          "Teachers anchor lessons in primary sources rather than rote dates."
                        ]
                      },
                      {
                        "type": "DISCUSS",
                        "heading": "Integrative vs Isolated Disciplines",
                        "paragraphs": [
                          "Distinguish multidisciplinary integration from fragmented subject memorization."
                        ]
                      },
                      {
                        "type": "SYNTHESIZE",
                        "heading": "Board Exam Synthesis",
                        "paragraphs": [
                          "Choose options that link content mastery with civic action."
                        ]
                      }
                    ],
                    "myths": [
                      { "statement": "Social Studies is solely about memorizing historical dates.", "isMyth": true, "explanation": "It integrates inquiry and civic competence across social sciences." },
                      { "statement": "Spiral Progression repeats identical worksheets without deeper analysis.", "isMyth": true, "explanation": "Each grade level increases cognitive rigor and scope." },
                      { "statement": "Primary sources strengthen critical historical thinking.", "isMyth": false, "explanation": "Analyzing evidence builds disciplinary inquiry." }
                    ],
                    "traps": [
                      {
                        "scenario": "A teacher asks students to copy textbook timelines for two weeks before any discussion.",
                        "temptingChoice": "Assign longer timeline copying to ensure mastery of dates.",
                        "whyWrong": "Passive transcription neglects inquiry and civic application.",
                        "cue": "Look for student-centered inquiry and primary-source analysis.",
                        "bestResponse": "Pair timelines with source-based questions about cause and civic impact."
                      },
                      {
                        "scenario": "Curriculum planners remove local community examples in favor of abstract theory.",
                        "temptingChoice": "Exclude community contexts to keep lessons uniform.",
                        "whyWrong": "Localization makes civic concepts meaningful for learners.",
                        "cue": "Notice MATATAG emphasis on contextualization.",
                        "bestResponse": "Bridge local barangay issues to national constitutional principles."
                      }
                    ],
                    "keyPoints": [
                      "Civic competence anchors every Araling Panlipunan unit.",
                      "Spiral progression deepens complexity rather than repeating surface facts."
                    ]
                  },
                  "checkQuestions": [
                    {
                      "id": "rich_cq_1",
                      "stem": "Which classroom practice reflects Spiral Progression in Araling Panlipunan?",
                      "choices": ["Deepening civic analysis per grade", "Memorizing identical lists yearly", "Skipping Grade 5 topics", "Isolating dates from context"],
                      "answerIndex": 0,
                      "rationales": ["[A - Correct] Complexity grows across grades.", "[B] Repetition without depth.", "[C] Breaks continuity.", "[D] Ignores inquiry."]
                    },
                    {
                      "id": "rich_cq_2",
                      "stem": "What primary goal anchors Philippine Social Studies instruction?",
                      "choices": ["Date recall only", "Active civic competence", "Silent copying", "Isolated economics"],
                      "answerIndex": 1,
                      "rationales": ["[A] Incomplete.", "[B - Correct] Core curriculum aim.", "[C] Passive.", "[D] Narrow."]
                    },
                    {
                      "id": "rich_cq_3",
                      "stem": "Why do Social Studies teachers integrate geography with history lessons?",
                      "choices": ["To remove chronology", "To explain spatial context behind human events", "To avoid primary sources", "To shorten discussions"],
                      "answerIndex": 1,
                      "rationales": ["[A] Keeps chronology.", "[B - Correct] Geography illuminates historical choices.", "[C] Encourages sources.", "[D] Enriches inquiry."]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val analysis = repo.inspectContentImport(json)
        assertTrue(analysis.canImport)
        assertEquals(0, analysis.skippedItems.size)
        assertEquals(1, analysis.validLessons.size)
        assertEquals(3, analysis.validQuestions.size)

        val richWarnings = analysis.qualityWarnings.filter { it.label == "Nature & Scope Guided Module" }
        assertTrue("Expected zero warnings on complete rich lesson, got: $richWarnings", richWarnings.isEmpty())

        repo.commitContentImport(analysis, replaceDuplicates = true)

        // Built-in topic count stays identical (no duplicate card created)
        assertEquals(builtInTotalTopics, SaliganContentCatalog.allTopics.size)

        // Built-in topic now carries the rich content and embedded check questions
        val upgraded = SaliganContentCatalog.findTopic(builtInTopicId)
        assertNotNull(upgraded)
        val upgradedRich = upgraded!!.richContent
        assertNotNull(upgradedRich)
        assertEquals(2, upgradedRich!!.objectives.size)
        assertEquals(4, upgradedRich.sections.size)
        assertEquals(3, upgradedRich.myths.size)
        assertEquals(2, upgradedRich.traps.size)
        assertEquals(builtInQuestionsBefore + 3, SaliganContentCatalog.questionsForTopic(builtInTopicId).size)

        // Backup export & restore preserves richContentJson
        val backupJson = repo.exportAllDataJson()
        db.saliganDao().deleteImportedLessonById("rich_upgrade_nature")
        repo.syncCustomContentCache()
        assertEquals(null, SaliganContentCatalog.findTopic(builtInTopicId)?.richContent)

        repo.importAllDataJson(backupJson)
        val restored = SaliganContentCatalog.findTopic(builtInTopicId)
        val restoredRich = restored?.richContent
        assertNotNull(restoredRich)
        assertEquals(4, restoredRich!!.sections.size)
        assertEquals(builtInTopicId, restoredRich.upgradesTopicId)
    }

    @Test
    fun qualityCheckerFlagsMissingRichSectionTypesMythsTrapsAndObjectives() = runBlocking {
        val incompleteRichJson = """
            {
              "lessons": [
                {
                  "id": "rich_incomplete_1",
                  "title": "Incomplete Rich Module",
                  "keyTerms": [
                    { "term": "Federalism", "definition": "Divided sovereignty." }
                  ],
                  "boardTips": ["Compare carefully."],
                  "richContent": {
                    "hook": "Consider local governance.",
                    "objectives": [],
                    "sections": [
                      { "type": "DEFINE", "heading": "Classroom Application & Comparison vs Unitary", "paragraphs": ["Only define."] }
                    ],
                    "myths": [
                      { "statement": "One myth only.", "isMyth": true, "explanation": "Needs three." }
                    ],
                    "traps": [
                      { "scenario": "One trap only.", "temptingChoice": "A", "whyWrong": "B", "cue": "C", "bestResponse": "D" }
                    ],
                    "keyPoints": ["Single point."]
                  }
                }
              ]
            }
        """.trimIndent()

        val analysis = repo.inspectContentImport(incompleteRichJson)
        assertTrue(analysis.canImport)
        val reasons = analysis.qualityWarnings.filter { it.label == "Incomplete Rich Module" }.map { it.reason }
        assertTrue(reasons.any { "Missing learning objectives" in it })
        assertTrue(reasons.any { "EXPLAIN, DISCUSS, SYNTHESIZE" in it })
        assertTrue(reasons.any { "Fewer than 3 Myth or Fact items (1/3)" in it })
        assertTrue(reasons.any { "Fewer than 2 Situational Traps (1/2)" in it })
    }

    @Test
    fun lessonEditorSavesAndReloadsRichLessonFields() = runBlocking {
        val vm = CustomContentViewModel(repo)
        val collector = launch(Dispatchers.Main.immediate) { vm.uiState.collect {} }

        vm.startNewLesson()
        awaitEditorState(vm) { it.editorMode == CustomContentEditorMode.LESSON_EDITOR }

        vm.updateLessonTitle("Custom Rich Reading Module")
        vm.updateLessonHook("Why did the 1987 Constitution restore bicameralism?")
        vm.addLessonObjective()
        vm.updateLessonObjective(0, "Differentiate Senate and House powers.")
        vm.prefillFourPartRichSections()
        vm.updateRichSectionParagraph(0, 0, "Congress has two chambers: Senate and House.")
        vm.updateRichSectionExample(1, "A revenue bill begins in the House.")
        vm.updateRichSectionQuickCheck(0, "How many senators serve?", "24 nationally elected senators.")
        vm.addLessonMyth()
        vm.updateLessonMyth(0, "The Senate originates tariff bills.", true, "Article VI Sec 24 reserves this to the House.")
        vm.addLessonTrap()
        vm.updateLessonTrap(0, "Scenario A", "Pick Senate", "Wrong chamber", "Originate clause", "Pick House")
        vm.addLessonKeyPoint()
        vm.updateLessonKeyPoint(0, "Money bills originate in the House.")

        val liveState = awaitEditorState(vm) {
            it.lessonDraft.richSections.size == 4 &&
                it.lessonLiveWarnings.any { w -> "Fewer than 3 Myth or Fact items (1/3)" in w.reason }
        }
        assertFalse(liveState.lessonLiveWarnings.any { "Missing learning objectives" in it.reason })
        assertFalse(liveState.lessonLiveWarnings.any { "Missing rich section type(s)" in it.reason })

        vm.saveLessonDraft()
        awaitEditorState(vm) { it.completedExitMessage != null }

        val savedEntity = repo.observeImportedLessons().first().single()
        val decodedRich = CustomContentCodec.deserializeRichContent(savedEntity.richContentJson)
        assertNotNull(decodedRich)
        assertEquals("Why did the 1987 Constitution restore bicameralism?", decodedRich!!.hook)
        assertEquals(listOf("Differentiate Senate and House powers."), decodedRich.objectives)
        assertEquals(4, decodedRich.sections.size)
        assertEquals(RichSectionType.DEFINE, decodedRich.sections[0].type)
        assertEquals("24 nationally elected senators.", decodedRich.sections[0].quickCheck?.answer)
        assertEquals(1, decodedRich.myths.size)
        assertEquals(1, decodedRich.traps.size)
        assertEquals(listOf("Money bills originate in the House."), decodedRich.keyPoints)

        // Reload into editor cleanly
        vm.editLesson(savedEntity)
        val reloaded = awaitEditorState(vm) {
            !it.lessonDraft.isNew && it.lessonDraft.id == savedEntity.id
        }
        assertEquals(4, reloaded.lessonDraft.richSections.size)
        assertEquals("Scenario A", reloaded.lessonDraft.traps.single().scenario)

        collector.cancel()
    }
}
