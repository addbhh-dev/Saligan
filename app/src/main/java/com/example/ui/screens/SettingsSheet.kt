package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.content.SaliganContentCatalog
import com.example.data.repository.ReminderFrequency
import com.example.domain.model.BleptComponent
import com.example.notifications.InactivityReminderScheduler
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.domainAccentPalette
import com.example.ui.components.formatTimeOfDay
import com.example.ui.theme.LocalIsSaliganDark
import com.example.ui.theme.TextSizePreference
import com.example.ui.theme.ThemePreference
import com.example.ui.viewmodel.SettingsSection
import com.example.ui.viewmodel.SettingsUiState
import com.example.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onDismiss: () -> Unit,
    onOpenCoverageStats: () -> Unit,
    onOpenContentImporter: (fileName: String, rawJson: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDarkTheme = LocalIsSaliganDark.current
    val isLightMode = state.themePreference == ThemePreference.LIGHT ||
        (state.themePreference == ThemePreference.SYSTEM && !isDarkTheme)

    var showPermissionDeniedBanner by remember { mutableStateOf(false) }
    var pendingTestNotification by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refreshStorageUsed(context)
        if (state.reminderEnabled && !InactivityReminderScheduler.hasNotificationPermission(context)) {
            showPermissionDeniedBanner = true
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showPermissionDeniedBanner = false
            if (pendingTestNotification) {
                pendingTestNotification = false
                viewModel.sendTestNotification(context)
            } else {
                viewModel.setReminderEnabled(context, true)
            }
        } else {
            pendingTestNotification = false
            showPermissionDeniedBanner = true
            viewModel.setReminderEnabled(context, false)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.buildExportJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    viewModel.setStatusMessage("Exported all Saligan study data.")
                }.onFailure {
                    viewModel.setStatusMessage("Failed to export data.")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val fileName = runCatching {
                        var name = uri.lastPathSegment?.substringAfterLast('/') ?: "backup.json"
                        context.contentResolver.query(
                            uri,
                            arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                            null,
                            null,
                            null
                        )?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                                if (idx >= 0) {
                                    cursor.getString(idx)?.takeIf { it.isNotBlank() }?.let { name = it }
                                }
                            }
                        }
                        name
                    }.getOrDefault("backup.json")

                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    if (text != null) {
                        viewModel.importJson(context, text, fileName)
                    }
                }.onFailure {
                    viewModel.setStatusMessage("Could not read selected file.")
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close Settings"
                    )
                }
            }

            if (state.statusMessage != null) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.setStatusMessage(null) }) {
                            Text("OK")
                        }
                    }
                }
            }

            // Quick Light Mode Toggle
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.setThemePreference(
                                if (isLightMode) ThemePreference.DARK else ThemePreference.LIGHT
                            )
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Light mode",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isLightMode) {
                                "Off-white surface with navy accents"
                            } else {
                                "Default deep navy dark mode"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isLightMode,
                        onCheckedChange = { checked ->
                            viewModel.setThemePreference(
                                if (checked) ThemePreference.LIGHT else ThemePreference.DARK
                            )
                        },
                        modifier = Modifier.testTag("settings_light_mode_switch")
                    )
                }
            }

            // 1. Table of Specifications
            SettingsAccordionCard(
                section = SettingsSection.TABLE_OF_SPECIFICATIONS,
                icon = Icons.Filled.TableChart,
                expanded = SettingsSection.TABLE_OF_SPECIFICATIONS in state.expandedSections,
                onToggle = { viewModel.toggleSection(SettingsSection.TABLE_OF_SPECIFICATIONS) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Secondary BLEPT Exam Structure across all 3 components:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BleptComponent.entries.forEach { comp ->
                        val compPalette = componentAccentPalette(comp)
                        val areasCount = SaliganContentCatalog.subjectAreasForComponent(comp).size
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SaliganPillBadge(
                                text = "${comp.title} ($areasCount)",
                                containerColor = compPalette.chipContainer,
                                contentColor = compPalette.chipText,
                                borderColor = compPalette.border.copy(alpha = 0.5f)
                            )
                            Text(
                                text = "${comp.examSharePercent}% BLEPT",
                                style = MaterialTheme.typography.labelSmall,
                                color = compPalette.chipText
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SaliganContentCatalog.domains.forEach { domain ->
                        val domainPalette = domainAccentPalette(domain.id)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${domain.code}  ${domain.shortTitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${domain.tosWeightPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = domainPalette.chipText
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenCoverageStats()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_open_coverage_button")
                    ) {
                        Icon(Icons.Filled.BarChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("View Content Coverage & Stats")
                    }
                }
            }

            // 2. Notifications
            SettingsAccordionCard(
                section = SettingsSection.NOTIFICATIONS,
                icon = Icons.Filled.Notifications,
                expanded = SettingsSection.NOTIFICATIONS in state.expandedSections,
                onToggle = { viewModel.toggleSection(SettingsSection.NOTIFICATIONS) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable {
                                val next = !state.reminderEnabled
                                if (next && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !InactivityReminderScheduler.hasNotificationPermission(context)
                                ) {
                                    pendingTestNotification = false
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    showPermissionDeniedBanner = false
                                    viewModel.setReminderEnabled(context, next)
                                }
                            }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Remind me when I've been away",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Offline background check via WorkManager",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.reminderEnabled,
                            onCheckedChange = { checked ->
                                if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !InactivityReminderScheduler.hasNotificationPermission(context)
                                ) {
                                    pendingTestNotification = false
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    showPermissionDeniedBanner = false
                                    viewModel.setReminderEnabled(context, checked)
                                }
                            },
                            modifier = Modifier.testTag("settings_reminder_switch")
                        )
                    }

                    if (showPermissionDeniedBanner) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Notification permission is turned off. Enable notifications in Android Settings to receive study reminders.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                            data = Uri.fromParts("package", context.packageName, null)
                                        }
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Open System Settings")
                                }
                            }
                        }
                    }

                    Text(
                        text = "Days of no app use before reminder",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(2, 3, 5, 7).forEach { days ->
                            FilterChip(
                                selected = state.reminderAwayDays == days,
                                onClick = { viewModel.setReminderAwayDays(days) },
                                label = { Text("${days}d") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reminder_days_${days}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { showTimePickerDialog = true }
                            .padding(vertical = 8.dp)
                            .testTag("reminder_time_picker_row"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = "Reminder time of day",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Reminder time of day",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        SaliganPillBadge(
                            text = formatTimeOfDay(state.reminderHour, state.reminderMinute),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            monospace = true
                        )
                    }

                    Text(
                        text = "Reminder frequency",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Column {
                        ReminderFrequency.entries.forEach { freq ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { viewModel.setReminderFrequency(freq) }
                                    .testTag("reminder_freq_${freq.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = state.reminderFrequency == freq,
                                    onClick = { viewModel.setReminderFrequency(freq) }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = freq.label, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !InactivityReminderScheduler.hasNotificationPermission(context)
                            ) {
                                pendingTestNotification = true
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                showPermissionDeniedBanner = false
                                viewModel.sendTestNotification(context)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_send_test_notification_button")
                    ) {
                        Text("Send test notification")
                    }
                }
            }

            // 3. Appearance
            SettingsAccordionCard(
                section = SettingsSection.APPEARANCE,
                icon = Icons.Filled.Palette,
                expanded = SettingsSection.APPEARANCE in state.expandedSections,
                onToggle = { viewModel.toggleSection(SettingsSection.APPEARANCE) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Theme",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    ThemePreference.entries.forEach { pref ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(MaterialTheme.shapes.small)
                                .clickable { viewModel.setThemePreference(pref) }
                                .testTag("theme_option_${pref.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = state.themePreference == pref,
                                onClick = { viewModel.setThemePreference(pref) }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = pref.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Text(
                        text = "Font Size",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextSizePreference.entries.forEach { sizePref ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(MaterialTheme.shapes.small)
                                .clickable { viewModel.setTextSizePreference(sizePref) }
                                .testTag("text_size_option_${sizePref.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = state.textSizePreference == sizePref,
                                onClick = { viewModel.setTextSizePreference(sizePref) }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = sizePref.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // 4. Data (Export all data, Import data, storage used)
            SettingsAccordionCard(
                section = SettingsSection.DATA,
                icon = Icons.Filled.Storage,
                expanded = SettingsSection.DATA in state.expandedSections,
                onToggle = { viewModel.toggleSection(SettingsSection.DATA) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Offline database storage used",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        SaliganPillBadge(
                            text = state.storageUsedLabel,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            monospace = true
                        )
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { exportLauncher.launch("saligan-backup.json") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_export_data_button")
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export all data", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_import_data_button")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restore app backup", maxLines = 1)
                        }
                    }
                }
            }

            // 5. About
            SettingsAccordionCard(
                section = SettingsSection.ABOUT,
                icon = Icons.Filled.Info,
                expanded = SettingsSection.ABOUT in state.expandedSections,
                onToggle = { viewModel.toggleSection(SettingsSection.ABOUT) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Saligan • Version 1.0",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "An offline-first LET / BLEPT review companion for Social Studies (Secondary), aligned with PRC Table of Specifications across General Education, Professional Education, and Social Studies Specialization.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showTimePickerDialog) {
        val pickerState = rememberTimePickerState(
            initialHour = state.reminderHour,
            initialMinute = state.reminderMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = { Text("Choose reminder time") },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setReminderTime(pickerState.hour, pickerState.minute)
                        showTimePickerDialog = false
                    }
                ) {
                    Text("Set Time")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    val detectedContent = state.detectedContentPayload
    if (detectedContent != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearDetectedContentPayload() },
            title = { Text("Content File Detected") },
            text = {
                Text(
                    text = detectedContent.message,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearDetectedContentPayload()
                        viewModel.setStatusMessage(null)
                        onDismiss()
                        onOpenContentImporter(detectedContent.fileName, detectedContent.rawJson)
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("settings_open_content_importer_button")
                ) {
                    Text("Open Content Importer")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.clearDetectedContentPayload() },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (state.pendingRestoreBackupJson != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissPendingBackupRestore() },
            title = { Text("Restore app backup?") },
            text = {
                Text(
                    text = "Restore study progress, quiz history, linked apps, and saved files from the selected backup file?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmPendingBackupRestore(context) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("settings_confirm_staged_backup_button")
                ) {
                    Text("Restore Backup")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.dismissPendingBackupRestore() },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsAccordionCard(
    section: SettingsSection,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(
            1.dp,
            if (expanded) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .clickable(onClick = onToggle)
                    .testTag("settings_section_${section.key.lowercase()}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = section.title,
                            tint = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse ${section.title}" else "Expand ${section.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Column(modifier = Modifier.padding(16.dp)) {
                        content()
                    }
                }
            }
        }
    }
}
