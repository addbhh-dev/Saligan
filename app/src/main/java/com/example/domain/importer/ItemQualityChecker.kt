package com.example.domain.importer

import com.example.domain.model.CognitiveLevel
import com.example.domain.model.RichSectionType

enum class QualityWarningCategory(val title: String, val description: String) {
    MISSING_COMPETENCY_CODE(
        "Missing competency code",
        "Question has no TOS competencyCode tag."
    ),
    MISSING_COGNITIVE_LEVEL(
        "Missing cognitive level",
        "Question cognitiveLevel is still UNTAGGED."
    ),
    MISSING_RATIONALE(
        "Missing rationale",
        "Explanation is blank or placeholder."
    ),
    FEWER_RATIONALE_LINES(
        "Missing per-choice rationales",
        "Fewer bracketed [A]/[B] rationale lines than choices."
    ),
    FEWER_THAN_4_CHOICES(
        "Fewer than 4 choices",
        "Question has fewer than four options."
    ),
    DUPLICATE_CHOICES(
        "Duplicate or near-identical choices",
        "Two or more options collapse to the same normalized text."
    ),
    BANNED_CHOICE_PHRASE(
        "All/None of the above phrase",
        "Option uses 'all/none of the above' or Filipino equivalent."
    ),
    LONG_CORRECT_CHOICE(
        "Long correct choice",
        "Correct answer is over 30% and >=15 chars longer than distractors."
    ),
    CHOICE_LENGTH_VARIANCE(
        "Wide choice length variance",
        "Shortest option is under half the length of the longest option."
    ),
    STEM_UNDER_6_WORDS(
        "Short stem (<6 words)",
        "Stem is too short to frame a clear board problem."
    ),
    DUPLICATE_STEM(
        "Duplicate question stem",
        "Another item in the bank shares the exact normalized stem."
    ),
    STEM_WORD_ECHO(
        "Stem word clue in correct choice",
        "A distinctive 5+ letter stem word appears only in the correct option."
    ),
    ARTICLE_CLUE(
        "Article mismatch (a / an)",
        "Stem ends with 'a' or 'an' and only some options match grammatically."
    ),
    ABSOLUTE_DISTRACTOR(
        "Absolute wording in distractor",
        "A distractor uses always/never/all/none/only/palagi while the key doesn't."
    ),
    ANSWER_KEY_SKEW(
        "Answer key skew (>40%)",
        "One answer letter accounts for over 40% of a batch of 8+ items."
    ),
    LONGEST_KEY_BIAS(
        "Longest-choice key bias (>35%)",
        "Correct answer is the longest option too often (target ~25% per BLEPT rules)."
    ),
    DOUBLE_NEGATIVE(
        "Double negative in stem",
        "Stem combines multiple negations that obscure what is asked."
    ),
    LOWERCASE_NEGATIVE_CUE(
        "Uncapitalized NOT/EXCEPT",
        "Negative cues NOT or EXCEPT in stem should be capitalized for clarity."
    ),
    COGNITIVE_BALANCE(
        "Low APPLY+ cognitive share (<50%)",
        "Under 50% of a batch of 10+ items are APPLY, ANALYZE, EVALUATE, or CREATE."
    ),
    LESSON_CHECK(
        "Lesson quality check",
        "Study module structure or check-question warning."
    )
}

