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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.MythFactItem
import com.example.domain.model.RichSectionType
import com.example.domain.model.SituationalTrap
import com.example.ui.viewmodel.CustomContentViewModel
import com.example.ui.viewmodel.RichLessonSectionDraft

@Composable
fun RichHookAndObjectivesEditorCard(
    hook: String,
    objectives: List<String>,
    viewModel: CustomContentViewModel
) {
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
                text = "Rich Lesson Opening (Hook & Objectives)",
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
                value = hook,
                onValueChange = viewModel::updateLessonHook,
                label = { Text("Opening hook (question or classroom scenario)") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lesson_rich_hook_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Learning Objectives (${objectives.size})",
                    style = MaterialTheme.typography.titleSmall
                )
                TextButton(
                    onClick = viewModel::addLessonObjective,
                    modifier = Modifier.testTag("lesson_add_objective_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Add objective")
                }
            }

            if (objectives.isEmpty()) {
                Text(
                    text = "Add 2-4 TOS competency objectives for the interactive top checklist.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                objectives.forEachIndexed { idx, obj ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = obj,
                            onValueChange = { viewModel.updateLessonObjective(idx, it) },
                            label = { Text("Objective ${idx + 1}") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lesson_objective_$idx")
                        )
                        IconButton(
                            onClick = { viewModel.removeLessonObjective(idx) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Remove objective",
                                tint = MaterialTheme.colorScheme.error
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
fun RichTypedSectionsEditorCard(
    richSections: List<RichLessonSectionDraft>,
    viewModel: CustomContentViewModel
) {
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Typed Reading Sections (${richSections.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(
                    onClick = { viewModel.addRichSection() },
                    modifier = Modifier.testTag("lesson_add_rich_section_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Add part")
                }
            }

            OutlinedButton(
                onClick = viewModel::prefillFourPartRichSections,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("lesson_prefill_4part_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("Add missing Define / Explain / Discuss / Synthesize parts")
            }

            if (richSections.isEmpty()) {
                Text(
                    text = "Use the 4-part flow (Define, Explain, Discuss, Synthesize) with short paragraphs, optional examples, and quick checks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                richSections.forEachIndexed { secIndex, sec ->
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
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Part ${secIndex + 1}: ${sec.type.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(
                                    onClick = { viewModel.removeRichSection(secIndex) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Remove typed section",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RichSectionType.entries.forEach { type ->
                                    FilterChip(
                                        selected = sec.type == type,
                                        onClick = { viewModel.updateRichSectionType(secIndex, type) },
                                        label = { Text(type.name) },
                                        colors = chipColors,
                                        modifier = Modifier
                                            .height(44.dp)
                                            .testTag("lesson_rich_sec_${secIndex}_type_${type.name.lowercase()}")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = sec.heading,
                                onValueChange = { viewModel.updateRichSectionHeading(secIndex, it) },
                                label = { Text("Section heading") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lesson_rich_sec_heading_$secIndex")
                            )

                            sec.paragraphs.forEachIndexed { pIndex, paragraph ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = paragraph,
                                        onValueChange = {
                                            viewModel.updateRichSectionParagraph(secIndex, pIndex, it)
                                        },
                                        label = { Text("Paragraph ${pIndex + 1}") },
                                        minLines = 2,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("lesson_rich_sec_${secIndex}_para_$pIndex")
                                    )
                                    IconButton(
                                        onClick = { viewModel.removeRichSectionParagraph(secIndex, pIndex) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Remove paragraph",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            TextButton(
                                onClick = { viewModel.addRichSectionParagraph(secIndex) },
                                modifier = Modifier.testTag("lesson_rich_sec_add_para_$secIndex")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Add paragraph")
                            }

                            OutlinedTextField(
                                value = sec.example,
                                onValueChange = { viewModel.updateRichSectionExample(secIndex, it) },
                                label = { Text("Worked or classroom example (optional)") },
                                minLines = 2,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lesson_rich_sec_example_$secIndex")
                            )

                            OutlinedTextField(
                                value = sec.quickCheckQuestion,
                                onValueChange = {
                                    viewModel.updateRichSectionQuickCheck(secIndex, it, sec.quickCheckAnswer)
                                },
                                label = { Text("Quick check question (optional)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lesson_rich_sec_qc_q_$secIndex")
                            )
                            OutlinedTextField(
                                value = sec.quickCheckAnswer,
                                onValueChange = {
                                    viewModel.updateRichSectionQuickCheck(secIndex, sec.quickCheckQuestion, it)
                                },
                                label = { Text("Quick check answer (optional)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lesson_rich_sec_qc_a_$secIndex")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RichMythsEditorCard(
    myths: List<MythFactItem>,
    viewModel: CustomContentViewModel
) {
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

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
                    text = "Myth or Fact (${myths.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(
                    onClick = viewModel::addLessonMyth,
                    modifier = Modifier.testTag("lesson_add_myth_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Add item")
                }
            }

            if (myths.isEmpty()) {
                Text(
                    text = "Add at least 3 Myth or Fact statements to test common misconceptions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                myths.forEachIndexed { idx, myth ->
                    if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = myth.isMyth,
                                    onClick = { viewModel.updateLessonMyth(idx, myth.statement, true, myth.explanation) },
                                    label = { Text("Myth") },
                                    colors = chipColors,
                                    modifier = Modifier.height(44.dp)
                                )
                                FilterChip(
                                    selected = !myth.isMyth,
                                    onClick = { viewModel.updateLessonMyth(idx, myth.statement, false, myth.explanation) },
                                    label = { Text("Fact") },
                                    colors = chipColors,
                                    modifier = Modifier.height(44.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.removeLessonMyth(idx) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Remove myth item",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        OutlinedTextField(
                            value = myth.statement,
                            onValueChange = { viewModel.updateLessonMyth(idx, it, myth.isMyth, myth.explanation) },
                            label = { Text("Statement ${idx + 1}") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_myth_statement_$idx")
                        )
                        OutlinedTextField(
                            value = myth.explanation,
                            onValueChange = { viewModel.updateLessonMyth(idx, myth.statement, myth.isMyth, it) },
                            label = { Text("Explanation") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_myth_explanation_$idx")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RichTrapsEditorCard(
    traps: List<SituationalTrap>,
    viewModel: CustomContentViewModel
) {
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
                    text = "Situational Traps (${traps.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(
                    onClick = viewModel::addLessonTrap,
                    modifier = Modifier.testTag("lesson_add_trap_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Add trap")
                }
            }

            if (traps.isEmpty()) {
                Text(
                    text = "Add at least 2 situational exam traps showing tempting wrong choices and cues.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                traps.forEachIndexed { idx, trap ->
                    if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Trap ${idx + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { viewModel.removeLessonTrap(idx) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Remove trap",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        OutlinedTextField(
                            value = trap.scenario,
                            onValueChange = {
                                viewModel.updateLessonTrap(idx, it, trap.temptingChoice, trap.whyWrong, trap.cue, trap.bestResponse)
                            },
                            label = { Text("Scenario") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_trap_scenario_$idx")
                        )
                        OutlinedTextField(
                            value = trap.temptingChoice,
                            onValueChange = {
                                viewModel.updateLessonTrap(idx, trap.scenario, it, trap.whyWrong, trap.cue, trap.bestResponse)
                            },
                            label = { Text("Tempting trap choice") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_trap_tempting_$idx")
                        )
                        OutlinedTextField(
                            value = trap.whyWrong,
                            onValueChange = {
                                viewModel.updateLessonTrap(idx, trap.scenario, trap.temptingChoice, it, trap.cue, trap.bestResponse)
                            },
                            label = { Text("Why it's wrong") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_trap_why_wrong_$idx")
                        )
                        OutlinedTextField(
                            value = trap.cue,
                            onValueChange = {
                                viewModel.updateLessonTrap(idx, trap.scenario, trap.temptingChoice, trap.whyWrong, it, trap.bestResponse)
                            },
                            label = { Text("Cue to notice") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_trap_cue_$idx")
                        )
                        OutlinedTextField(
                            value = trap.bestResponse,
                            onValueChange = {
                                viewModel.updateLessonTrap(idx, trap.scenario, trap.temptingChoice, trap.whyWrong, trap.cue, it)
                            },
                            label = { Text("Best response") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_trap_best_$idx")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RichKeyPointsEditorCard(
    keyPoints: List<String>,
    viewModel: CustomContentViewModel
) {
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
                    text = "Key Points (${keyPoints.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(
                    onClick = viewModel::addLessonKeyPoint,
                    modifier = Modifier.testTag("lesson_add_key_point_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Add point")
                }
            }

            if (keyPoints.isEmpty()) {
                Text(
                    text = "Add concise takeaway lines for the end of the rich reading flow.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                keyPoints.forEachIndexed { idx, point ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = point,
                            onValueChange = { viewModel.updateLessonKeyPoint(idx, it) },
                            label = { Text("Key point ${idx + 1}") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lesson_key_point_$idx")
                        )
                        IconButton(
                            onClick = { viewModel.removeLessonKeyPoint(idx) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Remove key point",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
