package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.ReminderFrequency
import com.example.data.repository.SaliganRepository
import com.example.domain.ExamCountdown
import com.example.domain.importer.BackupValidationResult
import com.example.domain.importer.SaliganContentImporter
import com.example.notifications.InactivityReminderScheduler
import com.example.ui.theme.TextSizePreference
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.TimeUnit

enum class SettingsSection(val key: String, val title: String) {
    TABLE_OF_SPECIFICATIONS("TABLE_OF_SPECIFICATIONS", "Table of Specifications"),
    NOTIFICATIONS("NOTIFICATIONS", "Notifications"),
    APPEARANCE("APPEARANCE", "Appearance"),
    DATA("DATA", "Data"),
    ABOUT("ABOUT", "About")
}

data class DetectedContentPayload(
    val fileName: String,
    val rawJson: String,
    val message: String
)

data class SettingsUiState(
    val themePreference: ThemePreference = ThemePreference.DARK,
    val textSizePreference: TextSizePreference = TextSizePreference.MEDIUM,
    val expandedSections: Set<SettingsSection> = setOf(SettingsSection.TABLE_OF_SPECIFICATIONS),
    val reminderEnabled: Boolean = false,
    val reminderAwayDays: Int = 3,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val reminderFrequency: ReminderFrequency = ReminderFrequency.ONCE,
    val storageUsedLabel: String = "0 KB",
    val statusMessage: String? = null,
    val detectedContentPayload: DetectedContentPayload? = null,
    val pendingRestoreBackupJson: String? = null
)

class SettingsViewModel(private val repository: SaliganRepository) : ViewModel() {