/**
 * Non-blocking quality checks for imported LET/BLEPT lessons and questions.
 * Warnings are surfaced in the import preview, editor, and bank audit but never block importing.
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

    private val commonStemWords = setOf(
        "about", "above", "according", "after", "again", "against", "among", "approach", "araling",
        "bakit", "based", "because", "before", "being", "below", "between", "bilang", "cannot",
        "cause", "class", "common", "concept", "concepts", "consider", "considered", "correct",
        "could", "dapat", "dahil", "datapwat", "difference", "during", "effect", "either",
        "every", "example", "examples", "first", "following", "found", "gayunman", "given",
        "grade", "great", "group", "habang", "halimbawa", "having", "hindi", "however",
        "important", "including", "isang", "kailan", "kanino", "kapag", "known", "lamang",
        "large", "larawan", "lesson", "likely", "local", "maaari", "maari", "maging", "major",
        "making", "maraming", "means", "method", "might", "mostly", "natin", "national", "never",
        "ngunit", "often", "other", "others", "paano", "panlipunan", "philippine", "philippines",
        "pilipinas", "place", "point", "possible", "primary", "principle", "principles", "process",
        "public", "purpose", "question", "questions", "reason", "refer", "refers", "related",
        "result", "right", "sagot", "school", "several", "should", "since", "sitwasyon", "small",
        "social", "society", "someone", "something", "sometimes", "state", "states", "statement",
        "statements", "still", "student", "students", "studies", "study", "subalit", "system",
        "talaga", "tanong", "teacher", "teachers", "teaching", "their", "there", "these",
        "thing", "things", "think", "those", "though", "three", "through", "today", "together",
        "tungkol", "under", "until", "upang", "using", "usually", "various", "where", "whether",
        "which", "while", "whose", "within", "without", "world", "would", "years", "young"
    )

    private val absoluteWordRegex = Regex(
        "\\b(always|never|all|none|only|palagi|hindi\\s+kailanman)\\b",
        RegexOption.IGNORE_CASE
    )
    private val doubleNegativeRegex = Regex(
        "\\b(?:not|never|cannot|can't|no)\\b[^?.!]{0,40}\\b(?:not|never|without|except|neither|none)\\b",
        RegexOption.IGNORE_CASE
    )
    private val lowercaseNegativeCueRegex = Regex(
        "(?:which\\s+(?:of\\s+the\\s+following\\s+)?(?:is|are|does|do|was|were|would|will|can|should)\\s+not\\b|\\b(?:all|following)\\b[^?.!]{0,50}\\bexcept\\b|\\bexcept\\s*[?:])"
    )
    private val vsWordRegex = Regex("(^|[^a-z])vs([^a-z]|$)")
    private val whitespaceRegex = Regex("\\s+")
    private val nonWordRegex = Regex("[^\\p{L}\\p{N}\\s]")
    private val wordTokenRegex = Regex("[\\p{L}]{2,}")
    private val asciiWordRegex = Regex("[A-Za-z]+")

    fun categorizeWarning(warning: ImportSkippedItem): QualityWarningCategory {
        val reason = warning.reason
        return when {
            reason.startsWith("Missing competencyCode") -> QualityWarningCategory.MISSING_COMPETENCY_CODE
            reason.startsWith("Missing cognitiveLevel") -> QualityWarningCategory.MISSING_COGNITIVE_LEVEL
            reason.startsWith("Missing rationale") -> QualityWarningCategory.MISSING_RATIONALE
            reason.startsWith("Fewer per-choice rationale lines") -> QualityWarningCategory.FEWER_RATIONALE_LINES
            reason.startsWith("Fewer than 4 choices") -> QualityWarningCategory.FEWER_THAN_4_CHOICES
            reason.startsWith("Contains duplicate or nearly identical") -> QualityWarningCategory.DUPLICATE_CHOICES
            reason.startsWith("Choice uses 'all/none of the above'") -> QualityWarningCategory.BANNED_CHOICE_PHRASE
            reason.startsWith("Correct choice is noticeably longer") -> QualityWarningCategory.LONG_CORRECT_CHOICE
            reason.startsWith("Choice lengths vary widely") -> QualityWarningCategory.CHOICE_LENGTH_VARIANCE
            reason.startsWith("Question stem is under 6 words") -> QualityWarningCategory.STEM_UNDER_6_WORDS
            reason.startsWith("Duplicate question stem") -> QualityWarningCategory.DUPLICATE_STEM
            reason.startsWith("Distinctive stem word") -> QualityWarningCategory.STEM_WORD_ECHO
            reason.startsWith("Stem ends with '") -> QualityWarningCategory.ARTICLE_CLUE
            reason.startsWith("Distractor uses absolute wording") -> QualityWarningCategory.ABSOLUTE_DISTRACTOR
            reason.startsWith("Stem uses double negative") -> QualityWarningCategory.DOUBLE_NEGATIVE
            reason.startsWith("Negative cue") -> QualityWarningCategory.LOWERCASE_NEGATIVE_CUE
            reason.startsWith("Answer letter ") -> QualityWarningCategory.ANSWER_KEY_SKEW
            reason.startsWith("Correct option is the longest choice") -> QualityWarningCategory.LONGEST_KEY_BIAS
            reason.startsWith("Under 50% of ") -> QualityWarningCategory.COGNITIVE_BALANCE
            else -> QualityWarningCategory.LESSON_CHECK
        }
    }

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

            if (q.choices.size >= 2) {
                val trimmedLengths = q.choices.map { it.trim().length }
                val minLen = trimmedLengths.min()
                val maxLen = trimmedLengths.max()
                if (maxLen > 0 && minLen * 2 < maxLen) {
                    warnings += ImportSkippedItem(
                        line = 0,
                        label = q.id,
                        reason = "Choice lengths vary widely (shortest $minLen vs longest $maxLen chars, under half)"
                    )
                }
            }

            // Distinctive stem word (5+ letters, not common) appearing only in correct choice
            if (q.choices.size >= 2 && q.correctIndex in q.choices.indices) {
                val stemDistinctiveWords = wordTokenRegex.findAll(q.stem.lowercase())
                    .map { it.value }
                    .filter { it.length >= 5 && it !in commonStemWords }
                    .distinct()
                    .toList()

                if (stemDistinctiveWords.isNotEmpty()) {
                    val choiceTokenSets = q.choices.map { choice ->
                        wordTokenRegex.findAll(choice.lowercase()).map { it.value }.toSet()
                    }
                    val correctTokens = choiceTokenSets[q.correctIndex]
                    val distractorTokens = choiceTokenSets
                        .filterIndexed { idx, _ -> idx != q.correctIndex }
                        .flatten()
                        .toSet()
                    val echoWord = stemDistinctiveWords.firstOrNull { w ->
                        w in correctTokens && w !in distractorTokens
                    }
                    if (echoWord != null) {
                        warnings += ImportSkippedItem(
                            line = 0,
                            label = q.id,
                            reason = "Distinctive stem word '$echoWord' appears only in the correct choice"
                        )
                    }
                }
            }

            // Stem ends with "a" or "an" and only some choices match that article
            if (q.choices.size >= 2) {
                val trailingArticle = extractTrailingArticle(q.stem)
                if (trailingArticle != null) {
                    val matchCount = q.choices.count { choice ->
                        choiceMatchesArticle(choice, trailingArticle)
                    }
                    if (matchCount in 1 until q.choices.size) {
                        warnings += ImportSkippedItem(
                            line = 0,
                            label = q.id,
                            reason = "Stem ends with '$trailingArticle' and only $matchCount of ${q.choices.size} choices match that article"
                        )
                    }
                }
            }

            // Distractor uses absolute words while correct answer doesn't
            if (q.choices.size >= 2 && q.correctIndex in q.choices.indices) {
                val correctHasAbs = absoluteWordRegex.containsMatchIn(q.choices[q.correctIndex])
                val distractorHasAbs = q.choices
                    .filterIndexed { idx, _ -> idx != q.correctIndex }
                    .any { absoluteWordRegex.containsMatchIn(it) }
                if (!correctHasAbs && distractorHasAbs) {
                    warnings += ImportSkippedItem(
                        line = 0,
                        label = q.id,
                        reason = "Distractor uses absolute wording (always/never/all/none/only/palagi) while correct answer does not"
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

            if (q.competencyCode.isBlank()) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = q.id,
                    reason = "Missing competencyCode"
                )
            }
            if (q.cognitiveLevel == CognitiveLevel.UNTAGGED) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = q.id,
                    reason = "Missing cognitiveLevel (UNTAGGED)"
                )
            }

            if (doubleNegativeRegex.containsMatchIn(q.stem)) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = q.id,
                    reason = "Stem uses double negative phrasing that can obscure the question"
                )
            }

            if (lowercaseNegativeCueRegex.containsMatchIn(q.stem)) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = q.id,
                    reason = "Negative cue (NOT/EXCEPT) in stem should be capitalized"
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

            val longestIsKeyCount = questions.count { q ->
                if (q.choices.size < 2 || q.correctIndex !in q.choices.indices) {
                    false
                } else {
                    val keyLen = q.choices[q.correctIndex].trim().length
                    val maxOther = q.choices
                        .filterIndexed { idx, _ -> idx != q.correctIndex }
                        .maxOf { it.trim().length }
                    keyLen > maxOther
                }
            }
            if (longestIsKeyCount > questions.size * 0.35) {
                val pct = (longestIsKeyCount * 100) / questions.size
                warnings += ImportSkippedItem(
                    line = 0,
                    label = "Longest-choice balance",
                    reason = "Correct option is the longest choice in $pct% of items ($longestIsKeyCount/${questions.size}, target ~25%)"
                )
            }
        }

        if (questions.size >= 10) {
            val applyOrHigherCount = questions.count { it.cognitiveLevel.isApplyOrHigher }
            if (applyOrHigherCount * 2 < questions.size) {
                val pct = (applyOrHigherCount * 100) / questions.size
                warnings += ImportSkippedItem(
                    line = 0,
                    label = "Cognitive balance",
                    reason = "Under 50% of ${questions.size}-question batch are APPLY or higher ($applyOrHigherCount/${questions.size}, $pct%)"
                )
            }
        }
    }

    private fun checkLessons(
        lessons: List<ParsedImportedLesson>,
        questions: List<ParsedImportedQuestion>,
        warnings: MutableList<ImportSkippedItem>
    ) {
        lessons.forEach { lesson ->
            val rich = lesson.richContent
            val headings = (lesson.sections.map { it.heading.lowercase() } +
                rich?.sections.orEmpty().map { it.heading.lowercase() })

            val hasApplicationHeading = headings.any { heading ->
                applicationHeadingKeywords.any { kw -> kw in heading }
            } || !rich?.commonlyConfused.isNullOrEmpty()
            if (!hasApplicationHeading) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = lesson.title,
                    reason = "No section heading covering application, classroom, scenario, or example"
                )
            }

            val hasComparisonHeading = headings.any { heading ->
                comparisonHeadingKeywords.any { kw -> kw in heading } || vsWordRegex.containsMatchIn(heading)
            } || !rich?.commonlyConfused.isNullOrEmpty()
            if (!hasComparisonHeading) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = lesson.title,
                    reason = "No section heading comparing or distinguishing confused concepts"
                )
            }

            if (lesson.keyTerms.isEmpty() && rich?.flashcards.isNullOrEmpty()) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = lesson.title,
                    reason = "No key terms listed"
                )
            }

            if (lesson.boardTips.isEmpty() && rich?.highYieldTips.isNullOrEmpty()) {
                warnings += ImportSkippedItem(
                    line = 0,
                    label = lesson.title,
                    reason = "No board tips listed"
                )
            }

            val effectiveTopicId = lesson.topicId.ifBlank { lesson.id }
            val upgradedId = rich?.upgradesTopicId?.trim().orEmpty()
            val linkedCount = questions.count { q ->
                q.topicId == lesson.id ||
                    q.topicId == effectiveTopicId ||
                    (upgradedId.isNotEmpty() && q.topicId == upgradedId) ||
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

            if (rich != null) {
                if (rich.objectives.isEmpty() && rich.learningOutcome.isBlank()) {
                    warnings += ImportSkippedItem(
                        line = 0,
                        label = lesson.title,
                        reason = "Missing learning objectives"
                    )
                }

                if (rich.sections.isNotEmpty() || rich.myths.isNotEmpty() || rich.traps.isNotEmpty()) {
                    val presentTypes = rich.sections.map { it.type }.toSet()
                    val missingTypes = RichSectionType.entries.filter { it !in presentTypes }
                    if (missingTypes.isNotEmpty()) {
                        warnings += ImportSkippedItem(
                            line = 0,
                            label = lesson.title,
                            reason = "Missing rich section type(s): ${missingTypes.joinToString(", ") { it.name }}"
                        )
                    }

                    if (rich.myths.size < 3) {
                        warnings += ImportSkippedItem(
                            line = 0,
                            label = lesson.title,
                            reason = "Fewer than 3 Myth or Fact items (${rich.myths.size}/3)"
                        )
                    }

                    if (rich.traps.size < 2) {
                        warnings += ImportSkippedItem(
                            line = 0,
                            label = lesson.title,
                            reason = "Fewer than 2 Situational Traps (${rich.traps.size}/2)"
                        )
                    }
                }

                if (rich.highYieldTips.isNotEmpty() && rich.highYieldTips.size !in 5..8) {
                    warnings += ImportSkippedItem(
                        line = 0,
                        label = lesson.title,
                        reason = "highYieldTips has ${rich.highYieldTips.size} item(s) (expected 5 to 8)"
                    )
                }

                rich.commonlyConfused.forEachIndexed { idx, cc ->
                    val tryIt = cc.tryIt ?: return@forEachIndexed
                    if (tryIt.choices.size < 4) {
                        warnings += ImportSkippedItem(
                            line = 0,
                            label = lesson.title,
                            reason = "commonlyConfused[${idx + 1}] tryIt has fewer than 4 choices (${tryIt.choices.size})"
                        )
                    }
                    if (tryIt.rationales.size < tryIt.choices.size) {
                        warnings += ImportSkippedItem(
                            line = 0,
                            label = lesson.title,
                            reason = "commonlyConfused[${idx + 1}] tryIt has fewer rationales (${tryIt.rationales.size}) than choices (${tryIt.choices.size})"
                        )
                    }
                }

                if (rich.verifyFlags.isNotEmpty()) {
                    warnings += ImportSkippedItem(
                        line = 0,
                        label = lesson.title,
                        reason = "verifyFlags (${rich.verifyFlags.size}): ${rich.verifyFlags.joinToString("; ")}"
                    )
                }
            }
        }
    }

    private fun extractTrailingArticle(stem: String): String? {
        val trimmed = stem.trim().trimEnd('_', '.', ':', '?', '-', '!', '"', '\'', ')', ']')
            .trim()
        if (trimmed.isEmpty()) return null
        val lastToken = trimmed.split(whitespaceRegex).lastOrNull()?.lowercase() ?: return null
        return if (lastToken == "a" || lastToken == "an") lastToken else null
    }

    private fun choiceMatchesArticle(choice: String, article: String): Boolean {
        val cleaned = choice.trimStart('"', '\'', '(', '[', ' ').lowercase()
        val firstWord = asciiWordRegex.find(cleaned)?.value ?: return false
        val startsWithVowelSound = when {
            firstWord == "one" || firstWord == "once" -> false
            firstWord.startsWith("uni") || firstWord.startsWith("use") ||
                firstWord.startsWith("eu") || firstWord.startsWith("uk") -> false
            firstWord.startsWith("hour") || firstWord.startsWith("honest") ||
                firstWord.startsWith("honor") || firstWord.startsWith("heir") -> true
            else -> firstWord.first() in setOf('a', 'e', 'i', 'o', 'u')
        }
        return if (article == "an") startsWithVowelSound else !startsWithVowelSound
    }

    private fun normalizeText(input: String): String {
        val stripped = input.lowercase()
            .replace(nonWordRegex, "")
            .replace(whitespaceRegex, " ")
            .trim()
        return stripped.ifEmpty { input.lowercase().trim() }
    }
}
