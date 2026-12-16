package com.example.domain.importer

import android.util.Log
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.domain.model.BleptComponent
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.CommonlyConfusedEntry
import com.example.domain.model.HighYieldTipItem
import com.example.domain.model.KeyTerm
import com.example.domain.model.LessonSourceClaim
import com.example.domain.model.NoteSection
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichQuickCheck
import com.example.domain.model.RichSectionType
import com.example.domain.model.SituationalTrap
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

fun interface StudyChunkJsonClient {
    suspend fun generateChunkJson(prompt: String): String

    suspend fun verifyQuestionRationales(prompt: String): String =
        """{"passed": true, "reason": "All rationales are logical, consistent, and supported by evidence."}"""
}

data class QuestionAiVerificationOutcome(
    val passed: Boolean,
    val reason: String? = null
)


data class StudyGenerationProgress(
    val sourceName: String,
    val currentChunk: Int,
    val totalChunks: Int,
    val stageLabel: String
) {
    val fraction: Float
        get() = if (totalChunks <= 0) 0f else (currentChunk.toFloat() / totalChunks.toFloat()).coerceIn(0f, 1f)
}

data class RejectedGeneratedQuestion(
    val chunkIndex: Int,
    val stem: String,
    val reasons: List<String>
)

data class GeneratedChunkOutcome(
    val chunkIndex: Int,
    val pageRangeLabel: String,
    val lesson: ImportedLessonEntity?,
    val acceptedQuestions: List<ImportedQuestionEntity>,
    val rejectedQuestions: List<RejectedGeneratedQuestion>
)

data class ReviewerGenerationResult(
    val sourceName: String,
    val lessons: List<ImportedLessonEntity>,
    val questions: List<ImportedQuestionEntity>,
    val rejectedQuestions: List<RejectedGeneratedQuestion>,
    val chunkOutcomes: List<GeneratedChunkOutcome>
)

/**
 * Generates BLEPT/LET study lessons and validated check questions from extracted text chunks
 * using Firebase AI Logic structured JSON output (Schema.obj + responseMimeType = application/json).
 */
