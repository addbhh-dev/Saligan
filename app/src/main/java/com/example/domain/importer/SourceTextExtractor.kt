package com.example.domain.importer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.example.data.local.ImportedSourceType
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.min
import kotlin.math.roundToInt

enum class PageExtractionMethod(val label: String) {
    PDF_TEXT("PDF Text"),
    OCR("OCR"),
    DOCX_XML("DOCX XML"),
    DOCX_MEDIA_OCR("DOCX Media OCR"),
    PLAIN_TEXT("Text")
}

data class ExtractedPage(
    val pageNumber: Int,
    val text: String,
    val method: PageExtractionMethod,
    val ocrConfidence: Float? = null
)

data class SourceTextChunk(
    val chunkIndex: Int,
    val sourceName: String,
    val startPage: Int,
    val endPage: Int,
    val pageNumbers: List<Int>,
    val text: String,
    val wordCount: Int,
    val averageOcrConfidence: Float? = null
) {
    val pageRangeLabel: String
        get() = when {
            pageNumbers.isEmpty() -> "p. 1"
            startPage == endPage -> "p. $startPage"
            else -> "pp. $startPage-$endPage"
        }
}

data class ExtractionProgress(
    val sourceName: String,
    val currentPage: Int,
    val totalPages: Int,
    val stageLabel: String
) {
    val fraction: Float
        get() = if (totalPages <= 0) 0f else (currentPage.toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)
}

data class SourceExtractionResult(
    val sourceName: String,
    val pages: List<ExtractedPage>,
    val chunks: List<SourceTextChunk>,
    val removedRepeatedLines: List<String>,
    val totalWordCount: Int,
    val overallOcrConfidence: Float?
)

data class OcrRecognitionResult(
    val text: String,
    val averageConfidence: Float?
)

fun interface TextOcrRunner {
    suspend fun recognize(bitmap: Bitmap): OcrRecognitionResult
}

class MlKitTextOcrRunner : TextOcrRunner {
    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    override suspend fun recognize(bitmap: Bitmap): OcrRecognitionResult {
        val image = InputImage.fromBitmap(bitmap, 0)
        val result: Text = suspendCancellableCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    if (cont.isActive) cont.resume(visionText)
                }
                .addOnFailureListener { error ->
                    if (cont.isActive) cont.resumeWithException(error)
                }
        }
        val confidences = mutableListOf<Float>()
        result.textBlocks.forEach { block ->
            block.lines.forEach { line ->
                line.elements.forEach { element ->
                    val conf = element.confidence
                    if (conf in 0f..1f) {
                        confidences += conf
                    }
                }
            }
        }
        val avgConfidence = if (confidences.isEmpty()) null else confidences.average().toFloat()
        return OcrRecognitionResult(
            text = result.text.trim(),
            averageConfidence = avgConfidence
        )
    }
}

/**
 * Universal extractor for PDFs, DOCX files, images (JPG/PNG/etc.), and plain text.
 * - Images: runs ML Kit OCR on both original and preprocessed bitmaps, keeping whichever has more text.
 * - PDFs: extracts text via PdfBox first; if a page has < 30 non-whitespace chars, renders via PdfRenderer and OCRs.
 * - DOCX: parses paragraphs + tables in word/document.xml and OCRs embedded images in word/media/.
 * - Strips repeated headers/footers/watermarks appearing on >50% of pages.
 * - Produces ~1,800-word chunks with source name and page numbers/ranges.
 */
