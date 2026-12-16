package com.example

import com.example.data.content.BuiltInDeepResearchData
import com.example.data.content.CuratedSourcesData
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedSourceEntity
import com.example.data.local.ImportedSourceType
import com.example.data.local.QuestionAttemptLogEntity
import com.example.data.local.SavedPdfEntity
import com.example.domain.ai.TopicDeepSynthesisBrief
import com.example.domain.ai.TopicDeepSynthesisClient
import com.example.domain.ai.TopicDeepSynthesisEngine
import com.example.domain.analysis.LearningResourceIntegrator
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.SourceStudyGenerator
import com.example.domain.importer.SourceTextChunk
import com.example.domain.importer.StudyChunkJsonClient
import com.example.domain.model.BleptComponent
import com.example.domain.model.LessonSourceClaim
import com.example.domain.model.MistakeReason
import com.example.domain.model.ReviewStatus
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichSectionType
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LearningResourceIntegratorTest {

    @Test
    fun allBuiltInTopicsAndTrendsDomainResolveFourStageDeepResearchWithoutMutatingCatalog() {
        val rawTopics = SaliganContentCatalog.builtInTopics
        assertTrue(rawTopics.size >= 42)

        rawTopics.forEach { rawTopic ->
            val enriched = LearningResourceIntegrator.resolveEnrichedTopic(
                topicId = rawTopic.id,
                catalogTopic = rawTopic,
                importedPreview = null
            )
            assertNotNull("Expected enriched topic for ${rawTopic.id}", enriched)
            assertFalse("Enriched view should unlock ${rawTopic.id}", enriched!!.isComingSoon)

            val rich = enriched.richContent
            assertNotNull("Expected RichLessonContent for ${rawTopic.id}", rich)
            val types = rich!!.sections.map { it.type }.toSet()
            assertTrue("Expected 4 stages on ${rawTopic.id}, got $types", types.containsAll(RichSectionType.entries))
        }

        // Trends & Issues domain brief also resolves cleanly while dom_ss_a stays empty in catalog
        assertTrue(SaliganContentCatalog.findDomain("dom_ss_a")!!.topics.isEmpty())
        val trends = LearningResourceIntegrator.resolveEnrichedTopic(
            topicId = "dom_ss_a",
            catalogTopic = null,
            importedPreview = null
        )
        assertNotNull(trends)
        assertEquals(RichSectionType.entries.toSet(), trends!!.richContent!!.sections.map { it.type }.toSet())

        // Original catalog entries stay untouched (critical for catalog/custom tests)
        assertNull(SaliganContentCatalog.builtInTopics.first().richContent)
        assertTrue(SaliganContentCatalog.findTopic("top_pe_inclusive_ed")!!.isComingSoon)
    }

    @Test
    fun customRichLessonOverrideMergesCleanlyOnTopOfBuiltInDeepResearch() {
        val baseTopic = SaliganContentCatalog.findTopic("top_ph_consti")!!
        val customSection = RichLessonSection(
            type = RichSectionType.DISCUSS,
            heading = "Custom Writ Comparison Notes",
            paragraphs = listOf("Custom notes comparing Habeas Corpus, Amparo, and Habeas Data."),
            example = "Writ of Amparo protects life, liberty, and security."
        )
        val topicWithOverride = baseTopic.copy(
            richContent = RichLessonContent(
                topicId = baseTopic.id,
                hook = "Custom Constitutional Hook",
                sections = listOf(customSection),
                keyPoints = listOf("Writ of Habeas Data protects informational privacy.")
            )
        )

        val enriched = BuiltInDeepResearchData.enrichTopic(topicWithOverride)
        val rich = enriched.richContent!!
        assertEquals("Custom Constitutional Hook", rich.hook)
        assertTrue(rich.sections.any { it.heading == "Custom Writ Comparison Notes" })
        // Other stages (DEFINE, EXPLAIN, SYNTHESIZE) still come from deep research
        assertTrue(rich.sections.any { it.type == RichSectionType.DEFINE })
        assertTrue(rich.sections.any { it.type == RichSectionType.EXPLAIN })
        assertTrue(rich.sections.any { it.type == RichSectionType.SYNTHESIZE })
        assertTrue(rich.keyPoints.any { "Habeas Data" in it })
    }

    @Test
    fun integrateResourcesMatchesUserSourcesPdfsModulesCuratedAndMistakes() {
        val rawTopic = SaliganContentCatalog.findTopic("top_ph_consti")!!
        val enrichedTopic = LearningResourceIntegrator.resolveEnrichedTopic(rawTopic.id, rawTopic, null)!!
        val domain = SaliganContentCatalog.findDomain(enrichedTopic.domainId)
        val questions = SaliganContentCatalog.questionsForTopic(enrichedTopic.id)

        val matchingSource = ImportedSourceEntity(
            id = 10L,
            title = "1987 Constitution Bill of Rights Reviewer",
            fileName = "consti_notes.pdf",
            sourceType = ImportedSourceType.PDF.name,
            mimeType = "application/pdf",
            fileSizeBytes = 1024L,
            extractedText = "Section 1 of Article III states no person shall be deprived of life, liberty, or property without due process of law. " +
                "The Writ of Amparo safeguards life and liberty against unlawful state intrusion.",
            pageCount = 4
        )
        val unrelatedSource = ImportedSourceEntity(
            id = 11L,
            title = "Biology Photosynthesis Lab",
            fileName = "bio_lab.txt",
            sourceType = ImportedSourceType.TEXT.name,
            mimeType = "text/plain",
            fileSizeBytes = 256L,
            extractedText = "Chloroplasts absorb photons during light-dependent reactions.",
            pageCount = 1
        )
        val savedPdf = SavedPdfEntity(
            id = 20L,
            title = "RA 7160 Local Government Code Primer",
            sourceUrl = "https://example.org/ra7160",
            fileName = "ra7160.pdf",
            pageCount = 12
        )
        val relatedModule = ImportedLessonEntity(
            id = "custom_consti_1",
            domainId = enrichedTopic.domainId,
            componentName = "Specialization: Social Studies",
            subjectName = "Politics & Governance",
            tosTopic = "Philippine Constitution",
            code = "CON",
            title = "Constitutional Commissions Check",
            summary = "COMELEC, COA, and CSC independence under Article IX.",
            overview = "Overview",
            sectionsJson = "[]",
            keyTermsJson = "[]",
            boardTipsJson = "[]"
        )
        val firstQuestion = questions.first()
        val mistakeLog = QuestionAttemptLogEntity(
            questionId = firstQuestion.id,
            topicId = enrichedTopic.id,
            domainId = enrichedTopic.domainId,
            component = BleptComponent.SOCIAL_STUDIES.name,
            subject = "Politics & Governance",
            mode = "PRACTICE_DRILL",
            selectedIndex = (firstQuestion.correctIndex + 1) % 4,
            correctIndex = firstQuestion.correctIndex,
            isCorrect = false,
            timeSpentSeconds = 18,
            mistakeReason = MistakeReason.CONCEPT_GAP.name,
            rememberRule = "Check whether Amparo or Habeas Corpus applies to informational vs physical detention."
        )

        val integrated = LearningResourceIntegrator.integrateResources(
            topic = enrichedTopic,
            domain = domain,
            allCuratedSources = CuratedSourcesData.sources,
            importedSources = listOf(matchingSource, unrelatedSource),
            savedPdfs = listOf(savedPdf),
            importedLessons = listOf(relatedModule),
            sourceFolderResolver = { src ->
                if (src.id == 10L) BleptComponent.SOCIAL_STUDIES else BleptComponent.GENERAL_EDUCATION
            },
            pdfFolderResolver = { BleptComponent.SOCIAL_STUDIES },
            topicQuestions = questions,
            mistakeLogs = listOf(mistakeLog)
        )

        assertTrue(integrated.curatedSources.any { it.id == "src_1987_consti" })
        assertEquals(1, integrated.userSourceMatches.size)
        assertEquals("1987 Constitution Bill of Rights Reviewer", integrated.userSourceMatches.single().title)
        assertTrue(integrated.userSourceMatches.single().matchingExcerpts.first().contains("due process", ignoreCase = true))
        assertTrue(integrated.savedPdfMatches.any { it.pdfId == 20L })
        assertTrue(integrated.relatedModules.any { it.lessonId == "custom_consti_1" })
        assertEquals(questions.size, integrated.questionAnalytics.totalCount)
        assertTrue(integrated.questionAnalytics.decisionRules.isNotEmpty())
        assertEquals(1, integrated.mistakeRadar.size)
        assertEquals("Concept gap", integrated.mistakeRadar.single().mistakeReason)
    }

    @Test
    fun topicDeepSynthesisEngineBuildsResourceGroundedPromptAndSerializesBriefOffline() = runBlocking {
        val rawTopic = SaliganContentCatalog.findTopic("top_pe_assessment")!!
        val enriched = LearningResourceIntegrator.resolveEnrichedTopic(rawTopic.id, rawTopic, null)!!
        val domain = SaliganContentCatalog.findDomain(enriched.domainId)
        val questions = SaliganContentCatalog.questionsForTopic(enriched.id)

        val userSource = ImportedSourceEntity(
            id = 5L,
            title = "TOS & Rubrics Notes",
            fileName = "tos_rubrics.txt",
            sourceType = ImportedSourceType.TEXT.name,
            mimeType = "text/plain",
            fileSizeBytes = 200L,
            extractedText = "Analytic rubrics score each criterion separately to guide targeted formative feedback.",
            pageCount = 1
        )
        val integrated = LearningResourceIntegrator.integrateResources(
            topic = enriched,
            domain = domain,
            allCuratedSources = CuratedSourcesData.sources,
            importedSources = listOf(userSource),
            savedPdfs = emptyList(),
            importedLessons = emptyList(),
            sourceFolderResolver = { BleptComponent.PROFESSIONAL_EDUCATION },
            pdfFolderResolver = { BleptComponent.PROFESSIONAL_EDUCATION },
            topicQuestions = questions,
            mistakeLogs = emptyList()
        )

        var capturedPrompt = ""
        val engine = TopicDeepSynthesisEngine(
            aiClient = TopicDeepSynthesisClient { prompt ->
                capturedPrompt = prompt
                """
                {
                  "causalLogicChain": "Criterion alignment ensures formative feedback targets specific performance gaps rather than global letter grades.",
                  "analyticDistinctions": ["Analytic vs Holistic Rubric — use analytic for diagnostic feedback."],
                  "sourceBackedClaims": [{"claim": "Analytic rubrics isolate criteria for formative coaching.", "source": "TOS & Rubrics Notes"}],
                  "boardDecisionMatrix": ["When a stem highlights diagnostic coaching, eliminate holistic scoring options."]
                }
                """.trimIndent()
            },
            clock = { 1_750_000_000_000L }
        )

        val brief = engine.synthesizeTopic(enriched, domain, integrated, questions).getOrThrow()
        assertTrue(capturedPrompt.contains("TOS & Rubrics Notes"))
        assertTrue(capturedPrompt.contains("Analytic rubrics score each criterion"))
        assertEquals(1_750_000_000_000L, brief.generatedAt)
        assertEquals(1, brief.sourceBackedClaims.size)

        val json = TopicDeepSynthesisEngine.serializeBrief(brief)
        val restored = TopicDeepSynthesisEngine.deserializeBrief(json)
        assertNotNull(restored)
        assertEquals(brief.causalLogicChain, restored!!.causalLogicChain)
        assertEquals(brief.boardDecisionMatrix, restored.boardDecisionMatrix)
        assertTrue(restored.toSummaryNoteBlock().contains("AI Deep Analytical Brief"))
    }

    @Test
    fun sourceStudyGeneratorPopulatesFourStageRichContentJsonOnGeneratedLessons() = runBlocking {
        val chunk = SourceTextChunk(
            chunkIndex = 0,
            sourceName = "Ethics_Module.pdf",
            startPage = 1,
            endPage = 1,
            pageNumbers = listOf(1),
            text = "Utilitarianism judges actions by net consequences for overall welfare, whereas deontology anchors moral duty in universalizable maxims.",
            wordCount = 19
        )
        val json = """
            {
              "lesson": {
                "title": "Consequentialism vs Deontology",
                "component": "General Education",
                "subject": "Ethics",
                "tosTopic": "Ethics",
                "code": "ETH",
                "summary": "Contrasts teleological outcome calculus with Kantian duty ethics.",
                "overview": "Utilitarianism maximizes welfare; deontology prioritizes categorical duties.",
                "estimatedMinutes": 12,
                "sections": [
                  { "heading": "Core Definitions", "bulletPoints": ["Utilitarianism evaluates consequences.", "Deontology evaluates moral duty."] }
                ],
                "keyTerms": [
                  { "term": "Categorical Imperative", "definition": "Universalizable moral duty binding regardless of outcome." }
                ],
                "boardTips": ["Contrast outcome maximization against non-negotiable duty."]
              },
              "questions": [
                {
                  "stem": "Which ethical framework evaluates moral acts strictly by universalizable duty rather than consequences?",
                  "choices": [
                    "Kantian deontology",
                    "Act utilitarianism",
                    "Ethical egoism",
                    "Cultural relativism"
                  ],
                  "correctIndex": 0,
                  "choiceRationales": [
                    "Deontology anchors moral duty in universalizable maxims regardless of consequences.",
                    "Utilitarianism judges actions by net consequences for overall welfare rather than duty.",
                    "Egoism optimizes self-interest instead of universalizable moral obligations.",
                    "Relativism reduces morality to local custom rather than universalizable duty."
                  ],
                  "sourceEvidence": "deontology anchors moral duty in universalizable maxims",
                  "difficulty": "INTERMEDIATE",
                  "cognitiveLevel": "UNDERSTAND"
                }
              ]
            }
        """.trimIndent()

        val generator = SourceStudyGenerator(aiClient = StudyChunkJsonClient { json })
        val outcome = generator.generateFromChunks(listOf(chunk)).getOrThrow()
        val generatedLesson = outcome.lessons.single()

        assertEquals(ReviewStatus.PENDING, CustomContentCodec.lessonReviewStatus(generatedLesson))
        val rich = CustomContentCodec.deserializeRichContent(generatedLesson.richContentJson)
        assertNotNull(rich)
        assertEquals(RichSectionType.entries.toSet(), rich!!.sections.map { it.type }.toSet())
    }
}
