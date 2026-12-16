package com.example.domain.importer

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File
import java.io.FileInputStream

enum class PdfFailureReason(
    val title: String,
    val userMessage: String
) {
    MISSING(
        title = "PDF Not Found",
        userMessage = "This saved PDF file could not be found in the app's private storage."
    ),
    ENCRYPTED(
        title = "Encrypted PDF",
        userMessage = "This PDF is encrypted or password-protected and cannot be rendered inside Saligan. Use \"Open with another app\" to unlock and view it externally."
    ),
    CORRUPT(
        title = "Corrupt or Unreadable PDF",
        userMessage = "This PDF file appears corrupt, truncated, or damaged and could not be rendered. You can try \"Open with another app\" as a fallback."
    )
}

data class PdfInspectionResult(
    val pageCount: Int,
    val isScanned: Boolean,
    val sampledPages: Int,
    val extractedChars: Int,
    val failureReason: PdfFailureReason? = null
) {
    val canRenderInApp: Boolean get() = failureReason == null && pageCount > 0

    val scannedNotice: String?
        get() = if (canRenderInApp && isScanned) {
            "Scanned PDF detected ($pageCount ${if (pageCount == 1) "page" else "pages"}): pages contain images with little or no embedded text. Pinch or use zoom controls to read, or use Extract in Manage content to OCR."
        } else {
            null
        }
}

object PdfInspector {
    private const val MIN_CHARS_PER_PAGE_FOR_TEXT_PDF = 30
    private const val MAX_SAMPLE_PAGES = 5

    fun hasPdfHeader(file: File): Boolean {
        if (!file.exists() || !file.isFile || file.length() < 4L) return false
        return runCatching {
            val buffer = ByteArray(1024)
            val read = FileInputStream(file).use { it.read(buffer) }
            if (read < 4) return@runCatching false
            val headerSlice = String(buffer, 0, read, Charsets.ISO_8859_1)
            headerSlice.contains("%PDF-")
        }.getOrDefault(false)
    }

    fun inspectForViewer(
        file: File?,
        context: Context? = null,
        verifyWithPdfRenderer: Boolean = true
    ): PdfInspectionResult {
        if (file == null || !file.exists() || !file.isFile) {
            return PdfInspectionResult(
                pageCount = 0,
                isScanned = false,
                sampledPages = 0,
                extractedChars = 0,
                failureReason = PdfFailureReason.MISSING
            )
        }
        if (file.length() <= 0L || !hasPdfHeader(file)) {
            return PdfInspectionResult(
                pageCount = 0,
                isScanned = false,
                sampledPages = 0,
                extractedChars = 0,
                failureReason = PdfFailureReason.CORRUPT
            )
        }

        context?.applicationContext?.let { appCtx ->
            runCatching {
                if (!PDFBoxResourceLoader.isReady()) {
                    PDFBoxResourceLoader.init(appCtx)
                }
            }
        }

        var boxEncrypted = false
        var boxPageCount = 0
        var boxSampledPages = 0
        var boxChars = 0
        var boxFailed = false

        try {
            PDDocument.load(file, MemoryUsageSetting.setupTempFileOnly()).use { document ->
                if (document.isEncrypted) {
                    boxEncrypted = true
                } else {
                    boxPageCount = document.numberOfPages
                    if (boxPageCount > 0) {
                        val pagesToSample = minOf(boxPageCount, MAX_SAMPLE_PAGES)
                        val stripper = PDFTextStripper().apply {
                            sortByPosition = true
                            startPage = 1
                            endPage = pagesToSample
                        }
                        val text = runCatching { stripper.getText(document) }.getOrDefault("")
                        boxSampledPages = pagesToSample
                        boxChars = text.count { !it.isWhitespace() }
                    }
                }
            }
        } catch (_: InvalidPasswordException) {
            boxEncrypted = true
        } catch (t: Throwable) {
            if (t.message?.contains("password", ignoreCase = true) == true ||
                t.message?.contains("encrypt", ignoreCase = true) == true
            ) {
                boxEncrypted = true
            } else {
                boxFailed = true
            }
        }

        if (boxEncrypted) {
            return PdfInspectionResult(
                pageCount = 0,
                isScanned = false,
                sampledPages = 0,
                extractedChars = 0,
                failureReason = PdfFailureReason.ENCRYPTED
            )
        }

        if (!verifyWithPdfRenderer) {
            if (boxFailed || boxPageCount <= 0) {
                return PdfInspectionResult(
                    pageCount = 0,
                    isScanned = false,
                    sampledPages = 0,
                    extractedChars = 0,
                    failureReason = PdfFailureReason.CORRUPT
                )
            }
            val avgChars = if (boxSampledPages > 0) boxChars / boxSampledPages else 0
            return PdfInspectionResult(
                pageCount = boxPageCount,
                isScanned = avgChars < MIN_CHARS_PER_PAGE_FOR_TEXT_PDF,
                sampledPages = boxSampledPages,
                extractedChars = boxChars,
                failureReason = null
            )
        }

        var rendererPages = 0
        var rendererFailure: PdfFailureReason? = null
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        try {
            pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(pfd)
            rendererPages = renderer.pageCount
            if (rendererPages <= 0) {
                rendererFailure = PdfFailureReason.CORRUPT
            }
        } catch (_: SecurityException) {
            rendererFailure = PdfFailureReason.ENCRYPTED
        } catch (t: Throwable) {
            val msg = t.message.orEmpty()
            rendererFailure = if (
                msg.contains("password", ignoreCase = true) ||
                msg.contains("encrypt", ignoreCase = true)
            ) {
                PdfFailureReason.ENCRYPTED
            } else {
                PdfFailureReason.CORRUPT
            }
        } finally {
            runCatching { renderer?.close() }
            runCatching { pfd?.close() }
        }

        if (rendererFailure != null) {
            return PdfInspectionResult(
                pageCount = 0,
                isScanned = false,
                sampledPages = 0,
                extractedChars = 0,
                failureReason = rendererFailure
            )
        }

        val effectivePages = rendererPages.coerceAtLeast(boxPageCount)
        val isScanned = if (boxSampledPages > 0) {
            (boxChars / boxSampledPages) < MIN_CHARS_PER_PAGE_FOR_TEXT_PDF
        } else {
            // If PdfBox couldn't strip text even though PdfRenderer opened pages, treat text as absent.
            false
        }

        return PdfInspectionResult(
            pageCount = effectivePages,
            isScanned = isScanned,
            sampledPages = boxSampledPages,
            extractedChars = boxChars,
            failureReason = null
        )
    }

    fun inspectForImport(file: File?, context: Context? = null): PdfInspectionResult =
        inspectForViewer(file = file, context = context, verifyWithPdfRenderer = true)
}
