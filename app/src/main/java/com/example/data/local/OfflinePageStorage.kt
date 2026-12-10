package com.example.data.local

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.util.Base64
import android.webkit.WebView
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil

data class PdfRenderResult(
    val success: Boolean,
    val pageCount: Int
)

class OfflinePageStorage(context: Context) {

    private val appContext = context.applicationContext

    private val archivesDir: File
        get() = File(appContext.filesDir, "saligan_archives").apply { mkdirs() }

    private val pdfsDir: File
        get() = File(appContext.filesDir, "saligan_pdfs").apply { mkdirs() }

    private val importedDir: File
        get() = File(appContext.filesDir, "saligan_imported").apply { mkdirs() }

    fun archiveFileFor(fileName: String): File? = safeResolve(archivesDir, fileName)

    fun pdfFileFor(fileName: String): File? = safeResolve(pdfsDir, fileName)

    fun importedFileFor(fileName: String): File? = safeResolve(importedDir, fileName)

    fun buildArchiveFileName(linkId: Long): String = "link_${linkId}.mht"

    fun buildPdfFileName(prefixId: Long, timestamp: Long): String = "source_pdf_${prefixId}_${timestamp}.pdf"

    fun buildImportedFileName(extension: String, timestamp: Long = System.currentTimeMillis()): String {
        val safeExt = extension.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "bin" }
        val nonce = (System.nanoTime() % 100000L).let { if (it < 0) -it else it }
        return "imported_${timestamp}_${nonce}.$safeExt"
    }

    fun archiveExists(fileName: String?): Boolean {
        if (fileName.isNullOrBlank()) return false
        val file = archiveFileFor(fileName) ?: return false
        return file.exists() && file.length() > 0L
    }

    fun pdfExists(fileName: String?): Boolean {
        if (fileName.isNullOrBlank()) return false
        val file = pdfFileFor(fileName) ?: return false
        return file.exists() && file.length() > 0L
    }

    fun importedExists(fileName: String?): Boolean {
        if (fileName.isNullOrBlank()) return false
        val file = importedFileFor(fileName) ?: return false
        return file.exists() && file.length() > 0L
    }

    fun saveImportedBytes(fileName: String, bytes: ByteArray): Boolean {
        val file = importedFileFor(fileName) ?: return false
        return runCatching {
            file.writeBytes(bytes)
            file.exists() && file.length() > 0L
        }.getOrDefault(false)
    }

    fun readArchiveBase64(fileName: String?): String? {
        if (fileName.isNullOrBlank()) return null
        val file = archiveFileFor(fileName) ?: return null
        if (!file.exists() || !file.isFile) return null
        return runCatching {
            Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
        }.getOrNull()
    }

    fun writeArchiveBase64(fileName: String, base64: String): Boolean {
        val file = archiveFileFor(fileName) ?: return false
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            file.writeBytes(bytes)
            true
        }.getOrDefault(false)
    }

    fun readPdfBase64(fileName: String?): String? {
        if (fileName.isNullOrBlank()) return null
        val file = pdfFileFor(fileName) ?: return null
        if (!file.exists() || !file.isFile) return null
        return runCatching {
            Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
        }.getOrNull()
    }

    fun writePdfBase64(fileName: String, base64: String): Boolean {
        val file = pdfFileFor(fileName) ?: return false
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            file.writeBytes(bytes)
            true
        }.getOrDefault(false)
    }

    fun readImportedBase64(fileName: String?): String? {
        if (fileName.isNullOrBlank()) return null
        val file = importedFileFor(fileName) ?: return null
        if (!file.exists() || !file.isFile) return null
        return runCatching {
            Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
        }.getOrNull()
    }

    fun writeImportedBase64(fileName: String, base64: String): Boolean {
        val file = importedFileFor(fileName) ?: return false
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            file.writeBytes(bytes)
            true
        }.getOrDefault(false)
    }

    fun deleteArchiveFile(fileName: String?) {
        if (fileName.isNullOrBlank()) return
        archiveFileFor(fileName)?.let { file ->
            if (file.exists()) file.delete()
        }
    }

    fun deletePdfFile(fileName: String?) {
        if (fileName.isNullOrBlank()) return
        pdfFileFor(fileName)?.let { file ->
            if (file.exists()) file.delete()
        }
    }

    fun deleteImportedFile(fileName: String?) {
        if (fileName.isNullOrBlank()) return
        importedFileFor(fileName)?.let { file ->
            if (file.exists()) file.delete()
        }
    }

    fun totalStoredBytes(): Long {
        val archiveBytes = archivesDir.listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
        val pdfBytes = pdfsDir.listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
        val importedBytes = importedDir.listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
        return archiveBytes + pdfBytes + importedBytes
    }

    fun writeWebViewAsPdf(webView: WebView, targetFile: File): PdfRenderResult {
        val viewWidth = webView.width.coerceAtLeast(1)
        @Suppress("DEPRECATION")
        val contentHeightPx = ((webView.contentHeight * webView.scale).toInt()).coerceAtLeast(webView.height.coerceAtLeast(1))

        val pageWidthPt = 595
        val pageHeightPt = 842
        val marginPt = 24f
        val printableWidthPt = pageWidthPt - (marginPt * 2)
        val printableHeightPt = pageHeightPt - (marginPt * 2)

        val scaleFactor = printableWidthPt / viewWidth.toFloat()
        val sliceHeightPx = (printableHeightPt / scaleFactor).coerceAtLeast(1f)
        val totalPages = ceil(contentHeightPx / sliceHeightPx).toInt().coerceIn(1, 30)

        val pdfDocument = PdfDocument()
        return try {
            for (pageIndex in 0 until totalPages) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidthPt, pageHeightPt, pageIndex + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas: Canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                val topPx = pageIndex * sliceHeightPx
                canvas.save()
                canvas.translate(marginPt, marginPt)
                canvas.clipRect(0f, 0f, printableWidthPt, printableHeightPt)
                canvas.scale(scaleFactor, scaleFactor)
                canvas.translate(0f, -topPx)
                webView.draw(canvas)
                canvas.restore()

                pdfDocument.finishPage(page)
            }

            FileOutputStream(targetFile).use { out ->
                pdfDocument.writeTo(out)
            }
            PdfRenderResult(success = targetFile.exists() && targetFile.length() > 0L, pageCount = totalPages)
        } catch (_: Exception) {
            if (targetFile.exists()) targetFile.delete()
            PdfRenderResult(success = false, pageCount = 0)
        } finally {
            pdfDocument.close()
        }
    }

    private fun safeResolve(baseDir: File, fileName: String): File? {
        if (fileName.isBlank() || fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            return null
        }
        val baseCanonical = baseDir.canonicalPath
        val target = File(baseDir, fileName)
        val targetCanonical = target.canonicalPath
        return if (targetCanonical.startsWith(baseCanonical + File.separator)) {
            target
        } else {
            null
        }
    }
}
