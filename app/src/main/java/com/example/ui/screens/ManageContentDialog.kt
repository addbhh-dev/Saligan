package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.data.local.ImportedSourceEntity
import com.example.data.local.SavedPdfEntity
import com.example.ui.viewmodel.ContentReviewFilter
import com.example.ui.viewmodel.SourcesUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageContentDialog(
    state: SourcesUiState,
    onDismiss: () -> Unit,
    onPickSourceClick: () -> Unit,
    onOpenPasteTextDialog: () -> Unit,
    onImportContentJsonClick: () -> Unit,
    onNewQuestion: () -> Unit,
    onNewModule: () -> Unit,
    onOpenNeedsReviewQueue: (ContentReviewFilter) -> Unit,
    onSelectContentReviewFilter: (ContentReviewFilter) -> Unit,
    onViewImportedSource: (ImportedSourceEntity) -> Unit,
    onDeleteImportedSource: (ImportedSourceEntity) -> Unit,
    onExtractSourceText: (ImportedSourceEntity) -> Unit,
    onGenerateReviewerFromSource: (ImportedSourceEntity) -> Unit,
    onOpenLesson: (String) -> Unit,
    onEditImportedLesson: (ImportedLessonEntity) -> Unit,
    onDuplicateImportedLesson: (ImportedLessonEntity) -> Unit,
    onRequestDeleteImportedLesson: (ImportedLessonEntity) -> Unit,
    onApproveImportedLesson: (ImportedLessonEntity) -> Unit,
    onRejectImportedLesson: (ImportedLessonEntity) -> Unit,
    onEditImportedQuestion: (ImportedQuestionEntity) -> Unit,
    onDuplicateImportedQuestion: (ImportedQuestionEntity) -> Unit,
    onRequestDeleteImportedQuestion: (ImportedQuestionEntity) -> Unit,
    onApproveImportedQuestion: (ImportedQuestionEntity) -> Unit,
    onRejectImportedQuestion: (ImportedQuestionEntity) -> Unit,
    onOpenSavedPdf: (SavedPdfEntity) -> Unit,
    onDeleteSavedPdf: (SavedPdfEntity) -> Unit
) {
    BackHandler(onBack = onDismiss)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = "Manage content",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${state.importedSources.size} files • ${state.importedLessons.size} modules • ${state.importedQuestions.size} Qs",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("close_manage_content_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close Manage content"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        )
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .testTag("manage_content_list"),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Add study files or pasted text
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Add study files or reviewer packs",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Button(
                                    onClick = onPickSourceClick,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("sources_import_source_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.UploadFile,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Import source", maxLines = 1)
                                }
                                FilledTonalButton(
                                    onClick = onOpenPasteTextDialog,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("sources_paste_text_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TextSnippet,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Paste text / notes", maxLines = 1)
                                }
                                Text(
                                    text = "Supports PDF, DOCX, images, pasted notes, and JSON study packs.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 2. Imported files (extract, generate reviewer, open, delete)
                    if (state.importedSources.isNotEmpty()) {
                        item {
                            Text(
                                text = "Imported Files (${state.importedSources.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        items(state.importedSources, key = { "manage_src_${it.id}" }) { importedSrc ->
                            ImportedSourceCard(
                                source = importedSrc,
                                onOpen = { onViewImportedSource(importedSrc) },
                                onDelete = { onDeleteImportedSource(importedSrc) },
                                onExtractText = { onExtractSourceText(importedSrc) },
                                onGenerateReviewer = { onGenerateReviewerFromSource(importedSrc) }
                            )
                        }
                    }

                    // 3. Create, JSON import, Needs-Review Queue
                    item {
                        ImportedStudyContentHeaderCard(
                            lessonsCount = state.importedLessons.size,
                            questionsCount = state.importedQuestions.size,
                            onImportContentJson = onImportContentJsonClick,
                            onNewQuestion = onNewQuestion,
                            onNewModule = onNewModule,
                            pendingCount = state.pendingTotalCount,
                            rejectedCount = state.rejectedTotalCount,
                            onOpenNeedsReviewQueue = { onOpenNeedsReviewQueue(ContentReviewFilter.PENDING) }
                        )
                    }

                    // 4. Review filters + lesson/question cards
                    if (state.importedLessons.isNotEmpty() || state.importedQuestions.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val filterColors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                ContentReviewFilter.entries.forEach { filter ->
                                    val count = when (filter) {
                                        ContentReviewFilter.ALL -> state.importedLessons.size + state.importedQuestions.size
                                        ContentReviewFilter.PENDING -> state.pendingTotalCount
                                        ContentReviewFilter.REJECTED -> state.rejectedTotalCount
                                        ContentReviewFilter.APPROVED -> state.approvedTotalCount
                                    }
                                    FilterChip(
                                        selected = state.contentReviewFilter == filter,
                                        onClick = { onSelectContentReviewFilter(filter) },
                                        label = { Text("${filter.label} ($count)") },
                                        colors = filterColors,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("sources_review_filter_${filter.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }

                    val displayedLessons = state.filteredImportedLessons
                    val displayedQuestions = state.filteredImportedQuestions

                    if (
                        (state.importedLessons.isNotEmpty() || state.importedQuestions.isNotEmpty()) &&
                        displayedLessons.isEmpty() &&
                        displayedQuestions.isEmpty()
                    ) {
                        item {
                            Text(
                                text = "No ${state.contentReviewFilter.label.lowercase()} modules or questions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }

                    if (displayedLessons.isNotEmpty()) {
                        item {
                            Text(
                                text = "Study Modules (${displayedLessons.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(displayedLessons, key = { "manage_lesson_${it.id}" }) { lesson ->
                            val linkedCount = remember(lesson.id, lesson.title, state.importedQuestions) {
                                state.importedQuestions.count { q ->
                                    q.topicId == lesson.id ||
                                        (lesson.title.isNotBlank() && q.tosTopic.equals(lesson.title, ignoreCase = true))
                                }
                            }
                            ImportedLessonContentCard(
                                lesson = lesson,
                                linkedQuestionsCount = linkedCount,
                                onRead = { onOpenLesson(lesson.id) },
                                onEdit = { onEditImportedLesson(lesson) },
                                onDuplicate = { onDuplicateImportedLesson(lesson) },
                                onDelete = { onRequestDeleteImportedLesson(lesson) },
                                onApprove = { onApproveImportedLesson(lesson) },
                                onReject = { onRejectImportedLesson(lesson) }
                            )
                        }
                    }

                    if (displayedQuestions.isNotEmpty()) {
                        item {
                            Text(
                                text = "Questions (${displayedQuestions.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(displayedQuestions, key = { "manage_question_${it.id}" }) { question ->
                            ImportedQuestionContentCard(
                                question = question,
                                onEdit = { onEditImportedQuestion(question) },
                                onDuplicate = { onDuplicateImportedQuestion(question) },
                                onDelete = { onRequestDeleteImportedQuestion(question) },
                                onApprove = { onApproveImportedQuestion(question) },
                                onReject = { onRejectImportedQuestion(question) }
                            )
                        }
                    }

                    // 5. Saved PDFs delete/open management
                    if (state.savedPdfs.isNotEmpty()) {
                        item {
                            Text(
                                text = "Saved PDFs (${state.savedPdfs.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        items(state.savedPdfs, key = { "manage_pdf_${it.id}" }) { pdf ->
                            SavedPdfSourceCard(
                                pdf = pdf,
                                onOpen = { onOpenSavedPdf(pdf) },
                                onDelete = { onDeleteSavedPdf(pdf) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
}
