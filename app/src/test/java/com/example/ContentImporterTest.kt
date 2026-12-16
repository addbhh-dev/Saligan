package com.example

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.ImportedSourceResult
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.BackupValidationResult
import com.example.domain.importer.SaliganContentImporter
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ContentImporterTest {

    private lateinit var context: Context
    private lateinit var db: SaliganDatabase
    private lateinit var storage: OfflinePageStorage
    private lateinit var repo: SaliganRepository

    @Before
    fun setUp() {
        SaliganContentCatalog.clearCustomContent()
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        storage = OfflinePageStorage(context)
        repo = SaliganRepository(db.saliganDao(), storage)
    }

    @After
    fun tearDown() {
        SaliganContentCatalog.clearCustomContent()
        db.close()
    }

    @Test
    fun invalidJsonReportsSpecificLineSyntaxError() {
        val brokenJson = """
            {
              "lessons": [
                { "id": "l1", "title": "Broken" }
              ,
            }
        """.trimIndent()

        val analysis = SaliganContentImporter.analyzeContentJson(
            rawJson = brokenJson,
            existingTopicIds = emptySet(),
            existingQuestionIds = emptySet()
        )
        assertTrue(analysis.fatalError?.startsWith("Not valid JSON (Line 5:") == true)

        val backupResult = SaliganContentImporter.analyzeBackupJson(brokenJson)
        assertTrue(backupResult is BackupValidationResult.Invalid)
        assertTrue((backupResult as BackupValidationResult.Invalid).message.startsWith("Not valid JSON (Line 5:"))
    }

    @Test
    fun missingChoicesReportsExactLineAndPartialImportSucceeds() = runBlocking {
        val json = """
            [
              {
                "id": "q_valid_1",
                "component": "General Education",
                "subject": "Purposive Communication",
                "tosTopic": "Expository Writing",
                "stem": "Which is the primary purpose of expository writing?",
                "choices": ["Entertain", "Inform or explain", "Persuade via emotion", "Narrate fiction"],
                "answerIndex": 1,
                "rationales": ["Wrong", "Correct: Expository writing explains clearly.", "Wrong", "Wrong"]
              },
              {
                "id": "q_missing_choices",
                "stem": "Question without choices field",
                "answerIndex": 0
              }
            ]
        """.trimIndent()

        // Verify line 12 is the opening '{' of q_missing_choices
        val analysis = repo.inspectContentImport(json)
        assertEquals(1, analysis.validQuestions.size)
        assertEquals(1, analysis.skippedItems.size)
        assertEquals("Line 12: missing field 'choices'", analysis.skippedItems.first().reason)

        val summary = repo.commitContentImport(analysis, replaceDuplicates = false)
        assertEquals(1, summary.importedQuestionsCount)
        assertEquals(1, summary.skippedItems.size)
        assertTrue(SaliganContentCatalog.findQuestion("q_valid_1") != null)
        assertTrue(SaliganContentCatalog.findQuestion("q_missing_choices") == null)
    }

    @Test
    fun objectWithLessonsCheckQuestionsAndKeyTermsImportsIntoCatalog() = runBlocking {
        val json = """
            {
              "lessons": [
                {
                  "id": "custom_lesson_rizal",
                  "component": "General Education",
                  "subject": "Life and Works of Rizal",
                  "tosTopic": "Noli Me Tangere",
                  "title": "Themes of Noli Me Tangere",
                  "content": "Rizal exposed colonial abuses in 19th-century Philippines.",
                  "keyTerms": [
                    { "term": "Crisostomo Ibarra", "definition": "Reformist protagonist returning from Europe." }
                  ],
                  "checkQuestions": [
                    {
                      "id": "custom_q_rizal_1",
                      "stem": "What was the social aim of Noli Me Tangere?",
                      "choices": ["Expose social cancer", "Promote trade", "Teach calculus", "Map oceans"],
                      "answerIndex": 0,
                      "rationales": "Noli diagnosed Philippine society's 'social cancer'."
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val analysis = repo.inspectContentImport(json)
        assertEquals(1, analysis.validLessons.size)
        assertEquals(1, analysis.validQuestions.size)
        assertEquals(0, analysis.skippedItems.size)

        val summary = repo.commitContentImport(analysis, replaceDuplicates = false)
        assertEquals(1, summary.importedLessonsCount)
        assertEquals(1, summary.importedQuestionsCount)

        val topic = SaliganContentCatalog.findTopic("custom_lesson_rizal")
        assertTrue(topic != null)
        assertEquals("Themes of Noli Me Tangere", topic?.title)
        assertEquals("Crisostomo Ibarra", topic?.keyTerms?.firstOrNull()?.term)

        val q = SaliganContentCatalog.findQuestion("custom_q_rizal_1")
        assertTrue(q != null)
        assertEquals("custom_lesson_rizal", q?.topicId)
    }

    @Test
    fun duplicateIdsCanBeSkippedOrReplaced() = runBlocking {
        val initialJson = """
            {
              "questions": [
                {
                  "id": "dup_q_1",
                  "stem": "Original stem",
                  "choices": ["A1", "B1", "C1", "D1"],
                  "answerIndex": 0,
                  "rationales": "Original rationale"
                }
              ]
            }
        """.trimIndent()

        repo.commitContentImport(repo.inspectContentImport(initialJson), replaceDuplicates = false)
        assertEquals("Original stem", SaliganContentCatalog.findQuestion("dup_q_1")?.stem)

        val updatedJson = """
            {
              "questions": [
                {
                  "id": "dup_q_1",
                  "stem": "Updated stem",
                  "choices": ["A2", "B2", "C2", "D2"],
                  "answerIndex": 2,
                  "rationales": "Updated rationale"
                }
              ]
            }
        """.trimIndent()

        val dupAnalysis = repo.inspectContentImport(updatedJson)
        assertEquals(1, dupAnalysis.duplicateCount)
        assertTrue("dup_q_1" in dupAnalysis.duplicateQuestionIds)

        // Skip duplicate
        val skipSummary = repo.commitContentImport(dupAnalysis, replaceDuplicates = false)
        assertEquals(0, skipSummary.importedQuestionsCount)
        assertEquals(1, skipSummary.skippedItems.size)
        assertEquals("Original stem", SaliganContentCatalog.findQuestion("dup_q_1")?.stem)

        // Replace duplicate
        val replaceSummary = repo.commitContentImport(dupAnalysis, replaceDuplicates = true)
        assertEquals(1, replaceSummary.importedQuestionsCount)
        assertEquals(1, replaceSummary.replacedCount)
        assertEquals("Updated stem", SaliganContentCatalog.findQuestion("dup_q_1")?.stem)
        assertEquals(2, SaliganContentCatalog.findQuestion("dup_q_1")?.correctIndex)
    }

    @Test
    fun autoDetectsBackupInContentImporterAndContentInBackupImporter() = runBlocking {
        val backupJson = repo.exportAllDataJson()
        val contentImporterCheck = repo.inspectContentImport(backupJson)
        assertTrue(contentImporterCheck.detectedAsBackup)
        assertFalse(contentImporterCheck.canImport)
        assertTrue(contentImporterCheck.fatalError?.contains("Restore app backup in Settings") == true)

        val contentJson = """
            {
              "questions": [
                {
                  "id": "q_auto_1",
                  "stem": "Sample",
                  "choices": ["A", "B"],
                  "answerIndex": 0
                }
              ]
            }
        """.trimIndent()

        val backupCheck = SaliganContentImporter.analyzeBackupJson(contentJson)
        assertTrue(backupCheck is BackupValidationResult.DetectedContentFile)
        assertTrue(
            (backupCheck as BackupValidationResult.DetectedContentFile).message.contains(
                "Import lessons/questions (JSON) in Sources"
            )
        )
    }

    @Test
    fun importsPdfAndDocxOfflineAndRoundTripsThroughBackup() = runBlocking {
        val pdfBytes = "%PDF-1.4\n%SaliganTest\n%%EOF".toByteArray()
        val pdfRes = repo.importSourceFile("Reviewer_Notes.pdf", "application/pdf", pdfBytes).getOrThrow()
        assertTrue(pdfRes is ImportedSourceResult.StoredSource)

        val docxBytes = buildMinimalDocxBytes("Philippine Constitution Article II\nSection 1 Sovereignty")
        val docxRes = repo.importSourceFile(
            "Consti_Summary.docx",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            docxBytes
        ).getOrThrow()
        assertTrue(docxRes is ImportedSourceResult.StoredSource)
        val storedDocx = (docxRes as ImportedSourceResult.StoredSource).entity
        assertTrue(storedDocx.extractedText.contains("Philippine Constitution Article II"))

        // Reject bogus non-PDF
        val invalidPdf = repo.importSourceFile("Fake.pdf", "application/pdf", "not a pdf".toByteArray())
        assertTrue(invalidPdf.isFailure)

        // Verify JSON picked through "Import source" routes to JsonDetected
        val jsonRes = repo.importSourceFile("study.json", "application/json", """{"questions":[]}""".toByteArray()).getOrThrow()
        assertTrue(jsonRes is ImportedSourceResult.JsonDetected)

        // Backup roundtrip restores imported sources too
        val exported = repo.exportAllDataJson()
        val freshDb = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val freshRepo = SaliganRepository(freshDb.saliganDao(), storage)
        freshRepo.importAllDataJson(exported)

        val restoredSources = freshRepo.observeImportedSources().first()
        assertEquals(2, restoredSources.size)
        freshDb.close()
    }

    @Test
    fun qualityCheckerFlagsQuestionIssuesWithoutBlockingImport() = runBlocking {
        val json = """
            {
              "questions": [
                {
                  "id": "q_short_choices",
                  "stem": "Short stem here?",
                  "choices": ["Alpha", "alpha.", "Lahat ng nabanggit"],
                  "answerIndex": 0
                },
                {
                  "id": "q_long_correct",
                  "stem": "Which constitutional principle establishes civilian supremacy over military authority?",
                  "choices": [
                    "Short A",
                    "Article II Section 3 explicitly declares civilian authority supreme over the military",
                    "Short C",
                    "Short D"
                  ],
                  "answerIndex": 1,
                  "rationales": [
                    "Incorrect A",
                    "Correct B"
                  ]
                },
                {
                  "id": "q_dup_stem_1",
                  "stem": "What is the primary purpose of taxation in a republic?",
                  "choices": ["Option One", "Option Two", "Option Three", "Option Four"],
                  "answerIndex": 2,
                  "rationales": ["[A] No", "[B] No", "[C - Correct] Yes", "[D] No"]
                },
                {
                  "id": "q_dup_stem_2",
                  "stem": "What is the primary purpose of taxation in a republic?",
                  "choices": ["Option One", "Option Two", "Option Three", "Option Four"],
                  "answerIndex": 2,
                  "rationales": ["[A] No", "[B] No", "[C - Correct] Yes", "[D] No"]
                },
                {
                  "id": "q_key_skew_5",
                  "stem": "Which body exercises legislative power under the 1987 Constitution?",
                  "choices": ["Executive", "Judiciary", "Congress", "COA"],
                  "answerIndex": 2,
                  "rationales": ["[A] No", "[B] No", "[C - Correct] Yes", "[D] No"]
                },
                {
                  "id": "q_key_skew_6",
                  "stem": "Which writ protects citizens against unlawful detention in the Philippines?",
                  "choices": ["Mandamus", "Quo Warranto", "Habeas Corpus", "Certiorari"],
                  "answerIndex": 2,
                  "rationales": ["[A] No", "[B] No", "[C - Correct] Yes", "[D] No"]
                },
                {
                  "id": "q_key_skew_7",
                  "stem": "Which economic term describes sustained general increases in price levels?",
                  "choices": ["Deflation", "Stagnation", "Inflation", "Recession"],
                  "answerIndex": 2,
                  "rationales": ["[A] No", "[B] No", "[C - Correct] Yes", "[D] No"]
                },
                {
                  "id": "q_key_skew_8",
                  "stem": "Which Filipino hero wrote the political essay La Indolencia de los Filipinos?",
                  "choices": ["Mabini", "Del Pilar", "Jose Rizal", "Bonifacio"],
                  "answerIndex": 2,
                  "rationales": ["[A] No", "[B] No", "[C - Correct] Yes", "[D] No"]
                }
              ]
            }
        """.trimIndent()

        val analysis = repo.inspectContentImport(json)
        assertTrue(analysis.canImport)
        assertEquals(8, analysis.validQuestions.size)
        assertEquals(0, analysis.skippedItems.size)

        val q1Warnings = analysis.qualityWarnings.filter { it.label == "q_short_choices" }.map { it.reason }
        assertTrue(q1Warnings.any { "Fewer than 4 choices" in it })
        assertTrue(q1Warnings.any { "duplicate" in it.lowercase() })
        assertTrue(q1Warnings.any { "all/none of the above" in it.lowercase() })
        assertTrue(q1Warnings.any { "Missing rationale" in it })
        assertTrue(q1Warnings.any { "under 6 words" in it })

        val q2Warnings = analysis.qualityWarnings.filter { it.label == "q_long_correct" }.map { it.reason }
        assertTrue(q2Warnings.any { "longer than distractors" in it })
        assertTrue(q2Warnings.any { "Fewer per-choice rationale lines" in it })

        val dupStemWarnings = analysis.qualityWarnings.filter { it.label == "q_dup_stem_2" }.map { it.reason }
        assertTrue(dupStemWarnings.any { "Duplicate question stem" in it })

        val batchSkewWarnings = analysis.qualityWarnings.filter { it.label == "Answer key (C)" }.map { it.reason }
        assertTrue(batchSkewWarnings.any { "over 40%" in it })
    }

    @Test
    fun qualityCheckerFlagsLessonIssuesAndPassesCompleteLesson() = runBlocking {
        val json = """
            {
              "lessons": [
                {
                  "id": "lesson_incomplete",
                  "title": "Incomplete Lesson",
                  "content": {
                    "overview": "Basic overview only.",
                    "sections": [
                      { "heading": "Overview", "bulletPoints": ["Point 1"] }
                    ]
                  },
                  "checkQuestions": [
                    {
                      "id": "q_inc_1",
                      "stem": "Which option best applies this basic overview in practice?",
                      "choices": ["Option A", "Option B", "Option C", "Option D"],
                      "answerIndex": 0,
                      "rationales": ["[A] Yes", "[B] No", "[C] No", "[D] No"]
                    }
                  ]
                },
                {
                  "id": "lesson_complete",
                  "title": "Complete Lesson",
                  "content": {
                    "overview": "Thorough overview.",
                    "sections": [
                      { "heading": "Classroom Application & Scenario", "bulletPoints": ["Use case"] },
                      { "heading": "Federalism vs Unitary System", "bulletPoints": ["Comparison"] }
                    ]
                  },
                  "keyTerms": [
                    { "term": "Federalism", "definition": "Power shared between national and regional governments." }
                  ],
                  "boardTips": ["Compare Philippine 1987 unitary provisions carefully."],
                  "checkQuestions": [
                    {
                      "id": "q_comp_1",
                      "stem": "First full question stem with at least six words?",
                      "choices": ["Choice A", "Choice B", "Choice C", "Choice D"],
                      "answerIndex": 0,
                      "rationales": ["[A] Ok", "[B] No", "[C] No", "[D] No"]
                    },
                    {
                      "id": "q_comp_2",
                      "stem": "Second full question stem with at least six words?",
                      "choices": ["Choice A", "Choice B", "Choice C", "Choice D"],
                      "answerIndex": 1,
                      "rationales": ["[A] No", "[B] Ok", "[C] No", "[D] No"]
                    },
                    {
                      "id": "q_comp_3",
                      "stem": "Third full question stem with at least six words?",
                      "choices": ["Choice A", "Choice B", "Choice C", "Choice D"],
                      "answerIndex": 2,
                      "rationales": ["[A] No", "[B] No", "[C] Ok", "[D] No"]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val analysis = repo.inspectContentImport(json)
        assertTrue(analysis.canImport)

        val incompleteWarnings = analysis.qualityWarnings.filter { it.label == "Incomplete Lesson" }.map { it.reason }
        assertEquals(5, incompleteWarnings.size)

        val completeWarnings = analysis.qualityWarnings.filter { it.label == "Complete Lesson" }
        assertTrue(completeWarnings.isEmpty())
    }

    @Test
    fun pastedMarkdownFencedAndFlexibleJsonLoadsInPracticeTab() = runBlocking {
        val pastedAiResponse = """
            Here is your BLEPT practice drill:
            ```json
            {
              "quiz": [
                {
                  "domain": "The Teaching Profession",
                  "question": "Under RA 7836, which agency regulates the licensure of professional teachers in the Philippines?",
                  "options": {
                    "A": "CHED",
                    "B": "PRC Board for Professional Teachers",
                    "C": "DepEd",
                    "D": "TESDA"
                  },
                  "correctAnswer": "B",
                  "explanation": "RA 7836 mandates the Board for Professional Teachers under PRC to oversee licensure."
                },
                {
                  "subject": "Custom Unlisted Subject Name",
                  "question": "Which article of the 1987 Constitution enshrines the Bill of Rights?",
                  "optionA": "Article I",
                  "optionB": "Article II",
                  "optionC": "Article III",
                  "optionD": "Article IV",
                  "answer": "Article III"
                }
              ]
            }
            ```
        """.trimIndent()

        val analysis = repo.inspectContentImport(pastedAiResponse)
        assertTrue("Expected valid analysis, fatalError=${analysis.fatalError}", analysis.canImport)
        assertEquals(2, analysis.validQuestions.size)
        assertEquals(0, analysis.skippedItems.size)

        val summary = repo.commitContentImport(analysis, replaceDuplicates = false)
        assertEquals(2, summary.importedQuestionsCount)

        // Both imported questions appear in SaliganContentCatalog and map to valid BLEPT domains
        val imported = SaliganContentCatalog.importedApprovedQuestions
        assertEquals(2, imported.size)
        val validDomainIds = SaliganContentCatalog.allBleptDomains.map { it.id }.toSet()
        assertTrue(imported.all { it.domainId in validDomainIds })
        assertTrue(imported.any { it.domainId == "dom_pe_a" })

        // Empty selection in Practice Hub includes imported questions (no longer returns emptyList)
        val defaultPracticePool = SaliganContentCatalog.questionsForSelectedAreaIds(emptySet())
        assertTrue(defaultPracticePool.containsAll(imported))

        // AssessmentViewModel exposes imported count and launches drills/quizzes directly on imported items
        val vm = AssessmentViewModel(repo)
        val hubJob = launch(Dispatchers.Main.immediate) { vm.hubState.collect {} }
        val sessionJob = launch(Dispatchers.Main.immediate) { vm.sessionState.collect {} }

        withTimeout(5_000) {
            while (vm.hubState.value.importedQuestionsCount != 2) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
        }
        assertEquals(2, vm.hubState.value.importedQuestionsCount)

        vm.startPracticeDrill(selectedAreaIds = emptySet(), onlyImported = true, itemCount = 15)
        withTimeout(5_000) {
            while (!vm.sessionState.value.isActive) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
        }
        assertEquals(2, vm.sessionState.value.questions.size)
        assertTrue(vm.sessionState.value.questions.map { it.id }.containsAll(imported.map { it.id }))

        vm.startFocusedQuiz(selectedAreaIds = emptySet(), itemCount = 10, onlyImported = true)
        withTimeout(5_000) {
            while (vm.sessionState.value.mode != com.example.domain.model.AssessmentMode.TOPIC_QUIZ) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(15)
            }
        }
        assertEquals(2, vm.sessionState.value.questions.size)

        hubJob.cancel()
        sessionJob.cancel()
    }

    private fun buildMinimalDocxBytes(paragraphText: String): ByteArray {
        val lines = paragraphText.split("\n")
        val pXml = lines.joinToString("") { line ->
            "<w:p><w:r><w:t>$line</w:t></w:r></w:p>"
        }
        val docXml = """<?xml version="1.0" encoding="UTF-8"?>
            <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
              <w:body>$pXml</w:body>
            </w:document>
        """.trimIndent()

        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            zip.putNextEntry(ZipEntry("word/document.xml"))
            zip.write(docXml.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        return baos.toByteArray()
    }
}
