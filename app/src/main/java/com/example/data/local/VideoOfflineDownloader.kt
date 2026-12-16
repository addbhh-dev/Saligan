package com.example.data.local

import com.example.domain.LinkUrlValidator
import com.example.domain.VideoUrlClassifier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.Locale

data class DownloadedVideoResult(
    val fileName: String,
    val fileSizeBytes: Long
)

class VideoOfflineDownloader(
    private val offlineStorage: OfflinePageStorage
) {
    suspend fun downloadVideo(
        videoId: String,
        sourceUrl: String,
        onProgress: (Float?) -> Unit = {}
    ): Result<DownloadedVideoResult> = withContext(Dispatchers.IO) {
        val trimmedUrl = sourceUrl.trim()
        if (!LinkUrlValidator.isSafeWebUrl(trimmedUrl)) {
            return@withContext Result.failure(IllegalArgumentException("Only http and https video links can be saved offline."))
        }
        if (VideoUrlClassifier.isYouTubeUrl(trimmedUrl)) {
            return@withContext Result.failure(IllegalArgumentException("YouTube links open externally and cannot be downloaded here."))
        }
        if (isPlaylistUrl(trimmedUrl)) {
            return@withContext Result.failure(IllegalArgumentException("Streaming playlists (.m3u8/.mpd) cannot be saved as a single offline video."))
        }

        var connection: HttpURLConnection? = null
        var tempFile: File? = null

        try {
            val opened = openWithRedirects(trimmedUrl)
            connection = opened.first
            val finalUrl = opened.second

            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                return@withContext Result.failure(
                    IOException("Download failed (HTTP $responseCode). Check the video link and try again.")
                )
            }

            val rawContentType = connection.contentType.orEmpty()
                .substringBefore(';')
                .trim()
                .lowercase(Locale.US)

            if (rawContentType == "text/html" || rawContentType == "application/xhtml+xml") {
                return@withContext Result.failure(
                    IllegalArgumentException("This link points to a web page, not a downloadable video file.")
                )
            }
            if (rawContentType == "application/vnd.apple.mpegurl" ||
                rawContentType == "application/x-mpegurl" ||
                rawContentType == "application/dash+xml" ||
                isPlaylistUrl(finalUrl)
            ) {
                return@withContext Result.failure(
                    IllegalArgumentException("Adaptive streaming playlists (.m3u8/.mpd) cannot be saved as a single offline video.")
                )
            }

            val ext = inferExtension(rawContentType, finalUrl)
            val fileName = offlineStorage.buildVideoFileName(videoId, ext)
            val targetFile = offlineStorage.videoFileFor(fileName)
                ?: return@withContext Result.failure(IOException("Could not prepare offline video storage."))
            val tmp = offlineStorage.videoFileFor("$fileName.tmp")
                ?: return@withContext Result.failure(IOException("Could not prepare temporary download file."))
            tempFile = tmp
            if (tmp.exists()) tmp.delete()

            val totalBytes = connection.contentLengthLong.takeIf { it > 0L } ?: -1L
            onProgress(if (totalBytes > 0L) 0f else null)

            var downloaded = 0L
            var lastReportedPct = -1
            var lastReportMs = 0L

            connection.inputStream.use { input ->
                FileOutputStream(tmp).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0L) {
                            val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            val now = System.currentTimeMillis()
                            if (pct != lastReportedPct && (now - lastReportMs >= 80L || pct == 100)) {
                                lastReportedPct = pct
                                lastReportMs = now
                                onProgress(pct / 100f)
                            }
                        }
                    }
                    output.fd.sync()
                }
            }

            if (downloaded <= 0L || !tmp.exists() || tmp.length() <= 0L) {
                tmp.delete()
                return@withContext Result.failure(IOException("Downloaded video file was empty."))
            }

            if (targetFile.exists()) {
                targetFile.delete()
            }
            if (!tmp.renameTo(targetFile)) {
                tmp.copyTo(targetFile, overwrite = true)
                tmp.delete()
            }

            onProgress(1f)
            Result.success(
                DownloadedVideoResult(
                    fileName = fileName,
                    fileSizeBytes = targetFile.length()
                )
            )
        } catch (ce: CancellationException) {
            tempFile?.delete()
            throw ce
        } catch (e: Exception) {
            tempFile?.delete()
            Result.failure(
                IOException(e.message?.takeIf { it.isNotBlank() } ?: "Unable to download video for offline playback.", e)
            )
        } finally {
            connection?.disconnect()
        }
    }

    private suspend fun openWithRedirects(initialUrl: String): Pair<HttpURLConnection, String> {
        var currentUrl = initialUrl
        var redirects = 0
        while (true) {
            currentCoroutineContext().ensureActive()
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 30_000
                requestMethod = "GET"
                setRequestProperty("Accept", "video/*, audio/*, application/octet-stream, */*;q=0.5")
            }
            val code = conn.responseCode
            if (code in setOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")?.trim().orEmpty()
                conn.disconnect()
                if (location.isEmpty() || redirects >= MAX_REDIRECTS) {
                    throw IOException("Too many redirects while resolving video link.")
                }
                val resolved = runCatching { URI(currentUrl).resolve(location).toString() }.getOrNull()
                    ?: throw IOException("Invalid redirect target for video link.")
                if (!LinkUrlValidator.isSafeWebUrl(resolved)) {
                    throw IOException("Redirect target is not a safe http/https link.")
                }
                currentUrl = resolved
                redirects++
                continue
            }
            return conn to currentUrl
        }
    }

    private fun isPlaylistUrl(url: String): Boolean {
        val path = runCatching { URI(url).path.orEmpty().lowercase(Locale.US) }.getOrDefault("")
        return path.endsWith(".m3u8") || path.endsWith(".mpd")
    }

    private fun inferExtension(contentType: String, url: String): String {
        val fromMime = when (contentType) {
            "video/mp4", "audio/mp4" -> "mp4"
            "video/webm", "audio/webm" -> "webm"
            "video/quicktime" -> "mov"
            "video/x-matroska" -> "mkv"
            "video/3gpp" -> "3gp"
            "video/x-msvideo" -> "avi"
            "audio/mpeg" -> "mp3"
            else -> null
        }
        if (fromMime != null) return fromMime
        val urlExt = runCatching {
            URI(url).path.orEmpty()
                .substringAfterLast('/', "")
                .substringAfterLast('.', "")
                .lowercase(Locale.US)
        }.getOrDefault("")
        return if (urlExt in ALLOWED_EXTENSIONS) urlExt else "mp4"
    }

    companion object {
        private const val MAX_REDIRECTS = 5
        private val ALLOWED_EXTENSIONS = setOf("mp4", "m4v", "webm", "mov", "mkv", "3gp", "avi", "mp3", "m4a")
    }
}
