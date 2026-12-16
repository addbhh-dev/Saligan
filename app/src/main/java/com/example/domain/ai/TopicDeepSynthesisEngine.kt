package com.example.domain.ai

import android.util.Log
import com.example.domain.analysis.IntegratedTopicResources
import com.example.domain.model.LessonSourceClaim
import com.example.domain.model.Question
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic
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

data class TopicDeepSynthesisBrief(
    val topicId: String,
    val generatedAt: Long,
    val causalLogicChain: String,
    val analyticDistinctions: List<String>,
    val sourceBackedClaims: List<LessonSourceClaim>,
    val boardDecisionMatrix: List<String>,
    val modelUsed: String = "gemini"
) {
    fun toSummaryNoteBlock(): String = buildString {
        appendLine("--- AI Deep Analytical Brief ---")
        appendLine("Causal Logic:")
        appendLine(causalLogicChain)
        if (analyticDistinctions.isNotEmpty()) {
            appendLine()
            appendLine("Analytic Distinctions:")
            analyticDistinctions.forEach { appendLine("• $it") }
        }
        if (boardDecisionMatrix.isNotEmpty()) {
            appendLine()
            appendLine("Board Decision Rules:")
            boardDecisionMatrix.forEach { appendLine("• $it") }
        }
    }.trim()
}

fun interface TopicDeepSynthesisClient {
    suspend fun generateSynthesisJson(prompt: String): String
}

