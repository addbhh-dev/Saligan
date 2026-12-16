package com.example.domain.importer

import com.example.data.content.SaliganContentCatalog
import com.example.domain.model.BleptComponent
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.CommonlyConfusedEntry
import com.example.domain.model.CommonlyConfusedTryIt
import com.example.domain.model.FlashcardItem
import com.example.domain.model.HighYieldTipItem
import com.example.domain.model.KeyTerm
import com.example.domain.model.LessonSourceClaim
import com.example.domain.model.MythFactItem
import com.example.domain.model.NoteSection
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

data class ImportSkippedItem(
    val line: Int,
    val label: String,
    val reason: String
)

enum class ImportConflictMode(val label: String) {
    MERGE_BY_TOPIC("Merge by topicId"),
    REPLACE("Replace existing"),
    SKIP("Skip existing")
}

data class ExistingTopicSnapshot(
    val topicId: String,
    val title: String,
    val isBuiltIn: Boolean,
    val hasOverview: Boolean = false,
    val sectionsCount: Int = 0,
    val keyTermsCount: Int = 0,
    val boardTipsCount: Int = 0,
    val flashcardsCount: Int = 0,
    val highYieldTipsCount: Int = 0,
    val commonlyConfusedCount: Int = 0,
    val sourcesCount: Int = 0,
    val existingQuestionIds: Set<String> = emptySet()
)

