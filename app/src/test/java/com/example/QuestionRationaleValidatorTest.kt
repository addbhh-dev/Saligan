package com.example

import com.example.domain.importer.QuestionRationaleValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionRationaleValidatorTest {

    @Test
    fun rejectsRationalesUnder8Words() {
        val shortRationale1 = "Judges interpret statutory laws." // 4 words
        val shortRationale2 = "Civilian authority is supreme at all times." // 7 words
        val validRationale = "Civilian authority is supreme over the military at all times." // 9 words

        assertFalse(QuestionRationaleValidator.isWordCountValid(shortRationale1))
        assertFalse(QuestionRationaleValidator.isWordCountValid(shortRationale2))
        assertTrue(QuestionRationaleValidator.isWordCountValid(validRationale))
        assertEquals(4, QuestionRationaleValidator.countWords(shortRationale1))
        assertEquals(7, QuestionRationaleValidator.countWords(shortRationale2))
        assertEquals(10, QuestionRationaleValidator.countWords(validRationale))

        val choices = listOf("Choice A", "Choice B", "Choice C", "Choice D")
        val rationales = listOf(
            shortRationale1,
            "Article II Section 1 states sovereignty resides in the people.",
            "Local governments derive powers from national law, not as original sovereigns.",
            "Article II Section 3 subordinates military authority to civilian authority."
        )

        val result = QuestionRationaleValidator.validateQuestionRationales(choices, rationales, correctIndex = 1)
        assertFalse(result.isValid)
        assertTrue(result.reasons.any { it.contains("Choice A rationale has 4 words (must be a substantive rationale of at least 8 words)") })
    }

    @Test
    fun rejectsEmptyOrBlankRationales() {
        assertTrue(QuestionRationaleValidator.isBlankOrEmpty(""))
        assertTrue(QuestionRationaleValidator.isBlankOrEmpty("   "))
        assertTrue(QuestionRationaleValidator.isBlankOrEmpty("\t\n"))
        assertFalse(QuestionRationaleValidator.isBlankOrEmpty("Article II Section 1 declares sovereignty."))

        val choices = listOf("Option 1", "Option 2", "Option 3", "Option 4")
        val rationales = listOf(
            "Judges interpret law rather than serve as the source of sovereignty.",
            "   ",
            "Local governments derive powers from national law, not as original sovereigns.",
            "Article II Section 3 subordinates military authority to civilian authority."
        )

        val result = QuestionRationaleValidator.validateQuestionRationales(choices, rationales, correctIndex = 0)
        assertFalse(result.isValid)
        assertTrue(result.reasons.any { it.contains("Choice B is missing a substantive rationale (empty or blank)") })
    }

    @Test
    fun rejectsChoiceTextRepetition() {
        val choice = "Sovereignty resides in the people of the republic"
        val exactEcho = "Sovereignty resides in the people of the republic"
        val echoWithPeriod = "Sovereignty resides in the people of the republic."
        val echoWithLabel = "Choice A: Sovereignty resides in the people of the republic."
        val echoWithTrivialSuffix = "Sovereignty resides in the people of the republic today"
        val substantiveExplanation = "Article II Section 1 affirms that supreme political authority emanates from the sovereign citizens."

        assertTrue(QuestionRationaleValidator.isChoiceRepetition(choice, exactEcho))
        assertTrue(QuestionRationaleValidator.isChoiceRepetition(choice, echoWithPeriod))
        assertTrue(QuestionRationaleValidator.isChoiceRepetition(choice, echoWithLabel))
        assertTrue(QuestionRationaleValidator.isChoiceRepetition(choice, echoWithTrivialSuffix))
        assertFalse(QuestionRationaleValidator.isChoiceRepetition(choice, substantiveExplanation))

        val choices = listOf(
            choice,
            "Judicial councils",
            "Military tribunals",
            "Foreign diplomats"
        )
        val rationales = listOf(
            exactEcho,
            "Judges interpret law rather than serve as the source of sovereign authority.",
            "Military tribunals are subordinate to civilian courts and cannot hold sovereign powers.",
            "Foreign diplomats represent other states rather than holding domestic sovereign powers."
        )

        val result = QuestionRationaleValidator.validateQuestionRationales(choices, rationales, correctIndex = 0)
        assertFalse(result.isValid)
        assertTrue(result.reasons.any { it.contains("Choice A rationale repeats the choice text without a substantive rationale") })
    }

    @Test
    fun rejectsDuplicateAndNearDuplicateRationales() {
        val rationale1 = "Article II Section 1 states that sovereignty resides in the people of the republic."
        val identicalRationale = "Article II Section 1 states that sovereignty resides in the people of the republic."
        val nearDuplicateRationale = "Article II Section 1 states that sovereignty resides in the people of the nation."
        val distinctRationale = "Local governments derive their statutory powers from national law rather than original sovereignty."

        assertTrue(QuestionRationaleValidator.hasDuplicateRationales(listOf(rationale1, identicalRationale, distinctRationale)))
        assertTrue(QuestionRationaleValidator.hasDuplicateRationales(listOf(rationale1, nearDuplicateRationale, distinctRationale)))
        assertFalse(
            QuestionRationaleValidator.hasDuplicateRationales(
                listOf(
                    "Judges interpret law rather than serve as the source of sovereignty.",
                    "Article II Section 1 states sovereignty resides in the people and authority emanates from them.",
                    "Local governments derive powers from national law, not as original sovereigns.",
                    "Article II Section 3 subordinates military authority to civilian authority."
                )
            )
        )

        val choices = listOf("Choice A", "Choice B", "Choice C", "Choice D")
        val duplicateRationales = listOf(
            rationale1,
            identicalRationale,
            "Local governments derive powers from national law, not as original sovereigns.",
            "Article II Section 3 subordinates military authority to civilian authority."
        )
        val dupResult = QuestionRationaleValidator.validateQuestionRationales(choices, duplicateRationales, correctIndex = 0)
        assertFalse(dupResult.isValid)
        assertTrue(dupResult.reasons.any { it.contains("Rationales contain duplicate or near-duplicate explanations across choices") })

        val nearDuplicateRationales = listOf(
            rationale1,
            nearDuplicateRationale,
            "Local governments derive powers from national law, not as original sovereigns.",
            "Article II Section 3 subordinates military authority to civilian authority."
        )
        val nearDupResult = QuestionRationaleValidator.validateQuestionRationales(choices, nearDuplicateRationales, correctIndex = 0)
        assertFalse(nearDupResult.isValid)
        assertTrue(nearDupResult.reasons.any { it.contains("Rationales contain duplicate or near-duplicate explanations across choices") })
    }

    @Test
    fun rejectsBannedFillerPhrasing() {
        val fillerExamples = listOf(
            "This is wrong because it is incorrect.",
            "This is incorrect for the question asked.",
            "This is not the answer for this provision.",
            "Not the correct choice for this board examination problem.",
            "Wrong choice without any constitutional backing whatsoever.",
            "Mali ito dahil hindi ito ang tamang sagot.",
            "Ito ay mali at hindi angkop sa batas."
        )

        fillerExamples.forEach { filler ->
            assertTrue("Expected filler detection for '$filler'", QuestionRationaleValidator.containsBannedFiller(filler))
        }

        val substantiveExamples = listOf(
            "Judges interpret law rather than serve as the source of sovereignty.",
            "Article II Section 1 states sovereignty resides in the people and authority emanates from them.",
            "Local governments derive powers from national law, not as original sovereigns.",
            "Article II Section 3 subordinates military authority to civilian authority at all times."
        )

        substantiveExamples.forEach { substantive ->
            assertFalse("Expected no filler detection for '$substantive'", QuestionRationaleValidator.containsBannedFiller(substantive))
        }

        val choices = listOf("Choice A", "Choice B", "Choice C", "Choice D")
        val fillerRationales = listOf(
            "Article II Section 1 states sovereignty resides in the people and authority emanates from them.",
            "This is wrong because it does not fit the constitutional clause.",
            "Local governments derive powers from national law, not as original sovereigns.",
            "Article II Section 3 subordinates military authority to civilian authority at all times."
        )

        val result = QuestionRationaleValidator.validateQuestionRationales(choices, fillerRationales, correctIndex = 0)
        assertFalse(result.isValid)
        assertTrue(result.reasons.any { it.contains("Choice B rationale uses banned filler phrasing") })
    }

    @Test
    fun acceptsValidSubstantiveDistinctRationales() {
        val choices = listOf(
            "Judicial appointees",
            "Sovereignty resides in the people",
            "Local municipal governors",
            "Military command councils"
        )
        val rationales = listOf(
            "Judges interpret statutory laws rather than acting as the ultimate source of sovereignty.",
            "Article II Section 1 establishes that sovereignty resides in the people and authority emanates from them.",
            "Local municipal governors exercise devolved executive powers rather than original national sovereignty.",
            "Military command councils are strictly subordinate to civilian governance under Article II Section 3."
        )

        val result = QuestionRationaleValidator.validateQuestionRationales(choices, rationales, correctIndex = 1)
        assertTrue("Expected valid rationales to pass completely", result.isValid)
        assertTrue("Expected no rejection reasons", result.reasons.isEmpty())
    }
}
