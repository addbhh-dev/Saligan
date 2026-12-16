package com.example.domain.importer

data class RepeatedLineFilterResult(
    val pages: List<String>,
    val removedLines: List<String>
)

/**
 * Removes repeated header, footer, or watermark lines that appear on more than 50% of pages.
 */
object RepeatedLineFilter {

    private val whitespaceRegex = Regex("\\s+")
    private val extraBlankLinesRegex = Regex("\\n{3,}")

    fun removeRepeatedLines(pages: List<String>): RepeatedLineFilterResult {
        if (pages.size < 2) {
            return RepeatedLineFilterResult(
                pages = pages.map { it.trim() },
                removedLines = emptyList()
            )
        }

        val totalPages = pages.size
        val pageCounts = linkedMapOf<String, Int>()
        val sampleOriginal = linkedMapOf<String, String>()

        pages.forEach { pageText ->
            val uniqueLinesOnPage = linkedSetOf<String>()
            pageText.lineSequence().forEach { rawLine ->
                val trimmed = rawLine.trim()
                if (trimmed.isNotEmpty()) {
                    val normalized = normalizeLine(trimmed)
                    if (normalized.isNotEmpty()) {
                        if (normalized !in sampleOriginal) {
                            sampleOriginal[normalized] = trimmed
                        }
                        uniqueLinesOnPage.add(normalized)
                    }
                }
            }
            uniqueLinesOnPage.forEach { norm ->
                pageCounts[norm] = (pageCounts[norm] ?: 0) + 1
            }
        }

        val repeatedNormalized = pageCounts.entries
            .filter { (_, count) -> count * 2 > totalPages }
            .map { it.key }
            .toSet()

        if (repeatedNormalized.isEmpty()) {
            return RepeatedLineFilterResult(
                pages = pages.map { it.trim() },
                removedLines = emptyList()
            )
        }

        val filteredPages = pages.map { pageText ->
            val keptLines = pageText.lineSequence()
                .filter { rawLine ->
                    val trimmed = rawLine.trim()
                    if (trimmed.isEmpty()) {
                        true
                    } else {
                        normalizeLine(trimmed) !in repeatedNormalized
                    }
                }
                .toList()

            keptLines.joinToString("\n")
                .replace(extraBlankLinesRegex, "\n\n")
                .trim()
        }

        val removedDisplay = repeatedNormalized.mapNotNull { sampleOriginal[it] }
        return RepeatedLineFilterResult(
            pages = filteredPages,
            removedLines = removedDisplay
        )
    }

    private fun normalizeLine(trimmed: String): String =
        trimmed.replace(whitespaceRegex, " ").lowercase()
}
