package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.KeyTerm
import com.example.domain.model.NoteSection
import com.example.domain.model.RichLessonSection
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.correctGreenColor
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.saliganBaseBackground

/**
 * Unified representation of a single topic discussion inside a subject screen,
 * supporting both rich 4-stage lesson sections and basic study-note sections.
 */
sealed interface TopicDiscussionItem {
    val sectionIndex: Int
    val heading: String

    val topicNumber: Int
        get() = sectionIndex + 1

    val buttonLabel: String
        get() = "Topic $topicNumber: $heading"

    data class Rich(
        override val sectionIndex: Int,
        val section: RichLessonSection,
        val isCompleted: Boolean
    ) : TopicDiscussionItem {
        override val heading: String
            get() = section.heading
    }

    data class Basic(
        override val sectionIndex: Int,
        val section: NoteSection
    ) : TopicDiscussionItem {
        override val heading: String
            get() = section.heading
    }
}

/**
 * Reusable topic button shown on every subject screen for both rich lessons
 * (`richContent.sections`) and basic study notes (`studyNotes.sections`).
 */
@Composable
fun TopicDiscussionButton(
    item: TopicDiscussionItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val green = correctGreenColor()
    val isCompleted = (item as? TopicDiscussionItem.Rich)?.isCompleted == true

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) {
                green.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .testTag("topic_discussion_button_${item.topicNumber}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (item) {
                        is TopicDiscussionItem.Rich -> {
                            SaliganPillBadge(
                                text = item.section.type.name,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                borderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                            if (item.isCompleted) {
                                SaliganPillBadge(
                                    text = "Read",
                                    containerColor = correctGreenContainerColor(),
                                    contentColor = correctGreenOnContainerColor(),
                                    borderColor = green.copy(alpha = 0.45f)
                                )
                            } else if (item.section.quickCheck != null) {
                                Text(
                                    text = "Includes Quick Check",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        is TopicDiscussionItem.Basic -> {
                            SaliganPillBadge(
                                text = "STUDY NOTES",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                borderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                            val count = item.section.bulletPoints.size
                            Text(
                                text = "$count ${if (count == 1) "point" else "points"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = item.buttonLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (isCompleted) {
                    correctGreenContainerColor()
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isCompleted) {
                            Icons.Filled.CheckCircle
                        } else {
                            Icons.AutoMirrored.Filled.KeyboardArrowRight
                        },
                        contentDescription = "Open ${item.buttonLabel}",
                        tint = if (isCompleted) {
                            green
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Reusable full-screen view that displays only the selected topic's discussion
 * (for either rich lesson sections or basic study-note sections), keeping key-term
 * taps, stage completion, quick checks, text scaling, and back-to-topics navigation working.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicDiscussionScreen(
    subjectTitle: String,
    totalTopics: Int,
    item: TopicDiscussionItem,
    keyTerms: List<KeyTerm>,
    textScale: Float,
    onCycleTextScale: () -> Unit,
    onBackToTopics: () -> Unit,
    onTermClick: (KeyTerm) -> Unit,
    onToggleStageComplete: () -> Unit = {},
    quickCheckRevealed: Boolean = false,
    onToggleQuickCheck: () -> Unit = {}
) {
    BackHandler(onBack = onBackToTopics)

    val listState = rememberLazyListState()
    val accent = MaterialTheme.colorScheme.primary
    val green = correctGreenColor()
    val bodyLargeScaled = MaterialTheme.typography.bodyLarge.scaledBy(textScale, lineHeightMultiplier = 1.55f)
    val bodyMediumScaled = MaterialTheme.typography.bodyMedium.scaledBy(textScale, lineHeightMultiplier = 1.55f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Topic ${item.topicNumber} of $totalTopics",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    TextButton(
                        onClick = onBackToTopics,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("topic_discussion_back_to_topics_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to topics",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Back to topics",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onCycleTextScale,
                        modifier = Modifier.testTag("topic_discussion_text_size_button")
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
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent,
        modifier = Modifier
            .fillMaxSize()
            .saliganBaseBackground()
            .testTag("topic_discussion_screen")
    ) { innerPadding ->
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
                    .testTag("topic_discussion_list"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "discussion_breadcrumb") {
                    Text(
                        text = subjectTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                when (item) {
                    is TopicDiscussionItem.Rich -> {
                        val section = item.section
                        item(key = "discussion_rich_card_${item.sectionIndex}") {
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (item.isCompleted) {
                                        green.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("rich_section_card_${section.type.name.lowercase()}_${item.sectionIndex}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(18.dp)
                                        .widthIn(max = 680.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SaliganPillBadge(
                                            text = section.type.name,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            borderColor = MaterialTheme.colorScheme.outlineVariant
                                        )
                                        TextButton(
                                            onClick = onToggleStageComplete,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("rich_section_done_${section.type.name.lowercase()}")
                                        ) {
                                            Icon(
                                                imageVector = if (item.isCompleted) {
                                                    Icons.Filled.CheckCircle
                                                } else {
                                                    Icons.Filled.Check
                                                },
                                                contentDescription = null,
                                                tint = if (item.isCompleted) {
                                                    green
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (item.isCompleted) "Read" else "Mark read",
                                                color = if (item.isCompleted) {
                                                    green
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                }
                                            )
                                        }
                                    }

                                    Text(
                                        text = item.buttonLabel,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    section.paragraphs.forEach { paragraph ->
                                        TappableTermsParagraph(
                                            text = paragraph,
                                            keyTerms = keyTerms,
                                            onTermClick = onTermClick,
                                            style = bodyLargeScaled,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.94f)
                                        )
                                    }

                                    if (section.example.isNotBlank()) {
                                        Surface(
                                            shape = MaterialTheme.shapes.medium,
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                                    style = bodyMediumScaled,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }

                                }
                            }
                        }

                        if (section.quickCheck != null) {
                            item(key = "discussion_quick_check_${item.sectionIndex}") {
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Quiz,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Quick Check",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Text(
                                            text = section.quickCheck.question,
                                            style = bodyMediumScaled,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        OutlinedButton(
                                            onClick = onToggleQuickCheck,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("rich_quick_check_btn_${item.sectionIndex}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Visibility,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                if (quickCheckRevealed) {
                                                    "Hide answer"
                                                } else {
                                                    "Tap to reveal answer"
                                                }
                                            )
                                        }
                                        AnimatedVisibility(visible = quickCheckRevealed) {
                                            Surface(
                                                shape = MaterialTheme.shapes.small,
                                                color = correctGreenContainerColor(),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("rich_quick_check_answer_${item.sectionIndex}")
                                            ) {
                                                Text(
                                                    text = section.quickCheck.answer,
                                                    style = bodyMediumScaled,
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

                    is TopicDiscussionItem.Basic -> {
                        val section = item.section
                        item(key = "discussion_basic_card_${item.sectionIndex}") {
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("basic_section_card_${item.sectionIndex}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(18.dp)
                                        .widthIn(max = 680.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    SaliganPillBadge(
                                        text = "STUDY NOTES",
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        borderColor = MaterialTheme.colorScheme.outlineVariant
                                    )

                                    Text(
                                        text = item.buttonLabel,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        section.bulletPoints.forEach { bullet ->
                                            StudyNoteBulletRow(
                                                bullet = bullet,
                                                keyTerms = keyTerms,
                                                onTermClick = onTermClick,
                                                textStyle = bodyLargeScaled
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "discussion_bottom_back_button") {
                    OutlinedButton(
                        onClick = onBackToTopics,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("topic_discussion_bottom_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Back to topics")
                    }
                }

                item(key = "discussion_bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun StudyNoteBulletRow(
    bullet: String,
    keyTerms: List<KeyTerm>,
    onTermClick: (KeyTerm) -> Unit,
    textStyle: TextStyle
) {
    val colonIndex = bullet.indexOf(':')
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "▪",
            style = textStyle,
            color = MaterialTheme.colorScheme.primary
        )
        if (colonIndex in 2..36 && keyTerms.isEmpty()) {
            val lead = bullet.substring(0, colonIndex + 1)
            val rest = bullet.substring(colonIndex + 1)
            Text(
                text = buildAnnotatedString {
                    pushStyle(
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    append(lead)
                    pop()
                    append(rest)
                },
                style = textStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        } else if (colonIndex in 2..36) {
            val lead = bullet.substring(0, colonIndex + 1)
            val rest = bullet.substring(colonIndex + 1)
            val linkColor = MaterialTheme.colorScheme.primary
            val leadColor = MaterialTheme.colorScheme.onSurface
            val annotatedBullet = androidx.compose.runtime.remember(bullet, keyTerms, linkColor, leadColor) {
                val annotatedRest = buildTappableTermsAnnotatedString(
                    text = rest,
                    keyTerms = keyTerms,
                    linkColor = linkColor,
                    onTermClick = onTermClick
                )
                buildAnnotatedString {
                    pushStyle(
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            color = leadColor
                        )
                    )
                    append(lead)
                    pop()
                    append(annotatedRest)
                }
            }
            Text(
                text = annotatedBullet,
                style = textStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        } else {
            TappableTermsParagraph(
                text = bullet,
                keyTerms = keyTerms,
                onTermClick = onTermClick,
                style = textStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun TextStyle.scaledBy(scale: Float, lineHeightMultiplier: Float): TextStyle {
    val scaledFontSize = (fontSize.value * scale).sp
    return copy(
        fontSize = scaledFontSize,
        lineHeight = (scaledFontSize.value * lineHeightMultiplier).sp
    )
}
