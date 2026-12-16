package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.LinkOpenTarget
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.SaliganRepository
import com.example.domain.LinkUrlValidator
import com.example.domain.UrlValidationResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LinkedAppsTest {

    private lateinit var context: Context
    private lateinit var db: SaliganDatabase
    private lateinit var storage: OfflinePageStorage
    private lateinit var repo: SaliganRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        storage = OfflinePageStorage(context)
        repo = SaliganRepository(db.saliganDao(), storage)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun validatorAllowsOnlyHttpAndHttps() {
        assertTrue(LinkUrlValidator.validate("https://www.officialgazette.gov.ph") is UrlValidationResult.Valid)
        assertTrue(LinkUrlValidator.validate("http://example.com/let-reviewer") is UrlValidationResult.Valid)

        assertFalse(LinkUrlValidator.isSafeWebUrl("javascript:alert(1)"))
        assertFalse(LinkUrlValidator.isSafeWebUrl("file:///etc/passwd"))
        assertFalse(LinkUrlValidator.isSafeWebUrl("content://com.example/data"))
        assertFalse(LinkUrlValidator.isSafeWebUrl("data:text/html,<h1>Hi</h1>"))
        assertFalse(LinkUrlValidator.isSafeWebUrl("intent://scan/#Intent;end"))
        assertFalse(LinkUrlValidator.isSafeWebUrl("https://"))
        assertFalse(LinkUrlValidator.isSafeWebUrl("example.com"))
    }

    @Test
    fun linkedAppsCrudReorderAndBackupRoundTripWork() = runBlocking {
        val firstId = repo.addLinkedApp(
            title = "Official Gazette",
            url = "https://www.officialgazette.gov.ph",
            openIn = LinkOpenTarget.IN_SALIGAN
        ).getOrThrow()
        val secondId = repo.addLinkedApp(
            title = "PRC LET Portal",
            url = "https://www.prc.gov.ph",
            openIn = LinkOpenTarget.BROWSER
        ).getOrThrow()

        var list = repo.observeLinkedApps().first()
        assertEquals(listOf("Official Gazette", "PRC LET Portal"), list.map { it.title })

        // Reorder second link up
        repo.moveLinkedApp(secondId, moveUp = true)
        list = repo.observeLinkedApps().first()
        assertEquals(listOf("PRC LET Portal", "Official Gazette"), list.map { it.title })

        // Write simulated .mht archive and .pdf into confined storage
        val archiveName = storage.buildArchiveFileName(firstId)
        val archiveFile = storage.archiveFileFor(archiveName)!!
        archiveFile.writeText("From: <Saved by Saligan>\nSubject: Test MHT")
        repo.markLinkedAppArchiveSaved(firstId, archiveName, 1_700_000_000_000L)

        val pdfName = storage.buildPdfFileName(firstId, 1_700_000_000_000L)
        val pdfFile = storage.pdfFileFor(pdfName)!!
        pdfFile.writeBytes(byteArrayOf(0x25, 0x50, 0x44, 0x46))
        repo.addSavedPdf(
            linkedAppId = firstId,
            title = "1987 Constitution PDF",
            sourceUrl = "https://www.officialgazette.gov.ph",
            fileName = pdfName,
            pageCount = 2
        )

        val firstBeforeExport = repo.getLinkedAppByIdOnce(firstId)
        assertNotNull(firstBeforeExport)
        assertTrue(repo.hasOfflineArchive(firstBeforeExport!!))

        // Export JSON and verify links + offline copies survive into a fresh database
        val backupJson = repo.exportAllDataJson()

        val freshDb = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val freshRepo = SaliganRepository(freshDb.saliganDao(), storage)
        val importedCount = freshRepo.importAllDataJson(backupJson)
        assertTrue(importedCount >= 3)

        val restoredLinks = freshRepo.observeLinkedApps().first()
        assertEquals(2, restoredLinks.size)
        val restoredGazette = restoredLinks.first { it.title == "Official Gazette" }
        assertTrue(freshRepo.hasOfflineArchive(restoredGazette))

        val restoredPdfs = freshRepo.observeSavedPdfs().first()
        assertEquals(1, restoredPdfs.size)
        assertEquals("1987 Constitution PDF", restoredPdfs.first().title)
        assertTrue(storage.pdfExists(restoredPdfs.first().fileName))

        // Editing URL clears stale archive
        repo.updateLinkedApp(
            linkId = firstId,
            title = "Official Gazette Updated",
            url = "https://www.officialgazette.gov.ph/constitutions/",
            openIn = LinkOpenTarget.IN_SALIGAN
        ).getOrThrow()
        val updated = repo.getLinkedAppByIdOnce(firstId)!!
        assertNull(updated.archiveFileName)

        freshDb.close()
    }

    @Test
    fun perModeSubjectSelectionsPersistPerModeAndBackup() = runBlocking {
        val initial = repo.getSettingsOnce()
        assertEquals(emptySet<String>(), repo.selectedAreaIdsForMode(initial, com.example.domain.model.AssessmentMode.PRACTICE_DRILL))
        assertEquals(emptySet<String>(), repo.selectedAreaIdsForMode(initial, com.example.domain.model.AssessmentMode.TOPIC_QUIZ))
        assertEquals(
            SaliganContentCatalog.allBleptDomains.size,
            repo.selectedAreaIdsForMode(initial, com.example.domain.model.AssessmentMode.MOCK_EXAM).size
        )
        assertEquals(16, repo.selectedAreaIdsForMode(initial, com.example.domain.model.AssessmentMode.MOCK_EXAM).size)

        val practiceSet = setOf("dom_ge_a", "dom_pe_c")
        val quizSet = setOf("dom_ss_b", "dom_ge_b")
        val mockSet = setOf("dom_ge_b", "dom_pe_d", "dom_ss_e")

        // Also verify legacy topic/domain IDs normalize seamlessly
        repo.saveModeSelection(com.example.domain.model.AssessmentMode.PRACTICE_DRILL, setOf("top_ge_comm_lit", "top_pe_learning"))
        repo.saveModeSelection(com.example.domain.model.AssessmentMode.TOPIC_QUIZ, setOf("dom_geography", "top_ge_ethics"))
        repo.saveModeSelection(com.example.domain.model.AssessmentMode.MOCK_EXAM, setOf("top_ge_ph_history", "top_pe_assessment", "dom_philosophy"))

        val saved = repo.getSettingsOnce()
        assertEquals(practiceSet, repo.selectedAreaIdsForMode(saved, com.example.domain.model.AssessmentMode.PRACTICE_DRILL))
        assertEquals(quizSet, repo.selectedAreaIdsForMode(saved, com.example.domain.model.AssessmentMode.TOPIC_QUIZ))
        assertEquals(mockSet, repo.selectedAreaIdsForMode(saved, com.example.domain.model.AssessmentMode.MOCK_EXAM))

        val exported = repo.exportAllDataJson()
        val freshDb = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val freshRepo = SaliganRepository(freshDb.saliganDao(), storage)
        freshRepo.importAllDataJson(exported)

        val restored = freshRepo.getSettingsOnce()
        assertEquals(practiceSet, freshRepo.selectedAreaIdsForMode(restored, com.example.domain.model.AssessmentMode.PRACTICE_DRILL))
        assertEquals(quizSet, freshRepo.selectedAreaIdsForMode(restored, com.example.domain.model.AssessmentMode.TOPIC_QUIZ))
        assertEquals(mockSet, freshRepo.selectedAreaIdsForMode(restored, com.example.domain.model.AssessmentMode.MOCK_EXAM))
        freshDb.close()
    }

    @Test
    fun gurongPinoyEnsureIdempotentAndUsesInAppDefault() = runBlocking {
        val created = repo.ensureGurongPinoyLinkedApp()
        assertEquals(SaliganRepository.GURONG_PINOY_TITLE, created.title)
        assertEquals(SaliganRepository.GURONG_PINOY_URL, created.url)
        assertEquals(LinkOpenTarget.IN_SALIGAN.name, created.openIn)
        assertTrue(repo.isGurongPinoyLink(created))

        val secondCall = repo.ensureGurongPinoyLinkedApp()
        assertEquals(created.id, secondCall.id)

        val allLinks = repo.observeLinkedApps().first()
        assertEquals(1, allLinks.size)

        repo.updateLinkedApp(
            linkId = created.id,
            title = "Gurong Pinoy Portal",
            url = SaliganRepository.GURONG_PINOY_URL,
            openIn = LinkOpenTarget.BROWSER
        ).getOrThrow()

        val updated = repo.ensureGurongPinoyLinkedApp()
        assertEquals(created.id, updated.id)
        assertEquals("Gurong Pinoy Portal", updated.title)
        assertEquals(LinkOpenTarget.BROWSER.name, updated.openIn)
    }
}
