package com.example

import android.content.Context
import android.content.Intent
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.ImportedSourceResult
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.PdfFailureReason
import com.example.domain.importer.PdfInspector
import com.example.ui.screens.buildOpenPdfExternalIntent
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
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
import java.io.ByteArrayOutputStream
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PdfViewerAndInspectorTest {

    private lateinit var context: Context
    private lateinit var db: SaliganDatabase
    private lateinit var storage: OfflinePageStorage
    private lateinit var repo: SaliganRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        runCatching { PDFBoxResourceLoader.init(context) }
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
    fun pdfImportCopiesFileIntoAppPrivateStorage() = runBlocking {
        val pdfBytes = buildPdfBytes(
            listOf("Article II Section 1 of the 1987 Philippine Constitution affirms democratic sovereignty.")
        )
        val result = repo.importSourceFile(
            fileName = "Consti_Review.pdf",
            mimeType = "application/pdf",
            bytes = pdfBytes
        ).getOrThrow()

        assertTrue(result is ImportedSourceResult.StoredSource)
        val entity = (result as ImportedSourceResult.StoredSource).entity
        val storedFile = repo.importedSourceFileFor(entity.fileName)

        assertNotNull(storedFile)
        assertTrue(storedFile!!.exists())
        assertTrue(storedFile.canonicalPath.startsWith(context.filesDir.canonicalPath))
        assertArrayEquals(pdfBytes, storedFile.readBytes())
    }

    @Test
    fun inspectorDistinguishesTextPdfFromScannedPdf() {
        val textFile = File(context.cacheDir, "text_reviewer.pdf")
        textFile.writeBytes(
            buildPdfBytes(
                listOf("The Philippine Teachers Professionalization Act of 1994 is Republic Act No. 7836.")
            )
        )
        val textInspection = PdfInspector.inspectForViewer(
            file = textFile,
            context = context,
            verifyWithPdfRenderer = false
        )
        assertNull(textInspection.failureReason)
        assertTrue(textInspection.canRenderInApp)
        assertFalse(textInspection.isScanned)
        assertEquals(1, textInspection.pageCount)
        assertNull(textInspection.scannedNotice)

        val scannedFile = File(context.cacheDir, "scanned_reviewer.pdf")
        scannedFile.writeBytes(buildPdfBytes(listOf("", "")))
        val scannedInspection = PdfInspector.inspectForViewer(
            file = scannedFile,
            context = context,
            verifyWithPdfRenderer = false
        )
        assertNull(scannedInspection.failureReason)
        assertTrue(scannedInspection.canRenderInApp)
        assertTrue(scannedInspection.isScanned)
        assertEquals(2, scannedInspection.pageCount)
        assertTrue(scannedInspection.scannedNotice?.contains("Scanned PDF detected") == true)
    }

    @Test
    fun inspectorReportsEncryptedCorruptAndMissingPdfMessages() {
        val encryptedFile = File(context.cacheDir, "locked.pdf")
        encryptedFile.writeBytes(buildEncryptedPdfBytes())
        val encryptedInspection = PdfInspector.inspectForViewer(
            file = encryptedFile,
            context = context,
            verifyWithPdfRenderer = false
        )
        assertEquals(PdfFailureReason.ENCRYPTED, encryptedInspection.failureReason)
        assertFalse(encryptedInspection.canRenderInApp)
        assertTrue(encryptedInspection.failureReason!!.userMessage.contains("encrypted", ignoreCase = true))

        val corruptFile = File(context.cacheDir, "corrupt.pdf")
        corruptFile.writeBytes("%PDF-1.4\nNOT_VALID_XREF_DATA".toByteArray())
        val corruptInspection = PdfInspector.inspectForViewer(
            file = corruptFile,
            context = context,
            verifyWithPdfRenderer = true
        )
        assertEquals(PdfFailureReason.CORRUPT, corruptInspection.failureReason)
        assertFalse(corruptInspection.canRenderInApp)
        assertTrue(corruptInspection.failureReason!!.userMessage.contains("corrupt", ignoreCase = true))

        val missingFile = File(context.cacheDir, "does_not_exist.pdf")
        if (missingFile.exists()) missingFile.delete()
        val missingInspection = PdfInspector.inspectForViewer(
            file = missingFile,
            context = context,
            verifyWithPdfRenderer = false
        )
        assertEquals(PdfFailureReason.MISSING, missingInspection.failureReason)
    }

    @Test
    fun openWithAnotherAppBuildsFileProviderPdfIntent() {
        val fileName = storage.buildImportedFileName("pdf", 1_700_000_000_000L)
        val file = storage.importedFileFor(fileName)!!
        file.writeBytes(buildPdfBytes(listOf("Sample external open test.")))

        val chooser = buildOpenPdfExternalIntent(context, file)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)

        @Suppress("DEPRECATION")
        val targetIntent = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertNotNull(targetIntent)
        assertEquals(Intent.ACTION_VIEW, targetIntent!!.action)
        assertEquals("application/pdf", targetIntent.type)
        assertTrue(targetIntent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertTrue(targetIntent.data?.toString()?.contains(".fileprovider") == true)
    }

    private fun buildPdfBytes(pageTexts: List<String>): ByteArray {
        val out = ByteArrayOutputStream()
        PDDocument().use { doc ->
            pageTexts.forEach { text ->
                val page = PDPage()
                doc.addPage(page)
                if (text.isNotBlank()) {
                    PDPageContentStream(doc, page).use { stream ->
                        stream.beginText()
                        stream.setFont(PDType1Font.HELVETICA, 12f)
                        stream.newLineAtOffset(50f, 700f)
                        stream.showText(text)
                        stream.endText()
                    }
                }
            }
            doc.save(out)
        }
        return out.toByteArray()
    }

    private fun buildEncryptedPdfBytes(): ByteArray {
        val out = ByteArrayOutputStream()
        PDDocument().use { doc ->
            doc.addPage(PDPage())
            val policy = StandardProtectionPolicy("ownerpass", "userpass", AccessPermission())
            policy.encryptionKeyLength = 128
            doc.protect(policy)
            doc.save(out)
        }
        return out.toByteArray()
    }
}
