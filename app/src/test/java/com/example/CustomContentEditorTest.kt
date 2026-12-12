package com.example

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.local.TopicProgressEntity
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.CustomContentCodec
import com.example.domain.model.BleptComponent
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.ui.viewmodel.CustomContentEditorMode
import com.example.ui.viewmodel.CustomContentUiState
import com.example.ui.viewmodel.CustomContentViewModel
import com.example.ui.viewmodel.ImportedContentDeleteTarget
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
import org.junit.Assert.assertNotEquals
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
class CustomContentEditorTest {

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

    @Test
    fun perChoiceRationaleCodecRoundTripsAndFallsBackCleanly() {
        val input = listOf(
            "Option A confuses the Malolos Constitution.",
            "Article XIV guarantees academic freedom in higher education.",
            "Option C refers to executive orders.",
            "Option D is an unrelated local ordinance."
        )
        val formatted = CustomContentCodec.formatPerChoiceRationales(input, correctIndex = 1)
        assertEquals(
            "[A] Option A confuses the Malolos Constitution.\n" +
                "[B - Correct] Article XIV guarantees academic freedom in higher education.\n" +
                "[C] Option C refers to executive orders.\n" +
                "[D] Option D is an unrelated local ordinance.",
            formatted
        )

        val parsed = CustomContentCodec.parsePerChoiceRationales(formatted, correctIndex = 1)
        assertEquals(input, parsed)

        val plainParsed = CustomContentCodec.parsePerChoiceRationales(
            rawRationale = "Single-paragraph rationale text.",
            correctIndex = 2
        )
        assertEquals(listOf("", "", "Single-paragraph rationale text.", ""), plainParsed)
    }

    @Test
    fun questionEditorLiveWarningsSaveDuplicateInEditorAndConfirmedDeleteViaSources() = runBlocking {
        val editorVm = CustomContentViewModel(repo)
        val sourcesVm = SourcesViewModel(repo)
        val editorCollector = launch(Dispatchers.Main.immediate) { editorVm.uiState.collect {} }
        val sourcesCollector = launch(Dispatchers.Main.immediate) { sourcesVm.uiState.collect {} }

        editorVm.startNewQuestion()
        editorVm.updateQuestionComponent(BleptComponent.GENERAL_EDUCATION)
        val genEdTopic = SaliganContentCatalog.findDomain("dom_ge_a")!!.topics.first()
        editorVm.selectQuestionSyllabusTopic(genEdTopic)
        editorVm.updateQuestionStem("Short stem")
        editorVm.updateQuestionChoice(0, "Only option A")
        editorVm.updateQuestionChoice(1, "All of the above")
        editorVm.updateQuestionCorrectIndex(1)

        // Live warnings reflect quality issues non-blockingly
        val earlyState = awaitEditorState(editorVm) { state ->
            state.editorMode == CustomContentEditorMode.QUESTION_EDITOR &&
                state.questionLiveWarnings.isNotEmpty()
        }
        val earlyWarnings = earlyState.questionLiveWarnings.map { it.reason }
        assertTrue(earlyWarnings.any { "Fewer than 4 choices" in it })
        assertTrue(earlyWarnings.any { "all/none of the above" in it })
        assertTrue(earlyWarnings.any { "under 6 words" in it })
        assertTrue(earlyWarnings.any { "Missing rationale" in it })

        // Saving is allowed anyway and triggers exit message back to Sources
        editorVm.saveQuestionDraft()
        awaitEditorState(editorVm) { it.completedExitMessage != null }
        editorVm.consumeCompletedExitMessage()

        val sourcesWithOne = awaitSourcesState(sourcesVm) { it.importedQuestions.size == 1 }
        val saved = sourcesWithOne.importedQuestions.single()
        assertEquals(genEdTopic.id, saved.topicId)
        assertEquals("dom_ge_a", saved.domainId)

        // Appears in catalog & Practice Hub area selection
        assertNotNull(SaliganContentCatalog.findQuestion(saved.id))
        assertTrue(
            SaliganContentCatalog.questionsForSelectedAreaIds(setOf(genEdTopic.id))
                .any { it.id == saved.id }
        )

        // Edit and add full 4 choices + 4 rationales -> clears quality warnings
        editorVm.editQuestion(saved)
        editorVm.updateQuestionStem("Which constitutional body audits all revenues and expenditures of government agencies?")
        editorVm.updateQuestionChoice(0, "Civil Service Commission")
        editorVm.updateQuestionChoice(1, "Commission on Audit")
        editorVm.updateQuestionChoice(2, "Commission on Elections")
        editorVm.updateQuestionChoice(3, "Office of the Ombudsman")
        editorVm.updateQuestionCorrectIndex(1)
        editorVm.updateQuestionRationale(0, "CSC oversees civil service personnel.")
        editorVm.updateQuestionRationale(1, "COA is mandated under Article IX-D to audit public funds.")
        editorVm.updateQuestionRationale(2, "COMELEC administers Philippine elections.")
        editorVm.updateQuestionRationale(3, "The Ombudsman investigates graft cases.")
        editorVm.updateQuestionDifficulty(QuestionDifficulty.BOARD_CHALLENGE)
        editorVm.updateQuestionReferenceHint("1987 Constitution Art. IX-D")
        editorVm.updateQuestionCompetencyCode("GE-01-COA")
        editorVm.updateQuestionCognitiveLevel(CognitiveLevel.UNDERSTAND)

        awaitEditorState(editorVm) {
            it.editorMode == CustomContentEditorMode.QUESTION_EDITOR &&
                it.questionLiveWarnings.isEmpty()
        }

        editorVm.saveQuestionDraft()
        awaitEditorState(editorVm) { it.completedExitMessage != null }
        editorVm.consumeCompletedExitMessage()

        val updated = awaitSourcesState(sourcesVm) {
            it.importedQuestions.singleOrNull()?.difficulty == QuestionDifficulty.BOARD_CHALLENGE.name
        }.importedQuestions.single()
        assertTrue(updated.rationale.contains("[B - Correct] COA is mandated"))
        assertEquals("GE-01-COA", updated.competencyCode)
        assertEquals(CognitiveLevel.UNDERSTAND.name, updated.cognitiveLevel)
        assertEquals(ReviewStatus.APPROVED.name, updated.reviewStatus)

        // Duplicate opens the Question Editor pre-filled as a new copy; saving adds second question
        editorVm.duplicateQuestion(updated)
        val dupEditorState = awaitEditorState(editorVm) {
            it.editorMode == CustomContentEditorMode.QUESTION_EDITOR &&
                it.questionDraft.editingId == null &&
                it.questionDraft.stem.endsWith("(Copy)")
        }
        assertEquals(updated.correctIndex, dupEditorState.questionDraft.correctIndex)
        assertEquals(
            "COA is mandated under Article IX-D to audit public funds.",
            dupEditorState.questionDraft.rationales[1]
        )

        editorVm.saveQuestionDraft()
        awaitEditorState(editorVm) { it.completedExitMessage != null }
        editorVm.consumeCompletedExitMessage()

        val afterDuplicate = awaitSourcesState(sourcesVm) { it.importedQuestions.size == 2 }.importedQuestions
        assertEquals(2, afterDuplicate.size)
        assertTrue(afterDuplicate.any { it.stem.endsWith("(Copy)") })

        // Delete requires confirmation dialog in Sources before removal
        val copyItem = afterDuplicate.first { it.id != updated.id }
        sourcesVm.requestDeleteImportedQuestion(copyItem)
        awaitSourcesState(sourcesVm) { it.pendingDeleteContent is ImportedContentDeleteTarget.Question }
        assertEquals(2, repo.observeImportedQuestions().first().size)

        sourcesVm.confirmDeleteImportedContent()
        awaitSourcesState(sourcesVm) { it.pendingDeleteContent == null && it.importedQuestions.size == 1 }
        assertNull(sourcesVm.uiState.value.pendingDeleteContent)
        assertEquals(1, repo.observeImportedQuestions().first().size)

        editorCollector.cancel()
        sourcesCollector.cancel()
    }

