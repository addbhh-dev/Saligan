package com.example

import com.example.domain.importer.DocxTextExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DocxTextExtractorTest {

    @Test
    fun extractsParagraphsTablesAndPageBreaks() {
        val docXml = """<?xml version="1.0" encoding="UTF-8"?>
            <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
              <w:body>
                <w:p><w:r><w:t>Article II Section 1 Declaration of Principles</w:t></w:r></w:p>
                <w:tbl>
                  <w:tr>
                    <w:tc><w:p><w:r><w:t>Branch</w:t></w:r></w:p></w:tc>
                    <w:tc><w:p><w:r><w:t>Role</w:t></w:r></w:p></w:tc>
                  </w:tr>
                  <w:tr>
                    <w:tc><w:p><w:r><w:t>Legislative</w:t></w:r></w:p></w:tc>
                    <w:tc><w:p><w:r><w:t>Enacts laws</w:t></w:r></w:p></w:tc>
                  </w:tr>
                </w:tbl>
                <w:p><w:r><w:br w:type="page"/></w:r></w:p>
                <w:p><w:r><w:t>Second page topic on Bill of Rights.</w:t></w:r></w:p>
              </w:body>
            </w:document>
        """.trimIndent()

        val bytes = buildDocxZip(
            entries = mapOf(
                "word/document.xml" to docXml.toByteArray(Charsets.UTF_8),
                "word/media/diagram1.png" to byteArrayOf(1, 2, 3, 4)
            )
        )

        val result = DocxTextExtractor.inspectDocxRich(ByteArrayInputStream(bytes)).getOrThrow()
        assertEquals(2, result.pages.size)
        assertTrue(result.pages[0].contains("Article II Section 1"))
        assertTrue(result.pages[0].contains("Branch | Role"))
        assertTrue(result.pages[0].contains("Legislative | Enacts laws"))
        assertTrue(result.pages[1].contains("Second page topic on Bill of Rights."))
        assertEquals(1, result.mediaImages.size)
        assertEquals("word/media/diagram1.png", result.mediaImages.first().entryName)
    }

    @Test
    fun corruptOrIncompleteDocxFailsGracefully() {
        val corrupt = "not a zip archive".toByteArray(Charsets.UTF_8)
        assertTrue(DocxTextExtractor.inspectDocxRich(ByteArrayInputStream(corrupt)).isFailure)

        val missingDocXml = buildDocxZip(mapOf("word/styles.xml" to "<styles/>".toByteArray()))
        assertTrue(DocxTextExtractor.inspectDocxRich(ByteArrayInputStream(missingDocXml)).isFailure)
    }

    private fun buildDocxZip(entries: Map<String, ByteArray>): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            entries.forEach { (name, payload) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(payload)
                zip.closeEntry()
            }
        }
        return baos.toByteArray()
    }
}
