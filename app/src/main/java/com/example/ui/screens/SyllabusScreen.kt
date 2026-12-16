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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
    onOpenTopic: (String) -> Unit,
    onToggleTopicBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedComponents by rememberSaveable { mutableStateOf(setOf<String>()) }
    var expandedDomains by rememberSaveable { mutableStateOf(setOf<String>()) }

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
                        val isComponentExpanded = component.name in expandedComponents
                        item(key = "comp_area_${component.name}") {
                            SyllabusComponentAreaCard(
                                component = component,
                                domains = compDomains,
                                progressMap = state.progressMap,
                                expanded = isComponentExpanded,
                                onToggleExpand = {
                                    expandedComponents = if (isComponentExpanded) {
                                        expandedComponents - component.name
                                    } else {
                                        expandedComponents + component.name
                                    }
                                },
                                expandedDomains = expandedDomains,
                                onToggleDomain = { domainId ->
                                    expandedDomains = if (domainId in expandedDomains) {
                                        expandedDomains - domainId
                                    } else {
                                        expandedDomains + domainId
                                    }
                                },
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
private fun SyllabusComponentAreaCard(
    component: BleptComponent,
    domains: List<SyllabusDomain>,
    progressMap: Map<String, TopicProgressEntity>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    expandedDomains: Set<String>,
    onToggleDomain: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    val palette = componentAccentPalette(component)
    val allComponentTopics = domains.flatMap { it.topics.filter { t -> !t.isSupplementary } }
    val reviewedComponentTopics = allComponentTopics.count { progressMap[it.id]?.isReviewed == true }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(if (expanded) 1.5.dp else 1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                color = if (expanded) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .testTag("syllabus_component_${component.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = componentHeaderIcon(component),
                            contentDescription = component.title,
                            tint = palette.icon,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = component.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse area" else "Expand area",
                        tint = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer else palette.icon
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    domains.forEach { domain ->
                        val isDomainExpanded = domain.id in expandedDomains
                        SyllabusDomainCard(
                            domain = domain,
                            expanded = isDomainExpanded,
                            progressMap = progressMap,
                            onToggleExpand = { onToggleDomain(domain.id) },
                            onOpenTopic = onOpenTopic,
                            onToggleBookmark = onToggleBookmark
                        )
                    }
                }
            }
        }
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
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(if (expanded) 1.25.dp else 1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                color = if (expanded) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .testTag("syllabus_domain_${domain.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            SaliganPillBadge(
                                text = domain.code,
                                containerColor = palette.solidBadgeContainer,
                                contentColor = palette.solidBadgeText,
                                monospace = true
                            )
                            SaliganPillBadge(
                                text = weightBadgeText,
                                containerColor = palette.chipContainer,
                                contentColor = palette.chipText,
                                monospace = true
                            )
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (expanded) "Collapse subject" else "Expand subject",
                            tint = palette.icon
                        )
                    }

                    Text(
                        text = domain.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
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
                                .height(5.dp)
                                .clip(RoundedCornerShape(50)),
                            color = palette.progress,
                            trackColor = palette.track,
                            strokeCap = StrokeCap.Round
                        )
                        val hasDeepBrief = com.example.data.content.BuiltInDeepResearchData.hasDeepResearch(domain.id)
                        Text(
                            text = when {
                                domain.topics.isEmpty() && hasDeepBrief -> "Deep brief"
                                domain.topics.isEmpty() -> "0 topics"
                                else -> "$reviewedCount/${activeTopics.size} done"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.chipText
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (domain.topics.isEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        val deepBriefSupplement = com.example.data.content.BuiltInDeepResearchData.findSupplement(domain.id)
                        if (deepBriefSupplement != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenTopic(domain.id) }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("syllabus_empty_domain_${domain.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${domain.code}.0  ${domain.shortTitle}: Deep Analytical Brief",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    SaliganPillBadge(
                                        text = "Deep Research • ~${deepBriefSupplement.estimatedMinutes} min read",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open deep analytical brief",
                                    tint = palette.icon,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "Content coming soon • 0 topics added yet (${domain.tosWeightPercent}% weight • ${domain.mockItemCount} mock items)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("syllabus_empty_domain_${domain.id}")
                            )
                        }
                    } else {
                        domain.topics.forEach { topic ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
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
    val deepSupplement = com.example.data.content.BuiltInDeepResearchData.findSupplement(topic.id)
    val isEffectivelyComingSoon = topic.isComingSoon && deepSupplement == null
    val displayMinutes = maxOf(topic.estimatedMinutes, deepSupplement?.estimatedMinutes ?: 0)
    val displayTermCount = topic.keyTerms.size + (deepSupplement?.extraTerms?.size ?: 0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("syllabus_topic_${topic.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = if (reviewed) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = if (reviewed) "Reviewed" else "Not yet reviewed",
            tint = if (reviewed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp)
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                    if (isEffectivelyComingSoon) {
                        SaliganPillBadge(
                            text = "Content coming soon",
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    } else if (topic.isComingSoon && deepSupplement != null) {
                        SaliganPillBadge(
                            text = "Deep Research",
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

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
                    text = if (isEffectivelyComingSoon) {
                        "Syllabus placeholder • $displayTermCount key terms"
                    } else {
                        "$displayMinutes min read • $displayTermCount key terms"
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
                tint = if (bookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