class SourceTextExtractor(
    context: Context? = null,
    private val ocrRunner: TextOcrRunner = MlKitTextOcrRunner(),
    private val targetWordsPerChunk: Int = DEFAULT_CHUNK_WORDS,
    private val minPdfCharsBeforeOcr: Int = DEFAULT_MIN_PDF_CHARS
) {
    private val appContext: Context? = context?.applicationContext

    suspend fun extractFromFile(
        file: File,
        sourceName: String,
        sourceType: ImportedSourceType,
        cropMarginsPercent: Float = 0f,
        onProgress: (ExtractionProgress) -> Unit = {}
    ): Result<SourceExtractionResult> = withContext(Dispatchers.IO) {
        try {
            currentCoroutineContext().ensureActive()
            if (!file.exists() || !file.isFile || file.length() <= 0L) {
                return@withContext Result.failure(
                    IllegalArgumentException("Source file '$sourceName' could not be found or is empty.")
                )
            }

            val rawPages = when (sourceType) {
                ImportedSourceType.PDF -> extractPdfPages(file, sourceName, cropMarginsPercent, onProgress)
                ImportedSourceType.DOCX -> extractDocxPages(file, sourceName, cropMarginsPercent, onProgress)
                ImportedSourceType.IMAGE -> extractImagePages(file, sourceName, cropMarginsPercent, onProgress)
                ImportedSourceType.TEXT -> {
                    onProgress(
                        ExtractionProgress(
                            sourceName = sourceName,
                            currentPage = 1,
                            totalPages = 1,
                            stageLabel = "Preparing pasted text & notes"
                        )
                    )
                    val fileText = file.readText(Charsets.UTF_8).trim()
                    if (fileText.isEmpty()) {
                        throw IllegalArgumentException("No readable text found in '$sourceName'.")
                    }
                    parseSavedPagesOrSplit(fileText)
                }
                ImportedSourceType.JSON -> return@withContext Result.failure(
                    IllegalArgumentException("JSON files already contain structured study items.")
                )
            }

            finalizeExtractedPages(
                sourceName = sourceName,
                rawPages = rawPages,
                onProgress = onProgress
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: OutOfMemoryError) {
            System.gc()
            Result.failure(
                IllegalStateException("'$sourceName' is too large to process in available memory.", e)
            )
        } catch (e: Throwable) {
            Result.failure(
                IllegalStateException(
                    e.message?.takeIf { it.isNotBlank() }
                        ?: "Could not extract readable text from '$sourceName'.",
                    e
                )
            )
        }
    }

    suspend fun extractFromText(
        sourceName: String,
        rawText: String
    ): Result<SourceExtractionResult> = withContext(Dispatchers.Default) {
        try {
            currentCoroutineContext().ensureActive()
            val cleaned = rawText.trim()
            if (cleaned.isEmpty()) {
                return@withContext Result.failure(
                    IllegalArgumentException("No text available in '$sourceName'.")
                )
            }
            val parsedPages = parseSavedPagesOrSplit(cleaned)
            finalizeExtractedPages(
                sourceName = sourceName,
                rawPages = parsedPages,
                onProgress = {}
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(
                IllegalStateException(e.message ?: "Failed to prepare text chunks for '$sourceName'.", e)
            )
        }
    }

    private fun parseSavedPagesOrSplit(rawText: String): List<ExtractedPage> {
        val pageMarkerRegex = Regex("(?m)^=== Page (\\d+) ===\\s*$")
        val matches = pageMarkerRegex.findAll(rawText).toList()
        if (matches.isNotEmpty()) {
            val result = mutableListOf<ExtractedPage>()
            for (i in matches.indices) {
                val pageNum = matches[i].groupValues[1].toIntOrNull() ?: (i + 1)
                val bodyStart = matches[i].range.last + 1
                val bodyEnd = if (i + 1 < matches.size) matches[i + 1].range.first else rawText.length
                val body = rawText.substring(bodyStart, bodyEnd).trim()
                if (body.isNotEmpty()) {
                    result += ExtractedPage(
                        pageNumber = pageNum,
                        text = body,
                        method = PageExtractionMethod.PLAIN_TEXT
                    )
                }
            }
            if (result.isNotEmpty()) return result
        }
        val logicalPages = splitLongTextIntoLogicalPages(rawText, wordsPerPage = 450)
        return logicalPages.mapIndexed { idx, txt ->
            ExtractedPage(
                pageNumber = idx + 1,
                text = txt,
                method = PageExtractionMethod.PLAIN_TEXT
            )
        }
    }

    private suspend fun extractPdfPages(
        file: File,
        sourceName: String,
        cropMarginsPercent: Float,
        onProgress: (ExtractionProgress) -> Unit
    ): List<ExtractedPage> {
        appContext?.let { ctx ->
            runCatching {
                if (!PDFBoxResourceLoader.isReady()) {
                    PDFBoxResourceLoader.init(ctx)
                }
            }
        }

        val pages = mutableListOf<ExtractedPage>()
        var pdfDescriptor: ParcelFileDescriptor? = null
        var pdfRenderer: PdfRenderer? = null

        try {
            PDDocument.load(file, MemoryUsageSetting.setupTempFileOnly()).use { document ->
                if (document.isEncrypted) {
                    throw IllegalStateException("'$sourceName' is password-protected or encrypted.")
                }
                val totalPages = document.numberOfPages
                if (totalPages <= 0) {
                    throw IllegalStateException("'$sourceName' contains no pages.")
                }

                val stripper = PDFTextStripper().apply {
                    sortByPosition = true
                }

                for (pageNumber in 1..totalPages) {
                    currentCoroutineContext().ensureActive()
                    onProgress(
                        ExtractionProgress(
                            sourceName = sourceName,
                            currentPage = pageNumber,
                            totalPages = totalPages,
                            stageLabel = "Extracting PDF page $pageNumber of $totalPages"
                        )
                    )

                    stripper.startPage = pageNumber
                    stripper.endPage = pageNumber
                    val stripped = runCatching { stripper.getText(document).trim() }.getOrDefault("")
                    val nonWsCount = stripped.count { !it.isWhitespace() }

                    if (nonWsCount >= minPdfCharsBeforeOcr) {
                        pages += ExtractedPage(
                            pageNumber = pageNumber,
                            text = stripped,
                            method = PageExtractionMethod.PDF_TEXT,
                            ocrConfidence = null
                        )
                    } else {
                        onProgress(
                            ExtractionProgress(
                                sourceName = sourceName,
                                currentPage = pageNumber,
                                totalPages = totalPages,
                                stageLabel = "Running OCR on scanned PDF page $pageNumber of $totalPages"
                            )
                        )
                        if (pdfRenderer == null) {
                            pdfDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                            pdfRenderer = PdfRenderer(pdfDescriptor!!)
                        }
                        val renderer = pdfRenderer!!
                        val pageIdx = pageNumber - 1
                        val ocrResult = if (pageIdx in 0 until renderer.pageCount) {
                            renderPdfPageAndOcr(renderer, pageIdx, cropMarginsPercent)
                        } else {
                            OcrRecognitionResult("", null)
                        }

                        val chosenText = if (ocrResult.text.count { !it.isWhitespace() } > nonWsCount) {
                            ocrResult.text
                        } else {
                            stripped
                        }
                        pages += ExtractedPage(
                            pageNumber = pageNumber,
                            text = chosenText,
                            method = if (chosenText == ocrResult.text && ocrResult.text.isNotBlank()) {
                                PageExtractionMethod.OCR
                            } else {
                                PageExtractionMethod.PDF_TEXT
                            },
                            ocrConfidence = if (ocrResult.text.isNotBlank()) ocrResult.averageConfidence else null
                        )
                    }
                }
            }
        } finally {
            runCatching { pdfRenderer?.close() }
            runCatching { pdfDescriptor?.close() }
        }

        return pages
    }

    private suspend fun renderPdfPageAndOcr(
        renderer: PdfRenderer,
        pageIndex: Int,
        cropMarginsPercent: Float
    ): OcrRecognitionResult {
        var pageBitmap: Bitmap? = null
        return try {
            renderer.openPage(pageIndex).use { page ->
                val rawWidth = page.width.coerceAtLeast(1)
                val rawHeight = page.height.coerceAtLeast(1)
                val scale = min(
                    1600f / rawWidth.toFloat(),
                    2400f / rawHeight.toFloat()
                ).coerceIn(1f, 2.5f)
                val targetWidth = (rawWidth * scale).roundToInt().coerceIn(64, 1600)
                val targetHeight = (rawHeight * scale).roundToInt().coerceIn(64, 2400)

                pageBitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                Canvas(pageBitmap!!).drawColor(Color.WHITE)
                page.render(pageBitmap!!, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            }
            val rendered = pageBitmap ?: return OcrRecognitionResult("", null)
            recognizeBestWithPreprocessing(rendered, cropMarginsPercent)
        } finally {
            pageBitmap?.let { if (!it.isRecycled) it.recycle() }
        }
    }

    private suspend fun extractDocxPages(
        file: File,
        sourceName: String,
        cropMarginsPercent: Float,
        onProgress: (ExtractionProgress) -> Unit
    ): List<ExtractedPage> {
        onProgress(
            ExtractionProgress(
                sourceName = sourceName,
                currentPage = 1,
                totalPages = 1,
                stageLabel = "Reading DOCX paragraphs and tables"
            )
        )
        val docxData = FileInputStream(file).use { stream ->
            DocxTextExtractor.inspectDocxRich(stream, includeMediaImages = true)
        }.getOrElse { err ->
            throw IllegalStateException(
                "Could not read DOCX '$sourceName': ${err.message ?: "corrupt archive"}",
                err
            )
        }

        val xmlPages = docxData.pages
            .flatMap { rawPage -> splitLongTextIntoLogicalPages(rawPage, wordsPerPage = 450) }
            .filter { it.isNotBlank() }

        val resultPages = mutableListOf<ExtractedPage>()
        xmlPages.forEachIndexed { idx, txt ->
            resultPages += ExtractedPage(
                pageNumber = idx + 1,
                text = txt,
                method = PageExtractionMethod.DOCX_XML,
                ocrConfidence = null
            )
        }

        val totalSteps = (resultPages.size + docxData.mediaImages.size).coerceAtLeast(1)
        docxData.mediaImages.forEachIndexed { mediaIdx, media ->
            currentCoroutineContext().ensureActive()
            onProgress(
                ExtractionProgress(
                    sourceName = sourceName,
                    currentPage = resultPages.size + mediaIdx + 1,
                    totalPages = totalSteps,
                    stageLabel = "Running OCR on embedded image ${mediaIdx + 1} of ${docxData.mediaImages.size}"
                )
            )
            var decoded: Bitmap? = null
            try {
                decoded = ImagePreprocessor.decodeSampledBitmap(media.bytes, maxDimensionPx = 2048)
                if (decoded != null) {
                    val ocr = recognizeBestWithPreprocessing(decoded, cropMarginsPercent)
                    if (ocr.text.isNotBlank()) {
                        resultPages += ExtractedPage(
                            pageNumber = resultPages.size + 1,
                            text = ocr.text,
                            method = PageExtractionMethod.DOCX_MEDIA_OCR,
                            ocrConfidence = ocr.averageConfidence
                        )
                    }
                }
            } finally {
                decoded?.let { if (!it.isRecycled) it.recycle() }
            }
        }

        return resultPages
    }

    private suspend fun extractImagePages(
        file: File,
        sourceName: String,
        cropMarginsPercent: Float,
        onProgress: (ExtractionProgress) -> Unit
    ): List<ExtractedPage> {
        onProgress(
            ExtractionProgress(
                sourceName = sourceName,
                currentPage = 1,
                totalPages = 1,
                stageLabel = "Preprocessing and running OCR on image"
            )
        )
        var original: Bitmap? = null
        return try {
            original = ImagePreprocessor.decodeSampledBitmap(file, maxDimensionPx = 2048)
                ?: throw IllegalArgumentException("Could not decode image '$sourceName'.")
            val best = recognizeBestWithPreprocessing(original, cropMarginsPercent)
            listOf(
                ExtractedPage(
                    pageNumber = 1,
                    text = best.text,
                    method = PageExtractionMethod.OCR,
                    ocrConfidence = best.averageConfidence
                )
            )
        } finally {
            original?.let { if (!it.isRecycled) it.recycle() }
        }
    }

    suspend fun recognizeBestWithPreprocessing(
        originalBitmap: Bitmap,
        cropMarginsPercent: Float = 0f
    ): OcrRecognitionResult {
        currentCoroutineContext().ensureActive()
        val originalResult = runCatching { ocrRunner.recognize(originalBitmap) }
            .getOrElse { err ->
                if (err is CancellationException) throw err
                OcrRecognitionResult("", null)
            }

        currentCoroutineContext().ensureActive()
        var preprocessed: Bitmap? = null
        val preprocessedResult = try {
            preprocessed = ImagePreprocessor.preprocess(
                source = originalBitmap,
                cropMarginsPercent = cropMarginsPercent
            )
            runCatching { ocrRunner.recognize(preprocessed) }
                .getOrElse { err ->
                    if (err is CancellationException) throw err
                    OcrRecognitionResult("", null)
                }
        } finally {
            preprocessed?.let { if (!it.isRecycled && it != originalBitmap) it.recycle() }
        }

        val origNonWs = originalResult.text.count { !it.isWhitespace() }
        val prepNonWs = preprocessedResult.text.count { !it.isWhitespace() }

        return when {
            prepNonWs > origNonWs -> preprocessedResult
            origNonWs > prepNonWs -> originalResult
            (preprocessedResult.averageConfidence ?: 0f) > (originalResult.averageConfidence ?: 0f) ->
                preprocessedResult
            else -> originalResult
        }
    }

    private fun finalizeExtractedPages(
        sourceName: String,
        rawPages: List<ExtractedPage>,
        onProgress: (ExtractionProgress) -> Unit
    ): Result<SourceExtractionResult> {
        val nonEmptyPages = rawPages.filter { it.text.isNotBlank() }
        if (nonEmptyPages.isEmpty()) {
            return Result.failure(
                IllegalStateException(
                    "No readable text was found in '$sourceName'. The file may be blank or unreadable."
                )
            )
        }

        onProgress(
            ExtractionProgress(
                sourceName = sourceName,
                currentPage = rawPages.size.coerceAtLeast(1),
                totalPages = rawPages.size.coerceAtLeast(1),
                stageLabel = "Filtering repeated headers and chunking text"
            )
        )

        val filterResult = RepeatedLineFilter.removeRepeatedLines(nonEmptyPages.map { it.text })
        val cleanedPages = nonEmptyPages.mapIndexedNotNull { idx, page ->
            val cleanedText = filterResult.pages.getOrElse(idx) { page.text }.trim()
            if (cleanedText.isBlank()) null else page.copy(text = cleanedText)
        }

        if (cleanedPages.isEmpty()) {
            return Result.failure(
                IllegalStateException(
                    "No body text remained in '$sourceName' after filtering repeated lines."
                )
            )
        }

        val chunks = chunkPages(
            sourceName = sourceName,
            pages = cleanedPages,
            targetWordsPerChunk = targetWordsPerChunk
        )
        val totalWords = chunks.sumOf { it.wordCount }
        val ocrConfidences = cleanedPages.mapNotNull { it.ocrConfidence }
        val overallConfidence = if (ocrConfidences.isEmpty()) null else ocrConfidences.average().toFloat()

        return Result.success(
            SourceExtractionResult(
                sourceName = sourceName,
                pages = cleanedPages,
                chunks = chunks,
                removedRepeatedLines = filterResult.removedLines,
                totalWordCount = totalWords,
                overallOcrConfidence = overallConfidence
            )
        )
    }

    companion object {
        const val DEFAULT_CHUNK_WORDS = 1800
        const val DEFAULT_MIN_PDF_CHARS = 30
        private val whitespaceRegex = Regex("\\s+")

        fun countWords(text: String): Int {
            val trimmed = text.trim()
            if (trimmed.isEmpty()) return 0
            return trimmed.split(whitespaceRegex).count { it.isNotEmpty() }
        }

        fun formatPagesForStorage(pages: List<ExtractedPage>): String {
            val nonBlank = pages.filter { it.text.isNotBlank() }
            if (nonBlank.isEmpty()) return ""
            if (nonBlank.size == 1) return nonBlank.first().text.trim()
            return nonBlank.joinToString("\n\n") { page ->
                "=== Page ${page.pageNumber} ===\n${page.text.trim()}"
            }
        }

        fun splitLongTextIntoLogicalPages(text: String, wordsPerPage: Int = 450): List<String> {
            val clean = text.trim()
            if (clean.isEmpty()) return emptyList()
            if (countWords(clean) <= wordsPerPage * 2) return listOf(clean)

            val paragraphs = clean.split(Regex("\\n{2,}"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            if (paragraphs.size <= 1) {
                return splitByWords(clean, wordsPerPage)
            }

            val pages = mutableListOf<String>()
            val buffer = StringBuilder()
            var bufferWords = 0
            for (para in paragraphs) {
                val paraWords = countWords(para)
                if (bufferWords > 0 && bufferWords + paraWords > wordsPerPage) {
                    pages += buffer.toString().trim()
                    buffer.setLength(0)
                    bufferWords = 0
                }
                if (buffer.isNotEmpty()) buffer.append("\n\n")
                buffer.append(para)
                bufferWords += paraWords
            }
            if (buffer.isNotEmpty()) {
                pages += buffer.toString().trim()
            }
            return pages
        }

        fun chunkPages(
            sourceName: String,
            pages: List<ExtractedPage>,
            targetWordsPerChunk: Int = DEFAULT_CHUNK_WORDS
        ): List<SourceTextChunk> {
            val safeTarget = targetWordsPerChunk.coerceAtLeast(100)
            val nonBlankPages = pages.filter { it.text.isNotBlank() }
            if (nonBlankPages.isEmpty()) return emptyList()

            val chunks = mutableListOf<SourceTextChunk>()
            val textBuilder = StringBuilder()
            val currentPages = mutableListOf<Int>()
            val currentConfidences = mutableListOf<Float>()
            var currentWordCount = 0

            fun flushChunk() {
                val combined = textBuilder.toString().trim()
                if (combined.isNotEmpty() && currentPages.isNotEmpty()) {
                    val distinctPages = currentPages.distinct().sorted()
                    val avgConf = if (currentConfidences.isEmpty()) {
                        null
                    } else {
                        currentConfidences.average().toFloat()
                    }
                    chunks += SourceTextChunk(
                        chunkIndex = chunks.size,
                        sourceName = sourceName,
                        startPage = distinctPages.first(),
                        endPage = distinctPages.last(),
                        pageNumbers = distinctPages,
                        text = combined,
                        wordCount = countWords(combined),
                        averageOcrConfidence = avgConf
                    )
                }
                textBuilder.setLength(0)
                currentPages.clear()
                currentConfidences.clear()
                currentWordCount = 0
            }

            for (page in nonBlankPages) {
                val pageWords = countWords(page.text)
                if (pageWords > safeTarget) {
                    if (currentWordCount > 0) {
                        flushChunk()
                    }
                    val subSegments = splitByWords(page.text, safeTarget)
                    subSegments.forEach { segment ->
                        chunks += SourceTextChunk(
                            chunkIndex = chunks.size,
                            sourceName = sourceName,
                            startPage = page.pageNumber,
                            endPage = page.pageNumber,
                            pageNumbers = listOf(page.pageNumber),
                            text = segment,
                            wordCount = countWords(segment),
                            averageOcrConfidence = page.ocrConfidence
                        )
                    }
                    continue
                }

                if (currentWordCount > 0 && currentWordCount + pageWords > safeTarget) {
                    flushChunk()
                }
                if (textBuilder.isNotEmpty()) {
                    textBuilder.append("\n\n")
                }
                textBuilder.append(page.text.trim())
                currentPages += page.pageNumber
                page.ocrConfidence?.let { currentConfidences += it }
                currentWordCount += pageWords
            }

            if (currentWordCount > 0) {
                flushChunk()
            }

            return chunks
        }

        private fun splitByWords(text: String, maxWords: Int): List<String> {
            val words = text.trim().split(whitespaceRegex).filter { it.isNotEmpty() }
            if (words.isEmpty()) return emptyList()
            val segments = mutableListOf<String>()
            var idx = 0
            while (idx < words.size) {
                val end = (idx + maxWords).coerceAtMost(words.size)
                segments += words.subList(idx, end).joinToString(" ")
                idx = end
            }
            return segments
        }
    }
}
