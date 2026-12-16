package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "topic_progress")
data class TopicProgressEntity(
    @PrimaryKey val topicId: String,
    val isReviewed: Boolean = false,
    val isBookmarked: Boolean = false,
    val personalNote: String = "",
    val lastReviewedAt: Long = 0L,
    val scrollIndex: Int = 0,
    val scrollOffset: Int = 0,
    val checkpoint50Passed: Boolean = false,
    val checkpoint75Passed: Boolean = false,
    val checkpoint100Passed: Boolean = false
)

@Entity(tableName = "question_stats")
data class QuestionStatEntity(
    @PrimaryKey val questionId: String,
    val domainId: String,
    val attempts: Int = 0,
    val correctCount: Int = 0,
    val isBookmarked: Boolean = false,
    val lastAnsweredCorrect: Boolean? = null,
    val lastAttemptedAt: Long = 0L,
    val topicId: String = ""
)

@Entity(tableName = "source_bookmarks")
data class SourceBookmarkEntity(
    @PrimaryKey val sourceId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exam_attempts")
data class ExamAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,
    val title: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val elapsedSeconds: Int,
    val passed: Boolean,
    val domainBreakdownSerialized: String,
    val answerDetailsSerialized: String,
    val completedAt: Long = System.currentTimeMillis(),
    val topicId: String = "",
    val topicIdsSerialized: String = ""
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themePreference: String = "DARK",
    val textSizePreference: String = "MEDIUM",
    val expandedSettingsSections: String = "TABLE_OF_SPECIFICATIONS",
    val lastOpenedAt: Long = System.currentTimeMillis(),
    val lastActivityType: String = "",
    val lastActivityId: String = "",
    val lastActivityTitle: String = "",
    val lastActivitySubtitle: String = "",
    val lastAttemptId: Long = 0L,
    val reminderEnabled: Boolean = false,
    val reminderAwayDays: Int = 3,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val reminderFrequency: String = "ONCE",
    val lastNotifiedAt: Long = 0L,
    val practiceSelectedAreas: String = "__DEFAULT__",
    val quizSelectedAreas: String = "__DEFAULT__",
    val mockSelectedAreas: String = "__DEFAULT__"
)

enum class LinkOpenTarget(val label: String) {
    IN_SALIGAN("In Saligan"),
    BROWSER("Browser");

    companion object {
        fun fromRaw(raw: String?): LinkOpenTarget {
            return entries.firstOrNull { it.name == raw } ?: IN_SALIGAN
        }
    }
}

@Entity(tableName = "linked_apps")
data class LinkedAppEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val url: String,
    val openIn: String = LinkOpenTarget.IN_SALIGAN.name,
    val sortOrder: Int = 0,
    val archiveFileName: String? = null,
    val archiveSavedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_pdfs")
data class SavedPdfEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val linkedAppId: Long? = null,
    val title: String,
    val sourceUrl: String,
    val fileName: String,
    val pageCount: Int = 1,
    val savedAt: Long = System.currentTimeMillis()
)

enum class ImportedSourceType(val label: String) {
    PDF("PDF"),
    DOCX("DOCX"),
    IMAGE("Image"),
    TEXT("Text"),
    JSON("JSON");

    companion object {
        fun fromRaw(raw: String?): ImportedSourceType {
            return entries.firstOrNull { it.name == raw } ?: PDF
        }
    }
}

@Entity(tableName = "imported_sources")
data class ImportedSourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val fileName: String,
    val sourceType: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val extractedText: String = "",
    val pageCount: Int = 1,
    val importedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "imported_lessons")
data class ImportedLessonEntity(
    @PrimaryKey val id: String,
    val domainId: String,
    val componentName: String,
    val subjectName: String,
    val tosTopic: String,
    val code: String,
    val title: String,
    val summary: String,
    val overview: String,
    val sectionsJson: String,
    val keyTermsJson: String,
    val boardTipsJson: String,
    val estimatedMinutes: Int = 10,
    val importedAt: Long = System.currentTimeMillis(),
    val richContentJson: String = "",
    val topicId: String = ""
)

@Entity(tableName = "imported_questions")
data class ImportedQuestionEntity(
    @PrimaryKey val id: String,
    val domainId: String,
    val topicId: String,
    val componentName: String,
    val subjectName: String,
    val tosTopic: String,
    val stem: String,
    val choicesJson: String,
    val correctIndex: Int,
    val rationale: String,
    val difficulty: String = "INTERMEDIATE",
    val referenceHint: String = "",
    val importedAt: Long = System.currentTimeMillis(),
    val competencyCode: String = "",
    val cognitiveLevel: String = "UNTAGGED",
    val reviewStatus: String = "APPROVED"
)

@Entity(tableName = "question_attempt_logs")
data class QuestionAttemptLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val examAttemptId: Long? = null,
    val questionId: String,
    val topicId: String,
    val domainId: String,
    val component: String,
    val subject: String,
    val mode: String,
    val selectedIndex: Int,
    val selectedAnswer: String = "",
    val correctIndex: Int,
    val isCorrect: Boolean,
    val timeSpentSeconds: Int,
    val answeredAt: Long = System.currentTimeMillis(),
    val mistakeReason: String = "",
    val rememberRule: String = ""
)
