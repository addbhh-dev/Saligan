package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.SaliganContentCatalog
import com.example.data.content.TosSubjectArea
import com.example.data.repository.ExamAttemptSummary
import com.example.domain.model.AssessmentMode
import com.example.domain.model.BleptComponent
import com.example.domain.model.MockExamPreset
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.componentHeaderIcon
import com.example.ui.components.formatDurationTimer
import com.example.ui.components.formatRelativeDate
import com.example.ui.components.saliganTranslucentDrillButtonBorder
import com.example.ui.components.saliganTranslucentDrillButtonColors
import com.example.ui.viewmodel.AssessmentHubUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeHubScreen(
    state: AssessmentHubUiState,
    onToggleComponentAll: (AssessmentMode, BleptComponent) -> Unit,
    onToggleSubjectArea: (AssessmentMode, String) -> Unit,
    onSelectAllForMode: (AssessmentMode) -> Unit,
    onClearSelectionForMode: (AssessmentMode) -> Unit,
    onStartDrill: (selectedAreaIds: Set<String>, itemCount: Int, onlyBookmarked: Boolean, onlyWeakest: Boolean) -> Unit,
    onStartQuiz: (selectedAreaIds: Set<String>, itemCount: Int) -> Unit,
    onStartMockExam: (preset: MockExamPreset, selectedAreaIds: Set<String>) -> Unit,
    onOpenAttemptResult: (Long) -> Unit,
    onOpenBankAudit: () -> Unit,
    onOpenItemAnalysis: () -> Unit,
    onOpenMistakeLog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeMode by remember { mutableStateOf(AssessmentMode.PRACTICE_DRILL) }
    // All 3 component cards start collapsed by default; only 1 open at a time per mode
    var expandedComponent by remember(activeMode) { mutableStateOf<BleptComponent?>(null) }

    var selectedPracticeCount by remember { mutableIntStateOf(15) }
    var selectedQuizCount by remember { mutableIntStateOf(15) }
    var selectedMockPreset by remember { mutableStateOf(MockExamPreset.STANDARD_50) }

    val selectedAreaIds = state.selectedIdsFor(activeMode)
    val selectedQuestionsPool = remember(selectedAreaIds, state.customContentRevision) {
        SaliganContentCatalog.questionsForSelectedAreaIds(selectedAreaIds)
    }
    val totalSelectedQuestions = selectedQuestionsPool.size
    val allTosAreasCount = remember(state.customContentRevision) {
        SaliganContentCatalog.tosSubjectAreas.size
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Assessment Studio",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Select subjects from each BLEPT component across Practice, Quiz, and Mock Exam modes",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onOpenItemAnalysis,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("practice_item_analysis_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Analytics,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Item analysis", maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = onOpenBankAudit,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("practice_bank_audit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FactCheck,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bank audit", maxLines = 1)
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenMistakeLog,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("practice_mistake_log_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mistake Log", maxLines = 1)
                    }
                }
            }

            // 3-Mode Selector (Practice Mode, Quiz Mode, Mock BLEPT)
            item {
                val modeItems = listOf(
                    AssessmentMode.PRACTICE_DRILL to "Practice",
                    AssessmentMode.TOPIC_QUIZ to "Quiz",
                    AssessmentMode.MOCK_EXAM to "Mock BLEPT"
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    modeItems.forEachIndexed { index, (mode, label) ->
                        val selected = activeMode == mode
                        SegmentedButton(
                            selected = selected,
                            onClick = { activeMode = mode },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modeItems.size),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                inactiveContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("mode_tab_${mode.name.lowercase()}")
                        ) {
                            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Mode overview & quick Select All / Clear controls
            item {
                val modeSummary = when (activeMode) {
                    AssessmentMode.PRACTICE_DRILL -> "Untimed drill with instant rationale after each item."
                    AssessmentMode.TOPIC_QUIZ -> "Answer a full custom set first, then inspect rationales."
                    AssessmentMode.MOCK_EXAM -> "Timed PRC BLEPT simulation with 75% passing benchmark."
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = modeSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (selectedAreaIds.isEmpty()) {
                                "All 16 subjects (mixed drill) • $totalSelectedQuestions Qs ready"
                            } else {
                                "${selectedAreaIds.size}/$allTosAreasCount subjects • $totalSelectedQuestions Qs ready"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (selectedAreaIds.size < allTosAreasCount) {
                            TextButton(
                                onClick = { onSelectAllForMode(activeMode) },
                                modifier = Modifier.testTag("mode_select_all_button")
                            ) {
                                Text("Select all")
                            }
                        }
                        if (selectedAreaIds.isNotEmpty()) {
                            TextButton(
                                onClick = { onClearSelectionForMode(activeMode) },
                                modifier = Modifier.testTag("mode_clear_all_button")
                            ) {
                                Text("Clear")
                            }
                        }
                    }
                }
            }

            // Three Collapsible Component Dropdown Cards (only 1 open at a time; collapsed by default)
            items(BleptComponent.entries, key = { it.name }) { component ->
                val areas = remember(component, state.customContentRevision) {
                    SaliganContentCatalog.subjectAreasForComponent(component)
                }
                ComponentSelectorCard(
                    component = component,
                    areas = areas,
                    selectedIds = selectedAreaIds,
                    customContentRevision = state.customContentRevision,
                    expanded = expandedComponent == component,
                    onToggleExpand = {
                        expandedComponent = if (expandedComponent == component) null else component
                    },
                    onToggleAll = { onToggleComponentAll(activeMode, component) },
                    onToggleArea = { areaId -> onToggleSubjectArea(activeMode, areaId) }
                )
            }

            // Mode-specific Launch Controls
            item {
                when (activeMode) {
                    AssessmentMode.PRACTICE_DRILL -> {
                        PracticeLaunchCard(
                            totalSelectedQs = totalSelectedQuestions,
                            selectedCountOption = selectedPracticeCount,
                            onSelectCountOption = { selectedPracticeCount = it },
                            weakQuestionsCount = state.weakQuestionsCount,
                            bookmarkedQuestionsCount = state.bookmarkedQuestionsCount,
                            chipColors = chipColors,
                            onStartPractice = { count ->
                                onStartDrill(selectedAreaIds, count, false, false)
                            },
                            onStartWeakDrill = {
                                onStartDrill(selectedAreaIds, 15, false, true)
                            },
                            onStartBookmarkedDrill = {
                                onStartDrill(selectedAreaIds, 15, true, false)
                            }
                        )
                    }

                    AssessmentMode.TOPIC_QUIZ -> {
                        QuizLaunchCard(
                            totalSelectedQs = totalSelectedQuestions,
                            selectedQuizCount = selectedQuizCount,
                            onSelectQuizCount = { selectedQuizCount = it },
                            chipColors = chipColors,
                            onLaunchQuiz = {
                                onStartQuiz(selectedAreaIds, selectedQuizCount)
                            }
                        )
                    }

                    AssessmentMode.MOCK_EXAM -> {
                        MockLaunchCard(
                            totalSelectedQs = totalSelectedQuestions,
                            selectedPreset = selectedMockPreset,
                            onSelectPreset = { selectedMockPreset = it },
                            onStartMock = {
                                onStartMockExam(selectedMockPreset, selectedAreaIds)
                            }
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Attempt History (${state.attempts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (state.attempts.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Your completed drills, quizzes, and timed mock exams will appear here for review.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(state.attempts, key = { it.id }) { attempt ->
                    AttemptHistoryRow(
                        attempt = attempt,
                        onClick = { onOpenAttemptResult(attempt.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ComponentSelectorCard(
    component: BleptComponent,
    areas: List<TosSubjectArea>,
    selectedIds: Set<String>,
    customContentRevision: Int,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleAll: () -> Unit,
    onToggleArea: (String) -> Unit
) {
    val palette = componentAccentPalette(component)
    val selectedAreasInComp = areas.count { it.id in selectedIds }
    val allSelected = areas.isNotEmpty() && selectedAreasInComp == areas.size
    val totalQuestionsInComponent = remember(areas, customContentRevision) {
        areas.sumOf { SaliganContentCatalog.questionsForSubjectArea(it).size }
    }
    val selectedQuestionsInComponent = remember(areas, selectedIds, customContentRevision) {
        areas.filter { it.id in selectedIds }
            .sumOf { SaliganContentCatalog.questionsForSubjectArea(it).size }
    }
    val selectionFraction = if (areas.isEmpty()) 0f else selectedAreasInComp.toFloat() / areas.size

    val subtitleText = "${areas.size} TOS domains • ${component.examSharePercent}% BLEPT weight"

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(if (expanded) 1.5.dp else 1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("component_card_${component.name.lowercase()}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("component_header_${component.name.lowercase()}"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.chipContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = componentHeaderIcon(component),
                                contentDescription = component.title,
                                tint = palette.icon,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = component.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse ${component.title}" else "Expand ${component.title}",
                        tint = palette.icon
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SaliganPillBadge(
                        text = "$selectedAreasInComp/${areas.size} selected",
                        containerColor = if (selectedAreasInComp > 0) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        contentColor = if (selectedAreasInComp > 0) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        monospace = true
                    )
                    SaliganPillBadge(
                        text = if (selectedAreasInComp in 1 until areas.size) {
                            "$selectedQuestionsInComponent/$totalQuestionsInComponent Qs"
                        } else {
                            "$totalQuestionsInComponent Qs available"
                        },
                        containerColor = palette.chipContainer,
                        contentColor = palette.chipText,
                        borderColor = palette.border.copy(alpha = 0.45f),
                        monospace = true
                    )
                }

                LinearProgressIndicator(
                    progress = { selectionFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = palette.progress,
                    trackColor = palette.track,
                    strokeCap = StrokeCap.Round
                )
            }

            // Expandable Dropdown Options
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Top "All [component]" option
                    val allLabel = when (component) {
                        BleptComponent.GENERAL_EDUCATION -> "All General Education"
                        BleptComponent.PROFESSIONAL_EDUCATION -> "All Professional Education"
                        BleptComponent.SOCIAL_STUDIES -> "All Specialization (Social Studies)"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .background(
                                if (allSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                }
                            )
                            .clickable(onClick = onToggleAll)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("component_all_${component.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = allSelected,
                            onCheckedChange = { onToggleAll() },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary,
                                checkmarkColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        Text(
                            text = allLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        SaliganPillBadge(
                            text = "$totalQuestionsInComponent Qs",
                            containerColor = palette.chipContainer,
                            contentColor = palette.chipText,
                            monospace = true
                        )
                    }

                    areas.forEach { area ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                        val isChecked = area.id in selectedIds
                        val qCount = remember(area.id, customContentRevision) {
                            SaliganContentCatalog.questionsForSubjectArea(area).size
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .background(
                                    if (isChecked) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                    }
                                )
                                .clickable { onToggleArea(area.id) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("subject_option_${area.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { onToggleArea(area.id) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MaterialTheme.colorScheme.primary,
                                    checkmarkColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                            SaliganPillBadge(
                                text = area.code,
                                containerColor = palette.chipContainer,
                                contentColor = palette.chipText,
                                monospace = true
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = area.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = if (qCount == 0) "No Qs yet" else "$qCount Qs",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (qCount == 0) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    palette.chipText
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun PracticeLaunchCard(
    totalSelectedQs: Int,
    selectedCountOption: Int,
    onSelectCountOption: (Int) -> Unit,
    weakQuestionsCount: Int,
    bookmarkedQuestionsCount: Int,
    chipColors: androidx.compose.material3.SelectableChipColors,
    onStartPractice: (Int) -> Unit,
    onStartWeakDrill: () -> Unit,
    onStartBookmarkedDrill: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Practice Drill Options",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(15 to "15 Items", 30 to "30 Items", 0 to "All Selected").forEach { (count, label) ->
                    FilterChip(
                        selected = selectedCountOption == count,
                        onClick = { onSelectCountOption(count) },
                        label = { Text(label) },
                        colors = chipColors
                    )
                }
            }

            if (totalSelectedQs == 0) {
                Text(
                    text = "Select at least one subject from any component card above to start Practice.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val actualCount = if (selectedCountOption <= 0) totalSelectedQs else selectedCountOption.coerceAtMost(totalSelectedQs)
            Button(
                onClick = { onStartPractice(selectedCountOption) },
                enabled = totalSelectedQs > 0,
                colors = saliganTranslucentDrillButtonColors(),
                border = saliganTranslucentDrillButtonBorder(enabled = totalSelectedQs > 0),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("practice_start_drill_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (totalSelectedQs > 0) "Start Practice ($actualCount Items)" else "Select subjects above"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onStartWeakDrill,
                    enabled = weakQuestionsCount > 0,
                    colors = saliganTranslucentDrillButtonColors(isSecondary = true),
                    border = saliganTranslucentDrillButtonBorder(enabled = weakQuestionsCount > 0, isSecondary = true),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("practice_weak_drill_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Weak ($weakQuestionsCount)", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onStartBookmarkedDrill,
                    enabled = bookmarkedQuestionsCount > 0,
                    colors = saliganTranslucentDrillButtonColors(isSecondary = true),
                    border = saliganTranslucentDrillButtonBorder(enabled = bookmarkedQuestionsCount > 0, isSecondary = true),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("practice_bookmarked_drill_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Saved ($bookmarkedQuestionsCount)", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun QuizLaunchCard(
    totalSelectedQs: Int,
    selectedQuizCount: Int,
    onSelectQuizCount: (Int) -> Unit,
    chipColors: androidx.compose.material3.SelectableChipColors,
    onLaunchQuiz: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Quiz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Quiz Length",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(10, 15, 25, 50).forEach { count ->
                    FilterChip(
                        selected = selectedQuizCount == count,
                        onClick = { onSelectQuizCount(count) },
                        label = { Text("$count Items") },
                        colors = chipColors,
                        modifier = Modifier.testTag("quiz_count_${count}_chip")
                    )
                }
            }

            if (totalSelectedQs == 0) {
                Text(
                    text = "Select at least one subject from any component card above to launch Quiz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val actualCount = selectedQuizCount.coerceAtMost(totalSelectedQs)
            Button(
                onClick = onLaunchQuiz,
                enabled = totalSelectedQs > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("practice_start_quiz_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (totalSelectedQs > 0) "Launch $actualCount-Item Quiz" else "Select subjects above"
                )
            }
        }
    }
}

@Composable
private fun MockLaunchCard(
    totalSelectedQs: Int,
    selectedPreset: MockExamPreset,
    onSelectPreset: (MockExamPreset) -> Unit,
    onStartMock: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Timed Mock BLEPT Format",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            MockExamPreset.entries.forEach { preset ->
                val isSelected = selectedPreset == preset
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSelectPreset(preset) }
                        .testTag("mock_preset_${preset.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectPreset(preset) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (totalSelectedQs == 0) {
                Text(
                    text = "Select at least one subject from any component card above to start Mock BLEPT.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val actualCount = selectedPreset.questionCount.coerceAtMost(totalSelectedQs)
            Button(
                onClick = onStartMock,
                enabled = totalSelectedQs > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("mock_start_exam_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (totalSelectedQs > 0) {
                        "Start ${selectedPreset.title} ($actualCount Items)"
                    } else {
                        "Select subjects above"
                    }
                )
            }
        }
    }
}

@Composable
private fun AttemptHistoryRow(
    attempt: ExamAttemptSummary,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("attempt_history_${attempt.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = attempt.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${attempt.mode.title} • ${attempt.correctCount}/${attempt.totalQuestions} • ${formatDurationTimer(attempt.elapsedSeconds)} • ${formatRelativeDate(attempt.completedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            SaliganPillBadge(
                text = if (attempt.passed) "PASS ${attempt.scorePercent}%" else "${attempt.scorePercent}%",
                icon = if (attempt.passed) Icons.Filled.CheckCircle else null,
                containerColor = if (attempt.passed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                contentColor = if (attempt.passed) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                monospace = true
            )
        }
    }
}
