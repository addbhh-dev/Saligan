package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.domain.ai.TopicDeepSynthesisBrief
import com.example.domain.analysis.IntegratedTopicResources
import com.example.domain.model.FlashcardItem
import com.example.domain.model.KeyTerm
import com.example.domain.model.Question
import com.example.domain.model.SyllabusTopic
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.domainAccentPalette
import com.example.ui.components.saliganBaseBackground
import com.example.ui.components.saliganTranslucentDrillButtonBorder
import com.example.ui.components.saliganTranslucentDrillButtonColors
import com.example.ui.components.warningAmberColor
import com.example.ui.components.warningAmberContainerColor
import com.example.ui.components.warningAmberOnContainerColor
import com.example.ui.viewmodel.TopicDetailUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TopicDetailScreen(
    state: TopicDetailUiState,
    onBack: () -> Unit,
    onToggleReviewed: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSaveNote: (String) -> Unit,
    onDrillTopic: (String) -> Unit,
    onSaveScrollPosition: (Int, Int) -> Unit = { _, _ -> },
    onSetCheckpointPassed: (Int, Boolean) -> Unit = { _, _ -> },
    onSynthesizeDeepAnalysis: () -> Unit = {},
    onAppendToNote: (String) -> Unit = {},
    onDismissSynthesisError: () -> Unit = {},
    onOpenRelatedModule: (String) -> Unit = {}
) {
    val topic = state.topic
    val domain = state.domain
    val progress = state.progress
    val reviewed = progress?.isReviewed == true
    val bookmarked = progress?.isBookmarked == true

    var textScale by remember { mutableStateOf(1.0f) }
    var showTocDialog by remember { mutableStateOf(false) }
    var activeCheckpointLevel by remember { mutableStateOf<Int?>(null) }
    var highYieldExpanded by remember { mutableStateOf(false) }
    var activeDiscussionIndex by rememberSaveable(topic?.id) { mutableStateOf<Int?>(null) }
    var basicPopupTerm by remember(topic?.id) { mutableStateOf<KeyTerm?>(null) }
    var hasRestoredScroll by remember(topic?.id) { mutableStateOf(false) }

    BackHandler(enabled = activeDiscussionIndex == null, onBack = onBack)

    var noteText by remember(topic?.id) { mutableStateOf(progress?.personalNote ?: "") }
    LaunchedEffect(progress?.personalNote) {
        val saved = progress?.personalNote.orEmpty()
        if (saved.isNotEmpty() && noteText != saved && (noteText.isEmpty() || saved.contains(noteText))) {
            noteText = saved
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val rich = topic?.richContent
    val orderedRich = remember(rich) {
        rich?.let { orderedRichSections(it.sections) }.orEmpty()
    }
    val interactiveRichState = if (topic != null && rich != null) {
        rememberRichLessonInteractiveState(
            topicId = topic.id,
            onJumpToStage = { stage ->
                val offsetInSections = orderedRich.indexOfFirst { it.type == stage }
                if (offsetInSections >= 0) {
                    val sectionsStartIndex = 3 +
                        (if (topic.isComingSoon) 1 else 0) +
                        1 + // FourPartProgressCard
                        (if (rich.verifyFlags.isNotEmpty()) 1 else 0) +
                        (if (rich.learningOutcome.isNotBlank()) 1 else 0) +
                        (if (rich.hook.isNotBlank()) 1 else 0) +
                        (if (rich.objectives.isNotEmpty()) 1 else 0)
                    scope.launch {
                        listState.animateScrollToItem(sectionsStartIndex + offsetInSections)
                    }
                }
            }
        )
    } else {
        null
    }

    // Restore scroll position once when opening this subject
    LaunchedEffect(topic?.id, progress) {
        if (!hasRestoredScroll && progress != null) {
            hasRestoredScroll = true
            if (progress.scrollIndex > 0 || progress.scrollOffset > 0) {
                runCatching {
                    listState.scrollToItem(progress.scrollIndex, progress.scrollOffset)
                }
            }
        }
    }

    // Save scroll position on change while browsing the topic list
    LaunchedEffect(listState, topic?.id) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (idx, offset) ->
                if (topic != null && activeDiscussionIndex == null && (idx > 0 || offset > 0)) {
                    onSaveScrollPosition(idx, offset)
                }
            }
    }

    val cycleTextScale: () -> Unit = {
        textScale = when (textScale) {
            1.0f -> 1.15f
            1.15f -> 1.3f
            else -> 1.0f
        }
    }

    // Checkpoint Dialog if active
    activeCheckpointLevel?.let { level ->
        val questions = state.checkQuestionsForTopic.take(3)
        CheckpointQuizDialog(
            level = level,
            questions = questions,
            onDismiss = { activeCheckpointLevel = null },
            onPassed = {
                onSetCheckpointPassed(level, true)
                activeCheckpointLevel = null
                scope.launch {
                    snackbarHostState.showSnackbar("Checkpoint $level% Passed! Progress updated.")
                }
            }
        )
    }

    if (showTocDialog && topic != null) {
        TableOfContentsDialog(
            state = state,
            orderedRichSections = orderedRich,
            onDismiss = { showTocDialog = false },
            onSelectSection = { index ->
                showTocDialog = false
                scope.launch {
                    listState.animateScrollToItem(index)
                }
            },
            onOpenTopicDiscussion = { listIndex, sectionIndex ->
                showTocDialog = false
                scope.launch {
                    listState.scrollToItem(listIndex)
                    activeDiscussionIndex = sectionIndex
                }
            }
        )
    }

    val activeDiscussionItem: TopicDiscussionItem? = run {
        val openIndex = activeDiscussionIndex ?: return@run null
        val currentTopic = topic ?: return@run null
        if (rich != null && interactiveRichState != null) {
            orderedRich.getOrNull(openIndex)?.let { section ->
                TopicDiscussionItem.Rich(
                    sectionIndex = openIndex,
                    section = section,
                    isCompleted = interactiveRichState.completedStages[section.type] == true
                )
            }
        } else {
            currentTopic.studyNotes.sections.getOrNull(openIndex)?.let { section ->
                TopicDiscussionItem.Basic(
                    sectionIndex = openIndex,
                    section = section
                )
            }
        }
    }

    val activePopupTerm = interactiveRichState?.activePopupTerm ?: basicPopupTerm
    activePopupTerm?.let { popupTerm ->
        KeyTermDefinitionDialog(
            term = popupTerm,
            onDismiss = {
                interactiveRichState?.onDismissTerm?.invoke()
                basicPopupTerm = null
            }
        )
    }

    if (topic != null && activeDiscussionItem != null) {
        val totalTopics = if (rich != null) orderedRich.size else topic.studyNotes.sections.size
        val richItem = activeDiscussionItem as? TopicDiscussionItem.Rich
        TopicDiscussionScreen(
            subjectTitle = topic.title,
            totalTopics = totalTopics,
            item = activeDiscussionItem,
            keyTerms = topic.keyTerms,
            textScale = textScale,
            onCycleTextScale = cycleTextScale,
            onBackToTopics = { activeDiscussionIndex = null },
            onTermClick = { term ->
                if (interactiveRichState != null) {
                    interactiveRichState.onOpenTerm(term)
                } else {
                    basicPopupTerm = term
                }
            },
            onToggleStageComplete = {
                if (richItem != null && interactiveRichState != null) {
                    interactiveRichState.onToggleStageComplete(richItem.section.type)
                }
            },
            quickCheckRevealed = richItem != null &&
                interactiveRichState?.revealedQuickChecks?.get(richItem.sectionIndex) == true,
            onToggleQuickCheck = {
                if (richItem != null && interactiveRichState != null) {
                    interactiveRichState.onToggleQuickCheck(richItem.sectionIndex, richItem.section.type)
                }
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = topic?.let { "Topic ${it.code}" } ?: "Study Notes",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("topic_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                actions = {
                    // Text size toggle
                    IconButton(
                        onClick = cycleTextScale,
                        modifier = Modifier.testTag("topic_text_size_button")
                    ) {
                        Text(
                            text = when (textScale) {
                                1.15f -> "A+"
                                1.3f -> "Max"
                                else -> "A"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // TOC button
                    IconButton(
                        onClick = { showTocDialog = true },
                        modifier = Modifier.testTag("topic_toc_button")
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.TableChart,
                            contentDescription = "Table of Contents",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("topic_detail_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark topic",
                            tint = if (bookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent,
        modifier = Modifier.saliganBaseBackground()
    ) { innerPadding ->
        if (topic == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Topic not found", style = MaterialTheme.typography.titleMedium)
            }
            return@Scaffold
        }

        val palette = domain?.let { domainAccentPalette(it.id) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("topic_detail_list"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Checkpoint Progress Bar with markers
                item(key = "checkpoint_progress_bar") {
                    CheckpointProgressBar(
                        progress = progress,
                        onTapCheckpoint = { level ->
                            activeCheckpointLevel = level
                        }
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (domain != null && palette != null) {
                                SaliganPillBadge(
                                    text = "${domain.code} • ${domain.shortTitle}",
                                    containerColor = palette.chipContainer,
                                    contentColor = palette.chipText,
                                    borderColor = palette.border
                                )
                            }
                            if (rich?.part?.isNotBlank() == true) {
                                val partLabel = if (rich.part.trim().startsWith("Part", ignoreCase = true)) {
                                    rich.part.trim()
                                } else {
                                    "Part ${rich.part.trim()}"
                                }
                                SaliganPillBadge(
                                    text = partLabel,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        if (topic.isSupplementary) {
                            SaliganPillBadge(
                                text = "Supplementary – not in current TOS • Excluded from Mock Exams",
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (topic.isComingSoon) {
                            SaliganPillBadge(
                                text = "Content coming soon",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = topic.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = topic.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (rich != null) {
                            Text(
                                text = "~${topic.estimatedMinutes} min guided reading • ${rich.topicId.ifBlank { topic.topicId }}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (reviewed) {
                            FilledTonalButton(
                                onClick = onToggleReviewed,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("topic_mark_reviewed_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reviewed")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onToggleReviewed,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("topic_mark_reviewed_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mark Reviewed")
                            }
                        }

                        Button(
                            onClick = { onDrillTopic(topic.id) },
                            enabled = state.questionCountForTopic > 0,
                            colors = saliganTranslucentDrillButtonColors(),
                            border = saliganTranslucentDrillButtonBorder(enabled = state.questionCountForTopic > 0),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("topic_drill_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (state.questionCountForTopic > 0) {
                                    "Drill (${state.questionCountForTopic} Qs)"
                                } else {
                                    "Drill (0 Qs)"
                                }
                            )
                        }
                    }
                }

                if (topic.isComingSoon) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Content coming soon",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "This topic matches the PRC LEPT 2025 Table of Specifications. Full reviewer notes, key terms, and practice items are being prepared—or you can add your own notes and check questions from the Sources tab.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (rich != null && interactiveRichState != null) {
                    richLessonReadingItems(
                        topic = topic,
                        rich = rich,
                        interactive = interactiveRichState,
                        onOpenTopicDiscussion = { sectionIndex ->
                            activeDiscussionIndex = sectionIndex
                        }
                    )
                } else {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Core Synthesis",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = topic.studyNotes.overview,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = topic.studyNotes.sections,
                        key = { index, section -> "basic_sec_${topic.id}_${index}_${section.heading}" }
                    ) { index, section ->
                        TopicDiscussionButton(
                            item = TopicDiscussionItem.Basic(
                                sectionIndex = index,
                                section = section
                            ),
                            onClick = { activeDiscussionIndex = index }
                        )
                    }
                }

                val flashcards = rich?.flashcards.orEmpty()
                if (flashcards.isNotEmpty()) {
                    item(key = "rich_flashcards_${topic.id}") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Study Flashcards (${flashcards.size})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Tap card to flip",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.testTag("rich_flashcards_row")
                            ) {
                                itemsIndexed(flashcards, key = { idx, card -> "${idx}_${card.front}" }) { idx, card ->
                                    LessonFlashcardCard(card = card, index = idx)
                                }
                            }
                        }
                    }
                }

                if (topic.keyTerms.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Key Terms Flashcards",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Tap card to flip",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(topic.keyTerms, key = { it.term }) { term ->
                                    KeyTermFlashcard(keyTerm = term)
                                }
                            }
                        }
                    }
                }

                val combinedHighYieldTips = (
                    rich?.highYieldTips?.map { it.text }.orEmpty() + topic.boardTips
                    )
                    .filter { it.isNotBlank() }
                    .distinctBy { it.trim().lowercase() }

                if (combinedHighYieldTips.isNotEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.large)
                                .clickable { highYieldExpanded = !highYieldExpanded }
                                .testTag("topic_high_yield_tips_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lightbulb,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "High-Yield Board Exam Tips",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Icon(
                                        imageVector = if (highYieldExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = if (highYieldExpanded) "Collapse tips" else "Expand tips",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                AnimatedVisibility(visible = highYieldExpanded) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        combinedHighYieldTips.forEach { tip ->
                                            Text(
                                                text = "• $tip",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (rich != null && state.checkQuestionsForTopic.isNotEmpty()) {
                    item(key = "rich_check_questions_${topic.id}") {
                        RichCheckQuestionsPreviewCard(
                            topicId = topic.id,
                            questions = state.checkQuestionsForTopic,
                            onDrillTopic = onDrillTopic
                        )
                    }
                }

                item(key = "integrated_resources_${topic.id}") {
                    IntegratedResourcesCard(
                        resources = state.integratedResources,
                        onOpenRelatedModule = onOpenRelatedModule
                    )
                }

                item(key = "ai_deep_synthesis_${topic.id}") {
                    AiDeepSynthesisCard(
                        brief = state.deepSynthesis,
                        isSynthesizing = state.isSynthesizing,
                        synthesisError = state.synthesisError,
                        matchedResourceCount = state.integratedResources.totalMatchedResourceCount,
                        onSynthesize = onSynthesizeDeepAnalysis,
                        onDismissError = onDismissSynthesisError,
                        onSaveToNote = { brief ->
                            onAppendToNote(brief.toSummaryNoteBlock())
                            scope.launch {
                                snackbarHostState.showSnackbar("Appended AI analytical brief to Study Notes")
                            }
                        }
                    )
                }

                if (state.integratedResources.questionAnalytics.totalCount > 0 ||
                    state.integratedResources.mistakeRadar.isNotEmpty()
                ) {
                    item(key = "question_radar_${topic.id}") {
                        QuestionReasoningRadarCard(
                            resources = state.integratedResources
                        )
                    }
                }

                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Personal Study Notes (Saved Offline)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                placeholder = { Text("Jot down mnemonics, dates, or sample questions...") },
                                minLines = 3,
                                maxLines = 6,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("topic_personal_note_input")
                            )
                            Button(
                                onClick = {
                                    onSaveNote(noteText)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Study note saved offline")
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .height(48.dp)
                                    .testTag("topic_save_note_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Note")
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun CheckpointProgressBar(
    progress: com.example.data.local.TopicProgressEntity?,
    onTapCheckpoint: (Int) -> Unit
) {
    val cp50 = progress?.checkpoint50Passed == true
    val cp75 = progress?.checkpoint75Passed == true
    val cp100 = progress?.checkpoint100Passed == true
    val isReviewed = progress?.isReviewed == true

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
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
                    text = "Module Checkpoints & Reading Progress",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                SaliganPillBadge(
                    text = if (isReviewed) "Reviewed (Passed)" else "Checkpoints Required",
                    containerColor = if (isReviewed) correctGreenContainerColor() else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (isReviewed) correctGreenOnContainerColor() else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CheckpointMarkerButton(label = "50%", passed = cp50, onClick = { onTapCheckpoint(50) })
                CheckpointMarkerButton(label = "75%", passed = cp75, onClick = { onTapCheckpoint(75) })
                CheckpointMarkerButton(label = "100%", passed = cp100, onClick = { onTapCheckpoint(100) })
            }
        }
    }
}

@Composable
private fun CheckpointMarkerButton(
    label: String,
    passed: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (passed) correctGreenContainerColor() else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, if (passed) correctGreenColor() else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.height(36.dp)
    ) {
        Icon(
            imageVector = if (passed) Icons.Filled.CheckCircle else Icons.Filled.Lock,
            contentDescription = null,
            tint = if (passed) correctGreenColor() else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$label Checkpoint",
            style = MaterialTheme.typography.labelSmall,
            color = if (passed) correctGreenOnContainerColor() else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun CheckpointQuizDialog(
    level: Int,
    questions: List<Question>,
    onDismiss: () -> Unit,
    onPassed: () -> Unit
) {
    var currentIndex by remember { mutableStateOf(0) }
    var selectedChoice by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var quizFinished by remember { mutableStateOf(false) }

    val currentQ = questions.getOrNull(currentIndex)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "$level% Checkpoint Quiz",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            if (currentQ == null || questions.isEmpty()) {
                Text("No check questions available for this checkpoint. Tap pass to continue.")
            } else if (quizFinished) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (correctCount >= 1) "Checkpoint Passed ($correctCount/${questions.size} correct)!" else "Keep reviewing and try again.",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (correctCount >= 1) correctGreenColor() else MaterialTheme.colorScheme.error
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Question ${currentIndex + 1} of ${questions.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = currentQ.stem,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    currentQ.choices.forEachIndexed { idx, choice ->
                        val isSelected = selectedChoice == idx
                        val isCorrectChoice = idx == currentQ.correctIndex
                        val containerCol = when {
                            answered && isCorrectChoice -> correctGreenContainerColor()
                            answered && isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.errorContainer
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = containerCol,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable(!answered) { selectedChoice = idx }
                        ) {
                            Text(
                                text = "${('A' + idx)}. $choice",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (quizFinished) {
                Button(
                    onClick = {
                        if (correctCount >= 1) onPassed() else onDismiss()
                    }
                ) {
                    Text(if (correctCount >= 1) "Continue" else "Close")
                }
            } else if (currentQ == null || questions.isEmpty()) {
                Button(onClick = onPassed) {
                    Text("Pass Checkpoint")
                }
            } else if (!answered) {
                Button(
                    onClick = {
                        if (selectedChoice != null) {
                            answered = true
                            if (selectedChoice == currentQ.correctIndex) {
                                correctCount++
                            }
                        }
                    },
                    enabled = selectedChoice != null
                ) {
                    Text("Submit Answer")
                }
            } else {
                Button(
                    onClick = {
                        if (currentIndex + 1 < questions.size) {
                            currentIndex++
                            selectedChoice = null
                            answered = false
                        } else {
                            quizFinished = true
                        }
                    }
                ) {
                    Text(if (currentIndex + 1 < questions.size) "Next Question" else "See Results")
                }
            }
        },
        dismissButton = {
            if (!quizFinished && questions.isNotEmpty()) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
private fun TableOfContentsDialog(
    state: TopicDetailUiState,
    orderedRichSections: List<com.example.domain.model.RichLessonSection>,
    onDismiss: () -> Unit,
    onSelectSection: (Int) -> Unit,
    onOpenTopicDiscussion: (listIndex: Int, sectionIndex: Int) -> Unit
) {
    val topic = state.topic ?: return
    val rich = topic.richContent
    var cursor = 3 + if (topic.isComingSoon) 1 else 0
    val readingIndex = cursor
    val topicButtonsStartIndex = if (rich != null) {
        readingIndex + 1 +
            (if (rich.verifyFlags.isNotEmpty()) 1 else 0) +
            (if (rich.learningOutcome.isNotBlank()) 1 else 0) +
            (if (rich.hook.isNotBlank()) 1 else 0) +
            (if (rich.objectives.isNotEmpty()) 1 else 0)
    } else {
        readingIndex + 1
    }
    if (rich != null) {
        cursor += 1 +
            (if (rich.verifyFlags.isNotEmpty()) 1 else 0) +
            (if (rich.learningOutcome.isNotBlank()) 1 else 0) +
            (if (rich.hook.isNotBlank()) 1 else 0) +
            (if (rich.objectives.isNotEmpty()) 1 else 0) +
            orderedRichSections.size +
            (if (rich.mnemonic.isNotBlank()) 1 else 0) +
            (if (rich.commonlyConfused.isNotEmpty()) 1 else 0) +
            (if (rich.myths.isNotEmpty()) 1 else 0) +
            (if (rich.traps.isNotEmpty()) 1 else 0) +
            (if (rich.unitKeyFacts != null && (rich.unitKeyFacts.headers.isNotEmpty() || rich.unitKeyFacts.rows.isNotEmpty())) 1 else 0) +
            (if (rich.keyPoints.isNotEmpty()) 1 else 0) +
            (if (rich.sources.isNotEmpty()) 1 else 0)
    } else {
        cursor += 1 + topic.studyNotes.sections.size
    }
    if (!rich?.flashcards.isNullOrEmpty()) cursor++
    val keyTermsIndex = cursor
    if (topic.keyTerms.isNotEmpty()) cursor++
    val tipsIndex = cursor
    val combinedTipsCount = (rich?.highYieldTips?.map { it.text }.orEmpty() + topic.boardTips)
        .filter { it.isNotBlank() }
        .distinctBy { it.trim().lowercase() }
        .size
    if (combinedTipsCount > 0) cursor++
    if (rich != null && state.checkQuestionsForTopic.isNotEmpty()) cursor++
    val resourcesIndex = cursor
    val aiBriefIndex = cursor + 1
    val hasRadar = state.integratedResources.questionAnalytics.totalCount > 0 ||
        state.integratedResources.mistakeRadar.isNotEmpty()
    val radarIndex = cursor + 2
    val notesIndex = cursor + 2 + if (hasRadar) 1 else 0

    val topicHeadings: List<String> = if (rich != null) {
        orderedRichSections.map { it.heading }
    } else {
        topic.studyNotes.sections.map { it.heading }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Table of Contents", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                TextButton(onClick = { onSelectSection(0) }) { Text("1. Checkpoint Progress Bar") }
                TextButton(onClick = { onSelectSection(1) }) { Text("2. Topic Overview & Metadata") }
                TextButton(onClick = { onSelectSection(readingIndex) }) {
                    Text(if (rich != null) "3. 4-Stage Analytical Reading" else "3. Study Notes Topics")
                }
                topicHeadings.forEachIndexed { idx, heading ->
                    TextButton(
                        onClick = { onOpenTopicDiscussion(topicButtonsStartIndex + idx, idx) },
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .testTag("toc_topic_discussion_${idx + 1}")
                    ) {
                        Text(
                            text = "Topic ${idx + 1}: $heading",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                if (topic.keyTerms.isNotEmpty()) {
                    TextButton(onClick = { onSelectSection(keyTermsIndex) }) { Text("4. Key Terms Flashcards") }
                }
                if (combinedTipsCount > 0) {
                    TextButton(onClick = { onSelectSection(tipsIndex) }) { Text("5. High-Yield Board Tips") }
                }
                TextButton(onClick = { onSelectSection(resourcesIndex) }) { Text("6. Deep Research & My Sources") }
                TextButton(onClick = { onSelectSection(aiBriefIndex) }) { Text("7. AI Deep Analytical Synthesis") }
                if (hasRadar) {
                    TextButton(onClick = { onSelectSection(radarIndex) }) { Text("8. Question Reasoning & Mistake Radar") }
                }
                TextButton(onClick = { onSelectSection(notesIndex) }) { Text("9. Personal Study Notes") }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Close") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IntegratedResourcesCard(
    resources: IntegratedTopicResources,
    onOpenRelatedModule: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(true) }
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("topic_integrated_resources_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "Integrated Research & My Sources",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${resources.curatedSources.size} primary refs • ${resources.userSourceMatches.size} imported sources • ${resources.relatedModules.size} custom modules",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse integrated resources" else "Expand integrated resources",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (resources.userSourceMatches.isNotEmpty()) {
                        Text(
                            text = "Matched From Your Imported Sources",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        resources.userSourceMatches.forEach { src ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        SaliganPillBadge(
                                            text = src.sourceType,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            monospace = true
                                        )
                                        SaliganPillBadge(
                                            text = src.componentLabel,
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    Text(
                                        text = src.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (src.matchingExcerpts.isNotEmpty()) {
                                        src.matchingExcerpts.forEach { excerpt ->
                                            Text(
                                                text = "“$excerpt”",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "Matched by folder (${src.componentLabel}, ${src.pageCount}p). Open Sources to extract full passages.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "No uploaded PDF/DOCX/note passages matched this topic yet. Import and extract files in the Sources tab to weave them directly into this discussion.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (resources.savedPdfMatches.isNotEmpty()) {
                        Text(
                            text = "Saved Offline Web PDFs",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        resources.savedPdfMatches.forEach { pdf ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = pdf.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SaliganPillBadge(
                                        text = "${pdf.pageCount}p PDF",
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (resources.relatedModules.isNotEmpty()) {
                        Text(
                            text = "Related Custom Reviewer Modules",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        resources.relatedModules.forEach { mod ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { onOpenRelatedModule(mod.lessonId) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = mod.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (mod.summary.isNotBlank()) {
                                        Text(
                                            text = mod.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "Tap to study module • ${mod.questionCount} linked questions",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (resources.curatedSources.isNotEmpty()) {
                        Text(
                            text = "Authoritative Primary & Statutory References",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        resources.curatedSources.forEach { src ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${src.title} (${src.yearOrEdition})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = src.authorOrAgency,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    src.letFocusPoints.take(3).forEach { focus ->
                                        Text(
                                            text = "• $focus",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun AiDeepSynthesisCard(
    brief: TopicDeepSynthesisBrief?,
    isSynthesizing: Boolean,
    synthesisError: String?,
    matchedResourceCount: Int,
    onSynthesize: () -> Unit,
    onDismissError: () -> Unit,
    onSaveToNote: (TopicDeepSynthesisBrief) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("topic_ai_deep_synthesis_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Deep Analytical Synthesis",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Unites Saligan Deep Research + $matchedResourceCount matched reference(s) & sources into causal reasoning (cached offline)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onSynthesize,
                enabled = !isSynthesizing,
                colors = saliganTranslucentDrillButtonColors(isSecondary = brief != null),
                border = saliganTranslucentDrillButtonBorder(enabled = !isSynthesizing, isSecondary = brief != null),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("topic_synthesize_ai_button")
            ) {
                if (isSynthesizing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Synthesizing Research + Sources...")
                } else {
                    Icon(
                        imageVector = if (brief == null) Icons.Filled.AutoAwesome else Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (brief == null) "Synthesize Research + My Sources" else "Refresh Deep Analytical Brief")
                }
            }

            if (!synthesisError.isNullOrBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = synthesisError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissError) {
                            Text("Dismiss")
                        }
                    }
                }
            }

            if (brief != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Causal Logic Chain",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = brief.causalLogicChain,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (brief.analyticDistinctions.isNotEmpty()) {
                        Text(
                            text = "Analytic Distinctions",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        brief.analyticDistinctions.forEach { distinction ->
                            Text(
                                text = "• $distinction",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (brief.sourceBackedClaims.isNotEmpty()) {
                        Text(
                            text = "Source-Backed Synthesis Claims",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        brief.sourceBackedClaims.forEach { claim ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = claim.claim,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Source: ${claim.source}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    if (brief.boardDecisionMatrix.isNotEmpty()) {
                        Text(
                            text = "Board Decision Matrix",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        brief.boardDecisionMatrix.forEach { rule ->
                            Text(
                                text = "▸ $rule",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onSaveToNote(brief) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("topic_append_synthesis_note_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Append Brief to Personal Study Notes")
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionReasoningRadarCard(
    resources: IntegratedTopicResources
) {
    val analytics = resources.questionAnalytics
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("topic_question_radar_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Psychology,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Question-Bank Reasoning & Mistake Radar",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${analytics.hotsCount}/${analytics.totalCount} analytical / HOTS items • ${resources.mistakeRadar.size} logged watchpoints",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (analytics.decisionRules.isNotEmpty()) {
                Text(
                    text = "Core Discrimination Rules From Question Rationales",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                analytics.decisionRules.forEach { rule ->
                    Text(
                        text = "• $rule",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (resources.mistakeRadar.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Personal Mistake Radar (Your Past Misses)",
                    style = MaterialTheme.typography.labelLarge,
                    color = warningAmberColor()
                )
                resources.mistakeRadar.forEach { miss ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = warningAmberContainerColor().copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, warningAmberColor().copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WarningAmber,
                                    contentDescription = null,
                                    tint = warningAmberColor(),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = miss.mistakeReason,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = warningAmberOnContainerColor()
                                )
                            }
                            Text(
                                text = miss.stemSnippet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Rule to remember: ${miss.rememberRule}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyTermFlashcard(keyTerm: KeyTerm) {
    var flipped by remember(keyTerm.term) { mutableStateOf(false) }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (flipped) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(
            1.dp,
            if (flipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .size(width = 250.dp, height = 148.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable { flipped = !flipped }
            .testTag("flashcard_${keyTerm.term}")
    ) {
        AnimatedContent(
            targetState = flipped,
            label = "flashcard_flip"
        ) { isFlipped ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFlipped) "DEFINITION" else "KEY TERM",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFlipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Icon(
                        imageVector = Icons.Outlined.FlipCameraAndroid,
                        contentDescription = "Flip flashcard",
                        tint = if (isFlipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = if (isFlipped) keyTerm.definition else keyTerm.term,
                    style = if (isFlipped) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleMedium,
                    color = if (isFlipped) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun LessonFlashcardCard(
    card: FlashcardItem,
    index: Int
) {
    var flipped by remember(card.front, card.type) { mutableStateOf(false) }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (flipped) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(
            1.dp,
            if (flipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .size(width = 264.dp, height = 164.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable { flipped = !flipped }
            .testTag("lesson_flashcard_$index")
    ) {
        AnimatedContent(
            targetState = flipped,
            label = "lesson_flashcard_flip"
        ) { isFlipped ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFlipped) "BACK • ${card.type.uppercase()}" else card.type.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFlipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Icon(
                        imageVector = Icons.Outlined.FlipCameraAndroid,
                        contentDescription = "Flip flashcard",
                        tint = if (isFlipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = if (isFlipped) card.back else card.front,
                    style = if (isFlipped) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleSmall,
                    color = if (isFlipped) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}
