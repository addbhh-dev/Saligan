package com.example.domain.importer

import com.example.data.content.SaliganContentCatalog
import com.example.domain.model.BleptComponent
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.KeyTerm
import com.example.domain.model.MythFactItem
import com.example.domain.model.NoteSection
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichQuickCheck
import com.example.domain.model.RichSectionType
import com.example.domain.model.SituationalTrap
import org.json.JSONArray
import org.json.JSONObject

data class ImportSkippedItem(
    val line: Int,
    val label: String,
    val reason: String
)

data class ParsedImportedLesson(
    val id: String,
    val domainId: String,
    val componentName: String,
    val subjectName: String,
    val tosTopic: String,
    val code: String,
    val title: String,
    val summary: String,
    val overview: String,
    val sections: List<NoteSection>,
    val keyTerms: List<KeyTerm>,
    val boardTips: List<String>,
    val estimatedMinutes: Int,
    val richContent: RichLessonContent? = null
)

data class ParsedImportedQuestion(
    val id: String,
    val domainId: String,
    val topicId: String,
    val componentName: String,
    val subjectName: String,
    val tosTopic: String,
    val stem: String,
    val choices: List<String>,
    val correctIndex: Int,
    val rationale: String,
    val difficulty: QuestionDifficulty,
    val referenceHint: String,
    val competencyCode: String = "",
    val cognitiveLevel: CognitiveLevel = CognitiveLevel.UNTAGGED,
    val reviewStatus: ReviewStatus = ReviewStatus.APPROVED
)

data class ContentImportAnalysis(
    val validLessons: List<ParsedImportedLesson> = emptyList(),
    val validQuestions: List<ParsedImportedQuestion> = emptyList(),
    val skippedItems: List<ImportSkippedItem> = emptyList(),
    val qualityWarnings: List<ImportSkippedItem> = emptyList(),
    val duplicateLessonIds: Set<String> = emptySet(),
    val duplicateQuestionIds: Set<String> = emptySet(),
    val detectedAsBackup: Boolean = false,
    val fatalError: String? = null
) {
    val totalValidCount: Int get() = validLessons.size + validQuestions.size
    val duplicateCount: Int get() = duplicateLessonIds.size + duplicateQuestionIds.size
    val canImport: Boolean get() = fatalError == null && !detectedAsBackup && totalValidCount > 0
}

sealed interface BackupValidationResult {
    data object Valid : BackupValidationResult
    data class DetectedContentFile(val message: String) : BackupValidationResult
    data class Invalid(val message: String) : BackupValidationResult
}

object SaliganContentImporter {

    private val backupSectionKeys = setOf(
        "topicProgress",
        "questionStats",
        "sourceBookmarks",
        "examAttempts",
        "linkedApps",
        "savedPdfs",
        "settings"
    )

    private val contentSignalKeys = setOf(
        "lessons",
        "topics",
        "questions",
        "checkQuestions",
        "keyTerms",
        "tosTopic",
        "choices",
        "options",
        "answerIndex",
        "correctIndex",
        "rationales",
        "rationale",
        "stem",
        "richContent",
        "upgradesTopicId",
        "objectives",
        "hook",
        "myths",
        "traps",
        "keyPoints"
    )

    fun analyzeBackupJson(rawJson: String): BackupValidationResult {
        val parsed = LineAwareJsonParser.parse(rawJson)
        val root = when (parsed) {
            is JsonParseResult.Failure -> {
                return BackupValidationResult.Invalid(
                    "Not valid JSON (Line ${parsed.error.line}: ${parsed.error.detail})"
                )
            }
            is JsonParseResult.Success -> parsed.root
        }

        if (root is JsonAstArray) {
            return BackupValidationResult.DetectedContentFile(
                "This looks like a lessons/questions content file, use Import lessons/questions (JSON) in Sources."
            )
        }

        if (root !is JsonAstObject) {
            return BackupValidationResult.Invalid("Not valid JSON backup: expected a JSON object at top level.")
        }

        val keys = root.entries.keys
        val hasBackupKeys = keys.any { it in backupSectionKeys }
        val hasContentKeys = keys.any { it in contentSignalKeys }

        if (!hasBackupKeys && hasContentKeys) {
            return BackupValidationResult.DetectedContentFile(
                "This looks like a lessons/questions content file, use Import lessons/questions (JSON) in Sources."
            )
        }

        if (!hasBackupKeys) {
            return BackupValidationResult.Invalid(
                "Line ${root.line}: unrecognized backup file (missing topicProgress, questionStats, examAttempts, or settings)."
            )
        }

        return BackupValidationResult.Valid
    }

