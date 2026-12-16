package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.ImportedSourceEntity
import com.example.data.local.ImportedSourceType
import com.example.data.local.SavedPdfEntity
import com.example.domain.importer.ImportConflictMode
import com.example.domain.importer.SaliganContentImporter
import com.example.domain.importer.TopicMergePreview
import com.example.domain.model.BleptComponent
import com.example.ui.components.LocalIsStarryNight
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.StarryCardBorder
import com.example.ui.components.StarryCardSurface
import com.example.ui.components.StarryGoldAccent
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.formatRelativeDate
import com.example.ui.components.starryOutlinedButtonBorder
import com.example.ui.components.starryOutlinedButtonColors
import com.example.ui.components.starryPrimaryButtonBorder
import com.example.ui.components.starryPrimaryButtonColors
import com.example.ui.components.starryTonalButtonBorder
import com.example.ui.components.starryTonalButtonColors
import com.example.ui.components.warningAmberColor
import com.example.ui.components.warningAmberContainerColor
import com.example.ui.components.warningAmberOnContainerColor
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.ContentImportDialogState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.io.File
import java.util.Locale

@Composable
fun ContentImportPreviewDialog(
    dialogState: ContentImportDialogState,
    onSetReplaceDuplicates: (Boolean) -> Unit,
    onSetConflictMode: (ImportConflictMode) -> Unit = { mode ->
        onSetReplaceDuplicates(mode == ImportConflictMode.REPLACE)
    },
    onConfirmImport: () -> Unit,
    onSwitchToBackupImporter: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val analysis = dialogState.analysis
    val summary = dialogState.summary

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when {
                    summary != null -> "Import Complete"
                    analysis.detectedAsBackup -> "Backup File Detected"
                    analysis.fatalError != null -> "Cannot Import File"
                    else -> "Import Preview"
                },
                modifier = Modifier.testTag("content_import_dialog_title")
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = dialogState.fileName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                when {
                    analysis.detectedAsBackup -> {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Restore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = analysis.fatalError
                                        ?: "This looks like a backup file, use Restore app backup in Settings.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.testTag("content_import_backup_detected_text")
                                )
                            }
                        }
                    }

                    analysis.fatalError != null -> {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = analysis.fatalError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.testTag("content_import_fatal_error_text")
                                )
                            }
                        }
                    }

                    summary != null -> {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = correctGreenContainerColor(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Imported ${summary.importedLessonsCount} lesson(s) and ${summary.importedQuestionsCount} question(s).",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = correctGreenOnContainerColor(),
                                    modifier = Modifier.testTag("content_import_summary_text")
                                )
                                if (summary.mergedCount > 0) {
                                    Text(
                                        text = "Merged into ${summary.mergedCount} existing topic(s) by topicId.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = correctGreenOnContainerColor(),
                                        modifier = Modifier.testTag("content_import_merged_summary_text")
                                    )
                                }
                                if (summary.replacedCount > 0) {
                                    Text(
                                        text = "Replaced ${summary.replacedCount} existing item(s).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = correctGreenOnContainerColor()
                                    )
                                }
                            }
                        }

                        if (summary.skippedItems.isNotEmpty()) {
                            Text(
                                text = "Skipped (${summary.skippedItems.size}):",
                                style = MaterialTheme.typography.labelLarge
                            )
                            summary.skippedItems.forEach { skipped ->
                                SkippedItemRow(label = skipped.label, reason = skipped.reason)
                            }
                        }
                    }

                    else -> {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Items detected",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                CountPreviewRow("Valid lessons found", analysis.validLessons.size)
                                CountPreviewRow("Valid questions found", analysis.validQuestions.size)
                                CountPreviewRow("Skipped invalid items", analysis.skippedItems.size)
                                if (analysis.qualityWarnings.isNotEmpty()) {
                                    CountPreviewRow("Quality checks", analysis.qualityWarnings.size)
                                }
                                if (analysis.duplicateCount > 0) {
                                    CountPreviewRow("Matching existing topic/item IDs", analysis.duplicateCount)
                                }
                            }
                        }

                        val hasConflicts = analysis.duplicateCount > 0 ||
                            analysis.mergePreviews.any { it.targetExists }
                        if (hasConflicts) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "When topicId or item ID already exists:",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable { onSetConflictMode(ImportConflictMode.MERGE_BY_TOPIC) }
                                            .testTag("duplicate_merge_option"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = dialogState.conflictMode == ImportConflictMode.MERGE_BY_TOPIC,
                                            onClick = { onSetConflictMode(ImportConflictMode.MERGE_BY_TOPIC) }
                                        )
                                        Text(
                                            text = "Merge by topicId (add new, keep existing)",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable { onSetConflictMode(ImportConflictMode.REPLACE) }
                                            .testTag("duplicate_replace_option"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = dialogState.conflictMode == ImportConflictMode.REPLACE,
                                            onClick = { onSetConflictMode(ImportConflictMode.REPLACE) }
                                        )
                                        Text(
                                            text = "Replace existing IDs",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable { onSetConflictMode(ImportConflictMode.SKIP) }
                                            .testTag("duplicate_skip_option"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = dialogState.conflictMode == ImportConflictMode.SKIP,
                                            onClick = { onSetConflictMode(ImportConflictMode.SKIP) }
                                        )
                                        Text(
                                            text = "Skip existing IDs",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }

                        if (analysis.mergePreviews.isNotEmpty()) {
                            Text(
                                text = "Merge & Replace Preview (${analysis.mergePreviews.size} topic(s))",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("content_import_merge_preview_header")
                            )
                            analysis.mergePreviews.forEach { preview ->
                                TopicMergePreviewCard(
                                    preview = preview,
                                    conflictMode = dialogState.conflictMode
                                )
                            }
                        }

                        if (analysis.qualityWarnings.isNotEmpty()) {
                            Text(
                                text = "Quality checks (${analysis.qualityWarnings.size}). These items will still import:",
                                style = MaterialTheme.typography.labelLarge,
                                color = warningAmberColor(),
                                modifier = Modifier.testTag("content_import_quality_checks_header")
                            )
                            analysis.qualityWarnings.forEach { warning ->
                                SkippedItemRow(
                                    label = warning.label,
                                    reason = warning.reason,
                                    isWarning = true
                                )
                            }
                        }

                        if (analysis.skippedItems.isNotEmpty()) {
                            Text(
                                text = "Will skip invalid items (${analysis.skippedItems.size}):",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                            analysis.skippedItems.forEach { skipped ->
                                SkippedItemRow(label = skipped.label, reason = skipped.reason)
                            }
                        } else if (!analysis.canImport) {
                            Text(
                                text = "No valid lessons or questions found to import.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            when {
                analysis.detectedAsBackup -> {
                    Button(
                        onClick = { onSwitchToBackupImporter(dialogState.rawJson) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("switch_to_backup_importer_button")
                    ) {
                        Text("Open Restore app backup")
                    }
                }
                summary != null || analysis.fatalError != null -> {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("content_import_done_button")
                    ) {
                        Text("Done")
                    }
                }
                else -> {
                    Button(
                        onClick = onConfirmImport,
                        enabled = analysis.canImport && !dialogState.isImporting,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("confirm_content_import_button")
                    ) {
                        Text(if (dialogState.isImporting) "Importing..." else "Import Valid Items")
                    }
                }
            }
        },
        dismissButton = {
            if (summary == null && analysis.fatalError == null) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancel")
                }
            } else if (analysis.detectedAsBackup) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
private fun CountPreviewRow(label: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SkippedItemRow(
    label: String,
    reason: String,
    isWarning: Boolean = false
) {
    val bgColor = if (isWarning) {
        warningAmberContainerColor()
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val textColor = if (isWarning) {
        warningAmberOnContainerColor()
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = reason,
                style = MaterialTheme.typography.bodySmall,
                color = textColor
            )
        }
    }
}

@Composable
private fun TopicMergePreviewCard(
    preview: TopicMergePreview,
    conflictMode: ImportConflictMode
) {
    val actionLabel = when {
        !preview.targetExists -> "NEW TOPIC"
        conflictMode == ImportConflictMode.MERGE_BY_TOPIC -> "MERGE BY TOPIC"
        conflictMode == ImportConflictMode.REPLACE -> "REPLACE EXISTING"
        else -> "SKIP EXISTING"
    }
    val badgeBg = when {
        !preview.targetExists -> correctGreenContainerColor()
        conflictMode == ImportConflictMode.MERGE_BY_TOPIC -> MaterialTheme.colorScheme.primaryContainer
        conflictMode == ImportConflictMode.REPLACE -> warningAmberContainerColor()
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val badgeFg = when {
        !preview.targetExists -> correctGreenOnContainerColor()
        conflictMode == ImportConflictMode.MERGE_BY_TOPIC -> MaterialTheme.colorScheme.onPrimaryContainer
        conflictMode == ImportConflictMode.REPLACE -> warningAmberOnContainerColor()
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val incomingParts = buildList {
        if (preview.addedSectionsCount > 0) add("${preview.addedSectionsCount} section(s)")
        if (preview.addedKeyTermsCount > 0) add("${preview.addedKeyTermsCount} key term(s)")
        if (preview.addedBoardTipsCount > 0) add("${preview.addedBoardTipsCount} board tip(s)")
        if (preview.addedFlashcardsCount > 0) add("${preview.addedFlashcardsCount} flashcard(s)")
        if (preview.addedHighYieldTipsCount > 0) add("${preview.addedHighYieldTipsCount} high-yield tip(s)")
        if (preview.addedCommonlyConfusedCount > 0) add("${preview.addedCommonlyConfusedCount} commonly-confused")
        if (preview.addedQuestionsCount > 0) add("${preview.addedQuestionsCount} new question(s)")
        if (preview.addedSourcesCount > 0) add("${preview.addedSourcesCount} source(s)")
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("merge_preview_topic_${preview.topicId}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SaliganPillBadge(
                    text = preview.topicId,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    monospace = true
                )
                SaliganPillBadge(
                    text = actionLabel,
                    containerColor = badgeBg,
                    contentColor = badgeFg
                )
            }
            Text(
                text = preview.title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (incomingParts.isNotEmpty() && (!preview.targetExists || conflictMode != ImportConflictMode.SKIP)) {
                val verb = if (preview.targetExists && conflictMode == ImportConflictMode.REPLACE) "Replacing with" else "Adding"
                Text(
                    text = "$verb: ${incomingParts.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (preview.updatedScalarFields.isNotEmpty() && (!preview.targetExists || conflictMode != ImportConflictMode.SKIP)) {
                Text(
                    text = "Fields: ${preview.updatedScalarFields.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (preview.targetExists && preview.keptExistingItems.isNotEmpty()) {
                val keptLine = when (conflictMode) {
                    ImportConflictMode.MERGE_BY_TOPIC ->
                        "Keeping existing: ${preview.keptExistingItems.joinToString(", ")}"
                    ImportConflictMode.REPLACE ->
                        if (preview.replacedQuestionsCount > 0) {
                            "Will replace lesson & ${preview.replacedQuestionsCount} matching question(s)"
                        } else {
                            "Will replace existing: ${preview.keptExistingItems.joinToString(", ")}"
                        }
                    ImportConflictMode.SKIP ->
                        "Skipped to keep: ${preview.keptExistingItems.joinToString(", ")}"
                }
                Text(
                    text = keptLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ChooseSourceFolderDialog(
    fileName: String,
    initialFolder: BleptComponent,
    onConfirm: (BleptComponent) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedFolder by remember(fileName, initialFolder) { mutableStateOf(initialFolder) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Choose Folder",
                modifier = Modifier.testTag("choose_source_folder_title")
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = fileName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                BleptComponent.entries.forEach { folder ->
                    val isSelected = selectedFolder == folder
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { selectedFolder = folder }
                            .testTag("source_upload_folder_${folder.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedFolder = folder }
                            )
                            Text(
                                text = folder.folderLabel(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedFolder) },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_source_upload_folder_button")
            ) {
                Text("Upload")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ImportedSourceCard(
    source: ImportedSourceEntity,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onExtractText: (() -> Unit)? = null,
    onGenerateReviewer: (() -> Unit)? = null,
    folder: BleptComponent? = null,
    onChangeFolder: ((BleptComponent) -> Unit)? = null
) {
    val type = ImportedSourceType.fromRaw(source.sourceType)
    val typeIcon = when (type) {
        ImportedSourceType.PDF -> Icons.Filled.PictureAsPdf
        ImportedSourceType.DOCX -> Icons.Filled.Description
        ImportedSourceType.IMAGE -> Icons.Filled.Image
        ImportedSourceType.TEXT -> Icons.Filled.TextSnippet
        ImportedSourceType.JSON -> Icons.Filled.Description
    }
    val sizeLabel = if (source.fileSizeBytes >= 1024L * 1024L) {
        String.format(Locale.US, "%.1f MB", source.fileSizeBytes / (1024.0 * 1024.0))
    } else {
        String.format(Locale.US, "%.0f KB", (source.fileSizeBytes / 1024.0).coerceAtLeast(1.0))
    }
    var folderMenuExpanded by remember(source.id) { mutableStateOf(false) }

    val isStarry = LocalIsStarryNight.current
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isStarry) StarryCardSurface else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, if (isStarry) StarryCardBorder else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onOpen)
            .testTag("imported_source_card_${source.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = typeIcon,
                    contentDescription = "${type.label} file",
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SaliganPillBadge(
                            text = type.label,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (folder != null) {
                            Box {
                                SaliganPillBadge(
                                    text = folder.folderLabel(),
                                    icon = Icons.Filled.Folder,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = if (onChangeFolder != null) {
                                        Modifier
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable { folderMenuExpanded = true }
                                            .testTag("source_folder_badge_${source.id}")
                                    } else {
                                        Modifier
                                    }
                                )
                                if (onChangeFolder != null) {
                                    DropdownMenu(
                                        expanded = folderMenuExpanded,
                                        onDismissRequest = { folderMenuExpanded = false }
                                    ) {
                                        BleptComponent.entries.forEach { targetFolder ->
                                            DropdownMenuItem(
                                                text = { Text(targetFolder.folderLabel()) },
                                                onClick = {
                                                    folderMenuExpanded = false
                                                    onChangeFolder(targetFolder)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            text = sizeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = source.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = when (type) {
                        ImportedSourceType.PDF -> "${source.pageCount} page(s) • Imported ${formatRelativeDate(source.importedAt)}"
                        ImportedSourceType.DOCX, ImportedSourceType.TEXT -> {
                            val preview = source.extractedText.lineSequence().firstOrNull()?.take(60)
                            if (preview.isNullOrBlank()) "${type.label} • Imported ${formatRelativeDate(source.importedAt)}"
                            else "$preview • Imported ${formatRelativeDate(source.importedAt)}"
                        }
                        else -> "${source.extractedText} • Imported ${formatRelativeDate(source.importedAt)}"
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_imported_source_${source.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete imported source",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onOpen,
                    shape = MaterialTheme.shapes.medium,
                    colors = starryOutlinedButtonColors(),
                    border = starryOutlinedButtonBorder(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(48.dp)
                        .testTag("open_imported_source_${source.id}")
                ) {
                    Text("Open", maxLines = 1)
                }
                if (onExtractText != null && type != ImportedSourceType.JSON) {
                    FilledTonalButton(
                        onClick = onExtractText,
                        shape = MaterialTheme.shapes.medium,
                        colors = starryTonalButtonColors(),
                        border = starryTonalButtonBorder(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("extract_imported_source_${source.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TextSnippet,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Extract", maxLines = 1)
                    }
                }
                if (onGenerateReviewer != null && type != ImportedSourceType.JSON) {
                    Button(
                        onClick = onGenerateReviewer,
                        shape = MaterialTheme.shapes.medium,
                        colors = starryPrimaryButtonColors(),
                        border = starryPrimaryButtonBorder(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1.35f)
                            .height(48.dp)
                            .testTag("generate_reviewer_source_${source.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Generate reviewer", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportedSourceViewerDialog(
    source: ImportedSourceEntity,
    file: File?,
    onDismiss: () -> Unit
) {
    val type = ImportedSourceType.fromRaw(source.sourceType)
    if (type == ImportedSourceType.PDF) {
        SavedPdfViewerDialog(
            pdf = SavedPdfEntity(
                id = -source.id,
                linkedAppId = null,
                title = source.title,
                sourceUrl = "",
                fileName = source.fileName,
                pageCount = source.pageCount,
                savedAt = source.importedAt
            ),
            pdfFile = file,
            onDismiss = onDismiss
        )
        return
    }

    BackHandler(onBack = onDismiss)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = source.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${type.label} Source",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("imported_viewer_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close viewer"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                if (type == ImportedSourceType.IMAGE) {
                    val bitmapState = produceState<Bitmap?>(initialValue = null, key1 = file?.absolutePath) {
                        value = withContext(Dispatchers.IO) {
                            if (file != null && file.exists()) {
                                BitmapFactory.decodeFile(file.absolutePath)
                            } else {
                                null
                            }
                        }
                    }
                    DisposableEffect(bitmapState.value) {
                        val bmp = bitmapState.value
                        onDispose {
                            if (bmp != null && !bmp.isRecycled) {
                                bmp.recycle()
                            }
                        }
                    }
                    val bmp = bitmapState.value
                    if (bmp != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = source.title,
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Text(
                            text = "Could not load imported image.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = source.extractedText.ifBlank { "No readable text found inside this DOCX file." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PasteJsonDialog(
    onInspectJson: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var jsonText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isStarry = LocalIsStarryNight.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.DataObject,
                contentDescription = null,
                tint = if (isStarry) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Paste Lessons / Questions JSON",
                modifier = Modifier.testTag("paste_json_dialog_title")
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Paste a JSON study pack containing lessons or questions to preview and import.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            val clip = clipboardManager.getText()?.text.orEmpty()
                            if (clip.isBlank()) {
                                errorMessage = "Clipboard is empty."
                            } else {
                                jsonText = clip
                                errorMessage = null
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                        colors = starryOutlinedButtonColors(),
                        border = starryOutlinedButtonBorder(),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("paste_json_from_clipboard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentPaste,
                            contentDescription = null,
                            tint = if (isStarry) MaterialTheme.colorScheme.secondary else androidx.compose.ui.graphics.Color.Unspecified,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Paste from clipboard", maxLines = 1)
                    }
                    if (jsonText.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                jsonText = ""
                                errorMessage = null
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Clear")
                        }
                    }
                }

                OutlinedTextField(
                    value = jsonText,
                    onValueChange = {
                        jsonText = it
                        errorMessage = null
                    },
                    label = { Text("JSON content") },
                    placeholder = {
                        Text("{\n  \"lessons\": [...],\n  \"questions\": [...]\n}")
                    },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    minLines = 6,
                    maxLines = 12,
                    isError = errorMessage != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paste_json_input")
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("paste_json_error_text")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sanitized = SaliganContentImporter.sanitizeJsonInput(jsonText)
                    if (sanitized.isEmpty()) {
                        errorMessage = "Paste JSON content first."
                        return@Button
                    }
                    val parsed = runCatching { JSONTokener(sanitized).nextValue() }.getOrNull()
                    if (parsed !is JSONObject && parsed !is JSONArray) {
                        errorMessage = "Invalid JSON syntax. Make sure the text starts with { or [ and is complete."
                        return@Button
                    }
                    onInspectJson(sanitized)
                },
                shape = MaterialTheme.shapes.medium,
                colors = starryPrimaryButtonColors(),
                border = starryPrimaryButtonBorder(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("paste_json_inspect_button")
            ) {
                Text("Inspect & Import")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

