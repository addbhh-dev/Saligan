package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.KeyTerm
import com.example.domain.model.MythFactItem
import com.example.domain.model.Question
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichSectionType
import com.example.domain.model.SituationalTrap
import com.example.domain.model.SyllabusTopic
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.theme.LightSkyHighlight
import com.example.ui.theme.MutedBlueGray
import com.example.ui.theme.OnPastelBluePrimary
import com.example.ui.theme.PastelBluePrimary
import com.example.ui.theme.PastelCyanGenEd
import com.example.ui.theme.PastelLavenderProfEd
import com.example.ui.theme.PastelMintCorrect
import com.example.ui.theme.SoftCoralContainer
import com.example.ui.theme.SoftCoralOnContainer
import com.example.ui.theme.SoftCoralWeak

data class RichLessonInteractiveState(
    val checkedObjectives: MutableMap<Int, Boolean>,
    val completedStages: MutableMap<RichSectionType, Boolean>,
    val activePopupTerm: KeyTerm?,
    val onOpenTerm: (KeyTerm) -> Unit,
    val onDismissTerm: () -> Unit,
    val onToggleObjective: (Int) -> Unit,
    val onToggleStageComplete: (RichSectionType) -> Unit,
    val onJumpToStage: (RichSectionType) -> Unit
)

@Composable
fun rememberRichLessonInteractiveState(
    topicId: String,
    onJumpToStage: (RichSectionType) -> Unit
): RichLessonInteractiveState {
    val checkedObjectives = remember(topicId) { mutableStateMapOf<Int, Boolean>() }
    val completedStages = remember(topicId) { mutableStateMapOf<RichSectionType, Boolean>() }
    var activePopupTerm by remember(topicId) { mutableStateOf<KeyTerm?>(null) }

    return RichLessonInteractiveState(
        checkedObjectives = checkedObjectives,
        completedStages = completedStages,
        activePopupTerm = activePopupTerm,
        onOpenTerm = { activePopupTerm = it },
        onDismissTerm = { activePopupTerm = null },
        onToggleObjective = { index ->
            checkedObjectives[index] = !(checkedObjectives[index] ?: false)
        },
        onToggleStageComplete = { type ->
            completedStages[type] = !(completedStages[type] ?: false)
        },
        onJumpToStage = onJumpToStage
    )
}

@Composable
fun KeyTermDefinitionDialog(
    term: KeyTerm,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SaliganPillBadge(
                    text = "KEY TERM",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = term.term,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Text(
                text = term.definition,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("key_term_dialog_close")
            ) {
                Text("Got it")
            }
        }
    )
}

fun orderedRichSections(sections: List<RichLessonSection>): List<RichLessonSection> =
    sections.sortedBy { it.type.ordinal }

/**
 * Emits the rich lesson reading flow items into a LazyColumn:
 * Hook -> Objectives -> Define/Explain/Discuss/Synthesize -> Myth or Fact ->
 * Situational Traps -> Key Points -> Inline Check Questions CTA.
 */
