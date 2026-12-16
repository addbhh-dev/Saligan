package com.example

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.local.SourceFolderStore
import com.example.data.local.VideoLibraryStore
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.CustomContentCodec
import com.example.domain.model.BleptComponent
import com.example.domain.model.ReviewStatus
import com.example.media.VideoPlaybackManager
import com.example.ui.viewmodel.ContentReviewFilter
import com.example.ui.viewmodel.SourcesUiState
import com.example.ui.viewmodel.SourcesViewModel
import com.example.ui.viewmodel.VideosUiState
import com.example.ui.viewmodel.VideosViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FolderAndQuizBehaviorTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var context: Context
    private lateinit var db: SaliganDatabase
    private lateinit var folderStore: SourceFolderStore
    private lateinit var repo: SaliganRepository

    @Before
    fun setUp() {
        SaliganContentCatalog.clearCustomContent()
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        folderStore = SourceFolderStore(File(tempFolder.root, "folders.json"))
        repo = SaliganRepository(db.saliganDao(), OfflinePageStorage(context), folderStore)
    }

    @After
    fun tearDown() {
        SaliganContentCatalog.clearCustomContent()
        db.close()
    }

    private suspend fun awaitSourcesState(
        vm: SourcesViewModel,
        predicate: (SourcesUiState) -> Boolean
    ): SourcesUiState = withTimeout(5_000) {
        while (!predicate(vm.uiState.value)) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            delay(15)
        }
        vm.uiState.value
    }

    private suspend fun awaitVideosState(
        vm: VideosViewModel,
        predicate: (VideosUiState) -> Boolean
    ): VideosUiState = withTimeout(5_000) {
        while (!predicate(vm.uiState.value)) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            delay(15)
        }
        vm.uiState.value
    }

    @Test
    fun `blept component folder labels match the three required folder names`() {
        assertEquals("General Education", BleptComponent.GENERAL_EDUCATION.folderLabel())
        assertEquals("Professional Education", BleptComponent.PROFESSIONAL_EDUCATION.folderLabel())
        assertEquals("Specialization", BleptComponent.SOCIAL_STUDIES.folderLabel())
    }

    @Test
    fun `source folder store persists folder assignments across reloads`() {
        val file = File(tempFolder.root, "persisted_folders.json")
        val store = SourceFolderStore(file)
        store.setFolder("notes_gen.txt", BleptComponent.GENERAL_EDUCATION)
        store.setFolder("notes_prof.txt", BleptComponent.PROFESSIONAL_EDUCATION)
        store.setFolder("notes_spec.txt", BleptComponent.SOCIAL_STUDIES)

        val reloaded = SourceFolderStore(file)
        assertEquals(BleptComponent.GENERAL_EDUCATION, reloaded.folders.value["notes_gen.txt"])
        assertEquals(BleptComponent.PROFESSIONAL_EDUCATION, reloaded.folders.value["notes_prof.txt"])
        assertEquals(BleptComponent.SOCIAL_STUDIES, reloaded.folders.value["notes_spec.txt"])

        reloaded.removeFolder("notes_prof.txt")
        val reloadedAgain = SourceFolderStore(file)
        assertNull(reloadedAgain.folders.value["notes_prof.txt"])
    }

    @Test
    fun `sources viewmodel prompts for folder on upload, filters by folder, and filters pending vs approved`() = runBlocking {
        val vm = SourcesViewModel(repo, sourceFolderStore = folderStore)
        val collector = launch(Dispatchers.Main.immediate) { vm.uiState.collect {} }

        // Picking a text source without pre-selected folder opens pendingSourceUpload
        vm.handlePickedSourceFile(
            fileName = "philippine_history.txt",
            mimeType = "text/plain",
            bytes = "Katipunan and the Philippine Revolution study notes.".encodeToByteArray()
        )
        val withPrompt = awaitSourcesState(vm) { it.pendingSourceUpload != null }
        assertEquals("philippine_history.txt", withPrompt.pendingSourceUpload!!.fileName)

        // Confirm upload into Specialization folder
        vm.confirmPendingSourceUpload(BleptComponent.SOCIAL_STUDIES)
        val afterSpecUpload = awaitSourcesState(vm) {
            it.pendingSourceUpload == null && it.importedSources.size == 1
        }
        val specSource = afterSpecUpload.importedSources.first()
        assertEquals(BleptComponent.SOCIAL_STUDIES, afterSpecUpload.folderForSource(specSource))
        assertEquals(1, afterSpecUpload.countSourcesInFolder(BleptComponent.SOCIAL_STUDIES))
        assertEquals(0, afterSpecUpload.countSourcesInFolder(BleptComponent.GENERAL_EDUCATION))

        // Add a second source into General Education
        vm.handlePickedSourceFile(
            fileName = "grammar_drill.txt",
            mimeType = "text/plain",
            bytes = "Subject-verb agreement rules and exercises.".encodeToByteArray(),
            folder = BleptComponent.GENERAL_EDUCATION
        )
        val afterGenUpload = awaitSourcesState(vm) { it.importedSources.size == 2 }
        assertEquals(1, afterGenUpload.countSourcesInFolder(BleptComponent.GENERAL_EDUCATION))

        // Filtering by General Education shows only that folder's source
        vm.selectFolder(BleptComponent.GENERAL_EDUCATION)
        val genFiltered = awaitSourcesState(vm) { it.selectedFolder == BleptComponent.GENERAL_EDUCATION }
        assertEquals(1, genFiltered.folderFilteredImportedSources.size)
        assertTrue(genFiltered.folderFilteredImportedSources.first().title.contains("grammar", ignoreCase = true))

        // Insert a Pending lesson and an Approved question and verify Pending & Approved filtering
        val pendingLesson = CustomContentCodec.withLessonReviewStatus(
            ImportedLessonEntity(
                id = "l_pending",
                domainId = "ge_eng",
                componentName = "General Education",
                subjectName = "English",
                tosTopic = "Communication",
                code = "ENG1",
                title = "Purposive Communication Notes",
                summary = "Summary",
                overview = "Overview",
                sectionsJson = "[]",
                keyTermsJson = "[]",
                boardTipsJson = "[]"
            ),
            ReviewStatus.PENDING
        )
        repo.saveCustomLesson(pendingLesson)
        repo.saveCustomQuestion(
            ImportedQuestionEntity(
                id = "q_approved",
                domainId = "ge_eng",
                topicId = "l_pending",
                componentName = "General Education",
                subjectName = "English",
                tosTopic = "Communication",
                stem = "Which sentence shows correct subject-verb agreement?",
                choicesJson = "[\"They goes\",\"He go\",\"She runs\",\"We runs\"]",
                correctIndex = 2,
                rationale = "Singular third-person subject takes singular verb runs.",
                reviewStatus = ReviewStatus.APPROVED.name
            )
        )

        val withItems = awaitSourcesState(vm) { it.pendingTotalCount == 1 && it.approvedTotalCount == 1 }
        assertEquals(1, withItems.pendingTotalCount)
        assertEquals(1, withItems.approvedTotalCount)

        vm.selectContentReviewFilter(ContentReviewFilter.PENDING)
        val pendingOnly = awaitSourcesState(vm) { it.contentReviewFilter == ContentReviewFilter.PENDING }
        assertEquals(1, pendingOnly.filteredImportedLessons.size)
        assertEquals(0, pendingOnly.filteredImportedQuestions.size)

        vm.selectContentReviewFilter(ContentReviewFilter.APPROVED)
        val approvedOnly = awaitSourcesState(vm) { it.contentReviewFilter == ContentReviewFilter.APPROVED }
        assertEquals(0, approvedOnly.filteredImportedLessons.size)
        assertEquals(1, approvedOnly.filteredImportedQuestions.size)

        // Moving source to Professional Education updates folder counts immediately
        vm.selectFolder(null)
        vm.setSourceFolder(specSource, BleptComponent.PROFESSIONAL_EDUCATION)
        val movedState = awaitSourcesState(vm) {
            it.selectedFolder == null && it.countSourcesInFolder(BleptComponent.PROFESSIONAL_EDUCATION) == 1
        }
        assertNotNull(movedState)
        assertEquals(0, movedState.countSourcesInFolder(BleptComponent.SOCIAL_STUDIES))

        collector.cancel()
    }

    @Test
    fun `videos viewmodel stores local videos in chosen folder and tracks folder counts`() = runBlocking {
        val store = VideoLibraryStore(File(tempFolder.root, "videos_folders.json"))
        val playbackManager = VideoPlaybackManager(context, store)
        val vm = VideosViewModel(store, playbackManager)
        val collector = launch(Dispatchers.Main.immediate) { vm.uiState.collect {} }

        vm.addLocalVideo(
            uriString = "content://media/external/video/101",
            displayTitle = "GenEd_Math_Review.mp4",
            component = BleptComponent.GENERAL_EDUCATION,
            notes = "Algebra formulas"
        )
        vm.addLocalVideo(
            uriString = "content://media/external/video/102",
            displayTitle = "Spec_Asian_History.mp4",
            component = BleptComponent.SOCIAL_STUDIES,
            notes = "Asian civilizations"
        )

        val stateAll = awaitVideosState(vm) { it.allVideosCount == 2 }
        assertEquals(1, stateAll.folderCounts[BleptComponent.GENERAL_EDUCATION])
        assertEquals(0, stateAll.folderCounts[BleptComponent.PROFESSIONAL_EDUCATION])
        assertEquals(1, stateAll.folderCounts[BleptComponent.SOCIAL_STUDIES])

        vm.onSelectComponentFilter(BleptComponent.SOCIAL_STUDIES)
        val filtered = awaitVideosState(vm) { it.selectedComponentFilter == BleptComponent.SOCIAL_STUDIES }
        assertEquals(1, filtered.videos.size)
        assertEquals("Spec Asian History", filtered.videos.first().title)

        collector.cancel()
        playbackManager.disconnect()
    }
}
