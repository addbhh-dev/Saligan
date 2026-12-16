package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.domain.importer.CustomContentCodec
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.SaliganContentCatalog
import com.example.domain.importer.ImportSkippedItem
import com.example.domain.model.BleptComponent
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.correctGreenColor
import com.example.ui.components.warningAmberColor
import com.example.ui.components.warningAmberContainerColor
import com.example.ui.components.warningAmberOnContainerColor
import com.example.ui.viewmodel.QuestionDraftState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuestionEditorContent(
    draft: QuestionDraftState,
    liveWarnings: List<ImportSkippedItem>,
    customContentRevision: Int,
    onSelectComponent: (BleptComponent) -> Unit,
    onSelectDomain: (SyllabusDomain) -> Unit,
    onSelectSyllabusTopic: (SyllabusTopic) -> Unit,
    onSubjectNameChange: (String) -> Unit,
    onTosTopicChange: (String) -> Unit,
    onCompetencyCodeChange: (String) -> Unit,
    onSelectCognitiveLevel: (CognitiveLevel) -> Unit,
    onSelectReviewStatus: (ReviewStatus) -> Unit,
    onStemChange: (String) -> Unit,
    onChoiceChange: (Int, String) -> Unit,
    onSelectCorrectIndex: (Int) -> Unit,
    onRationaleChange: (Int, String) -> Unit,
    onSelectDifficulty: (QuestionDifficulty) -> Unit,
    onReferenceHintChange: (String) -> Unit,
    onSave: () -> Unit,
    onSaveAndApprove: (() -> Unit)? = null,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val domainsForComp = remember(draft.component, customContentRevision) {
        SaliganContentCatalog.domainsForComponent(draft.component)
    }
    val selectedDomain = remember(draft.domainId, domainsForComp, customContentRevision) {
        SaliganContentCatalog.findDomain(draft.domainId) ?: domainsForComp.first()
    }
    val topicsForDomain = remember(selectedDomain.id, customContentRevision) {
        selectedDomain.topics
    }

    var domainMenuExpanded by remember { mutableStateOf(false) }
    var topicMenuExpanded by remember { mutableStateOf(false) }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (draft.returnToLessonEditor) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null
                        )
                        Text(
                            text = "Adding check question linked to \"${draft.tosTopic}\". Save to return to your study module.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        val reviewIssue = CustomContentCodec.extractReviewReason(draft.referenceHint)
        if (!reviewIssue.isNullOrBlank()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_needs_review_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Flagged During AI Review",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = reviewIssue,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // TOS Component & Syllabus Mapping
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "TOS Classification",
                        style = MaterialTheme.typography.titleMedium
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BleptComponent.entries.forEach { comp ->
                            FilterChip(
                                selected = draft.component == comp,
                                onClick = { onSelectComponent(comp) },
                                label = { Text(comp.shortTitle) },
                                colors = chipColors,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("question_component_chip_${comp.name.lowercase()}")
                            )
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = domainMenuExpanded,
                        onExpandedChange = { domainMenuExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = "${selectedDomain.code}: ${selectedDomain.shortTitle}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("TOS Domain / Subject") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = domainMenuExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("question_domain_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = domainMenuExpanded,
                            onDismissRequest = { domainMenuExpanded = false }
                        ) {
                            domainsForComp.forEach { domain ->
                                DropdownMenuItem(
                                    text = { Text("${domain.code}: ${domain.shortTitle}") },
                                    onClick = {
                                        onSelectDomain(domain)
                                        domainMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = topicMenuExpanded,
                        onExpandedChange = { topicMenuExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = topicsForDomain.firstOrNull { it.id == draft.topicId }?.title
                                ?: draft.tosTopic.ifBlank {
                                    if (topicsForDomain.isEmpty()) "No built-in topics yet — enter label below" else "Pick from syllabus"
                                },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Syllabus Subject / Topic") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = topicMenuExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("question_topic_picker")
                        )
                        ExposedDropdownMenu(
                            expanded = topicMenuExpanded,
                            onDismissRequest = { topicMenuExpanded = false }
                        ) {
                            if (topicsForDomain.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("No built-in topics in this domain yet") },
                                    enabled = false,
                                    onClick = { topicMenuExpanded = false }
                                )
                            } else {
                                topicsForDomain.forEach { topic ->
                                    DropdownMenuItem(
                                        text = { Text("${topic.code} • ${topic.title}") },
                                        onClick = {
                                            onSelectSyllabusTopic(topic)
                                            topicMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = draft.tosTopic,
                        onValueChange = onTosTopicChange,
                        label = { Text("TOS Topic label") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("question_tos_topic_input")
                    )

                    OutlinedTextField(
                        value = draft.competencyCode,
                        onValueChange = onCompetencyCodeChange,
                        label = { Text("TOS Competency Code") },
                        placeholder = { Text("e.g. SS-HIS-1.1 or GE-02") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("question_competency_code_input")
                    )
                }
            }
        }

        // Stem
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Question Stem",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = draft.stem,
                        onValueChange = onStemChange,
                        label = { Text("Enter the question or scenario") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("question_stem_input")
                    )
                }
            }
        }

        // Choices A-D + Correct Answer + Per-Choice Rationales
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Choices, Correct Answer & Rationales",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Tap the radio button to mark the correct choice (A–D). Add one rationale per choice.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    (0 until 4).forEach { idx ->
                        val letter = ('A' + idx)
                        val isCorrect = draft.correctIndex == idx
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (isCorrect) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = if (isCorrect) 1.5.dp else 1.dp,
                                color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RadioButton(
                                        selected = isCorrect,
                                        onClick = { onSelectCorrectIndex(idx) },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("question_correct_radio_$letter")
                                    )
                                    Text(
                                        text = if (isCorrect) "Choice $letter (Correct Answer)" else "Choice $letter",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                OutlinedTextField(
                                    value = draft.choices.getOrElse(idx) { "" },
                                    onValueChange = { onChoiceChange(idx, it) },
                                    label = { Text("Option $letter text") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("question_choice_input_$letter")
                                )
                                OutlinedTextField(
                                    value = draft.rationales.getOrElse(idx) { "" },
                                    onValueChange = { onRationaleChange(idx, it) },
                                    label = {
                                        Text(
                                            if (isCorrect) "[$letter - Correct] Rationale"
                                            else "[$letter] Why option $letter is incorrect"
                                        )
                                    },
                                    minLines = 2,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("question_rationale_input_$letter")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Difficulty & Reference Hint
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Difficulty & Reference",
                        style = MaterialTheme.typography.titleMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuestionDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = draft.difficulty == diff,
                                onClick = { onSelectDifficulty(diff) },
                                label = { Text(diff.label) },
                                colors = chipColors,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("question_difficulty_${diff.name.lowercase()}")
                            )
                        }
                    }
                    Text(
                        text = "Cognitive Level (Bloom's Taxonomy)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CognitiveLevel.entries.forEach { level ->
                            FilterChip(
                                selected = draft.cognitiveLevel == level,
                                onClick = { onSelectCognitiveLevel(level) },
                                label = { Text(level.label) },
                                colors = chipColors,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("question_cognitive_${level.name.lowercase()}")
                            )
                        }
                    }

                    Text(
                        text = "Review Status",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Only Approved items appear in drills, quizzes, and mock exams.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReviewStatus.entries.forEach { status ->
                            FilterChip(
                                selected = draft.reviewStatus == status,
                                onClick = { onSelectReviewStatus(status) },
                                label = { Text(status.label) },
                                colors = chipColors,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("question_review_status_${status.name.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = draft.referenceHint,
                        onValueChange = onReferenceHintChange,
                        label = { Text("Reference hint (book, law, syllabus code)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("question_reference_input")
                    )
                }
            }
        }

        // Live Quality Checks (non-blocking)
        item {
            LiveQualityWarningsCard(
                warnings = liveWarnings,
                modifier = Modifier.testTag("question_live_quality_card")
            )
        }

        if (draft.validationError != null) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = draft.validationError,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (draft.reviewStatus != ReviewStatus.APPROVED && onSaveAndApprove != null) {
                    Button(
                        onClick = onSaveAndApprove,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_and_approve_question_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Approve & Save Question")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = onSave,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(50.dp)
                            .testTag("save_question_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(if (draft.editingId != null) "Update Question" else "Save Question")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun LiveQualityWarningsCard(
    warnings: List<ImportSkippedItem>,
    extraBadgeText: String? = null,
    modifier: Modifier = Modifier
) {
    val hasWarnings = warnings.isNotEmpty()
    val amber = warningAmberColor()
    val amberContainer = warningAmberContainerColor()
    val amberOnContainer = warningAmberOnContainerColor()
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (hasWarnings) {
                amberContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (hasWarnings) amber.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (hasWarnings) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (hasWarnings) amber else correctGreenColor(),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (hasWarnings) {
                            "Quality checks (${warnings.size})"
                        } else {
                            "Quality checks passed"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = if (hasWarnings) amberOnContainer else MaterialTheme.colorScheme.onSurface
                    )
                }
                if (extraBadgeText != null) {
                    SaliganPillBadge(
                        text = extraBadgeText,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        monospace = true
                    )
                }
            }

            if (hasWarnings) {
                Text(
                    text = "Suggestions to strengthen board readiness (you can still save anyway):",
                    style = MaterialTheme.typography.bodySmall,
                    color = amberOnContainer.copy(alpha = 0.9f)
                )
                warnings.forEach { warning ->
                    Text(
                        text = "• ${warning.reason}",
                        style = MaterialTheme.typography.bodySmall,
                        color = amberOnContainer
                    )
                }
            } else {
                Text(
                    text = "Meets all Saligan quality guidelines.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
