package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ImportedSourceType
import com.example.domain.importer.OcrRecognitionResult
import com.example.domain.importer.SourceTextExtractor
import com.example.domain.importer.TextOcrRunner
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SourceTextExtractorTest {

    @Test
    fun extractsPdfTextFiltersRepeatedHeadersAndChunksWithPageRanges() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PDFBoxResourceLoader.init(context)
        val pdfFile = File.createTempFile("saligan_test_", ".pdf", context.cacheDir)
        try {
            PDDocument().use { doc ->
                val p1Words = (1..120).joinToString(" ") { "constitution$it" }
                val p2Words = (1..120).joinToString(" ") { "suffrage$it" }
                val p3Words = (1..120).joinToString(" ") { "education$it" }
                addPdfPage(doc, listOf("Saligan Reviewer Header", p1Words))
                addPdfPage(doc, listOf("Saligan Reviewer Header", p2Words))
                addPdfPage(doc, listOf("Saligan Reviewer Header", p3Words))
                doc.save(pdfFile)
            }

            val extractor = SourceTextExtractor(
                context = context,
                ocrRunner = TextOcrRunner { OcrRecognitionResult("", null) },
                targetWordsPerChunk = 180
            )
            val result = extractor.extractFromFile(
                file = pdfFile,
                sourceName = "Consti_Notes.pdf",
                sourceType = ImportedSourceType.PDF
            ).getOrThrow()

            assertEquals(3, result.pages.size)
            assertTrue(result.removedRepeatedLines.any { it.contains("Saligan Reviewer Header") })
            assertTrue(result.chunks.size >= 2)
            assertEquals("Consti_Notes.pdf", result.chunks.first().sourceName)
            assertEquals(1, result.chunks.first().startPage)
            assertTrue(result.chunks.last().endPage == 3)
        } finally {
            pdfFile.delete()
        }
    }

    @Test
    fun dualPassOcrKeepsBitmapWithMoreRecognizedText() = runBlocking {
        val original = Bitmap.createBitmap(80, 40, Bitmap.Config.ARGB_8888)
        val runner = TextOcrRunner { bmp ->
            // Original has uniform pixels; preprocessed produces binarized pixels (white background),
            // or distinguish by instance identity against original.
            if (bmp === original) {
                OcrRecognitionResult("Short OCR", 0.50f)
            } else {
                OcrRecognitionResult("Much longer and clearer OCR text extracted from preprocessed bitmap", 0.92f)
            }
        }
        val extractor = SourceTextExtractor(ocrRunner = runner)
        val best = extractor.recognizeBestWithPreprocessing(original)
        assertTrue(best.text.contains("Much longer and clearer OCR text"))
        assertEquals(0.92f, best.averageConfidence ?: 0f, 0.01f)
        original.recycle()
    }

    @Test
    fun corruptAndBlankPdfReturnClearFailures() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val corruptFile = File.createTempFile("saligan_corrupt_", ".pdf", context.cacheDir)
        val blankFile = File.createTempFile("saligan_blank_", ".pdf", context.cacheDir)
        try {
            corruptFile.writeText("NOT_A_PDF_DOCUMENT")
            PDDocument().use { doc ->
                doc.addPage(PDPage())
                doc.save(blankFile)
            }

            val extractor = SourceTextExtractor(
                context = context,
                ocrRunner = TextOcrRunner { OcrRecognitionResult("", null) }
            )

            val corruptRes = extractor.extractFromFile(corruptFile, "Corrupt.pdf", ImportedSourceType.PDF)
            assertTrue(corruptRes.isFailure)

            val blankRes = extractor.extractFromFile(blankFile, "Blank.pdf", ImportedSourceType.PDF)
            assertTrue(blankRes.isFailure)
        } finally {
            corruptFile.delete()
            blankFile.delete()
        }
    }

    private fun addPdfPage(doc: PDDocument, lines: List<String>) {
        val page = PDPage()
        doc.addPage(page)
        PDPageContentStream(doc, page).use { stream ->
            stream.beginText()
            stream.setFont(PDType1Font.HELVETICA, 10f)
            stream.newLineAtOffset(40f, 740f)
            lines.forEach { line ->
                // Split long lines so text stays within page bounds cleanly
                line.chunked(90).forEach { segment ->
                    stream.showText(segment)
                    stream.newLineAtOffset(0f, -14f)
                }
            }
            stream.endText()
        }
    }
}
