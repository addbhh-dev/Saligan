package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TopicProgressEntity
import com.example.domain.model.BleptComponent
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.componentAccentPalette
import com.example.ui.components.componentHeaderIcon
import com.example.ui.viewmodel.SyllabusFilter
import com.example.ui.viewmodel.SyllabusUiState

@Composable
fun SyllabusScreen(
    state: SyllabusUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (SyllabusFilter) -> Unit,
    onToggleDomain: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    onToggleTopicBookmark: (String) -> Unit,
    onOpenCoverageStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Learn & Syllabus",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Gen Ed, Prof Ed & PRC Social Studies Table of Specifications",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(onClick = onOpenCoverageStats)
                        .testTag("learn_open_coverage_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BarChart,
                                contentDescription = "Content coverage and stats"
                            )
                            Text(
                                text = "Content Coverage & Detailed Stats",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search topics, laws, concepts, thinkers...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = "Search syllabus")
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("syllabus_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SyllabusFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = state.selectedFilter == filter,
                            onClick = { onFilterChange(filter) },
                            label = { Text(filter.label) },
                            modifier = Modifier.testTag("syllabus_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            if (state.domains.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "No matching syllabus topics",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Try clearing your search or switching the topic filter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                BleptComponent.entries.forEach { component ->
                    val compDomains = state.domains.filter { it.component == component }
                    if (compDomains.isNotEmpty()) {
                        item(key = "comp_header_${component.name}") {
                            SyllabusComponentHeader(
                                component = component,
                                domainCount = compDomains.size
                            )
                        }
                        items(compDomains, key = { it.id }) { domain ->
                            val expanded = domain.id in state.expandedDomainIds
                            SyllabusDomainCard(
                                domain = domain,
                                expanded = expanded,
                                progressMap = state.progressMap,
                                onToggleExpand = { onToggleDomain(domain.id) },
                                onOpenTopic = onOpenTopic,
                                onToggleBookmark = onToggleTopicBookmark
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun SyllabusComponentHeader(
    component: BleptComponent,
    domainCount: Int
) {
    val palette = componentAccentPalette(component)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = componentHeaderIcon(component),
                contentDescription = component.title,
                tint = palette.icon,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = component.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${component.examSharePercent}% of rating • 150 mock items • $domainCount domains",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.chipText
                )
            }
        }
        SaliganPillBadge(
            text = "${component.examSharePercent}%",
            containerColor = palette.chipContainer,
            contentColor = palette.chipText,
            borderColor = palette.border.copy(alpha = 0.5f),
            monospace = true
        )
    }
}

@Composable
private fun SyllabusDomainCard(
    domain: SyllabusDomain,
    expanded: Boolean,
    progressMap: Map<String, TopicProgressEntity>,
    onToggleExpand: () -> Unit,
    onOpenTopic: (String) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    val palette = componentAccentPalette(domain.component)
    val activeTopics = domain.topics.filter { !it.isSupplementary }
    val reviewedCount = activeTopics.count { progressMap[it.id]?.isReviewed == true }
    val progress = if (activeTopics.isEmpty()) 0f else reviewedCount.toFloat() / activeTopics.size
    val weightBadgeText = if (domain.mockItemCount > 0) {
        "${domain.tosWeightPercent}% • ${domain.mockItemCount} mock"
    } else {
        "${domain.tosWeightPercent}% Weight"
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(if (expanded) 1.5.dp else 1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                color = if (expanded) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .testTag("syllabus_domain_${domain.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = componentHeaderIcon(domain.component),
                                contentDescription = domain.component.title,
                                tint = palette.icon,
                                modifier = Modifier.size(18.dp)
                            )
                            SaliganPillBadge(
                                text = domain.code,
                                containerColor = palette.solidBadgeContainer,
                                contentColor = palette.solidBadgeText,
                                monospace = true
                            )
                            SaliganPillBadge(
                                text = weightBadgeText,
                                containerColor = if (expanded) {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                } else {
                                    palette.chipContainer
                                },
                                contentColor = if (expanded) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    palette.chipText
                                },
                                monospace = true
                            )
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (expanded) "Collapse domain" else "Expand domain",
                            tint = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer else palette.icon
                        )
                    }

                    Text(
                        text = domain.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = domain.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = palette.progress,
                            trackColor = if (expanded) {
                                MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.5f)
                            } else {
                                palette.track
                            },
                            strokeCap = StrokeCap.Round
                        )
                        Text(
                            text = if (domain.topics.isEmpty()) {
                                "0 topics"
                            } else {
                                "$reviewedCount/${activeTopics.size} done"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer else palette.chipText
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (domain.topics.isEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        Text(
                            text = "Content coming soon • 0 topics added yet (${domain.tosWeightPercent}% weight • ${domain.mockItemCount} mock items)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("syllabus_empty_domain_${domain.id}")
                        )
                    } else {
                        domain.topics.forEach { topic ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            SyllabusTopicRow(
                                topic = topic,
                                progress = progressMap[topic.id],
                                onOpen = { onOpenTopic(topic.id) },
                                onToggleBookmark = { onToggleBookmark(topic.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SyllabusTopicRow(
    topic: SyllabusTopic,
    progress: TopicProgressEntity?,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val reviewed = progress?.isReviewed == true
    val bookmarked = progress?.isBookmarked == true

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("syllabus_topic_${topic.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = if (reviewed) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = if (reviewed) "Reviewed" else "Not yet reviewed",
            tint = if (reviewed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(22.dp)
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "${topic.code}  ${topic.title}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (topic.isSupplementary || topic.isComingSoon) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (topic.isSupplementary) {
                        SaliganPillBadge(
                            text = "Supplementary – not in current TOS",
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (topic.isComingSoon) {
                        SaliganPillBadge(
                            text = "Content coming soon",
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            Text(
                text = topic.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (topic.isComingSoon) {
                        "Syllabus placeholder • ${topic.keyTerms.size} key terms"
                    } else {
                        "${topic.estimatedMinutes} min read • ${topic.keyTerms.size} key terms"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier.testTag("topic_row_bookmark_${topic.id}")
        ) {
            Icon(
                imageVector = if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark topic",
                tint = if (bookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