data class TopicMergePreview(
    val topicId: String,
    val title: String,
    val targetExists: Boolean,
    val isBuiltInTopic: Boolean,
    val addedSectionsCount: Int = 0,
    val addedKeyTermsCount: Int = 0,
    val addedBoardTipsCount: Int = 0,
    val addedFlashcardsCount: Int = 0,
    val addedHighYieldTipsCount: Int = 0,
    val addedCommonlyConfusedCount: Int = 0,
    val addedQuestionsCount: Int = 0,
    val replacedQuestionsCount: Int = 0,
    val addedSourcesCount: Int = 0,
    val keptExistingItems: List<String> = emptyList(),
    val updatedScalarFields: List<String> = emptyList()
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
    val richContent: RichLessonContent? = null,
    val topicId: String = id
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
    val mergePreviews: List<TopicMergePreview> = emptyList(),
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
        "topicId",
        "learningOutcome",
        "part",
        "commonlyConfused",
        "highYieldTips",
        "flashcards",
        "mnemonic",
        "unitKeyFacts",
        "sources",
        "verifyFlags",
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

    private val generatedIdCounter = java.util.concurrent.atomic.AtomicInteger(1)

    fun sanitizeJsonInput(raw: String): String {
        val noBom = raw.removePrefix("\uFEFF").trim()
        if (noBom.isEmpty()) return ""
        if (noBom.startsWith("{") || noBom.startsWith("[")) return noBom

        val fenceRegex = Regex("```(?:json|JSON)?\\s*\\n?([\\s\\S]*?)```")
        val fenceMatch = fenceRegex.find(noBom)
        if (fenceMatch != null) {
            val inner = fenceMatch.groupValues[1].trim()
            if (inner.startsWith("{") || inner.startsWith("[")) return inner
        }

        val firstObj = noBom.indexOf('{')
        val firstArr = noBom.indexOf('[')
        val start = when {
            firstObj >= 0 && firstArr >= 0 -> minOf(firstObj, firstArr)
            firstObj >= 0 -> firstObj
            firstArr >= 0 -> firstArr
            else -> -1
        }
        if (start >= 0) {
            val openChar = noBom[start]
            val closeChar = if (openChar == '{') '}' else ']'
            val end = noBom.lastIndexOf(closeChar)
            if (end > start) {
                return noBom.substring(start, end + 1).trim()
            }
        }
        return noBom
    }

    fun analyzeBackupJson(rawJson: String): BackupValidationResult {
        val parsed = LineAwareJsonParser.parse(sanitizeJsonInput(rawJson))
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
        existingQuestionIds: Set<String>,
        existingTopicsById: Map<String, ExistingTopicSnapshot> = emptyMap()
    ): ContentImportAnalysis {
        val parsed = LineAwareJsonParser.parse(sanitizeJsonInput(rawJson))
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
            val targetTopicId = lesson.richContent?.upgradesTopicId
                ?.takeIf { it.isNotBlank() }
                ?: lesson.topicId
            if (
                lesson.id in existingTopicIds ||
                lesson.topicId in existingTopicIds ||
                targetTopicId in existingTopicIds ||
                !seenLessonIds.add(lesson.id)
            ) {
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
                        ?: lesson.topicId.ifBlank { lesson.id }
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

        fun processQuestionNode(obj: JsonAstObject, fallbackIndex: Int = seenQuestionIds.size + 1) {
            val seq = generatedIdCounter.getAndIncrement()
            val qRes = validateQuestion(
                obj = obj,
                fallbackId = "imp_q_${fallbackIndex}_$seq",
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
                        processQuestionNode(node, idx + 1)
                    } else {
                        processLessonNode(node)
                    }
                }
            }

            is JsonAstObject -> {
                val questionContainerKeys = listOf(
                    "questions", "items", "quiz", "quizzes", "drill", "drills",
                    "practice", "data", "questionBank", "question_bank", "mcqs", "exam", "test"
                )
                val lessonContainerKeys = listOf(
                    "lessons", "topics", "studyNotes", "study_notes", "modules", "units"
                )
                val hasContainerKeys = (lessonContainerKeys + questionContainerKeys).any { it in root.entries }
                if (hasContainerKeys) {
                    lessonContainerKeys.forEach { key ->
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

                    questionContainerKeys.forEach { key ->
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
                                    processQuestionNode(node, idx + 1)
                                }
                            }
                        }
                    }
                } else if (isLikelyQuestionObject(root)) {
                    processQuestionNode(root, 1)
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

        val mergePreviews = if (fatalIfEmpty == null) {
            buildMergePreviews(
                validLessons = validLessons,
                validQuestions = validQuestions,
                existingTopicIds = existingTopicIds,
                existingQuestionIds = existingQuestionIds,
                existingTopicsById = existingTopicsById
            )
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
            mergePreviews = mergePreviews,
            detectedAsBackup = false,
            fatalError = fatalIfEmpty
        )
    }

    private fun buildMergePreviews(
        validLessons: List<ParsedImportedLesson>,
        validQuestions: List<ParsedImportedQuestion>,
        existingTopicIds: Set<String>,
        existingQuestionIds: Set<String>,
        existingTopicsById: Map<String, ExistingTopicSnapshot>
    ): List<TopicMergePreview> {
        val previews = mutableListOf<TopicMergePreview>()
        val coveredTopicIds = mutableSetOf<String>()

        validLessons.forEach { lesson ->
            val targetTopicId = lesson.richContent?.upgradesTopicId
                ?.takeIf { it.isNotBlank() }
                ?: lesson.topicId.ifBlank { lesson.id }
            coveredTopicIds.add(targetTopicId)
            coveredTopicIds.add(lesson.id)

            val existingSnap = existingTopicsById[targetTopicId] ?: existingTopicsById[lesson.id]
            val targetExists = existingSnap != null || targetTopicId in existingTopicIds || lesson.id in existingTopicIds
            val linkedQuestions = validQuestions.filter {
                it.topicId == targetTopicId || it.topicId == lesson.id
            }
            val addedQuestionsCount = linkedQuestions.count { it.id !in existingQuestionIds }
            val replacedQuestionsCount = linkedQuestions.count { it.id in existingQuestionIds }

            val rich = lesson.richContent
            val keptItems = buildList {
                if (existingSnap != null) {
                    if (existingSnap.hasOverview) add("overview")
                    if (existingSnap.sectionsCount > 0) add("${existingSnap.sectionsCount} note section(s)")
                    if (existingSnap.keyTermsCount > 0) add("${existingSnap.keyTermsCount} key term(s)")
                    if (existingSnap.boardTipsCount > 0) add("${existingSnap.boardTipsCount} board tip(s)")
                    if (existingSnap.flashcardsCount > 0) add("${existingSnap.flashcardsCount} flashcard(s)")
                    if (existingSnap.highYieldTipsCount > 0) add("${existingSnap.highYieldTipsCount} high-yield tip(s)")
                    if (existingSnap.commonlyConfusedCount > 0) add("${existingSnap.commonlyConfusedCount} commonly-confused entry(ies)")
                    if (existingSnap.existingQuestionIds.isNotEmpty()) add("${existingSnap.existingQuestionIds.size} existing question(s)")
                } else if (targetExists) {
                    add("existing topic content")
                }
            }

            val updatedFields = buildList {
                if (rich?.part?.isNotBlank() == true) add("part (${rich.part})")
                if (rich?.learningOutcome?.isNotBlank() == true) add("learningOutcome")
                if (rich?.mnemonic?.isNotBlank() == true) add("mnemonic")
                if (rich?.unitKeyFacts != null) add("unitKeyFacts table")
                if (rich?.verifyFlags?.isNotEmpty() == true) add("${rich.verifyFlags.size} verifyFlag(s)")
            }

            previews += TopicMergePreview(
                topicId = targetTopicId,
                title = existingSnap?.title ?: lesson.title,
                targetExists = targetExists,
                isBuiltInTopic = existingSnap?.isBuiltIn == true,
                addedSectionsCount = lesson.sections.size + (rich?.sections?.size ?: 0),
                addedKeyTermsCount = lesson.keyTerms.size,
                addedBoardTipsCount = lesson.boardTips.size,
                addedFlashcardsCount = rich?.flashcards?.size ?: 0,
                addedHighYieldTipsCount = rich?.highYieldTips?.size ?: 0,
                addedCommonlyConfusedCount = rich?.commonlyConfused?.size ?: 0,
                addedQuestionsCount = addedQuestionsCount,
                replacedQuestionsCount = replacedQuestionsCount,
                addedSourcesCount = rich?.sources?.size ?: 0,
                keptExistingItems = keptItems,
                updatedScalarFields = updatedFields
            )
        }

        // Group remaining standalone questions by topicId
        validQuestions
            .filter { it.topicId !in coveredTopicIds }
            .groupBy { it.topicId }
            .forEach { (topicId, questions) ->
                val existingSnap = existingTopicsById[topicId]
                val targetExists = existingSnap != null || topicId in existingTopicIds
                val addedQ = questions.count { it.id !in existingQuestionIds }
                val replacedQ = questions.count { it.id in existingQuestionIds }
                val keptItems = buildList {
                    if (existingSnap != null) {
                        add("existing lesson '${existingSnap.title}'")
                        if (existingSnap.existingQuestionIds.isNotEmpty()) {
                            add("${existingSnap.existingQuestionIds.size} existing question(s)")
                        }
                    } else if (targetExists) {
                        add("existing topic content")
                    }
                }
                previews += TopicMergePreview(
                    topicId = topicId,
                    title = existingSnap?.title ?: questions.first().tosTopic.ifBlank { topicId },
                    targetExists = targetExists,
                    isBuiltInTopic = existingSnap?.isBuiltIn == true,
                    addedQuestionsCount = addedQ,
                    replacedQuestionsCount = replacedQ,
                    keptExistingItems = keptItems
                )
            }

        return previews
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
        val hasQuestionFields = keys.any {
            it in setOf(
                "choices", "options", "answers", "answerIndex", "correctIndex",
                "answer", "correctAnswer", "correct_answer", "correct_index", "answer_index",
                "stem", "question", "prompt", "text", "item", "mcq",
                "choiceA", "optionA", "option_a", "choice_a"
            )
        }
        val hasLessonFields = keys.any {
            it in setOf(
                "content", "checkQuestions", "keyTerms", "sections", "richContent",
                "objectives", "myths", "traps", "hook", "upgradesTopicId",
                "learningOutcome", "part", "commonlyConfused", "highYieldTips",
                "flashcards", "mnemonic", "unitKeyFacts", "sources", "verifyFlags"
            )
        }
        return hasQuestionFields && !hasLessonFields
    }

    private fun isLikelyLessonObject(obj: JsonAstObject): Boolean {
        val keys = obj.entries.keys
        return keys.any {
            it in setOf(
                "title", "content", "overview", "summary", "checkQuestions", "keyTerms", "tosTopic",
                "richContent", "upgradesTopicId", "objectives", "hook", "myths", "traps", "keyPoints",
                "learningOutcome", "part", "commonlyConfused", "highYieldTips",
                "flashcards", "mnemonic", "unitKeyFacts", "sources", "verifyFlags"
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
        val explicitId = nonBlankString(obj, "id")
        val explicitTopicId = nonBlankString(obj, "topicId")
        val id = explicitId ?: explicitTopicId
            ?: return LessonParseOutcome(
                error = ImportSkippedItem(
                    line = obj.line,
                    label = nonBlankString(obj, "title") ?: "Lesson",
                    reason = "Line ${obj.line}: missing field 'topicId' / 'id'"
                )
            )
        val lessonTopicId = explicitTopicId ?: id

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
        val hasTopLevelRichFields = listOf(
            "objectives", "hook", "myths", "traps", "keyPoints",
            "learningOutcome", "learning_outcome", "part", "commonlyConfused",
            "highYieldTips", "flashcards", "mnemonic", "unitKeyFacts",
            "sources", "verifyFlags"
        ).any { it in obj.entries }

        val (parsedRich, richError) = when {
            richEntry != null -> parseRichContentNode(
                node = richEntry.value,
                keyLine = richEntry.keyLine,
                fallbackUpgradesTopicId = topUpgradesTopicId,
                fallbackTopicId = lessonTopicId,
                outerObj = obj
            )
            hasTopLevelRichFields -> parseRichContentNode(
                node = obj,
                keyLine = obj.line,
                fallbackUpgradesTopicId = topUpgradesTopicId,
                fallbackTopicId = lessonTopicId,
                outerObj = null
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

        val richContent = parsedRich?.let { r ->
            if (r.topicId.isBlank()) r.copy(topicId = lessonTopicId) else r
        }

        val contentEntry = obj.entries["content"]
            ?: obj.entries["overview"]
            ?: obj.entries["summary"]
            ?: obj.entries["sections"]?.takeIf { parsedRich == null || parsedRich.sections.isEmpty() }

        val (overview, sections, contentError) = if (contentEntry != null) {
            parseContentSections(contentEntry)
        } else if (richContent != null) {
            val derivedOverview = richContent.hook
                .ifBlank { richContent.learningOutcome }
                .ifBlank { richContent.objectives.firstOrNull().orEmpty() }
                .ifBlank { richContent.sections.firstOrNull()?.paragraphs?.firstOrNull().orEmpty() }
                .ifBlank { richContent.highYieldTips.firstOrNull()?.text.orEmpty() }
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

        val cqEntry = obj.entries["checkQuestions"]
            ?: obj.entries["questions"]
            ?: obj.entries["practiceQuestions"]
            ?: obj.entries["quiz"]
        val embeddedQuestions = when (cqEntry) {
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
            ?: lessonTopicId
        val resolved = resolveDomainAndTopic(componentStr, subjectStr, effectiveTosTopicStr)

        val summary = nonBlankString(obj, "summary")
            ?: richContent?.learningOutcome?.takeIf { it.isNotBlank() }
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
                tosTopic = nonBlankString(obj, "tosTopic", "topic") ?: title,
                code = code,
                title = title,
                summary = summary,
                overview = overview,
                sections = sections,
                keyTerms = keyTerms,
                boardTips = boardTips,
                estimatedMinutes = estimatedMinutes,
                richContent = richContent,
                topicId = lessonTopicId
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
        val labelHint = nonBlankString(obj, "id", "questionId", "question_id", "qid", "number")
            ?: nonBlankString(obj, "stem", "question", "prompt")?.take(40)
            ?: "Question"

        val id = nonBlankString(obj, "id", "questionId", "question_id", "qid", "number", "itemNumber", "item_id")
            ?: fallbackId
            ?: "imp_q_${generatedIdCounter.getAndIncrement()}_${obj.line}"

        val stem = nonBlankString(obj, "stem", "question", "prompt", "text", "item")
            ?: return QuestionParseOutcome(
                error = ImportSkippedItem(
                    line = obj.line,
                    label = id,
                    reason = "Line ${obj.line}: missing field 'question' / 'stem'"
                )
            )

        val choicesEntry = obj.entries["choices"] ?: obj.entries["options"] ?: obj.entries["answers"]

        val choices: List<String> = when {
            choicesEntry != null && choicesEntry.value is JsonAstArray -> {
                (choicesEntry.value as JsonAstArray).items.mapNotNull { item ->
                    when (item) {
                        is JsonAstString -> item.value.trim().takeIf { it.isNotEmpty() }
                        is JsonAstNumber -> item.raw.trim().takeIf { it.isNotEmpty() }
                        is JsonAstObject -> nonBlankString(item, "text", "choice", "option", "value", "label")
                        else -> null
                    }
                }
            }
            choicesEntry != null && choicesEntry.value is JsonAstObject -> {
                val entries = (choicesEntry.value as JsonAstObject).entries
                val sortedKeys = entries.keys.sortedWith(Comparator { a, b ->
                    val aIdx = when (a.uppercase()) { "A" -> 0; "B" -> 1; "C" -> 2; "D" -> 3; "E" -> 4; else -> a.toIntOrNull() ?: 99 }
                    val bIdx = when (b.uppercase()) { "A" -> 0; "B" -> 1; "C" -> 2; "D" -> 3; "E" -> 4; else -> b.toIntOrNull() ?: 99 }
                    aIdx.compareTo(bIdx)
                })
                sortedKeys.mapNotNull { key ->
                    when (val node = entries[key]?.value) {
                        is JsonAstString -> node.value.trim().takeIf { it.isNotEmpty() }
                        is JsonAstNumber -> node.raw.trim().takeIf { it.isNotEmpty() }
                        else -> null
                    }
                }
            }
            else -> {
                listOfNotNull(
                    nonBlankString(obj, "choiceA", "optionA", "option_a", "choice_a", "a"),
                    nonBlankString(obj, "choiceB", "optionB", "option_b", "choice_b", "b"),
                    nonBlankString(obj, "choiceC", "optionC", "option_c", "choice_c", "c"),
                    nonBlankString(obj, "choiceD", "optionD", "option_d", "choice_d", "d")
                )
            }
        }

        if (choices.isEmpty() && choicesEntry == null) {
            return QuestionParseOutcome(
                error = ImportSkippedItem(
                    line = obj.line,
                    label = id,
                    reason = "Line ${obj.line}: missing field 'choices'"
                )
            )
        }

        if (choices.size < 2) {
            val errLine = choicesEntry?.keyLine ?: obj.line
            return QuestionParseOutcome(
                error = ImportSkippedItem(
                    line = errLine,
                    label = id,
                    reason = "Line $errLine: 'choices' must contain at least 2 options"
                )
            )
        }

        val answerEntry = obj.entries["answerIndex"]
            ?: obj.entries["correctIndex"]
            ?: obj.entries["answer"]
            ?: obj.entries["correctAnswer"]
            ?: obj.entries["correct_answer"]
            ?: obj.entries["correct_index"]
            ?: obj.entries["answer_index"]
            ?: obj.entries["correct"]
            ?: obj.entries["key"]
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
                val rawTrim = v.value.trim()
                val upper = rawTrim.uppercase()
                val letterMatch = when {
                    upper == "A" || upper.startsWith("A)") || upper.startsWith("A.") || upper.startsWith("(A)") -> 0
                    upper == "B" || upper.startsWith("B)") || upper.startsWith("B.") || upper.startsWith("(B)") -> 1
                    upper == "C" || upper.startsWith("C)") || upper.startsWith("C.") || upper.startsWith("(C)") -> 2
                    upper == "D" || upper.startsWith("D)") || upper.startsWith("D.") || upper.startsWith("(D)") -> 3
                    upper == "E" || upper.startsWith("E)") || upper.startsWith("E.") || upper.startsWith("(E)") -> 4
                    upper == "F" || upper.startsWith("F)") || upper.startsWith("F.") || upper.startsWith("(F)") -> 5
                    else -> null
                }
                val intParsed = rawTrim.toIntOrNull()
                val textMatch = choices.indexOfFirst {
                    it.equals(rawTrim, ignoreCase = true) ||
                        rawTrim.equals(it.substringAfter(". ").trim(), ignoreCase = true)
                }.takeIf { it >= 0 }

                intParsed ?: letterMatch ?: textMatch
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
            ?: obj.entries["reason"]
            ?: obj.entries["feedback"]
        val rationale = if (rationaleEntry != null) {
            parseRationaleText(rationaleEntry, answerIndex) ?: "Imported study question."
        } else {
            "Imported study question."
        }

        val explicitTopicId = nonBlankString(obj, "topicId", "topic_id")
        val componentStr = nonBlankString(obj, "component", "componentName", "comp") ?: defaultComponent
        val subjectStr = nonBlankString(obj, "subject", "domain", "domainId", "domain_id", "subjectArea", "subject_name") ?: defaultSubject
        val tosTopicStr = nonBlankString(obj, "tosTopic", "topic", "tos_topic", "title") ?: defaultTosTopic
        val resolved = resolveDomainAndTopic(componentStr, subjectStr, tosTopicStr ?: explicitTopicId)

        val topicId = explicitTopicId ?: defaultTopicId ?: resolved.topicId
        val domainId = defaultDomainId ?: resolved.domainId

        val difficultyStr = nonBlankString(obj, "difficulty", "level", "cognitive")?.uppercase()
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
        fallbackUpgradesTopicId: String,
        fallbackTopicId: String,
        outerObj: JsonAstObject?
    ): Pair<RichLessonContent?, String?> {
        val obj = node as? JsonAstObject
            ?: return null to "Line $keyLine: 'richContent' must be an object"

        fun entryFor(vararg keys: String): JsonAstEntry? {
            for (k in keys) {
                obj.entries[k]?.let { return it }
                outerObj?.entries?.get(k)?.let { return it }
            }
            return null
        }

        fun strFor(vararg keys: String): String {
            return nonBlankString(obj, *keys)
                ?: outerObj?.let { nonBlankString(it, *keys) }
                ?: ""
        }

        val resolvedTopicId = strFor("topicId").ifBlank { fallbackTopicId }

        val objectives = (entryFor("objectives")?.value as? JsonAstArray)?.items
            ?.mapNotNull { (it as? JsonAstString)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } }
            .orEmpty()

        val hook = strFor("hook")

        val sections = mutableListOf<RichLessonSection>()
        entryFor("sections")?.let { secEntry ->
            val arr = secEntry.value as? JsonAstArray
                ?: return null to "Line ${secEntry.keyLine}: 'richContent.sections' must be an array"
            arr.items.forEach { secNode ->
                if (secNode is JsonAstObject) {
                    val rawType = nonBlankString(secNode, "type")
                    val type = RichSectionType.fromRaw(rawType)
                    if (type != null) {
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
                    } else if (outerObj == null) {
                        return null to "Line ${secNode.line}: section 'type' must be DEFINE, EXPLAIN, DISCUSS, or SYNTHESIZE"
                    }
                }
            }
        }

        val myths = mutableListOf<MythFactItem>()
        entryFor("myths")?.let { mythEntry ->
            val arr = mythEntry.value as? JsonAstArray
                ?: return null to "Line ${mythEntry.keyLine}: 'myths' must be an array"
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
        entryFor("traps")?.let { trapEntry ->
            val arr = trapEntry.value as? JsonAstArray
                ?: return null to "Line ${trapEntry.keyLine}: 'traps' must be an array"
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

        val keyPoints = (entryFor("keyPoints")?.value as? JsonAstArray)?.items
            ?.mapNotNull { (it as? JsonAstString)?.value?.trim()?.takeIf { s -> s.isNotEmpty() } }
            .orEmpty()

        val upgradesTopicId = strFor("upgradesTopicId").ifBlank { fallbackUpgradesTopicId }
        val learningOutcome = strFor("learningOutcome", "learning_outcome")
        val part = entryFor("part")?.let { e ->
            when (val v = e.value) {
                is JsonAstString -> v.value.trim()
                is JsonAstNumber -> v.raw
                else -> ""
            }
        }.orEmpty()
        val mnemonic = strFor("mnemonic")

        // Parse commonlyConfused
        val commonlyConfused = mutableListOf<CommonlyConfusedEntry>()
        entryFor("commonlyConfused")?.let { ccEntry ->
            val arr = ccEntry.value as? JsonAstArray
                ?: return null to "Line ${ccEntry.keyLine}: 'commonlyConfused' must be an array"
            arr.items.forEachIndexed { idx, cNode ->
                val cObj = cNode as? JsonAstObject
                    ?: return null to "Line ${cNode.line}: commonlyConfused[$idx] must be an object"
                val confusion = nonBlankString(cObj, "confusion", "pair", "topic", "misconception")
                    ?: return null to "Line ${cObj.line}: missing field 'confusion' in commonlyConfused[$idx]"
                val whyRight = nonBlankString(cObj, "whyRightAnswerIsRight", "explanation", "whyRight", "resolution")
                    ?: return null to "Line ${cObj.line}: missing field 'whyRightAnswerIsRight' in commonlyConfused[$idx]"
                val entryTopicId = nonBlankString(cObj, "topicId") ?: resolvedTopicId

                val tryIt = cObj.entries["tryIt"]?.let { tryEntry ->
                    val tryObj = tryEntry.value as? JsonAstObject
                        ?: return null to "Line ${tryEntry.keyLine}: 'tryIt' must be an object"
                    val stem = nonBlankString(tryObj, "stem", "question", "prompt")
                        ?: return null to "Line ${tryObj.line}: missing question/stem in 'tryIt'"
                    val chEntry = tryObj.entries["choices"] ?: tryObj.entries["options"]
                        ?: return null to "Line ${tryObj.line}: missing 'choices' in 'tryIt'"
                    val chArr = chEntry.value as? JsonAstArray
                        ?: return null to "Line ${chEntry.keyLine}: 'tryIt.choices' must be an array"
                    val choices = chArr.items.mapNotNull { item ->
                        (item as? JsonAstString)?.value?.trim()?.takeIf { it.isNotEmpty() }
                            ?: (item as? JsonAstNumber)?.raw
                    }
                    if (choices.size < 2) {
                        return null to "Line ${chEntry.keyLine}: 'tryIt.choices' must contain at least 2 options"
                    }
                    val ansEntry = tryObj.entries["answerIndex"] ?: tryObj.entries["correctIndex"] ?: tryObj.entries["answer"]
                        ?: return null to "Line ${tryObj.line}: missing 'answerIndex' in 'tryIt'"
                    val ansIdx = when (val v = ansEntry.value) {
                        is JsonAstNumber -> v.intValue
                        is JsonAstString -> when (val t = v.value.trim().uppercase()) {
                            "A" -> 0
                            "B" -> 1
                            "C" -> 2
                            "D" -> 3
                            else -> t.toIntOrNull()
                        }
                        else -> null
                    }
                    if (ansIdx == null || ansIdx !in choices.indices) {
                        return null to "Line ${ansEntry.keyLine}: invalid 'tryIt.answerIndex' (must be 0..${choices.lastIndex})"
                    }
                    val rationales = when (val rNode = (tryObj.entries["rationales"] ?: tryObj.entries["rationale"])?.value) {
                        is JsonAstArray -> rNode.items.map { (it as? JsonAstString)?.value?.trim().orEmpty() }
                        is JsonAstString -> listOf(rNode.value.trim())
                        else -> emptyList()
                    }
                    CommonlyConfusedTryIt(
                        stem = stem,
                        choices = choices,
                        answerIndex = ansIdx,
                        rationales = rationales
                    )
                }

                commonlyConfused += CommonlyConfusedEntry(
                    topicId = entryTopicId,
                    confusion = confusion,
                    whyRightAnswerIsRight = whyRight,
                    tryIt = tryIt
                )
            }
        }

        // Parse highYieldTips
        val highYieldTips = mutableListOf<HighYieldTipItem>()
        entryFor("highYieldTips")?.let { hyEntry ->
            val arr = hyEntry.value as? JsonAstArray
                ?: return null to "Line ${hyEntry.keyLine}: 'highYieldTips' must be an array"
            arr.items.forEach { nodeItem ->
                when (nodeItem) {
                    is JsonAstString -> nodeItem.value.trim().takeIf { it.isNotEmpty() }?.let { txt ->
                        highYieldTips += HighYieldTipItem(topicId = resolvedTopicId, text = txt)
                    }
                    is JsonAstObject -> {
                        val txt = nonBlankString(nodeItem, "text", "tip", "point", "summary")
                        if (txt != null) {
                            val tId = nonBlankString(nodeItem, "topicId") ?: resolvedTopicId
                            highYieldTips += HighYieldTipItem(topicId = tId, text = txt)
                        }
                    }
                    else -> Unit
                }
            }
        }

        // Parse flashcards
        val flashcards = mutableListOf<FlashcardItem>()
        entryFor("flashcards")?.let { fcEntry ->
            val arr = fcEntry.value as? JsonAstArray
                ?: return null to "Line ${fcEntry.keyLine}: 'flashcards' must be an array"
            arr.items.forEachIndexed { idx, nodeItem ->
                val fObj = nodeItem as? JsonAstObject
                    ?: return null to "Line ${nodeItem.line}: flashcards[$idx] must be an object"
                val front = nonBlankString(fObj, "front", "term", "prompt", "question")
                    ?: return null to "Line ${fObj.line}: missing 'front' in flashcards[$idx]"
                val back = nonBlankString(fObj, "back", "definition", "answer")
                    ?: return null to "Line ${fObj.line}: missing 'back' in flashcards[$idx]"
                val cardType = nonBlankString(fObj, "type", "category") ?: "Concept"
                val cardTopicId = nonBlankString(fObj, "topicId") ?: resolvedTopicId
                flashcards += FlashcardItem(
                    topicId = cardTopicId,
                    front = front,
                    back = back,
                    type = cardType
                )
            }
        }

        // Parse unitKeyFacts table
        val unitKeyFacts = entryFor("unitKeyFacts")?.let { ukfEntry ->
            when (val v = ukfEntry.value) {
                is JsonAstObject -> {
                    val tableTitle = nonBlankString(v, "title", "heading") ?: "Unit Key Facts"
                    val headers = (v.entries["headers"]?.value as? JsonAstArray ?: v.entries["columns"]?.value as? JsonAstArray)
                        ?.items
                        ?.map { (it as? JsonAstString)?.value?.trim().orEmpty() }
                        .orEmpty()
                    val rows = (v.entries["rows"]?.value as? JsonAstArray)?.items?.mapNotNull { rowNode ->
                        when (rowNode) {
                            is JsonAstArray -> rowNode.items.map { cell ->
                                when (cell) {
                                    is JsonAstString -> cell.value.trim()
                                    is JsonAstNumber -> cell.raw
                                    is JsonAstBoolean -> cell.value.toString()
                                    else -> ""
                                }
                            }
                            is JsonAstObject -> rowNode.entries.values.map { cellEntry ->
                                when (val cv = cellEntry.value) {
                                    is JsonAstString -> cv.value.trim()
                                    is JsonAstNumber -> cv.raw
                                    is JsonAstBoolean -> cv.value.toString()
                                    else -> ""
                                }
                            }
                            else -> null
                        }
                    }.orEmpty()
                    if (headers.any { it.isNotBlank() } || rows.isNotEmpty()) {
                        UnitKeyFactsTable(title = tableTitle, headers = headers, rows = rows)
                    } else null
                }
                is JsonAstArray -> {
                    val objRows = v.items.filterIsInstance<JsonAstObject>()
                    if (objRows.isNotEmpty()) {
                        val headers = objRows.first().entries.keys.toList()
                        val rows = objRows.map { rowObj ->
                            headers.map { key ->
                                when (val cv = rowObj.entries[key]?.value) {
                                    is JsonAstString -> cv.value.trim()
                                    is JsonAstNumber -> cv.raw
                                    is JsonAstBoolean -> cv.value.toString()
                                    else -> ""
                                }
                            }
                        }
                        UnitKeyFactsTable(title = "Unit Key Facts", headers = headers, rows = rows)
                    } else null
                }
                else -> return null to "Line ${ukfEntry.keyLine}: 'unitKeyFacts' must be a table object or array"
            }
        }

        // Parse sources
        val sources = mutableListOf<LessonSourceClaim>()
        entryFor("sources")?.let { srcEntry ->
            val arr = srcEntry.value as? JsonAstArray
                ?: return null to "Line ${srcEntry.keyLine}: 'sources' must be an array"
            arr.items.forEach { sNode ->
                when (sNode) {
                    is JsonAstObject -> {
                        val claim = nonBlankString(sNode, "claim", "fact", "statement", "note").orEmpty()
                        val source = nonBlankString(sNode, "source", "citation", "reference", "title").orEmpty()
                        if (claim.isNotEmpty() || source.isNotEmpty()) {
                            sources += LessonSourceClaim(claim = claim, source = source)
                        }
                    }
                    is JsonAstString -> sNode.value.trim().takeIf { it.isNotEmpty() }?.let {
                        sources += LessonSourceClaim(claim = it, source = "")
                    }
                    else -> Unit
                }
            }
        }

        // Parse verifyFlags
        val verifyFlags = mutableListOf<String>()
        entryFor("verifyFlags")?.let { vfEntry ->
            val arr = vfEntry.value as? JsonAstArray
                ?: return null to "Line ${vfEntry.keyLine}: 'verifyFlags' must be an array"
            arr.items.forEach { nodeItem ->
                when (nodeItem) {
                    is JsonAstString -> nodeItem.value.trim().takeIf { it.isNotEmpty() }?.let { verifyFlags += it }
                    is JsonAstObject -> nonBlankString(nodeItem, "flag", "message", "reason", "label")?.let { verifyFlags += it }
                    else -> Unit
                }
            }
        }

        return RichLessonContent(
            topicId = resolvedTopicId,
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
            when (node) {
                is JsonAstString -> if (node.value.isNotBlank()) return node.value.trim()
                is JsonAstNumber -> if (node.raw.isNotBlank()) return node.raw.trim()
                else -> Unit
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

        // 3. Component & keyword match
        val combinedText = listOfNotNull(componentStr, subjectStr, tosTopicStr).joinToString(" ").lowercase()
        val comp = when {
            "prof" in combinedText || "ped" in combinedText || "teach" in combinedText ||
                "ppst" in combinedText || "facilitat" in combinedText || "child" in combinedText ||
                "curric" in combinedText || "assess" in combinedText -> BleptComponent.PROFESSIONAL_EDUCATION
            "gen" in combinedText || "purposive" in combinedText || "comm" in combinedText ||
                "math" in combinedText || "filipino" in combinedText || "rizal" in combinedText ||
                "science" in combinedText || "sts" in combinedText -> BleptComponent.GENERAL_EDUCATION
            else -> BleptComponent.SOCIAL_STUDIES
        }
        val resolvedFallbackId = SaliganContentCatalog.resolveDomainId(subjectStr.orEmpty(), tosTopicStr.orEmpty())
        val fallbackDomain = allDomains.firstOrNull { it.id == resolvedFallbackId }
            ?: allDomains.first { it.component == comp }
        val fallbackTopic = fallbackDomain.topics.firstOrNull()?.id ?: fallbackDomain.id
        return ResolvedDomainTopic(fallbackDomain.component, fallbackDomain.id, fallbackDomain.shortTitle, fallbackTopic)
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
