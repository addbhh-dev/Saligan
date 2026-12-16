package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Color
import com.example.data.repository.ExamAttemptSummary
import com.example.domain.model.BleptComponent
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.componentHeaderIcon
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.domainAccentPalette
import com.example.ui.components.formatDurationTimer
import com.example.ui.components.formatRelativeDate
import com.example.ui.components.saliganBaseBackground
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.CoverageStatsUiState
import com.example.ui.viewmodel.DomainReadiness

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoverageStatsScreen(
    state: CoverageStatsUiState,
    onBack: () -> Unit,
    onOpenSyllabus: () -> Unit,
    onOpenAttemptResult: (Long) -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        modifier = Modifier.saliganBaseBackground(),
        topBar = {
            TopAppBar(
                title = { Text("Content Coverage & Stats", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("coverage_stats_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate back")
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
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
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
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Overall BLEPT Readiness",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Weighted across Gen Ed, Prof Ed & Social Studies",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${state.overallReadinessPercent}%",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatSummaryPill(
                                    label = "Topics Reviewed",
                                    value = "${state.topicsReviewedCount}/${state.totalTopicsCount}",
                                    modifier = Modifier.weight(1f)
                                )
                                StatSummaryPill(
                                    label = "Items Mastered",
                                    value = "${state.questionsMasteredCount}/${state.totalQuestionsCount}",
                                    modifier = Modifier.weight(1f)
                                )
                                StatSummaryPill(
                                    label = "Saved",
                                    value = "${state.savedItemsCount}",
                                    modifier = Modifier.weight(0.75f)
                                )
                            }
                        }
                    }
                }

                if (state.componentProgress.isNotEmpty()) {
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
                                    text = "BLEPT Component Progress",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                state.componentProgress.forEach { comp ->
                                    val palette = componentAccentPalette(comp.component)
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = componentHeaderIcon(comp.component),
                                                    contentDescription = null,
                                                    tint = palette.icon,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "${comp.component.title} (${comp.component.examSharePercent}%)",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Text(
                                                text = "${comp.progressPercent}%",
                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                                color = palette.chipText
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { comp.progressPercent / 100f },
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
                }

                item {
                    Text(
                        text = "Domain Coverage Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                BleptComponent.entries.forEach { component ->
                    val compDomains = state.domainReadinessList.filter { it.domain.component == component }
                    if (compDomains.isNotEmpty()) {
                        item(key = "header_${component.name}") {
                            val compPalette = componentAccentPalette(component)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = componentHeaderIcon(component),
                                    contentDescription = null,
                                    tint = compPalette.chipText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${component.title} (${component.examSharePercent}% BLEPT)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = compPalette.chipText
                                )
                            }
                        }
                        items(compDomains, key = { it.domain.id }) { item ->
                            CoverageDomainRow(item = item, onClick = onOpenSyllabus)
                        }
                    }
                }

                item {
                    Text(
                        text = "Recent Assessments",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (state.recentAttempts.isEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No completed drills, quizzes, or mock exams yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(state.recentAttempts, key = { it.id }) { attempt ->
                        CoverageAttemptRow(
                            attempt = attempt,
                            onClick = { onOpenAttemptResult(attempt.id) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun StatSummaryPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CoverageDomainRow(
    item: DomainReadiness,
    onClick: () -> Unit
) {
    val palette = domainAccentPalette(item.domain.id)
    val isLow = item.readinessPercent < 75 && item.questionsAttempted > 0
    val isStrong = item.readinessPercent >= 75 && item.questionsAttempted > 0
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    SaliganPillBadge(
                        text = "${item.domain.code} • ${item.domain.tosWeightPercent}%",
                        containerColor = palette.chipContainer,
                        contentColor = palette.chipText,
                        monospace = true
                    )
                    Text(
                        text = item.domain.shortTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${item.readinessPercent}%",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = when {
                        isLow -> MaterialTheme.colorScheme.error
                        isStrong -> correctGreenColor()
                        else -> palette.chipText
                    }
                )
            }
            LinearProgressIndicator(
                progress = { item.readinessPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (isLow) MaterialTheme.colorScheme.error else palette.progress,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (item.totalTopics == 0 && item.totalQuestions == 0) {
                    Text(
                        text = "Content coming soon • 0 topics yet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "${item.topicsReviewed}/${item.totalTopics} topics reviewed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${item.questionsMastered}/${item.totalQuestions} items mastered",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CoverageAttemptRow(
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
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = attempt.title,
                    style = MaterialTheme.typography.titleSmall,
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
                text = "${attempt.scorePercent}%",
                containerColor = if (attempt.passed) correctGreenContainerColor() else MaterialTheme.colorScheme.errorContainer,
                contentColor = if (attempt.passed) correctGreenOnContainerColor() else MaterialTheme.colorScheme.onErrorContainer,
                monospace = true
            )
        }
    }
}
