package com.example.data.repository

import android.graphics.BitmapFactory
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.AppSettingsEntity
import com.example.data.local.ExamAttemptEntity
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.data.local.ImportedSourceEntity
import com.example.data.local.ImportedSourceType
import com.example.data.local.LinkOpenTarget
import com.example.data.local.LinkedAppEntity
import com.example.data.local.OfflinePageStorage
import com.example.data.local.QuestionAttemptLogEntity
import com.example.data.local.QuestionStatEntity
import com.example.data.local.SaliganDao
import com.example.data.local.SavedPdfEntity
import com.example.data.local.SourceBookmarkEntity
import com.example.data.local.SourceFolderStore
import com.example.data.local.StreakPetStore
import com.example.data.local.TopicProgressEntity
import com.example.ui.theme.TextSizePreference
import com.example.ui.theme.ThemePreference
import com.example.domain.LinkUrlValidator
import com.example.domain.UrlValidationResult
import com.example.domain.importer.ContentImportAnalysis
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.DocxTextExtractor
import com.example.domain.importer.ExistingTopicSnapshot
import com.example.domain.importer.ImportConflictMode
import com.example.domain.importer.ImportSkippedItem
import com.example.domain.importer.ParsedImportedLesson
import com.example.domain.importer.PdfFailureReason
import com.example.domain.importer.PdfInspector
import com.example.domain.importer.SaliganContentImporter
import com.example.domain.model.AssessmentMode
import com.example.domain.model.BleptComponent
import com.example.domain.model.ComponentMockRating
import com.example.domain.model.CuratedSource
import com.example.domain.model.MistakeReason
import com.example.domain.model.MockWeightedSummary
import com.example.domain.model.NoteSection
import com.example.domain.model.Question
import com.example.domain.model.ReviewStatus
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.StudyNoteContent
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import kotlin.math.roundToInt

data class DomainScoreBreakdown(
    val domainId: String,
    val correct: Int,
    val total: Int
) {
    val accuracyPercent: Int
        get() = if (total == 0) 0 else (correct * 100) / total
}

data class RecordedAnswerDetail(
    val questionId: String,
    val selectedIndex: Int?,
    val correctIndex: Int,
    val topicId: String = ""
) {
    val isCorrect: Boolean
        get() = selectedIndex != null && selectedIndex == correctIndex
}

data class ExamAttemptSummary(
    val id: Long,
    val mode: AssessmentMode,
    val title: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val elapsedSeconds: Int,
    val passed: Boolean,
    val domainBreakdowns: List<DomainScoreBreakdown>,
    val answerDetails: List<RecordedAnswerDetail>,
    val completedAt: Long,
    val topicId: String = "",
    val topicIds: List<String> = emptyList()
) {
    val scorePercent: Int
        get() = if (totalQuestions == 0) 0 else (correctCount * 100) / totalQuestions
}

data class WeakAreaItem(
    val domain: SyllabusDomain,
    val masteryPercent: Int,
    val examSharePercent: Int,
    val weightedImpact: Int
)

data class ComponentAnalytics(
    val component: BleptComponent,
    val progressPercent: Int,
    val topicsReviewed: Int,
    val totalTopics: Int,
    val questionsMastered: Int,
    val totalQuestions: Int,
    val gwaContribution: Double
)

enum class ReminderFrequency(val label: String) {
    ONCE("Once"),
    EVERY_2_DAYS("Every 2 days until I return")
}

sealed interface ImportedSourceResult {
    data class StoredSource(
        val entity: ImportedSourceEntity,
        val message: String
    ) : ImportedSourceResult

    data class JsonDetected(
        val rawJson: String,
        val fileName: String
    ) : ImportedSourceResult
}

data class ContentImportSummary(
    val importedLessonsCount: Int,
    val importedQuestionsCount: Int,
    val replacedCount: Int,
    val skippedItems: List<ImportSkippedItem>,
    val mergedCount: Int = 0
)

