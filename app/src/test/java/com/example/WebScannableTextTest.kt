package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ImportedSourceType
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.SaliganRepository
import com.example.domain.ScannableTextClip
import com.example.domain.WebScannableTextFormatter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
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
class WebScannableTextTest {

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
        storage.clearStagedClips(77L)
        db.close()
    }

    @Test
    fun parsesJsResultAndNormalizesWhitespace() {
        assertNull(WebScannableTextFormatter.parseEvaluatedJsResult(null))
        assertNull(WebScannableTextFormatter.parseEvaluatedJsResult("null"))

        val payload = JSONObject().apply {
            put("title", "PPST Domains Reviewer")
            put("url", "https://gurongpinoy.com/ppst")
            put("text", "  Domain 1: Content Knowledge   \r\n\r\n\r\n\r\n   Domain 2: Learning Environment  ")
        }.toString()
        val quotedFromWebView = JSONObject.quote(payload)

        val parsed = WebScannableTextFormatter.parseEvaluatedJsResult(quotedFromWebView)
        assertNotNull(parsed)
        assertEquals("PPST Domains Reviewer", parsed!!.title)
        assertEquals("https://gurongpinoy.com/ppst", parsed.url)
        assertEquals("Domain 1: Content Knowledge\n\nDomain 2: Learning Environment", parsed.text)
    }

    @Test
    fun stagesClipsPersistentlyDeduplicatesAndSavesToSources() = runBlocking {
        val clip1 = ScannableTextClip(
            title = "Constitutional Commissions",
            url = "https://gurongpinoy.com/consti",
            text = "Article IX establishes the Civil Service Commission, COMELEC, and COA.",
            capturedAt = 1_700_000_000_000L
        )
        val (afterFirst, addedFirst) = WebScannableTextFormatter.appendClip(emptyList(), clip1)
        assertTrue(addedFirst)
        assertEquals(1, afterFirst.size)

        // Duplicate capture on same page does not duplicate
        val (afterDup, addedDup) = WebScannableTextFormatter.appendClip(afterFirst, clip1)
        assertFalse(addedDup)
        assertEquals(1, afterDup.size)

        // Second page appends cleanly
        val clip2 = ScannableTextClip(
            title = "R.A. 7836 Summary",
            url = "https://gurongpinoy.com/ra7836",
            text = "Philippine Teachers Professionalization Act of 1994.",
            capturedAt = 1_700_000_010_000L
        )
        val (afterSecond, addedSecond) = WebScannableTextFormatter.appendClip(afterDup, clip2)
        assertTrue(addedSecond)
        assertEquals(2, afterSecond.size)

        // Persist across reloads in OfflinePageStorage
        storage.saveStagedClips(77L, afterSecond)
        val reloaded = storage.loadStagedClips(77L)
        assertEquals(2, reloaded.size)
        assertEquals("Constitutional Commissions", reloaded[0].title)
        assertEquals("R.A. 7836 Summary", reloaded[1].title)

        // Save stored scannable text to Sources and clear staging
        val combined = WebScannableTextFormatter.formatCombinedDocument(reloaded)
        val suggestedTitle = WebScannableTextFormatter.suggestSourceTitle(reloaded, "Gurong Pinoy")
        assertEquals("Gurong Pinoy (2 pages)", suggestedTitle)

        val saved = repo.importPastedText(suggestedTitle, combined).getOrThrow()
        assertEquals(ImportedSourceType.TEXT.name, saved.sourceType)
        assertTrue(saved.extractedText.contains("Article IX establishes"))
        assertTrue(saved.extractedText.contains("Philippine Teachers Professionalization Act"))

        storage.clearStagedClips(77L)
        assertTrue(storage.loadStagedClips(77L).isEmpty())

        val sources = repo.observeImportedSources().first()
        assertEquals(1, sources.size)
        assertEquals("Gurong Pinoy (2 pages)", sources.first().title)
    }
}
