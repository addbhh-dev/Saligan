package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.SaliganDatabase
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.SourceStudyGenerator
import com.example.domain.importer.SourceTextChunk
import com.example.domain.importer.StudyChunkJsonClient
import com.example.domain.model.ReviewStatus
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SourceStudyGeneratorTest {

    private lateinit var db: SaliganDatabase
    private lateinit var repo: SaliganRepository

    @Before
    fun setUp() {
        SaliganContentCatalog.clearCustomContent()
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = SaliganRepository(db.saliganDao())
    }

    @After
    fun tearDown() {
        SaliganContentCatalog.clearCustomContent()
        db.close()
    }

    @Test
    fun generatesLessonAndValidatedPendingQuestionsWithStableIdsAndRejectsRuleViolations() = runBlocking {
        val chunk = SourceTextChunk(
            chunkIndex = 0,
            sourceName = "1987_Constitution.pdf",
            startPage = 1,
            endPage = 2,
            pageNumbers = listOf(1, 2),
            text = """
                Article II, Section 1 of the 1987 Philippine Constitution declares that the Philippines is a democratic and republican State.
                Sovereignty resides in the people and all government authority emanates from them.
                Article II, Section 3 affirms that civilian authority is, at all times, supreme over the military.
                Article II, Section 6 guarantees that the separation of Church and State shall be inviolable.
            """.trimIndent(),
            wordCount = 63
        )

        val aiResponseJson = """
            {
              "lesson": {
                "title": "Declaration of Principles under Article II",
                "component": "Specialization: Social Studies",
                "subject": "Politics & Governance",
                "tosTopic": "1987 Philippine Constitution Article II",
                "code": "ART2",
                "summary": "Core constitutional principles of republicanism, civilian supremacy, and Church-State separation.",
                "overview": "Article II outlines the foundational principles guiding the Philippine republic.",
                "estimatedMinutes": 12,
                "sections": [
                  {
                    "heading": "Core Constitutional Doctrines",
                    "bulletPoints": [
                      "Sovereignty resides in the people.",
                      "Civilian authority is supreme over the military."
                    ]
                  }
                ],
                "keyTerms": [
                  { "term": "Republicanism", "definition": "Government authority emanates from the people." }
                ],
                "boardTips": [
                  "Always link Article II Section 3 to civilian supremacy in situational items."
                ]
              },
              "questions": [
                {
                  "stem": "Which foundational principle establishes where ultimate government authority comes from under Article II?",
                  "choices": [
                    "Authority emanates strictly from judicial appointees",
                    "Sovereignty resides in the people of the republic",
                    "Authority belongs exclusively to local governors",
                    "Military tribunals delegate powers to Congress"
                  ],
                  "correctIndex": 1,
                  "choiceRationales": [
                    "Judges interpret law rather than serve as the source of sovereignty.",
                    "Article II Section 1 states sovereignty resides in the people and authority emanates from them.",
                    "Local governments derive powers from national law, not as original sovereigns.",
                    "Article II Section 3 subordinates military authority to civilian authority."
                  ],
                  "sourceEvidence": "Sovereignty resides in the people and all government authority emanates from them.",
                  "difficulty": "INTERMEDIATE",
                  "cognitiveLevel": "UNDERSTAND",
                  "competencyCode": "SS-POL-01"
                },
                {
                  "stem": "Under Article II Section 3, which authority holds supremacy at all times?",
                  "choices": [
                    "Civilian authority over military institutions",
                    "Military command over civilian courts",
                    "Regional police over national agencies",
                    "Cabinet secretaries over elected voters"
                  ],
                  "correctIndex": 0,
                  "choiceRationales": [
                    "Article II Section 3 declares civilian authority supreme over the military at all times.",
                    "The military is subordinate to civilian leadership under Section 3.",
                    "Police agencies operate within civilian governance frameworks under constitutional law.",
                    "Voters remain sovereign citizens holding ultimate authority over appointed officials."
                  ],
                  "sourceEvidence": "civilian authority is, at all times, supreme over the military",
                  "difficulty": "FOUNDATIONAL",
                  "cognitiveLevel": "REMEMBER",
                  "competencyCode": "SS-POL-02"
                },
                {
                  "stem": "What does Article II Section 6 guarantee regarding the relationship between Church and State?",
                  "choices": [
                    "The separation of Church and State shall be inviolable",
                    "Religious councils veto legislative bills",
                    "State taxes fund all denominational parishes",
                    "Ecclesiastical courts try civil disputes"
                  ],
                  "correctIndex": 0,
                  "choiceRationales": [
                    "Section 6 explicitly protects the inviolable separation of Church and State.",
                    "Religious councils have no legislative veto under the Constitution.",
                    "Public funds cannot be used to support religious establishments.",
                    "Secular courts adjudicate civil disputes across the republic without church interference."
                  ],
                  "sourceEvidence": "separation of Church and State shall be inviolable",
                  "difficulty": "INTERMEDIATE",
                  "cognitiveLevel": "UNDERSTAND",
                  "competencyCode": "SS-POL-03"
                },
                {
                  "stem": "Short stem only?",
                  "choices": ["Alpha", "Beta", "Gamma", "Delta"],
                  "correctIndex": 0,
                  "choiceRationales": ["Reason A", "Reason B", "Reason C", "Reason D"],
                  "sourceEvidence": "Philippines is a democratic and republican State",
                  "difficulty": "FOUNDATIONAL",
                  "cognitiveLevel": "REMEMBER"
                },
                {
                  "stem": "Which option uses banned wording in the answer choices for this constitutional provision?",
                  "choices": ["Sovereignty clause", "Civilian supremacy", "Church separation", "All of the above"],
                  "correctIndex": 3,
                  "choiceRationales": ["Reason A", "Reason B", "Reason C", "Reason D"],
                  "sourceEvidence": "Philippines is a democratic and republican State",
                  "difficulty": "INTERMEDIATE",
                  "cognitiveLevel": "UNDERSTAND"
                },
                {
                  "stem": "Which question contains duplicate choices that must be rejected by validation?",
                  "choices": ["Republican state", "Republican State.", "Federal union", "Parliamentary crown"],
                  "correctIndex": 0,
                  "choiceRationales": ["Reason A", "Reason B", "Reason C", "Reason D"],
                  "sourceEvidence": "Philippines is a democratic and republican State",
                  "difficulty": "INTERMEDIATE",
                  "cognitiveLevel": "UNDERSTAND"
                },
                {
                  "stem": "Which question omits a rationale for one of its four answer options?",
                  "choices": ["Choice One", "Choice Two", "Choice Three", "Choice Four"],
                  "correctIndex": 1,
                  "choiceRationales": ["Reason A", "Reason B", "", "Reason D"],
                  "sourceEvidence": "Philippines is a democratic and republican State",
                  "difficulty": "INTERMEDIATE",
                  "cognitiveLevel": "UNDERSTAND"
                },
                {
                  "stem": "Which question cites fabricated evidence not found anywhere in the uploaded source?",
                  "choices": ["Choice One", "Choice Two", "Choice Three", "Choice Four"],
                  "correctIndex": 0,
                  "choiceRationales": ["Reason A", "Reason B", "Reason C", "Reason D"],
                  "sourceEvidence": "The 1935 Commonwealth Parliament abolished municipal taxation in 1940.",
                  "difficulty": "BOARD_CHALLENGE",
                  "cognitiveLevel": "ANALYZE"
                }
              ]
            }
        """.trimIndent()

        val generator = SourceStudyGenerator(
            aiClient = StudyChunkJsonClient { aiResponseJson },
            clock = { 1_700_000_000_000L }
        )

        val firstRun = generator.generateFromChunks(listOf(chunk)).getOrThrow()
        val secondRun = generator.generateFromChunks(listOf(chunk)).getOrThrow()

        assertEquals(1, firstRun.lessons.size)
        assertEquals(3, firstRun.questions.size)
        assertEquals(5, firstRun.rejectedQuestions.size)

        // Stable hashed IDs stay identical across runs
        assertEquals(firstRun.lessons.first().id, secondRun.lessons.first().id)
        assertTrue(firstRun.lessons.first().id.startsWith("gen_l_"))
        assertEquals(firstRun.questions.map { it.id }, secondRun.questions.map { it.id })
        assertTrue(firstRun.questions.all { it.id.startsWith("gen_q_") })

        // All generated lessons and questions are saved as PENDING (needs review)
        assertEquals(ReviewStatus.PENDING, CustomContentCodec.lessonReviewStatus(firstRun.lessons.first()))
        assertTrue(firstRun.questions.all { it.reviewStatus == ReviewStatus.PENDING.name })

        // Rejection reasons cover every failed rule
        val allRejectionReasons = firstRun.rejectedQuestions.flatMap { it.reasons }.joinToString(" | ")
        assertTrue(allRejectionReasons.contains("at least 6 words"))
        assertTrue(allRejectionReasons.contains("all/none of the above"))
        assertTrue(allRejectionReasons.contains("distinct"))
        assertTrue(allRejectionReasons.contains("substantive rationale"))
        assertTrue(allRejectionReasons.contains("evidence"))

        // Persist via SaliganRepository and verify PENDING items stay hidden from live catalog until approved
        repo.saveGeneratedReviewer(firstRun.lessons, firstRun.questions)
        assertNull(SaliganContentCatalog.findTopic(firstRun.lessons.first().id))
        assertNull(SaliganContentCatalog.findQuestion(firstRun.questions.first().id))
        assertEquals(
            "Declaration of Principles under Article II",
            repo.getImportedLessonPreviewTopic(firstRun.lessons.first().id)?.title
        )

        // Approving a generated lesson & question makes them visible in live catalog
        repo.saveCustomLesson(
            CustomContentCodec.withLessonReviewStatus(firstRun.lessons.first(), ReviewStatus.APPROVED)
        )
        val savedLesson = SaliganContentCatalog.findTopic(firstRun.lessons.first().id)
        assertEquals("Declaration of Principles under Article II", savedLesson?.title)

        repo.saveCustomQuestion(firstRun.questions.first().copy(reviewStatus = ReviewStatus.APPROVED.name))
        val approvedQ = SaliganContentCatalog.findQuestion(firstRun.questions.first().id)
        assertEquals(ReviewStatus.APPROVED, approvedQ?.reviewStatus)
        assertFalse(approvedQ?.rationale.isNullOrBlank())
    }

    @Test
    fun secondAiPassFailureRoutesQuestionToNeedsReviewWithFailureReasonShownAndExcludedFromQuizzesUntilApproved() = runBlocking {
        val chunk = SourceTextChunk(
            chunkIndex = 0,
            sourceName = "1987_Constitution.pdf",
            startPage = 1,
            endPage = 2,
            pageNumbers = listOf(1, 2),
            text = "Article II Section 1 declares that the Philippines is a democratic and republican State. Sovereignty resides in the people.",
            wordCount = 20
        )

        val aiResponseJson = """
            {
              "lesson": {
                "title": "Article II Principles",
                "component": "Specialization: Social Studies",
                "subject": "Politics",
                "tosTopic": "Philippine Constitution",
                "code": "ART2",
                "summary": "Constitutional principles.",
                "overview": "Overview of Article II.",
                "estimatedMinutes": 10,
                "sections": [{ "heading": "Key Principles", "bulletPoints": ["Sovereignty resides in the people."] }],
                "keyTerms": [{ "term": "Sovereignty", "definition": "Authority resides in citizens." }],
                "boardTips": ["Remember Article II Section 1."]
              },
              "questions": [
                {
                  "stem": "Under Article II Section 1, where does all government authority emanate from?",
                  "choices": [
                    "Sovereignty resides in the people of the republic",
                    "Authority belongs strictly to military command councils",
                    "Authority is delegated exclusively by foreign ambassadors",
                    "Provincial governors retain sole sovereign dominion"
                  ],
                  "correctIndex": 0,
                  "choiceRationales": [
                    "Article II Section 1 specifies sovereignty resides in the people.",
                    "Civilian authority is supreme rather than military command councils.",
                    "Foreign ambassadors have no sovereign constitutional authority in the republic.",
                    "Provincial governors hold decentralized statutory powers rather than sovereignty."
                  ],
                  "sourceEvidence": "Sovereignty resides in the people",
                  "difficulty": "INTERMEDIATE",
                  "cognitiveLevel": "UNDERSTAND"
                }
              ]
            }
        """.trimIndent()

        // Create client where verifyQuestionRationales fails with a specific rationale critique
        val failingClient = object : StudyChunkJsonClient {
            override suspend fun generateChunkJson(prompt: String): String = aiResponseJson
            override suspend fun verifyQuestionRationales(prompt: String): String =
                """{"passed": false, "reason": "Distractor B rationale fails to cite Article II Section 3 for military subordination."}"""
        }

        val generator = SourceStudyGenerator(
            aiClient = failingClient,
            clock = { 1_700_000_100_000L }
        )

        val result = generator.generateFromChunks(listOf(chunk)).getOrThrow()
        assertEquals(1, result.questions.size)
        val flaggedQuestion = result.questions.single()

        // Routed to needs review (PENDING)
        assertEquals(ReviewStatus.PENDING.name, flaggedQuestion.reviewStatus)

        // Failure reason is embedded and extractable
        val extractedReason = CustomContentCodec.extractReviewReason(flaggedQuestion.referenceHint)
        assertEquals("Distractor B rationale fails to cite Article II Section 3 for military subordination.", extractedReason)

        // Stripped reference hint preserves clean underlying source quote
        val cleanEvidence = CustomContentCodec.stripReviewReason(flaggedQuestion.referenceHint)
        assertTrue(cleanEvidence.contains("1987_Constitution.pdf"))
        assertTrue(cleanEvidence.contains("Sovereignty resides in the people"))

        // Save to repository: must NOT appear in live catalog or quizzes while in needs review
        repo.saveGeneratedReviewer(result.lessons, result.questions)
        assertNull(SaliganContentCatalog.findQuestion(flaggedQuestion.id))

        // Once reviewed and approved by user, it moves to APPROVED and appears in live quizzes
        val approvedQuestion = flaggedQuestion.copy(
            reviewStatus = ReviewStatus.APPROVED.name,
            referenceHint = cleanEvidence
        )
        repo.saveCustomQuestion(approvedQuestion)
        val liveQuestion = SaliganContentCatalog.findQuestion(flaggedQuestion.id)
        assertNotNull(liveQuestion)
        assertEquals(ReviewStatus.APPROVED, liveQuestion?.reviewStatus)
        assertEquals(cleanEvidence, liveQuestion?.referenceHint)
    }
}