    private val storageLabel = MutableStateFlow("Calculating...")
    private val statusMessage = MutableStateFlow<String?>(null)
    private val detectedContentPayload = MutableStateFlow<DetectedContentPayload?>(null)
    private val pendingRestoreBackupJson = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.observeSettings(),
        storageLabel,
        statusMessage,
        detectedContentPayload,
        pendingRestoreBackupJson
    ) { entity, storage, message, detectedContent, stagedBackup ->
        val theme = runCatching { ThemePreference.valueOf(entity.themePreference) }
            .getOrDefault(ThemePreference.DARK)
        val textSize = runCatching { TextSizePreference.valueOf(entity.textSizePreference) }
            .getOrDefault(TextSizePreference.MEDIUM)
        val frequency = runCatching { ReminderFrequency.valueOf(entity.reminderFrequency) }
            .getOrDefault(ReminderFrequency.ONCE)
        val expanded = entity.expandedSettingsSections
            .split(",")
            .mapNotNull { key -> SettingsSection.entries.firstOrNull { it.key == key.trim() } }
            .toSet()

        SettingsUiState(
            themePreference = theme,
            textSizePreference = textSize,
            expandedSections = expanded,
            reminderEnabled = entity.reminderEnabled,
            reminderAwayDays = entity.reminderAwayDays,
            reminderHour = entity.reminderHour,
            reminderMinute = entity.reminderMinute,
            reminderFrequency = frequency,
            storageUsedLabel = storage,
            statusMessage = message,
            detectedContentPayload = detectedContent,
            pendingRestoreBackupJson = stagedBackup
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun refreshStorageUsed(context: Context) {
        val dbFile = context.getDatabasePath("saligan_offline.db")
        val walFile = File(dbFile.path + "-wal")
        val shmFile = File(dbFile.path + "-shm")
        val dbBytes = listOf(dbFile, walFile, shmFile)
            .filter { it.exists() }
            .sumOf { it.length() }
        val offlineBytes = repository.offlineStorage?.totalStoredBytes() ?: 0L
        val totalBytes = dbBytes + offlineBytes
        val kb = (totalBytes / 1024.0)
        storageLabel.value = if (kb < 1024.0) {
            String.format(java.util.Locale.US, "%.1f KB", kb.coerceAtLeast(1.0))
        } else {
            String.format(java.util.Locale.US, "%.2f MB", kb / 1024.0)
        }
    }

    fun toggleSection(section: SettingsSection) {
        viewModelScope.launch {
            repository.toggleSettingsSection(section.key)
        }
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch {
            repository.updateThemePreference(preference)
        }
    }

    fun setTextSizePreference(preference: TextSizePreference) {
        viewModelScope.launch {
            repository.updateTextSizePreference(preference)
        }
    }

    fun setReminderEnabled(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateReminderSettings(enabled = enabled)
            if (enabled) {
                InactivityReminderScheduler.schedulePeriodicCheck(context)
            } else {
                InactivityReminderScheduler.cancelPeriodicCheck(context)
                InactivityReminderScheduler.cancelShownNotification(context)
            }
        }
    }

    fun setReminderAwayDays(days: Int) {
        viewModelScope.launch {
            repository.updateReminderSettings(awayDays = days)
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateReminderSettings(hour = hour, minute = minute)
        }
    }

    fun setReminderFrequency(frequency: ReminderFrequency) {
        viewModelScope.launch {
            repository.updateReminderSettings(frequency = frequency)
        }
    }

    fun sendTestNotification(context: Context) {
        viewModelScope.launch {
            val settings = repository.getSettingsOnce()
            val daysAway = TimeUnit.MILLISECONDS.toDays(
                (System.currentTimeMillis() - settings.lastOpenedAt).coerceAtLeast(0L)
            ).toInt().coerceAtLeast(settings.reminderAwayDays)
            val daysUntilExam = ExamCountdown.daysUntilExam()
            val weakArea = repository.computeTopWeakAreaOnce()?.domain?.shortTitle ?: "Geography"

            val sent = InactivityReminderScheduler.showReminderNotification(
                context = context,
                daysAway = daysAway,
                daysUntilExam = daysUntilExam,
                weakAreaTitle = weakArea
            )
            statusMessage.value = if (sent) {
                "Test reminder notification sent."
            } else {
                "Notification permission is required to send reminders."
            }
        }
    }

    suspend fun buildExportJson(): String = repository.exportAllDataJson()

    fun importJson(context: Context, json: String, fileName: String = "content.json") {
        viewModelScope.launch {
            when (val validation = SaliganContentImporter.analyzeBackupJson(json)) {
                is BackupValidationResult.DetectedContentFile -> {
                    detectedContentPayload.value = DetectedContentPayload(
                        fileName = fileName,
                        rawJson = json,
                        message = validation.message
                    )
                    statusMessage.value = validation.message
                }
                is BackupValidationResult.Invalid -> {
                    statusMessage.value = validation.message
                }
                is BackupValidationResult.Valid -> {
                    runCatching {
                        val count = repository.importAllDataJson(json)
                        refreshStorageUsed(context)
                        statusMessage.value = "Restored $count study records offline."
                    }.onFailure { err ->
                        statusMessage.value = "Could not restore backup: ${err.message ?: "unexpected structure"}"
                    }
                }
            }
        }
    }

    fun prepareBackupRestoreFromSources(rawJson: String) {
        pendingRestoreBackupJson.value = rawJson
        viewModelScope.launch {
            val current = repository.getSettingsOnce()
            val currentSections = current.expandedSettingsSections
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toMutableSet()
            if (SettingsSection.DATA.key !in currentSections) {
                repository.toggleSettingsSection(SettingsSection.DATA.key)
            }
        }
    }

    fun confirmPendingBackupRestore(context: Context) {
        val raw = pendingRestoreBackupJson.value ?: return
        pendingRestoreBackupJson.value = null
        importJson(context, raw, "backup.json")
    }

    fun dismissPendingBackupRestore() {
        pendingRestoreBackupJson.value = null
    }

    fun clearDetectedContentPayload() {
        detectedContentPayload.value = null
    }

    fun setStatusMessage(message: String?) {
        statusMessage.value = message
    }
}
