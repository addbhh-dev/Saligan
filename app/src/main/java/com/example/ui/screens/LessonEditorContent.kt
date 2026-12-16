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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.content.SaliganContentCatalog
import com.example.domain.importer.ImportSkippedItem
import com.example.domain.model.BleptComponent
import com.example.domain.model.ReviewStatus
import com.example.domain.model.SyllabusDomain
import com.example.ui.components.SaliganPillBadge
import com.example.ui.viewmodel.CustomContentViewModel
import com.example.ui.viewmodel.LessonDraftState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LessonEditorContent(
    draft: LessonDraftState,
    linkedQuestionsCount: Int,
    liveWarnings: List<ImportSkippedItem>,
    customContentRevision: Int,
    viewModel: CustomContentViewModel,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val domainsForComp = remember(draft.component, customContentRevision) {
        SaliganContentCatalog.domainsForComponent(draft.component)
    }
    val selectedDomain: SyllabusDomain = remember(draft.domainId, domainsForComp, customContentRevision) {
        SaliganContentCatalog.findDomain(draft.domainId) ?: domainsForComp.first()
    }
    val builtInTopics = remember { SaliganContentCatalog.builtInTopics }
    val selectedUpgradeTopic = remember(draft.upgradesTopicId, builtInTopics) {
        builtInTopics.firstOrNull { it.id == draft.upgradesTopicId }
    }
    var domainMenuExpanded by remember { mutableStateOf(false) }
    var upgradeMenuExpanded by remember { mutableStateOf(false) }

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
        // Basic Info & TOS Placement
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
                        text = "Module Details & TOS Placement",
                        style = MaterialTheme.typography.titleMedium
                    )

                    OutlinedTextField(
                        value = draft.title,
                        onValueChange = viewModel::updateLessonTitle,
                        label = { Text("Module Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_title_input")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BleptComponent.entries.forEach { comp ->
                            FilterChip(
                                selected = draft.component == comp,
                                onClick = { viewModel.updateLessonComponent(comp) },
                                label = { Text(comp.shortTitle) },
                                colors = chipColors,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("lesson_component_chip_${comp.name.lowercase()}")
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
                                .testTag("lesson_domain_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = domainMenuExpanded,
                            onDismissRequest = { domainMenuExpanded = false }
                        ) {
                            domainsForComp.forEach { domain ->
                                DropdownMenuItem(
                                    text = { Text("${domain.code}: ${domain.shortTitle}") },
                                    onClick = {
                                        viewModel.selectLessonDomain(domain)
                                        domainMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = draft.tosTopic,
                        onValueChange = viewModel::updateLessonTosTopic,
                        label = { Text("TOS Topic (optional, defaults to title)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_tos_topic_input")
                    )

                    OutlinedTextField(
                        value = draft.summary,
                        onValueChange = viewModel::updateLessonSummary,
                        label = { Text("Short summary") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_summary_input")
                    )

                    OutlinedTextField(
                        value = draft.overview,
                        onValueChange = viewModel::updateLessonOverview,
                        label = { Text("Overview") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_overview_input")
                    )

                    ExposedDropdownMenuBox(
                        expanded = upgradeMenuExpanded,
                        onExpandedChange = { upgradeMenuExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedUpgradeTopic?.let { "${it.code}: ${it.title}" }
                                ?: "None (standalone custom module)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Upgrades Built-in Topic (optional)") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = upgradeMenuExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("lesson_upgrade_topic_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = upgradeMenuExpanded,
                            onDismissRequest = { upgradeMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("None (standalone custom module)") },
                                onClick = {
                                    viewModel.updateLessonUpgradesTopicId("")
                                    upgradeMenuExpanded = false
                                }
                            )
                            builtInTopics.forEach { bTopic ->
                                DropdownMenuItem(
                                    text = { Text("${bTopic.code}: ${bTopic.title}") },
                                    onClick = {
                                        viewModel.updateLessonUpgradesTopicId(bTopic.id)
                                        upgradeMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Estimated study time",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = { viewModel.updateLessonEstimatedMinutes(draft.estimatedMinutes - 5) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("lesson_minutes_minus")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease minutes")
                            }
                            SaliganPillBadge(
                                text = "${draft.estimatedMinutes} min",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                monospace = true
                            )
                            IconButton(
                                onClick = { viewModel.updateLessonEstimatedMinutes(draft.estimatedMinutes + 5) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("lesson_minutes_plus")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase minutes")
                            }
                        }
                    }
                }
            }
        }

        // Rich Lesson Sections: Hook, Objectives, Define/Explain/Discuss/Synthesize, Myths, Traps, Key Points
        item {
            RichHookAndObjectivesEditorCard(
                hook = draft.hook,
                objectives = draft.objectives,
                viewModel = viewModel
            )
        }

        item {
            RichTypedSectionsEditorCard(
                richSections = draft.richSections,
                viewModel = viewModel
            )
        }

        item {
            RichMythsEditorCard(
                myths = draft.myths,
                viewModel = viewModel
            )
        }

        item {
            RichTrapsEditorCard(
                traps = draft.traps,
                viewModel = viewModel
            )
        }

        item {
            RichKeyPointsEditorCard(
                keyPoints = draft.keyPoints,
                viewModel = viewModel
            )
        }

        // Study Sections (Pre-filled with Key ideas, Classroom application, Commonly confused with)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lesson Sections (${draft.sections.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(
                            onClick = viewModel::addLessonSection,
                            modifier = Modifier.testTag("lesson_add_section_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Add section")
                        }
                    }

                    draft.sections.forEachIndexed { secIndex, section ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                    OutlinedTextField(
                                        value = section.heading,
                                        onValueChange = { viewModel.updateLessonSectionHeading(secIndex, it) },
                                        label = { Text("Section heading") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("lesson_section_heading_$secIndex")
                                    )
                                    if (draft.sections.size > 1) {
                                        IconButton(
                                            onClick = { viewModel.removeLessonSection(secIndex) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Remove section",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }

                                section.bulletPoints.forEachIndexed { bIndex, bullet ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = bullet,
                                            onValueChange = {
                                                viewModel.updateLessonSectionBullet(secIndex, bIndex, it)
                                            },
                                            label = { Text("Bullet point ${bIndex + 1}") },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("lesson_section_${secIndex}_bullet_$bIndex")
                                        )
                                        IconButton(
                                            onClick = { viewModel.removeLessonSectionBullet(secIndex, bIndex) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Remove bullet point",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                TextButton(
                                    onClick = { viewModel.addLessonSectionBullet(secIndex) },
                                    modifier = Modifier.testTag("lesson_add_bullet_$secIndex")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Add bullet point")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Key Terms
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Key Terms (${draft.keyTerms.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(
                            onClick = viewModel::addLessonKeyTerm,
                            modifier = Modifier.testTag("lesson_add_key_term_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Add term")
                        }
                    }

                    if (draft.keyTerms.isEmpty()) {
                        Text(
                            text = "No key terms yet. Add vocabulary or concepts for flashcards.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        draft.keyTerms.forEachIndexed { idx, kt ->
                            if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = kt.term,
                                        onValueChange = { viewModel.updateLessonKeyTerm(idx, it, kt.definition) },
                                        label = { Text("Term ${idx + 1}") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("lesson_key_term_$idx")
                                    )
                                    IconButton(
                                        onClick = { viewModel.removeLessonKeyTerm(idx) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Remove key term",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = kt.definition,
                                    onValueChange = { viewModel.updateLessonKeyTerm(idx, kt.term, it) },
                                    label = { Text("Definition") },
                                    minLines = 2,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("lesson_key_def_$idx")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Board Tips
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Board Tips (${draft.boardTips.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(
                            onClick = viewModel::addLessonBoardTip,
                            modifier = Modifier.testTag("lesson_add_board_tip_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Add tip")
                        }
                    }

                    if (draft.boardTips.isEmpty()) {
                        Text(
                            text = "No board tips yet. Add exam pointers or common traps.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        draft.boardTips.forEachIndexed { idx, tip ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = tip,
                                    onValueChange = { viewModel.updateLessonBoardTip(idx, it) },
                                    label = { Text("Board tip ${idx + 1}") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("lesson_board_tip_$idx")
                                )
                                IconButton(
                                    onClick = { viewModel.removeLessonBoardTip(idx) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Remove board tip",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Check Questions + "Add check question"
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Check Questions",
                            style = MaterialTheme.typography.titleMedium
                        )
                        SaliganPillBadge(
                            text = "$linkedQuestionsCount linked",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            monospace = true,
                            modifier = Modifier.testTag("lesson_linked_questions_count")
                        )
                    }
                    Text(
                        text = "At least 3 linked check questions are recommended for each module.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalButton(
                        onClick = viewModel::addCheckQuestionFromLessonEditor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("lesson_add_check_question_button")
                    ) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Add check question")
                    }
                }
            }
        }

        // Live Quality Checks (non-blocking)
        item {
            LiveQualityWarningsCard(
                warnings = liveWarnings,
                extraBadgeText = "$linkedQuestionsCount check Qs",
                modifier = Modifier.testTag("lesson_live_quality_card")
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

        // Review Status
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Review Status",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Only Approved modules appear in your live Syllabus.",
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
                                onClick = { viewModel.updateLessonReviewStatus(status) },
                                label = { Text(status.label) },
                                colors = chipColors,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("lesson_review_status_${status.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (draft.reviewStatus != ReviewStatus.APPROVED) {
                    Button(
                        onClick = viewModel::saveAndApproveLessonDraft,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_and_approve_lesson_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Approve & Save Module")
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
                            .testTag("save_lesson_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(if (draft.isNew) "Save Module" else "Update Module")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
