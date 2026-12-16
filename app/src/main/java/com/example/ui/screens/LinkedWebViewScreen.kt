package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.TextSnippet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.NetworkConnectivityHelper
import com.example.data.local.OfflinePageStorage
import com.example.data.repository.SaliganRepository
import com.example.domain.LinkUrlValidator
import com.example.domain.ScannableTextClip
import com.example.domain.VideoUrlClassifier
import com.example.domain.WebScannableTextFormatter
import com.example.ui.components.saliganBaseBackground
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkedWebViewScreen(
    linkId: Long,
    initialOfflineMode: Boolean,
    repository: SaliganRepository,
    offlineStorage: OfflinePageStorage,
    onClose: () -> Unit,
    onMakeVideoUrlOffline: ((url: String, title: String?) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val link by repository.observeLinkedAppById(linkId).collectAsStateWithLifecycle(initialValue = null)

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var pageFinished by remember { mutableStateOf(false) }
    var pageTitle by remember { mutableStateOf("") }
    var currentLiveUrl by remember { mutableStateOf("") }
    var viewingOfflineCopy by remember { mutableStateOf(initialOfflineMode) }
    var needsInternetError by remember { mutableStateOf(false) }
    var isSavingArchive by remember { mutableStateOf(false) }
    var isCopyingText by remember { mutableStateOf(false) }
    var isSavingStagedText by remember { mutableStateOf(false) }
    var stagedClips by remember(linkId) { mutableStateOf(offlineStorage.loadStagedClips(linkId)) }
    var showStagedPreviewDialog by remember { mutableStateOf(false) }
    var customSaveTitle by remember { mutableStateOf("") }
    var initialLoaded by remember(linkId) { mutableStateOf(false) }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onClose()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                webChromeClient = null
                destroy()
            }
            webViewRef = null
        }
    }

    val activeLink = link
    if (activeLink == null) {
        Scaffold(
            modifier = Modifier.saliganBaseBackground(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = { Text("Linked app") },
                    navigationIcon = {
                        IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Close web viewer")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading link...", style = MaterialTheme.typography.bodyMedium)
            }
        }
        return
    }

    LaunchedEffect(activeLink.id, webViewRef) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (initialLoaded) return@LaunchedEffect
        initialLoaded = true

        currentLiveUrl = activeLink.url
        val online = NetworkConnectivityHelper.isOnline(context)
        val archiveFile = activeLink.archiveFileName?.let { offlineStorage.archiveFileFor(it) }
        val hasArchive = archiveFile != null && archiveFile.exists() && archiveFile.length() > 0L

        if (initialOfflineMode || !online) {
            if (hasArchive && archiveFile != null) {
                viewingOfflineCopy = true
                needsInternetError = false
                wv.settings.allowFileAccess = true
                wv.loadUrl(Uri.fromFile(archiveFile).toString())
            } else {
                viewingOfflineCopy = false
                needsInternetError = true
            }
        } else if (LinkUrlValidator.isSafeWebUrl(activeLink.url)) {
            viewingOfflineCopy = false
            needsInternetError = false
            wv.settings.allowFileAccess = false
            wv.loadUrl(activeLink.url)
        } else {
            needsInternetError = true
        }
    }

    fun openCurrentInBrowser() {
        val candidateUrl = if (LinkUrlValidator.isSafeWebUrl(currentLiveUrl)) {
            currentLiveUrl
        } else {
            activeLink.url
        }
        if (!LinkUrlValidator.isSafeWebUrl(candidateUrl)) {
            showMessage("Only http and https links are allowed.")
            return
        }
        val opened = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(candidateUrl))
            context.startActivity(intent)
        }.isSuccess
        if (!opened) {
            showMessage("No browser app found to open this link.")
        }
    }

    fun reloadPage() {
        val wv = webViewRef ?: return
        val online = NetworkConnectivityHelper.isOnline(context)
        val archiveFile = activeLink.archiveFileName?.let { offlineStorage.archiveFileFor(it) }
        val hasArchive = archiveFile != null && archiveFile.exists() && archiveFile.length() > 0L

        if (online) {
            val urlToLoad = if (LinkUrlValidator.isSafeWebUrl(currentLiveUrl)) currentLiveUrl else activeLink.url
            if (LinkUrlValidator.isSafeWebUrl(urlToLoad)) {
                viewingOfflineCopy = false
                needsInternetError = false
                pageFinished = false
                wv.settings.allowFileAccess = false
                wv.loadUrl(urlToLoad)
            }
        } else if (hasArchive && archiveFile != null) {
            viewingOfflineCopy = true
            needsInternetError = false
            pageFinished = false
            wv.settings.allowFileAccess = true
            wv.loadUrl(Uri.fromFile(archiveFile).toString())
        } else {
            needsInternetError = true
            showMessage("This link needs internet")
        }
    }

    fun saveWebArchiveForOffline() {
        val wv = webViewRef ?: return
        if (!pageFinished || viewingOfflineCopy || isSavingArchive) return
        val fileName = offlineStorage.buildArchiveFileName(activeLink.id)
        val targetFile = offlineStorage.archiveFileFor(fileName)
        if (targetFile == null) {
            showMessage("Could not prepare offline storage.")
            return
        }
        isSavingArchive = true
        wv.saveWebArchive(targetFile.absolutePath, false) { savedPath ->
            scope.launch {
                isSavingArchive = false
                if (!savedPath.isNullOrBlank() && targetFile.exists() && targetFile.length() > 0L) {
                    repository.markLinkedAppArchiveSaved(
                        linkId = activeLink.id,
                        fileName = fileName,
                        savedAt = System.currentTimeMillis()
                    )
                    showMessage("Saved offline copy (.mht)")
                } else {
                    showMessage("Could not save offline copy for this page.")
                }
            }
        }
    }

    fun copyScannableTextFromPage() {
        val wv = webViewRef ?: return
        if (!pageFinished || isCopyingText) return
        isCopyingText = true
        wv.evaluateJavascript(WebScannableTextFormatter.EXTRACT_SCANNABLE_TEXT_JS) { rawResult ->
            scope.launch {
                isCopyingText = false
                val extracted = WebScannableTextFormatter.parseEvaluatedJsResult(rawResult)
                if (extracted == null) {
                    showMessage("No readable scannable text found on this page.")
                    return@launch
                }
                val safeSourceUrl = when {
                    LinkUrlValidator.isSafeWebUrl(extracted.url) -> extracted.url
                    LinkUrlValidator.isSafeWebUrl(currentLiveUrl) -> currentLiveUrl
                    else -> activeLink.url
                }
                val clipTitle = extracted.title.ifBlank {
                    pageTitle.trim().ifBlank { activeLink.title }
                }
                val newClip = ScannableTextClip(
                    title = clipTitle,
                    url = safeSourceUrl,
                    text = extracted.text,
                    capturedAt = System.currentTimeMillis()
                )
                val (updatedClips, added) = WebScannableTextFormatter.appendClip(stagedClips, newClip)
                if (added) {
                    offlineStorage.saveStagedClips(activeLink.id, updatedClips)
                    stagedClips = updatedClips
                }
                runCatching {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(ClipData.newPlainText(clipTitle, extracted.text))
                }
                val wordCount = WebScannableTextFormatter.totalWordCount(updatedClips)
                if (added) {
                    showMessage(
                        "Copied & stored (${updatedClips.size} clip${if (updatedClips.size == 1) "" else "s"} • $wordCount words). Tap Save for Sources."
                    )
                } else {
                    showMessage(
                        "Copied to clipboard (already stored • ${updatedClips.size} clip(s) ready)."
                    )
                }
            }
        }
    }

    fun saveStagedTextToSources(overrideTitle: String? = null) {
        if (stagedClips.isEmpty() || isSavingStagedText) return
        val combinedText = WebScannableTextFormatter.formatCombinedDocument(stagedClips)
        if (combinedText.isBlank()) return
        val resolvedTitle = overrideTitle?.trim()?.ifBlank { null }
            ?: WebScannableTextFormatter.suggestSourceTitle(stagedClips, activeLink.title)
        isSavingStagedText = true
        scope.launch {
            val result = repository.importPastedText(
                title = resolvedTitle,
                rawText = combinedText
            )
            isSavingStagedText = false
            result.onSuccess { saved ->
                offlineStorage.clearStagedClips(activeLink.id)
                stagedClips = emptyList()
                showStagedPreviewDialog = false
                showMessage("Saved \"${saved.title}\" to Sources")
            }.onFailure { err ->
                showMessage(err.message ?: "Could not save text to Sources.")
            }
        }
    }

    fun clearStagedText() {
        offlineStorage.clearStagedClips(activeLink.id)
        stagedClips = emptyList()
        showStagedPreviewDialog = false
        showMessage("Cleared stored text.")
    }

    Scaffold(
        modifier = Modifier.saliganBaseBackground(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = pageTitle.ifBlank { activeLink.title },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (viewingOfflineCopy) activeLink.url else currentLiveUrl.ifBlank { activeLink.url },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("webview_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close web viewer")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val wv = webViewRef
                            if (wv != null && wv.canGoBack()) {
                                wv.goBack()
                            } else {
                                onClose()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("webview_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (canGoBack) "WebView back" else "Back"
                        )
                    }
                    IconButton(
                        onClick = { reloadPage() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("webview_reload_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Reload page"
                        )
                    }
                    IconButton(
                        onClick = { openCurrentInBrowser() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("webview_open_browser_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open in browser"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            )
        },
        bottomBar = {
            if (!needsInternetError || stagedClips.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    tonalElevation = 0.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        if (stagedClips.isNotEmpty()) {
                            val totalWords = remember(stagedClips) {
                                WebScannableTextFormatter.totalWordCount(stagedClips)
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("webview_staged_text_bar")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable {
                                                customSaveTitle = WebScannableTextFormatter.suggestSourceTitle(
                                                    stagedClips,
                                                    activeLink.title
                                                )
                                                showStagedPreviewDialog = true
                                            }
                                            .padding(horizontal = 4.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.TextSnippet,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Stored: ${stagedClips.size} clip${if (stagedClips.size == 1) "" else "s"} • $totalWords words",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Tap to review or Save to Sources",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { clearStagedText() },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("webview_clear_staged_text_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Clear stored text"
                                        )
                                    }

                                    Button(
                                        onClick = { saveStagedTextToSources() },
                                        enabled = !isSavingStagedText,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("webview_save_staged_text_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Save,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isSavingStagedText) "Saving..." else "Save",
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }

                        if (!needsInternetError) {
                            val isDirectVideoUrl = remember(currentLiveUrl) {
                                VideoUrlClassifier.isLikelyDirectVideoFileUrl(currentLiveUrl)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isDirectVideoUrl && onMakeVideoUrlOffline != null && !viewingOfflineCopy) {
                                    Button(
                                        onClick = {
                                            onMakeVideoUrlOffline(
                                                currentLiveUrl,
                                                pageTitle.trim().ifBlank { activeLink.title }
                                            )
                                            showMessage("Saving video offline in Videos...")
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("webview_make_video_offline_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DownloadForOffline,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Make video offline",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = { saveWebArchiveForOffline() },
                                        enabled = pageFinished && !viewingOfflineCopy && !isSavingArchive,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("webview_save_offline_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DownloadForOffline,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when {
                                                isSavingArchive -> "Saving..."
                                                viewingOfflineCopy -> "Saved offline"
                                                else -> "Save for offline"
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = { copyScannableTextFromPage() },
                                    enabled = pageFinished && !isCopyingText,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("webview_copy_text_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isCopyingText) "Copying..." else "Copy text",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (viewingOfflineCopy) {
                val savedDateText = remember(activeLink.archiveSavedAt) {
                    activeLink.archiveSavedAt?.let { formatOfflineBannerDate(it) } ?: "Unknown date"
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("webview_offline_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OfflinePin,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Offline copy • Saved $savedDateText",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            if (progress in 1..99 && !needsInternetError) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("linked_webview_container"),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadsImagesAutomatically = true
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            settings.allowContentAccess = false
                            settings.allowFileAccess = false
                            @Suppress("DEPRECATION")
                            settings.allowFileAccessFromFileURLs = false
                            @Suppress("DEPRECATION")
                            settings.allowUniversalAccessFromFileURLs = false
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                settings.safeBrowsingEnabled = true
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                }

                                override fun onReceivedTitle(view: WebView?, title: String?) {
                                    if (!title.isNullOrBlank()) {
                                        pageTitle = title
                                    }
                                }
                            }

                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val target = request?.url?.toString().orEmpty()
                                    if (LinkUrlValidator.isSafeWebUrl(target)) {
                                        viewingOfflineCopy = false
                                        settings.allowFileAccess = false
                                        return false
                                    }
                                    showMessage("Only http and https links are allowed.")
                                    return true
                                }

                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    pageFinished = false
                                    canGoBack = view?.canGoBack() == true
                                    if (!url.isNullOrBlank() && LinkUrlValidator.isSafeWebUrl(url)) {
                                        currentLiveUrl = url
                                    }
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    pageFinished = true
                                    canGoBack = view?.canGoBack() == true
                                    if (!url.isNullOrBlank() && LinkUrlValidator.isSafeWebUrl(url)) {
                                        currentLiveUrl = url
                                    }
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true && !viewingOfflineCopy) {
                                        val archive = activeLink.archiveFileName?.let { offlineStorage.archiveFileFor(it) }
                                        if (archive != null && archive.exists() && archive.length() > 0L) {
                                            viewingOfflineCopy = true
                                            settings.allowFileAccess = true
                                            view?.loadUrl(Uri.fromFile(archive).toString())
                                        } else {
                                            needsInternetError = true
                                        }
                                    }
                                }
                            }

                            setDownloadListener { downloadUrl, _, _, mimetype, _ ->
                                val isVideoMime = mimetype?.startsWith("video/", ignoreCase = true) == true
                                if (onMakeVideoUrlOffline != null &&
                                    LinkUrlValidator.isSafeWebUrl(downloadUrl) &&
                                    (isVideoMime || VideoUrlClassifier.isLikelyDirectVideoFileUrl(downloadUrl))
                                ) {
                                    onMakeVideoUrlOffline(
                                        downloadUrl,
                                        pageTitle.trim().ifBlank { activeLink.title }
                                    )
                                    showMessage("Saving video offline in Videos...")
                                } else {
                                    showMessage("Open this link in browser to download this file.")
                                }
                            }

                            webViewRef = this
                        }
                    }
                )

                if (needsInternetError) {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "This link needs internet",
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.testTag("webview_needs_internet_text")
                                )
                                Text(
                                    text = "Connect to the internet and tap Reload, or save this page offline once it finishes loading.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { reloadPage() },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Retry")
                                    }
                                    OutlinedButton(
                                        onClick = { openCurrentInBrowser() },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Open in browser")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStagedPreviewDialog && stagedClips.isNotEmpty()) {
        val previewText = remember(stagedClips) {
            WebScannableTextFormatter.formatCombinedDocument(stagedClips)
        }
        AlertDialog(
            onDismissRequest = { showStagedPreviewDialog = false },
            title = { Text("Stored Scannable Text") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = customSaveTitle,
                        onValueChange = { customSaveTitle = it },
                        label = { Text("Source title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 240.dp)
                    ) {
                        Text(
                            text = previewText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { saveStagedTextToSources(customSaveTitle) },
                    enabled = !isSavingStagedText,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (isSavingStagedText) "Saving..." else "Save to Sources")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = { clearStagedText() },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Clear")
                    }
                    TextButton(
                        onClick = { showStagedPreviewDialog = false },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Close")
                    }
                }
            }
        )
    }
}

private fun formatOfflineBannerDate(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.US)
    return formatter.format(Date(timestampMillis))
}
