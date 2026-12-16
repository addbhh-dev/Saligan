package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ImportedQuestionEntity
import com.example.domain.importer.AuditQuestionItem
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import com.example.domain.model.ReviewStatus
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.warningAmberColor
import com.example.ui.components.warningAmberContainerColor
import com.example.ui.components.warningAmberOnContainerColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BankAuditItemDetailDialog(
    item: AuditQuestionItem,
    onDismiss: () -> Unit,
    onEditImportedQuestion: (ImportedQuestionEntity) -> Unit,
    onCloneBuiltInQuestion: (Question) -> Unit
) {
    val palette = componentAccentPalette(item.component)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (item.isImported) "Imported Question" else "Built-in Question",
                    style = MaterialTheme.typography.titleMedium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SaliganPillBadge(
                        text = item.id,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        monospace = true
                    )
                    SaliganPillBadge(
                        text = item.component.shortTitle,
                        containerColor = palette.chipContainer,
                        contentColor = palette.chipText
                    )
                    SaliganPillBadge(
                        text = item.cognitiveLevel.label,
                        containerColor = if (item.cognitiveLevel == CognitiveLevel.UNTAGGED) {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        contentColor = if (item.cognitiveLevel == CognitiveLevel.UNTAGGED) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                    val (reviewBg, reviewFg) = when (item.reviewStatus) {
                        ReviewStatus.APPROVED -> correctGreenContainerColor() to correctGreenOnContainerColor()
                        ReviewStatus.PENDING -> warningAmberContainerColor() to warningAmberOnContainerColor()
                        ReviewStatus.REJECTED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
                    }
                    SaliganPillBadge(
                        text = item.reviewStatus.label,
                        containerColor = reviewBg,
                        contentColor = reviewFg
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${item.domainTitle} • ${item.topicTitle}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.competencyCode.isNotBlank()) {
                    Text(
                        text = "Competency: ${item.competencyCode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = item.stem,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item.choices.forEachIndexed { idx, choice ->
                        val isCorrect = idx == item.correctIndex
                        val letter = ('A' + idx)
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (isCorrect) {
                                correctGreenContainerColor()
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isCorrect) correctGreenColor() else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$letter.",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isCorrect) correctGreenOnContainerColor() else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = choice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isCorrect) correctGreenOnContainerColor() else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isCorrect) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Correct choice",
                                        tint = correctGreenOnContainerColor(),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (item.rationale.isNotBlank()) {
                    Text(
                        text = "Rationale",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = item.rationale,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (item.warnings.isNotEmpty()) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = warningAmberContainerColor(),
                        border = BorderStroke(1.dp, warningAmberColor().copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = warningAmberOnContainerColor(),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Flagged checks (${item.warnings.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = warningAmberOnContainerColor()
                                )
                            }
                            item.warnings.forEach { w ->
                                Text(
                                    text = "• ${w.reason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = warningAmberOnContainerColor()
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (item.isImported && item.importedEntity != null) {
                Button(
                    onClick = {
                        onDismiss()
                        onEditImportedQuestion(item.importedEntity)
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("audit_edit_question_button")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Question")
                }
            } else if (item.builtInQuestion != null) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onCloneBuiltInQuestion(item.builtInQuestion)
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("audit_clone_question_button")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clone to Editor")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("audit_dialog_close_button")
            ) {
                Text("Close")
            }
        }
    )
}