    fun analyzeContentJson(
        rawJson: String,
        existingTopicIds: Set<String>,
        existingQuestionIds: Set<String>
    ): ContentImportAnalysis {
        val parsed = LineAwareJsonParser.parse(rawJson)
        val root = when (parsed) {
            is JsonParseResult.Failure -> {
                return ContentImportAnalysis(
                    fatalError = "Not valid JSON (Line ${parsed.error.line}: ${parsed.error.detail})"
                )
            }
            is JsonParseResult.Success -> parsed.root
        }

        if (looksLikeBackupObject(root)) {
            return ContentImportAnalysis(
                detectedAsBackup = true,
                fatalError = "This looks like a backup file, use Restore app backup in Settings."
            )
        }

        val validLessons = mutableListOf<ParsedImportedLesson>()
        val validQuestions = mutableListOf<ParsedImportedQuestion>()
        val skipped = mutableListOf<ImportSkippedItem>()
        val duplicateLessonIds = linkedSetOf<String>()
        val duplicateQuestionIds = linkedSetOf<String>()
        val seenLessonIds = mutableSetOf<String>()
        val seenQuestionIds = mutableSetOf<String>()

        fun processLessonNode(obj: JsonAstObject) {
            val lessonResult = validateLesson(obj)
            if (lessonResult.error != null) {
                skipped.add(lessonResult.error)
                return
            }
            val lesson = lessonResult.lesson ?: return
            if (lesson.id in existingTopicIds || !seenLessonIds.add(lesson.id)) {
                duplicateLessonIds.add(lesson.id)
            }
            validLessons.add(lesson)

            lessonResult.embeddedQuestionNodes.forEachIndexed { idx, qNode ->
                if (qNode !is JsonAstObject) {
                    skipped.add(
                        ImportSkippedItem(
                            line = qNode.line,
                            label = "${lesson.title} check question #${idx + 1}",
                            reason = "Line ${qNode.line}: expected JSON object in 'checkQuestions'"
                        )
                    )
                } else {
                    val embeddedTopicId = lesson.richContent?.upgradesTopicId
                        ?.takeIf { upId -> SaliganContentCatalog.builtInTopics.any { it.id == upId } }
                        ?: lesson.id
                    val qRes = validateQuestion(
                        obj = qNode,
                        fallbackId = "${lesson.id}_cq_${idx + 1}",
                        defaultDomainId = lesson.domainId,
                        defaultTopicId = embeddedTopicId,
                        defaultComponent = lesson.componentName,
                        defaultSubject = lesson.subjectName,
                        defaultTosTopic = lesson.tosTopic
                    )
                    if (qRes.error != null) {
                        skipped.add(qRes.error)
                    } else if (qRes.question != null) {
                        val q = qRes.question
                        if (q.id in existingQuestionIds || !seenQuestionIds.add(q.id)) {
                            duplicateQuestionIds.add(q.id)
                        }
                        validQuestions.add(q)
                    }
                }
            }
        }

        fun processQuestionNode(obj: JsonAstObject) {
            val qRes = validateQuestion(
                obj = obj,
                fallbackId = null,
                defaultDomainId = null,
                defaultTopicId = null,
                defaultComponent = null,
                defaultSubject = null,
                defaultTosTopic = null
            )
            if (qRes.error != null) {
                skipped.add(qRes.error)
            } else if (qRes.question != null) {
                val q = qRes.question
                if (q.id in existingQuestionIds || !seenQuestionIds.add(q.id)) {
                    duplicateQuestionIds.add(q.id)
                }
                validQuestions.add(q)
            }
        }

        when (root) {
            is JsonAstArray -> {
                if (root.items.isEmpty()) {
                    return ContentImportAnalysis(
                        fatalError = "Line ${root.line}: JSON array is empty."
                    )
                }
                root.items.forEachIndexed { idx, node ->
                    if (node !is JsonAstObject) {
                        skipped.add(
                            ImportSkippedItem(
                                line = node.line,
                                label = "Item #${idx + 1}",
                                reason = "Line ${node.line}: expected JSON object"
                            )
                        )
                    } else if (isLikelyQuestionObject(node)) {
                        processQuestionNode(node)
                    } else {
                        processLessonNode(node)
                    }
                }
            }

            is JsonAstObject -> {
                val hasContainerKeys = listOf("lessons", "topics", "questions", "items")
                    .any { it in root.entries }
                if (hasContainerKeys) {
                    listOf("lessons", "topics").forEach { key ->
                        val entry = root.entries[key] ?: return@forEach
                        val arr = entry.value as? JsonAstArray
                        if (arr == null) {
                            skipped.add(
                                ImportSkippedItem(
                                    line = entry.keyLine,
                                    label = key,
                                    reason = "Line ${entry.keyLine}: '$key' must be an array"
                                )
                            )
                        } else {
                            arr.items.forEachIndexed { idx, node ->
                                if (node !is JsonAstObject) {
                                    skipped.add(
                                        ImportSkippedItem(
                                            line = node.line,
                                            label = "$key[${idx}]",
                                            reason = "Line ${node.line}: expected lesson object"
                                        )
                                    )
                                } else {
                                    processLessonNode(node)
                                }
                            }
                        }
                    }

                    listOf("questions", "items").forEach { key ->
                        val entry = root.entries[key] ?: return@forEach
                        val arr = entry.value as? JsonAstArray
                        if (arr == null) {
                            skipped.add(
                                ImportSkippedItem(
                                    line = entry.keyLine,
                                    label = key,
                                    reason = "Line ${entry.keyLine}: '$key' must be an array"
                                )
                            )
                        } else {
                            arr.items.forEachIndexed { idx, node ->
                                if (node !is JsonAstObject) {
                                    skipped.add(
                                        ImportSkippedItem(
                                            line = node.line,
                                            label = "$key[${idx}]",
                                            reason = "Line ${node.line}: expected question object"
                                        )
                                    )
                                } else {
                                    processQuestionNode(node)
                                }
                            }
                        }
                    }
                } else if (isLikelyQuestionObject(root)) {
                    processQuestionNode(root)
                } else if (isLikelyLessonObject(root)) {
                    processLessonNode(root)
                } else {
                    return ContentImportAnalysis(
                        fatalError = "Line ${root.line}: unrecognized JSON object (expected lessons/questions fields such as title, content, choices, or answerIndex)."
                    )
                }
            }

            else -> {
                return ContentImportAnalysis(
                    fatalError = "Line ${root.line}: expected a JSON object or array at top level."
                )
            }
        }

        val fatalIfEmpty = if (validLessons.isEmpty() && validQuestions.isEmpty() && skipped.isEmpty()) {
            "No lessons or questions found in JSON."
        } else {
            null
        }

        val qualityWarnings = if (fatalIfEmpty == null) {
            ItemQualityChecker.check(validLessons, validQuestions)
        } else {
            emptyList()
        }

        return ContentImportAnalysis(
            validLessons = validLessons,
            validQuestions = validQuestions,
            skippedItems = skipped,
            qualityWarnings = qualityWarnings,
            duplicateLessonIds = duplicateLessonIds,
            duplicateQuestionIds = duplicateQuestionIds,
            detectedAsBackup = false,
            fatalError = fatalIfEmpty
        )
    }

