package com.example.domain.importer

import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.CommonlyConfusedEntry
import com.example.domain.model.CommonlyConfusedTryIt
import com.example.domain.model.FlashcardItem
import com.example.domain.model.HighYieldTipItem
import com.example.domain.model.LessonSourceClaim
import com.example.domain.model.MythFactItem
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichQuickCheck
import com.example.domain.model.RichSectionType
import com.example.domain.model.SituationalTrap
import com.example.domain.model.UnitKeyFactsTable
import org.json.JSONArray
import org.json.JSONObject

object CustomContentCodec {

    private val bracketLineRegex = Regex("^\\s*\\[([A-Za-z])(?:\\s*-\\s*[^\\]]+)?]\\s*(.*)$")

    fun normalizeCompetencyCode(raw: String?): String =
        raw?.trim()?.replace(Regex("\\s+"), " ").orEmpty()

    fun normalizeCognitiveLevel(raw: String?): CognitiveLevel =
        CognitiveLevel.fromRaw(raw)

    fun normalizeReviewStatus(raw: String?): ReviewStatus =
        ReviewStatus.fromRaw(raw)

    fun lessonReviewStatus(entity: ImportedLessonEntity): ReviewStatus {
        val raw = entity.richContentJson.trim()
        if (raw.isEmpty()) return ReviewStatus.APPROVED
        return runCatching {
            val obj = JSONObject(raw)
            if (obj.has("reviewStatus")) {
                ReviewStatus.fromRaw(obj.optString("reviewStatus"))
            } else {
                ReviewStatus.APPROVED
            }
        }.getOrDefault(ReviewStatus.APPROVED)
    }

    fun withLessonReviewStatus(
        entity: ImportedLessonEntity,
        status: ReviewStatus
    ): ImportedLessonEntity {
        val existingObj = runCatching {
            val raw = entity.richContentJson.trim()
            if (raw.isEmpty()) JSONObject() else JSONObject(raw)
        }.getOrElse { JSONObject() }

        if (status == ReviewStatus.APPROVED) {
            existingObj.remove("reviewStatus")
            val nextJson = if (existingObj.length() == 0) "" else existingObj.toString()
            return entity.copy(richContentJson = nextJson)
        }

        existingObj.put("reviewStatus", status.name)
        return entity.copy(richContentJson = existingObj.toString())
    }

    fun toBackupJsonObject(entity: ImportedQuestionEntity): JSONObject =
        JSONObject().apply {
            put("id", entity.id)
            put("domainId", entity.domainId)
            put("topicId", entity.topicId)
            put("componentName", entity.componentName)
            put("subjectName", entity.subjectName)
            put("tosTopic", entity.tosTopic)
            put("stem", entity.stem)
            put("choicesJson", entity.choicesJson)
            put("correctIndex", entity.correctIndex)
            put("rationale", entity.rationale)
            put("difficulty", entity.difficulty)
            put("referenceHint", entity.referenceHint)
            put("importedAt", entity.importedAt)
            put("competencyCode", normalizeCompetencyCode(entity.competencyCode))
            put("cognitiveLevel", normalizeCognitiveLevel(entity.cognitiveLevel).name)
            put("reviewStatus", normalizeReviewStatus(entity.reviewStatus).name)
        }

    fun fromBackupJsonObject(
        o: JSONObject,
        fallbackTimestamp: Long = System.currentTimeMillis()
    ): ImportedQuestionEntity? {
        val id = o.optString("id", "").trim()
        if (id.isEmpty()) return null
        val rawTopicId = o.optString("topicId", "").trim()
        val rawDomainId = o.optString("domainId", "dom_ss_g").trim()
        val resolvedDomainId = SaliganContentCatalog.resolveDomainId(rawDomainId, rawTopicId)
        val resolvedDomain = SaliganContentCatalog.findDomain(resolvedDomainId)
        return ImportedQuestionEntity(
            id = id,
            domainId = resolvedDomainId,
            topicId = rawTopicId.ifBlank { resolvedDomainId },
            componentName = o.optString("componentName", resolvedDomain?.component?.title ?: "Specialization: Social Studies"),
            subjectName = o.optString("subjectName", resolvedDomain?.shortTitle ?: "Social Studies"),
            tosTopic = o.optString("tosTopic", ""),
            stem = o.optString("stem", ""),
            choicesJson = o.optString("choicesJson", "[]"),
            correctIndex = o.optInt("correctIndex", 0),
            rationale = o.optString("rationale", ""),
            difficulty = o.optString("difficulty", "INTERMEDIATE"),
            referenceHint = o.optString("referenceHint", ""),
            importedAt = o.optLong("importedAt", fallbackTimestamp),
            competencyCode = normalizeCompetencyCode(o.optString("competencyCode", "")),
            cognitiveLevel = normalizeCognitiveLevel(o.optString("cognitiveLevel", "UNTAGGED")).name,
            reviewStatus = normalizeReviewStatus(o.optString("reviewStatus", "APPROVED")).name
        )
    }

