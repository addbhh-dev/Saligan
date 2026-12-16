package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.SaliganContentImporter
import com.example.domain.model.BleptComponent
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.ui.components.LocalIsStarryNight
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.StarryCardBorder
import com.example.ui.components.StarryCardSurface
import com.example.ui.components.StarryGoldAccent
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.starryDangerOutlinedButtonBorder
import com.example.ui.components.starryDangerOutlinedButtonColors
import com.example.ui.components.starryOutlinedButtonBorder
import com.example.ui.components.starryOutlinedButtonColors
import com.example.ui.components.starryTonalButtonBorder
import com.example.ui.components.starryTonalButtonColors
import com.example.ui.viewmodel.ImportedContentDeleteTarget

@Composable
fun ImportedStudyContentHeaderCard(
    lessonsCount: Int,
    questionsCount: Int,
    onImportContentJson: () -> Unit,
    onNewQuestion: () -> Unit,
    onNewModule: () -> Unit,
    pendingCount: Int = 0,
    rejectedCount: Int = 0,
    onOpenNeedsReviewQueue: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("imported_study_content_section")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Imported Study Content",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (lessonsCount > 0 || questionsCount > 0) {
                    SaliganPillBadge(
                        text = "$lessonsCount modules • $questionsCount Qs",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        monospace = true
                    )
                }
            }

            OutlinedButton(
                onClick = onImportContentJson,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sources_import_content_json_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.DataObject,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Import lessons/questions (JSON)",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNewQuestion,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sources_new_question_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New question", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(
                    onClick = onNewModule,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sources_new_module_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New module", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            if (onOpenNeedsReviewQueue != null && (lessonsCount > 0 || questionsCount > 0 || pendingCount > 0 || rejectedCount > 0)) {
                val queueBadgeText = buildString {
                    append("Needs-Review Queue")
                    if (pendingCount > 0 || rejectedCount > 0) {
                        append(" (")
                        val parts = buildList {
                            if (pendingCount > 0) add("$pendingCount pending")
                            if (rejectedCount > 0) add("$rejectedCount rejected")
                        }
                        append(parts.joinToString(" • "))
                        append(")")
                    }
                }
                FilledTonalButton(
                    onClick = onOpenNeedsReviewQueue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sources_open_needs_review_queue_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FactCheck,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = queueBadgeText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (lessonsCount == 0 && questionsCount == 0) {
                Text(
                    text = "Import a JSON reviewer pack or create your own modules and questions here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApprovedLessonStudyCard(
    lesson: ImportedLessonEntity,
    linkedQuestionsCount: Int,
    onRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val component = remember(lesson.domainId, lesson.componentName) {
        SaliganContentCatalog.findDomain(lesson.domainId)?.component ?: when {
            "gen" in lesson.componentName.lowercase() -> BleptComponent.GENERAL_EDUCATION
            "prof" in lesson.componentName.lowercase() -> BleptComponent.PROFESSIONAL_EDUCATION
            else -> BleptComponent.SOCIAL_STUDIES
        }
    }

    val isStarry = LocalIsStarryNight.current
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isStarry) StarryCardSurface else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, if (isStarry) StarryCardBorder else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onRead)
            .testTag("study_lesson_card_${lesson.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SaliganPillBadge(
                    text = lesson.subjectName.ifBlank { component.shortTitle },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                if (linkedQuestionsCount > 0) {
                    SaliganPillBadge(
                        text = "$linkedQuestionsCount Qs",
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        monospace = true
                    )
                }
                SaliganPillBadge(
                    text = "${lesson.estimatedMinutes} min",
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    monospace = true
                )
            }

            Text(
                text = lesson.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (lesson.summary.isNotBlank()) {
                Text(
                    text = lesson.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImportedLessonContentCard(
    lesson: ImportedLessonEntity,
    linkedQuestionsCount: Int,
    onRead: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onApprove: (() -> Unit)? = null,
    onReject: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val component = remember(lesson.domainId, lesson.componentName) {
        SaliganContentCatalog.findDomain(lesson.domainId)?.component ?: when {
            "gen" in lesson.componentName.lowercase() -> BleptComponent.GENERAL_EDUCATION
            "prof" in lesson.componentName.lowercase() -> BleptComponent.PROFESSIONAL_EDUCATION
            else -> BleptComponent.SOCIAL_STUDIES
        }
    }
    val palette = componentAccentPalette(component)
    val reviewStatus = remember(lesson.id, lesson.richContentJson) {
        CustomContentCodec.lessonReviewStatus(lesson)
    }

    val isStarry = LocalIsStarryNight.current
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isStarry) StarryCardSurface else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, if (isStarry) StarryCardBorder else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onRead)
            .testTag("imported_lesson_card_${lesson.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SaliganPillBadge(
                    text = lesson.subjectName.ifBlank { component.shortTitle },
                    containerColor = palette.chipContainer,
                    contentColor = palette.chipText,
                    borderColor = palette.border.copy(alpha = 0.45f)
                )
                SaliganPillBadge(
                    text = "$linkedQuestionsCount check Qs",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    monospace = true
                )
                SaliganPillBadge(
                    text = "${lesson.estimatedMinutes} min",
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    monospace = true
                )
                if (reviewStatus != ReviewStatus.APPROVED) {
                    ReviewStatusBadge(status = reviewStatus)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${lesson.componentName} • ${lesson.subjectName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }



            FilledTonalButton(
                onClick = onRead,
                shape = MaterialTheme.shapes.medium,
                colors = starryTonalButtonColors(),
                border = starryTonalButtonBorder(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("read_lesson_${lesson.id}")
            ) {
                Icon(
                    Icons.Filled.MenuBook,
                    contentDescription = null,
                    tint = if (isStarry) MaterialTheme.colorScheme.secondary else androidx.compose.ui.graphics.Color.Unspecified,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Read", maxLines = 1)
            }

            if (reviewStatus != ReviewStatus.APPROVED && (onApprove != null || (reviewStatus != ReviewStatus.REJECTED && onReject != null))) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (reviewStatus != ReviewStatus.REJECTED && onReject != null) {
                        OutlinedButton(
                            onClick = onReject,
                            shape = MaterialTheme.shapes.medium,
                            colors = starryDangerOutlinedButtonColors(),
                            border = starryDangerOutlinedButtonBorder(),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reject_lesson_${lesson.id}")
                        ) {
                            Text("Reject", maxLines = 1)
                        }
                    }
                    if (onApprove != null) {
                        FilledTonalButton(
                            onClick = onApprove,
                            shape = MaterialTheme.shapes.medium,
                            colors = starryTonalButtonColors(),
                            border = starryTonalButtonBorder(),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("approve_lesson_${lesson.id}")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Approve module", maxLines = 1)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = MaterialTheme.shapes.medium,
                    colors = starryOutlinedButtonColors(),
                    border = starryOutlinedButtonBorder(),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("edit_lesson_${lesson.id}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onDuplicate,
                    shape = MaterialTheme.shapes.medium,
                    colors = starryOutlinedButtonColors(),
                    border = starryOutlinedButtonBorder(),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("duplicate_lesson_${lesson.id}")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Duplicate", maxLines = 1)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_lesson_${lesson.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete module",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImportedQuestionContentCard(
    question: ImportedQuestionEntity,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onApprove: (() -> Unit)? = null,
    onReject: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val component = remember(question.domainId, question.componentName) {
        SaliganContentCatalog.findDomain(question.domainId)?.component ?: when {
            "gen" in question.componentName.lowercase() -> BleptComponent.GENERAL_EDUCATION
            "prof" in question.componentName.lowercase() -> BleptComponent.PROFESSIONAL_EDUCATION
            else -> BleptComponent.SOCIAL_STUDIES
        }
    }
    val palette = componentAccentPalette(component)
    val difficultyLabel = remember(question.difficulty) {
        runCatching { QuestionDifficulty.valueOf(question.difficulty).label }
            .getOrDefault("Analytical")
    }
    val correctLetter = ('A' + question.correctIndex.coerceIn(0, 3))
    val choicesCount = remember(question.choicesJson) {
        SaliganContentImporter.deserializeStringList(question.choicesJson).size
    }
    val cognitiveLevel = remember(question.cognitiveLevel) {
        CustomContentCodec.normalizeCognitiveLevel(question.cognitiveLevel)
    }
    val reviewStatus = remember(question.reviewStatus) {
        CustomContentCodec.normalizeReviewStatus(question.reviewStatus)
    }
    val competencyCode = remember(question.competencyCode) {
        CustomContentCodec.normalizeCompetencyCode(question.competencyCode)
    }

    val isStarry = LocalIsStarryNight.current
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isStarry) StarryCardSurface else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, if (isStarry) StarryCardBorder else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("imported_question_card_${question.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SaliganPillBadge(
                    text = question.subjectName.ifBlank { component.shortTitle },
                    containerColor = palette.chipContainer,
                    contentColor = palette.chipText,
                    borderColor = palette.border.copy(alpha = 0.45f)
                )
                SaliganPillBadge(
                    text = "Key: $correctLetter ($choicesCount choices)",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    monospace = true
                )
                SaliganPillBadge(
                    text = difficultyLabel,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (cognitiveLevel != CognitiveLevel.UNTAGGED) {
                    SaliganPillBadge(
                        text = cognitiveLevel.label,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (competencyCode.isNotBlank()) {
                    SaliganPillBadge(
                        text = competencyCode,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        monospace = true
                    )
                }
                if (reviewStatus != ReviewStatus.APPROVED) {
                    ReviewStatusBadge(status = reviewStatus)
                }
            }

            Text(
                text = question.stem,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (question.tosTopic.isNotBlank()) {
                Text(
                    text = "Topic: ${question.tosTopic}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (reviewStatus != ReviewStatus.APPROVED && (onApprove != null || (reviewStatus != ReviewStatus.REJECTED && onReject != null))) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (reviewStatus != ReviewStatus.REJECTED && onReject != null) {
                        OutlinedButton(
                            onClick = onReject,
                            shape = MaterialTheme.shapes.medium,
                            colors = starryDangerOutlinedButtonColors(),
                            border = starryDangerOutlinedButtonBorder(),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reject_question_${question.id}")
                        ) {
                            Text("Reject", maxLines = 1)
                        }
                    }
                    if (onApprove != null) {
                        FilledTonalButton(
                            onClick = onApprove,
                            shape = MaterialTheme.shapes.medium,
                            colors = starryTonalButtonColors(),
                            border = starryTonalButtonBorder(),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("approve_question_${question.id}")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Approve", maxLines = 1)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = MaterialTheme.shapes.medium,
                    colors = starryOutlinedButtonColors(),
                    border = starryOutlinedButtonBorder(),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("edit_question_${question.id}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onDuplicate,
                    shape = MaterialTheme.shapes.medium,
                    colors = starryOutlinedButtonColors(),
                    border = starryOutlinedButtonBorder(),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("duplicate_question_${question.id}")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Duplicate", maxLines = 1)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_question_${question.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete question",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun ConfirmDeleteImportedContentDialog(
    target: ImportedContentDeleteTarget,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val title = when (target) {
        is ImportedContentDeleteTarget.Question -> "Delete question?"
        is ImportedContentDeleteTarget.Lesson -> "Delete study module?"
    }
    val message = when (target) {
        is ImportedContentDeleteTarget.Question ->
            "Are you sure you want to delete this question?\n\n\"${target.entity.stem.take(120)}\""
        is ImportedContentDeleteTarget.Lesson -> {
            val linkNote = if (target.linkedQuestionsCount > 0) {
                " (${target.linkedQuestionsCount} linked question(s) will remain in your question bank.)"
            } else {
                ""
            }
            "Are you sure you want to delete \"${target.entity.title}\"?$linkNote"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_delete_imported_content_button")
            ) {
                Text("Delete")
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
