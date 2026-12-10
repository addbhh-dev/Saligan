package com.example.domain.importer

/**
 * Non-blocking quality checks for imported LET/BLEPT lessons and questions.
 * Warnings are surfaced in the import preview but never block valid items from importing.
 */
object ItemQualityChecker {

    private val bannedChoicePhrases = listOf(
        "all of the above",
        "none of the above",
        "lahat ng nabanggit",
        "wala sa nabanggit"
    )

    private val applicationHeadingKeywords = listOf(
        "application",
        "classroom",
        "scenario",
        "example",
        "halimbawa",
        "paglalapat"
    )

    private val comparisonHeadingKeywords = listOf(
        "confused",
        "distinguish",
        "compare",
        "pagkakaiba",
        "paghahambing"
    )

    private val vsWordRegex = Regex("(^|[^a-z])vs([^a-z]|$)")
    private val whitespaceRegex = Regex("\\s+")
    private val nonWordRegex = Regex("[^\\p{L}\\p{N}\\s]")

    fun check(
        lessons: List<ParsedImportedLesson>,
        questions: List<ParsedImportedQuestion>
    ): List<ImportSkippedItem> {
        val warnings = mutableListOf<ImportSkippedItem>()

        checkQuestions(questions, warnings)
        checkLessons(lessons, questions, warnings)

        return warnings
    }

    private fun checkQuestions(
        questions: List<ParsedImportedQuestion>,
        warnings: MutableList<ImportSkippedItem>
    ) {
        val seenStems = mutableMapOf<String, String>()

        questions.forEach { q ->
            if (q.choices.size < 4) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = q.id,
                    reason = "Fewer than 4 choices (${q.choices.size})"
                )
            }

            val normalizedChoices = q.choices.map { normalizeText(it) }
            if (normalizedChoices.toSet().size < normalizedChoices.size) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = q.id,
                    reason = "Contains duplicate or nearly identical choices"
                )
            }

            val hasBannedPhrase = q.choices.any { choice ->
                val lower = choice.lowercase()
                bannedChoicePhrases.any { phrase -> phrase in lower }
            }
            if (hasBannedPhrase) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = q.id,
                    reason = "Choice uses 'all/none of the above' (or Filipino equivalent)"
                )
            }

            val correctText = q.choices.getOrNull(q.correctIndex)?.trim().orEmpty()
            val otherLengths = q.choices
                .filterIndexed { index, _ -> index != q.correctIndex }
                .map { it.trim().length }
            if (otherLengths.isNotEmpty()) {
                val longestOther = otherLengths.max()
                if (correctText.length - longestOther >= 15 && correctText.length > longestOther * 1.30) {
                    warnings += ImportSkippedItem(
                        line = 0,
                        label = q.id,
                        reason = "Correct choice is noticeably longer than distractors (${correctText.length} vs $longestOther chars)"
                    )
                }
            }

            val trimmedRationale = q.rationale.trim()
            if (trimmedRationale.isBlank() || trimmedRationale == "Imported study question.") {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = q.id,
                    reason = "Missing rationale"
                )
            } else {
                val bracketLineCount = trimmedRationale.lines().count { it.trimStart().startsWith("[") }
                if (bracketLineCount < q.choices.size) {
                    warnings += ImportSkippedItem(
                        line = 0,
                        label = q.id,
                        reason = "Fewer per-choice rationale lines ($bracketLineCount) than choices (${q.choices.size})"
                    )
                }
            }

            val wordCount = q.stem.trim().split(whitespaceRegex).count { it.isNotEmpty() }
            if (wordCount < 6) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = q.id,
                    reason = "Question stem is under 6 words ($wordCount words)"
                )
            }

            val normalizedStem = normalizeText(q.stem)
            if (normalizedStem.isNotEmpty()) {
                val firstId = seenStems[normalizedStem]
                if (firstId != null) {
                    warnings += ImportSkippedItem(
                        line = 0,
                        label = q.id,
                        reason = "Duplicate question stem (matches '$firstId')"
                    )
                } else {
                    seenStems[normalizedStem] = q.id
                }
            }
        }

        if (questions.size >= 8) {
            val countsByIndex = questions.groupingBy { it.correctIndex }.eachCount()
            countsByIndex.entries
                .sortedBy { it.key }
                .forEach { (index, count) ->
                    if (count > questions.size * 0.40) {
                        val letter = if (index in 0..25) ('A' + index).toString() else index.toString()
                        val pct = (count * 100) / questions.size
                        warnings += ImportSkippedItem(
                            line = 0,
                            label = "Answer key ($letter)",
                            reason = "Answer letter $letter is $pct% of the ${questions.size}-question batch ($count/${questions.size}, over 40%)"
                        )
                    }
                }
        }
    }

    private fun checkLessons(
        lessons: List<ParsedImportedLesson>,
        questions: List<ParsedImportedQuestion>,
        warnings: MutableList<ImportSkippedItem>
    ) {
        lessons.forEach { lesson ->
            val headings = lesson.sections.map { it.heading.lowercase() }

            val hasApplicationHeading = headings.any { heading ->
                applicationHeadingKeywords.any { kw -> kw in heading }
            }
            if (!hasApplicationHeading) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = lesson.title,
                    reason = "No section heading covering application, classroom, scenario, or example"
                )
            }

            val hasComparisonHeading = headings.any { heading ->
                comparisonHeadingKeywords.any { kw -> kw in heading } || vsWordRegex.containsMatchIn(heading)
            }
            if (!hasComparisonHeading) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = lesson.title,
                    reason = "No section heading comparing or distinguishing confused concepts"
                )
            }

            if (lesson.keyTerms.isEmpty()) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = lesson.title,
                    reason = "No key terms listed"
                )
            }

            if (lesson.boardTips.isEmpty()) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = lesson.title,
                    reason = "No board tips listed"
                )
            }

            val linkedCount = questions.count { q ->
                q.topicId == lesson.id ||
                    q.tosTopic.equals(lesson.id, ignoreCase = true) ||
                    q.tosTopic.equals(lesson.title, ignoreCase = true)
            }
            if (linkedCount < 3) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = lesson.title,
                    reason = "Fewer than 3 check questions linked to lesson ($linkedCount)"
                )
            }
        }
    }

    private fun normalizeText(input: String): String {
        val stripped = input.lowercase()
            .replace(nonWordRegex, "")
            .replace(whitespaceRegex, " ")
            .trim()
        return stripped.ifEmpty { input.lowercase().trim() }
    }
}
