package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.ImportedSourceResult
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.BackupValidationResult
import com.example.domain.importer.SaliganContentImporter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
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
