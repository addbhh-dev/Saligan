package com.example.domain.importer

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.util.zip.ZipInputStream

/**
 * Extracts readable paragraph text from a .docx Word OpenXML archive completely offline.
 */
object DocxTextExtractor {

    fun extractText(inputStream: InputStream): String {
        return inspectDocx(inputStream).getOrDefault("")
    }

    fun inspectDocx(inputStream: InputStream): Result<String> {
        return runCatching {
            ZipInputStream(inputStream).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name.equals("word/document.xml", ignoreCase = true)) {
                        return@runCatching parseDocumentXml(zip)
                    }
                    entry = zip.nextEntry
                }
                error("Missing word/document.xml in DOCX archive.")
            }
        }
    }

    private fun parseDocumentXml(stream: InputStream): String {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(stream, "UTF-8")
        }

        val paragraphs = mutableListOf<String>()
        val currentParagraph = StringBuilder()

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name
                    when {
                        tag == "w:p" || tag.endsWith(":p") -> currentParagraph.setLength(0)
                        tag == "w:br" || tag.endsWith(":br") -> currentParagraph.append('\n')
                        tag == "w:tab" || tag.endsWith(":tab") -> currentParagraph.append("  ")
                        tag == "w:t" || tag.endsWith(":t") -> {
                            currentParagraph.append(parser.nextText())
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name
                    if (tag == "w:p" || tag.endsWith(":p")) {
                        val line = currentParagraph.toString().trim()
                        if (line.isNotEmpty()) {
                            paragraphs.add(line)
                        }
                        currentParagraph.setLength(0)
                    }
                }
            }
            eventType = parser.next()
        }
        return paragraphs.joinToString("\n\n")
    }
}
