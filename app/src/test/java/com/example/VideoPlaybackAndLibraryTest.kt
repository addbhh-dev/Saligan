package com.example

import android.Manifest
import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.OfflinePageStorage
import com.example.data.local.VideoLibraryStore
import com.example.data.local.VideoOfflineDownloader
import com.example.domain.VideoUrlClassifier
import com.example.domain.VideoUrlResult
import com.example.domain.model.BleptComponent
import com.example.domain.model.StudyVideoItem
import com.example.domain.model.VideoSourceKind
import com.example.domain.model.formatVideoFileSize
import com.example.domain.model.formatVideoTimestamp
import com.example.media.VideoPlaybackManager
import com.example.media.VideoPlaybackService
import com.example.ui.viewmodel.VideosUiState
import com.example.ui.viewmodel.VideosViewModel
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File
import java.net.InetSocketAddress

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VideoPlaybackAndLibraryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private suspend fun awaitVideosState(
        vm: VideosViewModel,
        predicate: (VideosUiState) -> Boolean
    ): VideosUiState = withTimeout(5_000) {
        while (!predicate(vm.uiState.value)) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            delay(15)
        }
        vm.uiState.value
    }

    @Test
    fun `video url classifier distinguishes youtube from direct urls and rejects invalid links`() {
        val watch = VideoUrlClassifier.classifyWebVideoUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        assertTrue(watch is VideoUrlResult.Valid)
        assertEquals(VideoSourceKind.YOUTUBE, (watch as VideoUrlResult.Valid).kind)
        assertEquals("dQw4w9WgXcQ", VideoUrlClassifier.extractYouTubeVideoId(watch.normalizedUrl))

        val shortLink = VideoUrlClassifier.classifyWebVideoUrl("youtu.be/abc123XYZ")
        assertTrue(shortLink is VideoUrlResult.Valid)
        assertEquals(VideoSourceKind.YOUTUBE, (shortLink as VideoUrlResult.Valid).kind)
        assertEquals("abc123XYZ", VideoUrlClassifier.extractYouTubeVideoId(shortLink.normalizedUrl))

        val shorts = VideoUrlClassifier.classifyWebVideoUrl("https://m.youtube.com/shorts/short99")
        assertTrue(shorts is VideoUrlResult.Valid)
        assertEquals(VideoSourceKind.YOUTUBE, (shorts as VideoUrlResult.Valid).kind)
        assertEquals("short99", VideoUrlClassifier.extractYouTubeVideoId(shorts.normalizedUrl))

        val direct = VideoUrlClassifier.classifyWebVideoUrl("https://cdn.saligan.edu.ph/lectures/prof_ed_01.mp4")
        assertTrue(direct is VideoUrlResult.Valid)
        assertEquals(VideoSourceKind.DIRECT_URL, (direct as VideoUrlResult.Valid).kind)
        assertEquals("Prof ed 01", direct.suggestedTitle)

        assertTrue(VideoUrlClassifier.classifyWebVideoUrl("") is VideoUrlResult.Invalid)
        assertTrue(VideoUrlClassifier.classifyWebVideoUrl("javascript:alert(1)") is VideoUrlResult.Invalid)
        assertTrue(VideoUrlClassifier.classifyWebVideoUrl("file:///sdcard/movie.mp4") is VideoUrlResult.Invalid)

        assertEquals(
            "https://m.youtube.com/watch?v=abc123XYZ",
            VideoUrlClassifier.resolveYouTubeInAppUrl("youtu.be/abc123XYZ")
        )
        assertEquals(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            VideoUrlClassifier.resolveYouTubeInAppUrl("http://www.youtube.com/watch?v=dQw4w9WgXcQ")
        )
        assertEquals(
            "https://m.youtube.com/watch?v=embed99",
            VideoUrlClassifier.resolveYouTubeInAppUrl("https://www.youtube-nocookie.com/embed/embed99")
        )
        assertNull(VideoUrlClassifier.resolveYouTubeInAppUrl("https://cdn.saligan.edu.ph/lectures/prof_ed_01.mp4"))
    }

    @Test
    fun `video library store persists items, playback progress, and resume rules`() {
        val storeFile = File(tempFolder.root, "videos_test.json")
        val store = VideoLibraryStore(storeFile)

        val directItem = StudyVideoItem(
            id = "v1",
            title = "Child Development Lecture",
            sourceUri = "https://cdn.example.com/dev.mp4",
            kind = VideoSourceKind.DIRECT_URL,
            component = BleptComponent.PROFESSIONAL_EDUCATION
        )
        val youtubeItem = StudyVideoItem(
            id = "v2",
            title = "GenEd Grammar Drills",
            sourceUri = "https://youtu.be/xyz987",
            kind = VideoSourceKind.YOUTUBE,
            component = BleptComponent.GENERAL_EDUCATION
        )
        store.addOrUpdateVideo(directItem)
        store.addOrUpdateVideo(youtubeItem)
        store.toggleBookmark("v1")
        store.updatePlaybackProgress("v1", positionMs = 45_000L, durationMs = 120_000L)

        val reloaded = VideoLibraryStore(storeFile)
        val loadedDirect = reloaded.getVideoById("v1")
        assertNotNull(loadedDirect)
        assertTrue(loadedDirect!!.isBookmarked)
        assertFalse(loadedDirect.isWatched)
        assertEquals(45_000L, loadedDirect.lastPositionMs)
        assertEquals(45_000L, VideoLibraryStore.computeResumePositionMs(loadedDirect))

        // Near completion resets resume to 0 and marks watched
        reloaded.updatePlaybackProgress("v1", positionMs = 119_000L, durationMs = 120_000L)
        val finishedDirect = reloaded.getVideoById("v1")!!
        assertTrue(finishedDirect.isWatched)
        assertEquals(0L, VideoLibraryStore.computeResumePositionMs(finishedDirect))

        // YouTube items never return a background resume position
        val ytModified = youtubeItem.copy(lastPositionMs = 30_000L, durationMs = 100_000L)
        assertEquals(0L, VideoLibraryStore.computeResumePositionMs(ytModified))
    }

    @Test
    fun `playback manager blocks youtube from in-app background playback and opens external intent`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = VideoLibraryStore(File(tempFolder.root, "videos_mgr.json"))
        val manager = VideoPlaybackManager(app, store)

        val youtubeVideo = StudyVideoItem(
            id = "yt_1",
            title = "Social Studies Review",
            sourceUri = "https://www.youtube.com/watch?v=testVideo01",
            kind = VideoSourceKind.YOUTUBE,
            component = BleptComponent.SOCIAL_STUDIES
        )
        store.addOrUpdateVideo(youtubeVideo)

        // Attempting playInApp must reject YouTube without setting activeVideo or connecting service
        manager.playInApp(youtubeVideo, expandPlayer = true)
        assertNull(manager.playbackState.value.activeVideo)
        assertNotNull(manager.playbackState.value.playbackError)
        assertNull(Shadows.shadowOf(app).nextStartedService)

        // Opening YouTube externally launches ACTION_VIEW and does not start VideoPlaybackService
        val launchResult = manager.openYouTubeExternally(app, youtubeVideo)
        assertTrue(launchResult.isSuccess)
        val startedActivity = Shadows.shadowOf(app).nextStartedActivity
        assertNotNull(startedActivity)
        assertEquals(Intent.ACTION_VIEW, startedActivity.action)
        assertEquals("https://www.youtube.com/watch?v=testVideo01", startedActivity.dataString)
        assertNull(Shadows.shadowOf(app).nextStartedService)
    }

    @Test
    fun `playback manager handles missing local video gracefully without crashing`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = VideoLibraryStore(File(tempFolder.root, "videos_err.json"))
        val manager = VideoPlaybackManager(app, store)

        val missingLocal = StudyVideoItem(
            id = "loc_missing",
            title = "Deleted Recording",
            sourceUri = "file://${File(tempFolder.root, "does_not_exist.mp4").absolutePath}",
            kind = VideoSourceKind.LOCAL_FILE
        )

        manager.playInApp(missingLocal, expandPlayer = true)
        val state = manager.playbackState.value
        assertFalse(state.isPlaying)
        assertNotNull(state.playbackError)
        assertTrue(state.playbackError!!.contains("Cannot access", ignoreCase = true))
    }

    @Test
    fun `videos view model filters, edits, deletes, and saves local and web videos`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = VideoLibraryStore(File(tempFolder.root, "videos_vm.json"))
        val manager = VideoPlaybackManager(app, store)
        val viewModel = VideosViewModel(store, manager)

        val collectorJob = launch(Dispatchers.Main.immediate) {
            viewModel.uiState.collect { }
        }

        val addedLocal = viewModel.addLocalVideo(
            uriString = "content://media/external/video/media/42",
            displayTitle = "GenEd_Science_Review.mp4",
            component = BleptComponent.GENERAL_EDUCATION
        )
        assertEquals("GenEd Science Review", addedLocal.title)
        assertEquals(VideoSourceKind.LOCAL_FILE, addedLocal.kind)

        val err = viewModel.saveVideoDialog(
            rawUrl = "https://youtu.be/abc999",
            customTitle = "Foundations of Education",
            component = BleptComponent.PROFESSIONAL_EDUCATION,
            notes = "Focus on Piaget & Vygotsky"
        )
        assertNull(err)

        val allState = awaitVideosState(viewModel) { it.allVideosCount == 2 }
        assertEquals(2, allState.videos.size)

        viewModel.onSelectKindFilter(VideoSourceKind.YOUTUBE)
        val ytOnly = awaitVideosState(viewModel) {
            it.videos.size == 1 && it.selectedKindFilter == VideoSourceKind.YOUTUBE
        }
        assertEquals("Foundations of Education", ytOnly.videos.single().title)

        viewModel.onSelectKindFilter(null)
        viewModel.onSearchQueryChange("Piaget")
        val searched = awaitVideosState(viewModel) {
            it.videos.size == 1 && it.searchQuery == "Piaget"
        }
        val ytItem = searched.videos.single()
        assertEquals("Foundations of Education", ytItem.title)

        // Delete item through confirmation flow
        viewModel.requestDeleteVideo(ytItem)
        viewModel.confirmDeleteVideo()
        viewModel.onSearchQueryChange("")
        val afterDelete = awaitVideosState(viewModel) { it.allVideosCount == 1 }
        assertEquals(addedLocal.id, afterDelete.videos.single().id)

        collectorJob.cancel()
    }

    @Test
    fun `manifest configures media playback foreground service and permissions`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val pm = app.packageManager
        val packageInfo = pm.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS or PackageManager.GET_SERVICES)

        val requestedPermissions = packageInfo.requestedPermissions?.toSet().orEmpty()
        assertTrue(Manifest.permission.FOREGROUND_SERVICE in requestedPermissions)
        assertTrue(Manifest.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK in requestedPermissions)
        assertTrue(Manifest.permission.POST_NOTIFICATIONS in requestedPermissions)

        val serviceInfo = pm.getServiceInfo(
            ComponentName(app, VideoPlaybackService::class.java),
            PackageManager.GET_META_DATA
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            assertTrue(
                (serviceInfo.foregroundServiceType and ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK) != 0
            )
        }
    }

    @Test
    fun `formatVideoTimestamp formats mm_ss and h_mm_ss cleanly`() {
        assertEquals("00:00", formatVideoTimestamp(0L))
        assertEquals("02:05", formatVideoTimestamp(125_000L))
        assertEquals("1:01:05", formatVideoTimestamp(3_665_000L))
        assertEquals("512 B", formatVideoFileSize(512L))
        assertEquals("4 KB", formatVideoFileSize(4096L))
        assertEquals("2.0 MB", formatVideoFileSize(2L * 1024L * 1024L))
    }

    @Test
    fun `offline downloader downloads direct video links, updates playback uri, and supports removal`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val offlineStorage = OfflinePageStorage(app)
        val store = VideoLibraryStore(File(tempFolder.root, "videos_offline.json"))
        val manager = VideoPlaybackManager(app, store, offlineStorage)
        val downloader = VideoOfflineDownloader(offlineStorage)
        val viewModel = VideosViewModel(store, manager, offlineStorage, downloader)

        val collectorJob = launch(Dispatchers.Main.immediate) {
            viewModel.uiState.collect { }
        }

        val payload = ByteArray(8192) { (it % 251).toByte() }
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/lecture.mp4") { exchange ->
            exchange.responseHeaders.add("Content-Type", "video/mp4")
            exchange.sendResponseHeaders(200, payload.size.toLong())
            exchange.responseBody.use { it.write(payload) }
        }
        server.createContext("/webpage") { exchange ->
            val html = "<html><body>Not a video</body></html>".toByteArray()
            exchange.responseHeaders.add("Content-Type", "text/html; charset=utf-8")
            exchange.sendResponseHeaders(200, html.size.toLong())
            exchange.responseBody.use { it.write(html) }
        }
        server.start()

        try {
            val port = server.address.port
            val videoUrl = "http://127.0.0.1:$port/lecture.mp4"
            val htmlUrl = "http://127.0.0.1:$port/webpage"

            assertTrue(VideoUrlClassifier.isLikelyDirectVideoFileUrl(videoUrl))
            assertFalse(VideoUrlClassifier.isLikelyDirectVideoFileUrl(htmlUrl))
            assertFalse(VideoUrlClassifier.isLikelyDirectVideoFileUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))

            val addErr = viewModel.saveVideoDialog(
                rawUrl = videoUrl,
                customTitle = "BLEPT Offline Lecture",
                component = BleptComponent.PROFESSIONAL_EDUCATION,
                notes = ""
            )
            assertNull(addErr)

            val savedState = awaitVideosState(viewModel) { it.allVideosCount == 1 }
            val videoItem = savedState.videos.single()

            // Before download, playback resolves to remote URL
            val beforeUri = manager.resolveVideoPlaybackUri(videoItem)
            assertNotNull(beforeUri)
            assertFalse(beforeUri!!.second)
            assertEquals(videoUrl, beforeUri.first.toString())

            // Trigger real offline download
            viewModel.makeVideoOffline(videoItem.id)
            val downloadedState = awaitVideosState(viewModel) {
                it.offlineSavedCount == 1 && !it.isDownloading(videoItem.id)
            }
            val offlineVideo = downloadedState.videos.single()
            assertTrue(offlineVideo.hasOfflineCopy)
            assertEquals(payload.size.toLong(), offlineVideo.offlineFileSizeBytes)

            val storedFile = offlineStorage.videoFileFor(offlineVideo.offlineFileName)
            assertNotNull(storedFile)
            assertTrue(storedFile!!.exists())
            assertEquals(payload.size.toLong(), storedFile.length())

            // Playback now resolves to the local offline file URI
            val afterUri = manager.resolveVideoPlaybackUri(offlineVideo)
            assertNotNull(afterUri)
            assertTrue(afterUri!!.second)
            assertEquals("file", afterUri.first.scheme)

            // Store persistence preserves offline fields across reload
            val reloadedStore = VideoLibraryStore(File(tempFolder.root, "videos_offline.json"))
            val reloadedItem = reloadedStore.getVideoById(videoItem.id)!!
            assertTrue(reloadedItem.hasOfflineCopy)
            assertEquals(offlineVideo.offlineFileName, reloadedItem.offlineFileName)
            assertEquals(payload.size.toLong(), reloadedItem.offlineFileSizeBytes)

            // Remove offline copy deletes local file and clears flags
            viewModel.removeOfflineCopy(videoItem.id)
            val removedState = awaitVideosState(viewModel) { it.offlineSavedCount == 0 }
            assertFalse(removedState.videos.single().hasOfflineCopy)
            assertFalse(storedFile.exists())

            // Rejects HTML webpages with clear error
            val htmlErr = viewModel.saveVideoDialog(
                rawUrl = htmlUrl,
                customTitle = "HTML Page",
                component = BleptComponent.GENERAL_EDUCATION,
                notes = ""
            )
            assertNull(htmlErr)
            val htmlItem = awaitVideosState(viewModel) { it.allVideosCount == 2 }
                .videos.first { it.sourceUri == htmlUrl }
            viewModel.makeVideoOffline(htmlItem.id)
            val rejectedState = awaitVideosState(viewModel) {
                !it.isDownloading(htmlItem.id) && it.statusMessage?.contains("web page", ignoreCase = true) == true
            }
            assertEquals(0, rejectedState.offlineSavedCount)
        } finally {
            server.stop(0)
            collectorJob.cancel()
            manager.disconnect()
        }
    }
}
