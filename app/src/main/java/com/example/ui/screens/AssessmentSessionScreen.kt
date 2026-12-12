package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.SaliganContentCatalog
import com.example.domain.importer.CustomContentCodec
import com.example.domain.model.AssessmentMode
import com.example.domain.model.Question
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.domainAccentPalette
import com.example.ui.components.formatDurationTimer
import com.example.ui.components.saliganBaseBackground
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalIsSaliganDark
import com.example.ui.viewmodel.ActiveSessionUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AssessmentSessionScreen(
    state: ActiveSessionUiState,
    onSelectAnswer: (questionId: String, choiceIndex: Int) -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onToggleFlag: (String) -> Unit,
    onToggleBookmark: (Question) -> Unit,
    onTogglePause: () -> Unit,
    onSubmit: () -> Unit,
    onAbandon: () -> Unit
) {
    var showLeaveDialog by remember { mutableStateOf(false) }
    var showSubmitDialog by remember { mutableStateOf(false) }
    var showNavigatorSheet by remember { mutableStateOf(false) }

    BackHandler { showLeaveDialog = true }

    val question = state.currentQuestion
    val isDrill = state.mode == AssessmentMode.PRACTICE_DRILL
    val remaining = state.remainingSeconds
    val isLowTime = remaining != null && remaining <= 300
    val questionPalette = question?.let { domainAccentPalette(it.domainId) }

    Scaffold(
        modifier = Modifier.saliganBaseBackground(),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = state.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Item ${state.currentIndex + 1} of ${state.questions.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { showLeaveDialog = true },
                            modifier = Modifier.testTag("session_close_button")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Exit assessment")
                        }
                    },
                    actions = {
                        if (remaining != null) {
                            SaliganPillBadge(
                                text = formatDurationTimer(remaining),
                                icon = Icons.Filled.Timer,
                                containerColor = if (isLowTime) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (isLowTime) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                monospace = true
                            )
                            IconButton(
                                onClick = onTogglePause,
                                modifier = Modifier.testTag("session_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (state.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                    contentDescription = if (state.isPaused) "Resume timer" else "Pause timer"
                                )
                            }
                        } else if (isDrill && state.drillStreak > 0) {
                            SaliganPillBadge(
                                text = "${state.drillStreak} streak",
                                icon = Icons.Filled.LocalFireDepartment,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                monospace = true
                            )
                        }

                        if (!isDrill) {
                            IconButton(
                                onClick = { showNavigatorSheet = true },
                                modifier = Modifier.testTag("session_navigator_button")
                            ) {
                                Icon(Icons.Filled.GridView, contentDescription = "Open question navigator")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
                LinearProgressIndicator(
                    progress = {
                        if (state.questions.isEmpty()) 0f
                        else (state.currentIndex + 1).toFloat() / state.questions.size
                    },
                    color = questionPalette?.progress ?: MaterialTheme.colorScheme.primary,
                    trackColor = questionPalette?.track ?: MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
            }
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 4.dp,
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPreviousQuestion,
                        enabled = state.currentIndex > 0,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("session_prev_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Prev")
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    val isLast = state.currentIndex >= state.questions.lastIndex
                    if (isLast) {
                        Button(
                            onClick = {
                                if (isDrill) onSubmit() else showSubmitDialog = true
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("session_finish_button")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isDrill) "Finish Drill" else "Submit Exam")
                        }
                    } else {
                        if (!isDrill) {
                            TextButton(
                                onClick = { showSubmitDialog = true },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Submit")
                            }
                        }
                        Button(
                            onClick = onNextQuestion,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("session_next_button")
                        ) {
                            Text("Next")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        if (question == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Preparing questions...", style = MaterialTheme.typography.titleMedium)
            }
            return@Scaffold
        }

        val selectedChoice = state.selectedAnswers[question.id]
        val isRevealed = isDrill && question.id in state.revealedQuestionIds
        val isFlagged = question.id in state.flaggedQuestionIds
        val isBookmarked = question.id in state.bookmarkedQuestionIds
        val domain = SaliganContentCatalog.findDomain(question.domainId)
        val palette = domainAccentPalette(question.domainId)
        val green = correctGreenColor()
        val greenContainer = correctGreenContainerColor()
        val greenOnContainer = correctGreenOnContainerColor()
        val isDark = LocalIsSaliganDark.current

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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                        if (domain != null) {
                            SaliganPillBadge(
                                text = "${domain.code} • ${domain.shortTitle}",
                                containerColor = palette.chipContainer,
                                contentColor = palette.chipText,
                                borderColor = palette.border
                            )
                        }
                        SaliganPillBadge(
                            text = question.difficulty.label,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row {
                        if (!isDrill) {
                            IconButton(
                                onClick = { onToggleFlag(question.id) },
                                modifier = Modifier.testTag("session_flag_button")
                            ) {
                                Icon(
                                    imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Filled.OutlinedFlag,
                                    contentDescription = "Flag question for review",
                                    tint = if (isFlagged) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { onToggleBookmark(question) },
                            modifier = Modifier.testTag("session_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark question",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = question.stem,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(18.dp)
                    )
                }

                val displayOrder = remember(question.id, state.shuffledChoiceIndicesByQuestionId) {
                    state.displayOrderFor(question)
                }
                val letters = listOf("A", "B", "C", "D")

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    displayOrder.forEachIndexed { displayIndex, originalIndex ->
                        val choiceText = question.choices.getOrElse(originalIndex) { "" }
                        val isSelected = selectedChoice == originalIndex
                        val isCorrectChoice = originalIndex == question.correctIndex

                        val containerColor = when {
                            isRevealed && isCorrectChoice -> greenContainer
                            isRevealed && isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.errorContainer
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerLowest
                        }
                        val borderColor = when {
                            isRevealed && isCorrectChoice -> green
                            isRevealed && isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.error
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        val badgeColor = when {
                            isRevealed && isCorrectChoice -> green
                            isRevealed && isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.error
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                        val badgeTextColor = when {
                            isRevealed && isCorrectChoice -> if (isDark) Color(0xFF06291C) else Color.White
                            isRevealed && isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.onError
                            isSelected -> MaterialTheme.colorScheme.onPrimary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        val choiceTextColor = when {
                            isRevealed && isCorrectChoice -> greenOnContainer
                            isRevealed && isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.onErrorContainer
                            isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = containerColor,
                            border = BorderStroke(if (isSelected || (isRevealed && isCorrectChoice)) 1.5.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable(enabled = !isRevealed && !state.isPaused) {
                                    onSelectAnswer(question.id, displayIndex)
                                }
                                .testTag("session_choice_${displayIndex}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = badgeColor,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = letters.getOrElse(displayIndex) { "${displayIndex + 1}" },
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                            color = badgeTextColor
                                        )
                                    }
                                }
                                Text(
                                    text = choiceText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = choiceTextColor,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = isRevealed) {
                    val answeredCorrectly = selectedChoice == question.correctIndex
                    val displayedCorrectIndex = displayOrder.indexOf(question.correctIndex)
                        .let { if (it >= 0) it else question.correctIndex }
                    val displayedRationale = remember(question.id, displayOrder) {
                        formatRationaleForDisplayOrder(
                            rawRationale = question.rationale,
                            displayOrder = displayOrder,
                            originalCorrectIndex = question.correctIndex
                        )
                    }
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = if (answeredCorrectly) greenContainer else MaterialTheme.colorScheme.errorContainer
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (answeredCorrectly) green.copy(alpha = 0.6f) else MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("session_rationale_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (answeredCorrectly) "Correct! Board Rationale" else "Review Point • Correct Answer: ${letters.getOrElse(displayedCorrectIndex) { "" }}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (answeredCorrectly) greenOnContainer else MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = displayedRationale,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (answeredCorrectly) greenOnContainer else MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Reference: ${question.referenceHint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = (if (answeredCorrectly) greenOnContainer else MaterialTheme.colorScheme.onErrorContainer).copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (state.isPaused) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.94f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text("Exam Timer Paused", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "Take a breath. Your remaining time and answers are preserved.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onTogglePause, modifier = Modifier.height(48.dp)) {
                            Text("Resume Exam")
                        }
                    }
                }
            }
        }
    }

    if (showNavigatorSheet) {
        ModalBottomSheet(onDismissRequest = { showNavigatorSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Question Navigator",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Answered: ${state.selectedAnswers.size}/${state.questions.size} • Flagged: ${state.flaggedQuestionIds.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.questions.forEachIndexed { idx, q ->
                        val answered = q.id in state.selectedAnswers
                        val flagged = q.id in state.flaggedQuestionIds
                        val isCurrent = idx == state.currentIndex

                        val bg = when {
                            isCurrent -> MaterialTheme.colorScheme.primary
                            flagged -> MaterialTheme.colorScheme.primaryContainer
                            answered -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                        val fg = when {
                            isCurrent -> MaterialTheme.colorScheme.onPrimary
                            flagged || answered -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            border = if (isCurrent) BorderStroke(2.dp, MaterialTheme.colorScheme.secondary) else null,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onGoToQuestion(idx)
                                    showNavigatorSheet = false
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                    color = fg
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSubmitDialog) {
        val unanswered = state.questions.size - state.selectedAnswers.size
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text("Submit Assessment?") },
            text = {
                Text(
                    buildString {
                        append("Answered ${state.selectedAnswers.size} of ${state.questions.size} items.")
                        if (unanswered > 0) append("\n$unanswered items are still unanswered.")
                        if (state.flaggedQuestionIds.isNotEmpty()) append("\n${state.flaggedQuestionIds.size} items are flagged for review.")
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        onSubmit()
                    },
                    modifier = Modifier.testTag("confirm_submit_exam_button")
                ) {
                    Text("Submit Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text("Keep Reviewing")
                }
            }
        )
    }

    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            title = { Text("Leave Current Session?") },
            text = { Text("Your current session progress will not be saved as a completed attempt.") },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveDialog = false
                        onAbandon()
                    },
                    modifier = Modifier.testTag("confirm_leave_session_button")
                ) {
                    Text("Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) {
                    Text("Continue")
                }
            }
        )
    }
}

private val bracketStartRegex = Regex("^\\s*\\[([A-Za-z])(?:\\s*-\\s*[^\\]]+)?]")

private fun formatRationaleForDisplayOrder(
    rawRationale: String,
    displayOrder: List<Int>,
    originalCorrectIndex: Int
): String {
    val lines = rawRationale.trim().lines()
    val hasBracketedLines = lines.any { bracketStartRegex.containsMatchIn(it) }
    if (!hasBracketedLines || displayOrder.isEmpty()) {
        return rawRationale
    }
    val choiceCount = displayOrder.size.coerceAtLeast(originalCorrectIndex + 1)
    val perOriginalChoice = CustomContentCodec.parsePerChoiceRationales(
        rawRationale = rawRationale,
        correctIndex = originalCorrectIndex,
        choiceCount = choiceCount
    )
    if (perOriginalChoice.all { it.isBlank() }) return rawRationale

    val reordered = displayOrder.map { origIdx -> perOriginalChoice.getOrElse(origIdx) { "" } }
    val newCorrectIdx = displayOrder.indexOf(originalCorrectIndex).let { if (it >= 0) it else 0 }
    val formatted = CustomContentCodec.formatPerChoiceRationales(reordered, newCorrectIdx)
    return formatted.ifBlank { rawRationale }
}