class SaliganRepository(
    private val dao: SaliganDao,
    val offlineStorage: OfflinePageStorage? = null,
    val sourceFolderStore: SourceFolderStore? = null,
    val streakPetStore: StreakPetStore? = null
) {

    val domains: List<SyllabusDomain>
        get() = SaliganContentCatalog.domains

    val allBleptDomains: List<SyllabusDomain>
        get() = SaliganContentCatalog.allBleptDomains

    val allTopics: List<SyllabusTopic>
        get() = SaliganContentCatalog.allTopics

    val allQuestions: List<Question>
        get() = SaliganContentCatalog.allQuestions

    val allSources: List<CuratedSource>
        get() = SaliganContentCatalog.allSources

    fun observeTopicProgressMap(): Flow<Map<String, TopicProgressEntity>> =
        dao.observeAllTopicProgress().map { list -> list.associateBy { it.topicId } }

    fun observeTopicProgress(topicId: String): Flow<TopicProgressEntity?> =
        dao.observeTopicProgress(topicId)

    fun observeQuestionStatsMap(): Flow<Map<String, QuestionStatEntity>> =
        dao.observeAllQuestionStats().map { list -> list.associateBy { it.questionId } }

    fun observeBookmarkedSourceIds(): Flow<Set<String>> =
        dao.observeSourceBookmarks().map { list -> list.map { it.sourceId }.toSet() }

    fun observeExamAttempts(): Flow<List<ExamAttemptSummary>> =
        dao.observeExamAttempts().map { entities -> entities.map { it.toSummary() } }

    fun observeExamAttemptById(attemptId: Long): Flow<ExamAttemptSummary?> =
        dao.observeExamAttemptById(attemptId).map { it?.toSummary() }

    fun observeQuestionAttemptLogs(): Flow<List<QuestionAttemptLogEntity>> =
        dao.observeQuestionAttemptLogs()

    fun observeMistakeAttemptLogs(): Flow<List<QuestionAttemptLogEntity>> =
        dao.observeMistakeAttemptLogs()

    fun observeQuestionAttemptLogsByExamId(attemptId: Long): Flow<List<QuestionAttemptLogEntity>> =
        dao.observeQuestionAttemptLogsByExamId(attemptId)

    fun observeSettings(): Flow<AppSettingsEntity> =
        dao.observeSettings().map { it ?: AppSettingsEntity() }

    fun observeLinkedApps(): Flow<List<LinkedAppEntity>> =
        dao.observeLinkedApps()

    fun observeLinkedAppById(linkId: Long): Flow<LinkedAppEntity?> =
        dao.observeLinkedAppById(linkId)

    suspend fun getLinkedAppByIdOnce(linkId: Long): LinkedAppEntity? =
        dao.getLinkedAppByIdOnce(linkId)

    fun observeSavedPdfs(): Flow<List<SavedPdfEntity>> =
        dao.observeSavedPdfs()

    fun observeImportedSources(): Flow<List<ImportedSourceEntity>> =
        dao.observeImportedSources()

    fun observeImportedLessons(): Flow<List<ImportedLessonEntity>> =
        dao.observeImportedLessons()

    fun observeImportedQuestions(): Flow<List<ImportedQuestionEntity>> =
        dao.observeImportedQuestions()

    fun observeCustomContentRevision(): Flow<Int> =
        combine(
            dao.observeImportedLessons(),
            dao.observeImportedQuestions()
        ) { lessons, questions ->
            SaliganContentCatalog.updateCustomContent(lessons, questions)
            var hash = 17
            hash = 31 * hash + lessons.size
            hash = 31 * hash + questions.size
            lessons.forEach { hash = 31 * hash + it.id.hashCode() + it.importedAt.toInt() }
            questions.forEach {
                hash = 31 * hash + it.id.hashCode() + it.importedAt.toInt() +
                    it.reviewStatus.hashCode() + it.cognitiveLevel.hashCode() + it.competencyCode.hashCode()
            }
            hash
        }

    suspend fun syncCustomContentCache() {
        val lessons = dao.getAllImportedLessonsOnce()
        val questions = dao.getAllImportedQuestionsOnce()
        SaliganContentCatalog.updateCustomContent(lessons, questions)
    }

    fun importedSourceFileFor(fileName: String): File? =
        offlineStorage?.importedFileFor(fileName)

    fun loadCachedDeepSynthesisJson(topicId: String): String? =
        offlineStorage?.loadDeepSynthesisJson(topicId)

    fun saveCachedDeepSynthesisJson(topicId: String, json: String): Boolean =
        offlineStorage?.saveDeepSynthesisJson(topicId, json) ?: false

    suspend fun importSourceFile(
        fileName: String,
        mimeType: String?,
        bytes: ByteArray
    ): Result<ImportedSourceResult> {
        if (bytes.isEmpty()) {
            return Result.failure(IllegalArgumentException("The selected file is empty."))
        }

        val cleanName = fileName.trim().ifBlank { "imported_file" }
        val ext = cleanName.substringAfterLast('.', "").lowercase()
        val normalizedMime = mimeType.orEmpty().lowercase()

        // Detect JSON by extension, MIME, or leading JSON character when text
        val looksLikeJson = ext == "json" ||
            normalizedMime.contains("json") ||
            (ext == "txt" && bytes.decodeToString().trimStart().let { it.startsWith("{") || it.startsWith("[") })

        if (looksLikeJson) {
            return Result.success(
                ImportedSourceResult.JsonDetected(
                    rawJson = bytes.decodeToString(),
                    fileName = cleanName
                )
            )
        }

        val detectedType = when {
            ext == "pdf" || normalizedMime == "application/pdf" -> ImportedSourceType.PDF
            ext == "docx" || normalizedMime.contains("wordprocessingml") -> ImportedSourceType.DOCX
            ext in setOf("png", "jpg", "jpeg", "webp", "gif", "bmp") || normalizedMime.startsWith("image/") ->
                ImportedSourceType.IMAGE
            ext in setOf("txt", "md", "text") || normalizedMime.startsWith("text/") ->
                ImportedSourceType.TEXT
            else -> return Result.failure(
                IllegalArgumentException(
                    "Unsupported file '$cleanName'. Pick a PDF, DOCX, image, text, or JSON file."
                )
            )
        }

        val now = System.currentTimeMillis()
        val storedExt = when (detectedType) {
            ImportedSourceType.PDF -> "pdf"
            ImportedSourceType.DOCX -> "docx"
            ImportedSourceType.IMAGE -> ext.ifBlank { "png" }
            ImportedSourceType.TEXT -> ext.ifBlank { "txt" }
            ImportedSourceType.JSON -> "json"
        }
        val storedFileName = offlineStorage?.buildImportedFileName(storedExt, now)
            ?: "imported_${now}.$storedExt"

        return when (detectedType) {
            ImportedSourceType.PDF -> {
                val hasPdfHeader = bytes.size >= 4 &&
                    bytes[0] == '%'.code.toByte() &&
                    bytes[1] == 'P'.code.toByte() &&
                    bytes[2] == 'D'.code.toByte() &&
                    bytes[3] == 'F'.code.toByte()
                if (!hasPdfHeader) {
                    return Result.failure(
                        IllegalArgumentException("Not a valid PDF file ('$cleanName' is missing %PDF header).")
                    )
                }
                if (offlineStorage != null && !offlineStorage.saveImportedBytes(storedFileName, bytes)) {
                    return Result.failure(IllegalStateException("Could not save PDF into offline storage."))
                }
                val savedFile = offlineStorage?.importedFileFor(storedFileName)
                val inspection = PdfInspector.inspectForImport(savedFile)
                val pageCount = inspection.pageCount.coerceAtLeast(countPdfPages(savedFile))
                val entity = ImportedSourceEntity(
                    title = cleanName.substringBeforeLast('.').ifBlank { cleanName },
                    fileName = storedFileName,
                    sourceType = ImportedSourceType.PDF.name,
                    mimeType = mimeType ?: "application/pdf",
                    fileSizeBytes = bytes.size.toLong(),
                    extractedText = "",
                    pageCount = pageCount,
                    importedAt = now
                )
                val insertedId = dao.insertImportedSource(entity)
                val statusMsg = when {
                    inspection.failureReason == PdfFailureReason.ENCRYPTED ->
                        "Imported PDF \"${entity.title}\" (encrypted — open to use another PDF app)."
                    inspection.failureReason == PdfFailureReason.CORRUPT ->
                        "Imported PDF \"${entity.title}\" (file may be corrupt — open to inspect)."
                    inspection.isScanned ->
                        "Imported scanned PDF \"${entity.title}\" ($pageCount page${if (pageCount == 1) "" else "s"})."
                    else ->
                        "Imported PDF \"${entity.title}\" ($pageCount page${if (pageCount == 1) "" else "s"})."
                }
                Result.success(
                    ImportedSourceResult.StoredSource(
                        entity = entity.copy(id = insertedId),
                        message = statusMsg
                    )
                )
            }

            ImportedSourceType.DOCX -> {
                val extractedResult = DocxTextExtractor.inspectDocx(ByteArrayInputStream(bytes))
                if (extractedResult.isFailure) {
                    return Result.failure(
                        IllegalArgumentException(
                            "Could not read DOCX file '$cleanName': ${extractedResult.exceptionOrNull()?.message ?: "invalid archive"}"
                        )
                    )
                }
                val extractedText = extractedResult.getOrDefault("").trim()
                if (offlineStorage != null && !offlineStorage.saveImportedBytes(storedFileName, bytes)) {
                    return Result.failure(IllegalStateException("Could not save DOCX into offline storage."))
                }
                val entity = ImportedSourceEntity(
                    title = cleanName.substringBeforeLast('.').ifBlank { cleanName },
                    fileName = storedFileName,
                    sourceType = ImportedSourceType.DOCX.name,
                    mimeType = mimeType ?: "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    fileSizeBytes = bytes.size.toLong(),
                    extractedText = extractedText,
                    pageCount = 1,
                    importedAt = now
                )
                val insertedId = dao.insertImportedSource(entity)
                Result.success(
                    ImportedSourceResult.StoredSource(
                        entity = entity.copy(id = insertedId),
                        message = "Imported DOCX \"${entity.title}\"."
                    )
                )
            }

            ImportedSourceType.IMAGE -> {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                    return Result.failure(
                        IllegalArgumentException("Not a valid image file ('$cleanName' could not be decoded).")
                    )
                }
                if (offlineStorage != null && !offlineStorage.saveImportedBytes(storedFileName, bytes)) {
                    return Result.failure(IllegalStateException("Could not save image into offline storage."))
                }
                val entity = ImportedSourceEntity(
                    title = cleanName.substringBeforeLast('.').ifBlank { cleanName },
                    fileName = storedFileName,
                    sourceType = ImportedSourceType.IMAGE.name,
                    mimeType = mimeType ?: "image/$storedExt",
                    fileSizeBytes = bytes.size.toLong(),
                    extractedText = "${bounds.outWidth}×${bounds.outHeight} px",
                    pageCount = 1,
                    importedAt = now
                )
                val insertedId = dao.insertImportedSource(entity)
                Result.success(
                    ImportedSourceResult.StoredSource(
                        entity = entity.copy(id = insertedId),
                        message = "Imported image \"${entity.title}\"."
                    )
                )
            }

            ImportedSourceType.TEXT -> {
                val rawText = bytes.decodeToString().trim()
                if (rawText.isEmpty()) {
                    return Result.failure(
                        IllegalArgumentException("The selected text file '$cleanName' is empty.")
                    )
                }
                if (offlineStorage != null && !offlineStorage.saveImportedBytes(storedFileName, bytes)) {
                    return Result.failure(IllegalStateException("Could not save text file into offline storage."))
                }
                val estimatedPages = ((rawText.split(Regex("\\s+")).size + 449) / 450).coerceAtLeast(1)
                val entity = ImportedSourceEntity(
                    title = cleanName.substringBeforeLast('.').ifBlank { cleanName },
                    fileName = storedFileName,
                    sourceType = ImportedSourceType.TEXT.name,
                    mimeType = mimeType ?: "text/plain",
                    fileSizeBytes = bytes.size.toLong(),
                    extractedText = rawText,
                    pageCount = estimatedPages,
                    importedAt = now
                )
                val insertedId = dao.insertImportedSource(entity)
                Result.success(
                    ImportedSourceResult.StoredSource(
                        entity = entity.copy(id = insertedId),
                        message = "Imported text \"${entity.title}\"."
                    )
                )
            }

            ImportedSourceType.JSON -> Result.failure(IllegalStateException("Unexpected JSON branch"))
        }
    }

    suspend fun importPastedText(
        title: String,
        rawText: String
    ): Result<ImportedSourceEntity> {
        val cleanedText = rawText.trim()
        if (cleanedText.isEmpty()) {
            return Result.failure(IllegalArgumentException("Paste or type some study notes first."))
        }
        val inferredTitle = title.trim()
            .ifBlank {
                cleanedText.lineSequence()
                    .map { it.trim() }
                    .firstOrNull { it.isNotEmpty() }
                    ?.take(48)
                    ?: "Pasted Study Notes"
            }
        val now = System.currentTimeMillis()
        val storedFileName = offlineStorage?.buildImportedFileName("txt", now)
            ?: "pasted_${now}.txt"
        val bytes = cleanedText.toByteArray(Charsets.UTF_8)
        if (offlineStorage != null && !offlineStorage.saveImportedBytes(storedFileName, bytes)) {
            return Result.failure(IllegalStateException("Could not save pasted notes into offline storage."))
        }
        val estimatedPages = ((cleanedText.split(Regex("\\s+")).size + 449) / 450).coerceAtLeast(1)
        val entity = ImportedSourceEntity(
            title = inferredTitle,
            fileName = storedFileName,
            sourceType = ImportedSourceType.TEXT.name,
            mimeType = "text/plain",
            fileSizeBytes = bytes.size.toLong(),
            extractedText = cleanedText,
            pageCount = estimatedPages,
            importedAt = now
        )
        val insertedId = dao.insertImportedSource(entity)
        return Result.success(entity.copy(id = insertedId))
    }

    private fun countPdfPages(file: File?): Int {
        if (file == null || !file.exists()) return 1
        return runCatching {
            android.os.ParcelFileDescriptor.open(file, android.os.ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                android.graphics.pdf.PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount.coerceAtLeast(1)
                }
            }
        }.getOrDefault(1)
    }

    suspend fun deleteImportedSource(sourceId: Long) {
        val existing = dao.getImportedSourceByIdOnce(sourceId) ?: return
        offlineStorage?.deleteImportedFile(existing.fileName)
        sourceFolderStore?.removeFolder(existing.fileName)
        dao.deleteImportedSourceById(sourceId)
    }

    suspend fun updateImportedSourceExtractedText(
        sourceId: Long,
        extractedText: String,
        pageCount: Int
    ): ImportedSourceEntity? {
        val existing = dao.getImportedSourceByIdOnce(sourceId) ?: return null
        val updated = existing.copy(
            extractedText = extractedText.trim(),
            pageCount = pageCount.coerceAtLeast(1)
        )
        dao.insertImportedSource(updated)
        return updated
    }

    suspend fun saveGeneratedReviewer(
        lessons: List<ImportedLessonEntity>,
        questions: List<ImportedQuestionEntity>
    ) {
        val dedupedLessons = lessons.associateBy { it.id }.values.toList()
        val dedupedQuestions = questions.associateBy { it.id }.values.toList()
        if (dedupedLessons.isNotEmpty()) {
            dao.upsertImportedLessons(dedupedLessons)
        }
        if (dedupedQuestions.isNotEmpty()) {
            dao.upsertImportedQuestions(dedupedQuestions)
        }
        syncCustomContentCache()
    }

    suspend fun bulkUpdateReviewStatus(
        lessonIds: Set<String>,
        questionIds: Set<String>,
        targetStatus: ReviewStatus
    ): Pair<Int, Int> {
        var updatedLessonsCount = 0
        var updatedQuestionsCount = 0

        if (lessonIds.isNotEmpty()) {
            val updatedLessons = dao.getAllImportedLessonsOnce()
                .filter { it.id in lessonIds }
                .map { CustomContentCodec.withLessonReviewStatus(it, targetStatus) }
            if (updatedLessons.isNotEmpty()) {
                dao.upsertImportedLessons(updatedLessons)
                updatedLessonsCount = updatedLessons.size
            }
        }

        if (questionIds.isNotEmpty()) {
            val updatedQuestions = dao.getAllImportedQuestionsOnce()
                .filter { it.id in questionIds }
                .map { it.copy(reviewStatus = targetStatus.name) }
            if (updatedQuestions.isNotEmpty()) {
                dao.upsertImportedQuestions(updatedQuestions)
                updatedQuestionsCount = updatedQuestions.size
            }
        }

        if (updatedLessonsCount > 0 || updatedQuestionsCount > 0) {
            syncCustomContentCache()
        }
        return updatedLessonsCount to updatedQuestionsCount
    }

    suspend fun getImportedLessonPreviewTopic(topicId: String): SyllabusTopic? {
        val entity = dao.getAllImportedLessonsOnce().firstOrNull {
            it.id == topicId || it.topicId == topicId
        } ?: return null
        val effectiveTopicId = entity.topicId.trim().ifBlank { entity.id }
        val resolvedDomainId = SaliganContentCatalog.resolveDomainId(entity.domainId, effectiveTopicId)
        val rich = CustomContentCodec.deserializeRichContent(entity.richContentJson)?.let { r ->
            if (r.topicId.isBlank()) r.copy(topicId = effectiveTopicId) else r
        }
        return SyllabusTopic(
            id = entity.id,
            domainId = resolvedDomainId,
            code = entity.code,
            title = entity.title,
            summary = entity.summary,
            estimatedMinutes = entity.estimatedMinutes,
            studyNotes = StudyNoteContent(
                overview = entity.overview,
                sections = SaliganContentImporter.deserializeSections(entity.sectionsJson)
            ),
            keyTerms = SaliganContentImporter.deserializeKeyTerms(entity.keyTermsJson),
            boardTips = SaliganContentImporter.deserializeStringList(entity.boardTipsJson),
            richContent = rich
        )
    }

    suspend fun inspectContentImport(rawJson: String): ContentImportAnalysis {
        syncCustomContentCache()
        val importedLessons = dao.getAllImportedLessonsOnce()
        val importedQuestions = dao.getAllImportedQuestionsOnce()
        val builtInTopicIds = SaliganContentCatalog.builtInTopics.map { it.id }.toSet()

        val questionsByTopicId = mutableMapOf<String, MutableSet<String>>()
        SaliganContentCatalog.allQuestions.forEach { q ->
            questionsByTopicId.getOrPut(q.topicId) { linkedSetOf() }.add(q.id)
        }
        importedQuestions.forEach { q ->
            questionsByTopicId.getOrPut(q.topicId) { linkedSetOf() }.add(q.id)
        }

        val existingTopicsById = linkedMapOf<String, ExistingTopicSnapshot>()
        SaliganContentCatalog.allTopics.forEach { topic ->
            val rich = topic.richContent
            val snap = ExistingTopicSnapshot(
                topicId = topic.id,
                title = topic.title,
                isBuiltIn = topic.id in builtInTopicIds,
                hasOverview = topic.studyNotes.overview.isNotBlank(),
                sectionsCount = topic.studyNotes.sections.size + (rich?.sections?.size ?: 0),
                keyTermsCount = topic.keyTerms.size,
                boardTipsCount = topic.boardTips.size,
                flashcardsCount = rich?.flashcards?.size ?: 0,
                highYieldTipsCount = rich?.highYieldTips?.size ?: 0,
                commonlyConfusedCount = rich?.commonlyConfused?.size ?: 0,
                sourcesCount = rich?.sources?.size ?: 0,
                existingQuestionIds = questionsByTopicId[topic.id].orEmpty()
            )
            existingTopicsById[topic.id] = snap
            rich?.upgradesTopicId?.takeIf { it.isNotBlank() }?.let { upId ->
                existingTopicsById.putIfAbsent(upId, snap)
            }
        }

        importedLessons.forEach { entity ->
            val tid = entity.topicId.trim().ifBlank { entity.id }
            val rich = CustomContentCodec.deserializeRichContent(entity.richContentJson)
            val snap = ExistingTopicSnapshot(
                topicId = tid,
                title = entity.title,
                isBuiltIn = tid in builtInTopicIds || rich?.upgradesTopicId in builtInTopicIds,
                hasOverview = entity.overview.isNotBlank(),
                sectionsCount = SaliganContentImporter.deserializeSections(entity.sectionsJson).size +
                    (rich?.sections?.size ?: 0),
                keyTermsCount = SaliganContentImporter.deserializeKeyTerms(entity.keyTermsJson).size,
                boardTipsCount = SaliganContentImporter.deserializeStringList(entity.boardTipsJson).size,
                flashcardsCount = rich?.flashcards?.size ?: 0,
                highYieldTipsCount = rich?.highYieldTips?.size ?: 0,
                commonlyConfusedCount = rich?.commonlyConfused?.size ?: 0,
                sourcesCount = rich?.sources?.size ?: 0,
                existingQuestionIds = (questionsByTopicId[entity.id].orEmpty() + questionsByTopicId[tid].orEmpty())
            )
            existingTopicsById.putIfAbsent(entity.id, snap)
            existingTopicsById.putIfAbsent(tid, snap)
            rich?.upgradesTopicId?.takeIf { it.isNotBlank() }?.let { upId ->
                existingTopicsById.putIfAbsent(upId, snap)
            }
        }

        val existingTopicIds = (
            SaliganContentCatalog.allTopics.map { it.id } +
                existingTopicsById.keys +
                importedLessons.map { it.id }
            ).toSet()
        val existingQuestionIds = (
            SaliganContentCatalog.allQuestions.map { it.id } +
                importedQuestions.map { it.id }
            ).toSet()

        return SaliganContentImporter.analyzeContentJson(
            rawJson = rawJson,
            existingTopicIds = existingTopicIds,
            existingQuestionIds = existingQuestionIds,
            existingTopicsById = existingTopicsById
        )
    }

    suspend fun commitContentImport(
        analysis: ContentImportAnalysis,
        replaceDuplicates: Boolean
    ): ContentImportSummary = commitContentImport(
        analysis = analysis,
        conflictMode = if (replaceDuplicates) ImportConflictMode.REPLACE else ImportConflictMode.SKIP
    )

    suspend fun commitContentImport(
        analysis: ContentImportAnalysis,
        conflictMode: ImportConflictMode = ImportConflictMode.MERGE_BY_TOPIC
    ): ContentImportSummary {
        syncCustomContentCache()
        val now = System.currentTimeMillis()
        val existingLessonsList = dao.getAllImportedLessonsOnce()
        val importedLessonMap = existingLessonsList.associateBy { it.id }.toMutableMap()
        val builtInTopicMap = SaliganContentCatalog.builtInTopics.associateBy { it.id }

        val currentTopicIds = (
            SaliganContentCatalog.allTopics.map { it.id } +
                existingLessonsList.map { it.id } +
                existingLessonsList.mapNotNull { it.topicId.takeIf { tid -> tid.isNotBlank() } }
            ).toMutableSet()
        val currentQuestionIds = (
            SaliganContentCatalog.allQuestions.map { it.id } +
                dao.getAllImportedQuestionsOnce().map { it.id }
            ).toMutableSet()

        val allSkipped = analysis.skippedItems.toMutableList()
        val lessonsToUpsert = linkedMapOf<String, ImportedLessonEntity>()
        val questionsToUpsert = linkedMapOf<String, ImportedQuestionEntity>()
        var replacedCount = 0
        var mergedCount = 0

        fun findMatchingImportedLesson(lesson: ParsedImportedLesson, targetTopicId: String): ImportedLessonEntity? {
            val candidates = listOfNotNull(
                lesson.id.takeIf { it.isNotBlank() },
                targetTopicId.takeIf { it.isNotBlank() },
                lesson.topicId.takeIf { it.isNotBlank() }
            )
            candidates.forEach { key ->
                lessonsToUpsert[key]?.let { return it }
                importedLessonMap[key]?.let { return it }
            }
            val matchInUpsert = lessonsToUpsert.values.firstOrNull { entity ->
                val rich = CustomContentCodec.deserializeRichContent(entity.richContentJson)
                entity.topicId == targetTopicId ||
                    rich?.upgradesTopicId == targetTopicId ||
                    entity.topicId == lesson.id
            }
            if (matchInUpsert != null) return matchInUpsert
            return importedLessonMap.values.firstOrNull { entity ->
                val rich = CustomContentCodec.deserializeRichContent(entity.richContentJson)
                entity.topicId == targetTopicId ||
                    rich?.upgradesTopicId == targetTopicId ||
                    entity.topicId == lesson.id
            }
        }

        analysis.validLessons.forEach { lesson ->
            val targetTopicId = lesson.richContent?.upgradesTopicId
                ?.takeIf { it.isNotBlank() }
                ?: lesson.topicId.ifBlank { lesson.id }

            when (conflictMode) {
                ImportConflictMode.SKIP -> {
                    val exists = lesson.id in currentTopicIds || targetTopicId in currentTopicIds
                    if (exists) {
                        allSkipped.add(
                            ImportSkippedItem(
                                line = 0,
                                label = lesson.title,
                                reason = "Duplicate lesson ID '${lesson.id}' skipped"
                            )
                        )
                    } else {
                        currentTopicIds.add(lesson.id)
                        currentTopicIds.add(targetTopicId)
                        val entity = parsedLessonToEntity(lesson, targetTopicId, now)
                        lessonsToUpsert[entity.id] = entity
                    }
                }

                ImportConflictMode.REPLACE -> {
                    if (lesson.id in currentTopicIds || targetTopicId in currentTopicIds) {
                        replacedCount++
                    }
                    currentTopicIds.add(lesson.id)
                    currentTopicIds.add(targetTopicId)
                    val entity = parsedLessonToEntity(lesson, targetTopicId, now)
                    lessonsToUpsert[entity.id] = entity
                }

                ImportConflictMode.MERGE_BY_TOPIC -> {
                    val existingEntity = findMatchingImportedLesson(lesson, targetTopicId)
                    val builtInTopic = builtInTopicMap[targetTopicId] ?: builtInTopicMap[lesson.id]

                    val finalEntity = when {
                        existingEntity != null -> {
                            mergedCount++
                            mergeLessonIntoExistingEntity(
                                existing = existingEntity,
                                incoming = lesson,
                                targetTopicId = targetTopicId,
                                timestamp = now
                            )
                        }
                        builtInTopic != null -> {
                            mergedCount++
                            mergeLessonWithBuiltInTopic(
                                builtIn = builtInTopic,
                                incoming = lesson,
                                timestamp = now
                            )
                        }
                        else -> parsedLessonToEntity(lesson, targetTopicId, now)
                    }

                    currentTopicIds.add(finalEntity.id)
                    currentTopicIds.add(finalEntity.topicId.ifBlank { targetTopicId })
                    lessonsToUpsert[finalEntity.id] = finalEntity
                }
            }
        }

        analysis.validQuestions.forEach { q ->
            val resolvedTopicId = q.topicId.ifBlank { q.domainId }
            val exists = q.id in currentQuestionIds
            when (conflictMode) {
                ImportConflictMode.SKIP -> {
                    if (exists) {
                        allSkipped.add(
                            ImportSkippedItem(
                                line = 0,
                                label = q.id,
                                reason = "Duplicate question ID '${q.id}' skipped"
                            )
                        )
                    } else {
                        currentQuestionIds.add(q.id)
                        val entity = parsedQuestionToEntity(q, resolvedTopicId, now)
                        questionsToUpsert[entity.id] = entity
                    }
                }

                ImportConflictMode.REPLACE -> {
                    if (exists) replacedCount++
                    currentQuestionIds.add(q.id)
                    val entity = parsedQuestionToEntity(q, resolvedTopicId, now)
                    questionsToUpsert[entity.id] = entity
                }

                ImportConflictMode.MERGE_BY_TOPIC -> {
                    if (!exists) {
                        currentQuestionIds.add(q.id)
                        val entity = parsedQuestionToEntity(q, resolvedTopicId, now)
                        questionsToUpsert[entity.id] = entity
                    }
                }
            }
        }

        val dedupedLessons = lessonsToUpsert.values.toList()
        val dedupedQuestions = questionsToUpsert.values.toList()

        if (dedupedLessons.isNotEmpty()) {
            dao.upsertImportedLessons(dedupedLessons)
        }
        if (dedupedQuestions.isNotEmpty()) {
            dao.upsertImportedQuestions(dedupedQuestions)
        }
        syncCustomContentCache()

        return ContentImportSummary(
            importedLessonsCount = dedupedLessons.size,
            importedQuestionsCount = dedupedQuestions.size,
            replacedCount = replacedCount,
            skippedItems = allSkipped,
            mergedCount = mergedCount
        )
    }

    private fun parsedLessonToEntity(
        lesson: ParsedImportedLesson,
        targetTopicId: String,
        timestamp: Long
    ): ImportedLessonEntity {
        val rich = lesson.richContent?.let { r ->
            if (r.topicId.isBlank()) r.copy(topicId = targetTopicId) else r
        }
        return ImportedLessonEntity(
            id = lesson.id,
            domainId = lesson.domainId,
            componentName = lesson.componentName,
            subjectName = lesson.subjectName,
            tosTopic = lesson.tosTopic,
            code = lesson.code,
            title = lesson.title,
            summary = lesson.summary,
            overview = lesson.overview,
            sectionsJson = SaliganContentImporter.serializeSections(lesson.sections),
            keyTermsJson = SaliganContentImporter.serializeKeyTerms(lesson.keyTerms),
            boardTipsJson = SaliganContentImporter.serializeStringList(lesson.boardTips),
            estimatedMinutes = lesson.estimatedMinutes,
            importedAt = timestamp,
            richContentJson = CustomContentCodec.serializeRichContent(rich),
            topicId = targetTopicId
        )
    }

    private fun parsedQuestionToEntity(
        q: com.example.domain.importer.ParsedImportedQuestion,
        resolvedTopicId: String,
        timestamp: Long
    ): ImportedQuestionEntity {
        return ImportedQuestionEntity(
            id = q.id,
            domainId = q.domainId,
            topicId = resolvedTopicId,
            componentName = q.componentName,
            subjectName = q.subjectName,
            tosTopic = q.tosTopic,
            stem = q.stem,
            choicesJson = SaliganContentImporter.serializeStringList(q.choices),
            correctIndex = q.correctIndex,
            rationale = q.rationale,
            difficulty = q.difficulty.name,
            referenceHint = q.referenceHint,
            importedAt = timestamp,
            competencyCode = q.competencyCode,
            cognitiveLevel = q.cognitiveLevel.name,
            reviewStatus = q.reviewStatus.name
        )
    }

    private fun mergeLessonIntoExistingEntity(
        existing: ImportedLessonEntity,
        incoming: ParsedImportedLesson,
        targetTopicId: String,
        timestamp: Long
    ): ImportedLessonEntity {
        val existingSections = SaliganContentImporter.deserializeSections(existing.sectionsJson)
        val mergedSections = mergeNoteSections(existingSections, incoming.sections)

        val existingTerms = SaliganContentImporter.deserializeKeyTerms(existing.keyTermsJson)
        val mergedTerms = (existingTerms + incoming.keyTerms)
            .distinctBy { it.term.trim().lowercase() }

        val existingTips = SaliganContentImporter.deserializeStringList(existing.boardTipsJson)
        val mergedTips = (existingTips + incoming.boardTips)
            .filter { it.isNotBlank() }
            .distinctBy { it.trim().lowercase() }

        val existingRich = CustomContentCodec.deserializeRichContent(existing.richContentJson)
        val mergedRich = mergeRichLessonContent(existingRich, incoming.richContent, targetTopicId)
        val existingStatus = CustomContentCodec.lessonReviewStatus(existing)

        return existing.copy(
            topicId = existing.topicId.ifBlank { targetTopicId },
            domainId = existing.domainId.ifBlank { incoming.domainId },
            componentName = existing.componentName.ifBlank { incoming.componentName },
            subjectName = existing.subjectName.ifBlank { incoming.subjectName },
            tosTopic = existing.tosTopic.ifBlank { incoming.tosTopic },
            code = existing.code.ifBlank { incoming.code },
            title = existing.title.ifBlank { incoming.title },
            summary = existing.summary.ifBlank { incoming.summary },
            overview = existing.overview.ifBlank { incoming.overview },
            sectionsJson = SaliganContentImporter.serializeSections(mergedSections),
            keyTermsJson = SaliganContentImporter.serializeKeyTerms(mergedTerms),
            boardTipsJson = SaliganContentImporter.serializeStringList(mergedTips),
            estimatedMinutes = if (existing.estimatedMinutes > 0) existing.estimatedMinutes else incoming.estimatedMinutes,
            importedAt = timestamp,
            richContentJson = CustomContentCodec.serializeRichContent(mergedRich, existingStatus)
        )
    }

    private fun mergeLessonWithBuiltInTopic(
        builtIn: SyllabusTopic,
        incoming: ParsedImportedLesson,
        timestamp: Long
    ): ImportedLessonEntity {
        val mergedSections = mergeNoteSections(builtIn.studyNotes.sections, incoming.sections)
        val mergedTerms = (builtIn.keyTerms + incoming.keyTerms)
            .distinctBy { it.term.trim().lowercase() }
        val mergedTips = (builtIn.boardTips + incoming.boardTips)
            .filter { it.isNotBlank() }
            .distinctBy { it.trim().lowercase() }
        val baseIncomingRich = (incoming.richContent ?: RichLessonContent(topicId = builtIn.id)).let { r ->
            if (r.upgradesTopicId.isBlank() && incoming.id != builtIn.id) {
                r.copy(upgradesTopicId = builtIn.id, topicId = builtIn.id)
            } else {
                r.copy(topicId = r.topicId.ifBlank { builtIn.id })
            }
        }
        val mergedRich = mergeRichLessonContent(builtIn.richContent, baseIncomingRich, builtIn.id)

        return ImportedLessonEntity(
            id = incoming.id,
            domainId = incoming.domainId.ifBlank { builtIn.domainId },
            componentName = incoming.componentName,
            subjectName = incoming.subjectName,
            tosTopic = builtIn.title.ifBlank { incoming.tosTopic },
            code = builtIn.code.ifBlank { incoming.code },
            title = builtIn.title.ifBlank { incoming.title },
            summary = builtIn.summary.ifBlank { incoming.summary },
            overview = builtIn.studyNotes.overview.ifBlank { incoming.overview },
            sectionsJson = SaliganContentImporter.serializeSections(mergedSections),
            keyTermsJson = SaliganContentImporter.serializeKeyTerms(mergedTerms),
            boardTipsJson = SaliganContentImporter.serializeStringList(mergedTips),
            estimatedMinutes = if (incoming.estimatedMinutes > 0) incoming.estimatedMinutes else builtIn.estimatedMinutes,
            importedAt = timestamp,
            richContentJson = CustomContentCodec.serializeRichContent(mergedRich),
            topicId = builtIn.id
        )
    }

    private fun mergeNoteSections(
        existing: List<NoteSection>,
        incoming: List<NoteSection>
    ): List<NoteSection> {
        if (existing.isEmpty()) return incoming
        if (incoming.isEmpty()) return existing
        val byHeading = linkedMapOf<String, NoteSection>()
        existing.forEach { sec ->
            val key = sec.heading.trim().lowercase()
            byHeading[key] = sec
        }
        incoming.forEach { sec ->
            val key = sec.heading.trim().lowercase()
            val prev = byHeading[key]
            if (prev == null) {
                byHeading[key] = sec
            } else {
                val mergedBullets = (prev.bulletPoints + sec.bulletPoints)
                    .filter { it.isNotBlank() }
                    .distinctBy { it.trim().lowercase() }
                byHeading[key] = prev.copy(bulletPoints = mergedBullets)
            }
        }
        return byHeading.values.toList()
    }

    private fun mergeRichLessonContent(
        existing: RichLessonContent?,
        incoming: RichLessonContent?,
        targetTopicId: String
    ): RichLessonContent? {
        if (existing == null && incoming == null) return null
        if (existing == null) return incoming?.let { if (it.topicId.isBlank()) it.copy(topicId = targetTopicId) else it }
        if (incoming == null) return if (existing.topicId.isBlank()) existing.copy(topicId = targetTopicId) else existing

        val mergedSections = mutableListOf<RichLessonSection>()
        val seenSectionKeys = mutableMapOf<Pair<String, String>, Int>()
        existing.sections.forEach { sec ->
            val key = sec.type.name to sec.heading.trim().lowercase()
            seenSectionKeys[key] = mergedSections.size
            mergedSections += sec
        }
        incoming.sections.forEach { sec ->
            val key = sec.type.name to sec.heading.trim().lowercase()
            val idx = seenSectionKeys[key]
            if (idx == null) {
                seenSectionKeys[key] = mergedSections.size
                mergedSections += sec
            } else {
                val prev = mergedSections[idx]
                mergedSections[idx] = prev.copy(
                    paragraphs = (prev.paragraphs + sec.paragraphs).distinct(),
                    example = prev.example.ifBlank { sec.example },
                    quickCheck = prev.quickCheck ?: sec.quickCheck
                )
            }
        }

        return RichLessonContent(
            topicId = existing.topicId.ifBlank { incoming.topicId }.ifBlank { targetTopicId },
            objectives = (existing.objectives + incoming.objectives)
                .filter { it.isNotBlank() }
                .distinctBy { it.trim().lowercase() },
            hook = existing.hook.ifBlank { incoming.hook },
            sections = mergedSections,
            myths = (existing.myths + incoming.myths)
                .distinctBy { it.statement.trim().lowercase() },
            traps = (existing.traps + incoming.traps)
                .distinctBy { it.scenario.trim().lowercase() },
            keyPoints = (existing.keyPoints + incoming.keyPoints)
                .filter { it.isNotBlank() }
                .distinctBy { it.trim().lowercase() },
            upgradesTopicId = existing.upgradesTopicId.ifBlank { incoming.upgradesTopicId },
            learningOutcome = existing.learningOutcome.ifBlank { incoming.learningOutcome },
            part = existing.part.ifBlank { incoming.part },
            commonlyConfused = (existing.commonlyConfused + incoming.commonlyConfused)
                .distinctBy { it.confusion.trim().lowercase() },
            highYieldTips = (existing.highYieldTips + incoming.highYieldTips)
                .distinctBy { it.text.trim().lowercase() },
            flashcards = (existing.flashcards + incoming.flashcards)
                .distinctBy { "${it.type.trim().lowercase()}::${it.front.trim().lowercase()}" },
            mnemonic = existing.mnemonic.ifBlank { incoming.mnemonic },
            unitKeyFacts = existing.unitKeyFacts ?: incoming.unitKeyFacts,
            sources = (existing.sources + incoming.sources)
                .distinctBy { "${it.claim.trim().lowercase()}::${it.source.trim().lowercase()}" },
            verifyFlags = (existing.verifyFlags + incoming.verifyFlags)
                .filter { it.isNotBlank() }
                .distinctBy { it.trim().lowercase() }
        )
    }

    suspend fun deleteImportedLesson(lessonId: String) {
        dao.deleteImportedLessonById(lessonId)
        syncCustomContentCache()
    }

    suspend fun deleteImportedQuestion(questionId: String) {
        dao.deleteImportedQuestionById(questionId)
        syncCustomContentCache()
    }

    suspend fun saveCustomLesson(entity: ImportedLessonEntity) {
        dao.upsertImportedLessons(listOf(entity))
        syncCustomContentCache()
    }

    suspend fun saveCustomQuestion(entity: ImportedQuestionEntity) {
        dao.upsertImportedQuestions(listOf(entity))
        syncCustomContentCache()
    }

    fun hasOfflineArchive(link: LinkedAppEntity): Boolean {
        val fileName = link.archiveFileName ?: return false
        return offlineStorage?.archiveExists(fileName) ?: true
    }

    fun isGurongPinoyLink(link: LinkedAppEntity): Boolean {
        return link.url.contains(GURONG_PINOY_HOST, ignoreCase = true) ||
            link.title.equals(GURONG_PINOY_TITLE, ignoreCase = true)
    }

    suspend fun ensureGurongPinoyLinkedApp(): LinkedAppEntity {
        val existing = dao.getAllLinkedAppsOnce().firstOrNull { isGurongPinoyLink(it) }
        if (existing != null) return existing
        val all = dao.getAllLinkedAppsOnce()
        val nextOrder = (all.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val insertedId = dao.insertLinkedApp(
            LinkedAppEntity(
                title = GURONG_PINOY_TITLE,
                url = GURONG_PINOY_URL,
                openIn = LinkOpenTarget.IN_SALIGAN.name,
                sortOrder = nextOrder
            )
        )
        return dao.getLinkedAppByIdOnce(insertedId) ?: LinkedAppEntity(
            id = insertedId,
            title = GURONG_PINOY_TITLE,
            url = GURONG_PINOY_URL,
            openIn = LinkOpenTarget.IN_SALIGAN.name,
            sortOrder = nextOrder
        )
    }

    suspend fun addLinkedApp(
        title: String,
        url: String,
        openIn: LinkOpenTarget
    ): Result<Long> {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a title for the link."))
        }
        val validated = when (val result = LinkUrlValidator.validate(url)) {
            is UrlValidationResult.Valid -> result.normalizedUrl
            is UrlValidationResult.Invalid -> return Result.failure(IllegalArgumentException(result.message))
        }
        val existing = dao.getAllLinkedAppsOnce()
        val nextOrder = (existing.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val id = dao.insertLinkedApp(
            LinkedAppEntity(
                title = cleanTitle,
                url = validated,
                openIn = openIn.name,
                sortOrder = nextOrder
            )
        )
        return Result.success(id)
    }

    suspend fun updateLinkedApp(
        linkId: Long,
        title: String,
        url: String,
        openIn: LinkOpenTarget
    ): Result<Unit> {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a title for the link."))
        }
        val validated = when (val result = LinkUrlValidator.validate(url)) {
            is UrlValidationResult.Valid -> result.normalizedUrl
            is UrlValidationResult.Invalid -> return Result.failure(IllegalArgumentException(result.message))
        }
        val existing = dao.getLinkedAppByIdOnce(linkId)
            ?: return Result.failure(IllegalArgumentException("Link not found."))
        val urlChanged = existing.url != validated
        if (urlChanged && existing.archiveFileName != null) {
            offlineStorage?.deleteArchiveFile(existing.archiveFileName)
        }
        dao.updateLinkedApp(
            existing.copy(
                title = cleanTitle,
                url = validated,
                openIn = openIn.name,
                archiveFileName = if (urlChanged) null else existing.archiveFileName,
                archiveSavedAt = if (urlChanged) null else existing.archiveSavedAt
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteLinkedApp(linkId: Long) {
        val existing = dao.getLinkedAppByIdOnce(linkId) ?: return
        offlineStorage?.deleteArchiveFile(existing.archiveFileName)
        dao.deleteLinkedAppById(linkId)
    }

    suspend fun moveLinkedApp(linkId: Long, moveUp: Boolean) {
        val current = dao.getAllLinkedAppsOnce().toMutableList()
        val index = current.indexOfFirst { it.id == linkId }
        if (index < 0) return
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in current.indices) return

        val item = current.removeAt(index)
        current.add(targetIndex, item)
        val reindexed = current.mapIndexed { idx, entity -> entity.copy(sortOrder = idx) }
        dao.updateLinkedApps(reindexed)
    }

    suspend fun markLinkedAppArchiveSaved(linkId: Long, fileName: String, savedAt: Long) {
        val existing = dao.getLinkedAppByIdOnce(linkId) ?: return
        dao.updateLinkedApp(
            existing.copy(
                archiveFileName = fileName,
                archiveSavedAt = savedAt
            )
        )
    }

    suspend fun addSavedPdf(
        linkedAppId: Long?,
        title: String,
        sourceUrl: String,
        fileName: String,
        pageCount: Int,
        savedAt: Long = System.currentTimeMillis()
    ): Long {
        return dao.insertSavedPdf(
            SavedPdfEntity(
                linkedAppId = linkedAppId,
                title = title.trim().ifBlank { "Saved Web Page" },
                sourceUrl = sourceUrl,
                fileName = fileName,
                pageCount = pageCount.coerceAtLeast(1),
                savedAt = savedAt
            )
        )
    }

    suspend fun deleteSavedPdf(pdfId: Long) {
        val existing = dao.getSavedPdfByIdOnce(pdfId) ?: return
        offlineStorage?.deletePdfFile(existing.fileName)
        dao.deleteSavedPdfById(pdfId)
    }

    suspend fun getSettingsOnce(): AppSettingsEntity =
        dao.getSettingsOnce() ?: AppSettingsEntity().also { dao.upsertSettings(it) }

    suspend fun recordAppOpened() {
        val current = getSettingsOnce()
        dao.upsertSettings(
            current.copy(
                lastOpenedAt = System.currentTimeMillis(),
                lastNotifiedAt = 0L
            )
        )
    }

    suspend fun recordLastLesson(topic: SyllabusTopic) {
        val current = getSettingsOnce()
        val domain = SaliganContentCatalog.findDomain(topic.domainId)
        dao.upsertSettings(
            current.copy(
                lastActivityType = "LESSON",
                lastActivityId = topic.id,
                lastActivityTitle = "${topic.code} ${topic.title}",
                lastActivitySubtitle = domain?.shortTitle ?: "Study Notes",
                lastAttemptId = 0L
            )
        )
    }

    suspend fun recordLastPractice(title: String, subtitle: String, attemptId: Long) {
        val current = getSettingsOnce()
        dao.upsertSettings(
            current.copy(
                lastActivityType = "PRACTICE",
                lastActivityId = attemptId.toString(),
                lastActivityTitle = title,
                lastActivitySubtitle = subtitle,
                lastAttemptId = attemptId
            )
        )
    }

    suspend fun updateThemePreference(preference: ThemePreference) {
        val current = getSettingsOnce()
        dao.upsertSettings(current.copy(themePreference = preference.name))
    }

    suspend fun updateTextSizePreference(preference: TextSizePreference) {
        val current = getSettingsOnce()
        dao.upsertSettings(current.copy(textSizePreference = preference.name))
    }

    suspend fun toggleSettingsSection(sectionKey: String) {
        val current = getSettingsOnce()
        val currentSet = current.expandedSettingsSections
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableSet()

        if (sectionKey in currentSet) currentSet.remove(sectionKey) else currentSet.add(sectionKey)
        dao.upsertSettings(current.copy(expandedSettingsSections = currentSet.joinToString(",")))
    }

    suspend fun updateReminderSettings(
        enabled: Boolean? = null,
        awayDays: Int? = null,
        hour: Int? = null,
        minute: Int? = null,
        frequency: ReminderFrequency? = null
    ) {
        val current = getSettingsOnce()
        dao.upsertSettings(
            current.copy(
                reminderEnabled = enabled ?: current.reminderEnabled,
                reminderAwayDays = awayDays ?: current.reminderAwayDays,
                reminderHour = hour ?: current.reminderHour,
                reminderMinute = minute ?: current.reminderMinute,
                reminderFrequency = frequency?.name ?: current.reminderFrequency
            )
        )
    }

    suspend fun markNotificationSent(timestamp: Long) {
        val current = getSettingsOnce()
        dao.upsertSettings(current.copy(lastNotifiedAt = timestamp))
    }

    fun selectedAreaIdsForMode(settings: AppSettingsEntity, mode: AssessmentMode): Set<String> {
        val raw = when (mode) {
            AssessmentMode.PRACTICE_DRILL -> settings.practiceSelectedAreas
            AssessmentMode.TOPIC_QUIZ -> settings.quizSelectedAreas
            AssessmentMode.MOCK_EXAM -> settings.mockSelectedAreas
        }
        val validIds = SaliganContentCatalog.tosSubjectAreas.map { it.id }.toSet()
        if (raw == "__DEFAULT__") {
            return when (mode) {
                AssessmentMode.MOCK_EXAM -> validIds
                AssessmentMode.PRACTICE_DRILL,
                AssessmentMode.TOPIC_QUIZ -> emptySet()
            }
        }
        if (raw.isBlank()) return emptySet()
        return raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { token -> if (token in validIds) token else SaliganContentCatalog.resolveDomainId(token, token) }
            .filter { it in validIds }
            .toSet()
    }

    suspend fun saveModeSelection(mode: AssessmentMode, selectedAreaIds: Set<String>) {
        val current = getSettingsOnce()
        val validIds = SaliganContentCatalog.tosSubjectAreas.map { it.id }.toSet()
        val serialized = selectedAreaIds
            .map { token -> if (token in validIds) token else SaliganContentCatalog.resolveDomainId(token, token) }
            .filter { it in validIds }
            .distinct()
            .sorted()
            .joinToString(",")
        val updated = when (mode) {
            AssessmentMode.PRACTICE_DRILL -> current.copy(practiceSelectedAreas = serialized)
            AssessmentMode.TOPIC_QUIZ -> current.copy(quizSelectedAreas = serialized)
            AssessmentMode.MOCK_EXAM -> current.copy(mockSelectedAreas = serialized)
        }
        dao.upsertSettings(updated)
    }

    fun computeComponentAnalytics(
        component: BleptComponent,
        topicProgress: Map<String, TopicProgressEntity>,
        questionStats: Map<String, QuestionStatEntity>
    ): ComponentAnalytics {
        val compDomains = SaliganContentCatalog.domainsForComponent(component)
        val compTopics = compDomains.flatMap { it.topics }
            .filter { !it.isSupplementary && !it.isComingSoon }
        val compDomainIds = compDomains.map { it.id }.toSet()
        val compQuestions = allQuestions.filter { q ->
            SaliganContentCatalog.resolveDomainId(q.domainId, q.topicId) in compDomainIds &&
                !SaliganContentCatalog.isSupplementaryTopic(q.topicId)
        }

        val topicsReviewed = compTopics.count { topicProgress[it.id]?.isReviewed == true }
        val questionsMastered = compQuestions.count { questionStats[it.id]?.lastAnsweredCorrect == true }

        val reviewedRatio = if (compTopics.isEmpty()) 0.0 else topicsReviewed.toDouble() / compTopics.size
        val masteredRatio = if (compQuestions.isEmpty()) 0.0 else questionsMastered.toDouble() / compQuestions.size
        val progressPercent = ((reviewedRatio * 0.45 + masteredRatio * 0.55) * 100).toInt().coerceIn(0, 100)
        val gwaContribution = (progressPercent * component.examSharePercent) / 100.0

        return ComponentAnalytics(
            component = component,
            progressPercent = progressPercent,
            topicsReviewed = topicsReviewed,
            totalTopics = compTopics.size,
            questionsMastered = questionsMastered,
            totalQuestions = compQuestions.size,
            gwaContribution = gwaContribution
        )
    }

    fun computeComponentProgress(
        component: BleptComponent,
        topicProgress: Map<String, TopicProgressEntity>,
        questionStats: Map<String, QuestionStatEntity>
    ): Int = computeComponentAnalytics(component, topicProgress, questionStats).progressPercent

    fun computeWeakAreas(
        topicProgress: Map<String, TopicProgressEntity>,
        questionStats: Map<String, QuestionStatEntity>,
        limit: Int = 3
    ): List<WeakAreaItem> {
        return allBleptDomains
            .mapNotNull { domain ->
                val domainTopics = domain.topics.filter { !it.isSupplementary && !it.isComingSoon }
                val domainQuestions = allQuestions.filter {
                    SaliganContentCatalog.resolveDomainId(it.domainId, it.topicId) == domain.id &&
                        !SaliganContentCatalog.isSupplementaryTopic(it.topicId)
                }
                if (domainTopics.isEmpty() && domainQuestions.isEmpty()) {
                    return@mapNotNull null
                }

                val reviewedCount = domainTopics.count { topicProgress[it.id]?.isReviewed == true }
                val masteredCount = domainQuestions.count { questionStats[it.id]?.lastAnsweredCorrect == true }

                val topicScore = if (domainTopics.isEmpty()) 0.0 else reviewedCount.toDouble() / domainTopics.size
                val questionScore = if (domainQuestions.isEmpty()) 0.0 else masteredCount.toDouble() / domainQuestions.size
                val masteryPercent = when {
                    domainTopics.isNotEmpty() && domainQuestions.isNotEmpty() ->
                        ((topicScore * 0.45 + questionScore * 0.55) * 100).toInt()
                    domainTopics.isNotEmpty() -> (topicScore * 100).toInt()
                    else -> (questionScore * 100).toInt()
                }.coerceIn(0, 100)

                val overallShare = ((domain.component.examSharePercent * domain.tosWeightPercent) / 100.0)
                    .roundToInt()
                    .coerceAtLeast(1)
                val deficit = (100 - masteryPercent).coerceAtLeast(0)
                val weightedImpact = deficit * overallShare

                WeakAreaItem(
                    domain = domain,
                    masteryPercent = masteryPercent,
                    examSharePercent = overallShare,
                    weightedImpact = weightedImpact
                )
            }
            .filter { it.masteryPercent < 75 }
            .sortedWith(
                compareByDescending<WeakAreaItem> { it.weightedImpact }
                    .thenBy { it.masteryPercent }
            )
            .take(limit)
    }

    suspend fun computeTopWeakAreaOnce(): WeakAreaItem? {
        val topics = dao.getAllTopicProgressOnce().associateBy { it.topicId }
        val stats = dao.getAllQuestionStatsOnce().associateBy { it.questionId }
        return computeWeakAreas(topics, stats, limit = 1).firstOrNull()
            ?: allBleptDomains
                .filter { it.topics.any { t -> !t.isComingSoon && !t.isSupplementary } }
                .maxByOrNull { (it.component.examSharePercent * it.tosWeightPercent) }
                ?.let { d ->
                    val share = ((d.component.examSharePercent * d.tosWeightPercent) / 100.0).roundToInt().coerceAtLeast(1)
                    WeakAreaItem(d, 0, share, share * 100)
                }
    }

    suspend fun toggleTopicReviewed(topicId: String) {
        val current = dao.getTopicProgressOnce(topicId) ?: TopicProgressEntity(topicId = topicId)
        val nextReviewed = !current.isReviewed
        dao.upsertTopicProgress(
            current.copy(
                isReviewed = nextReviewed,
                lastReviewedAt = if (nextReviewed) System.currentTimeMillis() else current.lastReviewedAt
            )
        )
        if (nextReviewed) {
            streakPetStore?.recordLessonStudied()
        }
    }

    suspend fun markTopicVisited(topicId: String) {
        val current = dao.getTopicProgressOnce(topicId) ?: TopicProgressEntity(topicId = topicId)
        dao.upsertTopicProgress(current.copy(lastReviewedAt = System.currentTimeMillis()))
        SaliganContentCatalog.findTopic(topicId)?.let { recordLastLesson(it) }
        streakPetStore?.recordLessonStudied()
    }

    suspend fun toggleTopicBookmark(topicId: String) {
        val current = dao.getTopicProgressOnce(topicId) ?: TopicProgressEntity(topicId = topicId)
        dao.upsertTopicProgress(current.copy(isBookmarked = !current.isBookmarked))
    }

    suspend fun savePersonalNote(topicId: String, note: String) {
        val current = dao.getTopicProgressOnce(topicId) ?: TopicProgressEntity(topicId = topicId)
        dao.upsertTopicProgress(current.copy(personalNote = note.trim()))
    }

    suspend fun saveTopicScrollPosition(topicId: String, index: Int, offset: Int) {
        val current = dao.getTopicProgressOnce(topicId) ?: TopicProgressEntity(topicId = topicId)
        dao.upsertTopicProgress(current.copy(scrollIndex = index, scrollOffset = offset))
    }

    suspend fun setTopicCheckpointPassed(topicId: String, checkpointLevel: Int, passed: Boolean) {
        val current = dao.getTopicProgressOnce(topicId) ?: TopicProgressEntity(topicId = topicId)
        val cp50 = if (checkpointLevel == 50) passed else current.checkpoint50Passed
        val cp75 = if (checkpointLevel == 75) passed else current.checkpoint75Passed
        val cp100 = if (checkpointLevel == 100) passed else current.checkpoint100Passed
        
        val shouldBeReviewed = current.isReviewed || cp100 || (cp50 && cp75)

        dao.upsertTopicProgress(
            current.copy(
                checkpoint50Passed = cp50,
                checkpoint75Passed = cp75,
                checkpoint100Passed = cp100,
                isReviewed = shouldBeReviewed,
                lastReviewedAt = if (shouldBeReviewed && !current.isReviewed) System.currentTimeMillis() else current.lastReviewedAt
            )
        )
    }

    suspend fun toggleQuestionBookmark(questionId: String, domainId: String) {
        val current = dao.getQuestionStatOnce(questionId)
            ?: QuestionStatEntity(questionId = questionId, domainId = domainId)
        dao.upsertQuestionStat(current.copy(isBookmarked = !current.isBookmarked))
    }

    suspend fun recordQuestionResult(question: Question, isCorrect: Boolean) {
        val current = dao.getQuestionStatOnce(question.id)
            ?: QuestionStatEntity(
                questionId = question.id,
                domainId = question.domainId,
                topicId = question.topicId
            )
        dao.upsertQuestionStat(
            current.copy(
                topicId = current.topicId.ifBlank { question.topicId },
                attempts = current.attempts + 1,
                correctCount = current.correctCount + if (isCorrect) 1 else 0,
                lastAnsweredCorrect = isCorrect,
                lastAttemptedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleSourceBookmark(sourceId: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.deleteSourceBookmark(sourceId)
        } else {
            dao.insertSourceBookmark(SourceBookmarkEntity(sourceId = sourceId))
        }
    }

    suspend fun logQuestionAttempt(
        question: Question,
        mode: AssessmentMode,
        selectedIndex: Int,
        timeSpentSeconds: Int,
        examAttemptId: Long? = null,
        answeredAt: Long = System.currentTimeMillis()
    ): Long {
        val entity = buildQuestionAttemptLogEntity(
            question = question,
            mode = mode,
            selectedIndex = selectedIndex,
            timeSpentSeconds = timeSpentSeconds,
            examAttemptId = examAttemptId,
            answeredAt = answeredAt
        )
        val insertedId = dao.insertQuestionAttemptLog(entity)
        streakPetStore?.recordQuestionAnswered(1)
        return insertedId
    }

    suspend fun saveMistakeReflection(
        logId: Long,
        reason: MistakeReason?,
        rememberRule: String
    ) {
        dao.updateMistakeReflection(
            logId = logId,
            mistakeReason = reason?.name.orEmpty(),
            rememberRule = rememberRule.trim()
        )
    }

    suspend fun saveMistakeReflectionForExamQuestion(
        examAttemptId: Long,
        questionId: String,
        logId: Long?,
        reason: MistakeReason?,
        rememberRule: String
    ) {
        val reasonStr = reason?.name.orEmpty()
        val cleanRule = rememberRule.trim()
        if (logId != null && logId > 0L) {
            dao.updateMistakeReflection(logId, reasonStr, cleanRule)
            return
        }
        val existing = dao.getQuestionAttemptLogForExamAndQuestionOnce(examAttemptId, questionId)
        if (existing != null) {
            dao.updateMistakeReflection(existing.id, reasonStr, cleanRule)
            return
        }
        val q = SaliganContentCatalog.findQuestion(questionId) ?: return
        val attempt = dao.getAllExamAttemptsOnce().firstOrNull { it.id == examAttemptId }?.toSummary()
        val detail = attempt?.answerDetails?.firstOrNull { it.questionId == questionId }
        val selectedIndex = detail?.selectedIndex ?: -1
        if (selectedIndex < 0) return
        val entity = buildQuestionAttemptLogEntity(
            question = q,
            mode = attempt?.mode ?: AssessmentMode.PRACTICE_DRILL,
            selectedIndex = selectedIndex,
            timeSpentSeconds = 0,
            examAttemptId = examAttemptId,
            answeredAt = attempt?.completedAt ?: System.currentTimeMillis(),
            mistakeReason = reasonStr,
            rememberRule = cleanRule
        )
        dao.insertQuestionAttemptLog(entity)
    }

    private fun buildQuestionAttemptLogEntity(
        question: Question,
        mode: AssessmentMode,
        selectedIndex: Int,
        timeSpentSeconds: Int,
        examAttemptId: Long? = null,
        answeredAt: Long = System.currentTimeMillis(),
        mistakeReason: String = "",
        rememberRule: String = ""
    ): QuestionAttemptLogEntity {
        val resolvedDomainId = SaliganContentCatalog.resolveDomainId(question.domainId, question.topicId)
        val domain = SaliganContentCatalog.findDomain(resolvedDomainId)
        val component = domain?.component ?: BleptComponent.SOCIAL_STUDIES
        val subject = domain?.shortTitle?.takeIf { it.isNotBlank() } ?: resolvedDomainId
        val selectedAnswerText = question.choices.getOrElse(selectedIndex) { "" }
        return QuestionAttemptLogEntity(
            examAttemptId = examAttemptId,
            questionId = question.id,
            topicId = question.topicId.ifBlank { resolvedDomainId },
            domainId = resolvedDomainId,
            component = component.name,
            subject = subject,
            mode = mode.name,
            selectedIndex = selectedIndex,
            selectedAnswer = selectedAnswerText,
            correctIndex = question.correctIndex,
            isCorrect = selectedIndex == question.correctIndex,
            timeSpentSeconds = timeSpentSeconds.coerceAtLeast(0),
            answeredAt = answeredAt,
            mistakeReason = mistakeReason,
            rememberRule = rememberRule
        )
    }

    suspend fun saveExamAttempt(
        mode: AssessmentMode,
        title: String,
        questions: List<Question>,
        selectedAnswers: Map<String, Int>,
        elapsedSeconds: Int,
        questionTimeSpentSeconds: Map<String, Int> = emptyMap(),
        alreadyLoggedQuestionLogIds: Map<String, Long> = emptyMap()
    ): Long {
        val now = System.currentTimeMillis()
        val answerDetails = questions.map { q ->
            val selected = selectedAnswers[q.id]
            val isCorrect = selected != null && selected == q.correctIndex
            if (q.id !in alreadyLoggedQuestionLogIds) {
                val current = dao.getQuestionStatOnce(q.id)
                    ?: QuestionStatEntity(
                        questionId = q.id,
                        domainId = q.domainId,
                        topicId = q.topicId
                    )
                dao.upsertQuestionStat(
                    current.copy(
                        topicId = current.topicId.ifBlank { q.topicId },
                        attempts = current.attempts + 1,
                        correctCount = current.correctCount + if (isCorrect) 1 else 0,
                        lastAnsweredCorrect = isCorrect,
                        lastAttemptedAt = now
                    )
                )
            }
            RecordedAnswerDetail(
                questionId = q.id,
                selectedIndex = selected,
                correctIndex = q.correctIndex,
                topicId = q.topicId
            )
        }

        val newlyAnsweredCount = questions.count { q ->
            q.id !in alreadyLoggedQuestionLogIds && selectedAnswers[q.id] != null
        }
        if (newlyAnsweredCount > 0) {
            streakPetStore?.recordQuestionAnswered(newlyAnsweredCount)
        }

        val correctCount = answerDetails.count { it.isCorrect }
        val total = questions.size
        val passed = if (mode == AssessmentMode.MOCK_EXAM) {
            val weighted = computeMockWeightedSummaryFromDetails(answerDetails)
            total > 0 && !weighted.hasComponentBelow50 && !weighted.isBelowPassing
        } else {
            total > 0 && (correctCount * 100.0 / total) >= 75.0
        }

        val breakdowns = questions
            .groupBy { SaliganContentCatalog.resolveDomainId(it.domainId, it.topicId) }
            .map { (domainId, domainQs) ->
                val domainCorrect = domainQs.count { q -> selectedAnswers[q.id] == q.correctIndex }
                DomainScoreBreakdown(domainId = domainId, correct = domainCorrect, total = domainQs.size)
            }

        val distinctTopicIds = questions
            .map { it.topicId.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        val primaryTopicId = distinctTopicIds.firstOrNull().orEmpty()
        val topicIdsSerialized = distinctTopicIds.joinToString(",")

        val breakdownStr = breakdowns.joinToString("|") { "${it.domainId}:${it.correct}:${it.total}" }
        val answersStr = answerDetails.joinToString("|") {
            val safeTopic = it.topicId.replace(":", "_").replace("|", "_")
            "${it.questionId}:${it.selectedIndex ?: -1}:${it.correctIndex}:$safeTopic"
        }

        val attemptId = dao.insertExamAttempt(
            ExamAttemptEntity(
                mode = mode.name,
                title = title,
                totalQuestions = total,
                correctCount = correctCount,
                elapsedSeconds = elapsedSeconds,
                passed = passed,
                domainBreakdownSerialized = breakdownStr,
                answerDetailsSerialized = answersStr,
                completedAt = now,
                topicId = primaryTopicId,
                topicIdsSerialized = topicIdsSerialized
            )
        )

        val existingLogIds = alreadyLoggedQuestionLogIds.values.filter { it > 0L }
        if (existingLogIds.isNotEmpty()) {
            dao.attachExamAttemptIdToLogs(existingLogIds, attemptId)
        }

        val answeredToLog = questions.filter { q ->
            q.id !in alreadyLoggedQuestionLogIds && selectedAnswers[q.id] != null
        }
        if (answeredToLog.isNotEmpty()) {
            val defaultTimePerItem = if (elapsedSeconds > 0) {
                (elapsedSeconds / answeredToLog.size).coerceAtLeast(1)
            } else {
                0
            }
            val newLogs = answeredToLog.mapNotNull { q ->
                val selected = selectedAnswers[q.id] ?: return@mapNotNull null
                val timeSpent = questionTimeSpentSeconds[q.id] ?: defaultTimePerItem
                buildQuestionAttemptLogEntity(
                    question = q,
                    mode = mode,
                    selectedIndex = selected,
                    timeSpentSeconds = timeSpent,
                    examAttemptId = attemptId,
                    answeredAt = now
                )
            }
            if (newLogs.isNotEmpty()) {
                dao.insertQuestionAttemptLogs(newLogs)
            }
        }

        val pct = if (total == 0) 0 else (correctCount * 100) / total
        recordLastPractice(
            title = title,
            subtitle = "${mode.title} • $correctCount/$total ($pct%)",
            attemptId = attemptId
        )

        return attemptId
    }

    suspend fun exportAllDataJson(): String {
        val topics = dao.getAllTopicProgressOnce()
        val stats = dao.getAllQuestionStatsOnce()
        val sources = dao.getAllSourceBookmarksOnce()
        val attempts = dao.getAllExamAttemptsOnce()
        val settings = getSettingsOnce()
        val linkedApps = dao.getAllLinkedAppsOnce()
        val savedPdfs = dao.getAllSavedPdfsOnce()
        val importedSources = dao.getAllImportedSourcesOnce()
        val importedLessons = dao.getAllImportedLessonsOnce()
        val importedQuestions = dao.getAllImportedQuestionsOnce()

        val root = JSONObject()
        root.put("version", 3)
        root.put("exportedAt", System.currentTimeMillis())

        val topicArray = JSONArray()
        topics.forEach { t ->
            topicArray.put(
                JSONObject().apply {
                    put("topicId", t.topicId)
                    put("isReviewed", t.isReviewed)
                    put("isBookmarked", t.isBookmarked)
                    put("personalNote", t.personalNote)
                    put("lastReviewedAt", t.lastReviewedAt)
                }
            )
        }
        root.put("topicProgress", topicArray)

        val statsArray = JSONArray()
        stats.forEach { s ->
            statsArray.put(
                JSONObject().apply {
                    put("questionId", s.questionId)
                    put("domainId", s.domainId)
                    put("topicId", s.topicId)
                    put("attempts", s.attempts)
                    put("correctCount", s.correctCount)
                    put("isBookmarked", s.isBookmarked)
                    put("lastAnsweredCorrect", s.lastAnsweredCorrect)
                    put("lastAttemptedAt", s.lastAttemptedAt)
                }
            )
        }
        root.put("questionStats", statsArray)

        val sourcesArray = JSONArray()
        sources.forEach { b ->
            sourcesArray.put(
                JSONObject().apply {
                    put("sourceId", b.sourceId)
                    put("savedAt", b.savedAt)
                }
            )
        }
        root.put("sourceBookmarks", sourcesArray)

        val attemptsArray = JSONArray()
        attempts.forEach { a ->
            attemptsArray.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("mode", a.mode)
                    put("title", a.title)
                    put("totalQuestions", a.totalQuestions)
                    put("correctCount", a.correctCount)
                    put("elapsedSeconds", a.elapsedSeconds)
                    put("passed", a.passed)
                    put("domainBreakdownSerialized", a.domainBreakdownSerialized)
                    put("answerDetailsSerialized", a.answerDetailsSerialized)
                    put("completedAt", a.completedAt)
                    put("topicId", a.topicId)
                    put("topicIdsSerialized", a.topicIdsSerialized)
                }
            )
        }
        root.put("examAttempts", attemptsArray)

        val attemptLogs = dao.getAllQuestionAttemptLogsOnce()
        val attemptLogsArray = JSONArray()
        attemptLogs.forEach { log ->
            attemptLogsArray.put(
                JSONObject().apply {
                    if (log.examAttemptId != null) put("examAttemptId", log.examAttemptId)
                    put("questionId", log.questionId)
                    put("topicId", log.topicId)
                    put("domainId", log.domainId)
                    put("component", log.component)
                    put("subject", log.subject)
                    put("mode", log.mode)
                    put("selectedIndex", log.selectedIndex)
                    put("selectedAnswer", log.selectedAnswer)
                    put("correctIndex", log.correctIndex)
                    put("isCorrect", log.isCorrect)
                    put("timeSpentSeconds", log.timeSpentSeconds)
                    put("answeredAt", log.answeredAt)
                    put("mistakeReason", log.mistakeReason)
                    put("rememberRule", log.rememberRule)
                }
            )
        }
        root.put("questionAttemptLogs", attemptLogsArray)

        val linkedAppsArray = JSONArray()
        linkedApps.forEach { link ->
            linkedAppsArray.put(
                JSONObject().apply {
                    put("id", link.id)
                    put("title", link.title)
                    put("url", link.url)
                    put("openIn", link.openIn)
                    put("sortOrder", link.sortOrder)
                    put("archiveFileName", link.archiveFileName)
                    put("archiveSavedAt", link.archiveSavedAt)
                    put("createdAt", link.createdAt)
                    val archiveBase64 = offlineStorage?.readArchiveBase64(link.archiveFileName)
                    if (archiveBase64 != null) {
                        put("archiveBase64", archiveBase64)
                    }
                }
            )
        }
        root.put("linkedApps", linkedAppsArray)

        val savedPdfsArray = JSONArray()
        savedPdfs.forEach { pdf ->
            savedPdfsArray.put(
                JSONObject().apply {
                    put("linkedAppId", pdf.linkedAppId)
                    put("title", pdf.title)
                    put("sourceUrl", pdf.sourceUrl)
                    put("fileName", pdf.fileName)
                    put("pageCount", pdf.pageCount)
                    put("savedAt", pdf.savedAt)
                    val pdfBase64 = offlineStorage?.readPdfBase64(pdf.fileName)
                    if (pdfBase64 != null) {
                        put("pdfBase64", pdfBase64)
                    }
                }
            )
        }
        root.put("savedPdfs", savedPdfsArray)

        val importedSourcesArray = JSONArray()
        importedSources.forEach { src ->
            importedSourcesArray.put(
                JSONObject().apply {
                    put("title", src.title)
                    put("fileName", src.fileName)
                    put("sourceType", src.sourceType)
                    put("mimeType", src.mimeType)
                    put("fileSizeBytes", src.fileSizeBytes)
                    put("extractedText", src.extractedText)
                    put("pageCount", src.pageCount)
                    put("importedAt", src.importedAt)
                    sourceFolderStore?.getFolder(src.fileName)?.let { folder ->
                        put("folder", folder.name)
                    }
                    val fileBase64 = offlineStorage?.readImportedBase64(src.fileName)
                    if (fileBase64 != null) {
                        put("fileBase64", fileBase64)
                    }
                }
            )
        }
        root.put("importedSources", importedSourcesArray)

        val importedLessonsArray = JSONArray()
        importedLessons.forEach { lesson ->
            importedLessonsArray.put(CustomContentCodec.toBackupLessonJsonObject(lesson))
        }
        root.put("importedLessons", importedLessonsArray)

        val importedQuestionsArray = JSONArray()
        importedQuestions.forEach { q ->
            importedQuestionsArray.put(CustomContentCodec.toBackupJsonObject(q))
        }
        root.put("importedQuestions", importedQuestionsArray)

        root.put(
            "settings",
            JSONObject().apply {
                put("themePreference", settings.themePreference)
                put("textSizePreference", settings.textSizePreference)
                put("expandedSettingsSections", settings.expandedSettingsSections)
                put("reminderEnabled", settings.reminderEnabled)
                put("reminderAwayDays", settings.reminderAwayDays)
                put("reminderHour", settings.reminderHour)
                put("reminderMinute", settings.reminderMinute)
                put("reminderFrequency", settings.reminderFrequency)
                put("practiceSelectedAreas", settings.practiceSelectedAreas)
                put("quizSelectedAreas", settings.quizSelectedAreas)
                put("mockSelectedAreas", settings.mockSelectedAreas)
            }
        )

        return root.toString(2)
    }

    suspend fun importAllDataJson(jsonString: String): Int {
        val root = JSONObject(jsonString)
        var importedRecords = 0

        root.optJSONArray("topicProgress")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dao.upsertTopicProgress(
                    TopicProgressEntity(
                        topicId = o.getString("topicId"),
                        isReviewed = o.optBoolean("isReviewed", false),
                        isBookmarked = o.optBoolean("isBookmarked", false),
                        personalNote = o.optString("personalNote", ""),
                        lastReviewedAt = o.optLong("lastReviewedAt", 0L)
                    )
                )
                importedRecords++
            }
        }

        root.optJSONArray("questionStats")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val qId = o.getString("questionId")
                val lastCorrect = if (o.isNull("lastAnsweredCorrect")) null else o.optBoolean("lastAnsweredCorrect")
                val restoredTopicId = o.optString("topicId", "")
                    .ifBlank { SaliganContentCatalog.findQuestion(qId)?.topicId.orEmpty() }
                dao.upsertQuestionStat(
                    QuestionStatEntity(
                        questionId = qId,
                        domainId = o.optString("domainId", ""),
                        attempts = o.optInt("attempts", 0),
                        correctCount = o.optInt("correctCount", 0),
                        isBookmarked = o.optBoolean("isBookmarked", false),
                        lastAnsweredCorrect = lastCorrect,
                        lastAttemptedAt = o.optLong("lastAttemptedAt", 0L),
                        topicId = restoredTopicId
                    )
                )
                importedRecords++
            }
        }

        root.optJSONArray("sourceBookmarks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dao.insertSourceBookmark(
                    SourceBookmarkEntity(
                        sourceId = o.getString("sourceId"),
                        savedAt = o.optLong("savedAt", System.currentTimeMillis())
                    )
                )
                importedRecords++
            }
        }

        val importedAttemptIdMap = mutableMapOf<Long, Long>()
        root.optJSONArray("examAttempts")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val oldAttemptId = o.optLong("id", -1L)
                val newAttemptId = dao.insertExamAttempt(
                    ExamAttemptEntity(
                        mode = o.optString("mode", AssessmentMode.PRACTICE_DRILL.name),
                        title = o.optString("title", "Imported Attempt"),
                        totalQuestions = o.optInt("totalQuestions", 0),
                        correctCount = o.optInt("correctCount", 0),
                        elapsedSeconds = o.optInt("elapsedSeconds", 0),
                        passed = o.optBoolean("passed", false),
                        domainBreakdownSerialized = o.optString("domainBreakdownSerialized", ""),
                        answerDetailsSerialized = o.optString("answerDetailsSerialized", ""),
                        completedAt = o.optLong("completedAt", System.currentTimeMillis()),
                        topicId = o.optString("topicId", ""),
                        topicIdsSerialized = o.optString("topicIdsSerialized", "")
                    )
                )
                if (oldAttemptId > 0L) {
                    importedAttemptIdMap[oldAttemptId] = newAttemptId
                }
                importedRecords++
            }
        }

        val restoredAttemptLogs = mutableListOf<QuestionAttemptLogEntity>()
        root.optJSONArray("questionAttemptLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val qId = o.optString("questionId", "").trim()
                if (qId.isEmpty()) continue
                val oldAttemptId = if (o.isNull("examAttemptId")) null else o.optLong("examAttemptId", -1L).takeIf { it > 0L }
                val mappedAttemptId = oldAttemptId?.let { importedAttemptIdMap[it] }
                restoredAttemptLogs += QuestionAttemptLogEntity(
                    examAttemptId = mappedAttemptId,
                    questionId = qId,
                    topicId = o.optString("topicId", ""),
                    domainId = o.optString("domainId", ""),
                    component = o.optString("component", BleptComponent.SOCIAL_STUDIES.name),
                    subject = o.optString("subject", ""),
                    mode = o.optString("mode", AssessmentMode.PRACTICE_DRILL.name),
                    selectedIndex = o.optInt("selectedIndex", 0),
                    selectedAnswer = o.optString("selectedAnswer", ""),
                    correctIndex = o.optInt("correctIndex", 0),
                    isCorrect = o.optBoolean("isCorrect", false),
                    timeSpentSeconds = o.optInt("timeSpentSeconds", 0),
                    answeredAt = o.optLong("answeredAt", System.currentTimeMillis()),
                    mistakeReason = o.optString("mistakeReason", ""),
                    rememberRule = o.optString("rememberRule", "")
                )
                importedRecords++
            }
        }
        if (restoredAttemptLogs.isNotEmpty()) {
            dao.insertQuestionAttemptLogs(restoredAttemptLogs)
        }

        val importedLinkIdMap = mutableMapOf<Long, Long>()
        val existingMaxOrder = dao.getAllLinkedAppsOnce().maxOfOrNull { it.sortOrder } ?: -1
        var nextOrder = existingMaxOrder + 1

        root.optJSONArray("linkedApps")?.let { arr ->
            val batchTimestamp = System.currentTimeMillis()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val url = o.optString("url", "")
                if (!LinkUrlValidator.isSafeWebUrl(url)) continue

                val title = o.optString("title", "").trim().ifEmpty { url }
                val openIn = LinkOpenTarget.fromRaw(o.optString("openIn")).name
                val oldId = o.optLong("id", -1L)
                val archiveBase64 = if (o.isNull("archiveBase64")) null else o.optString("archiveBase64", "")
                var restoredFileName: String? = null
                var restoredSavedAt: Long? = null

                if (!archiveBase64.isNullOrBlank()) {
                    val candidateFile = "imported_link_${batchTimestamp}_$i.mht"
                    val written = offlineStorage?.writeArchiveBase64(candidateFile, archiveBase64) ?: true
                    if (written) {
                        restoredFileName = candidateFile
                        restoredSavedAt = if (o.isNull("archiveSavedAt")) batchTimestamp else o.optLong("archiveSavedAt", batchTimestamp)
                    }
                }

                val newId = dao.insertLinkedApp(
                    LinkedAppEntity(
                        title = title,
                        url = url,
                        openIn = openIn,
                        sortOrder = nextOrder++,
                        archiveFileName = restoredFileName,
                        archiveSavedAt = restoredSavedAt,
                        createdAt = o.optLong("createdAt", batchTimestamp)
                    )
                )
                if (oldId > 0L) {
                    importedLinkIdMap[oldId] = newId
                }
                importedRecords++
            }
        }

        root.optJSONArray("savedPdfs")?.let { arr ->
            val batchTimestamp = System.currentTimeMillis()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val pdfBase64 = if (o.isNull("pdfBase64")) null else o.optString("pdfBase64", "")
                val sourceUrl = o.optString("sourceUrl", "")
                if (sourceUrl.isNotEmpty() && !LinkUrlValidator.isSafeWebUrl(sourceUrl)) continue

                val safeFileName = "imported_pdf_${batchTimestamp}_$i.pdf"
                val written = if (!pdfBase64.isNullOrBlank()) {
                    offlineStorage?.writePdfBase64(safeFileName, pdfBase64) ?: true
                } else {
                    offlineStorage == null
                }
                if (written) {
                    val oldLinkedId = if (o.isNull("linkedAppId")) null else o.optLong("linkedAppId", -1L)
                    val mappedLinkedId = oldLinkedId?.let { importedLinkIdMap[it] }
                    dao.insertSavedPdf(
                        SavedPdfEntity(
                            linkedAppId = mappedLinkedId,
                            title = o.optString("title", "Imported PDF"),
                            sourceUrl = sourceUrl,
                            fileName = safeFileName,
                            pageCount = o.optInt("pageCount", 1).coerceAtLeast(1),
                            savedAt = o.optLong("savedAt", batchTimestamp)
                        )
                    )
                    importedRecords++
                }
            }
        }

        root.optJSONArray("importedSources")?.let { arr ->
            val batchTimestamp = System.currentTimeMillis()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val sourceTypeStr = ImportedSourceType.fromRaw(o.optString("sourceType")).name
                val ext = when (sourceTypeStr) {
                    ImportedSourceType.PDF.name -> "pdf"
                    ImportedSourceType.DOCX.name -> "docx"
                    ImportedSourceType.TEXT.name -> "txt"
                    else -> o.optString("fileName", "bin").substringAfterLast('.', "png")
                }
                val restoredFileName = "restored_${batchTimestamp}_${i}.$ext"
                val fileBase64 = if (o.isNull("fileBase64")) null else o.optString("fileBase64", "")
                val written = if (!fileBase64.isNullOrBlank()) {
                    offlineStorage?.writeImportedBase64(restoredFileName, fileBase64) ?: true
                } else {
                    offlineStorage == null || sourceTypeStr == ImportedSourceType.TEXT.name
                }
                if (written) {
                    dao.insertImportedSource(
                        ImportedSourceEntity(
                            title = o.optString("title", "Imported Source"),
                            fileName = restoredFileName,
                            sourceType = sourceTypeStr,
                            mimeType = o.optString("mimeType", "application/octet-stream"),
                            fileSizeBytes = o.optLong("fileSizeBytes", 0L),
                            extractedText = o.optString("extractedText", ""),
                            pageCount = o.optInt("pageCount", 1).coerceAtLeast(1),
                            importedAt = o.optLong("importedAt", batchTimestamp)
                        )
                    )
                    val restoredFolder = o.optString("folder", "")
                        .takeIf { it.isNotBlank() }
                        ?.let { raw -> runCatching { BleptComponent.valueOf(raw) }.getOrNull() }
                    if (restoredFolder != null) {
                        sourceFolderStore?.setFolder(restoredFileName, restoredFolder)
                    }
                    importedRecords++
                }
            }
        }

        val restoredLessons = mutableListOf<ImportedLessonEntity>()
        root.optJSONArray("importedLessons")?.let { arr ->
            val batchTimestamp = System.currentTimeMillis()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val restored = CustomContentCodec.fromBackupLessonJsonObject(o, batchTimestamp)
                if (restored != null) {
                    restoredLessons.add(restored)
                    importedRecords++
                }
            }
        }
        if (restoredLessons.isNotEmpty()) {
            dao.upsertImportedLessons(restoredLessons)
        }

        val restoredQuestions = mutableListOf<ImportedQuestionEntity>()
        root.optJSONArray("importedQuestions")?.let { arr ->
            val batchTimestamp = System.currentTimeMillis()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val restored = CustomContentCodec.fromBackupJsonObject(o, batchTimestamp)
                if (restored != null) {
                    restoredQuestions.add(restored)
                    importedRecords++
                }
            }
        }
        if (restoredQuestions.isNotEmpty()) {
            dao.upsertImportedQuestions(restoredQuestions)
        }
        syncCustomContentCache()

        root.optJSONObject("settings")?.let { s ->
            val current = getSettingsOnce()
            dao.upsertSettings(
                current.copy(
                    themePreference = s.optString("themePreference", current.themePreference),
                    textSizePreference = s.optString("textSizePreference", current.textSizePreference),
                    expandedSettingsSections = s.optString("expandedSettingsSections", current.expandedSettingsSections),
                    reminderEnabled = s.optBoolean("reminderEnabled", current.reminderEnabled),
                    reminderAwayDays = s.optInt("reminderAwayDays", current.reminderAwayDays),
                    reminderHour = s.optInt("reminderHour", current.reminderHour),
                    reminderMinute = s.optInt("reminderMinute", current.reminderMinute),
                    reminderFrequency = s.optString("reminderFrequency", current.reminderFrequency),
                    practiceSelectedAreas = s.optString("practiceSelectedAreas", current.practiceSelectedAreas),
                    quizSelectedAreas = s.optString("quizSelectedAreas", current.quizSelectedAreas),
                    mockSelectedAreas = s.optString("mockSelectedAreas", current.mockSelectedAreas)
                )
            )
        }

        return importedRecords
    }

    fun computeMockWeightedSummary(attempt: ExamAttemptSummary): MockWeightedSummary {
        if (attempt.answerDetails.isNotEmpty()) {
            return computeMockWeightedSummaryFromDetails(attempt.answerDetails)
        }
        val byComp = linkedMapOf<BleptComponent, Pair<Int, Int>>()
        BleptComponent.entries.forEach { byComp[it] = 0 to 0 }
        attempt.domainBreakdowns.forEach { bd ->
            val resolvedId = SaliganContentCatalog.resolveDomainId(bd.domainId)
            val comp = SaliganContentCatalog.findDomain(resolvedId)?.component ?: BleptComponent.SOCIAL_STUDIES
            val prev = byComp.getValue(comp)
            byComp[comp] = (prev.first + bd.correct) to (prev.second + bd.total)
        }
        return buildWeightedSummaryFromComponentMap(byComp)
    }

    fun computeMockWeightedSummaryFromDetails(details: List<RecordedAnswerDetail>): MockWeightedSummary {
        val byComp = linkedMapOf<BleptComponent, Pair<Int, Int>>()
        BleptComponent.entries.forEach { byComp[it] = 0 to 0 }
        details.forEach { d ->
            val q = SaliganContentCatalog.findQuestion(d.questionId)
            val comp = if (q != null) {
                val resolvedId = SaliganContentCatalog.resolveDomainId(q.domainId, q.topicId)
                SaliganContentCatalog.findDomain(resolvedId)?.component ?: BleptComponent.SOCIAL_STUDIES
            } else {
                BleptComponent.SOCIAL_STUDIES
            }
            val prev = byComp.getValue(comp)
            byComp[comp] = (prev.first + if (d.isCorrect) 1 else 0) to (prev.second + 1)
        }
        return buildWeightedSummaryFromComponentMap(byComp)
    }

    private fun buildWeightedSummaryFromComponentMap(
        byComp: Map<BleptComponent, Pair<Int, Int>>
    ): MockWeightedSummary {
        val ratings = BleptComponent.entries.map { comp ->
            val (correct, total) = byComp[comp] ?: (0 to 0)
            val acc = if (total == 0) 0 else (correct * 100) / total
            ComponentMockRating(
                component = comp,
                correct = correct,
                total = total,
                accuracyPercent = acc,
                isBelowFloor = total > 0 && acc < 50
            )
        }
        val activeRatings = ratings.filter { it.total > 0 }
        val activeWeightSum = activeRatings.sumOf { it.component.examSharePercent }.coerceAtLeast(1)
        val weightedAvg = if (activeRatings.isEmpty()) {
            0
        } else {
            val weightedSum = activeRatings.sumOf { rating ->
                (rating.correct * 100.0 / rating.total) * rating.component.examSharePercent
            }
            (weightedSum / activeWeightSum).roundToInt().coerceIn(0, 100)
        }
        val hasBelow50 = ratings.any { it.isBelowFloor }
        return MockWeightedSummary(
            componentRatings = ratings,
            weightedAveragePercent = weightedAvg,
            hasComponentBelow50 = hasBelow50,
            isBelowPassing = weightedAvg < 75
        )
    }

    private fun ExamAttemptEntity.toSummary(): ExamAttemptSummary {
        val parsedMode = runCatching { AssessmentMode.valueOf(mode) }
            .getOrDefault(AssessmentMode.PRACTICE_DRILL)

        val mergedBreakdowns = linkedMapOf<String, Pair<Int, Int>>()
        if (domainBreakdownSerialized.isNotBlank()) {
            domainBreakdownSerialized.split("|").forEach { chunk ->
                val parts = chunk.split(":")
                if (parts.size == 3) {
                    val resolvedDomainId = SaliganContentCatalog.resolveDomainId(parts[0])
                    val correct = parts[1].toIntOrNull() ?: 0
                    val total = parts[2].toIntOrNull() ?: 0
                    val prev = mergedBreakdowns[resolvedDomainId] ?: (0 to 0)
                    mergedBreakdowns[resolvedDomainId] = (prev.first + correct) to (prev.second + total)
                }
            }
        }
        val breakdowns = mergedBreakdowns.map { (domainId, counts) ->
            DomainScoreBreakdown(
                domainId = domainId,
                correct = counts.first,
                total = counts.second
            )
        }

        val answers = if (answerDetailsSerialized.isBlank()) {
            emptyList()
        } else {
            answerDetailsSerialized.split("|").mapNotNull { chunk ->
                val parts = chunk.split(":")
                if (parts.size >= 3) {
                    val qId = parts[0]
                    val sel = parts[1].toIntOrNull() ?: -1
                    val detailTopicId = parts.getOrNull(3).orEmpty().trim()
                        .ifBlank { SaliganContentCatalog.findQuestion(qId)?.topicId.orEmpty() }
                    RecordedAnswerDetail(
                        questionId = qId,
                        selectedIndex = if (sel >= 0) sel else null,
                        correctIndex = parts[2].toIntOrNull() ?: 0,
                        topicId = detailTopicId
                    )
                } else null
            }
        }

        val resolvedTopicIds = topicIdsSerialized
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty {
                answers.map { it.topicId }.filter { it.isNotEmpty() }.distinct()
            }
        val resolvedPrimaryTopicId = topicId.trim().ifBlank { resolvedTopicIds.firstOrNull().orEmpty() }

        return ExamAttemptSummary(
            id = id,
            mode = parsedMode,
            title = title,
            totalQuestions = totalQuestions,
            correctCount = correctCount,
            elapsedSeconds = elapsedSeconds,
            passed = passed,
            domainBreakdowns = breakdowns,
            answerDetails = answers,
            completedAt = completedAt,
            topicId = resolvedPrimaryTopicId,
            topicIds = resolvedTopicIds
        )
    }

    companion object {
        const val GURONG_PINOY_TITLE = "Gurong Pinoy"
        const val GURONG_PINOY_URL = "https://gurongpinoywebapp.kreisystem.cloud"
        const val GURONG_PINOY_HOST = "gurongpinoywebapp.kreisystem.cloud"
    }
}
