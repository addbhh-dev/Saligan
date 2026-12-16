package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TopicProgressEntity::class,
        QuestionStatEntity::class,
        SourceBookmarkEntity::class,
        ExamAttemptEntity::class,
        AppSettingsEntity::class,
        LinkedAppEntity::class,
        SavedPdfEntity::class,
        ImportedSourceEntity::class,
        ImportedLessonEntity::class,
        ImportedQuestionEntity::class,
        QuestionAttemptLogEntity::class
    ],
    version = 11,
    exportSchema = false
)
abstract class SaliganDatabase : RoomDatabase() {
    abstract fun saliganDao(): SaliganDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `app_settings` (
                        `id` INTEGER NOT NULL,
                        `themePreference` TEXT NOT NULL,
                        `expandedSettingsSections` TEXT NOT NULL,
                        `lastOpenedAt` INTEGER NOT NULL,
                        `lastActivityType` TEXT NOT NULL,
                        `lastActivityId` TEXT NOT NULL,
                        `lastActivityTitle` TEXT NOT NULL,
                        `lastActivitySubtitle` TEXT NOT NULL,
                        `lastAttemptId` INTEGER NOT NULL,
                        `reminderEnabled` INTEGER NOT NULL,
                        `reminderAwayDays` INTEGER NOT NULL,
                        `reminderHour` INTEGER NOT NULL,
                        `reminderMinute` INTEGER NOT NULL,
                        `reminderFrequency` TEXT NOT NULL,
                        `lastNotifiedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `linked_apps` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `url` TEXT NOT NULL,
                        `openIn` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `archiveFileName` TEXT,
                        `archiveSavedAt` INTEGER,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_pdfs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `linkedAppId` INTEGER,
                        `title` TEXT NOT NULL,
                        `sourceUrl` TEXT NOT NULL,
                        `fileName` TEXT NOT NULL,
                        `pageCount` INTEGER NOT NULL,
                        `savedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `practiceSelectedAreas` TEXT NOT NULL DEFAULT '__DEFAULT__'")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `quizSelectedAreas` TEXT NOT NULL DEFAULT '__DEFAULT__'")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `mockSelectedAreas` TEXT NOT NULL DEFAULT '__DEFAULT__'")
                db.execSQL("UPDATE `app_settings` SET `themePreference` = 'DARK' WHERE `themePreference` = 'SYSTEM'")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `imported_sources` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `fileName` TEXT NOT NULL,
                        `sourceType` TEXT NOT NULL,
                        `mimeType` TEXT NOT NULL,
                        `fileSizeBytes` INTEGER NOT NULL,
                        `extractedText` TEXT NOT NULL,
                        `pageCount` INTEGER NOT NULL,
                        `importedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `imported_lessons` (
                        `id` TEXT NOT NULL,
                        `domainId` TEXT NOT NULL,
                        `componentName` TEXT NOT NULL,
                        `subjectName` TEXT NOT NULL,
                        `tosTopic` TEXT NOT NULL,
                        `code` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `overview` TEXT NOT NULL,
                        `sectionsJson` TEXT NOT NULL,
                        `keyTermsJson` TEXT NOT NULL,
                        `boardTipsJson` TEXT NOT NULL,
                        `estimatedMinutes` INTEGER NOT NULL,
                        `importedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `imported_questions` (
                        `id` TEXT NOT NULL,
                        `domainId` TEXT NOT NULL,
                        `topicId` TEXT NOT NULL,
                        `componentName` TEXT NOT NULL,
                        `subjectName` TEXT NOT NULL,
                        `tosTopic` TEXT NOT NULL,
                        `stem` TEXT NOT NULL,
                        `choicesJson` TEXT NOT NULL,
                        `correctIndex` INTEGER NOT NULL,
                        `rationale` TEXT NOT NULL,
                        `difficulty` TEXT NOT NULL,
                        `referenceHint` TEXT NOT NULL,
                        `importedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `imported_questions` ADD COLUMN `competencyCode` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `imported_questions` ADD COLUMN `cognitiveLevel` TEXT NOT NULL DEFAULT 'UNTAGGED'")
                db.execSQL("ALTER TABLE `imported_questions` ADD COLUMN `reviewStatus` TEXT NOT NULL DEFAULT 'APPROVED'")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `textSizePreference` TEXT NOT NULL DEFAULT 'MEDIUM'")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `imported_lessons` ADD COLUMN `richContentJson` TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `question_stats` ADD COLUMN `topicId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `exam_attempts` ADD COLUMN `topicId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `exam_attempts` ADD COLUMN `topicIdsSerialized` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `imported_lessons` ADD COLUMN `topicId` TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `question_attempt_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `examAttemptId` INTEGER,
                        `questionId` TEXT NOT NULL,
                        `topicId` TEXT NOT NULL,
                        `domainId` TEXT NOT NULL,
                        `component` TEXT NOT NULL,
                        `subject` TEXT NOT NULL,
                        `mode` TEXT NOT NULL,
                        `selectedIndex` INTEGER NOT NULL,
                        `selectedAnswer` TEXT NOT NULL DEFAULT '',
                        `correctIndex` INTEGER NOT NULL,
                        `isCorrect` INTEGER NOT NULL,
                        `timeSpentSeconds` INTEGER NOT NULL,
                        `answeredAt` INTEGER NOT NULL,
                        `mistakeReason` TEXT NOT NULL DEFAULT '',
                        `rememberRule` TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `topic_progress` ADD COLUMN `checkpoint50Passed` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `topic_progress` ADD COLUMN `checkpoint75Passed` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `topic_progress` ADD COLUMN `checkpoint100Passed` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `topic_progress` ADD COLUMN `scrollIndex` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `topic_progress` ADD COLUMN `scrollOffset` INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile
        private var instance: SaliganDatabase? = null

        fun getInstance(context: Context): SaliganDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SaliganDatabase::class.java,
                    "saligan_offline.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11
                    )
                    .build()
                    .also { instance = it }
            }
        }
    }
}
