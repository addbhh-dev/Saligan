package com.example

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedSourceType
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.SourceStudyGenerator
import com.example.domain.importer.SourceTextExtractor
import com.example.domain.importer.StudyChunkJsonClient
import com.example.domain.model.ReviewStatus
import com.example.ui.viewmodel.ContentReviewFilter
import com.example.ui.viewmodel.CustomContentEditorMode
import com.example.ui.viewmodel.CustomContentUiState
import com.example.ui.viewmodel.CustomContentViewModel
import com.example.ui.viewmodel.SourcesUiState
import com.example.ui.viewmodel.SourcesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NeedsReviewQueueAndPasteTextTest {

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

    private suspend fun awaitSourcesState(
        vm: SourcesViewModel,
        predicate: (SourcesUiState) -> Boolean
    ): SourcesUiState = withTimeout(5000) {
        while (!predicate(vm.uiState.value)) {
            shadowOf(Looper.getMainLooper()).idle()
            delay(15)
        }
        vm.uiState.value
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

    private fun sampleStudyJson(): String = """
        {
          "lesson": {
            "title": "Code of Ethics for Professional Teachers",
            "component": "Professional Education",
            "subject": "Teaching Profession",
            "tosTopic": "RA 7836 and Teacher Ethics",
            "code": "ETH1",
            "summary": "Core duties of professional teachers toward learners and the community.",
            "overview": "Teachers uphold dignity, fairness, and continuous professional growth.",
            "estimatedMinutes": 10,
            "sections": [
              {
                "heading": "Key ideas",
                "bulletPoints": [
                  "Teachers must treat every learner with fairness and respect.",
                  "Professional competence requires lifelong learning."
                ]
              }
            ],
            "keyTerms": [
              { "term": "RA 7836", "definition": "Philippine Teachers Professionalization Act of 1994." }
            ],
            "boardTips": [
              "Prioritize learner welfare and due process in situational items."
            ]
          },
          "questions": [
            {
              "stem": "Under the Code of Ethics, how should a teacher handle confidential learner records?",
              "choices": [
                "Post student grades publicly on social media",
                "Keep learner information strictly confidential",
                "Share counseling notes with uninvolved neighbors",
                "Sell class lists to private tutoring centers"
              ],
              "correctIndex": 1,
              "choiceRationales": [
                "Publicly posting learner grades on social media violates student privacy and ethics.",
                "Teachers are bound to respect the confidentiality of learner records.",
                "Uninvolved parties have no right to counseling records.",
                "Commercializing student data or class records breaches ethical standards of the teaching profession."
              ],
              "sourceEvidence": "Teachers must treat every learner with fairness and keep learner records confidential.",
              "difficulty": "INTERMEDIATE",
              "cognitiveLevel": "APPLY",
              "competencyCode": "PE-ETH-01"
            },
            {
              "stem": "Which statute established the licensure examination for professional teachers in the Philippines?",
              "choices": [
                "Republic Act 7836",
                "Republic Act 9003",
                "Republic Act 8749",
                "Republic Act 10175"
              ],
              "correctIndex": 0,
              "choiceRationales": [
                "RA 7836 is the Philippine Teachers Professionalization Act of 1994.",
                "RA 9003 is the Ecological Solid Waste Management Act rather than a teaching law.",
                "RA 8749 is the Philippine Clean Air Act of 1999 rather than teacher licensure.",
                "RA 10175 is the Cybercrime Prevention Act of 2012 covering online offenses."
              ],
              "sourceEvidence": "RA 7836 governs professionalization and licensure of teachers.",
              "difficulty": "FOUNDATIONAL",
              "cognitiveLevel": "REMEMBER",
              "competencyCode": "PE-ETH-02"
            }
          ]
        }
    """.trimIndent()

    @Test
    fun directPastedTextImportExtractsGeneratesPendingItemsAndSurvivesBackupRestore() = runBlocking {
        val generator = SourceStudyGenerator(
            aiClient = StudyChunkJsonClient { sampleStudyJson() },
            clock = { 1_700_000_001_000L }
        )
        val sourcesVm = SourcesViewModel(
            repository = repo,
            sourceTextExtractor = SourceTextExtractor(),
            sourceStudyGenerator = generator
        )
        val collector = launch(Dispatchers.Main.immediate) { sourcesVm.uiState.collect {} }

        val initialText = "RA 7836 governs professionalization and licensure of teachers.\n" +
            "Teachers must treat every learner with fairness."

        sourcesVm.importPastedTextAndExtract(
            title = "Teacher Ethics Notes",
            rawText = initialText
        )

        val previewState = awaitSourcesState(sourcesVm) { it.extractedPreview != null }
        assertEquals(1, previewState.importedSources.size)
        val savedSource = previewState.importedSources.single()
        assertEquals(ImportedSourceType.TEXT.name, savedSource.sourceType)
        assertEquals("Teacher Ethics Notes", savedSource.title)

        // User edits extracted text in preview before generating
        sourcesVm.updateExtractedPageText(
            pageNumber = 1,
            newText = initialText + " and keep learner records confidential."
        )
        sourcesVm.generateReviewerFromPreview()

        val generatedState = awaitSourcesState(sourcesVm) {
            it.generationSummary != null && it.importedLessons.size == 1 && it.importedQuestions.size == 2
        }
        assertEquals(1, generatedState.pendingLessonsCount)
        assertEquals(2, generatedState.pendingQuestionsCount)
        assertEquals(3, generatedState.pendingTotalCount)

        // Generated lesson & questions stay out of live catalog until approved
        val genLesson = generatedState.importedLessons.single()
        assertEquals(ReviewStatus.PENDING, CustomContentCodec.lessonReviewStatus(genLesson))
        assertNull(SaliganContentCatalog.findTopic(genLesson.id))
        assertTrue(generatedState.importedQuestions.all { SaliganContentCatalog.findQuestion(it.id) == null })

        // Direct one-click pasted-text generate also stores a TEXT source cleanly
        sourcesVm.dismissGenerationSummary()
        sourcesVm.importPastedTextAndGenerate(
            title = "",
            rawText = initialText + " and keep learner records confidential."
        )
        val afterSecondPaste = awaitSourcesState(sourcesVm) { it.importedSources.size == 2 }
        assertTrue(afterSecondPaste.importedSources.all { it.sourceType == ImportedSourceType.TEXT.name })

        // Backup & restore round-trip preserves TEXT sources and non-approved lesson/question statuses
        val backupJson = repo.exportAllDataJson()
        repo.observeImportedSources().first().forEach { src ->
            db.saliganDao().deleteImportedSourceById(src.id)
        }
        db.saliganDao().deleteImportedLessonById(genLesson.id)
        repo.syncCustomContentCache()
        assertEquals(0, repo.observeImportedSources().first().size)
        assertEquals(0, repo.observeImportedLessons().first().size)

        repo.importAllDataJson(backupJson)
        val restoredSources = repo.observeImportedSources().first()
        assertEquals(2, restoredSources.size)
        assertTrue(restoredSources.all { it.sourceType == ImportedSourceType.TEXT.name })
        val restoredLesson = repo.observeImportedLessons().first().single()
        assertEquals(ReviewStatus.PENDING, CustomContentCodec.lessonReviewStatus(restoredLesson))
        assertNull(SaliganContentCatalog.findTopic(restoredLesson.id))

        collector.cancel()
    }

    @Test
    fun needsReviewQueueFiltersByStatusAndPerformsBulkApproveAndReject() = runBlocking {
        val generator = SourceStudyGenerator(
            aiClient = StudyChunkJsonClient { sampleStudyJson() },
            clock = { 1_700_000_002_000L }
        )
        val sourcesVm = SourcesViewModel(
            repository = repo,
            sourceTextExtractor = SourceTextExtractor(),
            sourceStudyGenerator = generator
        )
        val collector = launch(Dispatchers.Main.immediate) { sourcesVm.uiState.collect {} }

        sourcesVm.importPastedTextAndGenerate(
            title = "RA 7836 Notes",
            rawText = "RA 7836 governs professionalization and licensure of teachers. " +
                "Teachers must treat every learner with fairness and keep learner records confidential."
        )

        val generatedState = awaitSourcesState(sourcesVm) {
            it.importedLessons.size == 1 && it.importedQuestions.size == 2
        }
        val lesson = generatedState.importedLessons.single()
        val questions = generatedState.importedQuestions

        // Open Needs-Review Queue on Pending filter
        sourcesVm.dismissGenerationSummary()
        sourcesVm.openNeedsReviewQueue(ContentReviewFilter.PENDING)
        val pendingQueueState = awaitSourcesState(sourcesVm) {
            it.showNeedsReviewQueue &&
                it.queueFilter == ContentReviewFilter.PENDING &&
                it.queueLessons.size == 1 &&
                it.queueQuestions.size == 2
        }
        assertEquals(3, pendingQueueState.pendingTotalCount)

        // Select 1 question and bulk-reject it
        val firstQuestion = questions.first()
        val secondQuestion = questions.last()
        sourcesVm.toggleQueueQuestionSelection(firstQuestion.id)
        awaitSourcesState(sourcesVm) { it.selectedQueueTotalCount == 1 }
        sourcesVm.bulkUpdateSelectedReviewStatus(ReviewStatus.REJECTED)

        val afterReject = awaitSourcesState(sourcesVm) {
            it.rejectedTotalCount == 1 && it.pendingTotalCount == 2
        }
        assertEquals(1, afterReject.queueLessons.size)
        assertEquals(1, afterReject.queueQuestions.size)

        // Switch queue filter to Rejected and verify rejected item is shown there
        sourcesVm.selectQueueFilter(ContentReviewFilter.REJECTED)
        val rejectedQueue = awaitSourcesState(sourcesVm) {
            it.queueFilter == ContentReviewFilter.REJECTED &&
                it.queueQuestions.map { q -> q.id } == listOf(firstQuestion.id)
        }
        assertEquals(0, rejectedQueue.queueLessons.size)
        assertNull(SaliganContentCatalog.findQuestion(firstQuestion.id))

        // Switch back to Pending, select all remaining items, and bulk-approve
        sourcesVm.selectQueueFilter(ContentReviewFilter.PENDING)
        awaitSourcesState(sourcesVm) { it.queueFilter == ContentReviewFilter.PENDING }
        sourcesVm.selectAllInQueue()
        awaitSourcesState(sourcesVm) { it.selectedQueueTotalCount == 2 }
        sourcesVm.bulkUpdateSelectedReviewStatus(ReviewStatus.APPROVED)

        val afterBulkApprove = awaitSourcesState(sourcesVm) {
            it.approvedTotalCount == 2 && it.pendingTotalCount == 0
        }
        assertEquals(0, afterBulkApprove.queueLessons.size)
        assertEquals(0, afterBulkApprove.queueQuestions.size)

        // Approved lesson & second question are now live in SaliganContentCatalog; rejected question remains excluded
        assertNotNull(SaliganContentCatalog.findTopic(lesson.id))
        assertNotNull(SaliganContentCatalog.findQuestion(secondQuestion.id))
        assertNull(SaliganContentCatalog.findQuestion(firstQuestion.id))

        // Main Sources filter chips filter view cleanly
        sourcesVm.dismissNeedsReviewQueue()
        sourcesVm.selectContentReviewFilter(ContentReviewFilter.REJECTED)
        val filteredMain = awaitSourcesState(sourcesVm) {
            it.contentReviewFilter == ContentReviewFilter.REJECTED
        }
        assertEquals(0, filteredMain.filteredImportedLessons.size)
        assertEquals(listOf(firstQuestion.id), filteredMain.filteredImportedQuestions.map { it.id })
        assertEquals(1, filteredMain.importedLessons.size)
        assertEquals(2, filteredMain.importedQuestions.size)

        collector.cancel()
    }

    @Test
    fun editBeforeApprovePreservesPendingUntilApprovedForLessonsAndQuestions() = runBlocking {
        val generator = SourceStudyGenerator(
            aiClient = StudyChunkJsonClient { sampleStudyJson() },
            clock = { 1_700_000_003_000L }
        )
        val sourcesVm = SourcesViewModel(
            repository = repo,
            sourceTextExtractor = SourceTextExtractor(),
            sourceStudyGenerator = generator
        )
        val editorVm = CustomContentViewModel(repo)
        val sourcesCollector = launch(Dispatchers.Main.immediate) { sourcesVm.uiState.collect {} }
        val editorCollector = launch(Dispatchers.Main.immediate) { editorVm.uiState.collect {} }

        sourcesVm.importPastedTextAndGenerate(
            title = "Ethics Handout",
            rawText = "RA 7836 governs professionalization and licensure of teachers. " +
                "Teachers must treat every learner with fairness and keep learner records confidential."
        )
        val seeded = awaitSourcesState(sourcesVm) {
            it.importedLessons.size == 1 && it.importedQuestions.size == 2
        }
        val pendingLesson = seeded.importedLessons.single()
        val pendingQuestion = seeded.importedQuestions.first()

        // 1. Edit pending lesson without approving -> stays PENDING and hidden from catalog
        editorVm.editLesson(pendingLesson)
        val loadedLesson = awaitEditorState(editorVm) {
            it.editorMode == CustomContentEditorMode.LESSON_EDITOR &&
                it.lessonDraft.id == pendingLesson.id
        }
        assertEquals(ReviewStatus.PENDING, loadedLesson.lessonDraft.reviewStatus)

        editorVm.updateLessonTitle("Code of Ethics for Teachers (Edited)")
        editorVm.saveLessonDraft()
        awaitEditorState(editorVm) { it.completedExitMessage != null }
        editorVm.consumeCompletedExitMessage()

        val updatedLesson = awaitSourcesState(sourcesVm) {
            it.importedLessons.singleOrNull()?.title == "Code of Ethics for Teachers (Edited)"
        }.importedLessons.single()
        assertEquals(ReviewStatus.PENDING, CustomContentCodec.lessonReviewStatus(updatedLesson))
        assertNull(SaliganContentCatalog.findTopic(updatedLesson.id))

        // 2. Edit and approve lesson -> moves to APPROVED and enters live catalog
        editorVm.editLesson(updatedLesson)
        awaitEditorState(editorVm) {
            it.editorMode == CustomContentEditorMode.LESSON_EDITOR &&
                it.lessonDraft.title == "Code of Ethics for Teachers (Edited)"
        }
        editorVm.updateLessonTitle("Code of Ethics for Teachers (Approved)")
        editorVm.saveAndApproveLessonDraft()
        awaitEditorState(editorVm) { it.completedExitMessage != null }
        editorVm.consumeCompletedExitMessage()

        val approvedLesson = awaitSourcesState(sourcesVm) {
            it.importedLessons.singleOrNull()?.title == "Code of Ethics for Teachers (Approved)"
        }.importedLessons.single()
        assertEquals(ReviewStatus.APPROVED, CustomContentCodec.lessonReviewStatus(approvedLesson))
        assertEquals(
            "Code of Ethics for Teachers (Approved)",
            SaliganContentCatalog.findTopic(approvedLesson.id)?.title
        )

        // 3. Edit pending question without approving -> stays PENDING
        editorVm.editQuestion(pendingQuestion)
        val loadedQuestion = awaitEditorState(editorVm) {
            it.editorMode == CustomContentEditorMode.QUESTION_EDITOR &&
                it.questionDraft.editingId == pendingQuestion.id
        }
        assertEquals(ReviewStatus.PENDING, loadedQuestion.questionDraft.reviewStatus)

        editorVm.updateQuestionStem("Edited stem: How should a teacher protect learner records under RA 7836?")
        editorVm.saveQuestionDraft()
        awaitEditorState(editorVm) { it.completedExitMessage != null }
        editorVm.consumeCompletedExitMessage()

        val stillPendingQuestion = awaitSourcesState(sourcesVm) { state ->
            state.importedQuestions.any {
                it.id == pendingQuestion.id && it.stem.startsWith("Edited stem:")
            }
        }.importedQuestions.first { it.id == pendingQuestion.id }
        assertEquals(ReviewStatus.PENDING.name, stillPendingQuestion.reviewStatus)
        assertNull(SaliganContentCatalog.findQuestion(stillPendingQuestion.id))

        // 4. Edit and approve question -> moves to APPROVED and enters live catalog
        editorVm.editQuestion(stillPendingQuestion)
        awaitEditorState(editorVm) {
            it.editorMode == CustomContentEditorMode.QUESTION_EDITOR &&
                it.questionDraft.editingId == stillPendingQuestion.id
        }
        editorVm.saveAndApproveQuestionDraft()
        awaitEditorState(editorVm) { it.completedExitMessage != null }
        editorVm.consumeCompletedExitMessage()

        val approvedQuestion = awaitSourcesState(sourcesVm) { state ->
            state.importedQuestions.any {
                it.id == pendingQuestion.id && it.reviewStatus == ReviewStatus.APPROVED.name
            }
        }.importedQuestions.first { it.id == pendingQuestion.id }
        assertEquals(ReviewStatus.APPROVED.name, approvedQuestion.reviewStatus)
        assertEquals(
            ReviewStatus.APPROVED,
            SaliganContentCatalog.findQuestion(approvedQuestion.id)?.reviewStatus
        )

        sourcesCollector.cancel()
        editorCollector.cancel()
    }
}