    fun toBackupLessonJsonObject(entity: ImportedLessonEntity): JSONObject =
        JSONObject().apply {
            put("id", entity.id)
            put("topicId", entity.topicId.ifBlank { entity.id })
            put("domainId", entity.domainId)
            put("componentName", entity.componentName)
            put("subjectName", entity.subjectName)
            put("tosTopic", entity.tosTopic)
            put("code", entity.code)
            put("title", entity.title)
            put("summary", entity.summary)
            put("overview", entity.overview)
            put("sectionsJson", entity.sectionsJson)
            put("keyTermsJson", entity.keyTermsJson)
            put("boardTipsJson", entity.boardTipsJson)
            put("estimatedMinutes", entity.estimatedMinutes)
            put("importedAt", entity.importedAt)
            put("richContentJson", entity.richContentJson)
        }

    fun fromBackupLessonJsonObject(
        o: JSONObject,
        fallbackTimestamp: Long = System.currentTimeMillis()
    ): ImportedLessonEntity? {
        val id = o.optString("id", "").trim()
        if (id.isEmpty()) return null
        val topicId = o.optString("topicId", "").trim().ifBlank { id }
        val rawDomainId = o.optString("domainId", "dom_ss_g").trim()
        val resolvedDomainId = SaliganContentCatalog.resolveDomainId(rawDomainId, topicId)
        val resolvedDomain = SaliganContentCatalog.findDomain(resolvedDomainId)
        return ImportedLessonEntity(
            id = id,
            domainId = resolvedDomainId,
            componentName = o.optString("componentName", resolvedDomain?.component?.title ?: "Specialization: Social Studies"),
            subjectName = o.optString("subjectName", resolvedDomain?.shortTitle ?: "Social Studies"),
            tosTopic = o.optString("tosTopic", o.optString("title", id)),
            code = o.optString("code", "IMP"),
            title = o.optString("title", id),
            summary = o.optString("summary", ""),
            overview = o.optString("overview", ""),
            sectionsJson = o.optString("sectionsJson", "[]"),
            keyTermsJson = o.optString("keyTermsJson", "[]"),
            boardTipsJson = o.optString("boardTipsJson", "[]"),
            estimatedMinutes = o.optInt("estimatedMinutes", 10),
            importedAt = o.optLong("importedAt", fallbackTimestamp),
            richContentJson = o.optString("richContentJson", ""),
            topicId = topicId
        )
    }