fun LazyListScope.richLessonReadingItems(
    topic: SyllabusTopic,
    rich: RichLessonContent,
    interactive: RichLessonInteractiveState
) {
    val orderedSections = orderedRichSections(rich.sections)
    val presentTypes = orderedSections.map { it.type }.toSet()

    // 4-Part Progress Indicator (Define, Explain, Discuss, Synthesize)
    item(key = "rich_progress_${topic.id}") {
        FourPartProgressCard(
            presentTypes = presentTypes,
            completedStages = interactive.completedStages,
            onStageTap = interactive.onJumpToStage
        )
    }

    // Hook
    if (rich.hook.isNotBlank()) {
        item(key = "rich_hook_${topic.id}") {
            RichHookCard(
                hook = rich.hook,
                keyTerms = topic.keyTerms,
                onTermClick = interactive.onOpenTerm
            )
        }
    }

    // Objectives checklist
    if (rich.objectives.isNotEmpty()) {
        item(key = "rich_objectives_${topic.id}") {
            RichObjectivesChecklistCard(
                objectives = rich.objectives,
                checkedMap = interactive.checkedObjectives,
                onToggleObjective = interactive.onToggleObjective
            )
        }
    }

    // Define -> Explain -> Discuss -> Synthesize sections
    itemsIndexed(
        items = orderedSections,
        key = { index, sec -> "rich_sec_${topic.id}_${sec.type.name}_$index" }
    ) { index, section ->
        val isStageDone = interactive.completedStages[section.type] == true
        RichSectionCard(
            topicId = topic.id,
            sectionIndex = index,
            section = section,
            keyTerms = topic.keyTerms,
            isCompleted = isStageDone,
            onToggleComplete = { interactive.onToggleStageComplete(section.type) },
            onTermClick = interactive.onOpenTerm
        )
    }

    // Myth or Fact
    if (rich.myths.isNotEmpty()) {
        item(key = "rich_myths_${topic.id}") {
            MythOrFactInteractiveCard(
                topicId = topic.id,
                items = rich.myths
            )
        }
    }

    // Situational Traps
    if (rich.traps.isNotEmpty()) {
        item(key = "rich_traps_${topic.id}") {
            SituationalTrapsSection(
                topicId = topic.id,
                traps = rich.traps,
                keyTerms = topic.keyTerms,
                onTermClick = interactive.onOpenTerm
            )
        }
    }

    // Key Points
    if (rich.keyPoints.isNotEmpty()) {
        item(key = "rich_keypoints_${topic.id}") {
            KeyPointsCard(
                keyPoints = rich.keyPoints,
                keyTerms = topic.keyTerms,
                onTermClick = interactive.onOpenTerm
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FourPartProgressCard(
    presentTypes: Set<RichSectionType>,
    completedStages: Map<RichSectionType, Boolean>,
    onStageTap: (RichSectionType) -> Unit
) {
    val activeStages = RichSectionType.entries.filter { it in presentTypes }.ifEmpty { RichSectionType.entries }
    val completedCount = activeStages.count { completedStages[it] == true }
    val progress = if (activeStages.isEmpty()) 0f else completedCount.toFloat() / activeStages.size.toFloat()

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rich_four_part_progress")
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
                Text(
                    text = "Reading Flow",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$completedCount / ${activeStages.size} parts completed",
                    style = MaterialTheme.typography.labelMedium,
                    color = LightSkyHighlight
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                color = if (completedCount == activeStages.size && activeStages.isNotEmpty()) {
                    PastelMintCorrect
                } else {
                    PastelBluePrimary
                },
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RichSectionType.entries.forEach { type ->
                    val isDone = completedStages[type] == true
                    val isPresent = type in presentTypes
                    val accent = sectionTypeAccent(type)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = when {
                            isDone -> correctGreenContainerColor()
                            isPresent -> accent.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isDone -> PastelMintCorrect
                                isPresent -> accent.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = isPresent) { onStageTap(type) }
                            .testTag("rich_stage_pill_${type.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = PastelMintCorrect,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = type.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = when {
                                    isDone -> correctGreenOnContainerColor()
                                    isPresent -> accent
                                    else -> MutedBlueGray.copy(alpha = 0.6f)
                                },
                                fontWeight = if (isPresent) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RichHookCard(
    hook: String,
    keyTerms: List<KeyTerm>,
    onTermClick: (KeyTerm) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, PastelBluePrimary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rich_hook_card")
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SaliganPillBadge(
                text = "OPENING SCENARIO",
                containerColor = PastelBluePrimary.copy(alpha = 0.16f),
                contentColor = PastelBluePrimary,
                icon = Icons.Filled.AutoAwesome
            )
            TappableTermsParagraph(
                text = hook,
                keyTerms = keyTerms,
                onTermClick = onTermClick,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    lineHeight = (MaterialTheme.typography.bodyLarge.fontSize.value * 1.5f).sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun RichObjectivesChecklistCard(
    objectives: List<String>,
    checkedMap: Map<Int, Boolean>,
    onToggleObjective: (Int) -> Unit
) {
    val checkedCount = objectives.indices.count { checkedMap[it] == true }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rich_objectives_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.School,
                        contentDescription = null,
                        tint = LightSkyHighlight,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Learning Objectives",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                SaliganPillBadge(
                    text = "$checkedCount/${objectives.size}",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    monospace = true
                )
            }
            Text(
                text = "Check off each competency goal as you master it:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            objectives.forEachIndexed { idx, objText ->
                val checked = checkedMap[idx] == true
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onToggleObjective(idx) }
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                        .testTag("rich_objective_row_$idx"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggleObjective(idx) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = PastelMintCorrect,
                            checkmarkColor = OnPastelBluePrimary,
                            uncheckedColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Text(
                        text = objText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (checked) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RichSectionCard(
    topicId: String,
    sectionIndex: Int,
    section: RichLessonSection,
    keyTerms: List<KeyTerm>,
    isCompleted: Boolean,
    onToggleComplete: () -> Unit,
    onTermClick: (KeyTerm) -> Unit
) {
    val accent = sectionTypeAccent(section.type)
    var revealQuickCheck by remember(topicId, sectionIndex) { mutableStateOf(false) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(
            1.dp,
            if (isCompleted) PastelMintCorrect.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rich_section_card_${section.type.name.lowercase()}_$sectionIndex")
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SaliganPillBadge(
                    text = section.type.name,
                    containerColor = accent.copy(alpha = 0.16f),
                    contentColor = accent,
                    borderColor = accent.copy(alpha = 0.45f)
                )
                TextButton(
                    onClick = onToggleComplete,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("rich_section_done_${section.type.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Filled.Check,
                        contentDescription = null,
                        tint = if (isCompleted) PastelMintCorrect else MutedBlueGray,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCompleted) "Read" else "Mark read",
                        color = if (isCompleted) PastelMintCorrect else LightSkyHighlight
                    )
                }
            }

            Text(
                text = section.heading,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            section.paragraphs.forEach { paragraph ->
                TappableTermsParagraph(
                    text = paragraph,
                    keyTerms = keyTerms,
                    onTermClick = onTermClick,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = (MaterialTheme.typography.bodyLarge.fontSize.value * 1.55f).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.94f)
                )
            }

            if (section.example.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "CLASSROOM / WORKED EXAMPLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.SemiBold
                        )
                        TappableTermsParagraph(
                            text = section.example,
                            keyTerms = keyTerms,
                            onTermClick = onTermClick,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                lineHeight = (MaterialTheme.typography.bodyMedium.fontSize.value * 1.48f).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (section.quickCheck != null) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Quiz,
                                contentDescription = null,
                                tint = LightSkyHighlight,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Quick Check",
                                style = MaterialTheme.typography.labelMedium,
                                color = LightSkyHighlight,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = section.quickCheck.question,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedButton(
                            onClick = {
                                revealQuickCheck = !revealQuickCheck
                                if (revealQuickCheck && !isCompleted) {
                                    onToggleComplete()
                                }
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("rich_quick_check_btn_$sectionIndex")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (revealQuickCheck) "Hide answer" else "Tap to reveal answer")
                        }
                        AnimatedVisibility(visible = revealQuickCheck) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = correctGreenContainerColor(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = section.quickCheck.answer,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = correctGreenOnContainerColor(),
                                    modifier = Modifier.padding(12.dp)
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
private fun MythOrFactInteractiveCard(
    topicId: String,
    items: List<MythFactItem>
) {
    var activeIndices by remember(topicId, items) { mutableStateOf(items.indices.toList()) }
    var position by remember(topicId, items) { mutableIntStateOf(0) }
    var pickedIsMyth by remember(topicId, items) { mutableStateOf<Boolean?>(null) }
    var correctCount by remember(topicId, items) { mutableIntStateOf(0) }
    var missedIndices by remember(topicId, items) { mutableStateOf<List<Int>>(emptyList()) }
    var roundFinished by remember(topicId, items) { mutableStateOf(false) }

    val safePos = position.coerceIn(0, (activeIndices.size - 1).coerceAtLeast(0))
    val currentOriginalIndex = activeIndices.getOrNull(safePos)
    val currentItem = currentOriginalIndex?.let { items.getOrNull(it) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, PastelLavenderProfEd.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rich_myth_fact_card")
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
                Text(
                    text = "Myth or Fact",
                    style = MaterialTheme.typography.titleMedium,
                    color = PastelLavenderProfEd
                )
                if (!roundFinished && activeIndices.isNotEmpty()) {
                    SaliganPillBadge(
                        text = "${safePos + 1} of ${activeIndices.size}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        monospace = true
                    )
                }
            }

            if (roundFinished) {
                val total = activeIndices.size.coerceAtLeast(1)
                val pct = (correctCount * 100) / total
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (missedIndices.isEmpty()) correctGreenContainerColor() else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Round Complete: $correctCount / $total ($pct%)",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (missedIndices.isEmpty()) {
                                correctGreenOnContainerColor()
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        Text(
                            text = if (missedIndices.isEmpty()) {
                                "Clean sweep! You spotted every misconception."
                            } else {
                                "You missed ${missedIndices.size} statement(s). Retry missed items to lock them in."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (missedIndices.isNotEmpty()) {
                        Button(
                            onClick = {
                                activeIndices = missedIndices
                                position = 0
                                pickedIsMyth = null
                                correctCount = 0
                                missedIndices = emptyList()
                                roundFinished = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("myth_retry_missed_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry missed (${missedIndices.size})")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            activeIndices = items.indices.toList()
                            position = 0
                            pickedIsMyth = null
                            correctCount = 0
                            missedIndices = emptyList()
                            roundFinished = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("myth_restart_all_button")
                    ) {
                        Text("Practice all")
                    }
                }
            } else if (currentItem != null && currentOriginalIndex != null) {
                Text(
                    text = currentItem.statement,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val answered = pickedIsMyth != null
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(true to "Myth", false to "Fact").forEach { (choiceIsMyth, label) ->
                        val isPicked = pickedIsMyth == choiceIsMyth
                        val isCorrectChoice = currentItem.isMyth == choiceIsMyth
                        val btnColors = when {
                            !answered -> ButtonDefaults.outlinedButtonColors()
                            isPicked && isCorrectChoice -> ButtonDefaults.buttonColors(
                                containerColor = PastelMintCorrect,
                                contentColor = OnPastelBluePrimary
                            )
                            isPicked && !isCorrectChoice -> ButtonDefaults.buttonColors(
                                containerColor = SoftCoralWeak,
                                contentColor = OnPastelBluePrimary
                            )
                            isCorrectChoice -> ButtonDefaults.buttonColors(
                                containerColor = correctGreenContainerColor(),
                                contentColor = correctGreenOnContainerColor()
                            )
                            else -> ButtonDefaults.outlinedButtonColors()
                        }

                        if (answered && (isPicked || isCorrectChoice)) {
                            Button(
                                onClick = {},
                                colors = btnColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("myth_choice_${label.lowercase()}")
                            ) {
                                Text(label)
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    if (!answered) {
                                        pickedIsMyth = choiceIsMyth
                                        if (choiceIsMyth == currentItem.isMyth) {
                                            correctCount++
                                        } else {
                                            missedIndices = missedIndices + currentOriginalIndex
                                        }
                                    }
                                },
                                enabled = !answered,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("myth_choice_${label.lowercase()}")
                            ) {
                                Text(label)
                            }
                        }
                    }
                }

                if (answered) {
                    val wasRight = pickedIsMyth == currentItem.isMyth
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (wasRight) correctGreenContainerColor() else SoftCoralContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = (if (wasRight) "Correct — " else "Misconception Trap — ") +
                                    if (currentItem.isMyth) "This is a MYTH" else "This is a FACT",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (wasRight) correctGreenOnContainerColor() else SoftCoralOnContainer
                            )
                            if (currentItem.explanation.isNotBlank()) {
                                Text(
                                    text = currentItem.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (wasRight) correctGreenOnContainerColor() else SoftCoralOnContainer
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (safePos + 1 < activeIndices.size) {
                                position = safePos + 1
                                pickedIsMyth = null
                            } else {
                                roundFinished = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("myth_next_button")
                    ) {
                        Text(if (safePos + 1 < activeIndices.size) "Next Statement" else "See Score")
                    }
                }
            }
        }
    }
}

@Composable
private fun SituationalTrapsSection(
    topicId: String,
    traps: List<SituationalTrap>,
    keyTerms: List<KeyTerm>,
    onTermClick: (KeyTerm) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.testTag("rich_traps_section")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = SoftCoralWeak,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = "Situational Traps (${traps.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Spots where examinees pick a tempting distractor",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        traps.forEachIndexed { idx, trap ->
            var revealed by remember(topicId, idx) { mutableStateOf(false) }

            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rich_trap_card_$idx")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "SCENARIO ${idx + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LightSkyHighlight
                    )
                    TappableTermsParagraph(
                        text = trap.scenario,
                        keyTerms = keyTerms,
                        onTermClick = onTermClick,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (trap.temptingChoice.isNotBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = SoftCoralWeak.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, SoftCoralWeak.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Tempting Trap Choice",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftCoralWeak
                                )
                                Text(
                                    text = trap.temptingChoice,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { revealed = !revealed },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rich_trap_reveal_$idx")
                    ) {
                        Icon(
                            imageVector = if (revealed) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (revealed) "Hide trap analysis" else "Tap to reveal why & best response")
                    }

                    AnimatedVisibility(visible = revealed) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (trap.whyWrong.isNotBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = SoftCoralContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "WHY IT'S WRONG",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftCoralOnContainer
                                        )
                                        Text(
                                            text = trap.whyWrong,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SoftCoralOnContainer
                                        )
                                    }
                                }
                            }
                            if (trap.cue.isNotBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "CUE TO NOTICE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LightSkyHighlight
                                        )
                                        Text(
                                            text = trap.cue,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            if (trap.bestResponse.isNotBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = correctGreenContainerColor(),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "BEST RESPONSE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = correctGreenOnContainerColor()
                                        )
                                        Text(
                                            text = trap.bestResponse,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = correctGreenOnContainerColor()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyPointsCard(
    keyPoints: List<String>,
    keyTerms: List<KeyTerm>,
    onTermClick: (KeyTerm) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, PastelMintCorrect.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rich_key_points_card")
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = PastelMintCorrect,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Key Points",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            keyPoints.forEachIndexed { idx, point ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(PastelMintCorrect.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PastelMintCorrect,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TappableTermsParagraph(
                        text = point,
                        keyTerms = keyTerms,
                        onTermClick = onTermClick,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = (MaterialTheme.typography.bodyMedium.fontSize.value * 1.45f).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun RichCheckQuestionsPreviewCard(
    topicId: String,
    questions: List<Question>,
    onDrillTopic: (String) -> Unit
) {
    var previewIndex by remember(topicId) { mutableIntStateOf(0) }
    var selectedChoice by remember(topicId, previewIndex) { mutableStateOf<Int?>(null) }
    val q = questions.getOrNull(previewIndex.coerceIn(0, questions.lastIndex))

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rich_check_questions_card")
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
                Text(
                    text = "Check Questions (${questions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (questions.size > 1) {
                    TextButton(
                        onClick = {
                            previewIndex = (previewIndex + 1) % questions.size
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Next (${previewIndex + 1}/${questions.size})")
                    }
                }
            }

            if (q != null) {
                Text(
                    text = q.stem,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                q.choices.forEachIndexed { idx, choice ->
                    val picked = selectedChoice == idx
                    val isRight = idx == q.correctIndex
                    val showAnswer = selectedChoice != null
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = when {
                            showAnswer && isRight -> correctGreenContainerColor()
                            showAnswer && picked && !isRight -> SoftCoralContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                showAnswer && isRight -> correctGreenColor()
                                showAnswer && picked && !isRight -> SoftCoralWeak
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable(enabled = selectedChoice == null) { selectedChoice = idx }
                    ) {
                        Text(
                            text = "${'A' + idx}. $choice",
                            style = MaterialTheme.typography.bodyMedium,
                            color = when {
                                showAnswer && isRight -> correctGreenOnContainerColor()
                                showAnswer && picked && !isRight -> SoftCoralOnContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }
                if (selectedChoice != null && q.rationale.isNotBlank()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = q.rationale,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FilledTonalButton(
                onClick = { onDrillTopic(topicId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Start Full Topic Drill (${questions.size} Qs)")
            }
        }
    }
}

@Composable
fun TappableTermsParagraph(
    text: String,
    keyTerms: List<KeyTerm>,
    onTermClick: (KeyTerm) -> Unit,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val linkColor = LightSkyHighlight
    val annotated = remember(text, keyTerms, linkColor) {
        buildTappableTermsAnnotatedString(
            text = text,
            keyTerms = keyTerms,
            linkColor = linkColor,
            onTermClick = onTermClick
        )
    }
    Text(
        text = annotated,
        style = style,
        color = color,
        modifier = modifier
    )
}

fun buildTappableTermsAnnotatedString(
    text: String,
    keyTerms: List<KeyTerm>,
    linkColor: Color,
    onTermClick: (KeyTerm) -> Unit
): AnnotatedString {
    val cleanTerms = keyTerms
        .filter { it.term.trim().length >= 3 }
        .sortedByDescending { it.term.length }
    if (cleanTerms.isEmpty() || text.isBlank()) {
        return AnnotatedString(text)
    }

    data class TermMatch(val start: Int, val end: Int, val keyTerm: KeyTerm)
    val matches = mutableListOf<TermMatch>()

    cleanTerms.forEach { keyTerm ->
        val pattern = Regex("\\b" + Regex.escape(keyTerm.term.trim()) + "\\b", RegexOption.IGNORE_CASE)
        pattern.findAll(text).forEach { result ->
            val start = result.range.first
            val end = result.range.last + 1
            val overlaps = matches.any { start < it.end && end > it.start }
            if (!overlaps) {
                matches.add(TermMatch(start, end, keyTerm))
            }
        }
    }

    if (matches.isEmpty()) {
        return AnnotatedString(text)
    }

    matches.sortBy { it.start }
    return buildAnnotatedString {
        var cursor = 0
        matches.forEach { match ->
            if (match.start > cursor) {
                append(text.substring(cursor, match.start))
            }
            val link = LinkAnnotation.Clickable(
                tag = "key_term_${match.keyTerm.term}",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = linkColor,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline
                    )
                ),
                linkInteractionListener = { onTermClick(match.keyTerm) }
            )
            withLink(link) {
                append(text.substring(match.start, match.end))
            }
            cursor = match.end
        }
        if (cursor < text.length) {
            append(text.substring(cursor))
        }
    }
}

private fun sectionTypeAccent(type: RichSectionType): Color = when (type) {
    RichSectionType.DEFINE -> PastelBluePrimary
    RichSectionType.EXPLAIN -> PastelCyanGenEd
    RichSectionType.DISCUSS -> PastelLavenderProfEd
    RichSectionType.SYNTHESIZE -> PastelMintCorrect
}
