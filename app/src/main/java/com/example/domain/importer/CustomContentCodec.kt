package com.example.domain.importer

import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.MythFactItem
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichQuickCheck
import com.example.domain.model.RichSectionType
import com.example.domain.model.SituationalTrap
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
        val rawDomainId = o.optString("domainId", "dom_ss_g").trim()
        val resolvedDomainId = SaliganContentCatalog.resolveDomainId(rawDomainId, id)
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
            richContentJson = o.optString("richContentJson", "")
        )
    }

    fun serializeRichContent(rich: RichLessonContent?): String {
        if (rich == null) return ""
        val root = JSONObject().apply {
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
        }
        return root.toString()
    }

    fun deserializeRichContent(json: String?): RichLessonContent? {
        val raw = json?.trim().orEmpty()
        if (raw.isEmpty()) return null
        return runCatching {
            val obj = JSONObject(raw)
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

            RichLessonContent(
                objectives = objectives,
                hook = hook,
                sections = sections,
                myths = myths,
                traps = traps,
                keyPoints = keyPoints,
                upgradesTopicId = upgradesTopicId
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
}
