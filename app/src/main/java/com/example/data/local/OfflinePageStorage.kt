package com.example.data.local

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.util.Base64
import android.webkit.WebView
import com.example.domain.ScannableTextClip
import com.example.domain.WebScannableTextFormatter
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

    private val videosDir: File
        get() = File(appContext.filesDir, "saligan_videos").apply { mkdirs() }

    private val stagedTextDir: File
        get() = File(appContext.filesDir, "saligan_staged_text").apply { mkdirs() }

    private val deepSynthesisDir: File
        get() = File(appContext.filesDir, "saligan_deep_synthesis").apply { mkdirs() }

    fun deepSynthesisFileFor(topicId: String): File? {
        val safeId = topicId.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80)
        if (safeId.isBlank()) return null
        return safeResolve(deepSynthesisDir, "deep_${safeId}.json")
    }

    fun loadDeepSynthesisJson(topicId: String): String? {
        val file = deepSynthesisFileFor(topicId) ?: return null
        if (!file.exists() || !file.isFile) return null
        return runCatching { file.readText(Charsets.UTF_8).takeIf { it.isNotBlank() } }.getOrNull()
    }

    fun saveDeepSynthesisJson(topicId: String, json: String): Boolean {
        val file = deepSynthesisFileFor(topicId) ?: return false
        return runCatching {
            file.writeText(json, Charsets.UTF_8)
            true
        }.getOrDefault(false)
    }

    fun deleteDeepSynthesisJson(topicId: String) {
        deepSynthesisFileFor(topicId)?.let { file ->
            if (file.exists()) file.delete()
        }
    }

    fun archiveFileFor(fileName: String): File? = safeResolve(archivesDir, fileName)

    fun pdfFileFor(fileName: String): File? = safeResolve(pdfsDir, fileName)

    fun importedFileFor(fileName: String): File? = safeResolve(importedDir, fileName)

    fun videoFileFor(fileName: String): File? = safeResolve(videosDir, fileName)

    fun buildArchiveFileName(linkId: Long): String = "link_${linkId}.mht"

    fun buildPdfFileName(prefixId: Long, timestamp: Long): String = "source_pdf_${prefixId}_${timestamp}.pdf"

    fun buildImportedFileName(extension: String, timestamp: Long = System.currentTimeMillis()): String {
        val safeExt = extension.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "bin" }
        val nonce = (System.nanoTime() % 100000L).let { if (it < 0) -it else it }
        return "imported_${timestamp}_${nonce}.$safeExt"
    }

    fun buildVideoFileName(videoId: String, extension: String = "mp4"): String {
        val safeId = videoId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(48).ifBlank { "vid" }
        val safeExt = extension.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "mp4" }
        return "video_${safeId}.$safeExt"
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

    fun videoExists(fileName: String?): Boolean {
        if (fileName.isNullOrBlank()) return false
        val file = videoFileFor(fileName) ?: return false
        return file.exists() && file.length() > 0L
    }

    fun videoFileSizeBytes(fileName: String?): Long {
        if (fileName.isNullOrBlank()) return 0L
        val file = videoFileFor(fileName) ?: return 0L
        return if (file.exists() && file.isFile) file.length() else 0L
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

    fun deleteVideoFile(fileName: String?) {
        if (fileName.isNullOrBlank()) return
        videoFileFor(fileName)?.let { file ->
            if (file.exists()) file.delete()
        }
        videoFileFor("$fileName.tmp")?.let { tmp ->
            if (tmp.exists()) tmp.delete()
        }
    }

    fun stagedTextFileFor(linkId: Long): File? =
        safeResolve(stagedTextDir, "staged_text_${linkId}.json")

    fun loadStagedClips(linkId: Long): List<ScannableTextClip> {
        val file = stagedTextFileFor(linkId) ?: return emptyList()
        if (!file.exists() || !file.isFile) return emptyList()
        val raw = runCatching { file.readText(Charsets.UTF_8) }.getOrNull()
        return WebScannableTextFormatter.decodeClipsJson(raw)
    }

    fun saveStagedClips(linkId: Long, clips: List<ScannableTextClip>) {
        val file = stagedTextFileFor(linkId) ?: return
        if (clips.isEmpty()) {
            if (file.exists()) file.delete()
            return
        }
        runCatching {
            file.writeText(WebScannableTextFormatter.encodeClipsJson(clips), Charsets.UTF_8)
        }
    }

    fun clearStagedClips(linkId: Long) {
        stagedTextFileFor(linkId)?.let { file ->
            if (file.exists()) file.delete()
        }
    }

    fun totalStoredBytes(): Long {
        val archiveBytes = archivesDir.listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
        val pdfBytes = pdfsDir.listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
        val importedBytes = importedDir.listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
        val videoBytes = videosDir.listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
        return archiveBytes + pdfBytes + importedBytes + videoBytes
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