class TopicDeepSynthesisEngine(
    private val aiClient: TopicDeepSynthesisClient = FirebaseTopicDeepSynthesisClient(),
    private val clock: () -> Long = { System.currentTimeMillis() }
) {

    suspend fun synthesizeTopic(
        topic: SyllabusTopic,
        domain: SyllabusDomain?,
        resources: IntegratedTopicResources,
        topicQuestions: List<Question>
    ): Result<TopicDeepSynthesisBrief> = withContext(Dispatchers.IO) {
        try {
            currentCoroutineContext().ensureActive()
            val prompt = buildSynthesisPrompt(
                topic = topic,
                domain = domain,
                resources = resources,
                topicQuestions = topicQuestions
            )
            val rawJson = aiClient.generateSynthesisJson(prompt)
            if (rawJson.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Deep synthesis returned an empty response. Please try again.")
                )
            }
            val brief = parseAiResponseJson(
                rawJson = rawJson,
                topicId = topic.id,
                generatedAt = clock()
            )
            Result.success(brief)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Deep synthesis timed out", e)
            Result.failure(
                IllegalStateException("Synthesis timed out while contacting Gemini. Please try again.", e)
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Deep synthesis failed", e)
            Result.failure(
                IllegalStateException(
                    e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Could not synthesize deep brief right now.",
                    e
                )
            )
        }
    }

    internal fun buildSynthesisPrompt(
        topic: SyllabusTopic,
        domain: SyllabusDomain?,
        resources: IntegratedTopicResources,
        topicQuestions: List<Question>
    ): String {
        val coreSectionsText = topic.richContent?.sections
            ?.joinToString("\n") { sec ->
                "- [${sec.type.label}] ${sec.heading}: ${sec.paragraphs.firstOrNull().orEmpty().take(260)}"
            }
            ?: topic.studyNotes.sections.joinToString("\n") { sec ->
                "- ${sec.heading}: ${sec.bulletPoints.take(2).joinToString("; ")}"
            }

        val curatedText = resources.curatedSources.joinToString("\n") { src ->
            "- ${src.title} (${src.authorOrAgency}, ${src.yearOrEdition}): ${src.letFocusPoints.joinToString("; ")}"
        }.ifBlank { "None matched directly." }

        val userSourcesText = resources.userSourceMatches.joinToString("\n") { src ->
            val excerpts = src.matchingExcerpts.joinToString(" | ") { "\"$it\"" }
            "- [${src.sourceType}] ${src.title} (${src.componentLabel}): $excerpts"
        }.ifBlank { "No user-imported text matches for this topic yet." }

        val customModulesText = resources.relatedModules.joinToString("\n") { mod ->
            "- ${mod.title}: ${mod.summary.take(180)}"
        }.ifBlank { "None." }

        val trapRulesText = resources.questionAnalytics.decisionRules.joinToString("\n") { rule ->
            "- $rule"
        }.ifBlank {
            topicQuestions.take(4).joinToString("\n") { "- ${it.stem.take(120)}" }
        }

        val mistakeText = resources.mistakeRadar.joinToString("\n") { m ->
            "- Missed item (${m.mistakeReason}): ${m.stemSnippet} -> Rule: ${m.rememberRule}"
        }.ifBlank { "No logged personal mistakes for this topic." }

        return """
            Produce a rigorous, logical, analytical Philippine BLEPT/LET synthesis brief combining built-in scholarship AND the examinee's personal imported sources below.

            TOPIC: ${topic.title} (${domain?.code.orEmpty()} - ${domain?.title ?: "BLEPT"})
            SUMMARY: ${topic.summary}

            BUILT-IN DEEP RESEARCH CORE:
            $coreSectionsText

            MATCHED PRIMARY & STATUTORY REFERENCES:
            $curatedText

            EXAMINEE'S PERSONAL IMPORTED SOURCES (PRIORITIZE INTEGRATING THESE):
            $userSourcesText

            RELATED IMPORTED MODULES:
            $customModulesText

            QUESTION-BANK REASONING & TRAP PATTERNS:
            $trapRulesText

            EXAMINEE'S LOGGED MISTAKES IN THIS TOPIC:
            $mistakeText

            REQUIREMENTS:
            1. causalLogicChain: Write a tight, high-density 2-4 sentence logical chain showing WHY principles cause institutional, classroom, or historical outcomes (never generic definitions).
            2. analyticDistinctions: Provide 3-4 sharp analytical contrasts ("Concept X vs Concept Y — how BLEPT stems separate them").
            3. sourceBackedClaims: Provide 2-4 claims integrating the examinee's personal imported sources and curated statutory/academic references, naming the exact source title in 'source'.
            4. boardDecisionMatrix: Provide 3-4 actionable elimination/decision heuristics for board-level situational stems (explicitly addressing any logged mistake patterns above).
        """.trimIndent()
    }

    internal fun parseAiResponseJson(
        rawJson: String,
        topicId: String,
        generatedAt: Long
    ): TopicDeepSynthesisBrief {
        val root = JSONObject(rawJson)
        val causalChain = root.optString("causalLogicChain", "").trim()
            .ifBlank { throw IllegalStateException("Deep synthesis missing causal logic chain.") }

        val distinctionsArr = root.optJSONArray("analyticDistinctions") ?: JSONArray()
        val distinctions = (0 until distinctionsArr.length())
            .map { distinctionsArr.optString(it, "").trim() }
            .filter { it.isNotEmpty() }

        val claimsArr = root.optJSONArray("sourceBackedClaims") ?: JSONArray()
        val claims = (0 until claimsArr.length()).mapNotNull { idx ->
            val obj = claimsArr.optJSONObject(idx) ?: return@mapNotNull null
            val claim = obj.optString("claim", "").trim()
            val source = obj.optString("source", "").trim()
            if (claim.isNotEmpty() && source.isNotEmpty()) LessonSourceClaim(claim, source) else null
        }

        val matrixArr = root.optJSONArray("boardDecisionMatrix") ?: JSONArray()
        val matrix = (0 until matrixArr.length())
            .map { matrixArr.optString(it, "").trim() }
            .filter { it.isNotEmpty() }

        return TopicDeepSynthesisBrief(
            topicId = topicId,
            generatedAt = generatedAt,
            causalLogicChain = causalChain,
            analyticDistinctions = distinctions,
            sourceBackedClaims = claims,
            boardDecisionMatrix = matrix
        )
    }

    companion object {
        private const val TAG = "TopicDeepSynthesis"

        fun serializeBrief(brief: TopicDeepSynthesisBrief): String {
            return JSONObject().apply {
                put("topicId", brief.topicId)
                put("generatedAt", brief.generatedAt)
                put("causalLogicChain", brief.causalLogicChain)
                put("analyticDistinctions", JSONArray(brief.analyticDistinctions))
                put(
                    "sourceBackedClaims",
                    JSONArray().apply {
                        brief.sourceBackedClaims.forEach { c ->
                            put(JSONObject().apply {
                                put("claim", c.claim)
                                put("source", c.source)
                            })
                        }
                    }
                )
                put("boardDecisionMatrix", JSONArray(brief.boardDecisionMatrix))
                put("modelUsed", brief.modelUsed)
            }.toString()
        }

        fun deserializeBrief(json: String?): TopicDeepSynthesisBrief? {
            val raw = json?.trim().orEmpty()
            if (raw.isEmpty()) return null
            return runCatching {
                val obj = JSONObject(raw)
                val topicId = obj.optString("topicId", "").trim()
                val causal = obj.optString("causalLogicChain", "").trim()
                if (topicId.isEmpty() || causal.isEmpty()) return@runCatching null

                val distinctionsArr = obj.optJSONArray("analyticDistinctions") ?: JSONArray()
                val distinctions = (0 until distinctionsArr.length())
                    .map { distinctionsArr.optString(it, "").trim() }
                    .filter { it.isNotEmpty() }

                val claimsArr = obj.optJSONArray("sourceBackedClaims") ?: JSONArray()
                val claims = (0 until claimsArr.length()).mapNotNull { idx ->
                    val cObj = claimsArr.optJSONObject(idx) ?: return@mapNotNull null
                    val claim = cObj.optString("claim", "").trim()
                    val source = cObj.optString("source", "").trim()
                    if (claim.isNotEmpty() && source.isNotEmpty()) LessonSourceClaim(claim, source) else null
                }

                val matrixArr = obj.optJSONArray("boardDecisionMatrix") ?: JSONArray()
                val matrix = (0 until matrixArr.length())
                    .map { matrixArr.optString(it, "").trim() }
                    .filter { it.isNotEmpty() }

                TopicDeepSynthesisBrief(
                    topicId = topicId,
                    generatedAt = obj.optLong("generatedAt", 0L),
                    causalLogicChain = causal,
                    analyticDistinctions = distinctions,
                    sourceBackedClaims = claims,
                    boardDecisionMatrix = matrix,
                    modelUsed = obj.optString("modelUsed", "gemini").ifBlank { "gemini" }
                )
            }.getOrNull()
        }
    }
}

