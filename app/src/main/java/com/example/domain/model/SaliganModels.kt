package com.example.domain.model

enum class BleptComponent(
    val title: String,
    val shortTitle: String,
    val examSharePercent: Int
) {
    GENERAL_EDUCATION("General Education", "Gen Ed", 20),
    PROFESSIONAL_EDUCATION("Professional Education", "Prof Ed", 40),
    SOCIAL_STUDIES("Specialization: Social Studies", "Social Studies", 40);

    fun folderLabel(): String = when (this) {
        GENERAL_EDUCATION -> "General Education"
        PROFESSIONAL_EDUCATION -> "Professional Education"
        SOCIAL_STUDIES -> "Specialization"
    }
}

enum class QuestionDifficulty(val label: String) {
    FOUNDATIONAL("Foundational"),
    INTERMEDIATE("Analytical"),
    BOARD_CHALLENGE("Board-Level")
}

enum class CognitiveLevel(val label: String) {
    UNTAGGED("Untagged"),
    REMEMBER("Remember"),
    UNDERSTAND("Understand"),
    APPLY("Apply"),
    ANALYZE("Analyze"),
    EVALUATE("Evaluate"),
    CREATE("Create");

    val isApplyOrHigher: Boolean
        get() = this == APPLY || this == ANALYZE || this == EVALUATE || this == CREATE

    companion object {
        fun fromRaw(raw: String?): CognitiveLevel {
            val norm = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.name == norm } ?: UNTAGGED
        }
    }
}

enum class ReviewStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    companion object {
        fun fromRaw(raw: String?): ReviewStatus {
            val norm = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.name == norm } ?: APPROVED
        }
    }
}

enum class SourceCategory(val label: String) {
    CONSTITUTION_LAW("Constitution & Laws"),
    PRIMARY_DOCUMENT("Primary Document"),
    HISTORIOGRAPHY("Historiography"),
    ECONOMIC_GEO_DATA("Economics & Geography"),
    PEDAGOGY_CURRICULUM("DepEd & PRC Guides")
}

enum class AssessmentMode(val title: String) {
    PRACTICE_DRILL("Practice Drill"),
    TOPIC_QUIZ("Focused Quiz"),
    MOCK_EXAM("Timed Mock Exam")
}

enum class MistakeReason(val label: String) {
    CONCEPT_GAP("Concept gap"),
    MISREAD("Misread"),
    CARELESS("Careless");

    companion object {
        fun fromRaw(raw: String?): MistakeReason? {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isEmpty()) return null
            val norm = trimmed.uppercase()
            return entries.firstOrNull {
                it.name == norm || it.label.equals(trimmed, ignoreCase = true)
            }
        }
    }
}

enum class MockExamPreset(
    val title: String,
    val subtitle: String,
    val questionCount: Int,
    val durationMinutes: Int
) {
    EXPRESS_20(
        title = "Express Mock",
        subtitle = "20 items • 15 mins • Quick warm-up",
        questionCount = 20,
        durationMinutes = 15
    ),
    STANDARD_50(
        title = "Standard Mock",
        subtitle = "50 items • 45 mins • Balanced TOS",
        questionCount = 50,
        durationMinutes = 45
    ),
    FULL_100(
        title = "Full BLEPT Simulation",
        subtitle = "100 items • 90 mins • PRC 75% Passing",
        questionCount = 100,
        durationMinutes = 90
    )
}

data class NoteSection(
    val heading: String,
    val bulletPoints: List<String>
)

data class StudyNoteContent(
    val overview: String,
    val sections: List<NoteSection>
)

data class KeyTerm(
    val term: String,
    val definition: String
)

enum class RichSectionType(val label: String) {
    DEFINE("Define"),
    EXPLAIN("Explain"),
    DISCUSS("Discuss"),
    SYNTHESIZE("Synthesize");

    companion object {
        fun fromRaw(raw: String?): RichSectionType? {
            val normalized = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.name == normalized || it.label.uppercase() == normalized }
        }
    }
}

data class RichQuickCheck(
    val question: String,
    val answer: String
)