    fun serializeRichContent(
        rich: RichLessonContent?,
        reviewStatus: ReviewStatus = ReviewStatus.APPROVED
    ): String {
        if (rich == null) {
            return if (reviewStatus == ReviewStatus.APPROVED) {
                ""
            } else {
                JSONObject().apply { put("reviewStatus", reviewStatus.name) }.toString()
            }
        }
        val root = JSONObject().apply {
            if (reviewStatus != ReviewStatus.APPROVED) {
                put("reviewStatus", reviewStatus.name)
            }
            if (rich.topicId.isNotBlank()) {
                put("topicId", rich.topicId.trim())
            }
            put("objectives", JSONArray(rich.objectives))
            put("hook", rich.hook)
            put(
                "sections",
                JSONArray().apply {
                    rich.sections.forEach { sec ->
                        put(
                            JSONObject().apply {
                                put("type", sec.type.name)
                                put("heading", sec.heading)
                                put("paragraphs", JSONArray(sec.paragraphs))
                                if (sec.example.isNotBlank()) {
                                    put("example", sec.example)
                                }
                                if (sec.quickCheck != null) {
                                    put(
                                        "quickCheck",
                                        JSONObject().apply {
                                            put("question", sec.quickCheck.question)
                                            put("answer", sec.quickCheck.answer)
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
            )
            put(
                "myths",
                JSONArray().apply {
                    rich.myths.forEach { myth ->
                        put(
                            JSONObject().apply {
                                put("statement", myth.statement)
                                put("isMyth", myth.isMyth)
                                put("explanation", myth.explanation)
                            }
                        )
                    }
                }
            )
            put(
                "traps",
                JSONArray().apply {
                    rich.traps.forEach { trap ->
                        put(
                            JSONObject().apply {
                                put("scenario", trap.scenario)
                                put("temptingChoice", trap.temptingChoice)
                                put("whyWrong", trap.whyWrong)
                                put("cue", trap.cue)
                                put("bestResponse", trap.bestResponse)
                            }
                        )
                    }
                }
            )
            put("keyPoints", JSONArray(rich.keyPoints))
            if (rich.upgradesTopicId.isNotBlank()) {
                put("upgradesTopicId", rich.upgradesTopicId.trim())
            }
            if (rich.learningOutcome.isNotBlank()) {
                put("learningOutcome", rich.learningOutcome.trim())
            }
            if (rich.part.isNotBlank()) {
                put("part", rich.part.trim())
            }
            if (rich.commonlyConfused.isNotEmpty()) {
                put(
                    "commonlyConfused",
                    JSONArray().apply {
                        rich.commonlyConfused.forEach { cc ->
                            put(
                                JSONObject().apply {
                                    if (cc.topicId.isNotBlank()) put("topicId", cc.topicId)
                                    put("confusion", cc.confusion)
                                    put("whyRightAnswerIsRight", cc.whyRightAnswerIsRight)
                                    cc.tryIt?.let { tryIt ->
                                        put(
                                            "tryIt",
                                            JSONObject().apply {
                                                put("stem", tryIt.stem)
                                                put("choices", JSONArray(tryIt.choices))
                                                put("answerIndex", tryIt.answerIndex)
                                                put("rationales", JSONArray(tryIt.rationales))
                                            }
                                        )
                                    }
                                }
                            )
                        }
                    }
                )
            }
            if (rich.highYieldTips.isNotEmpty()) {
                put(
                    "highYieldTips",
                    JSONArray().apply {
                        rich.highYieldTips.forEach { tip ->
                            put(
                                JSONObject().apply {
                                    if (tip.topicId.isNotBlank()) put("topicId", tip.topicId)
                                    put("text", tip.text)
                                }
                            )
                        }
                    }
                )
            }
            if (rich.flashcards.isNotEmpty()) {
                put(
                    "flashcards",
                    JSONArray().apply {
                        rich.flashcards.forEach { card ->
                            put(
                                JSONObject().apply {
                                    if (card.topicId.isNotBlank()) put("topicId", card.topicId)
                                    put("front", card.front)
                                    put("back", card.back)
                                    put("type", card.type)
                                }
                            )
                        }
                    }
                )
            }
            if (rich.mnemonic.isNotBlank()) {
                put("mnemonic", rich.mnemonic.trim())
            }
            rich.unitKeyFacts?.let { table ->
                put(
                    "unitKeyFacts",
                    JSONObject().apply {
                        put("title", table.title)
                        put("headers", JSONArray(table.headers))
                        put(
                            "rows",
                            JSONArray().apply {
                                table.rows.forEach { row -> put(JSONArray(row)) }
                            }
                        )
                    }
                )
            }
            if (rich.sources.isNotEmpty()) {
                put(
                    "sources",
                    JSONArray().apply {
                        rich.sources.forEach { src ->
                            put(
                                JSONObject().apply {
                                    put("claim", src.claim)
                                    put("source", src.source)
                                }
                            )
                        }
                    }
                )
            }
            if (rich.verifyFlags.isNotEmpty()) {
                put("verifyFlags", JSONArray(rich.verifyFlags))
            }
        }
        return root.toString()
    }

    fun deserializeRichContent(json: String?): RichLessonContent? {
        val raw = json?.trim().orEmpty()
        if (raw.isEmpty()) return null
        return runCatching {
            val obj = JSONObject(raw)
            val topicId = obj.optString("topicId", "").trim()

            val objectivesArr = obj.optJSONArray("objectives") ?: JSONArray()
            val objectives = (0 until objectivesArr.length())
                .map { objectivesArr.optString(it, "").trim() }
                .filter { it.isNotEmpty() }

            val hook = obj.optString("hook", "").trim()

            val sectionsArr = obj.optJSONArray("sections") ?: JSONArray()
            val sections = (0 until sectionsArr.length()).mapNotNull { i ->
                val secObj = sectionsArr.optJSONObject(i) ?: return@mapNotNull null
                val type = RichSectionType.fromRaw(secObj.optString("type", "")) ?: return@mapNotNull null
                val heading = secObj.optString("heading", "").trim().ifBlank { type.label }
                val paraArr = secObj.optJSONArray("paragraphs") ?: JSONArray()
                val paragraphs = (0 until paraArr.length())
                    .map { paraArr.optString(it, "").trim() }
                    .filter { it.isNotEmpty() }
                val example = secObj.optString("example", "").trim()
                val qcObj = secObj.optJSONObject("quickCheck")
                val quickCheck = if (qcObj != null) {
                    val q = qcObj.optString("question", "").trim()
                    val a = qcObj.optString("answer", "").trim()
                    if (q.isNotEmpty() && a.isNotEmpty()) RichQuickCheck(q, a) else null
                } else {
                    null
                }
                RichLessonSection(
                    type = type,
                    heading = heading,
                    paragraphs = paragraphs,
                    example = example,
                    quickCheck = quickCheck
                )
            }

            val mythsArr = obj.optJSONArray("myths") ?: JSONArray()
            val myths = (0 until mythsArr.length()).mapNotNull { i ->
                val mObj = mythsArr.optJSONObject(i) ?: return@mapNotNull null
                val statement = mObj.optString("statement", "").trim()
                val explanation = mObj.optString("explanation", "").trim()
                if (statement.isEmpty()) return@mapNotNull null
                MythFactItem(
                    statement = statement,
                    isMyth = mObj.optBoolean("isMyth", true),
                    explanation = explanation
                )
            }

            val trapsArr = obj.optJSONArray("traps") ?: JSONArray()
            val traps = (0 until trapsArr.length()).mapNotNull { i ->
                val tObj = trapsArr.optJSONObject(i) ?: return@mapNotNull null
                val scenario = tObj.optString("scenario", "").trim()
                if (scenario.isEmpty()) return@mapNotNull null
                SituationalTrap(
                    scenario = scenario,
                    temptingChoice = tObj.optString("temptingChoice", "").trim(),
                    whyWrong = tObj.optString("whyWrong", "").trim(),
                    cue = tObj.optString("cue", "").trim(),
                    bestResponse = tObj.optString("bestResponse", "").trim()
                )
            }

            val kpArr = obj.optJSONArray("keyPoints") ?: JSONArray()
            val keyPoints = (0 until kpArr.length())
                .map { kpArr.optString(it, "").trim() }
                .filter { it.isNotEmpty() }

            val upgradesTopicId = obj.optString("upgradesTopicId", "").trim()
            val learningOutcome = obj.optString("learningOutcome", "").trim()
            val part = obj.optString("part", "").trim()

            val ccArr = obj.optJSONArray("commonlyConfused") ?: JSONArray()
            val commonlyConfused = (0 until ccArr.length()).mapNotNull { i ->
                val cObj = ccArr.optJSONObject(i) ?: return@mapNotNull null
                val confusion = cObj.optString("confusion", "").trim()
                val whyRight = cObj.optString("whyRightAnswerIsRight", "").trim()
                if (confusion.isEmpty() && whyRight.isEmpty()) return@mapNotNull null
                val tryObj = cObj.optJSONObject("tryIt")
                val tryIt = if (tryObj != null) {
                    val stem = tryObj.optString("stem", "").trim()
                    val chArr = tryObj.optJSONArray("choices") ?: JSONArray()
                    val choices = (0 until chArr.length())
                        .map { chArr.optString(it, "").trim() }
                        .filter { it.isNotEmpty() }
                    val rArr = tryObj.optJSONArray("rationales") ?: JSONArray()
                    val rationales = (0 until rArr.length())
                        .map { rArr.optString(it, "").trim() }
                    val ansIdx = tryObj.optInt("answerIndex", 0)
                    if (stem.isNotEmpty() && choices.size >= 2) {
                        CommonlyConfusedTryIt(
                            stem = stem,
                            choices = choices,
                            answerIndex = ansIdx.coerceIn(0, choices.lastIndex),
                            rationales = rationales
                        )
                    } else null
                } else null
                CommonlyConfusedEntry(
                    topicId = cObj.optString("topicId", "").trim().ifBlank { topicId },
                    confusion = confusion,
                    whyRightAnswerIsRight = whyRight,
                    tryIt = tryIt
                )
            }

            val hyArr = obj.optJSONArray("highYieldTips") ?: JSONArray()
            val highYieldTips = (0 until hyArr.length()).mapNotNull { i ->
                val rawItem = hyArr.opt(i)
                when (rawItem) {
                    is JSONObject -> {
                        val txt = rawItem.optString("text", "").trim()
                        if (txt.isEmpty()) null else HighYieldTipItem(
                            topicId = rawItem.optString("topicId", "").trim().ifBlank { topicId },
                            text = txt
                        )
                    }
                    is String -> rawItem.trim().takeIf { it.isNotEmpty() }?.let {
                        HighYieldTipItem(topicId = topicId, text = it)
                    }
                    else -> null
                }
            }

            val fcArr = obj.optJSONArray("flashcards") ?: JSONArray()
            val flashcards = (0 until fcArr.length()).mapNotNull { i ->
                val fObj = fcArr.optJSONObject(i) ?: return@mapNotNull null
                val front = fObj.optString("front", "").trim()
                val back = fObj.optString("back", "").trim()
                if (front.isEmpty() || back.isEmpty()) return@mapNotNull null
                FlashcardItem(
                    topicId = fObj.optString("topicId", "").trim().ifBlank { topicId },
                    front = front,
                    back = back,
                    type = fObj.optString("type", "Concept").trim().ifBlank { "Concept" }
                )
            }

            val mnemonic = obj.optString("mnemonic", "").trim()

            val ukfObj = obj.optJSONObject("unitKeyFacts")
            val unitKeyFacts = if (ukfObj != null) {
                val title = ukfObj.optString("title", "Unit Key Facts").trim().ifBlank { "Unit Key Facts" }
                val hArr = ukfObj.optJSONArray("headers") ?: JSONArray()
                val headers = (0 until hArr.length()).map { hArr.optString(it, "").trim() }
                val rArr = ukfObj.optJSONArray("rows") ?: JSONArray()
                val rows = (0 until rArr.length()).mapNotNull { rIdx ->
                    val rowArr = rArr.optJSONArray(rIdx) ?: return@mapNotNull null
                    (0 until rowArr.length()).map { cIdx -> rowArr.optString(cIdx, "").trim() }
                }.filter { row -> row.any { it.isNotEmpty() } }
                if (headers.any { it.isNotEmpty() } || rows.isNotEmpty()) {
                    UnitKeyFactsTable(title = title, headers = headers, rows = rows)
                } else null
            } else null

            val srcArr = obj.optJSONArray("sources") ?: JSONArray()
            val sources = (0 until srcArr.length()).mapNotNull { i ->
                val sObj = srcArr.optJSONObject(i) ?: return@mapNotNull null
                val claim = sObj.optString("claim", "").trim()
                val source = sObj.optString("source", "").trim()
                if (claim.isEmpty() && source.isEmpty()) null else LessonSourceClaim(claim, source)
            }

            val vfArr = obj.optJSONArray("verifyFlags") ?: JSONArray()
            val verifyFlags = (0 until vfArr.length())
                .map { vfArr.optString(it, "").trim() }
                .filter { it.isNotEmpty() }

            if (
                topicId.isEmpty() &&
                objectives.isEmpty() &&
                hook.isEmpty() &&
                sections.isEmpty() &&
                myths.isEmpty() &&
                traps.isEmpty() &&
                keyPoints.isEmpty() &&
                upgradesTopicId.isEmpty() &&
                learningOutcome.isEmpty() &&
                part.isEmpty() &&
                commonlyConfused.isEmpty() &&
                highYieldTips.isEmpty() &&
                flashcards.isEmpty() &&
                mnemonic.isEmpty() &&
                unitKeyFacts == null &&
                sources.isEmpty() &&
                verifyFlags.isEmpty()
            ) {
                return@runCatching null
            }

            RichLessonContent(
                topicId = topicId,
                objectives = objectives,
                hook = hook,
                sections = sections,
                myths = myths,
                traps = traps,
                keyPoints = keyPoints,
                upgradesTopicId = upgradesTopicId,
                learningOutcome = learningOutcome,
                part = part,
                commonlyConfused = commonlyConfused,
                highYieldTips = highYieldTips,
                flashcards = flashcards,
                mnemonic = mnemonic,
                unitKeyFacts = unitKeyFacts,
                sources = sources,
                verifyFlags = verifyFlags
            )
        }.getOrNull()
    }

    fun toParsedQuestion(
        entity: ImportedQuestionEntity,
        choices: List<String>
    ): ParsedImportedQuestion = ParsedImportedQuestion(
        id = entity.id,
        domainId = entity.domainId,
        topicId = entity.topicId,
        componentName = entity.componentName,
        subjectName = entity.subjectName,
        tosTopic = entity.tosTopic,
        stem = entity.stem,
        choices = choices,
        correctIndex = entity.correctIndex,
        rationale = entity.rationale,
        difficulty = runCatching { QuestionDifficulty.valueOf(entity.difficulty) }
            .getOrDefault(QuestionDifficulty.INTERMEDIATE),
        referenceHint = entity.referenceHint,
        competencyCode = normalizeCompetencyCode(entity.competencyCode),
        cognitiveLevel = normalizeCognitiveLevel(entity.cognitiveLevel),
        reviewStatus = normalizeReviewStatus(entity.reviewStatus)
    )

    /**
     * Formats non-blank per-choice rationales into the importer's standard:
     * `[A] ...` / `[A - Correct] ...` multi-line format.
     */
    fun formatPerChoiceRationales(
        rationales: List<String>,
        correctIndex: Int
    ): String {
        val lines = rationales.mapIndexedNotNull { index, raw ->
            val clean = raw.trim()
            if (clean.isEmpty()) {
                null
            } else {
                val letter = ('A' + index)
                if (index == correctIndex) "[$letter - Correct] $clean" else "[$letter] $clean"
            }
        }
        return lines.joinToString("\n")
    }

    /**
     * Parses `[A] ...` / `[A - Correct] ...` lines back into individual per-choice rationale strings.
     * Falls back to placing unformatted rationale text into the correct choice's slot.
     */
    fun parsePerChoiceRationales(
        rawRationale: String,
        correctIndex: Int,
        choiceCount: Int = 4
    ): List<String> {
        val slots = MutableList(choiceCount) { "" }
        val trimmed = rawRationale.trim()
        if (trimmed.isEmpty() || trimmed == "Imported study question.") {
            return slots
        }

        var matchedAny = false
        var lastSlotIndex: Int? = null
        trimmed.lines().forEach { line ->
            val match = bracketLineRegex.matchEntire(line)
            if (match != null) {
                val letter = match.groupValues[1].uppercase().firstOrNull()
                val text = match.groupValues[2].trim()
                val idx = if (letter != null) letter - 'A' else -1
                if (idx in 0 until choiceCount) {
                    matchedAny = true
                    lastSlotIndex = idx
                    slots[idx] = if (slots[idx].isEmpty()) text else "${slots[idx]} $text".trim()
                }
            } else if (matchedAny && line.isNotBlank() && lastSlotIndex != null) {
                val idx = lastSlotIndex!!
                slots[idx] = "${slots[idx]} ${line.trim()}".trim()
            }
        }

        if (!matchedAny) {
            val targetIdx = correctIndex.coerceIn(0, (choiceCount - 1).coerceAtLeast(0))
            if (targetIdx in slots.indices) {
                slots[targetIdx] = trimmed
            }
        }
        return slots
    }

    /**
     * Extracts an optional failure reason or review note embedded in referenceHint or rationale,
     * e.g. "[Needs Review: Rationale for choice C contradicts stem]".
     */
    fun extractReviewReason(text: String?): String? {
        if (text.isNullOrBlank()) return null
        val match = Regex("\\[(?:Needs Review|Review):\\s*([^\\]]+)\\]", RegexOption.IGNORE_CASE).find(text)
        return match?.groupValues?.get(1)?.trim()
    }

    /**
     * Strips "[Needs Review: ...]" prefix from a referenceHint so the underlying source quote displays cleanly.
     */
    fun stripReviewReason(text: String?): String {
        if (text.isNullOrBlank()) return ""
        return text.replace(Regex("\\[(?:Needs Review|Review):\\s*([^\\]]+)\\]\\s*", RegexOption.IGNORE_CASE), "").trim()
    }
}
