package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.SaliganContentImporter
import com.example.domain.importer.SourceStudyGenerator
import com.example.domain.model.BleptComponent
import com.example.domain.model.ReviewStatus
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.warningAmberContainerColor
import com.example.ui.components.warningAmberOnContainerColor
import com.example.ui.viewmodel.ContentReviewFilter
import com.example.ui.viewmodel.SourcesUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NeedsReviewQueueDialog(
    state: SourcesUiState,
    onSelectFilter: (ContentReviewFilter) -> Unit,
    onToggleLessonSelection: (String) -> Unit,
    onToggleQuestionSelection: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onBulkApprove: () -> Unit,
    onBulkReject: () -> Unit,
    onBulkApproveAllPending: () -> Unit,
    onApproveLesson: (ImportedLessonEntity) -> Unit,
    onRejectLesson: (ImportedLessonEntity) -> Unit,
    onEditLesson: (ImportedLessonEntity) -> Unit,
    onReadLesson: (ImportedLessonEntity) -> Unit,
    onApproveQuestion: (ImportedQuestionEntity) -> Unit,
    onRejectQuestion: (ImportedQuestionEntity) -> Unit,
    onEditQuestion: (ImportedQuestionEntity) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val queueLessons = state.queueLessons
    val queueQuestions = state.queueQuestions
    val totalInView = queueLessons.size + queueQuestions.size
    val allSelected = totalInView > 0 &&
        queueLessons.all { it.id in state.selectedQueueLessonIds } &&
        queueQuestions.all { it.id in state.selectedQueueQuestionIds }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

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
                                text = "Needs-Review Queue",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${state.pendingTotalCount} pending • ${state.rejectedTotalCount} rejected",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_needs_review_queue_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close Needs-Review queue"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                )
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onBulkReject,
                                enabled = state.selectedQueueTotalCount > 0,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("queue_bulk_reject_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DoNotDisturbOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (state.selectedQueueTotalCount > 0) {
                                        "Reject (${state.selectedQueueTotalCount})"
                                    } else {
                                        "Reject"
                                    },
                                    maxLines = 1
                                )
                            }
                            Button(
                                onClick = onBulkApprove,
                                enabled = state.selectedQueueTotalCount > 0,
                                modifier = Modifier
                                    .weight(1.25f)
                                    .height(48.dp)
                                    .testTag("queue_bulk_approve_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (state.selectedQueueTotalCount > 0) {
                                        "Approve (${state.selectedQueueTotalCount})"
                                    } else {
                                        "Approve"
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ContentReviewFilter.entries.forEach { filter ->
                                val count = when (filter) {
                                    ContentReviewFilter.PENDING -> state.pendingTotalCount
                                    ContentReviewFilter.REJECTED -> state.rejectedTotalCount
                                    ContentReviewFilter.APPROVED -> state.approvedTotalCount
                                    ContentReviewFilter.ALL -> state.importedLessons.size + state.importedQuestions.size
                                }
                                FilterChip(
                                    selected = state.queueFilter == filter,
                                    onClick = { onSelectFilter(filter) },
                                    label = { Text("${filter.label} ($count)") },
                                    colors = chipColors,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("queue_filter_${filter.name.lowercase()}")
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { if (allSelected) onClearSelection() else onSelectAll() },
                                    enabled = totalInView > 0,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("queue_select_all_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SelectAll,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (allSelected) "Clear selection" else "Select all ($totalInView)")
                                }
                                if (state.pendingTotalCount > 0) {
                                    FilledTonalButton(
                                        onClick = onBulkApproveAllPending,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("queue_approve_all_pending_button")
                                    ) {
                                        Text("Approve all pending (${state.pendingTotalCount})", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    if (totalInView == 0) {
                        item {
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "No ${state.queueFilter.label.lowercase()} items",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Generated lessons and questions appear here until you approve or reject them.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (queueLessons.isNotEmpty()) {
                        item {
                            Text(
                                text = "Study Modules (${queueLessons.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(queueLessons, key = { "queue_lesson_${it.id}" }) { lesson ->
                            val status = CustomContentCodec.lessonReviewStatus(lesson)
                            val checked = lesson.id in state.selectedQueueLessonIds
                            QueueLessonReviewCard(
                                lesson = lesson,
                                status = status,
                                checked = checked,
                                onToggleSelect = { onToggleLessonSelection(lesson.id) },
                                onRead = { onReadLesson(lesson) },
                                onEdit = { onEditLesson(lesson) },
                                onApprove = { onApproveLesson(lesson) },
                                onReject = { onRejectLesson(lesson) }
                            )
                        }
                    }

                    if (queueQuestions.isNotEmpty()) {
                        item {
                            Text(
                                text = "Questions (${queueQuestions.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(queueQuestions, key = { "queue_question_${it.id}" }) { question ->
                            val status = CustomContentCodec.normalizeReviewStatus(question.reviewStatus)
                            val checked = question.id in state.selectedQueueQuestionIds
                            QueueQuestionReviewCard(
                                question = question,
                                status = status,
                                checked = checked,
                                onToggleSelect = { onToggleQuestionSelection(question.id) },
                                onEdit = { onEditQuestion(question) },
                                onApprove = { onApproveQuestion(question) },
                                onReject = { onRejectQuestion(question) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QueueLessonReviewCard(
    lesson: ImportedLessonEntity,
    status: ReviewStatus,
    checked: Boolean,
    onToggleSelect: () -> Unit,
    onRead: () -> Unit,
    onEdit: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(
            width = if (checked) 2.dp else 1.dp,
            color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("queue_lesson_card_${lesson.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { onToggleSelect() },
                    modifier = Modifier.testTag("queue_select_lesson_${lesson.id}")
                )
                Column(modifier = Modifier.weight(1f)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ReviewStatusBadge(status = status)
                        SaliganPillBadge(
                            text = lesson.subjectName.ifBlank { lesson.componentName },
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            if (lesson.summary.isNotBlank()) {
                Text(
                    text = lesson.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRead,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("queue_read_lesson_${lesson.id}")
                ) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Read", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onEdit,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("queue_edit_lesson_${lesson.id}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", maxLines = 1)
                }
                if (status != ReviewStatus.REJECTED) {
                    OutlinedButton(
                        onClick = onReject,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("queue_reject_lesson_${lesson.id}")
                    ) {
                        Text("Reject", maxLines = 1)
                    }
                }
                if (status != ReviewStatus.APPROVED) {
                    FilledTonalButton(
                        onClick = onApprove,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .testTag("queue_approve_lesson_${lesson.id}")
                    ) {
                        Text("Approve", maxLines = 1)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QueueQuestionReviewCard(
    question: ImportedQuestionEntity,
    status: ReviewStatus,
    checked: Boolean,
    onToggleSelect: () -> Unit,
    onEdit: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val choices = remember(question.choicesJson) {
        SaliganContentImporter.deserializeStringList(question.choicesJson)
    }
    val correctLetter = ('A' + question.correctIndex.coerceIn(0, 3))

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(
            width = if (checked) 2.dp else 1.dp,
            color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("queue_question_card_${question.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { onToggleSelect() },
                    modifier = Modifier.testTag("queue_select_question_${question.id}")
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ReviewStatusBadge(status = status)
                        SaliganPillBadge(
                            text = "Key: $correctLetter",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            monospace = true
                        )
                        if (question.subjectName.isNotBlank()) {
                            SaliganPillBadge(
                                text = question.subjectName,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = question.stem,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            if (choices.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    choices.forEachIndexed { idx, choice ->
                        val letter = ('A' + idx)
                        val isCorrect = idx == question.correctIndex
                        Text(
                            text = "$letter. $choice${if (isCorrect) " ✓" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCorrect) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            val reviewReason = CustomContentCodec.extractReviewReason(question.referenceHint)
            if (!reviewReason.isNullOrBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("needs_review_reason_${question.id}")
                ) {
                    Text(
                        text = "Needs Review: $reviewReason",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            val cleanEvidence = CustomContentCodec.stripReviewReason(question.referenceHint)
            if (cleanEvidence.isNotBlank()) {
                Text(
                    text = "Evidence: $cleanEvidence",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("queue_edit_question_${question.id}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", maxLines = 1)
                }
                if (status != ReviewStatus.REJECTED) {
                    OutlinedButton(
                        onClick = onReject,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("queue_reject_question_${question.id}")
                    ) {
                        Text("Reject", maxLines = 1)
                    }
                }
                if (status != ReviewStatus.APPROVED) {
                    FilledTonalButton(
                        onClick = onApprove,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1.15f)
                            .height(48.dp)
                            .testTag("queue_approve_question_${question.id}")
                    ) {
                        Text("Approve", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewStatusBadge(status: ReviewStatus) {
    val (bg, fg) = when (status) {
        ReviewStatus.APPROVED -> correctGreenContainerColor() to correctGreenOnContainerColor()
        ReviewStatus.PENDING -> warningAmberContainerColor() to warningAmberOnContainerColor()
        ReviewStatus.REJECTED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    SaliganPillBadge(
        text = status.label,
        containerColor = bg,
        contentColor = fg
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PasteSourceTextDialog(
    initialFolder: BleptComponent = BleptComponent.GENERAL_EDUCATION,
    onExtractAndPreview: (title: String, rawText: String, folder: BleptComponent) -> Unit,
    onGenerateReviewer: (title: String, rawText: String, folder: BleptComponent) -> Unit,
    onDismiss: () -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var selectedFolder by rememberSaveable(initialFolder) { mutableStateOf(initialFolder) }
    val wordCount = remember(body) { SourceStudyGenerator.countWords(body) }
    val canSubmit = body.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Paste Study Notes or Text") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Paste lecture notes, constitutional provisions, or reviewer handouts to split into pages and generate lessons and check questions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Folder",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BleptComponent.entries.forEach { folder ->
                        FilterChip(
                            selected = selectedFolder == folder,
                            onClick = { selectedFolder = folder },
                            label = { Text(folder.folderLabel()) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("paste_text_folder_${folder.name.lowercase()}")
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Source title (optional)") },
                    placeholder = { Text("e.g. Article II Constitutional Notes") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paste_text_title_input")
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Study notes / text") },
                    placeholder = { Text("Paste or type your study source text here...") },
                    minLines = 6,
                    maxLines = 12,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paste_text_body_input")
                )
                Text(
                    text = "$wordCount word(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onGenerateReviewer(title, body, selectedFolder) },
                    enabled = canSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("paste_text_generate_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Generate reviewer", maxLines = 1)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel")
                    }
                    OutlinedButton(
                        onClick = { onExtractAndPreview(title, body, selectedFolder) },
                        enabled = canSubmit,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("paste_text_extract_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TextSnippet,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Preview pages", maxLines = 1)
                    }
                }
            }
        }
    )
}