data class RichLessonSection(
    val type: RichSectionType,
    val heading: String,
    val paragraphs: List<String>,
    val example: String = "",
    val quickCheck: RichQuickCheck? = null
)

data class MythFactItem(
    val statement: String,
    val isMyth: Boolean,
    val explanation: String
)

data class SituationalTrap(
    val scenario: String,
    val temptingChoice: String,
    val whyWrong: String,
    val cue: String,
    val bestResponse: String
)

data class FlashcardItem(
    val topicId: String = "",
    val front: String,
    val back: String,
    val type: String = "Concept"
)

data class HighYieldTipItem(
    val topicId: String = "",
    val text: String
)

data class CommonlyConfusedTryIt(
    val stem: String,
    val choices: List<String>,
    val answerIndex: Int,
    val rationales: List<String> = emptyList()
)

data class CommonlyConfusedEntry(
    val topicId: String = "",
    val confusion: String,
    val whyRightAnswerIsRight: String,
    val tryIt: CommonlyConfusedTryIt? = null
)

data class UnitKeyFactsTable(
    val title: String = "Unit Key Facts",
    val headers: List<String> = emptyList(),
    val rows: List<List<String>> = emptyList()
)

data class LessonSourceClaim(
    val claim: String,
    val source: String
)

data class RichLessonContent(
    val topicId: String = "",
    val objectives: List<String> = emptyList(),
    val hook: String = "",
    val sections: List<RichLessonSection> = emptyList(),
    val myths: List<MythFactItem> = emptyList(),
    val traps: List<SituationalTrap> = emptyList(),
    val keyPoints: List<String> = emptyList(),
    val upgradesTopicId: String = "",
    val learningOutcome: String = "",
    val part: String = "",
    val commonlyConfused: List<CommonlyConfusedEntry> = emptyList(),
    val highYieldTips: List<HighYieldTipItem> = emptyList(),
    val flashcards: List<FlashcardItem> = emptyList(),
    val mnemonic: String = "",
    val unitKeyFacts: UnitKeyFactsTable? = null,
    val sources: List<LessonSourceClaim> = emptyList(),
    val verifyFlags: List<String> = emptyList()
)

data class ComponentMockRating(
    val component: BleptComponent,
    val correct: Int,
    val total: Int,
    val accuracyPercent: Int,
    val isBelowFloor: Boolean
)

data class MockWeightedSummary(
    val componentRatings: List<ComponentMockRating>,
    val weightedAveragePercent: Int,
    val hasComponentBelow50: Boolean,
    val isBelowPassing: Boolean
) {
    val hasWarning: Boolean
        get() = hasComponentBelow50 || isBelowPassing
}

data class SyllabusTopic(
    val id: String,
    val domainId: String,
    val code: String,
    val title: String,
    val summary: String,
    val estimatedMinutes: Int,
    val studyNotes: StudyNoteContent,
    val keyTerms: List<KeyTerm>,
    val boardTips: List<String>,
    val richContent: RichLessonContent? = null,
    val isSupplementary: Boolean = false,
    val isComingSoon: Boolean = false
) {
    val topicId: String
        get() = id
}

data class SyllabusDomain(
    val id: String,
    val code: String,
    val title: String,
    val shortTitle: String,
    val tosWeightPercent: Int,
    val description: String,
    val topics: List<SyllabusTopic>,
    val component: BleptComponent = BleptComponent.SOCIAL_STUDIES,
    val mockItemCount: Int = 0
)

data class Question(
    val id: String,
    val domainId: String,
    val topicId: String,
    val stem: String,
    val choices: List<String>,
    val correctIndex: Int,
    val rationale: String,
    val difficulty: QuestionDifficulty,
    val referenceHint: String,
    val competencyCode: String = "",
    val cognitiveLevel: CognitiveLevel = CognitiveLevel.UNTAGGED,
    val reviewStatus: ReviewStatus = ReviewStatus.APPROVED,
    val itemType: String = "",
    val verificationFlag: String = "OK"
)

data class CuratedSource(
    val id: String,
    val domainId: String,
    val title: String,
    val authorOrAgency: String,
    val yearOrEdition: String,
    val category: SourceCategory,
    val summary: String,
    val letFocusPoints: List<String>,
    val citation: String
)