    @Test
    fun lessonEditorPrefillsThreeSectionsLinksCheckQuestionsDuplicatesAndSurvivesBackup() = runBlocking {
        // Seed user progress & built-in counts to ensure neither built-in content nor user progress is touched
        val builtInTopicCount = SaliganContentCatalog.builtInTopics.size
        val builtInQuestionCount = SaliganContentCatalog.builtInQuestions.size
        db.saliganDao().upsertTopicProgress(
            TopicProgressEntity(topicId = SaliganContentCatalog.builtInTopics.first().id, isReviewed = true)
        )

        val editorVm = CustomContentViewModel(repo)
        val sourcesVm = SourcesViewModel(repo)
        val editorCollector = launch(Dispatchers.Main.immediate) { editorVm.uiState.collect {} }
        val sourcesCollector = launch(Dispatchers.Main.immediate) { sourcesVm.uiState.collect {} }

        editorVm.startNewLesson()
        val openedLessonState = awaitEditorState(editorVm) {
            it.editorMode == CustomContentEditorMode.LESSON_EDITOR
        }

        val prefilledHeadings = openedLessonState.lessonDraft.sections.map { it.heading }
        assertEquals(
            listOf("Key ideas", "Classroom application", "Commonly confused with"),
            prefilledHeadings
        )
        assertEquals(0, openedLessonState.lessonLinkedCheckQuestionsCount)

        val lessonId = openedLessonState.lessonDraft.id
        editorVm.updateLessonTitle("Bicameralism in the 1987 Constitution")
        editorVm.updateLessonSummary("Structure and powers of the Philippine Congress.")
        editorVm.updateLessonOverview("Congress consists of the Senate and House of Representatives.")
        editorVm.updateLessonSectionBullet(0, 0, "The Senate has 24 nationally elected senators.")
        editorVm.updateLessonSectionBullet(1, 0, "Students role-play bill passage through both chambers.")
        editorVm.updateLessonSectionBullet(2, 0, "Confirmatory power belongs to CA, unlike House impeachment.")
        editorVm.addLessonKeyTerm()
        editorVm.updateLessonKeyTerm(0, "Bicameral", "Two-chamber legislative structure.")
        editorVm.addLessonBoardTip()
        editorVm.updateLessonBoardTip(0, "Revenue and tariff bills must originate in the House.")

        // Before 3 check questions, warning reflects linked count = 0
        awaitEditorState(editorVm) { state ->
            state.lessonLiveWarnings.any {
                "Fewer than 3 check questions linked to lesson (0)" in it.reason
            }
        }

        // "Add check question" from Lesson Editor pre-fills lesson's topicId and saves back into Lesson Editor
        editorVm.addCheckQuestionFromLessonEditor()
        val qModeState = awaitEditorState(editorVm) {
            it.editorMode == CustomContentEditorMode.QUESTION_EDITOR &&
                it.questionDraft.topicId == lessonId
        }
        assertTrue(qModeState.questionDraft.returnToLessonEditor)

        editorVm.updateQuestionStem("Where must all appropriation, revenue, or tariff bills originate under the 1987 Constitution?")
        editorVm.updateQuestionChoice(0, "Senate")
        editorVm.updateQuestionChoice(1, "House of Representatives")
        editorVm.updateQuestionChoice(2, "Department of Budget")
        editorVm.updateQuestionChoice(3, "Office of the President")
        editorVm.updateQuestionCorrectIndex(1)
        editorVm.updateQuestionRationale(0, "Senate concurs with amendments.")
        editorVm.updateQuestionRationale(1, "Article VI, Section 24 specifies the House.")
        editorVm.updateQuestionRationale(2, "DBM prepares the budget proposal.")
        editorVm.updateQuestionRationale(3, "The President signs or vetoes enrolled bills.")
        editorVm.saveQuestionDraft()

        // Returns to Lesson Editor with linked count incremented to 1 and no premature exit
        val returnedState = awaitEditorState(editorVm) {
            it.editorMode == CustomContentEditorMode.LESSON_EDITOR &&
                it.lessonLinkedCheckQuestionsCount == 1
        }
        assertEquals(1, returnedState.lessonLinkedCheckQuestionsCount)
        assertNull(returnedState.completedExitMessage)

        editorVm.saveLessonDraft()
        awaitEditorState(editorVm) { it.completedExitMessage != null }
        editorVm.consumeCompletedExitMessage()

        val savedLesson = awaitSourcesState(sourcesVm) { it.importedLessons.size == 1 }.importedLessons.single()

        // Duplicate module opens Lesson Editor pre-filled as a fresh copy
        editorVm.duplicateLesson(savedLesson)
        val dupLessonState = awaitEditorState(editorVm) {
            it.editorMode == CustomContentEditorMode.LESSON_EDITOR &&
                it.lessonDraft.isNew &&
                it.lessonDraft.title.endsWith("(Copy)")
        }
        assertNotEquals(savedLesson.id, dupLessonState.lessonDraft.id)
        assertEquals(3, dupLessonState.lessonDraft.sections.size)

        // Confirmed delete removes lesson from Sources only after confirmation
        sourcesVm.requestDeleteImportedLesson(savedLesson)
        val pendingDelete = awaitSourcesState(sourcesVm) {
            it.pendingDeleteContent is ImportedContentDeleteTarget.Lesson
        }.pendingDeleteContent as ImportedContentDeleteTarget.Lesson
        assertEquals(1, pendingDelete.linkedQuestionsCount)
        assertEquals(1, repo.observeImportedLessons().first().size)

        // Re-verify catalog & backup roundtrip before confirming delete
        assertEquals(builtInTopicCount + 1, SaliganContentCatalog.allTopics.size)
        assertEquals(builtInQuestionCount + 1, SaliganContentCatalog.allQuestions.size)
        assertEquals(1, SaliganContentCatalog.questionsForTopic(lessonId).size)

        val backupJson = repo.exportAllDataJson()
        sourcesVm.confirmDeleteImportedContent()
        awaitSourcesState(sourcesVm) { it.pendingDeleteContent == null && it.importedLessons.isEmpty() }

        val savedQId = repo.observeImportedQuestions().first().single().id
        db.saliganDao().deleteImportedQuestionById(savedQId)
        repo.syncCustomContentCache()
        assertEquals(0, repo.observeImportedQuestions().first().size)

        val restoredCount = repo.importAllDataJson(backupJson)
        assertTrue(restoredCount >= 2)
        assertEquals(1, repo.observeImportedLessons().first().size)
        assertEquals(1, repo.observeImportedQuestions().first().size)
        assertNotNull(SaliganContentCatalog.findTopic(lessonId))
        assertEquals(
            true,
            repo.observeTopicProgress(SaliganContentCatalog.builtInTopics.first().id).first()?.isReviewed
        )

        editorCollector.cancel()
        sourcesCollector.cancel()
    }
}
