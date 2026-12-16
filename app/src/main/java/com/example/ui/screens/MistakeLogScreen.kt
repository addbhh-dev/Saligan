package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.BleptComponent
import com.example.domain.model.MistakeReason
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.correctGreenColor
import com.example.ui.components.formatDurationTimer
import com.example.ui.components.saliganBaseBackground
import com.example.ui.viewmodel.MistakeLogItem
import com.example.ui.viewmodel.MistakeLogUiState
import com.example.ui.viewmodel.MistakeReasonFilter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MistakeLogScreen(
    state: MistakeLogUiState,
    onBack: () -> Unit,
    onSelectComponent: (BleptComponent?) -> Unit,
    onSelectSubject: (String?) -> Unit,
    onSelectReasonFilter: (MistakeReasonFilter) -> Unit,
    onClearFilters: () -> Unit,
    onSaveMistakeReflection: (logId: Long, reason: MistakeReason?, rememberRule: String) -> Unit,
    onOpenTopic: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
    )
    val hasActiveFilter = state.selectedComponent != null ||
        state.selectedSubject != null ||
        state.selectedReasonFilter != MistakeReasonFilter.ALL

    Scaffold(
        modifier = Modifier.saliganBaseBackground(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mistake Log", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${state.items.size} of ${state.allMistakeCount} missed items",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("mistake_log_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (hasActiveFilter) {
                        TextButton(
                            onClick = onClearFilters,
                            modifier = Modifier.testTag("mistake_log_clear_filters_button")
                        ) {
                            Text("Reset")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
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
                    .widthIn(max = 760.dp)
                    .testTag("mistake_log_lazy_column"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Filter by Component",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = state.selectedComponent == null,
                                    onClick = { onSelectComponent(null) },
                                    label = { Text("All") },
                                    colors = chipColors,
                                    modifier = Modifier.testTag("mistake_filter_component_all")
                                )
                                BleptComponent.entries.forEach { comp ->
                                    FilterChip(
                                        selected = state.selectedComponent == comp,
                                        onClick = {
                                            onSelectComponent(if (state.selectedComponent == comp) null else comp)
                                        },
                                        label = { Text(comp.shortTitle) },
                                        colors = chipColors,
                                        modifier = Modifier.testTag("mistake_filter_component_${comp.name.lowercase()}")
                                    )
                                }
                            }

                            if (state.availableSubjects.isNotEmpty()) {
                                Text(
                                    text = "Filter by Subject",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = state.selectedSubject == null,
                                        onClick = { onSelectSubject(null) },
                                        label = { Text("All subjects") },
                                        colors = chipColors,
                                        modifier = Modifier.testTag("mistake_filter_subject_all")
                                    )
                                    state.availableSubjects.forEach { subject ->
                                        val isSelected = state.selectedSubject?.equals(subject, ignoreCase = true) == true
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                onSelectSubject(if (isSelected) null else subject)
                                            },
                                            label = { Text(subject) },
                                            colors = chipColors,
                                            modifier = Modifier.testTag("mistake_filter_subject_$subject")
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Filter by Reason",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MistakeReasonFilter.entries.forEach { reasonFilter ->
                                    val count = when (reasonFilter) {
                                        MistakeReasonFilter.ALL -> state.allMistakeCount
                                        MistakeReasonFilter.UNASSIGNED -> state.unassignedCount
                                        else -> reasonFilter.mappedReason?.let { state.reasonCounts[it] ?: 0 } ?: 0
                                    }
                                    FilterChip(
                                        selected = state.selectedReasonFilter == reasonFilter,
                                        onClick = { onSelectReasonFilter(reasonFilter) },
                                        label = { Text("${reasonFilter.label} ($count)") },
                                        colors = chipColors,
                                        modifier = Modifier.testTag("mistake_filter_reason_${reasonFilter.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }

                if (state.items.isEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mistake_log_empty_state")
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (state.allMistakeCount == 0) {
                                        "No logged mistakes yet"
                                    } else {
                                        "No mistakes match the selected filters"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (state.allMistakeCount == 0) {
                                        "Wrong answers from drills, quizzes, and mock exams are logged automatically so you can track patterns and rules to remember."
                                    } else {
                                        "Try clearing one of the component, subject, or reason filters."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(state.items, key = { it.log.id }) { item ->
                        MistakeLogEntryCard(
                            item = item,
                            onSaveReflection = { reason, rule ->
                                onSaveMistakeReflection(item.log.id, reason, rule)
                            },
                            onOpenTopic = {
                                if (item.log.topicId.isNotBlank()) {
                                    onOpenTopic(item.log.topicId)
                                }
                            }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MistakeLogEntryCard(
    item: MistakeLogItem,
    onSaveReflection: (reason: MistakeReason?, rememberRule: String) -> Unit,
    onOpenTopic: () -> Unit
) {
    val log = item.log
    val compPalette = componentAccentPalette(item.component)
    val green = correctGreenColor()
    var showRationale by remember(log.id) { mutableStateOf(false) }
    var editingReflection by remember(log.id) { mutableStateOf(false) }
    var editReason by remember(log.id, item.reason) { mutableStateOf(item.reason) }
    var editRule by remember(log.id, log.rememberRule) { mutableStateOf(log.rememberRule) }

    val formattedDate = remember(log.answeredAt) {
        SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(log.answeredAt))
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mistake_log_item_${log.id}")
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SaliganPillBadge(
                    text = formatDurationTimer(log.timeSpentSeconds),
                    icon = Icons.Filled.Schedule,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    monospace = true
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SaliganPillBadge(
                    text = item.component.shortTitle,
                    containerColor = compPalette.chipContainer,
                    contentColor = compPalette.chipText
                )
                SaliganPillBadge(
                    text = item.subject,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                SaliganPillBadge(
                    text = item.modeTitle,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.reason != null) {
                    SaliganPillBadge(
                        text = item.reason.label,
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            if (item.topicTitle.isNotBlank()) {
                Text(
                    text = "Topic: ${item.topicTitle} (${log.topicId})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = item.stem,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Your answer: ${item.selectedAnswerDisplay}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
            Text(
                text = "Correct answer: ${item.correctAnswerDisplay}",
                style = MaterialTheme.typography.bodySmall,
                color = green
            )

            if (log.rememberRule.isNotBlank() && !editingReflection) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Rule I'll remember",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = log.rememberRule,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showRationale && item.rationale.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.rationale,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            AnimatedVisibility(visible = editingReflection) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MistakeReason.entries.forEach { reason ->
                            FilterChip(
                                selected = editReason == reason,
                                onClick = { editReason = if (editReason == reason) null else reason },
                                label = { Text(reason.label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = editRule,
                        onValueChange = { editRule = it },
                        label = { Text("Rule I'll remember (optional)") },
                        minLines = 1,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { editingReflection = false }) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        FilledTonalButton(
                            onClick = {
                                onSaveReflection(editReason, editRule)
                                editingReflection = false
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.rationale.isNotBlank()) {
                    OutlinedButton(
                        onClick = { showRationale = !showRationale },
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = if (showRationale) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showRationale) "Hide rationale" else "Rationale", maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = { editingReflection = !editingReflection },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (item.reason == null) "Add reason" else "Edit reflection", maxLines = 1)
                }
                if (log.topicId.isNotBlank()) {
                    FilledTonalButton(
                        onClick = onOpenTopic,
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Lesson", maxLines = 1)
                    }
                }
            }
        }
    }
}
