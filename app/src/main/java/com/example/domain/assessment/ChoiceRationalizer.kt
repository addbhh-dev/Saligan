package com.example.domain.assessment

import com.example.data.content.SaliganContentCatalog
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.QuestionRationaleValidator
import com.example.domain.model.Question

data class ChoiceRationaleItem(
    val displayIndex: Int,
    val originalIndex: Int,
    val choiceText: String,
    val isCorrect: Boolean,
    val explanation: String
)

object ChoiceRationalizer {

    private val exceptionStemRegex = Regex(
        "\\b(?:NOT|EXCEPT|LEAST|FALSE|INCORRECT|NEVER)\\b",
        RegexOption.IGNORE_CASE
    )
    private val digitRegex = Regex("\\d")
    private val clauseSplitRegex = Regex("(?<=[.;])\\s+|\\b(?:whereas|while|unlike)\\b", RegexOption.IGNORE_CASE)
    private val nonAlphaNumRegex = Regex("[^a-zA-Z0-9\\s]")

    /**
     * Produces a substantive, logical rationalization for every choice in [question],
     * ordered by [displayOrder].
     */
    fun buildOrderedRationales(
        question: Question,
        displayOrder: List<Int>
    ): List<ChoiceRationaleItem> {
        val perOriginal = buildPerOriginalChoiceRationales(question)
        val effectiveOrder = if (displayOrder.size == question.choices.size) {
            displayOrder
        } else {
            question.choices.indices.toList()
        }
        return effectiveOrder.mapIndexed { displayIdx, origIdx ->
            ChoiceRationaleItem(
                displayIndex = displayIdx,
                originalIndex = origIdx,
                choiceText = question.choices.getOrElse(origIdx) { "" },
                isCorrect = origIdx == question.correctIndex,
                explanation = perOriginal.getOrElse(origIdx) { "" }
            )
        }
    }

    fun findBuiltInRationales(questionId: String): List<String>? {
        return BuiltInRationalesSocSci.byQuestionId[questionId]
            ?: BuiltInRationalesGenEdPart1.byQuestionId[questionId]
            ?: BuiltInRationalesGenEdPart2.byQuestionId[questionId]
            ?: BuiltInRationalesProfEd.byQuestionId[questionId]
            ?: BuiltInRationalesHighFrequencyPacks.byQuestionId[questionId]
    }

    /**
     * Produces a substantive, distinct rationalization for every original choice index
     * (`0 until question.choices.size`).
     */
    fun buildPerOriginalChoiceRationales(question: Question): List<String> {
        val choiceCount = question.choices.size
        if (choiceCount == 0) return emptyList()

        val parsedSlots = CustomContentCodec.parsePerChoiceRationales(
            rawRationale = question.rationale,
            correctIndex = question.correctIndex,
            choiceCount = choiceCount
        )

        // Check if question has full custom parsed slots (user explicitly defined per-choice rationales in imported content)
        val hasCompleteCustomParsed = parsedSlots.size == choiceCount &&
            parsedSlots.all { slot ->
                slot.isNotBlank() &&
                    QuestionRationaleValidator.countWords(slot) >= QuestionRationaleValidator.MIN_RATIONALE_WORDS &&
                    !QuestionRationaleValidator.containsBannedFiller(slot)
            }

        if (hasCompleteCustomParsed) {
            return parsedSlots
        }

        // Check built-in comprehensive rationales catalog
        val builtIn = findBuiltInRationales(question.id)
        if (builtIn != null && builtIn.size == choiceCount) {
            return builtIn
        }

        val resolvedDomainId = SaliganContentCatalog.resolveDomainId(question.domainId, question.topicId)
        val topicLabel = CustomContentCodec.stripReviewReason(question.referenceHint)
            .ifBlank {
                SaliganContentCatalog.findTopic(question.topicId)?.title
                    ?: SaliganContentCatalog.findDomain(resolvedDomainId)?.shortTitle
                    ?: "BLEPT core competencies"
            }
        val correctChoiceText = question.choices.getOrElse(question.correctIndex) { "" }.trim()
        val rawRationale = question.rationale.trim()
        val isExceptionPrompt = exceptionStemRegex.containsMatchIn(question.stem)

        var distractorSlot = 0
        val usedClauses = mutableSetOf<String>()
        return question.choices.indices.map { idx ->
            val choiceText = question.choices[idx].trim()
            val parsed = parsedSlots.getOrElse(idx) { "" }.trim()
            val hasGoodParsed = parsed.isNotEmpty() &&
                QuestionRationaleValidator.countWords(parsed) >= QuestionRationaleValidator.MIN_RATIONALE_WORDS &&
                !QuestionRationaleValidator.isChoiceRepetition(choiceText, parsed) &&
                !QuestionRationaleValidator.containsBannedFiller(parsed)

            if (hasGoodParsed) {
                parsed
            } else if (idx == question.correctIndex) {
                buildCorrectRationale(
                    choiceText = choiceText,
                    rawRationale = rawRationale,
                    parsed = parsed,
                    topicLabel = topicLabel
                )
            } else {
                val synthesized = buildDistractorRationale(
                    choiceText = choiceText,
                    correctChoiceText = correctChoiceText,
                    rawRationale = rawRationale,
                    topicLabel = topicLabel,
                    isExceptionPrompt = isExceptionPrompt,
                    distractorSlot = distractorSlot,
                    usedClauses = usedClauses
                )
                distractorSlot++
                synthesized
            }
        }
    }

