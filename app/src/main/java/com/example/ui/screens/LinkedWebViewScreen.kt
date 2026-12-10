package com.example.ui.screens

import android.annotation.SuppressLint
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.Color
import com.example.data.NetworkConnectivityHelper
import com.example.data.local.OfflinePageStorage
import com.example.data.repository.SaliganRepository
import com.example.domain.LinkUrlValidator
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
    onClose: () -> Unit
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
    var isSavingPdf by remember { mutableStateOf(false) }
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

    fun savePageAsPdfToSources() {
        val wv = webViewRef ?: return
        if (!pageFinished || isSavingPdf) return
        val now = System.currentTimeMillis()
        val fileName = offlineStorage.buildPdfFileName(activeLink.id, now)
        val targetFile = offlineStorage.pdfFileFor(fileName)
        if (targetFile == null) {
            showMessage("Could not prepare PDF storage.")
            return
        }
        isSavingPdf = true
        val result = offlineStorage.writeWebViewAsPdf(wv, targetFile)
        scope.launch {
            isSavingPdf = false
            if (result.success) {
                val safeSourceUrl = if (LinkUrlValidator.isSafeWebUrl(currentLiveUrl)) {
                    currentLiveUrl
                } else {
                    activeLink.url
                }
                val pdfTitle = pageTitle.trim().ifBlank { activeLink.title }
                repository.addSavedPdf(
                    linkedAppId = activeLink.id,
                    title = pdfTitle,
                    sourceUrl = safeSourceUrl,
                    fileName = fileName,
                    pageCount = result.pageCount,
                    savedAt = now
                )
                showMessage("Saved PDF into Sources")
            } else {
                showMessage("Could not create PDF from this page.")
            }
        }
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
            if (!needsInternetError) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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

                        OutlinedButton(
                            onClick = { savePageAsPdfToSources() },
                            enabled = pageFinished && !isSavingPdf,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("webview_save_pdf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSavingPdf) "Saving PDF..." else "Save as PDF",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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
}

private fun formatOfflineBannerDate(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.US)
    return formatter.format(Date(timestampMillis))
}
