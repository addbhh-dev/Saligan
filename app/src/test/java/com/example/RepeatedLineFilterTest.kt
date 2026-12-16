package com.example

import com.example.domain.importer.RepeatedLineFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepeatedLineFilterTest {

    @Test
    fun removesLinesAppearingOnMoreThanHalfOfPagesAndKeepsOthers() {
        val pages = listOf(
            "BLEPT Review Center Confidential\n\nSovereignty resides in the people.\nKey Concept\nPage Footer 2026",
            "  blept   review center confidential \n\nExecutive power is vested in the President.\nKey Concept\nPAGE FOOTER 2026",
            "BLEPT Review Center Confidential\n\nJudicial power includes courts of justice.\nPage Footer 2026",
            "BLEPT Review Center Confidential\n\nSuffrage may be exercised by qualified citizens.\nWatermarked Note"
        )

        val result = RepeatedLineFilter.removeRepeatedLines(pages)

        assertEquals(2, result.removedLines.size)
        result.pages.forEach { page ->
            assertFalse(page.lowercase().contains("blept review center confidential"))
            assertFalse(page.lowercase().contains("page footer 2026"))
        }
        // "Key Concept" appeared on 2/4 = 50% (not >50%), so it must be preserved
        assertTrue(result.pages[0].contains("Key Concept"))
        assertTrue(result.pages[1].contains("Key Concept"))
        assertTrue(result.pages[3].contains("Watermarked Note"))
    }

    @Test
    fun singlePageIsPreservedWithoutRemovingLines() {
        val result = RepeatedLineFilter.removeRepeatedLines(
            listOf("Single Page Title\n\nImportant line repeated on same page.\nImportant line repeated on same page.")
        )
        assertEquals(1, result.pages.size)
        assertTrue(result.removedLines.isEmpty())
        assertTrue(result.pages[0].contains("Single Page Title"))
    }
}
