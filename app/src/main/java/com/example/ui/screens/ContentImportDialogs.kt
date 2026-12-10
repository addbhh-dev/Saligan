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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.ImportedSourceEntity
import com.example.data.local.ImportedSourceType
import com.example.data.local.SavedPdfEntity
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.formatRelativeDate
import com.example.ui.viewmodel.ContentImportDialogState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

@Composable
fun ContentImportPreviewDialog(
    dialogState: ContentImportDialogState,
    onSetReplaceDuplicates: (Boolean) -> Unit,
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
                                    CountPreviewRow("Duplicate IDs found", analysis.duplicateCount)
                                }
                            }
                        }

                        if (analysis.duplicateCount > 0) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "${analysis.duplicateCount} item(s) share an existing ID:",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable { onSetReplaceDuplicates(false) }
                                            .testTag("duplicate_skip_option"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = !dialogState.replaceDuplicates,
                                            onClick = { onSetReplaceDuplicates(false) }
                                        )
                                        Text("Skip existing IDs", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable { onSetReplaceDuplicates(true) }
                                            .testTag("duplicate_replace_option"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = dialogState.replaceDuplicates,
                                            onClick = { onSetReplaceDuplicates(true) }
                                        )
                                        Text("Replace existing IDs", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }

                        if (analysis.qualityWarnings.isNotEmpty()) {
                            Text(
                                text = "Quality checks (${analysis.qualityWarnings.size}). These items will still import:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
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
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
    }
    val textColor = if (isWarning) {
        MaterialTheme.colorScheme.onSecondaryContainer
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
fun ImportedSourceCard(
    source: ImportedSourceEntity,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val type = ImportedSourceType.fromRaw(source.sourceType)
    val typeIcon = when (type) {
        ImportedSourceType.PDF -> Icons.Filled.PictureAsPdf
        ImportedSourceType.DOCX -> Icons.Filled.Description
        ImportedSourceType.IMAGE -> Icons.Filled.Image
        ImportedSourceType.JSON -> Icons.Filled.Description
    }
    val sizeLabel = if (source.fileSizeBytes >= 1024L * 1024L) {
        String.format(Locale.US, "%.1f MB", source.fileSizeBytes / (1024.0 * 1024.0))
    } else {
        String.format(Locale.US, "%.0f KB", (source.fileSizeBytes / 1024.0).coerceAtLeast(1.0))
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onOpen)
            .testTag("imported_source_card_${source.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                    ImportedSourceType.DOCX -> {
                        val preview = source.extractedText.lineSequence().firstOrNull()?.take(60)
                        if (preview.isNullOrBlank()) "Document • Imported ${formatRelativeDate(source.importedAt)}"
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
            OutlinedButton(
                onClick = onOpen,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Open")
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
