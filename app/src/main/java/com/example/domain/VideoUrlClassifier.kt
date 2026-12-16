package com.example.domain

import com.example.domain.model.VideoSourceKind
import java.net.URI
import java.util.Locale

sealed interface VideoUrlResult {
    data class Valid(
        val normalizedUrl: String,
        val kind: VideoSourceKind,
        val suggestedTitle: String
    ) : VideoUrlResult

    data class Invalid(val message: String) : VideoUrlResult
}

object VideoUrlClassifier {

    private val youtubeHosts = setOf(
        "youtube.com",
        "www.youtube.com",
        "m.youtube.com",
        "music.youtube.com",
        "youtu.be",
        "www.youtu.be",
        "youtube-nocookie.com",
        "www.youtube-nocookie.com"
    )

    fun isYouTubeUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.US) ?: return false
        if (scheme != "http" && scheme != "https") return false
        val host = uri.host?.lowercase(Locale.US)?.trimEnd('.') ?: return false
        return host in youtubeHosts || host.endsWith(".youtube.com")
    }

    fun isLocalSourceUri(rawUri: String?): Boolean {
        if (rawUri.isNullOrBlank()) return false
        val lower = rawUri.trim().lowercase(Locale.US)
        return lower.startsWith("content://") ||
            lower.startsWith("file://") ||
            lower.startsWith("/")
    }

    private val directVideoExtensions = setOf(
        "mp4", "m4v", "webm", "mov", "mkv", "3gp", "avi", "m4a", "mp3"
    )

    fun isLikelyDirectVideoFileUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank() || isYouTubeUrl(rawUrl)) return false
        val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.US) ?: return false
        if (scheme != "http" && scheme != "https") return false
        val fileName = uri.path.orEmpty().substringAfterLast('/')
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.US)
        return ext.isNotEmpty() && ext in directVideoExtensions
    }

    fun classifyWebVideoUrl(rawUrl: String): VideoUrlResult {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            return VideoUrlResult.Invalid("Enter a direct video URL or YouTube link.")
        }
        val candidate = if (!trimmed.contains("://") && !trimmed.contains(":")) {
            "https://$trimmed"
        } else {
            trimmed
        }

        when (val validated = LinkUrlValidator.validate(candidate)) {
            is UrlValidationResult.Invalid -> return VideoUrlResult.Invalid(validated.message)
            is UrlValidationResult.Valid -> {
                val normalized = validated.normalizedUrl
                val kind = if (isYouTubeUrl(normalized)) {
                    VideoSourceKind.YOUTUBE
                } else {
                    VideoSourceKind.DIRECT_URL
                }
                val title = inferTitleFromUrl(normalized, kind)
                return VideoUrlResult.Valid(
                    normalizedUrl = normalized,
                    kind = kind,
                    suggestedTitle = title
                )
            }
        }
    }

    fun extractYouTubeVideoId(rawUrl: String): String? {
        if (!isYouTubeUrl(rawUrl)) return null
        val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return null
        val host = uri.host?.lowercase(Locale.US).orEmpty()
        val path = uri.path.orEmpty().trim('/')

        if (host == "youtu.be" || host == "www.youtu.be") {
            return path.substringBefore('/').takeIf { it.isNotBlank() }
        }

        val queryPairs = uri.rawQuery.orEmpty()
            .split('&')
            .mapNotNull { part ->
                val idx = part.indexOf('=')
                if (idx <= 0) null else part.substring(0, idx) to part.substring(idx + 1)
            }
        queryPairs.firstOrNull { it.first == "v" }?.second?.takeIf { it.isNotBlank() }?.let { return it }

        val segments = path.split('/').filter { it.isNotBlank() }
        if (segments.size >= 2 && segments[0] in setOf("shorts", "live", "embed", "v")) {
            return segments[1].takeIf { it.isNotBlank() }
        }
        return null
    }

    fun resolveYouTubeInAppUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null
        val candidate = if (!trimmed.contains("://") && !trimmed.contains(":")) {
            "https://$trimmed"
        } else {
            trimmed
        }
        val validated = LinkUrlValidator.validate(candidate) as? UrlValidationResult.Valid ?: return null
        val normalized = validated.normalizedUrl
        if (!isYouTubeUrl(normalized)) return null
        val upgraded = if (normalized.startsWith("http://", ignoreCase = true)) {
            "https://" + normalized.substring("http://".length)
        } else {
            normalized
        }
        val videoId = extractYouTubeVideoId(upgraded)
        val uri = runCatching { URI(upgraded) }.getOrNull()
        val host = uri?.host?.lowercase(Locale.US).orEmpty()
        val path = uri?.path.orEmpty().lowercase(Locale.US)
        return when {
            videoId != null && (host == "youtu.be" || host == "www.youtu.be" || path.startsWith("/embed/")) -> {
                val querySuffix = uri?.rawQuery?.takeIf { it.isNotBlank() }?.let { "&$it" }.orEmpty()
                "https://m.youtube.com/watch?v=$videoId$querySuffix"
            }
            else -> upgraded
        }
    }

    fun inferTitleFromUrl(url: String, kind: VideoSourceKind): String {
        if (kind == VideoSourceKind.YOUTUBE) {
            val vid = extractYouTubeVideoId(url)
            return if (vid != null) "YouTube Lecture ($vid)" else "YouTube Study Video"
        }
        val uri = runCatching { URI(url) }.getOrNull()
        val lastSegment = uri?.path?.substringAfterLast('/')?.trim().orEmpty()
        val cleanName = lastSegment.substringBeforeLast('.').replace('-', ' ').replace('_', ' ').trim()
        if (cleanName.isNotBlank()) {
            return cleanName.replaceFirstChar { it.uppercase() }
        }
        return uri?.host?.removePrefix("www.")?.takeIf { it.isNotBlank() } ?: "Study Video"
    }
}
