package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.data.local.SavedPdfEntity
import com.example.domain.importer.PdfFailureReason
import com.example.domain.importer.PdfInspectionResult
import com.example.domain.importer.PdfInspector
import com.example.ui.components.warningAmberContainerColor
import com.example.ui.components.warningAmberOnContainerColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt

private sealed interface PdfViewerLoadState {
    data object Loading : PdfViewerLoadState
    data class Error(
        val reason: PdfFailureReason,
        val detailMessage: String
    ) : PdfViewerLoadState

    data class Ready(
        val inspection: PdfInspectionResult,
        val session: PdfPageRenderSession
    ) : PdfViewerLoadState
}

internal class PdfPageRenderSession private constructor(
    private val pfd: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
    val pageCount: Int
) {
    private val lock = Any()
    @Volatile
    private var closed = false

    private val cache = LruCache<Int, Bitmap>(8)

    fun renderPage(pageIndex: Int, targetWidthPx: Int = 1440): Bitmap? {
        if (closed || pageIndex !in 0 until pageCount) return null
        synchronized(lock) {
            if (closed) return null
            cache.get(pageIndex)?.let { cached ->
                if (!cached.isRecycled) return cached
                cache.remove(pageIndex)
            }
            return runCatching {
                renderer.openPage(pageIndex).use { page ->
                    val safeWidth = targetWidthPx.coerceIn(720, 1800)
                    val targetHeight = ((page.height.toFloat() / page.width.coerceAtLeast(1)) * safeWidth)
                        .roundToInt()
                        .coerceIn(200, 3600)
                    val bitmap = Bitmap.createBitmap(safeWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    cache.put(pageIndex, bitmap)
                    bitmap
                }
            }.getOrNull()
        }
    }

    fun close() {
        synchronized(lock) {
            if (closed) return
            closed = true
            cache.evictAll()
            runCatching { renderer.close() }
            runCatching { pfd.close() }
        }
    }

    companion object {
        fun open(file: File): PdfPageRenderSession {
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            return try {
                val renderer = PdfRenderer(pfd)
                val count = renderer.pageCount
                if (count <= 0) {
                    runCatching { renderer.close() }
                    runCatching { pfd.close() }
                    throw IllegalStateException("PDF has zero pages.")
                }
                PdfPageRenderSession(pfd = pfd, renderer = renderer, pageCount = count)
            } catch (t: Throwable) {
                runCatching { pfd.close() }
                throw t
            }
        }
    }
}

internal fun buildOpenPdfExternalIntent(context: Context, pdfFile: File): Intent {
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        pdfFile
    )
    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    return Intent.createChooser(viewIntent, "Open PDF with").apply {
        if (context !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedPdfViewerDialog(
    pdf: SavedPdfEntity,
    pdfFile: File?,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun launchExternalViewer() {
        if (pdfFile == null || !pdfFile.exists()) {
            showMessage("Saved PDF file could not be found in app storage.")
            return
        }
        val launched = runCatching {
            val intent = buildOpenPdfExternalIntent(context, pdfFile)
            context.startActivity(intent)
        }
        if (launched.isFailure) {
            showMessage("No external PDF reader app found on this device.")
        }
    }

    var loadState by remember(pdf.id, pdfFile?.absolutePath) {
        mutableStateOf<PdfViewerLoadState>(PdfViewerLoadState.Loading)
    }

    LaunchedEffect(pdf.id, pdfFile?.absolutePath) {
        loadState = PdfViewerLoadState.Loading
        val resolved = withContext(Dispatchers.IO) {
            val inspection = PdfInspector.inspectForViewer(
                file = pdfFile,
                context = context,
                verifyWithPdfRenderer = true
            )
            val failure = inspection.failureReason
            if (failure != null) {
                PdfViewerLoadState.Error(
                    reason = failure,
                    detailMessage = failure.userMessage
                )
            } else if (pdfFile == null) {
                PdfViewerLoadState.Error(
                    reason = PdfFailureReason.MISSING,
                    detailMessage = PdfFailureReason.MISSING.userMessage
                )
            } else {
                try {
                    val session = PdfPageRenderSession.open(pdfFile)
                    PdfViewerLoadState.Ready(
                        inspection = inspection.copy(pageCount = session.pageCount),
                        session = session
                    )
                } catch (_: SecurityException) {
                    PdfViewerLoadState.Error(
                        reason = PdfFailureReason.ENCRYPTED,
                        detailMessage = PdfFailureReason.ENCRYPTED.userMessage
                    )
                } catch (_: Throwable) {
                    PdfViewerLoadState.Error(
                        reason = PdfFailureReason.CORRUPT,
                        detailMessage = PdfFailureReason.CORRUPT.userMessage
                    )
                }
            }
        }
        loadState = resolved
    }

    DisposableEffect(loadState) {
        val ready = loadState as? PdfViewerLoadState.Ready
        onDispose {
            ready?.session?.close()
        }
    }

    var zoom by remember(pdf.id, pdfFile?.absolutePath) { mutableFloatStateOf(1f) }
    var panX by remember(pdf.id, pdfFile?.absolutePath) { mutableFloatStateOf(0f) }
    var panY by remember(pdf.id, pdfFile?.absolutePath) { mutableFloatStateOf(0f) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    val listState = rememberLazyListState()

    val readyState = loadState as? PdfViewerLoadState.Ready
    val totalPages = readyState?.session?.pageCount ?: pdf.pageCount.coerceAtLeast(1)
    val currentPage by remember(listState, totalPages) {
        derivedStateOf {
            (listState.firstVisibleItemIndex + 1).coerceIn(1, totalPages.coerceAtLeast(1))
        }
    }

    fun updateZoom(newZoom: Float) {
        val clamped = newZoom.coerceIn(1f, 4f)
        zoom = if (clamped <= 1.01f) 1f else clamped
        if (zoom == 1f) {
            panX = 0f
            panY = 0f
        } else {
            val maxPanX = (viewportSize.width * (zoom - 1f)) / 2f
            val maxPanY = (viewportSize.height * (zoom - 1f)) / 2f
            panX = panX.coerceIn(-maxPanX, maxPanX)
            panY = panY.coerceIn(-maxPanY, maxPanY)
        }
    }

    val canOpenExternally = pdfFile != null && pdfFile.exists()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = pdf.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subtitle = when (val st = loadState) {
                                    is PdfViewerLoadState.Ready ->
                                        "Page $currentPage of ${st.session.pageCount} • ${(zoom * 100).roundToInt()}%"
                                    is PdfViewerLoadState.Error -> st.reason.title
                                    PdfViewerLoadState.Loading -> "Opening PDF..."
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    modifier = Modifier.testTag("pdf_viewer_page_counter")
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("pdf_viewer_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close PDF viewer"
                                )
                            }
                        },
                        actions = {
                            if (canOpenExternally) {
                                IconButton(
                                    onClick = { launchExternalViewer() },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("pdf_viewer_open_external_icon_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = "Open with another app"
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        )
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            },
            bottomBar = {
                if (readyState != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { updateZoom(zoom - 0.5f) },
                                        enabled = zoom > 1f,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("pdf_zoom_out_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ZoomOut,
                                            contentDescription = "Zoom out PDF"
                                        )
                                    }
                                    TextButton(
                                        onClick = { updateZoom(1f) },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("pdf_zoom_reset_button")
                                    ) {
                                        Text("${(zoom * 100).roundToInt()}%")
                                    }
                                    IconButton(
                                        onClick = { updateZoom(zoom + 0.5f) },
                                        enabled = zoom < 4f,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("pdf_zoom_in_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ZoomIn,
                                            contentDescription = "Zoom in PDF"
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = { launchExternalViewer() },
                                    enabled = canOpenExternally,
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("pdf_viewer_open_external_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Open with another app",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                when (val state = loadState) {
                    PdfViewerLoadState.Loading -> CircularProgressIndicator()

                    is PdfViewerLoadState.Error -> {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 520.dp)
                                .padding(24.dp)
                                .testTag("pdf_viewer_error_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (state.reason == PdfFailureReason.ENCRYPTED) {
                                            Icons.Filled.Lock
                                        } else {
                                            Icons.Filled.Warning
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = state.reason.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Text(
                                    text = state.detailMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (canOpenExternally) {
                                    Button(
                                        onClick = { launchExternalViewer() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("pdf_viewer_error_open_external_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Open with another app")
                                    }
                                }
                            }
                        }
                    }

                    is PdfViewerLoadState.Ready -> {
                        val scannedBanner = state.inspection.scannedNotice
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (scannedBanner != null) {
                                Surface(
                                    color = warningAmberContainerColor(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("pdf_viewer_scanned_banner")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Warning,
                                            contentDescription = "Scanned PDF notice",
                                            tint = warningAmberOnContainerColor()
                                        )
                                        Text(
                                            text = scannedBanner,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = warningAmberOnContainerColor()
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clipToBounds()
                                    .onSizeChanged { viewportSize = it }
                                    .pointerInput(pdf.id) {
                                        detectTapGestures(
                                            onDoubleTap = {
                                                if (zoom > 1.05f) {
                                                    updateZoom(1f)
                                                } else {
                                                    updateZoom(2f)
                                                }
                                            }
                                        )
                                    }
                                    .pointerInput(pdf.id) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false)
                                            do {
                                                val event = awaitPointerEvent()
                                                val pressed = event.changes.filter { it.pressed }
                                                if (pressed.size >= 2) {
                                                    val zoomChange = event.calculateZoom()
                                                    val panChange = event.calculatePan()
                                                    val nextZoom = (zoom * zoomChange).coerceIn(1f, 4f)
                                                    zoom = if (nextZoom <= 1.01f) 1f else nextZoom
                                                    if (zoom == 1f) {
                                                        panX = 0f
                                                        panY = 0f
                                                    } else {
                                                        val maxPanX = (viewportSize.width * (zoom - 1f)) / 2f
                                                        val maxPanY = (viewportSize.height * (zoom - 1f)) / 2f
                                                        panX = (panX + panChange.x).coerceIn(-maxPanX, maxPanX)
                                                        panY = (panY + panChange.y).coerceIn(-maxPanY, maxPanY)
                                                    }
                                                    event.changes.forEach { it.consume() }
                                                } else if (pressed.size == 1 && zoom > 1.02f) {
                                                    val change = pressed.first()
                                                    val delta = change.positionChange()
                                                    if (abs(delta.x) > abs(delta.y) * 0.8f) {
                                                        val maxPanX = (viewportSize.width * (zoom - 1f)) / 2f
                                                        panX = (panX + delta.x).coerceIn(-maxPanX, maxPanX)
                                                        change.consume()
                                                    }
                                                }
                                            } while (event.changes.any { it.pressed })
                                        }
                                    },
                                contentAlignment = Alignment.TopCenter
                            ) {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 760.dp)
                                        .graphicsLayer(
                                            scaleX = zoom,
                                            scaleY = zoom,
                                            translationX = panX,
                                            translationY = panY
                                        ),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(
                                        count = state.session.pageCount,
                                        key = { index -> "${pdf.id}_page_$index" }
                                    ) { index ->
                                        PdfRenderedPageCard(
                                            pageNumber = index + 1,
                                            totalPages = state.session.pageCount,
                                            session = state.session,
                                            pageIndex = index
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
private fun PdfRenderedPageCard(
    pageNumber: Int,
    totalPages: Int,
    session: PdfPageRenderSession,
    pageIndex: Int
) {
    val pageBitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = session,
        key2 = pageIndex
    ) {
        value = withContext(Dispatchers.IO) {
            session.renderPage(pageIndex = pageIndex, targetWidthPx = 1440)
        }
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Page $pageNumber of $totalPages",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            val bmp = pageBitmap
            if (bmp != null && !bmp.isRecycled) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "PDF page $pageNumber of $totalPages",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}
