package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ImportedQuestionEntity
import com.example.domain.importer.AuditQuestionItem
import com.example.domain.importer.BankAuditReport
import com.example.domain.importer.CognitiveBreakdownRow
import com.example.domain.importer.ComponentTosCoverageRow
import com.example.domain.importer.QualityWarningCategory
import com.example.domain.importer.QualityWarningGroup
import com.example.domain.importer.TosTopicCoverageRow
import com.example.domain.model.BleptComponent
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import com.example.domain.model.ReviewStatus
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.saliganBaseBackground
import com.example.ui.components.warningAmberColor
import com.example.ui.components.warningAmberContainerColor
import com.example.ui.components.warningAmberOnContainerColor
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.BankAuditUiState
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankAuditScreen(
    state: BankAuditUiState,
    onBack: () -> Unit,
    onToggleWarningCategory: (QualityWarningCategory) -> Unit,
    onSelectComponentFilter: (BleptComponent?) -> Unit,
    onOpenFlaggedItem: (AuditQuestionItem) -> Unit,
    onDismissFlaggedItem: () -> Unit,
    onEditImportedQuestion: (ImportedQuestionEntity) -> Unit,
    onCloneBuiltInQuestion: (Question) -> Unit
) {
    BackHandler(onBack = onBack)

    val report = state.report
    val filteredTopics = remember(report.topicCoverage, state.selectedComponentFilter) {
        val filter = state.selectedComponentFilter
        if (filter == null) report.topicCoverage
        else report.topicCoverage.filter { it.component == filter }
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .saliganBaseBackground(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Bank Audit",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bank_audit_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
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
                    .widthIn(max = 760.dp)
                    .testTag("bank_audit_list"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Overview Card
                item {
                    AuditSummaryCard(report = report)
                }

                // 2. Cognitive-Level Breakdown
                item {
                    CognitiveBreakdownCard(report = report)
                }

                // 3. Warnings Grouped by Type
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Warnings by Type (${report.warningGroups.size} categories)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Tap any category to expand, then tap a flagged item to inspect or edit it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (report.warningGroups.isEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = correctGreenColor()
                                )
                                Text(
                                    text = "No quality warnings found across all ${report.totalQuestions} items.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                } else {
                    items(report.warningGroups, key = { it.category.name }) { group ->
                        WarningCategoryCard(
                            group = group,
                            expanded = group.category in state.expandedCategories,
                            onToggleExpand = { onToggleWarningCategory(group.category) },
                            onOpenItem = onOpenFlaggedItem
                        )
                    }
                }

                // 4. Items per TOS Topic vs TOS Weights
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "TOS Topic Coverage vs. Exam Weights",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Compares all questions (built-in & imported) per TOS topic against official PRC BLEPT weights.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ComponentTosSummaryCard(rows = report.componentCoverage)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = state.selectedComponentFilter == null,
                                onClick = { onSelectComponentFilter(null) },
                                label = { Text("All (${report.topicCoverage.size})") },
                                colors = chipColors,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("audit_tos_filter_all")
                            )
                            BleptComponent.entries.forEach { comp ->
                                val count = report.topicCoverage.count { it.component == comp }
                                FilterChip(
                                    selected = state.selectedComponentFilter == comp,
                                    onClick = { onSelectComponentFilter(comp) },
                                    label = { Text("${comp.shortTitle} ($count)") },
                                    colors = chipColors,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("audit_tos_filter_${comp.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                items(filteredTopics, key = { it.topicId }) { row ->
                    TosTopicCoverageCard(row = row)
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    val activeItem = state.selectedFlaggedItem
    if (activeItem != null) {
        BankAuditItemDetailDialog(
            item = activeItem,
            onDismiss = onDismissFlaggedItem,
            onEditImportedQuestion = onEditImportedQuestion,
            onCloneBuiltInQuestion = onCloneBuiltInQuestion
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuditSummaryCard(report: BankAuditReport) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bank_audit_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.FactCheck,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Full Question Bank Quality Audit",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${report.builtInCount} built-in + ${report.importedCount} imported (includes Pending & Rejected)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuditMetricTile(
                    label = "Total Items",
                    value = "${report.totalQuestions}",
                    modifier = Modifier.weight(1f)
                )
                AuditMetricTile(
                    label = "Flagged Items",
                    value = "${report.flaggedItemsCount}",
                    modifier = Modifier.weight(1f)
                )
                AuditMetricTile(
                    label = "Warnings",
                    value = "${report.totalWarningsCount}",
                    modifier = Modifier.weight(1f)
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SaliganPillBadge(
                    text = "Approved: ${report.approvedCount}",
                    containerColor = correctGreenContainerColor(),
                    contentColor = correctGreenOnContainerColor(),
                    monospace = true
                )
                SaliganPillBadge(
                    text = "Pending: ${report.pendingCount}",
                    containerColor = warningAmberContainerColor(),
                    contentColor = warningAmberOnContainerColor(),
                    monospace = true
                )
                SaliganPillBadge(
                    text = "Rejected: ${report.rejectedCount}",
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    monospace = true
                )
            }
        }
    }
}

@Composable
private fun AuditMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CognitiveBreakdownCard(report: BankAuditReport) {
    val applyPctStr = String.format(Locale.US, "%.1f%%", report.applyOrHigherPercent)
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bank_audit_cognitive_card")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cognitive-Level Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Board target: >= 50% APPLY or higher (${report.applyOrHigherCount}/${report.totalQuestions})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SaliganPillBadge(
                    text = "APPLY+ $applyPctStr",
                    containerColor = if (report.meetsApplyTarget) {
                        correctGreenContainerColor()
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    contentColor = if (report.meetsApplyTarget) {
                        correctGreenOnContainerColor()
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    },
                    monospace = true
                )
            }

            report.cognitiveBreakdown.forEach { row ->
                CognitiveRowBar(row = row)
            }
        }
    }
}

@Composable
private fun CognitiveRowBar(row: CognitiveBreakdownRow) {
    val pctStr = String.format(Locale.US, "%.1f%%", row.percent)
    val barColor = when {
        row.level == CognitiveLevel.UNTAGGED -> MaterialTheme.colorScheme.outline
        row.level.isApplyOrHigher -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = row.level.label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${row.count} ($pctStr)",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { (row.percent / 100.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun WarningCategoryCard(
    group: QualityWarningGroup,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenItem: (AuditQuestionItem) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(
            width = if (expanded) 1.5.dp else 1.dp,
            color = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_warning_group_${group.category.name.lowercase()}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = warningAmberColor(),
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = group.category.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = group.category.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SaliganPillBadge(
                    text = "${group.count}",
                    containerColor = warningAmberContainerColor(),
                    contentColor = warningAmberOnContainerColor(),
                    monospace = true
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    val displayed = group.entries.take(60)
                    displayed.forEach { entry ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        val item = entry.item
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (item != null) {
                                        Modifier
                                            .clickable { onOpenItem(item) }
                                            .testTag("audit_flagged_item_${item.id}_${group.category.name.lowercase()}")
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = item?.stem?.ifBlank { entry.warning.label } ?: entry.warning.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.warning.reason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = warningAmberColor()
                                )
                                if (item != null) {
                                    Text(
                                        text = "${item.id} • ${item.component.shortTitle} • ${item.reviewStatus.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (item != null) {
                                SaliganPillBadge(
                                    text = if (item.isImported) "Custom" else "Built-in",
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (group.entries.size > displayed.size) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                        Text(
                            text = "Showing ${displayed.size} of ${group.entries.size} flagged entries in this category.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComponentTosSummaryCard(rows: List<ComponentTosCoverageRow>) {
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
            rows.forEach { row ->
                val palette = componentAccentPalette(row.component)
                val actualStr = String.format(Locale.US, "%.1f%%", row.actualPercent)
                val targetStr = String.format(Locale.US, "%.0f%%", row.targetTosPercent)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = row.component.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${row.itemCount} Qs ($actualStr vs $targetStr TOS)",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = palette.chipText
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (row.actualPercent / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = palette.progress,
                        trackColor = palette.track,
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
private fun TosTopicCoverageCard(row: TosTopicCoverageRow) {
    val palette = componentAccentPalette(row.component)
    val actualStr = String.format(Locale.US, "%.1f%%", row.actualPercent)
    val targetStr = String.format(Locale.US, "%.1f%%", row.targetTosPercent)
    val deltaSign = if (row.deltaPercent >= 0) "+" else "-"
    val deltaStr = "$deltaSign${String.format(Locale.US, "%.1f%%", abs(row.deltaPercent))}"
    val isUnderWeight = row.targetTosPercent > 0.0 && row.deltaPercent < -1.0

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_tos_topic_${row.topicId}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SaliganPillBadge(
                    text = row.code,
                    containerColor = palette.chipContainer,
                    contentColor = palette.chipText,
                    monospace = true
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = row.domainTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SaliganPillBadge(
                    text = deltaStr,
                    containerColor = if (isUnderWeight) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (isUnderWeight) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    monospace = true
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = buildString {
                        append("${row.itemCount} items ($actualStr)")
                        if (row.pendingOrRejectedCount > 0) {
                            append(" • ${row.pendingOrRejectedCount} non-approved")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (row.targetTosPercent > 0.0) {
                        "TOS $targetStr (~${row.recommendedItemCount} Qs)"
                    } else {
                        "Custom topic"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
