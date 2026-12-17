package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.DailyQuestProgress
import com.example.data.local.DailyQuestType
import com.example.data.local.PetAccessory
import com.example.data.local.PetStage
import com.example.data.local.StreakMilestoneReward
import com.example.data.local.StreakPetCatalog
import com.example.data.local.StreakPetState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalIsSaliganDark

private enum class SanctuaryTab(val label: String) {
    QUESTS("Daily Quests"),
    REWARDS("7-Day Rewards"),
    PET("Pet Sanctuary")
}

@Composable
fun StreakPetHomeCard(
    streakState: StreakPetState,
    onOpenSanctuary: () -> Unit,
    onGoToQuest: (DailyQuestType) -> Unit,
    onClaimMilestone: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsSaliganDark.current
    val petDrawableRes = if (streakState.petUnlocked) {
        R.drawable.img_streak_pet_owl_1797466556436
    } else {
        R.drawable.img_streak_pet_egg_1797466556268
    }
    val goldAccent = MaterialTheme.colorScheme.secondary
    val cardBorder = if (streakState.claimableMilestoneDays.isNotEmpty() || streakState.petUnlocked) {
        goldAccent.copy(alpha = if (isDark) 0.55f else 0.7f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_streak_milestone_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            goldAccent.copy(alpha = if (isDark) 0.08f else 0.06f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row: Pet Portrait + Streak title + Rewards button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(onClick = onOpenSanctuary)
                    .testTag("streak_pet_header_button"),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 1.5.dp,
                            color = goldAccent.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = petDrawableRes),
                        contentDescription = streakState.petStage.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (!streakState.petUnlocked) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Unlocks on Day 7",
                                tint = goldAccent,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (streakState.currentStreakDays == 1) {
                                "1-Day Streak"
                            } else {
                                "${streakState.currentStreakDays}-Day Streak"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = if (streakState.petUnlocked) {
                            "${streakState.petName} • Bond Lv.${streakState.petBondLevel} • ${streakState.studyCoins} Coins"
                        } else {
                            "${streakState.petStage.title} • ${streakState.daysRemainingToUnlock} day(s) to Day 7 unlock"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SaliganPillBadge(
                            text = if (streakState.todayStreakCounted) {
                                "Today Counted"
                            } else {
                                "${streakState.completedQuestsCount}/3 Quests Today"
                            },
                            icon = if (streakState.todayStreakCounted) Icons.Filled.CheckCircle else Icons.Filled.TaskAlt,
                            containerColor = if (streakState.todayStreakCounted) {
                                correctGreenContainerColor()
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            contentColor = if (streakState.todayStreakCounted) {
                                correctGreenOnContainerColor()
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        if (streakState.claimableMilestoneDays.isNotEmpty()) {
                            SaliganPillBadge(
                                text = "${streakState.claimableMilestoneDays.size} Reward",
                                icon = Icons.Filled.Redeem,
                                containerColor = warningAmberContainerColor(),
                                contentColor = warningAmberOnContainerColor()
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Pet Sanctuary and Quests",
                    tint = goldAccent
                )
            }

            // 7-Day Milestone Track
            SevenDayStreakStepper(
                streakState = streakState,
                onDayClick = { day ->
                    if (day in streakState.claimableMilestoneDays) {
                        onClaimMilestone(day)
                    } else {
                        onOpenSanctuary()
                    }
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

            // Daily Quests compact checklist (required to count today's streak)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (streakState.todayStreakCounted) {
                            "Daily Quests Complete"
                        } else {
                            "Complete all 3 quests to count today"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = if (streakState.todayStreakCounted) {
                            correctGreenColor()
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Text(
                        text = "${streakState.studyCoins} coins",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = goldAccent
                    )
                }

                streakState.dailyQuests.forEach { quest ->
                    CompactQuestRow(
                        quest = quest,
                        onClick = { onGoToQuest(quest.type) }
                    )
                }
            }

            // Quick claim CTA if any reward is waiting
            val nextClaimableDay = streakState.claimableMilestoneDays.minOrNull()
            if (nextClaimableDay != null) {
                val reward = StreakPetCatalog.milestones.firstOrNull { it.day == nextClaimableDay }
                if (reward != null) {
                    Button(
                        onClick = { onClaimMilestone(nextClaimableDay) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_claim_reward_day_$nextClaimableDay")
                    ) {
                        Icon(
                            imageVector = if (reward.unlocksPet) Icons.Filled.Pets else Icons.Filled.Redeem,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (reward.unlocksPet) {
                                "Unlock Tala (Day 7 Reward +${reward.coinReward} Coins)"
                            } else {
                                "Claim Day ${reward.day}: ${reward.title} (+${reward.coinReward} Coins)"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SevenDayStreakStepper(
    streakState: StreakPetState,
    onDayClick: (Int) -> Unit
) {
    val goldAccent = MaterialTheme.colorScheme.secondary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("streak_seven_day_track"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StreakPetCatalog.milestones.forEach { milestone ->
            val reached = streakState.daysTowardUnlock >= milestone.day ||
                milestone.day <= streakState.highestReachedMilestoneDay
            val claimed = milestone.day in streakState.claimedMilestoneDays
            val claimable = milestone.day in streakState.claimableMilestoneDays
            val isPetDay = milestone.unlocksPet

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onDayClick(milestone.day) }
                    .padding(horizontal = 2.dp, vertical = 4.dp)
                    .testTag("streak_day_pip_${milestone.day}")
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isPetDay) 36.dp else 32.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                claimable -> goldAccent.copy(alpha = 0.24f)
                                reached -> correctGreenContainerColor()
                                isPetDay -> goldAccent.copy(alpha = 0.12f)
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        )
                        .border(
                            width = if (claimable || isPetDay) 1.5.dp else 1.dp,
                            color = when {
                                claimable -> goldAccent
                                reached -> correctGreenColor()
                                isPetDay -> goldAccent.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isPetDay && streakState.petUnlocked -> Icon(
                            imageVector = Icons.Filled.Pets,
                            contentDescription = "Day 7 Pet Unlocked",
                            tint = goldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        isPetDay -> Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Day 7 Pet Unlock Reward",
                            tint = goldAccent,
                            modifier = Modifier.size(17.dp)
                        )
                        claimable -> Icon(
                            imageVector = Icons.Filled.Redeem,
                            contentDescription = "Claim Day ${milestone.day} reward",
                            tint = goldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        claimed || reached -> Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Day ${milestone.day} completed",
                            tint = correctGreenColor(),
                            modifier = Modifier.size(16.dp)
                        )
                        else -> Text(
                            text = "${milestone.day}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = if (isPetDay) "Pet" else "D${milestone.day}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isPetDay || claimable) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isPetDay || claimable) goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CompactQuestRow(
    quest: DailyQuestProgress,
    onClick: () -> Unit
) {
    val icon = questIconFor(quest.type)
    val animatedProgress by animateFloatAsState(
        targetValue = quest.progressFraction,
        animationSpec = tween(durationMillis = 280),
        label = "quest_progress_${quest.type.id}"
    )

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (quest.isCompleted) {
            correctGreenContainerColor().copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (quest.isCompleted) {
                correctGreenColor().copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("home_${quest.type.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (quest.isCompleted) Icons.Filled.CheckCircle else icon,
                contentDescription = null,
                tint = if (quest.isCompleted) correctGreenColor() else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = quest.type.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${quest.clampedCount}/${quest.targetCount}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (quest.isCompleted) correctGreenColor() else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (quest.isCompleted) correctGreenColor() else MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    strokeCap = StrokeCap.Round
                )
            }
            if (!quest.isCompleted) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Go to ${quest.type.title}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun StreakPetSanctuaryDialog(
    streakState: StreakPetState,
    onDismiss: () -> Unit,
    onGoToQuest: (DailyQuestType) -> Unit,
    onClaimMilestone: (Int) -> Unit,
    onFeedPet: () -> Unit,
    onPetCompanion: () -> Unit,
    onBuyOrEquipAccessory: (String) -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf(SanctuaryTab.QUESTS) }
    val petDrawableRes = if (streakState.petUnlocked) {
        R.drawable.img_streak_pet_owl_1797466556436
    } else {
        R.drawable.img_streak_pet_egg_1797466556268
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp)
                .testTag("streak_pet_sanctuary_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Dialog Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "7-Day Streak Pet & Quests",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${streakState.currentStreakDays}-day streak • Best ${streakState.bestStreakDays}d • ${streakState.studyCoins} Coins",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("sanctuary_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close Pet Sanctuary",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Segmented Tabs
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    SanctuaryTab.entries.forEachIndexed { index, tab ->
                        SegmentedButton(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = SanctuaryTab.entries.size
                            ),
                            modifier = Modifier.testTag("sanctuary_tab_${tab.name.lowercase()}")
                        ) {
                            Text(
                                text = tab.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activeTab) {
                        SanctuaryTab.QUESTS -> {
                            item(key = "quest_rule_banner") {
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = if (streakState.todayStreakCounted) {
                                        correctGreenContainerColor()
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (streakState.todayStreakCounted) {
                                                "Today's Streak Counted!"
                                            } else {
                                                "How Daily Streaks Work"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (streakState.todayStreakCounted) {
                                                correctGreenOnContainerColor()
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = if (streakState.todayStreakCounted) {
                                                "All 3 quests are finished for today (+${StreakPetCatalog.DAILY_STREAK_BONUS_COINS} bonus coins earned). Come back tomorrow to grow your streak!"
                                            } else {
                                                "Complete all 3 study quests below before midnight so today counts toward your 7-day streak and Tala's Day 7 unlock."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (streakState.todayStreakCounted) {
                                                correctGreenOnContainerColor()
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                            }

                            items(streakState.dailyQuests, key = { it.type.id }) { quest ->
                                DetailedQuestCard(
                                    quest = quest,
                                    onGo = {
                                        onDismiss()
                                        onGoToQuest(quest.type)
                                    }
                                )
                            }
                        }

                        SanctuaryTab.REWARDS -> {
                            item(key = "rewards_intro") {
                                Text(
                                    text = "Reach each consecutive streak day by completing all 3 daily quests. Day 7 permanently unlocks Tala the Licensure Owl!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(StreakPetCatalog.milestones, key = { "milestone_${it.day}" }) { milestone ->
                                MilestoneRewardCard(
                                    milestone = milestone,
                                    reached = milestone.day <= streakState.highestReachedMilestoneDay,
                                    claimed = milestone.day in streakState.claimedMilestoneDays,
                                    onClaim = { onClaimMilestone(milestone.day) }
                                )
                            }
                        }

                        SanctuaryTab.PET -> {
                            item(key = "pet_showcase") {
                                Card(
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = petDrawableRes),
                                            contentDescription = streakState.petStage.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(168.dp)
                                                .clip(RoundedCornerShape(24.dp))
                                                .border(
                                                    width = 2.dp,
                                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                                                    shape = RoundedCornerShape(24.dp)
                                                )
                                        )

                                        SaliganPillBadge(
                                            text = if (streakState.petUnlocked) {
                                                "UNLOCKED • Bond Level ${streakState.petBondLevel}"
                                            } else {
                                                "LOCKED • Day ${streakState.daysTowardUnlock}/7"
                                            },
                                            icon = if (streakState.petUnlocked) Icons.Filled.AutoAwesome else Icons.Filled.Lock,
                                            containerColor = if (streakState.petUnlocked) {
                                                correctGreenContainerColor()
                                            } else {
                                                warningAmberContainerColor()
                                            },
                                            contentColor = if (streakState.petUnlocked) {
                                                correctGreenOnContainerColor()
                                            } else {
                                                warningAmberOnContainerColor()
                                            }
                                        )

                                        Text(
                                            text = streakState.petStage.title,
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Text(
                                            text = streakState.petMessage,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        AnimatedVisibility(visible = streakState.petUnlocked) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                streakState.equippedAccessory?.let { acc ->
                                                    Text(
                                                        text = "Wearing: ${acc.name}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = "Bond XP",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                        Text(
                                                            text = "${streakState.petBondProgressInLevel}/100 XP",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontFamily = JetBrainsMonoFamily
                                                            ),
                                                            color = MaterialTheme.colorScheme.secondary
                                                        )
                                                    }
                                                    LinearProgressIndicator(
                                                        progress = { streakState.petBondProgressInLevel / 100f },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(7.dp)
                                                            .clip(RoundedCornerShape(4.dp)),
                                                        color = MaterialTheme.colorScheme.secondary,
                                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                        strokeCap = StrokeCap.Round
                                                    )
                                                }

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Button(
                                                        onClick = onFeedPet,
                                                        enabled = streakState.studyCoins >= StreakPetCatalog.FEED_COST_COINS,
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = MaterialTheme.colorScheme.secondary,
                                                            contentColor = MaterialTheme.colorScheme.onSecondary
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(48.dp)
                                                            .testTag("sanctuary_feed_pet_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Favorite,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Feed (${StreakPetCatalog.FEED_COST_COINS}c)")
                                                    }

                                                    OutlinedButton(
                                                        onClick = onPetCompanion,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(48.dp)
                                                            .testTag("sanctuary_pet_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Pets,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Encourage")
                                                    }
                                                }
                                            }
                                        }

                                        if (!streakState.petUnlocked) {
                                            OutlinedButton(
                                                onClick = onPetCompanion,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("sanctuary_warm_egg_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.AutoAwesome,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Tap to Warm Egg (${streakState.daysRemainingToUnlock}d left)")
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "accessories_header") {
                                Text(
                                    text = "Scholar Wardrobe & Rewards",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            items(StreakPetCatalog.accessories, key = { it.id }) { accessory ->
                                AccessoryRewardRow(
                                    accessory = accessory,
                                    petUnlocked = streakState.petUnlocked,
                                    owned = accessory.id in streakState.ownedAccessoryIds,
                                    equipped = streakState.equippedAccessoryId == accessory.id,
                                    studyCoins = streakState.studyCoins,
                                    onAction = { onBuyOrEquipAccessory(accessory.id) }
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
private fun DetailedQuestCard(
    quest: DailyQuestProgress,
    onGo: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = quest.progressFraction,
        animationSpec = tween(260),
        label = "detail_quest_${quest.type.id}"
    )
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            1.dp,
            if (quest.isCompleted) correctGreenColor().copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sanctuary_${quest.type.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (quest.isCompleted) Icons.Filled.CheckCircle else questIconFor(quest.type),
                        contentDescription = null,
                        tint = if (quest.isCompleted) correctGreenColor() else MaterialTheme.colorScheme.secondary
                    )
                    Column {
                        Text(
                            text = quest.type.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = quest.type.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                SaliganPillBadge(
                    text = "+${quest.type.coinReward}c",
                    containerColor = warningAmberContainerColor(),
                    contentColor = warningAmberOnContainerColor(),
                    monospace = true
                )
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (quest.isCompleted) correctGreenColor() else MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                strokeCap = StrokeCap.Round
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (quest.isCompleted) "Completed today!" else "${quest.clampedCount} of ${quest.targetCount} done",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (quest.isCompleted) correctGreenColor() else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!quest.isCompleted) {
                    FilledTonalButton(
                        onClick = onGo,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("sanctuary_go_${quest.type.id}")
                    ) {
                        Text("Start")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestoneRewardCard(
    milestone: StreakMilestoneReward,
    reached: Boolean,
    claimed: Boolean,
    onClaim: () -> Unit
) {
    val goldAccent = MaterialTheme.colorScheme.secondary
    val canClaim = reached && !claimed
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (milestone.unlocksPet) {
                goldAccent.copy(alpha = 0.12f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        border = BorderStroke(
            width = if (milestone.unlocksPet || canClaim) 1.5.dp else 1.dp,
            color = when {
                canClaim || milestone.unlocksPet -> goldAccent
                claimed -> correctGreenColor().copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sanctuary_milestone_${milestone.day}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = when {
                    claimed -> correctGreenContainerColor()
                    milestone.unlocksPet -> goldAccent.copy(alpha = 0.22f)
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when {
                            claimed -> Icons.Filled.Check
                            milestone.unlocksPet -> Icons.Filled.Pets
                            else -> Icons.Filled.MonetizationOn
                        },
                        contentDescription = null,
                        tint = when {
                            claimed -> correctGreenColor()
                            milestone.unlocksPet || canClaim -> goldAccent
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Day ${milestone.day} • ${milestone.title}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = milestone.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "+${milestone.coinReward} Study Coins",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = goldAccent
                )
            }

            when {
                claimed -> SaliganPillBadge(
                    text = "Claimed",
                    containerColor = correctGreenContainerColor(),
                    contentColor = correctGreenOnContainerColor()
                )
                canClaim -> Button(
                    onClick = onClaim,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = goldAccent,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("sanctuary_claim_day_${milestone.day}")
                ) {
                    Text(if (milestone.unlocksPet) "Unlock" else "Claim")
                }
                else -> SaliganPillBadge(
                    text = "Locked",
                    icon = Icons.Filled.Lock,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AccessoryRewardRow(
    accessory: PetAccessory,
    petUnlocked: Boolean,
    owned: Boolean,
    equipped: Boolean,
    studyCoins: Int,
    onAction: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            if (equipped) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sanctuary_accessory_${accessory.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = accessory.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = accessory.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val label = when {
                !petUnlocked -> "Day 7"
                equipped -> "Equipped"
                owned -> "Equip"
                else -> "${accessory.costCoins}c"
            }
            val enabled = petUnlocked && (owned || studyCoins >= accessory.costCoins)
            FilledTonalButton(
                onClick = onAction,
                enabled = enabled,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("sanctuary_accessory_btn_${accessory.id}")
            ) {
                Text(label)
            }
        }
    }
}

private fun questIconFor(type: DailyQuestType): ImageVector = when (type) {
    DailyQuestType.STUDY_LESSON -> Icons.Filled.MenuBook
    DailyQuestType.ANSWER_QUESTIONS -> Icons.Filled.Quiz
    DailyQuestType.REVIEW_FLASHCARDS -> Icons.Filled.Style
}
