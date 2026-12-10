package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.QuestionStatEntity
import com.example.data.repository.ExamAttemptSummary
import com.example.data.repository.RecordedAnswerDetail
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.correctGreenColor
import com.example.ui.components.domainAccentPalette
import com.example.ui.components.formatDurationTimer
import com.example.ui.components.saliganBaseBackground
import com.example.ui.theme.JetBrainsMonoFamily

private enum class ResultReviewFilter(val label: String) {
    ALL("All Items"),
    INCORRECT("Missed Only"),
    CORRECT("Correct Only")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentResultScreen(
    attempt: ExamAttemptSummary?,
    questionStats: Map<String, QuestionStatEntity>,
    onToggleBookmark: (questionId: String, domainId: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var filter by remember { mutableStateOf(ResultReviewFilter.ALL) }

    Scaffold(
        modifier = Modifier.saliganBaseBackground(),
        topBar = {
            TopAppBar(
                title = { Text("Diagnostic Report", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("result_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        if (attempt == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading diagnostic report...")
            }
            return@Scaffold
        }

        val filteredDetails = attempt.answerDetails.filter { detail ->
            when (filter) {
                ResultReviewFilter.ALL -> true
                ResultReviewFilter.INCORRECT -> !detail.isCorrect
                ResultReviewFilter.CORRECT -> detail.isCorrect
            }
        }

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
                        colors = CardDefaults.cardColors(
                            containerColor = if (attempt.passed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                        ),
                        border = BorderStroke(
                            1.5.dp,
                            if (attempt.passed) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SaliganPillBadge(
                                text = if (attempt.passed) "PRC BENCHMARK MET (≥ 75%)" else "BELOW 75% BENCHMARK • KEEP REVIEWING",
                                containerColor = if (attempt.passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                contentColor = if (attempt.passed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError,
                                monospace = true
                            )
                            Text(
                                text = attempt.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (attempt.passed) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = "${attempt.scorePercent}%",
                                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = if (attempt.passed) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "${attempt.correctCount}/${attempt.totalQuestions} correct • ${formatDurationTimer(attempt.elapsedSeconds)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (attempt.domainBreakdowns.isNotEmpty()) {
                    item {
                        Text(
                            text = "Domain Breakdown",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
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
                                attempt.domainBreakdowns.forEach { b ->
                                    val domain = SaliganContentCatalog.findDomain(b.domainId)
                                    val palette = domainAccentPalette(b.domainId)
                                    val isLow = b.accuracyPercent < 75
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                                                SaliganPillBadge(
                                                    text = domain?.code ?: b.domainId,
                                                    containerColor = palette.chipContainer,
                                                    contentColor = palette.chipText,
                                                    monospace = true
                                                )
                                                Text(
                                                    text = domain?.shortTitle ?: b.domainId,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Text(
                                                text = "${b.correct}/${b.total} (${b.accuracyPercent}%)",
                                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                                color = if (isLow) MaterialTheme.colorScheme.error else palette.chipText
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { b.accuracyPercent / 100f },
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Item Review (${filteredDetails.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ResultReviewFilter.entries.forEach { option ->
                            FilterChip(
                                selected = filter == option,
                                onClick = { filter = option },
                                label = { Text(option.label) }
                            )
                        }
                    }
                }

                itemsIndexed(filteredDetails, key = { idx, d -> "${d.questionId}_$idx" }) { idx, detail ->
                    ResultAnswerReviewCard(
                        number = idx + 1,
                        detail = detail,
                        isBookmarked = questionStats[detail.questionId]?.isBookmarked == true,
                        onToggleBookmark = { domainId ->
                            onToggleBookmark(detail.questionId, domainId)
                        }
                    )
                }

                item {
                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("result_done_button")
                    ) {
                        Text("Back to Assessment Studio")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ResultAnswerReviewCard(
    number: Int,
    detail: RecordedAnswerDetail,
    isBookmarked: Boolean,
    onToggleBookmark: (String) -> Unit
) {
    val question = SaliganContentCatalog.findQuestion(detail.questionId) ?: return
    val domain = SaliganContentCatalog.findDomain(question.domainId)
    val domainPalette = domainAccentPalette(question.domainId)
    val green = correctGreenColor()
    val letters = listOf("A", "B", "C", "D")
    val selectedText = detail.selectedIndex?.let { idx ->
        "${letters.getOrElse(idx) { "" }}. ${question.choices.getOrElse(idx) { "" }}"
    } ?: "Unanswered"
    val correctText = "${letters.getOrElse(question.correctIndex) { "" }}. ${question.choices.getOrElse(question.correctIndex) { "" }}"

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(
            1.dp,
            if (detail.isCorrect) green.copy(alpha = 0.45f) else MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (detail.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = if (detail.isCorrect) green else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Item $number • ${if (detail.isCorrect) "Correct" else "Review"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (detail.isCorrect) green else MaterialTheme.colorScheme.error
                    )
                    if (domain != null) {
                        SaliganPillBadge(
                            text = domain.code,
                            containerColor = domainPalette.chipContainer,
                            contentColor = domainPalette.chipText,
                            monospace = true
                        )
                    }
                }
                IconButton(onClick = { onToggleBookmark(question.domainId) }) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark question",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = question.stem,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!detail.isCorrect) {
                Text(
                    text = "Your answer: $selectedText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Text(
                text = "Correct answer: $correctText",
                style = MaterialTheme.typography.bodySmall,
                color = green
            )

            Text(
                text = question.rationale,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
