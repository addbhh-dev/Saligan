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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.local.ImportedSourceEntity
import com.example.data.local.LinkOpenTarget
import com.example.data.local.LinkedAppEntity
import com.example.data.local.SavedPdfEntity
import com.example.domain.LinkUrlValidator
import com.example.domain.model.CuratedSource
import com.example.domain.model.Question
import com.example.domain.model.SourceCategory
import com.example.domain.model.SyllabusTopic
import com.example.ui.components.DomainAccentColor
import com.example.ui.components.SaliganPillBadge
import com.example.ui.components.correctGreenContainerColor
import com.example.ui.components.correctGreenOnContainerColor
import com.example.ui.viewmodel.LibraryTab
import com.example.ui.viewmodel.SourcesUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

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
    onDeleteImportedLesson: (String) -> Unit,
    onResolveImportedFile: (String) -> File?,
    onClearStatusMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingLink by remember { mutableStateOf<LinkedAppEntity?>(null) }
    var deletingLink by remember { mutableStateOf<LinkedAppEntity?>(null) }
    var viewingPdf by remember { mutableStateOf<SavedPdfEntity?>(null) }
    var viewingImportedSource by remember { mutableStateOf<ImportedSourceEntity?>(null) }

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
                        text = "Sources & Saved Library",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Primary texts, saved PDFs, bookmarks, and linked study apps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    LibraryTab.entries.forEachIndexed { idx, tab ->
                        val count = when (tab) {
                            LibraryTab.CURATED_SOURCES ->
                                state.sources.size + state.savedPdfs.size + state.importedSources.size + state.importedLessons.size
                            LibraryTab.SAVED_BOOKMARKS ->
                                state.savedTopics.size + state.savedQuestions.size + state.savedSources.size + state.savedPdfs.size
                            LibraryTab.LINKED_APPS -> state.linkedApps.size
                        }
                        val labelText = "${tab.label} ($count)"
                        SegmentedButton(
                            selected = state.activeTab == tab,
                            onClick = { onSelectTab(tab) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = LibraryTab.entries.size),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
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
                                    onClick = {
                                        sourceFilePickerLauncher.launch(
                                            arrayOf(
                                                "application/pdf",
                                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                                "image/*",
                                                "application/json",
                                                "*/*"
                                            )
                                        )
                                    },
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
                                OutlinedButton(
                                    onClick = {
                                        contentJsonPickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("sources_import_content_json_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DataObject,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Import lessons/questions (JSON)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(
                                    text = "Supports PDF, DOCX, images, and JSON study packs.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (state.importedSources.isNotEmpty()) {
                        item {
                            Text(
                                text = "Imported Files (${state.importedSources.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        items(state.importedSources, key = { "imported_src_${it.id}" }) { importedSrc ->
                            ImportedSourceCard(
                                source = importedSrc,
                                onOpen = { viewingImportedSource = importedSrc },
                                onDelete = {
                                    onDeleteImportedSource(importedSrc.id)
                                    showMessage("Removed ${importedSrc.title}")
                                }
                            )
                        }
                    }

                    if (state.importedLessons.isNotEmpty() || state.importedQuestions.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Imported Study Content",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (state.importedQuestions.isNotEmpty()) {
                                    SaliganPillBadge(
                                        text = "${state.importedQuestions.size} Qs added",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        items(state.importedLessons, key = { "imported_lesson_${it.id}" }) { lesson ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { onOpenTopic(lesson.id) }
                                    .testTag("imported_lesson_card_${lesson.id}")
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
                                        contentDescription = "Imported lesson",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = lesson.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${lesson.componentName} • ${lesson.subjectName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenTopic(lesson.id) },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Read")
                                    }
                                    IconButton(
                                        onClick = {
                                            onDeleteImportedLesson(lesson.id)
                                            showMessage("Removed lesson ${lesson.title}")
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete imported lesson",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (state.savedPdfs.isNotEmpty()) {
                        item {
                            Text(
                                text = "Saved PDFs (${state.savedPdfs.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        items(state.savedPdfs, key = { "curated_pdf_${it.id}" }) { pdf ->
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

                    item {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text("Search authors, statutes, primary documents...") },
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sources_search_input")
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = state.selectedCategory == null,
                                onClick = { onSelectCategory(null) },
                                label = { Text("All Categories") }
                            )
                            SourceCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = state.selectedCategory == category,
                                    onClick = { onSelectCategory(category) },
                                    label = { Text(category.label) }
                                )
                            }
                        }
                    }

                    items(state.sources, key = { it.id }) { source ->
                        CuratedSourceCard(
                            source = source,
                            isSaved = source.id in state.bookmarkedSourceIds,
                            onToggleSave = { onToggleSourceBookmark(source.id, source.id in state.bookmarkedSourceIds) }
                        )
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
                                    onDelete = {
                                        onDeleteSavedPdf(pdf.id)
                                        showMessage("Removed ${pdf.title}")
                                    }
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
            onConfirmImport = onConfirmContentImport,
            onSwitchToBackupImporter = onSwitchToBackupImporter,
            onDismiss = onDismissContentImportDialog
        )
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
    val accent = DomainAccentColor(source.domainId)
    val domain = SaliganContentCatalog.findDomain(source.domainId)

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                        containerColor = accent.copy(alpha = 0.13f),
                        contentColor = accent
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
            Text(
                text = source.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                Text(
                    text = topic.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                SaliganPillBadge(
                    text = question.difficulty.label,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Answer: ${letters.getOrElse(question.correctIndex) { "" }}. ${question.choices.getOrElse(question.correctIndex) { "" }}",
                            style = MaterialTheme.typography.labelLarge,
                            color = correctGreenOnContainerColor()
                        )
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
