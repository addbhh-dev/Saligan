package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NetworkConnectivityHelper
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedLessonEntity
import com.example.data.local.ImportedQuestionEntity
import com.example.data.local.ImportedSourceEntity
import com.example.data.local.ImportedSourceType
import com.example.data.local.LinkOpenTarget
import com.example.data.local.LinkedAppEntity
import com.example.data.local.SavedPdfEntity
import com.example.domain.LinkUrlValidator
import com.example.domain.importer.CustomContentCodec
import com.example.domain.importer.ImportConflictMode
import com.example.domain.model.BleptComponent
import com.example.domain.model.CuratedSource
import com.example.domain.model.Question
import com.example.domain.model.ReviewStatus
import com.example.domain.model.SourceCategory
import com.example.domain.model.SyllabusTopic
import com.example.ui.components.LocalIsStarryNight
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.StarryCardBorder
import com.example.ui.components.StarryCardElevatedSurface
import com.example.ui.components.StarryCardSurface
import com.example.ui.components.StarryGoldAccent
import com.example.ui.components.StarryNightTabContainer
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.components.starryFilterChipBorder
import com.example.ui.components.starryFilterChipColors
import com.example.ui.components.starryOutlinedButtonBorder
import com.example.ui.components.starryOutlinedButtonColors
import com.example.ui.components.starryPrimaryButtonBorder
import com.example.ui.components.starryPrimaryButtonColors
import com.example.ui.components.starryToggleButtonBorder
import com.example.ui.components.starryToggleButtonColors
import com.example.ui.components.starryTonalButtonBorder
import com.example.ui.components.starryTonalButtonColors
import com.example.ui.components.warningAmberContainerColor
import com.example.ui.components.warningAmberOnContainerColor
import com.example.ui.viewmodel.ContentReviewFilter
import com.example.ui.viewmodel.LibraryTab
import com.example.ui.viewmodel.SourcesUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SourcesScreen(
    state: SourcesUiState,
    onSelectTab: (LibraryTab) -> Unit,
    onSelectCategory: (SourceCategory?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleSourceBookmark: (String, Boolean) -> Unit,
    onToggleQuestionBookmark: (Question) -> Unit,
    onToggleTopicBookmark: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    onSaveLinkedApp: (editingId: Long?, title: String, url: String, openIn: LinkOpenTarget, onResult: (Result<Unit>) -> Unit) -> Unit,
    onDeleteLinkedApp: (Long) -> Unit,
    onMoveLinkedAppUp: (Long) -> Unit,
    onMoveLinkedAppDown: (Long) -> Unit,
    onDeleteSavedPdf: (Long) -> Unit,
    onResolvePdfFile: (String) -> File?,
    onOpenLinkedAppWebView: (linkId: Long, offlineMode: Boolean) -> Unit,
    onPickSourceFile: (fileName: String, mimeType: String?, bytes: ByteArray) -> Unit,
    onPickContentJson: (fileName: String, rawJson: String) -> Unit,
    onSetReplaceDuplicates: (Boolean) -> Unit,
    onConfirmContentImport: () -> Unit,
    onDismissContentImportDialog: () -> Unit,
    onSwitchToBackupImporter: (String) -> Unit,
    onDeleteImportedSource: (Long) -> Unit,
    onNewQuestion: () -> Unit,
    onNewModule: () -> Unit,
    onEditImportedLesson: (ImportedLessonEntity) -> Unit,
    onDuplicateImportedLesson: (ImportedLessonEntity) -> Unit,
    onRequestDeleteImportedLesson: (ImportedLessonEntity) -> Unit,
    onEditImportedQuestion: (ImportedQuestionEntity) -> Unit,
    onDuplicateImportedQuestion: (ImportedQuestionEntity) -> Unit,
    onRequestDeleteImportedQuestion: (ImportedQuestionEntity) -> Unit,
    onConfirmDeleteImportedContent: () -> Unit,
    onDismissDeleteImportedContent: () -> Unit,
    onResolveImportedFile: (String) -> File?,
    onClearStatusMessage: () -> Unit,
    onExtractSourceText: (ImportedSourceEntity, Boolean) -> Unit = { _, _ -> },
    onCancelSourceExtraction: () -> Unit = {},
    onUpdateExtractedPageText: (Int, String) -> Unit = { _, _ -> },
    onSaveExtractedText: () -> Unit = {},
    onDismissExtractedPreview: () -> Unit = {},
    onGenerateReviewerFromPreview: () -> Unit = {},
    onGenerateReviewerFromSource: (ImportedSourceEntity) -> Unit = {},
    onCancelReviewerGeneration: () -> Unit = {},
    onDismissGenerationSummary: () -> Unit = {},
    onDismissExtractionOrGenerationError: () -> Unit = {},
    onApproveImportedQuestion: (ImportedQuestionEntity) -> Unit = {},
    onRejectImportedQuestion: (ImportedQuestionEntity) -> Unit = {},
    onApproveImportedLesson: (ImportedLessonEntity) -> Unit = {},
    onRejectImportedLesson: (ImportedLessonEntity) -> Unit = {},
    onSelectContentReviewFilter: (ContentReviewFilter) -> Unit = {},
    onOpenNeedsReviewQueue: (ContentReviewFilter) -> Unit = {},
    onDismissNeedsReviewQueue: () -> Unit = {},
    onSelectQueueFilter: (ContentReviewFilter) -> Unit = {},
    onToggleQueueLessonSelection: (String) -> Unit = {},
    onToggleQueueQuestionSelection: (String) -> Unit = {},
    onSelectAllInQueue: () -> Unit = {},
    onClearQueueSelection: () -> Unit = {},
    onBulkApproveQueue: () -> Unit = {},
    onBulkRejectQueue: () -> Unit = {},
    onBulkApproveAllPendingInQueue: () -> Unit = {},
    onOpenPasteTextDialog: () -> Unit = {},
    onDismissPasteTextDialog: () -> Unit = {},
    onImportPastedTextAndExtract: (title: String, rawText: String, folder: BleptComponent) -> Unit = { _, _, _ -> },
    onImportPastedTextAndGenerate: (title: String, rawText: String, folder: BleptComponent) -> Unit = { _, _, _ -> },
    onSelectFolder: (BleptComponent?) -> Unit = {},
    onConfirmPendingSourceUpload: (BleptComponent) -> Unit = {},
    onDismissPendingSourceUpload: () -> Unit = {},
    onChangeSourceFolder: (ImportedSourceEntity, BleptComponent) -> Unit = { _, _ -> },
    onSetConflictMode: (ImportConflictMode) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddEditDialog by remember { mutableStateOf(false) }
    var showPasteJsonDialog by remember { mutableStateOf(false) }
    var editingLink by remember { mutableStateOf<LinkedAppEntity?>(null) }
    var deletingLink by remember { mutableStateOf<LinkedAppEntity?>(null) }
    var viewingPdf by remember { mutableStateOf<SavedPdfEntity?>(null) }
    var viewingImportedSource by remember { mutableStateOf<ImportedSourceEntity?>(null) }
    val isStarrySourcesTab = state.activeTab == LibraryTab.CURATED_SOURCES

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
            onClearStatusMessage()
        }
    }

    val sourceFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val payload = withContext(Dispatchers.IO) {
                    readPickedUriBytes(context, uri)
                }
                if (payload == null) {
                    showMessage("Could not read selected file.")
                } else {
                    val (name, mime, bytes) = payload
                    onPickSourceFile(name, mime, bytes)
                }
            }
        }
    }

    val contentJsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val payload = withContext(Dispatchers.IO) {
                    readPickedUriBytes(context, uri)
                }
                if (payload == null) {
                    showMessage("Could not read selected JSON file.")
                } else {
                    val (name, _, bytes) = payload
                    onPickContentJson(name, bytes.decodeToString())
                }
            }
        }
    }

    fun handleOpenLinkedApp(link: LinkedAppEntity) {
        val online = NetworkConnectivityHelper.isOnline(context)
        val hasSavedCopy = state.savedCopyStatus[link.id] == true
        if (!online) {
            if (hasSavedCopy) {
                onOpenLinkedAppWebView(link.id, true)
            } else {
                showMessage("This link needs internet")
            }
            return
        }

        val target = LinkOpenTarget.fromRaw(link.openIn)
        if (target == LinkOpenTarget.BROWSER) {
            if (LinkUrlValidator.isSafeWebUrl(link.url)) {
                val opened = runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url))
                    context.startActivity(intent)
                }.isSuccess
                if (!opened) {
                    showMessage("No browser app found to open this link.")
                }
            } else {
                showMessage("Only http and https links are allowed.")
            }
        } else {
            onOpenLinkedAppWebView(link.id, false)
        }
    }

    StarryNightTabContainer(
        enabled = isStarrySourcesTab,
        modifier = modifier.fillMaxSize()
    ) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val studyQuery = state.searchQuery.trim().lowercase()
        val approvedLessons = remember(state.importedLessons, studyQuery, state.selectedFolder) {
            state.importedLessons.filter { lesson ->
                CustomContentCodec.lessonReviewStatus(lesson) == ReviewStatus.APPROVED &&
                    (state.selectedFolder == null || state.folderForLesson(lesson) == state.selectedFolder) &&
                    (studyQuery.isBlank() ||
                        lesson.title.lowercase().contains(studyQuery) ||
                        lesson.subjectName.lowercase().contains(studyQuery) ||
                        lesson.summary.lowercase().contains(studyQuery))
            }
        }
        val matchingPdfs = remember(state.savedPdfs, studyQuery) {
            if (studyQuery.isBlank()) {
                state.savedPdfs
            } else {
                state.savedPdfs.filter {
                    it.title.lowercase().contains(studyQuery) ||
                        it.sourceUrl.lowercase().contains(studyQuery)
                }
            }
        }
        val matchingImportedPdfs = remember(state.folderFilteredImportedSources, studyQuery) {
            state.folderFilteredImportedSources.filter { src ->
                ImportedSourceType.fromRaw(src.sourceType) == ImportedSourceType.PDF &&
                    (studyQuery.isBlank() || src.title.lowercase().contains(studyQuery))
            }
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Sources & Library",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (isStarrySourcesTab) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Text(
                        text = "Primary texts, study modules, and saved resources",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                val approvedLessonsCount = remember(state.importedLessons) {
                    state.importedLessons.count {
                        CustomContentCodec.lessonReviewStatus(it) == ReviewStatus.APPROVED
                    }
                }
                val importedPdfCount = remember(state.importedSources) {
                    state.importedSources.count {
                        ImportedSourceType.fromRaw(it.sourceType) == ImportedSourceType.PDF
                    }
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    LibraryTab.entries.forEachIndexed { idx, tab ->
                        val count = when (tab) {
                            LibraryTab.CURATED_SOURCES ->
                                state.sources.size + state.savedPdfs.size + importedPdfCount + approvedLessonsCount
                            LibraryTab.SAVED_BOOKMARKS ->
                                state.savedTopics.size + state.savedQuestions.size + state.savedSources.size + state.savedPdfs.size
                            LibraryTab.LINKED_APPS -> state.linkedApps.size
                        }
                        val labelText = "${tab.label} ($count)"
                        SegmentedButton(
                            selected = state.activeTab == tab,
                            onClick = { onSelectTab(tab) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = LibraryTab.entries.size),
                            colors = if (isStarrySourcesTab) {
                                SegmentedButtonDefaults.colors(
                                    activeContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    activeContentColor = MaterialTheme.colorScheme.onSurface,
                                    inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                                    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    activeBorderColor = MaterialTheme.colorScheme.secondary,
                                    inactiveBorderColor = StarryCardBorder
                                )
                            } else {
                                SegmentedButtonDefaults.colors(
                                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            },
                            modifier = Modifier.testTag("sources_tab_${tab.name.lowercase()}")
                        ) {
                            Text(
                                text = labelText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            when (state.activeTab) {
                LibraryTab.CURATED_SOURCES -> {
                    // 1. Import options first
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isStarrySourcesTab) StarryCardElevatedSurface else MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            border = BorderStroke(1.dp, if (isStarrySourcesTab) StarryCardBorder else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sources_import_options_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Import options",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Button(
                                    onClick = {
                                        sourceFilePickerLauncher.launch(
                                            arrayOf(
                                                "application/pdf",
                                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                                "image/*",
                                                "text/plain",
                                                "application/json",
                                                "*/*"
                                            )
                                        )
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                    colors = starryPrimaryButtonColors(),
                                    border = starryPrimaryButtonBorder(),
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
                                    shape = MaterialTheme.shapes.medium,
                                    colors = starryTonalButtonColors(),
                                    border = starryTonalButtonBorder(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("sources_paste_text_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TextSnippet,
                                        contentDescription = null,
                                        tint = if (isStarrySourcesTab) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Unspecified,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Paste text / notes", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        contentJsonPickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                    colors = starryOutlinedButtonColors(),
                                    border = starryOutlinedButtonBorder(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("sources_tab_import_json_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DataObject,
                                        contentDescription = null,
                                        tint = if (isStarrySourcesTab) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Unspecified,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Import lessons/questions (JSON)",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { showPasteJsonDialog = true },
                                    shape = MaterialTheme.shapes.medium,
                                    colors = starryTonalButtonColors(),
                                    border = starryTonalButtonBorder(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("sources_tab_paste_json_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentPaste,
                                        contentDescription = null,
                                        tint = if (isStarrySourcesTab) MaterialTheme.colorScheme.secondary else androidx.compose.ui.graphics.Color.Unspecified,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Paste JSON",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Supports PDF, DOCX, images, pasted notes, and JSON study packs.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 2. Manage content: actions + three folders + uploaded sources + Pending/Approved buttons
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isStarrySourcesTab) StarryCardSurface else MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            border = BorderStroke(1.dp, if (isStarrySourcesTab) StarryCardBorder else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sources_manage_content_section")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Manage content",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    SaliganPillBadge(
                                        text = "${state.importedSources.size} files • ${state.importedLessons.size} mod • ${state.importedQuestions.size} Qs",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        monospace = true
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onNewQuestion,
                                        shape = MaterialTheme.shapes.medium,
                                        colors = starryPrimaryButtonColors(),
                                        border = starryPrimaryButtonBorder(),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("sources_new_question_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("New question", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    FilledTonalButton(
                                        onClick = onNewModule,
                                        shape = MaterialTheme.shapes.medium,
                                        colors = starryTonalButtonColors(),
                                        border = starryTonalButtonBorder(),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("sources_new_module_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = null,
                                            tint = if (isStarrySourcesTab) MaterialTheme.colorScheme.secondary else androidx.compose.ui.graphics.Color.Unspecified,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("New module", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }

                                if (state.importedLessons.isNotEmpty() || state.importedQuestions.isNotEmpty() || state.pendingTotalCount > 0 || state.rejectedTotalCount > 0) {
                                    val queueBadgeText = buildString {
                                        append("Needs-Review Queue")
                                        if (state.pendingTotalCount > 0 || state.rejectedTotalCount > 0) {
                                            append(" (")
                                            val parts = buildList {
                                                if (state.pendingTotalCount > 0) add("${state.pendingTotalCount} pending")
                                                if (state.rejectedTotalCount > 0) add("${state.rejectedTotalCount} rejected")
                                            }
                                            append(parts.joinToString(" • "))
                                            append(")")
                                        }
                                    }
                                    FilledTonalButton(
                                        onClick = { onOpenNeedsReviewQueue(ContentReviewFilter.PENDING) },
                                        shape = MaterialTheme.shapes.medium,
                                        colors = starryTonalButtonColors(),
                                        border = starryTonalButtonBorder(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("sources_open_needs_review_queue_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FactCheck,
                                            contentDescription = null,
                                            tint = if (isStarrySourcesTab) MaterialTheme.colorScheme.secondary else androidx.compose.ui.graphics.Color.Unspecified,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = queueBadgeText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Text(
                                    text = "Folders",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val folderChipColors = starryFilterChipColors()
                                    FilterChip(
                                        selected = state.selectedFolder == null,
                                        onClick = { onSelectFolder(null) },
                                        label = { Text("All (${state.importedSources.size})") },
                                        colors = folderChipColors,
                                        border = starryFilterChipBorder(state.selectedFolder == null),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("sources_folder_all")
                                    )
                                    BleptComponent.entries.forEach { folder ->
                                        val isSelected = state.selectedFolder == folder
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { onSelectFolder(if (isSelected) null else folder) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Filled.Folder,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            label = { Text("${folder.folderLabel()} (${state.countSourcesInFolder(folder)})") },
                                            colors = folderChipColors,
                                            border = starryFilterChipBorder(isSelected),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("sources_folder_${folder.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Uploaded sources in Manage content
                    item {
                        Text(
                            text = buildString {
                                append("Uploaded Sources")
                                val activeFolder = state.selectedFolder
                                if (activeFolder != null) {
                                    append(" — ${activeFolder.folderLabel()}")
                                }
                                append(" (${state.folderFilteredImportedSources.size})")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    if (state.folderFilteredImportedSources.isEmpty()) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = if (isStarrySourcesTab) StarryCardSurface else MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, if (isStarrySourcesTab) StarryCardBorder else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sources_uploaded_empty")
                            ) {
                                Text(
                                    text = if (state.selectedFolder != null) {
                                        "No uploaded sources in ${state.selectedFolder.folderLabel()} yet."
                                    } else {
                                        "No uploaded sources yet. Use Import source or Paste text above."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    } else {
                        items(state.folderFilteredImportedSources, key = { "manage_src_${it.id}" }) { importedSrc ->
                            ImportedSourceCard(
                                source = importedSrc,
                                onOpen = { viewingImportedSource = importedSrc },
                                onDelete = {
                                    onDeleteImportedSource(importedSrc.id)
                                    showMessage("Removed ${importedSrc.title}")
                                },
                                onExtractText = { onExtractSourceText(importedSrc, false) },
                                onGenerateReviewer = { onGenerateReviewerFromSource(importedSrc) },
                                folder = state.folderForSource(importedSrc),
                                onChangeFolder = { targetFolder ->
                                    onChangeSourceFolder(importedSrc, targetFolder)
                                }
                            )
                        }
                    }

                    // Pending and Approved buttons below uploaded sources
                    item {
                        val isPendingSelected = state.contentReviewFilter == ContentReviewFilter.PENDING
                        val isApprovedSelected = state.contentReviewFilter == ContentReviewFilter.APPROVED
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onSelectContentReviewFilter(
                                            if (isPendingSelected) ContentReviewFilter.ALL else ContentReviewFilter.PENDING
                                        )
                                    },
                                    colors = starryToggleButtonColors(isPendingSelected),
                                    border = starryToggleButtonBorder(isPendingSelected),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("sources_pending_button")
                                ) {
                                    Text("Pending (${state.pendingTotalCount})", maxLines = 1)
                                }

                                Button(
                                    onClick = {
                                        onSelectContentReviewFilter(
                                            if (isApprovedSelected) ContentReviewFilter.ALL else ContentReviewFilter.APPROVED
                                        )
                                    },
                                    colors = starryToggleButtonColors(isApprovedSelected),
                                    border = starryToggleButtonBorder(isApprovedSelected),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("sources_approved_button")
                                ) {
                                    Text("Approved (${state.approvedTotalCount})", maxLines = 1)
                                }
                            }

                            if (state.contentReviewFilter != ContentReviewFilter.ALL || state.rejectedTotalCount > 0) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val filterChipColors = starryFilterChipColors()
                                    FilterChip(
                                        selected = state.contentReviewFilter == ContentReviewFilter.ALL,
                                        onClick = { onSelectContentReviewFilter(ContentReviewFilter.ALL) },
                                        label = {
                                            Text("All (${state.pendingTotalCount + state.approvedTotalCount + state.rejectedTotalCount})")
                                        },
                                        colors = filterChipColors,
                                        border = starryFilterChipBorder(state.contentReviewFilter == ContentReviewFilter.ALL),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("sources_review_filter_all")
                                    )
                                    if (state.rejectedTotalCount > 0 || state.contentReviewFilter == ContentReviewFilter.REJECTED) {
                                        FilterChip(
                                            selected = state.contentReviewFilter == ContentReviewFilter.REJECTED,
                                            onClick = { onSelectContentReviewFilter(ContentReviewFilter.REJECTED) },
                                            label = { Text("Rejected (${state.rejectedTotalCount})") },
                                            colors = filterChipColors,
                                            border = starryFilterChipBorder(state.contentReviewFilter == ContentReviewFilter.REJECTED),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("sources_review_filter_rejected")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val displayedLessons = state.filteredImportedLessons
                    val displayedQuestions = state.filteredImportedQuestions
                    if ((state.importedLessons.isNotEmpty() || state.importedQuestions.isNotEmpty()) &&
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
                                onRead = { onOpenTopic(lesson.id) },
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

                    // 3. Search, Category filters, Saved PDFs & Curated Sources below
                    item {
                        val searchFieldColors = if (isStarrySourcesTab) {
                            OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = StarryCardSurface,
                                unfocusedContainerColor = StarryCardSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = StarryCardBorder
                            )
                        } else {
                            OutlinedTextFieldDefaults.colors()
                        }
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text("Search modules, PDFs, primary sources...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search sources") },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            colors = searchFieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sources_search_input")
                        )
                    }

                    item {
                        val categoryChipColors = starryFilterChipColors()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = state.selectedCategory == null,
                                onClick = { onSelectCategory(null) },
                                label = { Text("All Categories") },
                                colors = categoryChipColors,
                                border = starryFilterChipBorder(state.selectedCategory == null),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            SourceCategory.entries.forEach { category ->
                                val selected = state.selectedCategory == category
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectCategory(category) },
                                    label = { Text(category.label) },
                                    colors = categoryChipColors,
                                    border = starryFilterChipBorder(selected),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    if (approvedLessons.isNotEmpty()) {
                        item {
                            Text(
                                text = "Approved Modules (${approvedLessons.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        items(approvedLessons, key = { "study_lesson_${it.id}" }) { lesson ->
                            val linkedCount = remember(lesson.id, lesson.title, state.importedQuestions) {
                                state.importedQuestions.count { q ->
                                    CustomContentCodec.normalizeReviewStatus(q.reviewStatus) == ReviewStatus.APPROVED &&
                                        (q.topicId == lesson.id ||
                                            (lesson.title.isNotBlank() && q.tosTopic.equals(lesson.title, ignoreCase = true)))
                                }
                            }
                            ApprovedLessonStudyCard(
                                lesson = lesson,
                                linkedQuestionsCount = linkedCount,
                                onRead = { onOpenTopic(lesson.id) }
                            )
                        }
                    }

                    if (matchingPdfs.isNotEmpty() || matchingImportedPdfs.isNotEmpty()) {
                        item {
                            Text(
                                text = "PDFs (${matchingPdfs.size + matchingImportedPdfs.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        items(matchingImportedPdfs, key = { "curated_imported_pdf_${it.id}" }) { importedPdf ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { viewingImportedSource = importedPdf }
                                    .testTag("sources_imported_pdf_card_${importedPdf.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PictureAsPdf,
                                        contentDescription = "PDF file",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = importedPdf.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SaliganPillBadge(
                                        text = "${importedPdf.pageCount}p",
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        monospace = true
                                    )
                                }
                            }
                        }
                        items(matchingPdfs, key = { "curated_pdf_${it.id}" }) { pdf ->
                            SavedPdfSourceCard(
                                pdf = pdf,
                                onOpen = { viewingPdf = pdf },
                                onDelete = {
                                    onDeleteSavedPdf(pdf.id)
                                    showMessage("Removed ${pdf.title}")
                                }
                            )
                        }
                    }

                    if (state.sources.isNotEmpty()) {
                        item {
                            Text(
                                text = "Curated Sources (${state.sources.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        items(state.sources, key = { it.id }) { source ->
                            CuratedSourceCard(
                                source = source,
                                isSaved = source.id in state.bookmarkedSourceIds,
                                onToggleSave = { onToggleSourceBookmark(source.id, source.id in state.bookmarkedSourceIds) }
                            )
                        }
                    }
                }

                    LibraryTab.SAVED_BOOKMARKS -> {
                        val hasAnySaved = state.savedTopics.isNotEmpty() ||
                            state.savedQuestions.isNotEmpty() ||
                            state.savedSources.isNotEmpty() ||
                            state.savedPdfs.isNotEmpty()

                        if (!hasAnySaved) {
                            item {
                                EmptySavedLibraryCard()
                            }
                        } else {
                            if (state.savedPdfs.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Saved PDFs (${state.savedPdfs.size})",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                items(state.savedPdfs, key = { "saved_pdf_${it.id}" }) { pdf ->
                                    SavedPdfSourceCard(
                                        pdf = pdf,
                                        onOpen = { viewingPdf = pdf },
                                        onDelete = null
                                    )
                                }
                            }

                            if (state.savedTopics.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Bookmarked Topics (${state.savedTopics.size})",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                items(state.savedTopics, key = { "saved_top_${it.id}" }) { topic ->
                                    SavedTopicCard(
                                        topic = topic,
                                        onOpen = { onOpenTopic(topic.id) },
                                        onRemoveBookmark = { onToggleTopicBookmark(topic.id) }
                                    )
                                }
                            }

                            if (state.savedQuestions.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Bookmarked Questions (${state.savedQuestions.size})",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                items(state.savedQuestions, key = { "saved_q_${it.id}" }) { question ->
                                    SavedQuestionCard(
                                        question = question,
                                        onRemoveBookmark = { onToggleQuestionBookmark(question) }
                                    )
                                }
                            }

                            if (state.savedSources.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Saved Sources (${state.savedSources.size})",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                items(state.savedSources, key = { "saved_src_${it.id}" }) { source ->
                                    CuratedSourceCard(
                                        source = source,
                                        isSaved = true,
                                        onToggleSave = { onToggleSourceBookmark(source.id, true) }
                                    )
                                }
                            }
                        }
                    }

                    LibraryTab.LINKED_APPS -> {
                        item {
                            LinkedAppsHeaderCard(
                                linkCount = state.linkedApps.size,
                                onAddLink = {
                                    editingLink = null
                                    showAddEditDialog = true
                                }
                            )
                        }

                        if (state.linkedApps.isEmpty()) {
                            item {
                                EmptyLinkedAppsCard(
                                    onAddLink = {
                                        editingLink = null
                                        showAddEditDialog = true
                                    }
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = state.linkedApps,
                                key = { _, link -> "linked_app_${link.id}" }
                            ) { index, link ->
                                LinkedAppCard(
                                    link = link,
                                    hasSavedCopy = state.savedCopyStatus[link.id] == true,
                                    isFirst = index == 0,
                                    isLast = index == state.linkedApps.lastIndex,
                                    onOpen = { handleOpenLinkedApp(link) },
                                    onMoveUp = { onMoveLinkedAppUp(link.id) },
                                    onMoveDown = { onMoveLinkedAppDown(link.id) },
                                    onEdit = {
                                        editingLink = link
                                        showAddEditDialog = true
                                    },
                                    onDelete = { deletingLink = link }
                                )
                            }
                        }
                    }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .testTag("sources_snackbar_host")
        )
    }

    if (showAddEditDialog) {
        AddEditLinkedAppDialog(
            editingLink = editingLink,
            onDismiss = { showAddEditDialog = false },
            onConfirm = { title, url, openIn ->
                val targetId = editingLink?.id
                onSaveLinkedApp(targetId, title, url, openIn) { result ->
                    if (result.isSuccess) {
                        showAddEditDialog = false
                        showMessage(if (targetId == null) "Link saved" else "Link updated")
                    } else {
                        showMessage(result.exceptionOrNull()?.message ?: "Could not save link")
                    }
                }
            }
        )
    }

    val linkPendingDelete = deletingLink
    if (linkPendingDelete != null) {
        AlertDialog(
            onDismissRequest = { deletingLink = null },
            title = { Text("Delete linked app?") },
            text = {
                Text("Remove \"${linkPendingDelete.title}\" and any saved offline page copy from Saligan?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteLinkedApp(linkPendingDelete.id)
                        deletingLink = null
                        showMessage("Deleted ${linkPendingDelete.title}")
                    },
                    modifier = Modifier.testTag("confirm_delete_linked_app")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingLink = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    val activePdf = viewingPdf
    if (activePdf != null) {
        SavedPdfViewerDialog(
            pdf = activePdf,
            pdfFile = onResolvePdfFile(activePdf.fileName),
            onDismiss = { viewingPdf = null }
        )
    }

    val activeImportedSource = viewingImportedSource
    if (activeImportedSource != null) {
        ImportedSourceViewerDialog(
            source = activeImportedSource,
            file = onResolveImportedFile(activeImportedSource.fileName),
            onDismiss = { viewingImportedSource = null }
        )
    }

    val dialogState = state.contentImportDialog
    if (dialogState != null) {
        ContentImportPreviewDialog(
            dialogState = dialogState,
            onSetReplaceDuplicates = onSetReplaceDuplicates,
            onSetConflictMode = onSetConflictMode,
            onConfirmImport = onConfirmContentImport,
            onSwitchToBackupImporter = onSwitchToBackupImporter,
            onDismiss = onDismissContentImportDialog
        )
    }

    val pendingDeleteTarget = state.pendingDeleteContent
    if (pendingDeleteTarget != null) {
        ConfirmDeleteImportedContentDialog(
            target = pendingDeleteTarget,
            onConfirm = onConfirmDeleteImportedContent,
            onDismiss = onDismissDeleteImportedContent
        )
    }

    val activeExtractionProgress = state.extractionProgress
    if (activeExtractionProgress != null) {
        SourceExtractionProgressDialog(
            progress = activeExtractionProgress,
            onCancel = onCancelSourceExtraction
        )
    }

    val activeExtractedPreview = state.extractedPreview
    if (activeExtractedPreview != null) {
        ExtractedSourcePreviewDialog(
            preview = activeExtractedPreview,
            onPageTextChange = onUpdateExtractedPageText,
            onReextractWithCrop = { cropMargins ->
                onExtractSourceText(activeExtractedPreview.source, cropMargins)
            },
            onSaveText = onSaveExtractedText,
            onGenerateReviewer = onGenerateReviewerFromPreview,
            onDismiss = onDismissExtractedPreview
        )
    }

    val activeGenerationProgress = state.generationProgress
    if (activeGenerationProgress != null) {
        ReviewerGenerationProgressDialog(
            progress = activeGenerationProgress,
            onCancel = onCancelReviewerGeneration
        )
    }

    val activeGenerationSummary = state.generationSummary
    if (activeGenerationSummary != null) {
        ReviewerGenerationSummaryDialog(
            summary = activeGenerationSummary,
            onOpenReviewQueue = {
                onDismissGenerationSummary()
                onOpenNeedsReviewQueue(ContentReviewFilter.PENDING)
            },
            onDismiss = onDismissGenerationSummary
        )
    }

    val pendingUpload = state.pendingSourceUpload
    if (pendingUpload != null) {
        ChooseSourceFolderDialog(
            fileName = pendingUpload.fileName,
            initialFolder = pendingUpload.initialFolder,
            onConfirm = onConfirmPendingSourceUpload,
            onDismiss = onDismissPendingSourceUpload
        )
    }

    if (state.showPasteTextDialog) {
        PasteSourceTextDialog(
            initialFolder = state.selectedFolder ?: BleptComponent.GENERAL_EDUCATION,
            onExtractAndPreview = onImportPastedTextAndExtract,
            onGenerateReviewer = onImportPastedTextAndGenerate,
            onDismiss = onDismissPasteTextDialog
        )
    }

    if (state.showNeedsReviewQueue) {
        NeedsReviewQueueDialog(
            state = state,
            onSelectFilter = onSelectQueueFilter,
            onToggleLessonSelection = onToggleQueueLessonSelection,
            onToggleQuestionSelection = onToggleQueueQuestionSelection,
            onSelectAll = onSelectAllInQueue,
            onClearSelection = onClearQueueSelection,
            onBulkApprove = onBulkApproveQueue,
            onBulkReject = onBulkRejectQueue,
            onBulkApproveAllPending = onBulkApproveAllPendingInQueue,
            onApproveLesson = onApproveImportedLesson,
            onRejectLesson = onRejectImportedLesson,
            onEditLesson = { lesson ->
                onDismissNeedsReviewQueue()
                onEditImportedLesson(lesson)
            },
            onReadLesson = { lesson ->
                onDismissNeedsReviewQueue()
                onOpenTopic(lesson.id)
            },
            onApproveQuestion = onApproveImportedQuestion,
            onRejectQuestion = onRejectImportedQuestion,
            onEditQuestion = { question ->
                onDismissNeedsReviewQueue()
                onEditImportedQuestion(question)
            },
            onDismiss = onDismissNeedsReviewQueue
        )
    }

    if (showPasteJsonDialog) {
        PasteJsonDialog(
            onInspectJson = { rawJson ->
                showPasteJsonDialog = false
                onPickContentJson("pasted_content.json", rawJson)
            },
            onDismiss = { showPasteJsonDialog = false }
        )
    }

    val activePipelineError = state.extractionOrGenerationError
    if (activePipelineError != null) {
        SourcePipelineErrorDialog(
            errorMessage = activePipelineError,
            onDismiss = onDismissExtractionOrGenerationError
        )
    }
    }
}

private fun readPickedUriBytes(context: Context, uri: Uri): Triple<String, String?, ByteArray>? {
    return runCatching {
        val resolver = context.contentResolver
        var displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "imported_file"
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    val fetched = cursor.getString(idx)
                    if (!fetched.isNullOrBlank()) {
                        displayName = fetched
                    }
                }
            }
        }
        val mimeType = resolver.getType(uri)
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        Triple(displayName, mimeType, bytes)
    }.getOrNull()
}

@Composable
private fun CuratedSourceCard(
    source: CuratedSource,
    isSaved: Boolean,
    onToggleSave: () -> Unit
) {
    var expanded by remember(source.id) { mutableStateOf(false) }
    val domain = SaliganContentCatalog.findDomain(source.domainId)

    val isStarry = LocalIsStarryNight.current
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isStarry) StarryCardSurface else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, if (isStarry) StarryCardBorder else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable { expanded = !expanded }
            .testTag("source_card_${source.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    SaliganPillBadge(
                        text = source.category.label,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (domain != null) {
                        SaliganPillBadge(
                            text = domain.code,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            monospace = true
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("source_bookmark_${source.id}")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove saved source" else "Save source",
                            tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse source" else "Expand source",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = source.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${source.authorOrAgency} • ${source.yearOrEdition}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )


            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Key LET Focus Points:",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    source.letFocusPoints.forEach { pt ->
                        Text(
                            text = "• $pt",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = source.citation,
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySavedLibraryCard() {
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_bookmarks_1796887513556),
                contentDescription = "Empty saved study library illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(MaterialTheme.shapes.medium)
            )
            Text(
                text = "Your Saved Study Shelf Is Empty",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Bookmark syllabus topics, tricky practice questions, curated sources, or save web pages as PDFs to review offline anytime.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SavedTopicCard(
    topic: SyllabusTopic,
    onOpen: () -> Unit,
    onRemoveBookmark: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "${topic.code} ${topic.title}", style = MaterialTheme.typography.titleSmall)
            }

            IconButton(onClick = onRemoveBookmark) {
                Icon(
                    imageVector = Icons.Filled.Bookmark,
                    contentDescription = "Remove topic bookmark",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SavedQuestionCard(
    question: Question,
    onRemoveBookmark: () -> Unit
) {
    var revealed by remember(question.id) { mutableStateOf(false) }
    val letters = listOf("A", "B", "C", "D")

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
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
                val domain = SaliganContentCatalog.findDomain(question.domainId)
                if (domain != null) {
                    SaliganPillBadge(
                        text = domain.code,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        monospace = true
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                Row {
                    IconButton(onClick = { revealed = !revealed }) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = "Reveal answer"
                        )
                    }
                    IconButton(onClick = onRemoveBookmark) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = "Remove question bookmark",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Text(text = question.stem, style = MaterialTheme.typography.titleSmall)

            AnimatedVisibility(visible = revealed) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = correctGreenContainerColor(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Answer: ${letters.getOrElse(question.correctIndex) { "" }}. ${question.choices.getOrElse(question.correctIndex) { "" }}",
                                style = MaterialTheme.typography.labelLarge,
                                color = correctGreenOnContainerColor(),
                                modifier = Modifier.weight(1f)
                            )
                            SaliganPillBadge(
                                text = question.difficulty.label,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = question.rationale,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
