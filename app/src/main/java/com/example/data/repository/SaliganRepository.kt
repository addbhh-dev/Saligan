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
import com.example.data.local.QuestionStatEntity
import com.example.data.local.SaliganDao
import com.example.data.local.SavedPdfEntity
import com.example.data.local.SourceBookmarkEntity
import com.example.data.local.TopicProgressEntity
import com.example.domain.LinkUrlValidator
import com.example.domain.UrlValidationResult
import com.example.domain.importer.ContentImportAnalysis
import com.example.domain.importer.DocxTextExtractor
import com.example.domain.importer.ImportSkippedItem
import com.example.domain.importer.SaliganContentImporter
import com.example.domain.model.AssessmentMode
import com.example.domain.model.BleptComponent
import com.example.domain.model.CuratedSource
import com.example.domain.model.Question
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File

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
    val correctIndex: Int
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
    val completedAt: Long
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
    val skippedItems: List<ImportSkippedItem>
)

class SaliganRepository(
    private val dao: SaliganDao,
    val offlineStorage: OfflinePageStorage? = null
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
            questions.forEach { hash = 31 * hash + it.id.hashCode() + it.importedAt.toInt() }
            hash
        }

    suspend fun syncCustomContentCache() {
        val lessons = dao.getAllImportedLessonsOnce()
        val questions = dao.getAllImportedQuestionsOnce()
        SaliganContentCatalog.updateCustomContent(lessons, questions)
    }

    fun importedSourceFileFor(fileName: String): File? =
        offlineStorage?.importedFileFor(fileName)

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
            else -> return Result.failure(
                IllegalArgumentException(
                    "Unsupported file '$cleanName'. Pick a PDF, DOCX, image, or JSON file."
                )
            )
        }

        val now = System.currentTimeMillis()
        val storedExt = when (detectedType) {
            ImportedSourceType.PDF -> "pdf"
            ImportedSourceType.DOCX -> "docx"
            ImportedSourceType.IMAGE -> ext.ifBlank { "png" }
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
                val pageCount = countPdfPages(offlineStorage?.importedFileFor(storedFileName))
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
                Result.success(
                    ImportedSourceResult.StoredSource(
                        entity = entity.copy(id = insertedId),
                        message = "Imported PDF \"${entity.title}\" ($pageCount page${if (pageCount == 1) "" else "s"})."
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

            ImportedSourceType.JSON -> Result.failure(IllegalStateException("Unexpected JSON branch"))
        }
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
        dao.deleteImportedSourceById(sourceId)
    }

    suspend fun inspectContentImport(rawJson: String): ContentImportAnalysis {
        syncCustomContentCache()
        val existingTopicIds = SaliganContentCatalog.allTopics.map { it.id }.toSet()
        val existingQuestionIds = SaliganContentCatalog.allQuestions.map { it.id }.toSet()
        return SaliganContentImporter.analyzeContentJson(
            rawJson = rawJson,
            existingTopicIds = existingTopicIds,
            existingQuestionIds = existingQuestionIds
        )
    }

    suspend fun commitContentImport(
        analysis: ContentImportAnalysis,
        replaceDuplicates: Boolean
    ): ContentImportSummary {
        syncCustomContentCache()
        val now = System.currentTimeMillis()
        val currentTopicIds = SaliganContentCatalog.allTopics.map { it.id }.toMutableSet()
        val currentQuestionIds = SaliganContentCatalog.allQuestions.map { it.id }.toMutableSet()

        val allSkipped = analysis.skippedItems.toMutableList()
        val lessonsToUpsert = mutableListOf<ImportedLessonEntity>()
        val questionsToUpsert = mutableListOf<ImportedQuestionEntity>()
        var replacedCount = 0

        analysis.validLessons.forEach { lesson ->
            val exists = lesson.id in currentTopicIds
            if (exists && !replaceDuplicates) {
                allSkipped.add(
                    ImportSkippedItem(
                        line = 0,
                        label = lesson.title,
                        reason = "Duplicate lesson ID '${lesson.id}' skipped"
                    )
                )
            } else {
                if (exists) replacedCount++
                currentTopicIds.add(lesson.id)
                lessonsToUpsert.add(
                    ImportedLessonEntity(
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
                        importedAt = now
                    )
                )
            }
        }

        analysis.validQuestions.forEach { q ->
            val exists = q.id in currentQuestionIds
            if (exists && !replaceDuplicates) {
                allSkipped.add(
                    ImportSkippedItem(
                        line = 0,
                        label = q.id,
                        reason = "Duplicate question ID '${q.id}' skipped"
                    )
                )
            } else {
                if (exists) replacedCount++
                currentQuestionIds.add(q.id)
                questionsToUpsert.add(
                    ImportedQuestionEntity(
                        id = q.id,
                        domainId = q.domainId,
                        topicId = q.topicId,
                        componentName = q.componentName,
                        subjectName = q.subjectName,
                        tosTopic = q.tosTopic,
                        stem = q.stem,
                        choicesJson = SaliganContentImporter.serializeStringList(q.choices),
                        correctIndex = q.correctIndex,
                        rationale = q.rationale,
                        difficulty = q.difficulty.name,
                        referenceHint = q.referenceHint,
                        importedAt = now
                    )
                )
            }
        }

        // If replacing duplicates within the same file, keep last occurrence per primary key
        val dedupedLessons = lessonsToUpsert.associateBy { it.id }.values.toList()
        val dedupedQuestions = questionsToUpsert.associateBy { it.id }.values.toList()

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
            skippedItems = allSkipped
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
            .filter { it in validIds }
            .toSet()
    }

    suspend fun saveModeSelection(mode: AssessmentMode, selectedAreaIds: Set<String>) {
        val current = getSettingsOnce()
        val validIds = SaliganContentCatalog.tosSubjectAreas.map { it.id }.toSet()
        val serialized = selectedAreaIds
            .filter { it in validIds }
            .sorted()
            .joinToString(",")
        val updated = when (mode) {
            AssessmentMode.PRACTICE_DRILL -> current.copy(practiceSelectedAreas = serialized)
            AssessmentMode.TOPIC_QUIZ -> current.copy(quizSelectedAreas = serialized)
            AssessmentMode.MOCK_EXAM -> current.copy(mockSelectedAreas = serialized)
        }
        dao.upsertSettings(updated)
    }

    fun computeComponentProgress(
        component: BleptComponent,
        topicProgress: Map<String, TopicProgressEntity>,
        questionStats: Map<String, QuestionStatEntity>
    ): Int {
        val compDomains = SaliganContentCatalog.domainsForComponent(component)
        val compTopics = compDomains.flatMap { it.topics }
        val compDomainIds = compDomains.map { it.id }.toSet()
        val compQuestions = allQuestions.filter { it.domainId in compDomainIds }

        val reviewedRatio = if (compTopics.isEmpty()) 0.0
        else compTopics.count { topicProgress[it.id]?.isReviewed == true }.toDouble() / compTopics.size

        val masteredRatio = if (compQuestions.isEmpty()) 0.0
        else compQuestions.count { questionStats[it.id]?.lastAnsweredCorrect == true }.toDouble() / compQuestions.size

        return ((reviewedRatio * 0.45 + masteredRatio * 0.55) * 100).toInt().coerceIn(0, 100)
    }

    fun computeWeakAreas(
        topicProgress: Map<String, TopicProgressEntity>,
        questionStats: Map<String, QuestionStatEntity>,
        limit: Int = 3
    ): List<WeakAreaItem> {
        return domains.map { domain ->
            val domainTopics = domain.topics
            val reviewedCount = domainTopics.count { topicProgress[it.id]?.isReviewed == true }
            val domainQuestions = allQuestions.filter { it.domainId == domain.id }
            val masteredCount = domainQuestions.count { questionStats[it.id]?.lastAnsweredCorrect == true }

            val topicScore = if (domainTopics.isEmpty()) 0.0 else reviewedCount.toDouble() / domainTopics.size
            val questionScore = if (domainQuestions.isEmpty()) 0.0 else masteredCount.toDouble() / domainQuestions.size
            val masteryPercent = ((topicScore * 0.45 + questionScore * 0.55) * 100).toInt().coerceIn(0, 100)

            // Overall BLEPT share: Social Studies accounts for 40% of total exam, scaled by domain TOS%
            val overallShare = ((domain.tosWeightPercent * 40.0) / 100.0).toInt().coerceAtLeast(1)
            val deficit = (100 - masteryPercent).coerceAtLeast(0)
            val weightedImpact = deficit * domain.tosWeightPercent

            WeakAreaItem(
                domain = domain,
                masteryPercent = masteryPercent,
                examSharePercent = overallShare,
                weightedImpact = weightedImpact
            )
        }
            .filter { it.masteryPercent < 75 }
            .ifEmpty {
                // If all domains >= 75%, still return the lowest-scoring weighted areas or empty
                emptyList()
            }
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
            ?: domains.maxByOrNull { it.tosWeightPercent }?.let {
                WeakAreaItem(it, 0, ((it.tosWeightPercent * 40) / 100).coerceAtLeast(1), it.tosWeightPercent * 100)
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
    }

    suspend fun markTopicVisited(topicId: String) {
        val current = dao.getTopicProgressOnce(topicId) ?: TopicProgressEntity(topicId = topicId)
        dao.upsertTopicProgress(current.copy(lastReviewedAt = System.currentTimeMillis()))
        SaliganContentCatalog.findTopic(topicId)?.let { recordLastLesson(it) }
    }

    suspend fun toggleTopicBookmark(topicId: String) {
        val current = dao.getTopicProgressOnce(topicId) ?: TopicProgressEntity(topicId = topicId)
        dao.upsertTopicProgress(current.copy(isBookmarked = !current.isBookmarked))
    }

    suspend fun savePersonalNote(topicId: String, note: String) {
        val current = dao.getTopicProgressOnce(topicId) ?: TopicProgressEntity(topicId = topicId)
        dao.upsertTopicProgress(current.copy(personalNote = note.trim()))
    }

    suspend fun toggleQuestionBookmark(questionId: String, domainId: String) {
        val current = dao.getQuestionStatOnce(questionId)
            ?: QuestionStatEntity(questionId = questionId, domainId = domainId)
        dao.upsertQuestionStat(current.copy(isBookmarked = !current.isBookmarked))
    }

    suspend fun recordQuestionResult(question: Question, isCorrect: Boolean) {
        val current = dao.getQuestionStatOnce(question.id)
            ?: QuestionStatEntity(questionId = question.id, domainId = question.domainId)
        dao.upsertQuestionStat(
            current.copy(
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

    suspend fun saveExamAttempt(
        mode: AssessmentMode,
        title: String,
        questions: List<Question>,
        selectedAnswers: Map<String, Int>,
        elapsedSeconds: Int
    ): Long {
        val now = System.currentTimeMillis()
        val answerDetails = questions.map { q ->
            val selected = selectedAnswers[q.id]
            val isCorrect = selected != null && selected == q.correctIndex
            val current = dao.getQuestionStatOnce(q.id)
                ?: QuestionStatEntity(questionId = q.id, domainId = q.domainId)
            dao.upsertQuestionStat(
                current.copy(
                    attempts = current.attempts + 1,
                    correctCount = current.correctCount + if (isCorrect) 1 else 0,
                    lastAnsweredCorrect = isCorrect,
                    lastAttemptedAt = now
                )
            )
            RecordedAnswerDetail(
                questionId = q.id,
                selectedIndex = selected,
                correctIndex = q.correctIndex
            )
        }

        val correctCount = answerDetails.count { it.isCorrect }
        val total = questions.size
        val passed = total > 0 && (correctCount * 100.0 / total) >= 75.0

        val breakdowns = questions
            .groupBy { it.domainId }
            .map { (domainId, domainQs) ->
                val domainCorrect = domainQs.count { q -> selectedAnswers[q.id] == q.correctIndex }
                DomainScoreBreakdown(domainId = domainId, correct = domainCorrect, total = domainQs.size)
            }

        val breakdownStr = breakdowns.joinToString("|") { "${it.domainId}:${it.correct}:${it.total}" }
        val answersStr = answerDetails.joinToString("|") { "${it.questionId}:${it.selectedIndex ?: -1}:${it.correctIndex}" }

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
                completedAt = now
            )
        )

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
                    put("mode", a.mode)
                    put("title", a.title)
                    put("totalQuestions", a.totalQuestions)
                    put("correctCount", a.correctCount)
                    put("elapsedSeconds", a.elapsedSeconds)
                    put("passed", a.passed)
                    put("domainBreakdownSerialized", a.domainBreakdownSerialized)
                    put("answerDetailsSerialized", a.answerDetailsSerialized)
                    put("completedAt", a.completedAt)
                }
            )
        }
        root.put("examAttempts", attemptsArray)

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
            importedLessonsArray.put(
                JSONObject().apply {
                    put("id", lesson.id)
                    put("domainId", lesson.domainId)
                    put("componentName", lesson.componentName)
                    put("subjectName", lesson.subjectName)
                    put("tosTopic", lesson.tosTopic)
                    put("code", lesson.code)
                    put("title", lesson.title)
                    put("summary", lesson.summary)
                    put("overview", lesson.overview)
                    put("sectionsJson", lesson.sectionsJson)
                    put("keyTermsJson", lesson.keyTermsJson)
                    put("boardTipsJson", lesson.boardTipsJson)
                    put("estimatedMinutes", lesson.estimatedMinutes)
                    put("importedAt", lesson.importedAt)
                }
            )
        }
        root.put("importedLessons", importedLessonsArray)

        val importedQuestionsArray = JSONArray()
        importedQuestions.forEach { q ->
            importedQuestionsArray.put(
                JSONObject().apply {
                    put("id", q.id)
                    put("domainId", q.domainId)
                    put("topicId", q.topicId)
                    put("componentName", q.componentName)
                    put("subjectName", q.subjectName)
                    put("tosTopic", q.tosTopic)
                    put("stem", q.stem)
                    put("choicesJson", q.choicesJson)
                    put("correctIndex", q.correctIndex)
                    put("rationale", q.rationale)
                    put("difficulty", q.difficulty)
                    put("referenceHint", q.referenceHint)
                    put("importedAt", q.importedAt)
                }
            )
        }
        root.put("importedQuestions", importedQuestionsArray)

        root.put(
            "settings",
            JSONObject().apply {
                put("themePreference", settings.themePreference)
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
                val lastCorrect = if (o.isNull("lastAnsweredCorrect")) null else o.optBoolean("lastAnsweredCorrect")
                dao.upsertQuestionStat(
                    QuestionStatEntity(
                        questionId = o.getString("questionId"),
                        domainId = o.optString("domainId", ""),
                        attempts = o.optInt("attempts", 0),
                        correctCount = o.optInt("correctCount", 0),
                        isBookmarked = o.optBoolean("isBookmarked", false),
                        lastAnsweredCorrect = lastCorrect,
                        lastAttemptedAt = o.optLong("lastAttemptedAt", 0L)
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

        root.optJSONArray("examAttempts")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dao.insertExamAttempt(
                    ExamAttemptEntity(
                        mode = o.optString("mode", AssessmentMode.PRACTICE_DRILL.name),
                        title = o.optString("title", "Imported Attempt"),
                        totalQuestions = o.optInt("totalQuestions", 0),
                        correctCount = o.optInt("correctCount", 0),
                        elapsedSeconds = o.optInt("elapsedSeconds", 0),
                        passed = o.optBoolean("passed", false),
                        domainBreakdownSerialized = o.optString("domainBreakdownSerialized", ""),
                        answerDetailsSerialized = o.optString("answerDetailsSerialized", ""),
                        completedAt = o.optLong("completedAt", System.currentTimeMillis())
                    )
                )
                importedRecords++
            }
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
                    else -> o.optString("fileName", "bin").substringAfterLast('.', "png")
                }
                val restoredFileName = "restored_${batchTimestamp}_${i}.$ext"
                val fileBase64 = if (o.isNull("fileBase64")) null else o.optString("fileBase64", "")
                val written = if (!fileBase64.isNullOrBlank()) {
                    offlineStorage?.writeImportedBase64(restoredFileName, fileBase64) ?: true
                } else {
                    offlineStorage == null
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
                    importedRecords++
                }
            }
        }

        val restoredLessons = mutableListOf<ImportedLessonEntity>()
        root.optJSONArray("importedLessons")?.let { arr ->
            val batchTimestamp = System.currentTimeMillis()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val id = o.optString("id", "").trim()
                if (id.isNotEmpty()) {
                    restoredLessons.add(
                        ImportedLessonEntity(
                            id = id,
                            domainId = o.optString("domainId", "dom_foundations"),
                            componentName = o.optString("componentName", "Specialization: Social Studies"),
                            subjectName = o.optString("subjectName", "Social Studies"),
                            tosTopic = o.optString("tosTopic", o.optString("title", id)),
                            code = o.optString("code", "IMP"),
                            title = o.optString("title", id),
                            summary = o.optString("summary", ""),
                            overview = o.optString("overview", ""),
                            sectionsJson = o.optString("sectionsJson", "[]"),
                            keyTermsJson = o.optString("keyTermsJson", "[]"),
                            boardTipsJson = o.optString("boardTipsJson", "[]"),
                            estimatedMinutes = o.optInt("estimatedMinutes", 10),
                            importedAt = o.optLong("importedAt", batchTimestamp)
                        )
                    )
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
                val id = o.optString("id", "").trim()
                if (id.isNotEmpty()) {
                    restoredQuestions.add(
                        ImportedQuestionEntity(
                            id = id,
                            domainId = o.optString("domainId", "dom_foundations"),
                            topicId = o.optString("topicId", "dom_foundations"),
                            componentName = o.optString("componentName", "Specialization: Social Studies"),
                            subjectName = o.optString("subjectName", "Social Studies"),
                            tosTopic = o.optString("tosTopic", ""),
                            stem = o.optString("stem", ""),
                            choicesJson = o.optString("choicesJson", "[]"),
                            correctIndex = o.optInt("correctIndex", 0),
                            rationale = o.optString("rationale", ""),
                            difficulty = o.optString("difficulty", "INTERMEDIATE"),
                            referenceHint = o.optString("referenceHint", ""),
                            importedAt = o.optLong("importedAt", batchTimestamp)
                        )
                    )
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

    private fun ExamAttemptEntity.toSummary(): ExamAttemptSummary {
        val parsedMode = runCatching { AssessmentMode.valueOf(mode) }
            .getOrDefault(AssessmentMode.PRACTICE_DRILL)

        val breakdowns = if (domainBreakdownSerialized.isBlank()) {
            emptyList()
        } else {
            domainBreakdownSerialized.split("|").mapNotNull { chunk ->
                val parts = chunk.split(":")
                if (parts.size == 3) {
                    DomainScoreBreakdown(
                        domainId = parts[0],
                        correct = parts[1].toIntOrNull() ?: 0,
                        total = parts[2].toIntOrNull() ?: 0
                    )
                } else null
            }
        }

        val answers = if (answerDetailsSerialized.isBlank()) {
            emptyList()
        } else {
            answerDetailsSerialized.split("|").mapNotNull { chunk ->
                val parts = chunk.split(":")
                if (parts.size == 3) {
                    val sel = parts[1].toIntOrNull() ?: -1
                    RecordedAnswerDetail(
                        questionId = parts[0],
                        selectedIndex = if (sel >= 0) sel else null,
                        correctIndex = parts[2].toIntOrNull() ?: 0
                    )
                } else null
            }
        }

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
            completedAt = completedAt
        )
    }
}
