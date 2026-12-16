package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.flashcards.ConfidenceRating
import com.example.domain.flashcards.FlashcardSrsState
import com.example.domain.model.BleptComponent
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.warningAmberColor
import com.example.ui.components.warningAmberContainerColor
import com.example.ui.components.warningAmberOnContainerColor
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.FlashcardsUiState
import com.example.ui.viewmodel.StudyFlashcard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsScreen(
    state: FlashcardsUiState,
    onBack: () -> Unit,
    onSelectComponent: (BleptComponent?) -> Unit,
    onSetSprintSize: (Int) -> Unit,
    onShuffle: () -> Unit,
    onFlipCard: () -> Unit,
    onRevealHint: () -> Unit,
    onSelectChoice: (Int) -> Unit,
    onRateCard: (ConfidenceRating) -> Unit,
    onStartNewSprint: (onlyMissed: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val animatedTotalXp by animateIntAsState(
        targetValue = state.lifetimeStats.totalXp,
        animationSpec = tween(durationMillis = 350),
        label = "flashcard_total_xp"
    )
    val rank = state.lifetimeStats.rank

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Flashcard Sprint",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Lv. ${rank.level} ${rank.title} • SM-2 Spaced Review",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("flashcards_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onShuffle,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("flashcards_shuffle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shuffle,
                            contentDescription = "Shuffle deck"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            )
        },
        modifier = modifier.fillMaxSize()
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
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Slim Round Progress & XP/Streak Strip
                GamifiedHudCard(
                    state = state,
                    animatedTotalXp = animatedTotalXp,
                    onToggleSprintSize = {
                        val nextSize = when (state.sprintSize) {
                            10 -> 20
                            20 -> 30
                            else -> 10
                        }
                        onSetSprintSize(nextSize)
                    }
                )

                // Component filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chipColors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    FilterChip(
                        selected = state.selectedComponent == null,
                        onClick = { onSelectComponent(null) },
                        label = { Text("All") },
                        colors = chipColors,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("flashcards_filter_all")
                    )
                    BleptComponent.entries.forEach { comp ->
                        FilterChip(
                            selected = state.selectedComponent == comp,
                            onClick = { onSelectComponent(comp) },
                            label = { Text(comp.shortTitle) },
                            colors = chipColors,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("flashcards_filter_${comp.name.lowercase()}")
                        )
                    }
                }

                // Floating reward / choice feedback
                AnimatedVisibility(
                    visible = state.lastRewardBanner != null && !state.sprintComplete,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val pickedWrong = state.isFlipped &&
                        state.selectedChoiceIndex != null &&
                        state.currentCard?.twoOptionQuiz?.choices?.getOrNull(state.selectedChoiceIndex)?.isCorrect == false
                    val bannerContainer = when {
                        pickedWrong -> MaterialTheme.colorScheme.errorContainer
                        state.currentStreak >= 2 -> warningAmberContainerColor()
                        else -> correctGreenContainerColor()
                    }
                    val bannerContent = when {
                        pickedWrong -> MaterialTheme.colorScheme.onErrorContainer
                        state.currentStreak >= 2 -> warningAmberOnContainerColor()
                        else -> correctGreenOnContainerColor()
                    }
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = bannerContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("flashcards_reward_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when {
                                    pickedWrong -> Icons.Filled.Cancel
                                    state.currentStreak >= 2 -> Icons.Filled.Bolt
                                    else -> Icons.Filled.Star
                                },
                                contentDescription = null,
                                tint = bannerContent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = state.lastRewardBanner.orEmpty(),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = bannerContent
                            )
                        }
                    }
                }

                if (state.sprintComplete) {
                    SprintCompleteCard(
                        state = state,
                        onPlayAnother = { onStartNewSprint(false) },
                        onReviewMissed = { onStartNewSprint(true) },
                        onBackHome = onBack
                    )
                } else {
                    val activeCard = state.currentCard
                    if (activeCard == null) {
                        EmptyFlashcardsCard(onResetAll = { onSelectComponent(null) })
                    } else {
                        FlipFlashcardView(
                            card = activeCard,
                            cardSrs = state.currentCardSrs,
                            isFlipped = state.isFlipped,
                            hintRevealed = state.hintRevealed,
                            selectedChoiceIndex = state.selectedChoiceIndex,
                            onFlip = onFlipCard,
                            onSelectChoice = onSelectChoice
                        )

                        if (!state.isFlipped) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onRevealHint,
                                    enabled = !state.hintRevealed,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .height(48.dp)
                                        .testTag("flashcards_hint_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lightbulb,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (state.hintRevealed) "Hint shown" else "Hint", maxLines = 1)
                                }
                                Button(
                                    onClick = onFlipCard,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .height(48.dp)
                                        .testTag("flashcards_flip_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.FlipCameraAndroid,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Flip Card", maxLines = 1)
                                }
                            }
                        } else {
                            ConfidenceRatingBar(
                                intervalPreviews = state.intervalPreviews,
                                onRate = onRateCard
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun TwoOptionChoicesSection(
    choices: List<com.example.ui.viewmodel.TwoOptionChoice>,
    onSelectChoice: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("flashcards_two_options_container"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Pick an option (flips card)",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        choices.forEachIndexed { index, choice ->
            val labelLetter = ('A' + index).toString()
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onSelectChoice(index) }
                    .testTag("flashcards_choice_$index")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = labelLetter,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Text(
                        text = choice.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfidenceRatingBar(
    intervalPreviews: Map<ConfidenceRating, String>,
    onRate: (ConfidenceRating) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("flashcards_confidence_bar"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "How confident were you? (SM-2 interval)",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConfidenceRating.entries.forEach { rating ->
                val intervalText = intervalPreviews[rating] ?: "1d"
                val buttonTag = "flashcards_rate_${rating.name.lowercase()}"
                when (rating) {
                    ConfidenceRating.AGAIN -> {
                        OutlinedButton(
                            onClick = { onRate(rating) },
                            shape = MaterialTheme.shapes.medium,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = warningAmberColor()
                            ),
                            border = BorderStroke(1.dp, warningAmberColor().copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .testTag(buttonTag)
                        ) {
                            RatingButtonLabel(title = rating.label, interval = intervalText)
                        }
                    }
                    ConfidenceRating.HARD -> {
                        FilledTonalButton(
                            onClick = { onRate(rating) },
                            shape = MaterialTheme.shapes.medium,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .testTag(buttonTag)
                        ) {
                            RatingButtonLabel(title = rating.label, interval = intervalText)
                        }
                    }
                    ConfidenceRating.GOOD -> {
                        Button(
                            onClick = { onRate(rating) },
                            shape = MaterialTheme.shapes.medium,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .testTag(buttonTag)
                        ) {
                            RatingButtonLabel(title = rating.label, interval = intervalText)
                        }
                    }
                    ConfidenceRating.EASY -> {
                        val easyContentColor = if (com.example.ui.theme.LocalIsSaliganDark.current) {
                            com.example.ui.theme.SemanticGreenOnSolidDark
                        } else {
                            Color.White
                        }
                        Button(
                            onClick = { onRate(rating) },
                            shape = MaterialTheme.shapes.medium,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = correctGreenColor(),
                                contentColor = easyContentColor
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .testTag(buttonTag)
                        ) {
                            RatingButtonLabel(title = rating.label, interval = intervalText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RatingButtonLabel(
    title: String,
    interval: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1
        )
        Text(
            text = interval,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
            maxLines = 1
        )
    }
}

@Composable
private fun GamifiedHudCard(
    state: FlashcardsUiState,
    animatedTotalXp: Int,
    onToggleSprintSize: () -> Unit
) {
    val multLabel = if (state.comboMultiplier % 1.0 == 0.0) {
        "${state.comboMultiplier.toInt()}x"
    } else {
        "${state.comboMultiplier}x"
    }
    val masteredCount = state.masteredCardIds.size
    val targetCount = state.sprintTargetCount.coerceAtLeast(1)

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("flashcards_hud_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "$animatedTotalXp XP",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (state.currentStreak >= 2) {
                                warningAmberColor()
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (state.currentStreak >= 2) {
                                "${state.currentStreak}•$multLabel"
                            } else {
                                "${state.currentStreak}"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (state.currentStreak >= 2) {
                                warningAmberColor()
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    if (state.dueCount > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${state.dueCount} due",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (state.sessionXp > 0) {
                        Text(
                            text = "+${state.sessionXp}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = correctGreenColor()
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$masteredCount/${state.sprintTargetCount}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .widthIn(min = 48.dp)
                            .clip(MaterialTheme.shapes.small)
                            .clickable(onClick = onToggleSprintSize)
                            .testTag("flashcards_sprint_size_button")
                    ) {
                        Text(
                            text = "• ${state.sprintSize}c",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (masteredCount.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                strokeCap = StrokeCap.Butt
            )
        }
    }
}

@Composable
private fun FlipFlashcardView(
    card: StudyFlashcard,
    cardSrs: FlashcardSrsState?,
    isFlipped: Boolean,
    hintRevealed: Boolean,
    selectedChoiceIndex: Int?,
    onFlip: () -> Unit,
    onSelectChoice: (Int) -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "flashcard_flip_rotation"
    )
    val density = LocalDensity.current.density
    val palette = componentAccentPalette(card.component)
    val showBack = rotation > 90f
    val srsLabel = when {
        cardSrs == null -> "New"
        cardSrs.isDue(System.currentTimeMillis()) -> "Due"
        else -> "Int ${cardSrs.intervalDays}d"
    }

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = if (showBack) {
                MaterialTheme.colorScheme.surfaceContainerLow
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (showBack) correctGreenColor().copy(alpha = 0.65f) else palette.border.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 310.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .clip(MaterialTheme.shapes.extraLarge)
            .clickable(onClick = onFlip)
            .testTag("flashcards_active_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 310.dp)
                .graphicsLayer {
                    if (showBack) {
                        rotationY = 180f
                    }
                }
                .padding(22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 266.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SaliganPillBadge(
                            text = card.component.shortTitle,
                            containerColor = palette.chipContainer,
                            contentColor = palette.chipText
                        )
                        SaliganPillBadge(
                            text = card.cardType,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SaliganPillBadge(
                            text = srsLabel,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            monospace = true
                        )
                    }
                    Text(
                        text = if (showBack) "ANSWER" else "PROMPT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (showBack) correctGreenColor() else MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (showBack && selectedChoiceIndex != null) {
                        val pickedChoice = card.twoOptionQuiz?.choices?.getOrNull(selectedChoiceIndex)
                        if (pickedChoice != null) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = if (pickedChoice.isCorrect) {
                                    correctGreenContainerColor()
                                } else {
                                    MaterialTheme.colorScheme.errorContainer
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("flashcards_choice_feedback")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (pickedChoice.isCorrect) {
                                            Icons.Filled.CheckCircle
                                        } else {
                                            Icons.Filled.Cancel
                                        },
                                        contentDescription = null,
                                        tint = if (pickedChoice.isCorrect) {
                                            correctGreenOnContainerColor()
                                        } else {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (pickedChoice.isCorrect) {
                                            "Your pick was right!"
                                        } else {
                                            "Picked: ${pickedChoice.text}"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (pickedChoice.isCorrect) {
                                            correctGreenOnContainerColor()
                                        } else {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        },
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = if (showBack) card.back else card.front,
                        style = if (showBack) {
                            MaterialTheme.typography.bodyLarge
                        } else {
                            MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                        },
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (!showBack && hintRevealed && card.hint.isNotBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = warningAmberContainerColor(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("flashcards_hint_box")
                        ) {
                            Text(
                                text = "Hint: ${card.hint}",
                                style = MaterialTheme.typography.bodySmall,
                                color = warningAmberOnContainerColor(),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    val quiz = card.twoOptionQuiz
                    if (!showBack && quiz != null && quiz.choices.isNotEmpty()) {
                        TwoOptionChoicesSection(
                            choices = quiz.choices,
                            onSelectChoice = onSelectChoice
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = card.topicCode.ifBlank { card.topicTitle },
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = when {
                            showBack -> "Tap to see prompt"
                            card.twoOptionQuiz != null -> "Pick choice or tap card"
                            else -> "Tap card to flip"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun SprintCompleteCard(
    state: FlashcardsUiState,
    onPlayAnother: () -> Unit,
    onReviewMissed: () -> Unit,
    onBackHome: () -> Unit
) {
    val rank = state.lifetimeStats.rank
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("flashcards_sprint_complete_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = warningAmberContainerColor(),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Sprint complete trophy",
                        tint = warningAmberOnContainerColor(),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Text(
                text = "Sprint Complete!",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "You reviewed ${state.masteredCardIds.size} cards with SM-2 scheduling and earned a +25 XP completion bonus.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SprintResultStat(
                    label = "Earned",
                    value = "+${state.sessionXp} XP",
                    modifier = Modifier.weight(1f)
                )
                SprintResultStat(
                    label = "Best Streak",
                    value = "${state.bestSessionStreak}",
                    modifier = Modifier.weight(1f)
                )
                SprintResultStat(
                    label = "Accuracy",
                    value = "${state.firstTryAccuracyPercent}%",
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Lv. ${rank.level} ${rank.title}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "${state.lifetimeStats.totalXp} Total XP • Best ${state.lifetimeStats.bestStreak}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = {
                        (rank.xpIntoLevel.toFloat() / rank.xpForNextLevel.toFloat()).coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(MaterialTheme.shapes.small),
                    strokeCap = StrokeCap.Round
                )
            }

            Button(
                onClick = onPlayAnother,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("flashcards_play_again_button")
            ) {
                Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Play Next Round", maxLines = 1)
            }

            if (state.missedCards.isNotEmpty()) {
                FilledTonalButton(
                    onClick = onReviewMissed,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("flashcards_review_missed_button")
                ) {
                    Text("Practice Missed Cards (${state.missedCards.size})", maxLines = 1)
                }
            }

            OutlinedButton(
                onClick = onBackHome,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("flashcards_done_home_button")
            ) {
                Text("Back to Home", maxLines = 1)
            }
        }
    }
}

@Composable
private fun SprintResultStat(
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
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyFlashcardsCard(onResetAll: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "No flashcards in this filter yet",
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedButton(
                onClick = onResetAll,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Show All Components")
            }
        }
    }
}