    private fun looksLikeBackupObject(root: JsonAstNode): Boolean {
        if (root !is JsonAstObject) return false
        val keys = root.entries.keys
        val strongBackup = keys.any {
            it in setOf("topicProgress", "questionStats", "examAttempts", "sourceBookmarks", "linkedApps", "savedPdfs")
        }
        val settingsBackup = "settings" in keys && keys.none { it in contentSignalKeys }
        return strongBackup || settingsBackup
    }

    private fun isLikelyQuestionObject(obj: JsonAstObject): Boolean {
        val keys = obj.entries.keys
        val hasQuestionFields = keys.any { it in setOf("choices", "options", "answerIndex", "correctIndex", "stem", "question", "prompt") }
        val hasLessonFields = keys.any {
            it in setOf("content", "checkQuestions", "keyTerms", "sections", "richContent", "objectives", "myths", "traps", "hook", "upgradesTopicId")
        }
        return hasQuestionFields && !hasLessonFields
    }

    private fun isLikelyLessonObject(obj: JsonAstObject): Boolean {
        val keys = obj.entries.keys
        return keys.any {
            it in setOf(
                "title", "content", "overview", "summary", "checkQuestions", "keyTerms", "tosTopic",
                "richContent", "upgradesTopicId", "objectives", "hook", "myths", "traps", "keyPoints"
            )
        }
    }

    private data class LessonParseOutcome(
        val lesson: ParsedImportedLesson? = null,
        val embeddedQuestionNodes: List<JsonAstNode> = emptyList(),
        val error: ImportSkippedItem? = null
    )

    private data class QuestionParseOutcome(
        val question: ParsedImportedQuestion? = null,
        val error: ImportSkippedItem? = null
    )

