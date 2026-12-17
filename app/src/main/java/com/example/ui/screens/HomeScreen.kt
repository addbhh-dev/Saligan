package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.NetworkConnectivityHelper
import com.example.data.local.DailyQuestType
import com.example.data.local.FlashcardLifetimeStats
import com.example.data.local.LinkOpenTarget
import com.example.data.local.LinkedAppEntity
import com.example.data.repository.SaliganRepository
import com.example.data.repository.WeakAreaItem
import com.example.domain.LinkUrlValidator
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.StreakPetHomeCard
import com.example.ui.components.StreakPetSanctuaryDialog
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.warningAmberContainerColor
import com.example.ui.components.warningAmberOnContainerColor
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.ComponentProgress
import com.example.ui.viewmodel.ContinueActivity
import com.example.ui.viewmodel.CoverageStatsUiState
import com.example.ui.viewmodel.HomeUiState
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenSettings: () -> Unit,
    onContinueActivity: (ContinueActivity) -> Unit = {},
    onOpenWeakArea: (String) -> Unit,
    onStartPractice: () -> Unit = {},
    onOpenLearn: () -> Unit = {},
    onOpenFlashcards: () -> Unit = {},
    onOpenAttemptResult: (Long) -> Unit = {},
    onOpenLinkedAppWebView: (linkId: Long, offlineMode: Boolean) -> Unit = { _, _ -> },
    onEnsureGurongPinoyLink: suspend () -> LinkedAppEntity = {
        LinkedAppEntity(
            title = SaliganRepository.GURONG_PINOY_TITLE,
            url = SaliganRepository.GURONG_PINOY_URL,
            openIn = LinkOpenTarget.IN_SALIGAN.name
        )
    },
    onSaveGurongPinoyLink: (title: String, url: String, openIn: LinkOpenTarget, onResult: (Result<Unit>) -> Unit) -> Unit = { _, _, _, _ -> },
    onClaimStreakMilestone: (Int) -> String? = { null },
    onFeedStreakPet: () -> Result<String> = { Result.failure(IllegalStateException("Unavailable")) },
    onPetStreakCompanion: () -> String = { "" },
    onBuyOrEquipPetAccessory: (String) -> Result<String> = { Result.failure(IllegalStateException("Unavailable")) },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var weakAreasExpanded by rememberSaveable { mutableStateOf(false) }
    var showEditGurongPinoyDialog by rememberSaveable { mutableStateOf(false) }
    var showPetSanctuaryDialog by rememberSaveable { mutableStateOf(false) }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val effectiveGurongPinoyLink = state.gurongPinoyLink ?: remember {
        LinkedAppEntity(
            id = 0L,
            title = SaliganRepository.GURONG_PINOY_TITLE,
            url = SaliganRepository.GURONG_PINOY_URL,
            openIn = LinkOpenTarget.IN_SALIGAN.name
        )
    }

    fun handleOpenGurongPinoy(forceOffline: Boolean = false) {
        scope.launch {
            val resolvedLink = if (effectiveGurongPinoyLink.id > 0L) {
                effectiveGurongPinoyLink
            } else {
                onEnsureGurongPinoyLink()
            }
            if (forceOffline && state.gurongPinoyHasOfflineCopy) {
                onOpenLinkedAppWebView(resolvedLink.id, true)
                return@launch
            }
            val online = NetworkConnectivityHelper.isOnline(context)
            if (!online) {
                if (state.gurongPinoyHasOfflineCopy) {
                    onOpenLinkedAppWebView(resolvedLink.id, true)
                } else {
                    showMessage("This link needs internet")
                }
                return@launch
            }

            val target = LinkOpenTarget.fromRaw(resolvedLink.openIn)
            if (target == LinkOpenTarget.BROWSER) {
                if (LinkUrlValidator.isSafeWebUrl(resolvedLink.url)) {
                    val opened = runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(resolvedLink.url)))
                    }.isSuccess
                    if (!opened) {
                        showMessage("No browser app found to open this link.")
                    }
                } else {
                    showMessage("Only http and https links are allowed.")
                }
            } else {
                onOpenLinkedAppWebView(resolvedLink.id, false)
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Greeting + countdown + Settings
            item {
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
                            text = "${state.greeting}, Teacher",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${state.daysUntilExam} days until the March 21, 2027 BLEPT",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Open Settings",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // 2. 7-Day Streak Pet & Daily Quests
            item(key = "home_streak_pet_card") {
                StreakPetHomeCard(
                    streakState = state.streakPetState,
                    onOpenSanctuary = { showPetSanctuaryDialog = true },
                    onGoToQuest = { questType ->
                        when (questType) {
                            DailyQuestType.STUDY_LESSON -> onOpenLearn()
                            DailyQuestType.ANSWER_QUESTIONS -> onStartPractice()
                            DailyQuestType.REVIEW_FLASHCARDS -> onOpenFlashcards()
                        }
                    },
                    onClaimMilestone = { day ->
                        val msg = onClaimStreakMilestone(day)
                        if (!msg.isNullOrBlank()) showMessage(msg)
                    }
                )
            }

            // 3. Overall BLEPT Readiness analytics
            item {
                OverallReadinessFigureCard(stats = state.coverageStats)
            }

            // 4. Weak areas
            item {
                WeakAreasExpandableCard(
                    weakAreas = state.weakAreas,
                    expanded = weakAreasExpanded,
                    onToggleExpand = { weakAreasExpanded = !weakAreasExpanded },
                    onOpenWeakArea = onOpenWeakArea
                )
            }

            // 5. Gurong Pinoy button (same Linked Apps capabilities: open in app/browser, offline copy, edit)
            item {
                GurongPinoyHomeCard(
                    link = effectiveGurongPinoyLink,
                    hasSavedCopy = state.gurongPinoyHasOfflineCopy,
                    onOpen = { handleOpenGurongPinoy(forceOffline = false) },
                    onOpenOffline = { handleOpenGurongPinoy(forceOffline = true) },
                    onEdit = { showEditGurongPinoyDialog = true }
                )
            }

            // 6. Gamified Flashcard Sprint button
            item {
                FlashcardsHomeCard(
                    stats = state.flashcardStats,
                    onClick = onOpenFlashcards
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .testTag("home_snackbar_host")
        )
    }

    if (showEditGurongPinoyDialog) {
        AddEditLinkedAppDialog(
            editingLink = effectiveGurongPinoyLink,
            onDismiss = { showEditGurongPinoyDialog = false },
            onConfirm = { title, url, openIn ->
                onSaveGurongPinoyLink(title, url, openIn) { result ->
                    if (result.isSuccess) {
                        showEditGurongPinoyDialog = false
                        showMessage("Link updated")
                    } else {
                        showMessage(result.exceptionOrNull()?.message ?: "Could not save link")
                    }
                }
            }
        )
    }
    if (showPetSanctuaryDialog) {
        StreakPetSanctuaryDialog(
            streakState = state.streakPetState,
            onDismiss = { showPetSanctuaryDialog = false },
            onGoToQuest = { questType ->
                when (questType) {
                    DailyQuestType.STUDY_LESSON -> onOpenLearn()
                    DailyQuestType.ANSWER_QUESTIONS -> onStartPractice()
                    DailyQuestType.REVIEW_FLASHCARDS -> onOpenFlashcards()
                }
            },
            onClaimMilestone = { day ->
                val msg = onClaimStreakMilestone(day)
                if (!msg.isNullOrBlank()) showMessage(msg)
            },
            onFeedPet = {
                onFeedStreakPet()
                    .onSuccess { showMessage(it) }
                    .onFailure { showMessage(it.message ?: "Could not feed pet") }
            },
            onPetCompanion = {
                val msg = onPetStreakCompanion()
                if (msg.isNotBlank()) showMessage(msg)
            },
            onBuyOrEquipAccessory = { id ->
                onBuyOrEquipPetAccessory(id)
                    .onSuccess { showMessage(it) }
                    .onFailure { showMessage(it.message ?: "Could not update accessory") }
            }
        )
    }
}

@Composable
private fun WeakAreasExpandableCard(
    weakAreas: List<WeakAreaItem>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenWeakArea: (String) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(
            width = 1.dp,
            color = if (expanded) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onToggleExpand)
            .testTag("home_weak_areas_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Weak areas",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse weak areas" else "Expand weak areas",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    if (weakAreas.isEmpty()) {
                        Text(
                            text = "All BLEPT domains are at or above 75% readiness.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Weighted by exam share. Tap an area to start a 15-item drill.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        weakAreas.forEachIndexed { index, item ->
                            if (index > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { onOpenWeakArea(item.domain.id) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag("weak_area_row_${item.domain.id}"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = item.domain.shortTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${item.domain.code} • ${item.domain.tosWeightPercent}% of ${item.domain.component.shortTitle} • ${item.examSharePercent}% of BLEPT",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                SaliganPillBadge(
                                    text = "${item.masteryPercent}%",
                                    icon = Icons.Filled.WarningAmber,
                                    containerColor = warningAmberContainerColor(),
                                    contentColor = warningAmberOnContainerColor(),
                                    monospace = true
                                )
                            }
                        }
                    }
                }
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
private fun GurongPinoyHomeCard(
    link: LinkedAppEntity,
    hasSavedCopy: Boolean,
    onOpen: () -> Unit,
    onOpenOffline: () -> Unit,
    onEdit: () -> Unit
) {
    val openTarget = LinkOpenTarget.fromRaw(link.openIn)
    val cleanUrl = remember(link.url) {
        link.url.removePrefix("https://").removePrefix("http://")
    }

    val isDark = com.example.ui.theme.LocalIsSaliganDark.current
    val gpCardBorder = if (isDark) {
        MaterialTheme.colorScheme.outlineVariant
    } else {
        Color(0xFFFFB300).copy(alpha = 0.55f)
    }
    val gpBadgeBg = if (isDark) {
        com.example.ui.theme.GenEdMutedGoldDark.copy(alpha = 0.14f)
    } else {
        Color(0xFFFFF8E1)
    }
    val gpBadgeBorder = if (isDark) {
        com.example.ui.theme.GenEdMutedGoldDark.copy(alpha = 0.35f)
    } else {
        Color(0xFFFFC107).copy(alpha = 0.6f)
    }
    val gpStarTint = if (isDark) {
        com.example.ui.theme.GenEdMutedGoldDark
    } else {
        Color(0xFFF57F17)
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, gpCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onOpen)
            .testTag("home_gurong_pinoy_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = gpBadgeBg,
                border = BorderStroke(1.dp, gpBadgeBorder),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Gurong Pinoy Star Icon",
                        tint = gpStarTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = link.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${openTarget.label} • $cleanUrl",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (hasSavedCopy) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(MaterialTheme.shapes.small)
                        .clickable(onClick = onOpenOffline)
                        .padding(horizontal = 2.dp)
                        .testTag("home_gurong_pinoy_offline_badge")
                ) {
                    SaliganPillBadge(
                        text = "Offline",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        icon = Icons.Filled.OfflinePin
                    )
                }
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_gurong_pinoy_edit_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit ${link.title} link settings",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FlashcardsHomeCard(
    stats: FlashcardLifetimeStats,
    onClick: () -> Unit
) {
    val rank = stats.rank
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("home_flashcards_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Style,
                        contentDescription = "Flashcard Sprint",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Flashcards",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    SaliganPillBadge(
                        text = "Lv.${rank.level} ${rank.title}",
                        icon = Icons.Filled.Bolt,
                        containerColor = warningAmberContainerColor(),
                        contentColor = warningAmberOnContainerColor()
                    )
                }
                Text(
                    text = if (stats.totalXp > 0) {
                        "${stats.totalXp} XP • Best ${stats.bestStreak} streak • Tap to sprint"
                    } else {
                        "Flip cards, build combos & earn XP"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open Flashcards",
                tint = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

private const val TARGET_GWA_PERCENT = 95

@Composable
private fun OverallReadinessFigureCard(
    stats: CoverageStatsUiState
) {
    var componentAnalyticsExpanded by rememberSaveable { mutableStateOf(false) }
    val isReady = stats.overallReadinessPercent >= TARGET_GWA_PERCENT
    val isPassing = stats.overallReadinessPercent >= 75
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_overall_readiness_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(86.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { 1f },
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        strokeWidth = 8.dp
                    )
                    CircularProgressIndicator(
                        progress = { (stats.overallReadinessPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxSize(),
                        color = if (isReady) correctGreenColor() else MaterialTheme.colorScheme.secondary,
                        strokeWidth = 8.dp,
                        strokeCap = StrokeCap.Round
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${stats.overallReadinessPercent}%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isReady) "95% GWA" else "GOAL 95%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isReady) correctGreenColor() else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Overall BLEPT Readiness",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    SaliganPillBadge(
                        text = when {
                            isReady -> "Target Reached (≥95% GWA)"
                            isPassing -> "Passing • Aiming 95% GWA"
                            stats.overallReadinessPercent >= 50 -> "On Track • Building Coverage"
                            else -> "Initial Review Phase"
                        },
                        containerColor = when {
                            isReady -> correctGreenContainerColor()
                            isPassing -> MaterialTheme.colorScheme.primaryContainer
                            stats.overallReadinessPercent >= 50 -> warningAmberContainerColor()
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        contentColor = when {
                            isReady -> correctGreenOnContainerColor()
                            isPassing -> MaterialTheme.colorScheme.onPrimaryContainer
                            stats.overallReadinessPercent >= 50 -> warningAmberOnContainerColor()
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = "Target goal: 95.0% GWA • Weighted by BLEPT share",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatSummaryPill(
                    label = "Topics Reviewed",
                    value = "${stats.topicsReviewedCount}/${stats.totalTopicsCount}",
                    modifier = Modifier.weight(1f)
                )
                StatSummaryPill(
                    label = "Items Mastered",
                    value = "${stats.questionsMasteredCount}/${stats.totalQuestionsCount}",
                    modifier = Modifier.weight(1f)
                )
                StatSummaryPill(
                    label = "Saved Items",
                    value = "${stats.savedItemsCount}",
                    modifier = Modifier.weight(0.8f)
                )
            }

            if (stats.componentProgress.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_component_analytics_section")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(MaterialTheme.shapes.small)
                            .clickable { componentAnalyticsExpanded = !componentAnalyticsExpanded }
                            .padding(vertical = 8.dp, horizontal = 2.dp)
                            .testTag("home_component_analytics_toggle"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Component analysis",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "95% goal",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = if (componentAnalyticsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (componentAnalyticsExpanded) {
                                    "Collapse component analysis"
                                } else {
                                    "Expand component analysis"
                                },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    AnimatedVisibility(visible = componentAnalyticsExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            stats.componentProgress.forEach { comp ->
                                SimpleComponentAnalyticsRow(comp = comp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleComponentAnalyticsRow(
    comp: ComponentProgress
) {
    val palette = componentAccentPalette(comp.component)
    val goalReached = comp.progressPercent >= TARGET_GWA_PERCENT

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_component_analytics_${comp.component.name.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.progress)
                )
                Text(
                    text = "${comp.component.shortTitle} (${comp.component.examSharePercent}%)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${comp.progressPercent}%",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (goalReached) correctGreenColor() else MaterialTheme.colorScheme.onSurface
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = (comp.progressPercent.coerceIn(0, 100) / 100f).coerceAtLeast(0.015f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (goalReached) correctGreenColor() else palette.progress)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(6.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(6.dp)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                )
            }
        }
    }
}
