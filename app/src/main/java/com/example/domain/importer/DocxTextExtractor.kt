package com.example.domain.importer

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.zip.ZipInputStream

data class DocxMediaImage(
    val entryName: String,
    val bytes: ByteArray
)

data class DocxExtractionData(
    val pages: List<String>,
    val mediaImages: List<DocxMediaImage>
) {
    val combinedText: String
        get() = pages.filter { it.isNotBlank() }.joinToString("\n\n")
}

/**
 * Extracts readable paragraph and table text (and optionally embedded media images)
 * from a .docx Word OpenXML archive completely offline.
 */
object DocxTextExtractor {

    private val supportedMediaExtensions = setOf("png", "jpg", "jpeg", "webp", "bmp", "gif")

    fun extractText(inputStream: InputStream): String {
        return inspectDocx(inputStream).getOrDefault("")
    }

    fun inspectDocx(inputStream: InputStream): Result<String> {
        return inspectDocxRich(
            inputStream = inputStream,
            includeMediaImages = false
        ).map { it.combinedText }
    }

    fun inspectDocxRich(
        inputStream: InputStream,
        includeMediaImages: Boolean = true,
        maxMediaBytesPerImage: Int = 10 * 1024 * 1024,
        maxTotalMediaBytes: Int = 32 * 1024 * 1024,
        maxMediaImages: Int = 24
    ): Result<DocxExtractionData> {
        return runCatching {
            var pages: List<String>? = null
            val mediaImages = mutableListOf<DocxMediaImage>()
            var totalMediaBytesRead = 0

            ZipInputStream(inputStream).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val name = entry.name.orEmpty()
                    if (!entry.isDirectory) {
                        if (name.equals("word/document.xml", ignoreCase = true)) {
                            pages = parseDocumentXmlPages(zip)
                        } else if (
                            includeMediaImages &&
                            name.startsWith("word/media/", ignoreCase = true) &&
                            mediaImages.size < maxMediaImages &&
                            totalMediaBytesRead < maxTotalMediaBytes
                        ) {
                            val ext = name.substringAfterLast('.', "").lowercase()
                            if (ext in supportedMediaExtensions) {
                                val remainingBudget = (maxTotalMediaBytes - totalMediaBytesRead)
                                    .coerceAtMost(maxMediaBytesPerImage)
                                val bytes = readEntryBounded(zip, remainingBudget)
                                if (bytes != null && bytes.isNotEmpty()) {
                                    totalMediaBytesRead += bytes.size
                                    mediaImages += DocxMediaImage(entryName = name, bytes = bytes)
                                }
                            }
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }

            val resolvedPages = pages ?: error("Missing word/document.xml in DOCX archive.")
            DocxExtractionData(
                pages = resolvedPages,
                mediaImages = mediaImages
            )
        }
    }

    private fun readEntryBounded(stream: InputStream, maxBytes: Int): ByteArray? {
        if (maxBytes <= 0) return null
        val buffer = ByteArray(8192)
        val out = ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read <= 0) break
            total += read
            if (total > maxBytes) {
                return null
            }
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    private fun parseDocumentXmlPages(stream: InputStream): List<String> {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(stream, "UTF-8")
        }

        val pages = mutableListOf<MutableList<String>>(mutableListOf())
        val currentParagraph = StringBuilder()

        var tableDepth = 0
        val tableRows = mutableListOf<String>()
        val rowCells = mutableListOf<String>()
        val cellParagraphs = mutableListOf<String>()
        var inCell = false

        fun flushParagraphOutsideTable(text: String) {
            if (text.isNotEmpty()) {
                pages.last().add(text)
            }
        }

        fun splitPageIfNeeded() {
            if (pages.last().isNotEmpty()) {
                pages.add(mutableListOf())
            }
        }

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.orEmpty()
                    when {
                        tag == "w:tbl" || tag.endsWith(":tbl") -> {
                            tableDepth++
                            if (tableDepth == 1) {
                                tableRows.clear()
                            }
                        }
                        tag == "w:tr" || tag.endsWith(":tr") -> {
                            if (tableDepth == 1) {
                                rowCells.clear()
                            }
                        }
                        tag == "w:tc" || tag.endsWith(":tc") -> {
                            if (tableDepth == 1) {
                                inCell = true
                                cellParagraphs.clear()
                            }
                        }
                        tag == "w:p" || tag.endsWith(":p") -> currentParagraph.setLength(0)
                        tag == "w:br" || tag.endsWith(":br") -> {
                            val brType = parser.getAttributeValue(null, "w:type")
                                ?: parser.getAttributeValue(null, "type")
                            if (brType.equals("page", ignoreCase = true) && tableDepth == 0) {
                                val pending = currentParagraph.toString().trim()
                                flushParagraphOutsideTable(pending)
                                currentParagraph.setLength(0)
                                splitPageIfNeeded()
                            } else {
                                currentParagraph.append('\n')
                            }
                        }
                        tag == "w:lastRenderedPageBreak" || tag.endsWith(":lastRenderedPageBreak") -> {
                            if (tableDepth == 0) {
                                val pending = currentParagraph.toString().trim()
                                flushParagraphOutsideTable(pending)
                                currentParagraph.setLength(0)
                                splitPageIfNeeded()
                            }
                        }
                        tag == "w:tab" || tag.endsWith(":tab") -> currentParagraph.append("  ")
                        tag == "w:t" || tag.endsWith(":t") -> {
                            currentParagraph.append(parser.nextText())
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name.orEmpty()
                    when {
                        tag == "w:p" || tag.endsWith(":p") -> {
                            val line = currentParagraph.toString().trim()
                            if (line.isNotEmpty()) {
                                if (tableDepth > 0 && inCell) {
                                    cellParagraphs.add(line)
                                } else if (tableDepth == 0) {
                                    flushParagraphOutsideTable(line)
                                }
                            }
                            currentParagraph.setLength(0)
                        }
                        tag == "w:tc" || tag.endsWith(":tc") -> {
                            if (tableDepth == 1 && inCell) {
                                val cellText = cellParagraphs.joinToString(" ").trim()
                                rowCells.add(cellText)
                                cellParagraphs.clear()
                                inCell = false
                            }
                        }
                        tag == "w:tr" || tag.endsWith(":tr") -> {
                            if (tableDepth == 1) {
                                val nonEmptyRow = rowCells.any { it.isNotBlank() }
                                if (nonEmptyRow) {
                                    tableRows.add(rowCells.joinToString(" | ") { it.ifBlank { "-" } })
                                }
                                rowCells.clear()
                            }
                        }
                        tag == "w:tbl" || tag.endsWith(":tbl") -> {
                            if (tableDepth == 1) {
                                if (tableRows.isNotEmpty()) {
                                    pages.last().add(tableRows.joinToString("\n"))
                                }
                                tableRows.clear()
                            }
                            if (tableDepth > 0) tableDepth--
                        }
                    }
                }
            }
            eventType = parser.next()
        }

        val renderedPages = pages
            .map { blockList -> blockList.joinToString("\n\n").trim() }
            .filter { it.isNotEmpty() }

        return if (renderedPages.isEmpty()) listOf("") else renderedPages
    }
}