private class FirebaseTopicDeepSynthesisClient : TopicDeepSynthesisClient {

    private companion object {
        const val TAG = "FirebaseDeepSynthesis"
        const val PRIMARY_MODEL = "gemini-4-hydrogen"
        const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L

        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable", "overloaded", "high demand", "resource exhausted",
            "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
        )
    }

    private val synthesisSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "causalLogicChain" to Schema.string("2-4 sentence causal and logical synthesis explaining why principles govern outcomes"),
                "analyticDistinctions" to Schema.array(
                    items = Schema.string(),
                    description = "3-4 sharp concept contrasts separating closely related BLEPT ideas"
                ),
                "sourceBackedClaims" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "claim" to Schema.string("Specific analytical proposition grounded in provided sources"),
                            "source" to Schema.string("Exact source title or legal/scholarly authority")
                        )
                    ),
                    description = "2-4 claims integrating matched primary references and personal sources"
                ),
                "boardDecisionMatrix" to Schema.array(
                    items = Schema.string(),
                    description = "3-4 board-exam elimination and decision rules"
                )
            )
        )
    }

    private val systemInstruction by lazy {
        content {
            text(
                "You are a senior Philippine BLEPT/LET academic analyst. Synthesize deep causal " +
                    "mechanisms, conceptual distinctions, and board-level elimination heuristics by uniting " +
                    "built-in disciplinary scholarship with the user's matched sources. Avoid vague " +
                    "definitions or generic study advice; cite only authorities and excerpts provided."
            )
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = synthesisSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemInstruction
        )

    private val primaryModel by lazy { createModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackModel by lazy { createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    override suspend fun generateSynthesisJson(prompt: String): String {
        return runWithFallbackModels(
            primaryCall = {
                val buffer = StringBuilder()
                primaryModel.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.takeIf { it.isNotEmpty() }?.let { buffer.append(it) }
                }
                buffer.toString()
            },
            fallbackCall = {
                val buffer = StringBuilder()
                fallbackModel.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.takeIf { it.isNotEmpty() }?.let { buffer.append(it) }
                }
                buffer.toString()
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
            Log.w(TAG, "Primary synthesis timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary synthesis hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { fallbackCall() }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }
}
