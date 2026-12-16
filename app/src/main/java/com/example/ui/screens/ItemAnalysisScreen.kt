package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedQuestionEntity
import com.example.domain.analysis.AnalysisModeFilter
import com.example.domain.analysis.AnalysisTimeFilter
import com.example.domain.analysis.AnalyzedQuestionItem
import com.example.domain.analysis.BleptRatingCheck
import com.example.domain.analysis.CognitiveAccuracyRow
import com.example.domain.analysis.CompetencyAccuracyRow
import com.example.domain.analysis.ItemAnalysisFlag
import com.example.domain.analysis.MockExamTrendPoint
import com.example.domain.analysis.TopicAccuracyRow
import com.example.domain.model.CognitiveLevel
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.formatRelativeDate
import com.example.ui.components.saliganBaseBackground
import com.example.ui.components.saliganTranslucentDrillButtonBorder
import com.example.ui.components.saliganTranslucentDrillButtonColors
import com.example.ui.components.warningAmberColor
import com.example.ui.components.warningAmberContainerColor
import com.example.ui.components.warningAmberOnContainerColor
import com.example.ui.viewmodel.ItemAnalysisTab
import com.example.ui.viewmodel.ItemAnalysisUiState
import com.example.ui.viewmodel.ItemSortOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemAnalysisScreen(
    state: ItemAnalysisUiState,
    onBack: () -> Unit,
    onSetModeFilter: (AnalysisModeFilter) -> Unit,
    onSetTimeFilter: (AnalysisTimeFilter) -> Unit,
    onSetSearchQuery: (String) -> Unit,
    onSetFlagFilter: (ItemAnalysisFlag?) -> Unit,
    onSetSortOption: (ItemSortOption) -> Unit,
    onSetActiveTab: (ItemAnalysisTab) -> Unit,
    onOpenItemDetail: (AnalyzedQuestionItem) -> Unit,
    onDismissItemDetail: () -> Unit,
    onToggleBookmark: (questionId: String, domainId: String) -> Unit,
    onEditQuestion: (ImportedQuestionEntity) -> Unit,
    onDrillTopic: (domainId: String, topicId: String) -> Unit,
    onStartDrill: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .saliganBaseBackground()
            .testTag("item_analysis_screen"),
        contentWindowInsets = WindowInsets(0.dp),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Item Analysis",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!state.report.isEmpty) {
                            Text(
                                text = "${state.report.totalQuestionsAnalyzed} questions • ${state.report.overallAccuracyPercent}% overall accuracy",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("item_analysis_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
                // Filters Header (Mode and Time filters)
                FilterSection(
                    modeFilter = state.modeFilter,
                    timeFilter = state.timeFilter,
                    onSetModeFilter = onSetModeFilter,
                    onSetTimeFilter = onSetTimeFilter,
                    chipColors = chipColors
                )

                // Tab Selector: Item Level vs Topic Level & Trends
                TabSelectorSection(
                    activeTab = state.activeTab,
                    onSetActiveTab = onSetActiveTab,
                    itemCount = state.report.analyzedItems.size
                )

                if (state.report.isEmpty) {
                    EmptyAnalysisView(onStartDrill = onStartDrill)
                } else {
                    when (state.activeTab) {
                        ItemAnalysisTab.ITEMS -> {
                            ItemLevelContent(
                                state = state,
                                onSetSearchQuery = onSetSearchQuery,
                                onSetFlagFilter = onSetFlagFilter,
                                onSetSortOption = onSetSortOption,
                                onOpenItemDetail = onOpenItemDetail,
                                chipColors = chipColors
                            )
                        }
                        ItemAnalysisTab.TOPICS_AND_TRENDS -> {
                            TopicLevelContent(
                                state = state,
                                onDrillTopic = onDrillTopic
                            )
                        }
                    }
                }
            }
        }
    }

    // Detail BottomSheet for tapped question
    state.selectedDetailItem?.let { selectedItem ->
        ItemDetailSheet(
            item = selectedItem,
            onDismiss = onDismissItemDetail,
            onToggleBookmark = {
                onToggleBookmark(selectedItem.question.id, selectedItem.question.domainId)
            },
            onEditQuestion = {
                selectedItem.importedEntity?.let { entity ->
                    onDismissItemDetail()
                    onEditQuestion(entity)
                }
            },
            onDrillTopic = {
                onDismissItemDetail()
                onDrillTopic(selectedItem.question.domainId, selectedItem.question.topicId)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterSection(
    modeFilter: AnalysisModeFilter,
    timeFilter: AnalysisTimeFilter,
    onSetModeFilter: (AnalysisModeFilter) -> Unit,
    onSetTimeFilter: (AnalysisTimeFilter) -> Unit,
    chipColors: androidx.compose.material3.SelectableChipColors
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Mode filter row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mode:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AnalysisModeFilter.entries.forEach { mode ->
                val selected = modeFilter == mode
                FilterChip(
                    selected = selected,
                    onClick = { onSetModeFilter(mode) },
                    label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                    colors = chipColors,
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("filter_mode_${mode.name.lowercase()}")
                )
            }
        }

        // Time filter row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Time:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AnalysisTimeFilter.entries.forEach { time ->
                val selected = timeFilter == time
                FilterChip(
                    selected = selected,
                    onClick = { onSetTimeFilter(time) },
                    label = { Text(time.label, style = MaterialTheme.typography.labelSmall) },
                    colors = chipColors,
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("filter_time_${time.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun TabSelectorSection(
    activeTab: ItemAnalysisTab,
    onSetActiveTab: (ItemAnalysisTab) -> Unit,
    itemCount: Int
) {
    val tabEntries = listOf(
        ItemAnalysisTab.ITEMS to "Items ($itemCount)",
        ItemAnalysisTab.TOPICS_AND_TRENDS to "Topics & Trends"
    )
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        tabEntries.forEachIndexed { index, (tab, label) ->
            val selected = activeTab == tab
            SegmentedButton(
                selected = selected,
                onClick = { onSetActiveTab(tab) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = tabEntries.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .height(44.dp)
                    .testTag("item_analysis_tab_${tab.name.lowercase()}")
            ) {
                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun EmptyAnalysisView(
    onStartDrill: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Analytics,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            }

            Text(
                text = "No assessment analysis yet",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Item analysis and topic accuracy appear automatically after you complete a few practice sessions, quizzes, or mock exams.\n\nStart a quick drill to track your performance, distractor patterns, and difficulty flags.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onStartDrill,
                colors = saliganTranslucentDrillButtonColors(),
                border = saliganTranslucentDrillButtonBorder(),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("start_drill_empty_button")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start Practice Drill", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ItemLevelContent(
    state: ItemAnalysisUiState,
    onSetSearchQuery: (String) -> Unit,
    onSetFlagFilter: (ItemAnalysisFlag?) -> Unit,
    onSetSortOption: (ItemSortOption) -> Unit,
    onOpenItemDetail: (AnalyzedQuestionItem) -> Unit,
    chipColors: androidx.compose.material3.SelectableChipColors
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary Card
        item {
            ItemAnalysisSummaryCard(state = state)
        }

        // Search & Flag Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSetSearchQuery,
                    placeholder = { Text("Search question stem, subject, or choices...") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSetSearchQuery("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("item_analysis_search_input")
                )

                // Flag chips (wrap cleanly on narrow screens)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val allSelected = state.selectedFlagFilter == null
                    FilterChip(
                        selected = allSelected,
                        onClick = { onSetFlagFilter(null) },
                        label = { Text("All (${state.report.analyzedItems.size})", style = MaterialTheme.typography.labelSmall) },
                        colors = chipColors,
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .testTag("flag_filter_all")
                    )
                    ItemAnalysisFlag.entries.forEach { flag ->
                        val count = state.report.analyzedItems.count { flag in it.flags }
                        val selected = state.selectedFlagFilter == flag
                        FilterChip(
                            selected = selected,
                            onClick = { onSetFlagFilter(flag) },
                            label = { Text("${flag.label} ($count)", style = MaterialTheme.typography.labelSmall) },
                            colors = chipColors,
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("flag_filter_${flag.name.lowercase()}")
                        )
                    }
                }

                // Sort row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Showing ${state.filteredItems.size} items",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        ItemSortOption.entries.forEach { sort ->
                            val isSelected = state.sortOption == sort
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.extraSmall)
                                    .clickable { onSetSortOption(sort) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = sort.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // List of analyzed items
        items(
            items = state.filteredItems,
            key = { it.question.id }
        ) { item ->
            AnalyzedItemCard(
                item = item,
                onClick = { onOpenItemDetail(item) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ItemAnalysisSummaryCard(state: ItemAnalysisUiState) {
    val items = state.report.analyzedItems
    val tooHardCount = items.count { ItemAnalysisFlag.TOO_HARD in it.flags }
    val tooEasyCount = items.count { ItemAnalysisFlag.TOO_EASY in it.flags }
    val strongDistractorCount = items.count { ItemAnalysisFlag.STRONG_DISTRACTOR in it.flags }
    val unusedDistractorCount = items.count { ItemAnalysisFlag.UNUSED_DISTRACTOR in it.flags }

    Card(
        shape = MaterialTheme.shapes.medium,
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Item Performance Diagnostics",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Flags appear once questions are seen 3+ times",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                SaliganPillBadge(
                    text = "${state.report.overallAccuracyPercent}% Accuracy",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DiagnosticStatBox(
                    title = "Too hard (<30%)",
                    count = tooHardCount,
                    accentColor = MaterialTheme.colorScheme.error
                )
                DiagnosticStatBox(
                    title = "Too easy (>90%)",
                    count = tooEasyCount,
                    accentColor = MaterialTheme.colorScheme.primary
                )
                DiagnosticStatBox(
                    title = "Strong distractor",
                    count = strongDistractorCount,
                    accentColor = warningAmberColor()
                )
                DiagnosticStatBox(
                    title = "Unused distractor",
                    count = unusedDistractorCount,
                    accentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DiagnosticStatBox(
    title: String,
    count: Int,
    accentColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun AnalyzedItemCard(
    item: AnalyzedQuestionItem,
    onClick: () -> Unit
) {
    val compPalette = componentAccentPalette(item.component)

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("item_card_${item.question.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: Component + Subject + Difficulty
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    SaliganPillBadge(
                        text = item.component.title,
                        containerColor = compPalette.chipContainer,
                        contentColor = compPalette.chipText
                    )
                    Text(
                        text = item.subjectTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.isImported) {
                        SaliganPillBadge(
                            text = "Imported",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (item.isBookmarked) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = "Bookmarked",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Question Stem
            Text(
                text = item.question.stem,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            // Flags (if any)
            if (item.flags.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.flags.forEach { flag ->
                        val (bgColor, textColor) = when (flag) {
                            ItemAnalysisFlag.TOO_HARD -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
                            ItemAnalysisFlag.TOO_EASY -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                            ItemAnalysisFlag.STRONG_DISTRACTOR -> warningAmberContainerColor() to warningAmberOnContainerColor()
                            ItemAnalysisFlag.UNUSED_DISTRACTOR -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        SaliganPillBadge(
                            text = flag.label,
                            containerColor = bgColor,
                            contentColor = textColor
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Metrics Row: Times seen, Accuracy %, Choice Pick summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Seen ${item.timesSeen}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val accuracyColor = when {
                        item.accuracyPercent >= 75 -> correctGreenColor()
                        item.accuracyPercent < 40 -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Text(
                        text = "${item.accuracyPercent}% correct (${item.correctCount}/${item.timesSeen})",
                        style = MaterialTheme.typography.labelSmall,
                        color = accuracyColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Mini choice pick summary: [A:3] [B*:8] ...
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val letters = listOf("A", "B", "C", "D")
                    item.question.choices.indices.forEach { idx ->
                        val picks = item.choicePickCounts.getOrElse(idx) { 0 }
                        val isKey = idx == item.question.correctIndex
                        val label = "${letters.getOrElse(idx) { "$idx" }}${if (isKey) "*" else ""}:$picks"
                        val tagColor = if (isKey) correctGreenColor() else MaterialTheme.colorScheme.onSurfaceVariant
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tagColor,
                            fontWeight = if (isKey) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicLevelContent(
    state: ItemAnalysisUiState,
    onDrillTopic: (domainId: String, topicId: String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 0. BLEPT 50% Floor & 75% General Average Rating Check
        item {
            BleptRatingCheckCard(ratingCheck = state.report.ratingCheck)
        }

        // 1. TOS Component Accuracy (Sorted weakest first)
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "BLEPT Component Accuracy (Weakest First)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Prioritize components with lower accuracy scores for your upcoming study drills",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    state.report.componentAccuracies.forEach { row ->
                        AccuracyProgressRow(row = row)
                    }
                }
            }
        }

        // 2. Domain Breakdown (Sorted weakest first)
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Domain-Level Accuracy (Weakest First)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    state.report.domainAccuracies.forEach { row ->
                        AccuracyProgressRow(row = row)
                    }
                }
            }
        }

        // 3. Topic Breakdown (Sorted weakest first)
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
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
                            text = "Topic-Level Accuracy (Weakest First)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap to drill",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    state.report.topicAccuracies.forEach { row ->
                        val topicObj = SaliganContentCatalog.findTopic(row.id)
                        AccuracyProgressRow(
                            row = row,
                            onClick = topicObj?.let { t ->
                                { onDrillTopic(t.domainId, t.id) }
                            }
                        )
                    }
                }
            }
        }

        // 4. Cognitive Level Accuracy
        if (state.report.cognitiveAccuracies.isNotEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Cognitive Level Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        state.report.cognitiveAccuracies.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = row.level.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${row.correctCount}/${row.answeredCount} items answered",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                SaliganPillBadge(
                                    text = "${row.accuracyPercent}%",
                                    containerColor = if (row.accuracyPercent >= 75) {
                                        correctGreenContainerColor()
                                    } else {
                                        MaterialTheme.colorScheme.errorContainer
                                    },
                                    contentColor = if (row.accuracyPercent >= 75) {
                                        correctGreenOnContainerColor()
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Competency Code Accuracy
        if (state.report.competencyAccuracies.isNotEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Competency Code Accuracy",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        state.report.competencyAccuracies.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = row.code,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${row.correctCount}/${row.answeredCount} items answered",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                SaliganPillBadge(
                                    text = "${row.accuracyPercent}%",
                                    containerColor = if (row.accuracyPercent >= 75) {
                                        correctGreenContainerColor()
                                    } else {
                                        MaterialTheme.colorScheme.errorContainer
                                    },
                                    contentColor = if (row.accuracyPercent >= 75) {
                                        correctGreenOnContainerColor()
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Mock Exam Trend Section
        item {
            MockExamTrendCard(
                trendPoints = state.report.mockExamTrend,
                avgScore = state.report.averageMockScorePercent,
                highestScore = state.report.highestMockScorePercent
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun BleptRatingCheckCard(ratingCheck: BleptRatingCheck) {
    val weightedAvg = ratingCheck.weightedGeneralAveragePercent
    val overallPassed = ratingCheck.meets75GeneralAverage && !ratingCheck.anyBelow50Floor
    val statusBadgeText = when {
        weightedAvg == null -> "No scores yet"
        ratingCheck.anyBelow50Floor -> "Below 50% floor"
        !ratingCheck.meets75GeneralAverage -> "Below 75% avg"
        ratingCheck.allComponentsAttempted -> "Meets BLEPT rule"
        else -> "On track (partial)"
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(
            1.dp,
            if (weightedAvg != null && !overallPassed) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blept_rating_check_card")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BLEPT Rating Check",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Requires ≥50% per component & ≥75% general average",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                SaliganPillBadge(
                    text = if (weightedAvg != null) "$weightedAvg% • $statusBadgeText" else statusBadgeText,
                    containerColor = when {
                        weightedAvg == null -> MaterialTheme.colorScheme.surfaceContainerHigh
                        overallPassed -> correctGreenContainerColor()
                        else -> MaterialTheme.colorScheme.errorContainer
                    },
                    contentColor = when {
                        weightedAvg == null -> MaterialTheme.colorScheme.onSurfaceVariant
                        overallPassed -> correctGreenOnContainerColor()
                        else -> MaterialTheme.colorScheme.onErrorContainer
                    }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ratingCheck.componentStatuses.forEach { status ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${status.component.shortTitle} (${status.component.examSharePercent}% weight)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (status.hasData) {
                                "${status.correctCount}/${status.answeredCount} items answered"
                            } else {
                                "No items answered yet"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!status.hasData) {
                        SaliganPillBadge(
                            text = "No data",
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (status.isBelow50Floor) {
                        SaliganPillBadge(
                            text = "${status.accuracyPercent}% • Below 50%",
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    } else {
                        SaliganPillBadge(
                            text = "${status.accuracyPercent}% • ≥50% OK",
                            containerColor = if (status.accuracyPercent >= 75) {
                                correctGreenContainerColor()
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            contentColor = if (status.accuracyPercent >= 75) {
                                correctGreenOnContainerColor()
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                    }
                }
            }

            if (weightedAvg != null && (ratingCheck.anyBelow50Floor || !ratingCheck.meets75GeneralAverage)) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = buildString {
                            if (ratingCheck.anyBelow50Floor) {
                                val weakNames = ratingCheck.componentStatuses
                                    .filter { it.isBelow50Floor }
                                    .joinToString(", ") { it.component.shortTitle }
                                append("Component floor alert: $weakNames below 50%. ")
                            }
                            if (!ratingCheck.meets75GeneralAverage) {
                                append("Weighted average ($weightedAvg%) is below the 75% passing mark.")
                            }
                        }.trim(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AccuracyProgressRow(
    row: TopicAccuracyRow,
    onClick: (() -> Unit)? = null
) {
    val progress = (row.accuracyPercent / 100f).coerceIn(0f, 1f)
    val progressColor = when {
        row.accuracyPercent >= 75 -> correctGreenColor()
        row.accuracyPercent < 50 -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(MaterialTheme.shapes.small)
                        .clickable(onClick = onClick)
                        .padding(vertical = 4.dp)
                } else {
                    Modifier
                }
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = row.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${row.accuracyPercent}% (${row.answeredCount} answered)",
                style = MaterialTheme.typography.labelSmall,
                color = progressColor,
                fontWeight = FontWeight.SemiBold
            )
        }
        row.subtitle?.let { sub ->
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(MaterialTheme.shapes.small),
            color = progressColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun MockExamTrendCard(
    trendPoints: List<MockExamTrendPoint>,
    avgScore: Int?,
    highestScore: Int?
) {
    Card(
        shape = MaterialTheme.shapes.medium,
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
                    text = "Mock Exam Score Trend",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (avgScore != null) {
                    SaliganPillBadge(
                        text = "Avg: $avgScore%",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            if (trendPoints.isEmpty()) {
                Text(
                    text = "No mock exams completed yet in this period. Take a Mock BLEPT in Assessment Studio to track your score trajectory over time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Exams: ${trendPoints.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    highestScore?.let { high ->
                        Text(
                            text = "Peak: $high%",
                            style = MaterialTheme.typography.labelSmall,
                            color = correctGreenColor()
                        )
                    }
                    Text(
                        text = "Target Pass: 75%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Simple Canvas Line/Bar Chart Trend
                MockExamCanvasTrend(trendPoints = trendPoints)

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Chronological items
                trendPoints.takeLast(5).reversed().forEach { pt ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pt.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = formatRelativeDate(pt.completedAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        SaliganPillBadge(
                            text = "${pt.scorePercent}% (${if (pt.passed) "PASSED" else "NEEDS WORK"})",
                            containerColor = if (pt.passed) {
                                correctGreenContainerColor()
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            contentColor = if (pt.passed) {
                                correctGreenOnContainerColor()
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MockExamCanvasTrend(trendPoints: List<MockExamTrendPoint>) {
    val scores = trendPoints.map { it.scorePercent }
    val targetLineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val trendLineColor = MaterialTheme.colorScheme.primary
    val passPointColor = correctGreenColor()
    val failPointColor = MaterialTheme.colorScheme.error

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .padding(vertical = 8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Subtle top/bottom bounds
            drawLine(
                color = gridColor,
                start = Offset(0f, 0f),
                end = Offset(width, 0f),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = gridColor,
                start = Offset(0f, height),
                end = Offset(width, height),
                strokeWidth = 1.dp.toPx()
            )

            // 75% target baseline
            val passY = height * (1f - 0.75f)
            drawLine(
                color = targetLineColor,
                start = Offset(0f, passY),
                end = Offset(width, passY),
                strokeWidth = 1.5.dp.toPx()
            )

            if (scores.size == 1) {
                val score = scores.first()
                val cy = height * (1f - (score / 100f).coerceIn(0f, 1f))
                drawCircle(
                    color = if (score >= 75) passPointColor else failPointColor,
                    radius = 5.dp.toPx(),
                    center = Offset(width / 2f, cy)
                )
            } else {
                val stepX = width / (scores.size - 1).coerceAtLeast(1)
                val path = Path()

                scores.forEachIndexed { i, score ->
                    val cx = i * stepX
                    val cy = height * (1f - (score / 100f).coerceIn(0f, 1f))
                    if (i == 0) {
                        path.moveTo(cx, cy)
                    } else {
                        path.lineTo(cx, cy)
                    }
                }

                drawPath(
                    path = path,
                    color = trendLineColor,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )

                scores.forEachIndexed { i, score ->
                    val cx = i * stepX
                    val cy = height * (1f - (score / 100f).coerceIn(0f, 1f))
                    val pointColor = if (score >= 75) passPointColor else failPointColor
                    drawCircle(
                        color = pointColor,
                        radius = 4.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ItemDetailSheet(
    item: AnalyzedQuestionItem,
    onDismiss: () -> Unit,
    onToggleBookmark: () -> Unit,
    onEditQuestion: () -> Unit,
    onDrillTopic: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val compPalette = componentAccentPalette(item.component)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.testTag("item_detail_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header: Component + Tags + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    SaliganPillBadge(
                        text = item.component.shortTitle,
                        containerColor = compPalette.chipContainer,
                        contentColor = compPalette.chipText
                    )
                    SaliganPillBadge(
                        text = item.question.difficulty.name,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                    if (item.question.cognitiveLevel != CognitiveLevel.UNTAGGED) {
                        SaliganPillBadge(
                            text = item.question.cognitiveLevel.name,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (item.question.competencyCode.isNotBlank()) {
                        SaliganPillBadge(
                            text = item.question.competencyCode,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close detail")
                }
            }

            // Stats row
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Times Answered",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${item.timesSeen} times",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column {
                        Text(
                            text = "Accuracy",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${item.accuracyPercent}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (item.accuracyPercent >= 75) correctGreenColor() else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column {
                        Text(
                            text = "Key Chosen",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val keyPicks = item.choicePickCounts.getOrElse(item.question.correctIndex) { 0 }
                        Text(
                            text = "$keyPicks/${item.timesSeen}",
                            style = MaterialTheme.typography.titleMedium,
                            color = correctGreenColor(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Active flags
            if (item.flags.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Item Quality Flags",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    item.flags.forEach { flag ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = warningAmberColor(),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${flag.label}: ${flag.shortDescription}",
                                style = MaterialTheme.typography.bodySmall,
                                color = warningAmberColor()
                            )
                        }
                    }
                }
            }

            // Question Stem
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Question Stem",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = item.question.stem,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }

            // Choices Breakdown with Pick Counts
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Options & Distractor Distribution",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val letters = listOf("A", "B", "C", "D")
                item.question.choices.forEachIndexed { idx, choiceText ->
                    val isKey = idx == item.question.correctIndex
                    val picks = item.choicePickCounts.getOrElse(idx) { 0 }
                    val pickPct = if (item.timesSeen == 0) 0 else (picks * 100) / item.timesSeen
                    val isStrongDistractor = !isKey && picks > item.choicePickCounts.getOrElse(item.question.correctIndex) { 0 }
                    val isUnusedDistractor = !isKey && item.timesSeen >= 5 && picks == 0

                    Card(
                        shape = MaterialTheme.shapes.small,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(
                            width = if (isKey) 1.5.dp else 1.dp,
                            color = if (isKey) correctGreenColor() else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "${letters.getOrElse(idx) { "$idx" }}.",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isKey) correctGreenColor() else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = choiceText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (isKey) {
                                    SaliganPillBadge(
                                        text = "Correct Key",
                                        containerColor = correctGreenContainerColor(),
                                        contentColor = correctGreenOnContainerColor()
                                    )
                                } else if (isStrongDistractor) {
                                    SaliganPillBadge(
                                        text = "Strong Distractor",
                                        containerColor = warningAmberContainerColor(),
                                        contentColor = warningAmberOnContainerColor()
                                    )
                                } else if (isUnusedDistractor) {
                                    SaliganPillBadge(
                                        text = "Unused",
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LinearProgressIndicator(
                                    progress = { (pickPct / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(MaterialTheme.shapes.small),
                                    color = when {
                                        isKey -> correctGreenColor()
                                        isStrongDistractor -> warningAmberColor()
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "$picks picks ($pickPct%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Rationale
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Rationale & Learning Notes",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = item.question.rationale,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Actions: Bookmark, Edit (imported only), Drill this topic
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("item_detail_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (item.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (item.isBookmarked) "Saved" else "Bookmark", maxLines = 1)
                }

                if (item.isImported) {
                    OutlinedButton(
                        onClick = onEditQuestion,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("item_detail_edit_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit", maxLines = 1)
                    }
                }

                Button(
                    onClick = onDrillTopic,
                    colors = saliganTranslucentDrillButtonColors(),
                    border = saliganTranslucentDrillButtonBorder(enabled = true),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("item_detail_drill_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Drill this topic", maxLines = 1, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
