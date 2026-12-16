package com.example.domain.importer

data class RationaleValidationResult(
    val isValid: Boolean,
    val reasons: List<String>
)

/**
 * Validates rationale quality for generated and imported BLEPT multiple-choice questions.
 * Enforces:
 * 1. Non-empty / non-blank rationales for all 4 choices.
 * 2. Word count threshold (at least 8 words per choice).
 * 3. Choice text repetition prohibition (rationale must not merely echo the choice text).
 * 4. Duplicate / near-duplicate prohibition across the 4 choices.
 * 5. Banned generic filler phrasing ("this is wrong", "this is incorrect", "this is not the answer", etc.).
 */
object QuestionRationaleValidator {

    const val MIN_RATIONALE_WORDS = 8
    const val REQUIRED_RATIONALE_COUNT = 4

    private val whitespaceRegex = Regex("\\s+")
    private val edgePunctRegex = Regex("^[\\p{Punct}\\s]+|[\\p{Punct}\\s]+$")
    private val nonWordRegex = Regex("[^\\p{L}\\p{N}\\s]")

    // Banned filler phrases used as generic dismissal without substantive justification
    private val bannedFillerRegex = Regex(
        "(?i)\\b(?:" +
            "this\\s+is\\s+(?:wrong|incorrect|not\\s+the\\s+answer|not\\s+correct)|" +
            "this\\s+(?:choice|option)\\s+is\\s+(?:wrong|incorrect|not\\s+correct)|" +
            "this\\s+is\\s+not\\s+(?:the\\s+)?(?:correct|right)\\s+(?:choice|answer|option)|" +
            "(?:is\\s+)?not\\s+(?:the\\s+)?(?:correct|right)\\s+(?:choice|answer|option)|" +
            "(?:wrong|incorrect)\\s+(?:choice|answer|option)|" +
            "^\\s*(?:this\\s+is\\s+)?wrong\\b|" +
            "^\\s*(?:this\\s+is\\s+)?incorrect\\b|" +
            "not\\s+the\\s+answer|" +
            "mali\\s+(?:ito|ang\\s+sagot|ang\\s+pagpipilian)|" +
            "ito\\s+ay\\s+mali|" +
            "hindi\\s+ito\\s+(?:tama|ang\\s+tamang\\s+sagot)" +
            ")\\b"
    )

    fun countWords(text: String): Int {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0
        return trimmed.split(whitespaceRegex).count { token ->
            token.any { it.isLetterOrDigit() }
        }
    }

    fun isWordCountValid(rationale: String): Boolean =
        countWords(rationale) >= MIN_RATIONALE_WORDS

    fun isBlankOrEmpty(rationale: String): Boolean =
        rationale.trim().isEmpty()

    fun normalizeText(text: String): String =
        text.lowercase()
            .replace(edgePunctRegex, "")
            .replace(nonWordRegex, " ")
            .replace(whitespaceRegex, " ")
            .trim()

    /**
     * Checks if the rationale merely echoes the choice text (optionally preceded by a label like "Choice A:").
     */
    fun isChoiceRepetition(choice: String, rationale: String): Boolean {
        val normChoice = normalizeText(choice)
        val normRationale = normalizeText(rationale)
        if (normChoice.isEmpty() || normRationale.isEmpty()) return false

        // Exact match after normalization
        if (normChoice == normRationale) return true

        // Check if rationale is choice with label prefix like "choice a", "option 1", "answer"
        val strippedRationale = normRationale
            .replace(Regex("^(?:choice|option|letter|answer)\\s+[a-d1-4]\\s*[:\\-]?\\s*"), "")
            .trim()
        if (strippedRationale == normChoice) return true

        // If normalized rationale contains the full normalized choice and has fewer than 3 additional words
        if (normRationale.contains(normChoice)) {
            val choiceWordCount = countWords(normChoice)
            val rationaleWordCount = countWords(normRationale)
            if (rationaleWordCount - choiceWordCount < 3) return true
        }

        return false
    }

    /**
     * Checks if the rationale contains banned generic filler phrases without substantive explanation.
     */
    fun containsBannedFiller(rationale: String): Boolean {
        val clean = rationale.trim()
        if (clean.isEmpty()) return false
        val normalized = clean.lowercase().replace(whitespaceRegex, " ")
        return bannedFillerRegex.containsMatchIn(normalized)
    }

    /**
     * Checks whether two or more rationales in the 4 choices are identical or near-duplicates.
     */
    fun hasDuplicateRationales(rationales: List<String>): Boolean {
        val nonBlank = rationales.map { normalizeText(it) }.filter { it.isNotEmpty() }
        if (nonBlank.size != nonBlank.toSet().size) return true

        for (i in nonBlank.indices) {
            val wordsI = nonBlank[i].split(' ').filter { it.isNotEmpty() }.toSet()
            if (wordsI.isEmpty()) continue
            for (j in i + 1 until nonBlank.size) {
                val wordsJ = nonBlank[j].split(' ').filter { it.isNotEmpty() }.toSet()
                if (wordsJ.isEmpty()) continue
                val intersection = wordsI.intersect(wordsJ).size
                val union = wordsI.union(wordsJ).size
                if (union > 0 && (intersection.toDouble() / union.toDouble()) >= 0.85) {
                    return true
                }
            }
        }
        return false
    }

    /**
     * Validates all 4 choice rationales against the quality rules.
     */
    fun validateQuestionRationales(
        choices: List<String>,
        rationales: List<String>,
        correctIndex: Int
    ): RationaleValidationResult {
        val reasons = mutableListOf<String>()

        if (rationales.size != REQUIRED_RATIONALE_COUNT) {
            reasons.add("Must provide exactly $REQUIRED_RATIONALE_COUNT rationales (found ${rationales.size}).")
            return RationaleValidationResult(isValid = false, reasons = reasons)
        }

        rationales.forEachIndexed { index, rationale ->
            val letter = ('A' + index)
            if (isBlankOrEmpty(rationale)) {
                reasons.add("Choice $letter is missing a substantive rationale (empty or blank).")
            } else {
                val wordCount = countWords(rationale)
                if (wordCount < MIN_RATIONALE_WORDS) {
                    reasons.add("Choice $letter rationale has $wordCount words (must be a substantive rationale of at least $MIN_RATIONALE_WORDS words).")
                }

                val choice = choices.getOrNull(index).orEmpty()
                if (isChoiceRepetition(choice, rationale)) {
                    reasons.add("Choice $letter rationale repeats the choice text without a substantive rationale.")
                }

                if (containsBannedFiller(rationale)) {
                    reasons.add("Choice $letter rationale uses banned filler phrasing ('$rationale') without a substantive rationale.")
                }
            }
        }

        if (hasDuplicateRationales(rationales)) {
            reasons.add("Rationales contain duplicate or near-duplicate explanations across choices (must be distinct substantive rationales).")
        }

        return RationaleValidationResult(
            isValid = reasons.isEmpty(),
            reasons = reasons
        )
    }
}
