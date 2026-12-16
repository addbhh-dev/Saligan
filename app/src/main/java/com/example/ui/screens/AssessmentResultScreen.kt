package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.local.QuestionAttemptLogEntity
import com.example.data.local.QuestionStatEntity
import com.example.data.repository.ExamAttemptSummary
import com.example.data.repository.RecordedAnswerDetail
import com.example.domain.model.AssessmentMode
import com.example.domain.model.BleptComponent
import com.example.domain.model.MistakeReason
import com.example.domain.model.MockWeightedSummary
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.componentHeaderIcon
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.domainAccentPalette
import com.example.ui.components.formatDurationTimer
import com.example.ui.components.saliganBaseBackground
import com.example.ui.theme.JetBrainsMonoFamily

private enum class ResultReviewFilter(val label: String) {
    ALL("All Items"),
    INCORRECT("Missed Only"),
    CORRECT("Correct Only")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AssessmentResultScreen(
    attempt: ExamAttemptSummary?,
    questionStats: Map<String, QuestionStatEntity>,
    onToggleBookmark: (questionId: String, domainId: String) -> Unit,
    onBack: () -> Unit,
    weightedSummary: MockWeightedSummary? = null,
    attemptLogs: List<QuestionAttemptLogEntity> = emptyList(),
    onSaveMistakeReflection: (
        examAttemptId: Long,
        questionId: String,
        logId: Long?,
        reason: MistakeReason?,
        rememberRule: String
    ) -> Unit = { _, _, _, _, _ -> },
    onOpenMistakeLog: (() -> Unit)? = null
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
        val logsByQuestionId = remember(attemptLogs) {
            attemptLogs.associateBy { it.questionId }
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
                    .widthIn(max = 760.dp)
                    .testTag("result_lazy_column"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = if (attempt.passed) correctGreenContainerColor() else MaterialTheme.colorScheme.errorContainer
                        ),
                        border = BorderStroke(
                            1.5.dp,
                            if (attempt.passed) correctGreenColor().copy(alpha = 0.55f) else MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SaliganPillBadge(
                                text = if (attempt.passed) "PRC BENCHMARK MET (≥ 75%)" else "BELOW 75% BENCHMARK • KEEP REVIEWING",
                                containerColor = if (attempt.passed) correctGreenColor() else MaterialTheme.colorScheme.error,
                                contentColor = if (attempt.passed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError,
                                monospace = true
                            )
                            Text(
                                text = attempt.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (attempt.passed) correctGreenOnContainerColor() else MaterialTheme.colorScheme.onErrorContainer
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = "${attempt.scorePercent}%",
                                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = if (attempt.passed) correctGreenOnContainerColor() else MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "${attempt.correctCount}/${attempt.totalQuestions} correct • ${formatDurationTimer(attempt.elapsedSeconds)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = if (attempt.passed) {
                                        correctGreenOnContainerColor().copy(alpha = 0.85f)
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                                    }
                                )
                            }
                        }
                    }
                }

                if (attempt.mode == AssessmentMode.MOCK_EXAM && weightedSummary != null) {
                    item {
                        MockWeightedSummaryCard(summary = weightedSummary)
                    }
                }

                if (attempt.domainBreakdowns.isNotEmpty()) {
                    item {
                        val topicCountsByDomain = remember(attempt.answerDetails) {
                            val grouped = linkedMapOf<String, LinkedHashMap<String, Pair<Int, Int>>>()
                            attempt.answerDetails.forEach { d ->
                                val q = SaliganContentCatalog.findQuestion(d.questionId)
                                if (q != null) {
                                    val resolvedDomainId = SaliganContentCatalog.resolveDomainId(q.domainId, q.topicId)
                                    val domainTopics = grouped.getOrPut(resolvedDomainId) { linkedMapOf() }
                                    val prev = domainTopics[q.topicId] ?: (0 to 0)
                                    domainTopics[q.topicId] = (prev.first + if (d.isCorrect) 1 else 0) to (prev.second + 1)
                                }
                            }
                            grouped
                        }
                        Text(
                            text = "TOS Breakdown (Components → Domains → Topics)",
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
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                val groupedByComp = attempt.domainBreakdowns.groupBy { b ->
                                    SaliganContentCatalog.findDomain(SaliganContentCatalog.resolveDomainId(b.domainId))?.component
                                        ?: BleptComponent.SOCIAL_STUDIES
                                }
                                BleptComponent.entries.forEach { comp ->
                                    val compRows = groupedByComp[comp].orEmpty()
                                    if (compRows.isNotEmpty()) {
                                        val compPalette = componentAccentPalette(comp)
                                        val compCorrect = compRows.sumOf { it.correct }
                                        val compTotal = compRows.sumOf { it.total }
                                        val compPct = if (compTotal == 0) 0 else (compCorrect * 100) / compTotal
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                                        imageVector = componentHeaderIcon(comp),
                                                        contentDescription = null,
                                                        tint = compPalette.icon,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "${comp.title} (${comp.examSharePercent}%)",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = compPalette.chipText
                                                    )
                                                }
                                                Text(
                                                    text = "$compCorrect/$compTotal ($compPct%)",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                                    color = compPalette.chipText
                                                )
                                            }
                                            compRows.forEach { b ->
                                                val resolvedId = SaliganContentCatalog.resolveDomainId(b.domainId)
                                                val domain = SaliganContentCatalog.findDomain(resolvedId)
                                                val palette = domainAccentPalette(resolvedId)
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
                                                        color = if (isLow) MaterialTheme.colorScheme.error else palette.progress,
                                                        trackColor = palette.track,
                                                        strokeCap = StrokeCap.Round
                                                    )
                                                    val topicRows = topicCountsByDomain[resolvedId].orEmpty()
                                                    topicRows.forEach { (topicId, counts) ->
                                                        val topicTitle = SaliganContentCatalog.findTopic(topicId)?.title ?: topicId
                                                        val tPct = if (counts.second == 0) 0 else (counts.first * 100) / counts.second
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(start = 12.dp, top = 2.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Text(
                                                                text = "• $topicTitle",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            Text(
                                                                text = "${counts.first}/${counts.second} ($tPct%)",
                                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                                                color = if (tPct < 75) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        }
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
                    val logEntity = logsByQuestionId[detail.questionId]
                    ResultAnswerReviewCard(
                        number = idx + 1,
                        detail = detail,
                        logEntity = logEntity,
                        isBookmarked = questionStats[detail.questionId]?.isBookmarked == true,
                        onToggleBookmark = { domainId ->
                            onToggleBookmark(detail.questionId, domainId)
                        },
                        onSaveReflection = { reason, rememberRule ->
                            onSaveMistakeReflection(
                                attempt.id,
                                detail.questionId,
                                logEntity?.id,
                                reason,
                                rememberRule
                            )
                        }
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (onOpenMistakeLog != null && attempt.answerDetails.any { !it.isCorrect && it.selectedIndex != null }) {
                            OutlinedButton(
                                onClick = onOpenMistakeLog,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("result_open_mistake_log_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open Mistake Log")
                            }
                        }
                        Button(
                            onClick = onBack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("result_done_button")
                        ) {
                            Text("Back to Assessment Studio")
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResultAnswerReviewCard(
    number: Int,
    detail: RecordedAnswerDetail,
    logEntity: QuestionAttemptLogEntity?,
    isBookmarked: Boolean,
    onToggleBookmark: (String) -> Unit,
    onSaveReflection: (reason: MistakeReason?, rememberRule: String) -> Unit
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
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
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

            if (!detail.isCorrect && detail.selectedIndex != null) {
                val persistedReason = remember(logEntity?.mistakeReason) {
                    MistakeReason.fromRaw(logEntity?.mistakeReason)
                }
                val persistedRule = logEntity?.rememberRule.orEmpty()

                var selectedReason by remember(detail.questionId, persistedReason) {
                    mutableStateOf(persistedReason)
                }
                var rememberRuleText by remember(detail.questionId) {
                    mutableStateOf(persistedRule)
                }
                LaunchedEffect(persistedRule) {
                    if (rememberRuleText.isEmpty() && persistedRule.isNotEmpty()) {
                        rememberRuleText = persistedRule
                    }
                }
                var savedConfirmation by remember(detail.questionId) { mutableStateOf(false) }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .testTag("mistake_reflection_box_${detail.questionId}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Why did you miss this?",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (savedConfirmation || persistedReason != null || persistedRule.isNotBlank()) {
                                SaliganPillBadge(
                                    text = "Saved to Mistake Log",
                                    icon = Icons.Filled.Check,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MistakeReason.entries.forEach { reason ->
                                val isSelected = selectedReason == reason
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        val nextReason = if (isSelected) null else reason
                                        selectedReason = nextReason
                                        onSaveReflection(nextReason, rememberRuleText)
                                        savedConfirmation = true
                                    },
                                    label = { Text(reason.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag(
                                        "mistake_reason_${reason.name.lowercase()}_${detail.questionId}"
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = rememberRuleText,
                            onValueChange = {
                                rememberRuleText = it
                                savedConfirmation = false
                            },
                            label = { Text("Rule I'll remember (optional)") },
                            placeholder = { Text("e.g., RA 6657 retention limit is 5 hectares + 3 per child") },
                            minLines = 1,
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("remember_rule_input_${detail.questionId}")
                        )

                        FilledTonalButton(
                            onClick = {
                                onSaveReflection(selectedReason, rememberRuleText)
                                savedConfirmation = true
                            },
                            modifier = Modifier
                                .align(Alignment.End)
                                .height(48.dp)
                                .testTag("save_reflection_button_${detail.questionId}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Reflection")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MockWeightedSummaryCard(summary: MockWeightedSummary) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(
            width = 1.dp,
            color = if (summary.hasWarning) MaterialTheme.colorScheme.error.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mock_weighted_summary_card")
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
                        text = "Component Ratings & Weighted Average",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "PRC formula: 20% Gen Ed + 40% Prof Ed + 40% Specialization",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SaliganPillBadge(
                    text = "${summary.weightedAveragePercent}%",
                    containerColor = if (summary.isBelowPassing) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        correctGreenContainerColor()
                    },
                    contentColor = if (summary.isBelowPassing) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        correctGreenOnContainerColor()
                    },
                    monospace = true
                )
            }

            summary.componentRatings.forEach { rating ->
                val palette = componentAccentPalette(rating.component)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                            Icon(
                                imageVector = componentHeaderIcon(rating.component),
                                contentDescription = null,
                                tint = palette.icon,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${rating.component.shortTitle} (${rating.component.examSharePercent}%)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = if (rating.total > 0) {
                                "${rating.correct}/${rating.total} (${rating.accuracyPercent}%)"
                            } else {
                                "Not in set"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = if (rating.isBelowFloor) MaterialTheme.colorScheme.error else palette.chipText
                        )
                    }
                    LinearProgressIndicator(
                        progress = { if (rating.total > 0) rating.accuracyPercent / 100f else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (rating.isBelowFloor) MaterialTheme.colorScheme.error else palette.progress,
                        trackColor = palette.track,
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            if (summary.hasWarning) {
                val belowFloorNames = summary.componentRatings
                    .filter { it.isBelowFloor }
                    .joinToString(", ") { it.component.shortTitle }
                val warningReasons = buildList {
                    if (summary.isBelowPassing) {
                        add("Weighted general average (${summary.weightedAveragePercent}%) is below the 75% passing mark.")
                    }
                    if (summary.hasComponentBelow50) {
                        add("Below 50% PRC component floor in: $belowFloorNames.")
                    }
                }
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mock_weighted_warning_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = "PRC rating warning",
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "PRC Rating Warning",
                                style = MaterialTheme.typography.titleSmall
                            )
                            warningReasons.forEach { reason ->
                                Text(
                                    text = reason,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