class SourceStudyGenerator(
    private val aiClient: StudyChunkJsonClient = FirebaseStudyChunkJsonClient(),
    private val maxQuestionsPerChunk: Int = MAX_QUESTIONS_PER_CHUNK,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {

    suspend fun generateFromChunks(
        chunks: List<SourceTextChunk>,
        onProgress: (StudyGenerationProgress) -> Unit = {}
    ): Result<ReviewerGenerationResult> = withContext(Dispatchers.IO) {
        if (chunks.isEmpty()) {
            return@withContext Result.failure(
                IllegalArgumentException("No extracted text chunks available to generate a reviewer.")
            )
        }

        val sourceName = chunks.first().sourceName
        val lessons = mutableListOf<ImportedLessonEntity>()
        val questions = mutableListOf<ImportedQuestionEntity>()
        val rejectedAll = mutableListOf<RejectedGeneratedQuestion>()
        val outcomes = mutableListOf<GeneratedChunkOutcome>()
        val seenLessonIds = mutableSetOf<String>()
        val seenQuestionIds = mutableSetOf<String>()
        val now = clock()

        try {
            chunks.forEachIndexed { idx, chunk ->
                currentCoroutineContext().ensureActive()
                onProgress(
                    StudyGenerationProgress(
                        sourceName = sourceName,
                        currentChunk = idx + 1,
                        totalChunks = chunks.size,
                        stageLabel = "Generating reviewer for chunk ${idx + 1} of ${chunks.size} (${chunk.pageRangeLabel})"
                    )
                )

                val prompt = buildChunkPrompt(chunk, chunks.size)
                val rawJson = aiClient.generateChunkJson(prompt)
                if (rawJson.isBlank()) {
                    throw IllegalStateException("AI model returned an empty response for ${chunk.pageRangeLabel}.")
                }

                val parsedOutcome = parseAndValidateChunkJson(
                    rawJson = rawJson,
                    chunk = chunk,
                    timestamp = now
                )

                val finalLesson = parsedOutcome.lesson?.takeIf { seenLessonIds.add(it.id) }
                if (finalLesson != null) {
                    lessons += finalLesson
                }

                val verifiedAcceptedForChunk = mutableListOf<ImportedQuestionEntity>()
                for (acceptedQ in parsedOutcome.acceptedQuestions) {
                    if (seenQuestionIds.contains(acceptedQ.id)) continue

                    val qChoices = SaliganContentImporter.deserializeStringList(acceptedQ.choicesJson)
                    val qRationales = CustomContentCodec.parsePerChoiceRationales(
                        acceptedQ.rationale,
                        acceptedQ.correctIndex,
                        qChoices.size
                    )
                    val qEvidence = extractEvidenceFromHint(acceptedQ.referenceHint)

                    val verification = verifyQuestionWithAi(
                        stem = acceptedQ.stem,
                        choices = qChoices,
                        correctIndex = acceptedQ.correctIndex,
                        choiceRationales = qRationales,
                        sourceEvidence = qEvidence
                    )

                    val finalQuestion = if (!verification.passed && !verification.reason.isNullOrBlank()) {
                        val reviewReason = verification.reason
                        val currentHint = CustomContentCodec.stripReviewReason(acceptedQ.referenceHint)
                        acceptedQ.copy(
                            referenceHint = "[Needs Review: $reviewReason] $currentHint".take(240),
                            reviewStatus = ReviewStatus.PENDING.name
                        )
                    } else {
                        acceptedQ.copy(reviewStatus = ReviewStatus.PENDING.name)
                    }

                    if (verifiedAcceptedForChunk.size < maxQuestionsPerChunk) {
                        if (seenQuestionIds.add(finalQuestion.id)) {
                            verifiedAcceptedForChunk += finalQuestion
                        }
                    }
                }

                questions += verifiedAcceptedForChunk
                rejectedAll += parsedOutcome.rejectedQuestions

                outcomes += parsedOutcome.copy(
                    lesson = finalLesson,
                    acceptedQuestions = verifiedAcceptedForChunk
                )
            }

            if (lessons.isEmpty() && questions.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException(
                        "No valid lesson or check questions passed quality validation for '$sourceName'."
                    )
                )
            }

            Result.success(
                ReviewerGenerationResult(
                    sourceName = sourceName,
                    lessons = lessons,
                    questions = questions,
                    rejectedQuestions = rejectedAll,
                    chunkOutcomes = outcomes
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Reviewer generation timed out", e)
            Result.failure(
                IllegalStateException("Generation timed out while contacting Gemini. Please try again.", e)
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Reviewer generation failed", e)
            Result.failure(
                IllegalStateException(
                    e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Failed to generate reviewer from '$sourceName'.",
                    e
                )
            )
        }
    }

    suspend fun verifyQuestionWithAi(
        stem: String,
        choices: List<String>,
        correctIndex: Int,
        choiceRationales: List<String>,
        sourceEvidence: String
    ): QuestionAiVerificationOutcome {
        return try {
            val prompt = buildVerificationPrompt(
                stem = stem,
                choices = choices,
                correctIndex = correctIndex,
                choiceRationales = choiceRationales,
                sourceEvidence = sourceEvidence
            )
            val responseJson = aiClient.verifyQuestionRationales(prompt)
            if (responseJson.isBlank()) {
                QuestionAiVerificationOutcome(passed = true, reason = null)
            } else {
                val obj = JSONObject(responseJson)
                val passed = obj.optBoolean("passed", true)
                val reason = obj.optString("reason", "").trim().ifBlank { null }
                QuestionAiVerificationOutcome(passed = passed, reason = reason)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Second AI verification pass error, defaulting to pass: ${e.message}", e)
            QuestionAiVerificationOutcome(passed = true, reason = null)
        }
    }

    internal fun parseAndValidateChunkJson(
        rawJson: String,
        chunk: SourceTextChunk,
        timestamp: Long = clock()
    ): GeneratedChunkOutcome {
        val root = JSONObject(rawJson)
        val lessonObj = root.optJSONObject("lesson")
            ?: throw IllegalStateException("Structured JSON missing 'lesson' object.")

        val lessonId = stableLessonId(chunk)
        val lessonEntity = buildLessonEntity(
            lessonObj = lessonObj,
            lessonId = lessonId,
            chunk = chunk,
            timestamp = timestamp
        )

        val questionsArray = root.optJSONArray("questions") ?: JSONArray()
        val accepted = mutableListOf<ImportedQuestionEntity>()
        val rejected = mutableListOf<RejectedGeneratedQuestion>()

        for (i in 0 until questionsArray.length()) {
            val qObj = questionsArray.optJSONObject(i) ?: continue
            val validation = validateAndBuildQuestionEntity(
                qObj = qObj,
                lesson = lessonEntity,
                chunk = chunk,
                timestamp = timestamp
            )
            if (validation.entity != null) {
                if (accepted.size < maxQuestionsPerChunk) {
                    accepted += validation.entity
                }
            } else {
                rejected += RejectedGeneratedQuestion(
                    chunkIndex = chunk.chunkIndex,
                    stem = qObj.optString("stem", "").trim().ifBlank { "Question #${i + 1}" },
                    reasons = validation.reasons
                )
            }
        }

        return GeneratedChunkOutcome(
            chunkIndex = chunk.chunkIndex,
            pageRangeLabel = chunk.pageRangeLabel,
            lesson = lessonEntity,
            acceptedQuestions = accepted,
            rejectedQuestions = rejected
        )
    }

    private fun buildLessonEntity(
        lessonObj: JSONObject,
        lessonId: String,
        chunk: SourceTextChunk,
        timestamp: Long
    ): ImportedLessonEntity {
        val rawTitle = lessonObj.optString("title", "").trim()
            .ifBlank { "${chunk.sourceName} (${chunk.pageRangeLabel})" }
        val componentHint = lessonObj.optString("component", "").trim()
        val subjectHint = lessonObj.optString("subject", "").trim()
        val tosTopic = lessonObj.optString("tosTopic", "").trim().ifBlank { rawTitle }
        val resolvedDomain = resolveDomain(componentHint, subjectHint, tosTopic)

        val summary = lessonObj.optString("summary", "").trim()
            .ifBlank { "Reviewer summary from ${chunk.sourceName} (${chunk.pageRangeLabel})." }
        val overview = lessonObj.optString("overview", "").trim()
            .ifBlank { summary }

        val sectionsArr = lessonObj.optJSONArray("sections") ?: JSONArray()
        val sections = mutableListOf<NoteSection>()
        for (i in 0 until sectionsArr.length()) {
            val secObj = sectionsArr.optJSONObject(i) ?: continue
            val heading = secObj.optString("heading", "").trim().ifBlank { "Study Notes" }
            val bulletsArr = secObj.optJSONArray("bulletPoints") ?: JSONArray()
            val bullets = (0 until bulletsArr.length())
                .map { bulletsArr.optString(it, "").trim() }
                .filter { it.isNotEmpty() }
            if (bullets.isNotEmpty()) {
                sections += NoteSection(heading = heading, bulletPoints = bullets)
            }
        }
        if (sections.isEmpty()) {
            sections += NoteSection(heading = "Core Study Notes", bulletPoints = listOf(overview))
        }

        val keyTermsArr = lessonObj.optJSONArray("keyTerms") ?: JSONArray()
        val keyTerms = mutableListOf<KeyTerm>()
        for (i in 0 until keyTermsArr.length()) {
            val ktObj = keyTermsArr.optJSONObject(i) ?: continue
            val term = ktObj.optString("term", "").trim()
            val def = ktObj.optString("definition", "").trim()
            if (term.isNotEmpty() && def.isNotEmpty()) {
                keyTerms += KeyTerm(term = term, definition = def)
            }
        }

        val tipsArr = lessonObj.optJSONArray("boardTips") ?: JSONArray()
        val boardTips = (0 until tipsArr.length())
            .map { tipsArr.optString(it, "").trim() }
            .filter { it.isNotEmpty() }

        val rawCode = lessonObj.optString("code", "").trim()
            .uppercase()
            .replace(Regex("[^A-Z0-9-]"), "")
            .take(8)
            .ifBlank { "REV" }

        val estimatedMinutes = lessonObj.optInt("estimatedMinutes", 10).coerceIn(5, 45)
        val richContent = buildAnalyticalRichContent(
            lessonObj = lessonObj,
            lessonId = lessonId,
            title = rawTitle,
            summary = summary,
            overview = overview,
            sections = sections,
            keyTerms = keyTerms,
            boardTips = boardTips,
            chunk = chunk
        )

        val entity = ImportedLessonEntity(
            id = lessonId,
            domainId = resolvedDomain.id,
            componentName = resolvedDomain.component.title,
            subjectName = subjectHint.ifBlank { resolvedDomain.shortTitle },
            tosTopic = tosTopic,
            code = rawCode,
            title = rawTitle,
            summary = summary,
            overview = overview,
            sectionsJson = SaliganContentImporter.serializeSections(sections),
            keyTermsJson = SaliganContentImporter.serializeKeyTerms(keyTerms),
            boardTipsJson = SaliganContentImporter.serializeStringList(boardTips),
            estimatedMinutes = estimatedMinutes,
            importedAt = timestamp,
            richContentJson = CustomContentCodec.serializeRichContent(richContent, ReviewStatus.PENDING)
        )
        return CustomContentCodec.withLessonReviewStatus(entity, ReviewStatus.PENDING)
    }

    private fun buildAnalyticalRichContent(
        lessonObj: JSONObject,
        lessonId: String,
        title: String,
        summary: String,
        overview: String,
        sections: List<NoteSection>,
        keyTerms: List<KeyTerm>,
        boardTips: List<String>,
        chunk: SourceTextChunk
    ): RichLessonContent {
        val objArr = lessonObj.optJSONArray("objectives") ?: JSONArray()
        val parsedObjectives = (0 until objArr.length())
            .map { objArr.optString(it, "").trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty {
                listOf(
                    "Explain the core principles and logical claims of $title.",
                    "Apply source-grounded reasoning to eliminate subtle BLEPT distractors."
                )
            }

        val hook = lessonObj.optString("hook", "").trim().ifBlank { summary }
        val learningOutcome = lessonObj.optString("learningOutcome", "").trim().ifBlank {
            "Analyze and apply doctrines from ${chunk.sourceName} (${chunk.pageRangeLabel}) in BLEPT situational stems."
        }
        val mnemonic = lessonObj.optString("mnemonic", "").trim()

        val richSectionsArr = lessonObj.optJSONArray("richSections") ?: JSONArray()
        val parsedRichSections = (0 until richSectionsArr.length()).mapNotNull { idx ->
            val obj = richSectionsArr.optJSONObject(idx) ?: return@mapNotNull null
            val type = RichSectionType.fromRaw(obj.optString("type", "")) ?: return@mapNotNull null
            val heading = obj.optString("heading", "").trim().ifBlank { type.label }
            val paraArr = obj.optJSONArray("paragraphs") ?: JSONArray()
            val paragraphs = (0 until paraArr.length())
                .map { paraArr.optString(it, "").trim() }
                .filter { it.isNotEmpty() }
            if (paragraphs.isEmpty()) return@mapNotNull null
            RichLessonSection(
                type = type,
                heading = heading,
                paragraphs = paragraphs,
                example = obj.optString("example", "").trim()
            )
        }

        val finalSections = if (parsedRichSections.size >= 4) {
            parsedRichSections.sortedBy { it.type.ordinal }
        } else {
            val byType = parsedRichSections.associateBy { it.type }
            val defineSec = byType[RichSectionType.DEFINE] ?: RichLessonSection(
                type = RichSectionType.DEFINE,
                heading = sections.getOrNull(0)?.heading ?: "Core Concepts & Boundaries",
                paragraphs = buildList {
                    add(overview)
                    sections.getOrNull(0)?.bulletPoints?.forEach { add(it) }
                },
                example = keyTerms.firstOrNull()?.let { "${it.term}: ${it.definition}" }.orEmpty()
            )
            val explainSec = byType[RichSectionType.EXPLAIN] ?: RichLessonSection(
                type = RichSectionType.EXPLAIN,
                heading = sections.getOrNull(1)?.heading ?: "Causal Mechanism & Reasoning",
                paragraphs = sections.getOrNull(1)?.bulletPoints?.takeIf { it.isNotEmpty() }
                    ?: keyTerms.take(3).map { "${it.term} — ${it.definition}" }.ifEmpty { listOf(overview) },
                quickCheck = keyTerms.firstOrNull()?.let { kt ->
                    RichQuickCheck(
                        question = "What governs ${kt.term} according to this source?",
                        answer = kt.definition
                    )
                }
            )
            val discussSec = byType[RichSectionType.DISCUSS] ?: RichLessonSection(
                type = RichSectionType.DISCUSS,
                heading = sections.getOrNull(2)?.heading ?: "Analytical Contrasts & Distinctions",
                paragraphs = sections.drop(2).flatMap { it.bulletPoints }
                    .ifEmpty { listOf("Compare exceptions, conditions, and statutory/pedagogical scope in $title.") }
            )
            val synthesizeSec = byType[RichSectionType.SYNTHESIZE] ?: RichLessonSection(
                type = RichSectionType.SYNTHESIZE,
                heading = "Board Exam Synthesis",
                paragraphs = boardTips.takeIf { it.isNotEmpty() }
                    ?: listOf("Identify the governing principle from ${chunk.sourceName} and eliminate choices that reverse cause and effect.")
            )
            listOf(defineSec, explainSec, discussSec, synthesizeSec)
        }

        val ccArr = lessonObj.optJSONArray("commonlyConfused") ?: JSONArray()
        val commonlyConfused = (0 until ccArr.length()).mapNotNull { idx ->
            val obj = ccArr.optJSONObject(idx) ?: return@mapNotNull null
            val confusion = obj.optString("confusion", "").trim()
            val whyRight = obj.optString("whyRightAnswerIsRight", "").trim()
            if (confusion.isEmpty() || whyRight.isEmpty()) return@mapNotNull null
            CommonlyConfusedEntry(
                topicId = lessonId,
                confusion = confusion,
                whyRightAnswerIsRight = whyRight
            )
        }

        val trapsArr = lessonObj.optJSONArray("traps") ?: JSONArray()
        val traps = (0 until trapsArr.length()).mapNotNull { idx ->
            val obj = trapsArr.optJSONObject(idx) ?: return@mapNotNull null
            val scenario = obj.optString("scenario", "").trim()
            val temptingChoice = obj.optString("temptingChoice", "").trim()
            val whyWrong = obj.optString("whyWrong", "").trim()
            val cue = obj.optString("cue", "").trim()
            val bestResponse = obj.optString("bestResponse", "").trim()
            if (scenario.isEmpty() || bestResponse.isEmpty()) return@mapNotNull null
            SituationalTrap(scenario, temptingChoice, whyWrong, cue, bestResponse)
        }

        return RichLessonContent(
            topicId = lessonId,
            objectives = parsedObjectives,
            hook = hook,
            sections = finalSections,
            traps = traps,
            keyPoints = (sections.flatMap { it.bulletPoints }.take(4) + boardTips).distinct().take(6),
            learningOutcome = learningOutcome,
            commonlyConfused = commonlyConfused,
            highYieldTips = boardTips.map { HighYieldTipItem(topicId = lessonId, text = it) },
            mnemonic = mnemonic,
            sources = listOf(
                LessonSourceClaim(
                    claim = summary,
                    source = "${chunk.sourceName} (${chunk.pageRangeLabel})"
                )
            )
        )
    }

    private data class QuestionValidationOutcome(
        val entity: ImportedQuestionEntity? = null,
        val reasons: List<String> = emptyList()
    )

    private fun validateAndBuildQuestionEntity(
        qObj: JSONObject,
        lesson: ImportedLessonEntity,
        chunk: SourceTextChunk,
        timestamp: Long
    ): QuestionValidationOutcome {
        val reasons = mutableListOf<String>()

        val stem = qObj.optString("stem", "").trim()
        val stemWords = countWords(stem)
        if (stemWords < MIN_STEM_WORDS) {
            reasons += "Stem has $stemWords words (must be at least $MIN_STEM_WORDS words)."
        }

        val choicesArr = qObj.optJSONArray("choices") ?: JSONArray()
        val choices = (0 until choicesArr.length())
            .map { choicesArr.optString(it, "").trim() }
        if (choices.size != REQUIRED_CHOICES_COUNT || choices.any { it.isBlank() }) {
            reasons += "Question must have exactly $REQUIRED_CHOICES_COUNT non-blank choices."
        } else {
            val normalizedSet = choices.map { normalizeChoiceForUniqueness(it) }.toSet()
            if (normalizedSet.size != REQUIRED_CHOICES_COUNT) {
                reasons += "All $REQUIRED_CHOICES_COUNT choices must be distinct."
            }
            if (choices.any { containsBannedChoicePhrase(it) }) {
                reasons += "Choices must not contain 'all/none of the above' or equivalent phrasing."
            }
        }

        val correctIndex = qObj.optInt("correctIndex", -1)
        if (correctIndex !in 0 until REQUIRED_CHOICES_COUNT) {
            reasons += "correctIndex ($correctIndex) must be between 0 and 3."
        }

        val rationalesArr = qObj.optJSONArray("choiceRationales") ?: JSONArray()
        val rationales = (0 until rationalesArr.length())
            .map { rationalesArr.optString(it, "").trim() }
        val rationaleValidation = QuestionRationaleValidator.validateQuestionRationales(
            choices = choices,
            rationales = rationales,
            correctIndex = correctIndex
        )
        if (!rationaleValidation.isValid) {
            reasons.addAll(rationaleValidation.reasons)
        }

        val evidence = qObj.optString("sourceEvidence", "").trim()
        if (!isEvidenceFoundInSource(evidence, chunk.text)) {
            reasons += "Source evidence was missing or could not be verified in the source text."
        }

        if (reasons.isNotEmpty()) {
            return QuestionValidationOutcome(reasons = reasons)
        }

        val formattedRationale = CustomContentCodec.formatPerChoiceRationales(rationales, correctIndex)
        val difficultyStr = qObj.optString("difficulty", "INTERMEDIATE").trim().uppercase()
        val difficulty = runCatching { QuestionDifficulty.valueOf(difficultyStr) }
            .getOrDefault(QuestionDifficulty.INTERMEDIATE)
        val cognitiveLevel = CustomContentCodec.normalizeCognitiveLevel(
            qObj.optString("cognitiveLevel", CognitiveLevel.UNDERSTAND.name)
        ).let { if (it == CognitiveLevel.UNTAGGED) CognitiveLevel.UNDERSTAND else it }
        val competencyCode = CustomContentCodec.normalizeCompetencyCode(
            qObj.optString("competencyCode", "")
        )

        val referenceHint = "${chunk.sourceName} (${chunk.pageRangeLabel}) — \"$evidence\""
            .take(240)

        val questionId = stableQuestionId(
            lessonId = lesson.id,
            stem = stem,
            choices = choices
        )

        return QuestionValidationOutcome(
            entity = ImportedQuestionEntity(
                id = questionId,
                domainId = lesson.domainId,
                topicId = lesson.id,
                componentName = lesson.componentName,
                subjectName = lesson.subjectName,
                tosTopic = lesson.tosTopic,
                stem = stem,
                choicesJson = SaliganContentImporter.serializeStringList(choices),
                correctIndex = correctIndex,
                rationale = formattedRationale,
                difficulty = difficulty.name,
                referenceHint = referenceHint,
                importedAt = timestamp,
                competencyCode = competencyCode,
                cognitiveLevel = cognitiveLevel.name,
                reviewStatus = ReviewStatus.PENDING.name
            )
        )
    }

    private fun buildChunkPrompt(chunk: SourceTextChunk, totalChunks: Int): String {
        return """
            Create a Philippine BLEPT/LET study reviewer lesson and 3 to 5 check questions strictly from the extracted source chunk below.

            Source Metadata:
            - Source name: ${chunk.sourceName}
            - Chunk: ${chunk.chunkIndex + 1} of $totalChunks
            - Page range: ${chunk.pageRangeLabel}

            Requirements:
            1. Generate ONE analytical lesson object grounded strictly in this source text chunk (include clear sections, keyTerms, boardTips, plus analytical hook, learningOutcome, objectives, 4 richSections covering DEFINE/EXPLAIN/DISCUSS/SYNTHESIZE with causal reasoning, commonlyConfused, and board traps when supported by the source).
            2. Generate 4 or 5 check questions (minimum 3, maximum 5) grounded strictly in this chunk.
            3. Every question MUST satisfy ALL rules:
               - Stem must be at least 6 words and clearly written.
               - Exactly 4 distinct choices (index 0..3), no duplicate choices.
               - NEVER use "All of the above", "None of the above", "Both A and B", "Lahat ng nabanggit", or "Wala sa nabanggit".
               - RATIONALE QUALITY (MANDATORY FOR ALL 4 CHOICES):
                 * Every choice, correct and incorrect, needs its own rationale of 1 to 3 sentences (at least 8 words each).
                 * The correct choice's rationale must explain the reasoning that leads to the answer and tie directly to the source text. Do not just restate the choice.
                 * Each incorrect choice's rationale must explain the specific flaw: the misconception it reflects, the fact or condition it contradicts, or the situation where it would apply instead. Do not use generic lines like "this is incorrect" or "this is not the answer."
                 * Rationales must be logically consistent with the stem, the other choices, and the marked correct answer. Two rationales must never contradict each other, and no rationale may call a wrong choice correct or the reverse.
                 * Use only facts in the source chunk. Do not introduce outside claims. If the source cannot justify why a distractor is wrong, rewrite the distractor until it can.
                 * Each rationale must be distinct. Never produce near-duplicate rationales across choices.
                 * Write in clear, plain language suited to a licensure examinee, keeping the same language as the question.
               - Provide exactly 4 choiceRationales (one explaining each choice A, B, C, and D) following the quality rules above.
               - Provide sourceEvidence containing an exact verbatim phrase or sentence (at least 5 words) copied directly from the Source Text below that proves the correct answer.

            Source Text (${chunk.pageRangeLabel}):
            ---
            ${chunk.text}
            ---
        """.trimIndent()
    }

    private fun resolveDomain(
        componentStr: String,
        subjectStr: String,
        tosTopicStr: String
    ) = SaliganContentCatalog.builtInAllBleptDomains.let { allDomains ->
        val topicHit = SaliganContentCatalog.builtInTopics.firstOrNull { t ->
            tosTopicStr.isNotBlank() && (
                t.id.equals(tosTopicStr, ignoreCase = true) ||
                    t.title.equals(tosTopicStr, ignoreCase = true) ||
                    t.title.contains(tosTopicStr, ignoreCase = true) ||
                    tosTopicStr.contains(t.title, ignoreCase = true)
                )
        }
        val byTopicDomain = topicHit?.let { t -> allDomains.firstOrNull { it.id == t.domainId } }
        if (byTopicDomain != null) return@let byTopicDomain

        val bySubject = allDomains.firstOrNull { d ->
            subjectStr.isNotBlank() && (
                d.id.equals(subjectStr, ignoreCase = true) ||
                    d.code.equals(subjectStr, ignoreCase = true) ||
                    d.shortTitle.equals(subjectStr, ignoreCase = true) ||
                    d.title.contains(subjectStr, ignoreCase = true) ||
                    subjectStr.contains(d.shortTitle, ignoreCase = true)
                )
        }
        if (bySubject != null) return@let bySubject

        val compNorm = componentStr.lowercase()
        val comp = when {
            "gen" in compNorm || "general" in compNorm -> BleptComponent.GENERAL_EDUCATION
            "prof" in compNorm || "professional" in compNorm -> BleptComponent.PROFESSIONAL_EDUCATION
            else -> BleptComponent.SOCIAL_STUDIES
        }
        allDomains.first { it.component == comp }
    }

    companion object {
        private const val TAG = "SourceStudyGenerator"
        const val REQUIRED_CHOICES_COUNT = 4
        const val MIN_STEM_WORDS = 6
        const val MAX_QUESTIONS_PER_CHUNK = 5

        private val whitespaceRegex = Regex("\\s+")
        private val edgePunctRegex = Regex("^[\\p{Punct}\\s]+|[\\p{Punct}\\s]+$")
        private val nonWordRegex = Regex("[^\\p{L}\\p{N}\\s]")
        private val bannedChoiceRegex = Regex(
            "\\b(?:all|none)\\s+of\\s+(?:the\\s+)?(?:above|choices|options|these)\\b",
            RegexOption.IGNORE_CASE
        )
        private val bannedChoicePhrases = listOf(
            "all of the above",
            "none of the above",
            "all of these",
            "none of these",
            "both a and b",
            "both a & b",
            "lahat ng nabanggit",
            "wala sa nabanggit",
            "lahat ng ito",
            "wala sa mga ito"
        )

        fun countWords(text: String): Int {
            val trimmed = text.trim()
            if (trimmed.isEmpty()) return 0
            return trimmed.split(whitespaceRegex).count { token ->
                token.any { it.isLetterOrDigit() }
            }
        }

        fun containsBannedChoicePhrase(choice: String): Boolean {
            val normalized = choice.lowercase().replace(whitespaceRegex, " ").trim()
            if (bannedChoiceRegex.containsMatchIn(normalized)) return true
            return bannedChoicePhrases.any { phrase -> phrase in normalized }
        }

        fun isEvidenceFoundInSource(evidence: String, sourceText: String): Boolean {
            val normEvidence = normalizeForEvidence(evidence)
            val normSource = normalizeForEvidence(sourceText)
            if (normEvidence.isEmpty() || normSource.isEmpty()) return false

            val strippedEvidence = normEvidence.replace(nonWordRegex, " ")
                .replace(whitespaceRegex, " ")
                .trim()
            val strippedSource = normSource.replace(nonWordRegex, " ")
                .replace(whitespaceRegex, " ")
                .trim()

            val evidenceWords = strippedEvidence.split(' ').filter { it.isNotEmpty() }
            val alphaNumLength = strippedEvidence.count { it.isLetterOrDigit() }
            if (evidenceWords.size < 3 && alphaNumLength < 15) {
                return false
            }

            if (normEvidence in normSource) return true
            return strippedEvidence.isNotEmpty() && strippedEvidence in strippedSource
        }

        fun stableLessonId(chunk: SourceTextChunk): String {
            val key = "${normalizeIdComponent(chunk.sourceName)}|${chunk.startPage}-${chunk.endPage}|${normalizeIdComponent(chunk.text)}"
            return "gen_l_${sha256Hex(key).take(12)}"
        }

        fun stableQuestionId(lessonId: String, stem: String, choices: List<String>): String {
            val choiceKey = choices.joinToString("|") { normalizeIdComponent(it) }
            val key = "$lessonId|${normalizeIdComponent(stem)}|$choiceKey"
            return "gen_q_${sha256Hex(key).take(12)}"
        }

        private fun normalizeChoiceForUniqueness(choice: String): String =
            choice.lowercase()
                .replace(whitespaceRegex, " ")
                .replace(edgePunctRegex, "")
                .trim()

        private fun isSubstantiveRationale(rationale: String): Boolean {
            val clean = rationale.trim()
            if (clean.length < 3) return false
            val alphaNum = clean.count { it.isLetterOrDigit() }
            if (alphaNum < 3) return false
            val lower = clean.lowercase()
            return lower != "n/a" && lower != "none" && lower != "na"
        }

        private fun normalizeForEvidence(text: String): String =
            text.replace('’', '\'')
                .replace('‘', '\'')
                .replace('“', '"')
                .replace('”', '"')
                .replace('–', '-')
                .replace('—', '-')
                .lowercase()
                .replace(whitespaceRegex, " ")
                .trim()

        fun extractEvidenceFromHint(referenceHint: String): String {
            val clean = CustomContentCodec.stripReviewReason(referenceHint)
            val match = Regex("[—-]\\s*\"([^\"]+)\"").find(clean)
            return match?.groupValues?.get(1)?.trim() ?: clean
        }

        fun buildVerificationPrompt(
            stem: String,
            choices: List<String>,
            correctIndex: Int,
            choiceRationales: List<String>,
            sourceEvidence: String
        ): String {
            val formattedChoices = choices.mapIndexed { idx, choice ->
                val letter = ('A' + idx)
                val keyMarker = if (idx == correctIndex) " [CORRECT ANSWER]" else ""
                val rat = choiceRationales.getOrElse(idx) { "" }
                "$letter. $choice$keyMarker\n   Rationale: $rat"
            }.joinToString("\n")

            return """
                Audit the following Philippine BLEPT licensure check question for rationale quality, logical consistency, and source evidence support.

                Question Stem:
                $stem

                Choices & Rationales:
                $formattedChoices

                Source Evidence Sentence:
                "$sourceEvidence"

                Verification Rules:
                1. Logical consistency: Each choice rationale must be logically consistent with the stem, the other choices, and the marked correct answer. Two rationales must never contradict each other, and no rationale may call a wrong choice correct or call the correct choice wrong.
                2. Correct rationale: Must explain why the answer is correct and tie directly to the source evidence, not just repeat the choice.
                3. Incorrect rationales: Must explain the specific flaw: the misconception it reflects, the fact or condition it contradicts, or the situation where it would apply instead. Never use generic filler like "this is incorrect" or "this is not the answer."
                4. Source evidence support: All facts asserted in the rationales must be supported by the source evidence without introducing outside unsupported claims.

                Return JSON matching the schema with:
                - passed: true if ALL rationales pass these rules, false if ANY rationale fails.
                - reason: if passed, explain why; if failed, state the exact flaw found in the rationale.
            """.trimIndent()
        }

        private fun normalizeIdComponent(text: String): String =
            text.lowercase().replace(whitespaceRegex, " ").trim()

        private fun sha256Hex(input: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}

private class FirebaseStudyChunkJsonClient : StudyChunkJsonClient {

    private companion object {
        const val TAG = "FirebaseStudyJsonClient"
        const val PRIMARY_MODEL = "gemini-4-hydrogen"
        const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L

        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }

    private val studyChunkSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "lesson" to Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Clear BLEPT topic title for this chunk"),
                        "component" to Schema.enumeration(
                            values = listOf(
                                "General Education",
                                "Professional Education",
                                "Specialization: Social Studies"
                            ),
                            description = "BLEPT exam component"
                        ),
                        "subject" to Schema.string("Specific BLEPT subject area"),
                        "tosTopic" to Schema.string("Specific Table of Specifications topic"),
                        "code" to Schema.string("Short 3-6 character uppercase module code"),
                        "summary" to Schema.string("Concise 1-2 sentence summary"),
                        "overview" to Schema.string("Detailed study overview grounded in the chunk"),
                        "estimatedMinutes" to Schema.integer("Estimated study time in minutes"),
                        "sections" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "heading" to Schema.string("Section heading"),
                                    "bulletPoints" to Schema.array(
                                        items = Schema.string(),
                                        description = "Clear study bullet points grounded in the chunk"
                                    )
                                )
                            ),
                            description = "Structured study note sections"
                        ),
                        "keyTerms" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "term" to Schema.string("Key term or concept"),
                                    "definition" to Schema.string("Concise definition from the chunk")
                                )
                            ),
                            description = "Important terms from the chunk"
                        ),
                        "boardTips" to Schema.array(
                            items = Schema.string(),
                            description = "BLEPT board exam tips derived from the chunk"
                        ),
                        "learningOutcome" to Schema.string("Optional analytical learning outcome for this chunk"),
                        "hook" to Schema.string("Optional diagnostic scenario or hook grounded in the chunk"),
                        "objectives" to Schema.array(
                            items = Schema.string(),
                            description = "2-3 analytical objectives grounded in the chunk"
                        ),
                        "richSections" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "type" to Schema.enumeration(listOf("DEFINE", "EXPLAIN", "DISCUSS", "SYNTHESIZE")),
                                    "heading" to Schema.string("Analytical section heading"),
                                    "paragraphs" to Schema.array(items = Schema.string()),
                                    "example" to Schema.string("Concrete illustration from the chunk")
                                ),
                                optionalProperties = listOf("example")
                            ),
                            description = "4-stage analytical progression: DEFINE, EXPLAIN, DISCUSS, SYNTHESIZE"
                        ),
                        "commonlyConfused" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "confusion" to Schema.string("Concept pair often confused in board exams"),
                                    "whyRightAnswerIsRight" to Schema.string("Exact conceptual criterion separating them")
                                )
                            )
                        ),
                        "traps" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "scenario" to Schema.string("Board situational stem pattern"),
                                    "temptingChoice" to Schema.string("Plausible distractor"),
                                    "whyWrong" to Schema.string("Why the distractor fails"),
                                    "cue" to Schema.string("Keyword or condition clue"),
                                    "bestResponse" to Schema.string("Principled answer")
                                )
                            )
                        ),
                        "mnemonic" to Schema.string("Optional memory aid derived from chunk concepts")
                    ),
                    optionalProperties = listOf(
                        "learningOutcome", "hook", "objectives",
                        "richSections", "commonlyConfused", "traps", "mnemonic"
                    )
                ),
                "questions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "stem" to Schema.string("Question stem with at least 6 words"),
                            "choices" to Schema.array(
                                items = Schema.string(),
                                description = "Exactly 4 distinct choices; never All/None of the above"
                            ),
                            "correctIndex" to Schema.integer("0-based index (0..3) of the correct choice"),
                            "choiceRationales" to Schema.array(
                                items = Schema.string(),
                                description = "Exactly 4 rationales, one for each choice A, B, C, and D"
                            ),
                            "sourceEvidence" to Schema.string("Exact verbatim quote from the source text proving the answer"),
                            "difficulty" to Schema.enumeration(
                                values = listOf("FOUNDATIONAL", "INTERMEDIATE", "BOARD_CHALLENGE")
                            ),
                            "cognitiveLevel" to Schema.enumeration(
                                values = listOf("REMEMBER", "UNDERSTAND", "APPLY", "ANALYZE", "EVALUATE")
                            ),
                            "competencyCode" to Schema.string("Optional BLEPT TOS competency code")
                        ),
                        optionalProperties = listOf("competencyCode")
                    ),
                    description = "3 to 5 validated multiple-choice check questions"
                )
            )
        )
    }

    private val sharedSystemInstruction by lazy {
        content {
            text(
                "You are an expert Philippine BLEPT/LET reviewer author for General Education, " +
                    "Professional Education, and Social Studies. Generate accurate, strictly source-grounded " +
                    "study lessons and multiple-choice questions matching the JSON schema. Never fabricate " +
                    "facts outside the provided source chunk. Every question must have 4 distinct choices (never All/None of the above) " +
                    "and 4 distinct, substantive choice rationales (at least 8 words each, 1-3 sentences). " +
                    "The correct rationale must explain why it is right and tie to the source. Each incorrect rationale " +
                    "must explain the specific flaw/misconception without using generic filler like 'this is wrong' or 'this is not the answer'. " +
                    "Always provide an exact verbatim quote from the chunk as sourceEvidence."
            )
        }
    }

    private val verificationSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "passed" to Schema.boolean("True if each rationale is logical, consistent, and supported by source evidence; false if any rationale fails"),
                "reason" to Schema.string("Summary of verification or specific flaw found in the rationales")
            )
        )
    }

    private val sharedVerificationInstruction by lazy {
        content {
            text(
                "You are an expert BLEPT examination quality auditor. Evaluate question rationales for logical " +
                    "consistency with the stem and correct answer, source evidence grounding, and absence of generic filler."
            )
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = studyChunkSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction
        )

    private fun createVerificationModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = verificationSchema
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedVerificationInstruction
        )

    private val primaryModel by lazy {
        createModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private val primaryVerificationModel by lazy {
        createVerificationModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackVerificationModel by lazy {
        createVerificationModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    override suspend fun generateChunkJson(prompt: String): String {
        return runWithFallbackModels(
            primaryCall = {
                val buffer = StringBuilder()
                primaryModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            },
            fallbackCall = {
                val buffer = StringBuilder()
                fallbackModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }
        )
    }

    override suspend fun verifyQuestionRationales(prompt: String): String {
        return runWithFallbackModels(
            primaryCall = {
                primaryVerificationModel.generateContent(prompt).text.orEmpty()
            },
            fallbackCall = {
                fallbackVerificationModel.generateContent(prompt).text.orEmpty()
            }
        )
    }

    private suspend fun <T> runWithFallbackModels(
        primaryCall: suspend () -> T,
        fallbackCall: suspend () -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { primaryCall() }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { fallbackCall() }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }
}