    private fun validateLesson(obj: JsonAstObject): LessonParseOutcome {
        val id = nonBlankString(obj, "id")
            ?: return LessonParseOutcome(
                error = ImportSkippedItem(
                    line = obj.line,
                    label = nonBlankString(obj, "title") ?: "Lesson",
                    reason = "Line ${obj.line}: missing field 'id'"
                )
            )

        val title = nonBlankString(obj, "title")
            ?: return LessonParseOutcome(
                error = ImportSkippedItem(
                    line = obj.line,
                    label = id,
                    reason = "Line ${obj.line}: missing field 'title'"
                )
            )

        val topUpgradesTopicId = nonBlankString(obj, "upgradesTopicId").orEmpty()
        val richEntry = obj.entries["richContent"]
        val hasTopLevelRichFields = listOf("objectives", "hook", "myths", "traps", "keyPoints")
            .any { it in obj.entries }

        val (richContent, richError) = when {
            richEntry != null -> parseRichContentNode(
                node = richEntry.value,
                keyLine = richEntry.keyLine,
                fallbackUpgradesTopicId = topUpgradesTopicId
            )
            hasTopLevelRichFields -> parseRichContentNode(
                node = obj,
                keyLine = obj.line,
                fallbackUpgradesTopicId = topUpgradesTopicId
            )
            else -> null to null
        }
        if (richError != null) {
            return LessonParseOutcome(
                error = ImportSkippedItem(
                    line = richEntry?.keyLine ?: obj.line,
                    label = title,
                    reason = richError
                )
            )
        }

        val contentEntry = obj.entries["content"]
            ?: obj.entries["overview"]
            ?: obj.entries["summary"]
            ?: obj.entries["sections"]

        val (overview, sections, contentError) = if (contentEntry != null) {
            parseContentSections(contentEntry)
        } else if (richContent != null) {
            val derivedOverview = richContent.hook
                .ifBlank { richContent.objectives.firstOrNull().orEmpty() }
                .ifBlank { richContent.sections.firstOrNull()?.paragraphs?.firstOrNull().orEmpty() }
                .ifBlank { title }
            val derivedSections = richContent.sections.mapNotNull { sec ->
                val bullets = (sec.paragraphs + listOfNotNull(sec.example.takeIf { it.isNotBlank() }))
                    .filter { it.isNotBlank() }
                if (bullets.isEmpty()) null else NoteSection(sec.heading.ifBlank { sec.type.label }, bullets)
            }
            Triple(derivedOverview, derivedSections, null)
        } else {
            return LessonParseOutcome(
                error = ImportSkippedItem(
                    line = obj.line,
                    label = title,
                    reason = "Line ${obj.line}: missing field 'content'"
                )
            )
        }
        if (contentError != null) {
            return LessonParseOutcome(
                error = ImportSkippedItem(
                    line = contentEntry?.keyLine ?: obj.line,
                    label = title,
                    reason = contentError
                )
            )
        }

        val keyTerms = mutableListOf<KeyTerm>()
        obj.entries["keyTerms"]?.let { ktEntry ->
            val arr = ktEntry.value as? JsonAstArray
                ?: return LessonParseOutcome(
                    error = ImportSkippedItem(
                        line = ktEntry.keyLine,
                        label = title,
                        reason = "Line ${ktEntry.keyLine}: 'keyTerms' must be an array"
                    )
                )
            arr.items.forEach { item ->
                when (item) {
                    is JsonAstObject -> {
                        val term = nonBlankString(item, "term", "name", "word")
                        val def = nonBlankString(item, "definition", "meaning", "description")
                        if (term != null && def != null) {
                            keyTerms.add(KeyTerm(term, def))
                        }
                    }
                    is JsonAstString -> {
                        val parts = item.value.split(":", limit = 2)
                        if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                            keyTerms.add(KeyTerm(parts[0].trim(), parts[1].trim()))
                        }
                    }
                    else -> Unit
                }
            }
        }

        val boardTips = mutableListOf<String>()
        (obj.entries["boardTips"] ?: obj.entries["tips"])?.let { tipsEntry ->
            val arr = tipsEntry.value as? JsonAstArray
            arr?.items?.forEach { node ->
                if (node is JsonAstString && node.value.isNotBlank()) {
                    boardTips.add(node.value.trim())
                }
            }
        }

        val embeddedQuestions = when (val cqEntry = obj.entries["checkQuestions"]) {
            null -> emptyList()
            else -> {
                val arr = cqEntry.value as? JsonAstArray
                    ?: return LessonParseOutcome(
                        error = ImportSkippedItem(
                            line = cqEntry.keyLine,
                            label = title,
                            reason = "Line ${cqEntry.keyLine}: 'checkQuestions' must be an array"
                        )
                    )
                arr.items
            }
        }

        val componentStr = nonBlankString(obj, "component")
        val subjectStr = nonBlankString(obj, "subject", "domain", "domainId")
        val tosTopicStr = nonBlankString(obj, "tosTopic", "topic", "topicId")
        val effectiveTosTopicStr = tosTopicStr
            ?: richContent?.upgradesTopicId?.takeIf { it.isNotBlank() }
        val resolved = resolveDomainAndTopic(componentStr, subjectStr, effectiveTosTopicStr)

        val summary = nonBlankString(obj, "summary")
            ?: overview.take(180).let { if (overview.length > 180) "$it…" else it }
        val code = nonBlankString(obj, "code") ?: "IMP"
        val estimatedMinutes = (obj.entries["estimatedMinutes"]?.value as? JsonAstNumber)?.intValue
            ?.coerceIn(3, 90) ?: 10

