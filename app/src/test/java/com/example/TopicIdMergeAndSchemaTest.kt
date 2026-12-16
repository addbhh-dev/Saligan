package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.OfflinePageStorage
import com.example.data.local.SaliganDatabase
import com.example.data.repository.SaliganRepository
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.ImportConflictMode
import com.example.domain.model.AssessmentMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TopicIdMergeAndSchemaTest {

    private lateinit var context: Context
    private lateinit var db: SaliganDatabase
    private lateinit var repo: SaliganRepository

    @Before
    fun setUp() {
        SaliganContentCatalog.clearCustomContent()
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = SaliganRepository(db.saliganDao(), OfflinePageStorage(context))
    }

    @After
    fun tearDown() {
        SaliganContentCatalog.clearCustomContent()
        db.close()
    }

    @Test
    fun fullSchemaLessonWithTopicIdImportsPersistsAndRoundTripsBackup() = runBlocking {
        val json = """
            {
              "lessons": [
                {
                  "id": "lesson_consti_art3",
                  "topicId": "topic_consti_bill_of_rights",
                  "part": "Part 2 - Constitutional Law",
                  "component": "General Education",
                  "subject": "Philippine Constitution",
                  "tosTopic": "Bill of Rights (Article III)",
                  "title": "1987 Constitution: Bill of Rights Essentials",
                  "learningOutcome": "Analyze constitutional safeguards against unreasonable searches, arrests, and due process violations.",
                  "estimatedMinutes": 15,
                  "hook": "Can police seize private messages without a judicial warrant?",
                  "objectives": [
                    "Distinguish procedural due process from substantive due process.",
                    "Apply exclusionary rule standards to warrantless arrests."
                  ],
                  "sections": [
                    {
                      "type": "DEFINE",
                      "heading": "Due Process & Equal Protection",
                      "paragraphs": [
                        "No person shall be deprived of life, liberty, or property without due process of law."
                      ],
                      "example": "Notice and hearing before dismissal."
                    },
                    {
                      "type": "EXPLAIN",
                      "heading": "Search Warrants & Probable Cause",
                      "paragraphs": [
                        "Only a judge may issue a warrant after personal determination of probable cause."
                      ]
                    },
                    {
                      "type": "DISCUSS",
                      "heading": "Permissible Warrantless Exceptions",
                      "paragraphs": [
                        "Search incidental to lawful arrest and plain view doctrine are narrowly construed."
                      ]
                    },
                    {
                      "type": "SYNTHESIZE",
                      "heading": "LEPT Decision Rule",
                      "paragraphs": [
                        "When facts show no warrant and no exception, evidence is inadmissible."
                      ]
                    }
                  ],
                  "commonlyConfused": [
                    {
                      "topicId": "topic_consti_bill_of_rights",
                      "confusion": "Procedural Due Process vs. Substantive Due Process",
                      "whyRightAnswerIsRight": "Procedural due process governs fair notice and hearing; substantive due process tests whether the law itself is reasonable and non-arbitrary.",
                      "tryIt": {
                        "stem": "A city ordinance bans all street vendors without any public rational basis. Which guarantee is violated?",
                        "choices": [
                          "Substantive due process",
                          "Right against self-incrimination",
                          "Double jeopardy",
                          "Writ of habeas data"
                        ],
                        "answerIndex": 0,
                        "rationales": [
                          "[A - Correct] Substantive due process requires laws to serve a valid public interest with reasonable means.",
                          "[B] Self-incrimination applies to compelled testimonial evidence.",
                          "[C] Double jeopardy bars repeated prosecution for the same offense.",
                          "[D] Habeas data protects informational privacy."
                        ]
                      }
                    }
                  ],
                  "highYieldTips": [
                    "Only a judge—not a prosecutor—issues search or arrest warrants under Art. III Sec. 2.",
                    "Fruit of the poisonous tree renders illegally seized evidence inadmissible.",
                    "Equal protection allows reasonable classification germane to the law's purpose.",
                    "Miranda rights attach during custodial investigation.",
                    "Ex post facto laws retroactively criminalize conduct or increase penalties."
                  ],
                  "flashcards": [
                    {
                      "topicId": "topic_consti_bill_of_rights",
                      "front": "What is the exclusionary rule in Article III, Section 3(2)?",
                      "back": "Evidence obtained in violation of privacy or search-and-seizure guarantees is inadmissible.",
                      "type": "Rule"
                    },
                    {
                      "topicId": "topic_consti_bill_of_rights",
                      "front": "Custodial Investigation",
                      "back": "Questioning initiated by law enforcement after a person is taken into custody or deprived of freedom.",
                      "type": "Concept"
                    }
                  ],
                  "myths": [
                    { "statement": "Prosecutors may issue search warrants in urgent cases.", "isMyth": true, "explanation": "Only a judge can issue warrants." },
                    { "statement": "Plain view requires inadvertent discovery of immediately apparent contraband.", "isMyth": false, "explanation": "All plain view elements must concur." },
                    { "statement": "Waiver of Miranda rights can be oral without counsel.", "isMyth": true, "explanation": "Waiver must be in writing and in the presence of counsel." }
                  ],
                  "traps": [
                    {
                      "scenario": "A barangay captain signs a search order for a resident's house.",
                      "temptingChoice": "Uphold it as local peace authority",
                      "whyWrong": "Only judicial officers possess constitutional authority to issue warrants.",
                      "cue": "Check who signed the warrant.",
                      "bestResponse": "Exclude seized items for lack of a judicial warrant."
                    },
                    {
                      "scenario": "A suspect confesses orally without counsel present.",
                      "temptingChoice": "Admit the oral confession",
                      "whyWrong": "Extrajudicial confessions require writing and independent counsel.",
                      "cue": "Custodial investigation safeguards.",
                      "bestResponse": "Rule the uncounseled confession inadmissible."
                    }
                  ],
                  "mnemonic": "J-P-O-D: Judge issues, Probable cause personally determined, Oath/affirmation, Described place & things.",
                  "unitKeyFacts": {
                    "title": "Article III Quick Comparison",
                    "headers": ["Safeguard", "Requirement", "Consequence if Violated"],
                    "rows": [
                      ["Search Warrant", "Issued by judge upon probable cause", "Evidence inadmissible"],
                      ["Miranda Waiver", "In writing + presence of counsel", "Confession inadmissible"]
                    ]
                  },
                  "sources": [
                    {
                      "claim": "Warrants require probable cause determined personally by a judge.",
                      "source": "1987 Philippine Constitution, Art. III, Sec. 2"
                    }
                  ],
                  "verifyFlags": [
                    "Check latest Supreme Court Rules on Cybercrime Warrants for digital seizure examples."
                  ],
                  "checkQuestions": [
                    {
                      "id": "cq_art3_1",
                      "stem": "Who is constitutionally authorized to issue a search warrant?",
                      "choices": ["A judge", "A city mayor", "A prosecutor", "A police chief"],
                      "answerIndex": 0,
                      "rationales": [
                        "[A - Correct] Article III, Sec. 2 vests warrant issuance exclusively in judges.",
                        "[B] Mayors are executive officials without judicial warrant power.",
                        "[C] Prosecutors conduct preliminary investigation, not warrant issuance.",
                        "[D] Police enforce warrants but cannot issue them."
                      ]
                    },
                    {
                      "id": "cq_art3_2",
                      "stem": "What makes a custodial confession valid under the 1987 Constitution?",
                      "choices": ["Oral admission alone", "Written waiver with counsel", "Recorded phone call", "Barangay witness"],
                      "answerIndex": 1,
                      "rationales": [
                        "[A] Oral waivers are invalid.",
                        "[B - Correct] Art. III, Sec. 12 requires writing and presence of counsel.",
                        "[C] Recording without counsel does not cure constitutional defect.",
                        "[D] Only competent independent counsel satisfies Sec. 12."
                      ]
                    },
                    {
                      "id": "cq_art3_3",
                      "stem": "Which doctrine excludes evidence obtained through an illegal search?",
                      "choices": ["Res judicata", "Exclusionary rule", "Stare decisis", "Laches"],
                      "answerIndex": 1,
                      "rationales": [
                        "[A] Res judicata bars relitigation.",
                        "[B - Correct] Art. III, Sec. 3(2) renders illegally seized evidence inadmissible.",
                        "[C] Stare decisis follows precedent.",
                        "[D] Laches bars stale claims."
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val analysis = repo.inspectContentImport(json)
        assertTrue(analysis.canImport)
        assertEquals(0, analysis.skippedItems.size)
        assertEquals(1, analysis.validLessons.size)
        assertEquals(3, analysis.validQuestions.size)

        val lesson = analysis.validLessons.single()
        assertEquals("topic_consti_bill_of_rights", lesson.topicId)
        val rich = lesson.richContent
        assertNotNull(rich)
        assertEquals("Part 2 - Constitutional Law", rich!!.part)
        assertTrue(rich.learningOutcome.contains("due process"))
        assertEquals(1, rich.commonlyConfused.size)
        assertEquals("Substantive due process", rich.commonlyConfused.single().tryIt?.choices?.get(0))
        assertEquals(5, rich.highYieldTips.size)
        assertEquals(2, rich.flashcards.size)
        assertTrue(rich.mnemonic.startsWith("J-P-O-D"))
        assertEquals(2, rich.unitKeyFacts?.rows?.size)
        assertEquals(1, rich.sources.size)
        assertEquals(1, rich.verifyFlags.size)

        // All 3 checkQuestions are linked via topicId
        assertTrue(analysis.validQuestions.all { it.topicId == "topic_consti_bill_of_rights" })

        val summary = repo.commitContentImport(analysis, ImportConflictMode.MERGE_BY_TOPIC)
        assertEquals(1, summary.importedLessonsCount)
        assertEquals(3, summary.importedQuestionsCount)

        // Verify persisted entity and backup round-trip
        val savedEntity = db.saliganDao().getAllImportedLessonsOnce().single()
        assertEquals("topic_consti_bill_of_rights", savedEntity.topicId)

        val backupJson = repo.exportAllDataJson()
        db.saliganDao().deleteImportedLessonById("lesson_consti_art3")
        repo.importAllDataJson(backupJson)

        val restoredEntity = db.saliganDao().getAllImportedLessonsOnce().single()
        assertEquals("topic_consti_bill_of_rights", restoredEntity.topicId)
        val restoredRich = CustomContentCodec.deserializeRichContent(restoredEntity.richContentJson)
        assertNotNull(restoredRich)
        assertEquals(5, restoredRich!!.highYieldTips.size)
        assertEquals(2, restoredRich.flashcards.size)
        assertEquals(1, restoredRich.commonlyConfused.size)
        assertEquals("Part 2 - Constitutional Law", restoredRich.part)
    }

    @Test
    fun mergeByTopicIdAddsNewItemsKeepsExistingAndBuildsPreview() = runBlocking {
        val initialJson = """
            {
              "lessons": [
                {
                  "id": "lesson_merge_1",
                  "topicId": "top_merge_target",
                  "part": "Part 1",
                  "title": "Philippine Agrarian Reform",
                  "learningOutcome": "Trace key agrarian reform laws.",
                  "content": "CARP expanded land reform across agricultural estates.",
                  "keyTerms": [
                    { "term": "CARP", "definition": "Comprehensive Agrarian Reform Program (RA 6657)." }
                  ],
                  "highYieldTips": [
                    "RA 6657 is the Comprehensive Agrarian Reform Law of 1988.",
                    "RA 9700 extended CARP with reforms (CARPER).",
                    "Retention limit is 5 hectares for the landowner.",
                    "3 hectares may be awarded to each qualified child.",
                    "DAR adjudicates agrarian reform disputes."
                  ],
                  "flashcards": [
                    { "front": "Retention limit under RA 6657", "back": "5 hectares", "type": "Rule" }
                  ],
                  "checkQuestions": [
                    {
                      "id": "q_merge_1",
                      "stem": "What is the landowner retention limit under RA 6657?",
                      "choices": ["5 hectares", "10 hectares", "12 hectares", "24 hectares"],
                      "answerIndex": 0,
                      "rationales": ["[A - Correct] RA 6657 sets a 5-hectare retention limit.", "[B] Wrong.", "[C] Wrong.", "[D] Wrong."]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val firstAnalysis = repo.inspectContentImport(initialJson)
        repo.commitContentImport(firstAnalysis, ImportConflictMode.MERGE_BY_TOPIC)

        val incrementalJson = """
            {
              "lessons": [
                {
                  "id": "lesson_merge_patch_2",
                  "topicId": "top_merge_target",
                  "title": "Philippine Agrarian Reform (Supplement)",
                  "content": "CARPER prioritized land acquisition and support services.",
                  "keyTerms": [
                    { "term": "CARP", "definition": "Duplicate term should not overwrite." },
                    { "term": "CARPER", "definition": "RA 9700 extension of agrarian reform." }
                  ],
                  "mnemonic": "6657 = CARP; 9700 = CARPER.",
                  "highYieldTips": [
                    "RA 6657 is the Comprehensive Agrarian Reform Law of 1988.",
                    "PD 27 covered only rice and corn lands during Martial Law."
                  ],
                  "flashcards": [
                    { "front": "PD 27 Scope", "back": "Tenanted rice and corn lands", "type": "Concept" }
                  ],
                  "commonlyConfused": [
                    {
                      "confusion": "PD 27 vs RA 6657",
                      "whyRightAnswerIsRight": "PD 27 covered rice and corn only; RA 6657 covered all agricultural lands.",
                      "tryIt": {
                        "stem": "Which law expanded land reform to all agricultural lands regardless of crop?",
                        "choices": ["PD 27", "RA 6657", "RA 3844", "RA 1199"],
                        "answerIndex": 1,
                        "rationales": ["[A] Rice/corn only.", "[B - Correct] CARP covered all agricultural lands.", "[C] Agricultural Land Reform Code.", "[D] Share tenancy."]
                      }
                    }
                  ],
                  "checkQuestions": [
                    {
                      "id": "q_merge_1",
                      "stem": "Modified stem that should NOT overwrite on merge",
                      "choices": ["A", "B"],
                      "answerIndex": 0
                    },
                    {
                      "id": "q_merge_2",
                      "stem": "Which decree limited reform to rice and corn lands?",
                      "choices": ["PD 27", "RA 6657", "RA 9700", "RA 1400"],
                      "answerIndex": 0,
                      "rationales": ["[A - Correct] PD 27 covered rice and corn.", "[B] All crops.", "[C] Extension.", "[D] 1955 law."]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val mergeAnalysis = repo.inspectContentImport(incrementalJson)
        assertTrue(mergeAnalysis.canImport)
        assertEquals(1, mergeAnalysis.mergePreviews.size)
        val preview = mergeAnalysis.mergePreviews.single()
        assertEquals("top_merge_target", preview.topicId)
        assertTrue(preview.targetExists)
        assertEquals(1, preview.addedFlashcardsCount)
        assertEquals(2, preview.addedHighYieldTipsCount)
        assertEquals(1, preview.addedCommonlyConfusedCount)
        assertEquals(1, preview.addedQuestionsCount)
        assertEquals(1, preview.replacedQuestionsCount)
        assertTrue(preview.keptExistingItems.any { "flashcard" in it })
        assertTrue(preview.keptExistingItems.any { "existing question" in it })

        val mergeSummary = repo.commitContentImport(mergeAnalysis, ImportConflictMode.MERGE_BY_TOPIC)
        assertEquals(1, mergeSummary.mergedCount)
        assertEquals(1, mergeSummary.importedQuestionsCount) // only q_merge_2 added; q_merge_1 kept

        // Existing lesson id preserved, new items merged
        val mergedLesson = db.saliganDao().getAllImportedLessonsOnce().single()
        assertEquals("lesson_merge_1", mergedLesson.id)
        assertEquals("top_merge_target", mergedLesson.topicId)
        // Kept existing title & overview
        assertEquals("Philippine Agrarian Reform", mergedLesson.title)

        val mergedTerms = SaliganContentCatalog.findTopic("lesson_merge_1")?.keyTerms.orEmpty()
        assertEquals(2, mergedTerms.size)
        assertEquals("Comprehensive Agrarian Reform Program (RA 6657).", mergedTerms.first { it.term == "CARP" }.definition)

        val mergedRich = CustomContentCodec.deserializeRichContent(mergedLesson.richContentJson)!!
        assertEquals(2, mergedRich.flashcards.size)
        assertEquals(6, mergedRich.highYieldTips.size) // 5 + 1 new unique (deduped RA 6657 tip)
        assertEquals(1, mergedRich.commonlyConfused.size)
        assertEquals("6657 = CARP; 9700 = CARPER.", mergedRich.mnemonic)

        // Existing question kept untouched, new question linked by topicId added
        val q1 = SaliganContentCatalog.findQuestion("q_merge_1")
        val q2 = SaliganContentCatalog.findQuestion("q_merge_2")
        assertEquals("What is the landowner retention limit under RA 6657?", q1?.stem)
        assertNotNull(q2)
        assertEquals("top_merge_target", q2?.topicId)
    }

    @Test
    fun attemptLogsAndQuestionStatsPersistTopicId() = runBlocking {
        val q = SaliganContentCatalog.allQuestions.first()
        repo.recordQuestionResult(q, isCorrect = true)

        val stat = db.saliganDao().getQuestionStatOnce(q.id)
        assertNotNull(stat)
        assertEquals(q.topicId, stat!!.topicId)

        val attemptId = repo.saveExamAttempt(
            mode = AssessmentMode.TOPIC_QUIZ,
            title = "Topic Drill",
            questions = listOf(q),
            selectedAnswers = mapOf(q.id to q.correctIndex),
            elapsedSeconds = 42
        )

        val summary = repo.observeExamAttemptById(attemptId).first()
        assertNotNull(summary)
        assertEquals(q.topicId, summary!!.topicId)
        assertEquals(listOf(q.topicId), summary.topicIds)
        assertEquals(q.topicId, summary.answerDetails.single().topicId)
        assertFalse(summary.topicId.isBlank())
    }
}
