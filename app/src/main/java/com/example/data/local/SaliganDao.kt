package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SaliganDao {
    @Query("SELECT * FROM topic_progress")
    fun observeAllTopicProgress(): Flow<List<TopicProgressEntity>>

    @Query("SELECT * FROM topic_progress")
    suspend fun getAllTopicProgressOnce(): List<TopicProgressEntity>

    @Query("SELECT * FROM topic_progress WHERE topicId = :topicId LIMIT 1")
    fun observeTopicProgress(topicId: String): Flow<TopicProgressEntity?>

    @Query("SELECT * FROM topic_progress WHERE topicId = :topicId LIMIT 1")
    suspend fun getTopicProgressOnce(topicId: String): TopicProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopicProgress(entity: TopicProgressEntity)

    @Query("SELECT * FROM question_stats")
    fun observeAllQuestionStats(): Flow<List<QuestionStatEntity>>

    @Query("SELECT * FROM question_stats")
    suspend fun getAllQuestionStatsOnce(): List<QuestionStatEntity>

    @Query("SELECT * FROM question_stats WHERE questionId = :questionId LIMIT 1")
    suspend fun getQuestionStatOnce(questionId: String): QuestionStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestionStat(entity: QuestionStatEntity)

    @Query("SELECT * FROM source_bookmarks")
    fun observeSourceBookmarks(): Flow<List<SourceBookmarkEntity>>

    @Query("SELECT * FROM source_bookmarks")
    suspend fun getAllSourceBookmarksOnce(): List<SourceBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSourceBookmark(entity: SourceBookmarkEntity)

    @Query("DELETE FROM source_bookmarks WHERE sourceId = :sourceId")
    suspend fun deleteSourceBookmark(sourceId: String)

    @Query("SELECT * FROM exam_attempts ORDER BY completedAt DESC")
    fun observeExamAttempts(): Flow<List<ExamAttemptEntity>>

    @Query("SELECT * FROM exam_attempts ORDER BY completedAt DESC")
    suspend fun getAllExamAttemptsOnce(): List<ExamAttemptEntity>

    @Query("SELECT * FROM exam_attempts WHERE id = :attemptId LIMIT 1")
    fun observeExamAttemptById(attemptId: Long): Flow<ExamAttemptEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamAttempt(attempt: ExamAttemptEntity): Long

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    @Query("SELECT * FROM linked_apps ORDER BY sortOrder ASC, id ASC")
    fun observeLinkedApps(): Flow<List<LinkedAppEntity>>

    @Query("SELECT * FROM linked_apps ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllLinkedAppsOnce(): List<LinkedAppEntity>

    @Query("SELECT * FROM linked_apps WHERE id = :linkId LIMIT 1")
    fun observeLinkedAppById(linkId: Long): Flow<LinkedAppEntity?>

    @Query("SELECT * FROM linked_apps WHERE id = :linkId LIMIT 1")
    suspend fun getLinkedAppByIdOnce(linkId: Long): LinkedAppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLinkedApp(entity: LinkedAppEntity): Long

    @Update
    suspend fun updateLinkedApp(entity: LinkedAppEntity)

    @Update
    suspend fun updateLinkedApps(entities: List<LinkedAppEntity>)

    @Query("DELETE FROM linked_apps WHERE id = :linkId")
    suspend fun deleteLinkedAppById(linkId: Long)

    @Query("SELECT * FROM saved_pdfs ORDER BY savedAt DESC, id DESC")
    fun observeSavedPdfs(): Flow<List<SavedPdfEntity>>

    @Query("SELECT * FROM saved_pdfs ORDER BY savedAt DESC, id DESC")
    suspend fun getAllSavedPdfsOnce(): List<SavedPdfEntity>

    @Query("SELECT * FROM saved_pdfs WHERE id = :pdfId LIMIT 1")
    suspend fun getSavedPdfByIdOnce(pdfId: Long): SavedPdfEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedPdf(entity: SavedPdfEntity): Long

    @Query("DELETE FROM saved_pdfs WHERE id = :pdfId")
    suspend fun deleteSavedPdfById(pdfId: Long)

    @Query("SELECT * FROM imported_sources ORDER BY importedAt DESC, id DESC")
    fun observeImportedSources(): Flow<List<ImportedSourceEntity>>

    @Query("SELECT * FROM imported_sources ORDER BY importedAt DESC, id DESC")
    suspend fun getAllImportedSourcesOnce(): List<ImportedSourceEntity>

    @Query("SELECT * FROM imported_sources WHERE id = :sourceId LIMIT 1")
    suspend fun getImportedSourceByIdOnce(sourceId: Long): ImportedSourceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImportedSource(entity: ImportedSourceEntity): Long

    @Query("DELETE FROM imported_sources WHERE id = :sourceId")
    suspend fun deleteImportedSourceById(sourceId: Long)

    @Query("SELECT * FROM imported_lessons ORDER BY importedAt DESC")
    fun observeImportedLessons(): Flow<List<ImportedLessonEntity>>

    @Query("SELECT * FROM imported_lessons ORDER BY importedAt DESC")
    suspend fun getAllImportedLessonsOnce(): List<ImportedLessonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertImportedLessons(entities: List<ImportedLessonEntity>)

    @Query("DELETE FROM imported_lessons WHERE id = :lessonId")
    suspend fun deleteImportedLessonById(lessonId: String)

    @Query("SELECT * FROM imported_questions ORDER BY importedAt DESC")
    fun observeImportedQuestions(): Flow<List<ImportedQuestionEntity>>

    @Query("SELECT * FROM imported_questions ORDER BY importedAt DESC")
    suspend fun getAllImportedQuestionsOnce(): List<ImportedQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertImportedQuestions(entities: List<ImportedQuestionEntity>)

    @Query("DELETE FROM imported_questions WHERE id = :questionId")
    suspend fun deleteImportedQuestionById(questionId: String)

    @Query("SELECT * FROM question_attempt_logs ORDER BY answeredAt DESC, id DESC")
    fun observeQuestionAttemptLogs(): Flow<List<QuestionAttemptLogEntity>>

    @Query("SELECT * FROM question_attempt_logs WHERE isCorrect = 0 ORDER BY answeredAt DESC, id DESC")
    fun observeMistakeAttemptLogs(): Flow<List<QuestionAttemptLogEntity>>

    @Query("SELECT * FROM question_attempt_logs WHERE examAttemptId = :attemptId ORDER BY id ASC")
    fun observeQuestionAttemptLogsByExamId(attemptId: Long): Flow<List<QuestionAttemptLogEntity>>

    @Query("SELECT * FROM question_attempt_logs ORDER BY answeredAt DESC, id DESC")
    suspend fun getAllQuestionAttemptLogsOnce(): List<QuestionAttemptLogEntity>

    @Query("SELECT * FROM question_attempt_logs WHERE examAttemptId = :attemptId AND questionId = :questionId LIMIT 1")
    suspend fun getQuestionAttemptLogForExamAndQuestionOnce(attemptId: Long, questionId: String): QuestionAttemptLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionAttemptLog(entity: QuestionAttemptLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionAttemptLogs(entities: List<QuestionAttemptLogEntity>): List<Long>

    @Query("UPDATE question_attempt_logs SET examAttemptId = :attemptId WHERE id IN (:logIds)")
    suspend fun attachExamAttemptIdToLogs(logIds: List<Long>, attemptId: Long)

    @Query("UPDATE question_attempt_logs SET mistakeReason = :mistakeReason, rememberRule = :rememberRule WHERE id = :logId")
    suspend fun updateMistakeReflection(logId: Long, mistakeReason: String, rememberRule: String)
}