    private fun buildCorrectRationale(
        choiceText: String,
        rawRationale: String,
        parsed: String,
        topicLabel: String
    ): String {
        val base = parsed.ifBlank { rawRationale }.trim()
        if (base.isNotEmpty() &&
            QuestionRationaleValidator.countWords(base) >= QuestionRationaleValidator.MIN_RATIONALE_WORDS &&
            !QuestionRationaleValidator.isChoiceRepetition(choiceText, base)
        ) {
            return base
        }
        val detail = if (base.isNotEmpty()) base else "it accurately satisfies the governing standard"
        return "Under $topicLabel, this option correctly satisfies the stem's conditions: $detail."
    }

    private fun buildDistractorRationale(
        choiceText: String,
        correctChoiceText: String,
        rawRationale: String,
        topicLabel: String,
        isExceptionPrompt: Boolean,
        distractorSlot: Int,
        usedClauses: MutableSet<String>
    ): String {
        // 1. Check if rawRationale already contrasts this distractor explicitly in its own sub-clause
        val contrastingClause = findContrastingClause(
            choiceText = choiceText,
            correctChoiceText = correctChoiceText,
            rawRationale = rawRationale,
            usedClauses = usedClauses
        )
        if (contrastingClause != null &&
            QuestionRationaleValidator.countWords(contrastingClause) >= QuestionRationaleValidator.MIN_RATIONALE_WORDS &&
            !QuestionRationaleValidator.isChoiceRepetition(choiceText, contrastingClause) &&
            !QuestionRationaleValidator.containsBannedFiller(contrastingClause)
        ) {
            return contrastingClause
        }

        // 2. Exception / Negative stem ("NOT", "EXCEPT", "LEAST")
        if (isExceptionPrompt) {
            return when (distractorSlot % 3) {
                0 -> "\"$choiceText\" is an established, factual component under $topicLabel, making it an incorrect choice for a prompt seeking the exception or negative case."
                1 -> "In $topicLabel, \"$choiceText\" represents a valid recognized principle, so it does not meet the negative criteria requested in the stem."
                else -> "\"$choiceText\" accurately describes standard practice in $topicLabel, excluding it from being the outlier or false statement."
            }
        }

        // 3. Quantitative / Year / Numeric choice
        if (digitRegex.containsMatchIn(choiceText) && digitRegex.containsMatchIn(correctChoiceText)) {
            return when (distractorSlot % 3) {
                0 -> "The figure \"$choiceText\" does not match the established historical, statistical, or statutory standard for $topicLabel."
                1 -> "Citing \"$choiceText\" misidentifies the accurate timeframe, quantitative benchmark, or numerical threshold in $topicLabel."
                else -> "The value \"$choiceText\" diverges from the verified benchmark documented in the $topicLabel curriculum."
            }
        }

        // 4. Conceptual / Pedagogical / Factual distractor
        return when (distractorSlot % 4) {
            0 -> "In $topicLabel, \"$choiceText\" addresses an entirely separate operational function or classification that does not satisfy the stem's conditions."
            1 -> "\"$choiceText\" represents a contrasting framework or subordinate concept rather than the primary mechanism tested in this scenario."
            2 -> "Applying \"$choiceText\" confuses a related theoretical construct with the specific governing criteria required by $topicLabel."
            else -> "While recognized within $topicLabel studies, \"$choiceText\" does not provide the causal foundation or operative principle demanded by the question."
        }
    }

    private fun findContrastingClause(
        choiceText: String,
        correctChoiceText: String,
        rawRationale: String,
        usedClauses: MutableSet<String>
    ): String? {
        if (rawRationale.isBlank()) return null
        val clauses = rawRationale.split(clauseSplitRegex).map { it.trim() }.filter { it.isNotEmpty() }
        if (clauses.size < 2) return null

        val correctTokens = tokenize(correctChoiceText)
        val distractorTokens = tokenize(choiceText).filter { it.length >= 5 && it !in correctTokens }
        if (distractorTokens.isEmpty()) return null

        val matched = clauses.firstOrNull { clause ->
            clause !in usedClauses &&
                tokenize(clause).let { clauseTokens ->
                    distractorTokens.any { token -> token in clauseTokens } &&
                        correctTokens.none { it in clauseTokens && it.length >= 6 }
                }
        } ?: return null

        usedClauses.add(matched)
        val polished = matched.trimEnd('.', ';').replaceFirstChar { it.uppercase() }
        return "Contrasting concept: $polished."
    }

    private fun tokenize(text: String): Set<String> =
        nonAlphaNumRegex.replace(text.lowercase(), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 4 }
            .toSet()
}