        return LessonParseOutcome(
            lesson = ParsedImportedLesson(
                id = id,
                domainId = resolved.domainId,
                componentName = resolved.component.title,
                subjectName = subjectStr ?: resolved.domainShortTitle,
                tosTopic = tosTopicStr ?: title,
                code = code,
                title = title,
                summary = summary,
                overview = overview,
                sections = sections,
                keyTerms = keyTerms,
                boardTips = boardTips,
                estimatedMinutes = estimatedMinutes,
                richContent = richContent
            ),
            embeddedQuestionNodes = embeddedQuestions
        )
    }

    private fun validateQuestion(
        obj: JsonAstObject,
        fallbackId: String?,
        defaultDomainId: String?,
        defaultTopicId: String?,
        defaultComponent: String?,
        defaultSubject: String?,
        defaultTosTopic: String?
    ): QuestionParseOutcome {
        val labelHint = nonBlankString(obj, "id")
            ?: nonBlankString(obj, "stem", "question", "prompt")?.take(40)
            ?: "Question"

        val id = nonBlankString(obj, "id")
            ?: fallbackId
            ?: return QuestionParseOutcome(
                error = ImportSkippedItem(
                    line = obj.line,
                    label = labelHint,
                    reason = "Line ${obj.line}: missing field 'id'"
                )
            )

        val stem = nonBlankString(obj, "stem", "question", "prompt", "text")
            ?: return QuestionParseOutcome(
                error = ImportSkippedItem(
                    line = obj.line,
                    label = id,
                    reason = "Line ${obj.line}: missing field 'question' / 'stem'"
                )
            )

        val choicesEntry = obj.entries["choices"] ?: obj.entries["options"]
            ?: return QuestionParseOutcome(
                error = ImportSkippedItem(
                    line = obj.line,
                    label = id,
                    reason = "Line ${obj.line}: missing field 'choices'"
                )
            )

        val choicesArr = choicesEntry.value as? JsonAstArray
            ?: return QuestionParseOutcome(
                error = ImportSkippedItem(
                    line = choicesEntry.keyLine,
                    label = id,
                    reason = "Line ${choicesEntry.keyLine}: 'choices' must be an array"
                )
            )

        val choices = choicesArr.items.mapNotNull { item ->
            when (item) {
                is JsonAstString -> item.value.trim().takeIf { it.isNotEmpty() }
                is JsonAstNumber -> item.raw
                else -> null
            }
        }
        if (choices.size < 2) {
            return QuestionParseOutcome(
                error = ImportSkippedItem(
                    line = choicesEntry.keyLine,
                    label = id,
                    reason = "Line ${choicesEntry.keyLine}: 'choices' must contain at least 2 options"
                )
            )
        }

        val answerEntry = obj.entries["answerIndex"]
            ?: obj.entries["correctIndex"]
            ?: obj.entries["answer"]
            ?: return QuestionParseOutcome(
                error = ImportSkippedItem(
                    line = obj.line,
                    label = id,
                    reason = "Line ${obj.line}: missing field 'answerIndex'"
                )
            )

        val answerIndex = when (val v = answerEntry.value) {
            is JsonAstNumber -> v.intValue
            is JsonAstString -> {
                val trimmed = v.value.trim().uppercase()
                when (trimmed) {
                    "A" -> 0
                    "B" -> 1
                    "C" -> 2
                    "D" -> 3
                    "E" -> 4
                    "F" -> 5
                    else -> trimmed.toIntOrNull()
                }
            }
            else -> null
        }

        if (answerIndex == null || answerIndex !in choices.indices) {
            return QuestionParseOutcome(
                error = ImportSkippedItem(
                    line = answerEntry.keyLine,
                    label = id,
                    reason = "Line ${answerEntry.keyLine}: invalid 'answerIndex' (must be 0..${choices.lastIndex})"
                )
            )
        }

        val rationaleEntry = obj.entries["rationales"]
            ?: obj.entries["rationale"]
            ?: obj.entries["explanation"]
        val rationale = if (rationaleEntry != null) {
            parseRationaleText(rationaleEntry, answerIndex)
                ?: return QuestionParseOutcome(
                    error = ImportSkippedItem(
                        line = rationaleEntry.keyLine,
                        label = id,
                        reason = "Line ${rationaleEntry.keyLine}: 'rationales' must be text or a list"
                    )
                )
        } else {
            "Imported study question."
        }

        val componentStr = nonBlankString(obj, "component") ?: defaultComponent
        val subjectStr = nonBlankString(obj, "subject", "domain", "domainId") ?: defaultSubject
        val tosTopicStr = nonBlankString(obj, "tosTopic", "topic", "topicId") ?: defaultTosTopic
        val resolved = resolveDomainAndTopic(componentStr, subjectStr, tosTopicStr)

        val topicId = defaultTopicId ?: resolved.topicId
        val domainId = defaultDomainId ?: resolved.domainId

        val difficultyStr = nonBlankString(obj, "difficulty")?.uppercase()
        val difficulty = when {
            difficultyStr == null -> QuestionDifficulty.INTERMEDIATE
            "FOUND" in difficultyStr || "EASY" in difficultyStr -> QuestionDifficulty.FOUNDATIONAL
            "BOARD" in difficultyStr || "HARD" in difficultyStr -> QuestionDifficulty.BOARD_CHALLENGE
            else -> QuestionDifficulty.INTERMEDIATE
        }

        val refHint = nonBlankString(obj, "referenceHint", "reference", "source")
            ?: tosTopicStr
            ?: resolved.domainShortTitle

        val competencyCode = CustomContentCodec.normalizeCompetencyCode(
            nonBlankString(obj, "competencyCode")
        )
        val cognitiveLevel = CustomContentCodec.normalizeCognitiveLevel(
            nonBlankString(obj, "cognitiveLevel")
        )
        val reviewStatus = CustomContentCodec.normalizeReviewStatus(
            nonBlankString(obj, "reviewStatus")
        )

        return QuestionParseOutcome(
            question = ParsedImportedQuestion(
                id = id,
                domainId = domainId,
                topicId = topicId,
                componentName = resolved.component.title,
                subjectName = subjectStr ?: resolved.domainShortTitle,
                tosTopic = tosTopicStr ?: refHint,
                stem = stem,
                choices = choices,
                correctIndex = answerIndex,
                rationale = rationale,
                difficulty = difficulty,
                referenceHint = refHint,
                competencyCode = competencyCode,
                cognitiveLevel = cognitiveLevel,
                reviewStatus = reviewStatus
            )
        )
    }

    private fun parseContentSections(entry: JsonAstEntry): Triple<String, List<NoteSection>, String?> {
        return when (val v = entry.value) {
            is JsonAstString -> {
                val clean = v.value.trim()
                if (clean.isEmpty()) {
                    Triple("", emptyList(), "Line ${entry.keyLine}: 'content' cannot be blank")
                } else {
                    val paragraphs = clean.split("\n\n", "\n")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    val overview = paragraphs.firstOrNull() ?: clean
                    val rest = if (paragraphs.size > 1) paragraphs.drop(1) else listOf(clean)
                    Triple(overview, listOf(NoteSection("Study Notes", rest)), null)
                }
            }
            is JsonAstArray -> {
                val sections = mutableListOf<NoteSection>()
                val stringPoints = mutableListOf<String>()
                v.items.forEach { item ->
                    when (item) {
                        is JsonAstString -> if (item.value.isNotBlank()) stringPoints.add(item.value.trim())
                        is JsonAstObject -> {
                            val heading = nonBlankString(item, "heading", "title") ?: "Notes"
                            val bullets = (item.entries["bulletPoints"]?.value as? JsonAstArray
                                ?: item.entries["points"]?.value as? JsonAstArray)
                                ?.items
                                ?.mapNotNull { (it as? JsonAstString)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } }
                                ?: listOfNotNull(nonBlankString(item, "text", "body", "content"))
                            if (bullets.isNotEmpty()) sections.add(NoteSection(heading, bullets))
                        }
                        else -> Unit
                    }
                }
                if (stringPoints.isNotEmpty()) {
                    sections.add(0, NoteSection("Study Notes", stringPoints))
                }
                if (sections.isEmpty()) {
                    Triple("", emptyList(), "Line ${entry.keyLine}: 'content' list is empty")
                } else {
                    val overview = sections.first().bulletPoints.firstOrNull().orEmpty()
                    Triple(overview, sections, null)
                }
            }
            is JsonAstObject -> {
                val overview = nonBlankString(v, "overview", "summary", "text") ?: ""
                val sections = mutableListOf<NoteSection>()
                (v.entries["sections"]?.value as? JsonAstArray)?.items?.forEach { secNode ->
                    if (secNode is JsonAstObject) {
                        val heading = nonBlankString(secNode, "heading", "title") ?: "Study Notes"
                        val bullets = (secNode.entries["bulletPoints"]?.value as? JsonAstArray
                            ?: secNode.entries["points"]?.value as? JsonAstArray)
                            ?.items
                            ?.mapNotNull { (it as? JsonAstString)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } }
                            .orEmpty()
                        if (bullets.isNotEmpty()) sections.add(NoteSection(heading, bullets))
                    }
                }
                if (overview.isBlank() && sections.isEmpty()) {
                    Triple("", emptyList(), "Line ${entry.keyLine}: 'content' object has no text or sections")
                } else {
                    val finalOverview = overview.ifBlank { sections.first().bulletPoints.firstOrNull().orEmpty() }
                    val finalSections = sections.ifEmpty { listOf(NoteSection("Study Notes", listOf(finalOverview))) }
                    Triple(finalOverview, finalSections, null)
                }
            }
            else -> Triple("", emptyList(), "Line ${entry.keyLine}: 'content' must be text, array, or object")
        }
    }

    private fun parseRichContentNode(
        node: JsonAstNode,
        keyLine: Int,
        fallbackUpgradesTopicId: String
    ): Pair<RichLessonContent?, String?> {
        val obj = node as? JsonAstObject
            ?: return null to "Line $keyLine: 'richContent' must be an object"

        val objectives = (obj.entries["objectives"]?.value as? JsonAstArray)?.items
            ?.mapNotNull { (it as? JsonAstString)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } }
            .orEmpty()

        val hook = nonBlankString(obj, "hook").orEmpty()

        val sections = mutableListOf<RichLessonSection>()
        obj.entries["sections"]?.let { secEntry ->
            val arr = secEntry.value as? JsonAstArray
                ?: return null to "Line ${secEntry.keyLine}: 'richContent.sections' must be an array"
            arr.items.forEach { secNode ->
                if (secNode is JsonAstObject) {
                    val rawType = nonBlankString(secNode, "type")
                    val type = RichSectionType.fromRaw(rawType)
                        ?: return null to "Line ${secNode.line}: section 'type' must be DEFINE, EXPLAIN, DISCUSS, or SYNTHESIZE"
                    val heading = nonBlankString(secNode, "heading", "title") ?: type.label
                    val paragraphs = (secNode.entries["paragraphs"]?.value as? JsonAstArray)
                        ?.items
                        ?.mapNotNull { (it as? JsonAstString)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } }
                        ?: listOfNotNull(nonBlankString(secNode, "text", "body", "content"))
                    val example = nonBlankString(secNode, "example").orEmpty()
                    val quickCheck = (secNode.entries["quickCheck"]?.value as? JsonAstObject)?.let { qcObj ->
                        val q = nonBlankString(qcObj, "question", "prompt")
                        val a = nonBlankString(qcObj, "answer", "explanation")
                        if (q != null && a != null) RichQuickCheck(q, a) else null
                    }
                    sections.add(
                        RichLessonSection(
                            type = type,
                            heading = heading,
                            paragraphs = paragraphs,
                            example = example,
                            quickCheck = quickCheck
                        )
                    )
                }
            }
        }

        val myths = mutableListOf<MythFactItem>()
        obj.entries["myths"]?.let { mythEntry ->
            val arr = mythEntry.value as? JsonAstArray
                ?: return null to "Line ${mythEntry.keyLine}: 'richContent.myths' must be an array"
            arr.items.forEach { mNode ->
                if (mNode is JsonAstObject) {
                    val statement = nonBlankString(mNode, "statement", "claim", "text")
                    val explanation = nonBlankString(mNode, "explanation", "rationale").orEmpty()
                    val isMyth = when (val b = mNode.entries["isMyth"]?.value) {
                        is JsonAstBoolean -> b.value
                        is JsonAstString -> b.value.trim().equals("true", ignoreCase = true) ||
                            b.value.trim().equals("myth", ignoreCase = true)
                        else -> true
                    }
                    if (statement != null) {
                        myths.add(MythFactItem(statement = statement, isMyth = isMyth, explanation = explanation))
                    }
                }
            }
        }

        val traps = mutableListOf<SituationalTrap>()
        obj.entries["traps"]?.let { trapEntry ->
            val arr = trapEntry.value as? JsonAstArray
                ?: return null to "Line ${trapEntry.keyLine}: 'richContent.traps' must be an array"
            arr.items.forEach { tNode ->
                if (tNode is JsonAstObject) {
                    val scenario = nonBlankString(tNode, "scenario", "situation")
                    if (scenario != null) {
                        traps.add(
                            SituationalTrap(
                                scenario = scenario,
                                temptingChoice = nonBlankString(tNode, "temptingChoice", "tempting").orEmpty(),
                                whyWrong = nonBlankString(tNode, "whyWrong", "explanation").orEmpty(),
                                cue = nonBlankString(tNode, "cue", "clue").orEmpty(),
                                bestResponse = nonBlankString(tNode, "bestResponse", "correctResponse").orEmpty()
                            )
                        )
                    }
                }
            }
        }

        val keyPoints = (obj.entries["keyPoints"]?.value as? JsonAstArray)?.items
            ?.mapNotNull { (it as? JsonAstString)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } }
            .orEmpty()

        val upgradesTopicId = nonBlankString(obj, "upgradesTopicId").orEmpty()
            .ifBlank { fallbackUpgradesTopicId }

        return RichLessonContent(
            objectives = objectives,
            hook = hook,
            sections = sections,
            myths = myths,
            traps = traps,
            keyPoints = keyPoints,
            upgradesTopicId = upgradesTopicId
        ) to null
    }

    private fun parseRationaleText(entry: JsonAstEntry, answerIndex: Int): String? {
        return when (val v = entry.value) {
            is JsonAstString -> v.value.trim().ifBlank { "Imported study question." }
            is JsonAstArray -> {
                val lines = v.items.mapIndexedNotNull { idx, node ->
                    (node as? JsonAstString)?.value?.trim()?.takeIf { it.isNotEmpty() }?.let { txt ->
                        val letter = ('A' + idx)
                        if (idx == answerIndex) "[$letter - Correct] $txt" else "[$letter] $txt"
                    }
                }
                if (lines.isEmpty()) "Imported study question." else lines.joinToString("\n")
            }
            is JsonAstObject -> {
                val parts = v.entries.entries.mapNotNull { (k, e) ->
                    (e.value as? JsonAstString)?.value?.trim()?.takeIf { it.isNotEmpty() }?.let { "$k: $it" }
                }
                if (parts.isEmpty()) "Imported study question." else parts.joinToString("\n")
            }
            else -> null
        }
    }

    private fun nonBlankString(obj: JsonAstObject, vararg keys: String): String? {
        for (k in keys) {
            val node = obj.entries[k]?.value
            if (node is JsonAstString && node.value.isNotBlank()) {
                return node.value.trim()
            }
        }
        return null
    }

    private data class ResolvedDomainTopic(
        val component: BleptComponent,
        val domainId: String,
        val domainShortTitle: String,
        val topicId: String
    )

    private fun resolveDomainAndTopic(
        componentStr: String?,
        subjectStr: String?,
        tosTopicStr: String?
    ): ResolvedDomainTopic {
        val allDomains = SaliganContentCatalog.builtInAllBleptDomains
        val allTopics = SaliganContentCatalog.builtInTopics

        // 1. Direct topic ID or title match
        if (!tosTopicStr.isNullOrBlank()) {
            val matchedTopic = allTopics.firstOrNull {
                it.id.equals(tosTopicStr, ignoreCase = true) ||
                    it.title.equals(tosTopicStr, ignoreCase = true) ||
                    it.title.contains(tosTopicStr, ignoreCase = true) ||
                    tosTopicStr.contains(it.title, ignoreCase = true)
            }
            if (matchedTopic != null) {
                val d = allDomains.firstOrNull { it.id == matchedTopic.domainId }
                if (d != null) {
                    return ResolvedDomainTopic(d.component, d.id, d.shortTitle, matchedTopic.id)
                }
            }
        }

        // 2. Direct subject/domain match
        if (!subjectStr.isNullOrBlank()) {
            val matchedTopic = allTopics.firstOrNull {
                it.id.equals(subjectStr, ignoreCase = true) ||
                    it.title.equals(subjectStr, ignoreCase = true) ||
                    it.title.contains(subjectStr, ignoreCase = true) ||
                    subjectStr.contains(it.title, ignoreCase = true)
            }
            if (matchedTopic != null) {
                val d = allDomains.firstOrNull { it.id == matchedTopic.domainId }
                if (d != null) {
                    return ResolvedDomainTopic(d.component, d.id, d.shortTitle, matchedTopic.id)
                }
            }

            val normalizedSubjectDomainId = SaliganContentCatalog.resolveDomainId(subjectStr)
            val matchedDomain = allDomains.firstOrNull {
                it.id.equals(subjectStr, ignoreCase = true) ||
                    it.id == normalizedSubjectDomainId ||
                    it.code.equals(subjectStr, ignoreCase = true) ||
                    it.shortTitle.equals(subjectStr, ignoreCase = true) ||
                    it.title.contains(subjectStr, ignoreCase = true) ||
                    it.shortTitle.contains(subjectStr, ignoreCase = true)
            }
            if (matchedDomain != null) {
                val topic = matchedDomain.topics.firstOrNull()?.id ?: matchedDomain.id
                return ResolvedDomainTopic(matchedDomain.component, matchedDomain.id, matchedDomain.shortTitle, topic)
            }
        }

        // 3. Component match
        val compNorm = componentStr.orEmpty().lowercase()
        val comp = when {
            "gen" in compNorm || "general" in compNorm -> BleptComponent.GENERAL_EDUCATION
            "prof" in compNorm || "professional" in compNorm -> BleptComponent.PROFESSIONAL_EDUCATION
            else -> BleptComponent.SOCIAL_STUDIES
        }
        val fallbackDomain = allDomains.first { it.component == comp }
        val fallbackTopic = fallbackDomain.topics.firstOrNull()?.id ?: fallbackDomain.id
        return ResolvedDomainTopic(comp, fallbackDomain.id, fallbackDomain.shortTitle, fallbackTopic)
    }

    fun serializeSections(sections: List<NoteSection>): String {
        val arr = JSONArray()
        sections.forEach { sec ->
            arr.put(
                JSONObject().apply {
                    put("heading", sec.heading)
                    put("bulletPoints", JSONArray(sec.bulletPoints))
                }
            )
        }
        return arr.toString()
    }

    fun deserializeSections(json: String): List<NoteSection> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.getJSONObject(i)
                val bulletsArr = o.optJSONArray("bulletPoints") ?: JSONArray()
                val bullets = (0 until bulletsArr.length()).map { j -> bulletsArr.optString(j, "") }
                    .filter { it.isNotBlank() }
                if (bullets.isEmpty()) null else NoteSection(o.optString("heading", "Study Notes"), bullets)
            }
        }.getOrDefault(emptyList())
    }

    fun serializeKeyTerms(terms: List<KeyTerm>): String {
        val arr = JSONArray()
        terms.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("term", t.term)
                    put("definition", t.definition)
                }
            )
        }
        return arr.toString()
    }

    fun deserializeKeyTerms(json: String): List<KeyTerm> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.getJSONObject(i)
                val term = o.optString("term", "")
                val def = o.optString("definition", "")
                if (term.isBlank() || def.isBlank()) null else KeyTerm(term, def)
            }
        }.getOrDefault(emptyList())
    }

    fun serializeStringList(items: List<String>): String = JSONArray(items).toString()

    fun deserializeStringList(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            (0 until arr.length()).map { arr.optString(it, "") }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }
}
