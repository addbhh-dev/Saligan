package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.key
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
import androidx.compose.ui.unit.sp
import com.example.data.content.SaliganContentCatalog
import com.example.domain.assessment.ChoiceRationalizer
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
import com.example.ui.viewmodel.ActiveSessionUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AssessmentSessionScreen(
    state: ActiveSessionUiState,
    onSelectAnswer: (questionId: String, choiceIndex: Int) -> Unit,
    onLockAnswer: (questionId: String) -> Unit = {},
    onViewRationale: (questionId: String) -> Unit = onLockAnswer,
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
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.96f)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onPreviousQuestion,
                            enabled = state.currentIndex > 0,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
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
                        if (isDrill) {
                            if (!isLast) {
                                TextButton(
                                    onClick = onSubmit,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("session_end_drill_button")
                                ) {
                                    Text("Finish Drill")
                                }
                            }
                        } else if (isLast) {
                            Button(
                                onClick = { showSubmitDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("session_finish_button")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Submit Exam")
                            }
                        } else {
                            TextButton(
                                onClick = { showSubmitDialog = true },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Submit")
                            }
                            Button(
                                onClick = onNextQuestion,
                                shape = RoundedCornerShape(14.dp),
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

        val green = correctGreenColor()
        val greenContainer = correctGreenContainerColor()
        val greenOnContainer = correctGreenOnContainerColor()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = state.currentIndex to question.id,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(durationMillis = 120, delayMillis = 85)) togetherWith
                        fadeOut(animationSpec = tween(durationMillis = 85)))
                        .using(SizeTransform(clip = false))
                },
                label = "assessment_question_transition",
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) { (targetIndex, targetQuestionId) ->
                val activeQuestion = state.questions.getOrNull(targetIndex)
                    ?.takeIf { it.id == targetQuestionId }
                    ?: state.questions.firstOrNull { it.id == targetQuestionId }
                    ?: return@AnimatedContent

                key(targetIndex, activeQuestion.id) {
                    val selectedChoice = state.selectedAnswers[activeQuestion.id]
                    val isLocked = activeQuestion.id in state.lockedQuestionIds ||
                        (isDrill && activeQuestion.id in state.revealedQuestionIds)
                    val isEvaluated = isDrill && isLocked
                    val isRationaleVisible = isDrill && activeQuestion.id in state.revealedQuestionIds
                    val isFlagged = activeQuestion.id in state.flaggedQuestionIds
                    val isBookmarked = activeQuestion.id in state.bookmarkedQuestionIds
                    val domain = SaliganContentCatalog.findDomain(activeQuestion.domainId)
                    val palette = domainAccentPalette(activeQuestion.domainId)
                    val isCurrentItem = activeQuestion.id == question.id && targetIndex == state.currentIndex

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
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
                            }
                            Row {
                                if (!isDrill) {
                                    IconButton(
                                        onClick = { onToggleFlag(activeQuestion.id) },
                                        enabled = isCurrentItem,
                                        modifier = Modifier.testTag("session_flag_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Filled.OutlinedFlag,
                                            contentDescription = "Flag question for review",
                                            tint = if (isFlagged) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onToggleBookmark(activeQuestion) },
                                    enabled = isCurrentItem,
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
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = activeQuestion.stem,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 25.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(18.dp)
                            )
                        }

                        val displayOrder = remember(activeQuestion.id, state.shuffledChoiceIndicesByQuestionId) {
                            state.displayOrderFor(activeQuestion)
                        }
                        val letters = listOf("A", "B", "C", "D")

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            displayOrder.forEachIndexed { displayIndex, originalIndex ->
                                val choiceText = activeQuestion.choices.getOrElse(originalIndex) { "" }
                                val isSelected = selectedChoice == originalIndex
                                val isCorrectChoice = originalIndex == activeQuestion.correctIndex

                                val containerColor = when {
                                    isEvaluated && isCorrectChoice -> greenContainer.copy(alpha = 0.58f)
                                    isEvaluated && isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.48f)
                                    isSelected -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerLowest
                                }
                                val borderColor = when {
                                    isEvaluated && isCorrectChoice -> green.copy(alpha = 0.45f)
                                    isEvaluated && isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.error.copy(alpha = 0.38f)
                                    isSelected -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                                val badgeColor = when {
                                    isEvaluated && isCorrectChoice -> green.copy(alpha = 0.85f)
                                    isEvaluated && isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                    isSelected -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                }
                                val badgeTextColor = when {
                                    isEvaluated && isCorrectChoice -> MaterialTheme.colorScheme.onPrimary
                                    isEvaluated && isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.onError
                                    isSelected -> MaterialTheme.colorScheme.onSecondary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                val choiceTextColor = when {
                                    isEvaluated && isCorrectChoice -> greenOnContainer
                                    isEvaluated && isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.onErrorContainer
                                    isSelected -> MaterialTheme.colorScheme.onSecondaryContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = containerColor,
                                    border = BorderStroke(
                                        if (isSelected || (isEvaluated && isCorrectChoice)) 1.25.dp else 1.dp,
                                        borderColor
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(enabled = isCurrentItem && !isLocked && !state.isPaused) {
                                            onSelectAnswer(activeQuestion.id, displayIndex)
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
                                        if (isEvaluated && isCorrectChoice) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Correct choice",
                                                tint = green.copy(alpha = 0.88f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else if (isEvaluated && isSelected && !isCorrectChoice) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Incorrect choice",
                                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val displayedCorrectIndex = displayOrder.indexOf(activeQuestion.correctIndex)
                            .let { if (it >= 0) it else activeQuestion.correctIndex }
                        val displayedSelectedIndex = selectedChoice?.let { sel ->
                            displayOrder.indexOf(sel).takeIf { it >= 0 } ?: sel
                        }
                        val answeredCorrectly = selectedChoice == activeQuestion.correctIndex
                        val hasSelected = selectedChoice != null

                        if (isDrill) {
                            AnimatedVisibility(visible = isEvaluated) {
                                val isLast = targetIndex >= state.questions.lastIndex
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val feedbackContainer = when {
                                        !hasSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        answeredCorrectly -> greenContainer.copy(alpha = 0.5f)
                                        else -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.42f)
                                    }
                                    val feedbackBorder = when {
                                        !hasSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                        answeredCorrectly -> green.copy(alpha = 0.34f)
                                        else -> MaterialTheme.colorScheme.error.copy(alpha = 0.28f)
                                    }
                                    val feedbackTitleColor = when {
                                        !hasSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                        answeredCorrectly -> greenOnContainer
                                        else -> MaterialTheme.colorScheme.onErrorContainer
                                    }
                                    val feedbackIconTint = when {
                                        !hasSelected -> MaterialTheme.colorScheme.primary
                                        answeredCorrectly -> green
                                        else -> MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = feedbackContainer,
                                        border = BorderStroke(1.dp, feedbackBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("session_answer_feedback")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (answeredCorrectly || !hasSelected) Icons.Filled.CheckCircle else Icons.Filled.Close,
                                                contentDescription = null,
                                                tint = feedbackIconTint,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = when {
                                                        !hasSelected -> "Answer Key Shown"
                                                        answeredCorrectly -> "Correct!"
                                                        else -> "Wrong Answer"
                                                    },
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = feedbackTitleColor
                                                )
                                                Text(
                                                    text = when {
                                                        !hasSelected -> "Correct option is ${letters.getOrElse(displayedCorrectIndex) { "" }}."
                                                        answeredCorrectly -> "${letters.getOrElse(displayedCorrectIndex) { "" }} is the right answer."
                                                        else -> {
                                                            val pickedLabel = displayedSelectedIndex?.let { letters.getOrElse(it) { "" } }.orEmpty()
                                                            val correctLabel = letters.getOrElse(displayedCorrectIndex) { "" }
                                                            "You picked $pickedLabel • Correct answer is $correctLabel"
                                                        }
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = feedbackTitleColor.copy(alpha = 0.88f)
                                                )
                                            }
                                            if (answeredCorrectly && state.drillStreak >= 2) {
                                                SaliganPillBadge(
                                                    text = "${state.drillStreak} streak",
                                                    icon = Icons.Filled.LocalFireDepartment,
                                                    containerColor = green.copy(alpha = 0.14f),
                                                    contentColor = greenOnContainer,
                                                    monospace = true
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FilledTonalButton(
                                            onClick = { onViewRationale(activeQuestion.id) },
                                            enabled = isCurrentItem && !state.isPaused,
                                            shape = RoundedCornerShape(14.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("session_view_rationale_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Lightbulb,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isRationaleVisible) "Hide Rationale" else "View Rationale",
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                if (isLast) onSubmit() else onNextQuestion()
                                            },
                                            enabled = isCurrentItem && !state.isPaused,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag(if (isLast) "session_finish_button" else "session_next_question_button")
                                        ) {
                                            Text(
                                                text = if (isLast) "Finish Drill" else "Next Question",
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = if (isLast) Icons.Filled.CheckCircle else Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = isRationaleVisible) {
                            val perChoiceItems = remember(activeQuestion.id, displayOrder) {
                                ChoiceRationalizer.buildOrderedRationales(activeQuestion, displayOrder)
                            }
                            val cleanReference = remember(activeQuestion.referenceHint) {
                                CustomContentCodec.stripReviewReason(activeQuestion.referenceHint)
                                    .ifBlank { activeQuestion.referenceHint }
                            }

                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("session_rationale_card")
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
                                        val headerBadgeBg = when {
                                            !hasSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                            answeredCorrectly -> greenContainer.copy(alpha = 0.7f)
                                            else -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                                        }
                                        val headerBadgeFg = when {
                                            !hasSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                            answeredCorrectly -> greenOnContainer
                                            else -> MaterialTheme.colorScheme.onErrorContainer
                                        }
                                        SaliganPillBadge(
                                            text = when {
                                                !hasSelected -> "Per-Choice Analysis • Key: ${letters.getOrElse(displayedCorrectIndex) { "" }}"
                                                answeredCorrectly -> "Correct • Per-Choice Analysis"
                                                else -> "Review • Key: ${letters.getOrElse(displayedCorrectIndex) { "" }}"
                                            },
                                            containerColor = headerBadgeBg,
                                            contentColor = headerBadgeFg
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        SaliganPillBadge(
                                            text = activeQuestion.difficulty.label,
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.75f),
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.testTag("session_difficulty_badge")
                                        )
                                    }

                                    perChoiceItems.forEach { item ->
                                        val isUserPick = selectedChoice == item.originalIndex
                                        val rowContainer = when {
                                            item.isCorrect -> greenContainer.copy(alpha = 0.42f)
                                            isUserPick -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.36f)
                                            else -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.68f)
                                        }
                                        val rowBorder = when {
                                            item.isCorrect -> green.copy(alpha = 0.32f)
                                            isUserPick -> MaterialTheme.colorScheme.error.copy(alpha = 0.28f)
                                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)
                                        }
                                        val letterBg = when {
                                            item.isCorrect -> green.copy(alpha = 0.85f)
                                            isUserPick -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        }
                                        val letterFg = when {
                                            item.isCorrect -> MaterialTheme.colorScheme.onPrimary
                                            isUserPick -> MaterialTheme.colorScheme.onError
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = rowContainer,
                                            border = BorderStroke(1.dp, rowBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("session_choice_rationale_${item.displayIndex}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = letterBg,
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = letters.getOrElse(item.displayIndex) { "${item.displayIndex + 1}" },
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    fontFamily = JetBrainsMonoFamily,
                                                                    fontWeight = FontWeight.Bold
                                                                ),
                                                                color = letterFg
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = item.choiceText,
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (item.isCorrect) {
                                                        Text(
                                                            text = "Correct",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                            color = green
                                                        )
                                                    } else if (isUserPick) {
                                                        Text(
                                                            text = "Your pick",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = item.explanation,
                                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f)
                                                )
                                            }
                                        }
                                    }

                                    if (cleanReference.isNotBlank()) {
                                        Text(
                                            text = "Reference: $cleanReference",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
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
                            isCurrent -> MaterialTheme.colorScheme.secondary
                            flagged -> MaterialTheme.colorScheme.surfaceContainerHigh
                            answered -> MaterialTheme.colorScheme.surfaceContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerLowest
                        }
                        val fg = when {
                            isCurrent -> MaterialTheme.colorScheme.onSecondary
                            flagged || answered -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            border = BorderStroke(
                                if (isCurrent) 2.dp else 1.dp,
                                if (isCurrent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                            ),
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
