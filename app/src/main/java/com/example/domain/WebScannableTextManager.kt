package com.example.domain

import org.json.JSONArray
import org.json.JSONObject

data class ScannableTextClip(
    val title: String,
    val url: String,
    val text: String,
    val capturedAt: Long
)

data class ExtractedWebText(
    val title: String,
    val url: String,
    val text: String
)

object WebScannableTextFormatter {

    val EXTRACT_SCANNABLE_TEXT_JS: String = """
        (function() {
            try {
                var selectors = ['article', 'main', '[role="main"]', '.entry-content', '.post-content', '.article-content', '#content'];
                var root = null;
                for (var i = 0; i < selectors.length; i++) {
                    var candidate = document.querySelector(selectors[i]);
                    if (candidate && ((candidate.innerText || candidate.textContent || '').trim().length >= 80)) {
                        root = candidate;
                        break;
                    }
                }
                if (!root) {
                    root = document.body || document.documentElement;
                }
                var extracted = '';
                if (root) {
                    var clone = root.cloneNode(true);
                    var noisy = clone.querySelectorAll('script, style, noscript, svg, iframe, nav, footer, aside, [aria-hidden="true"]');
                    for (var j = 0; j < noisy.length; j++) {
                        noisy[j].remove();
                    }
                    extracted = (clone.innerText || clone.textContent || '').trim();
                }
                if (extracted.length < 40 && document.body) {
                    extracted = (document.body.innerText || document.body.textContent || '').trim();
                }
                return JSON.stringify({
                    title: (document.title || '').trim(),
                    url: (window.location && window.location.href) ? String(window.location.href) : '',
                    text: extracted
                });
            } catch (e) {
                return JSON.stringify({
                    title: (document.title || '').trim(),
                    url: '',
                    text: (document.body && (document.body.innerText || document.body.textContent)) ? String(document.body.innerText || document.body.textContent).trim() : ''
                });
            }
        })();
    """.trimIndent()

    fun parseEvaluatedJsResult(rawJsResult: String?): ExtractedWebText? {
        if (rawJsResult.isNullOrBlank() || rawJsResult == "null") return null
        val jsonPayload = unwrapJsJsonString(rawJsResult) ?: return null
        return runCatching {
            val obj = JSONObject(jsonPayload)
            val cleanText = normalizeScannableText(obj.optString("text", ""))
            if (cleanText.isBlank()) return null
            ExtractedWebText(
                title = obj.optString("title", "").trim(),
                url = obj.optString("url", "").trim(),
                text = cleanText
            )
        }.getOrNull()
    }

    fun normalizeScannableText(raw: String): String {
        if (raw.isBlank()) return ""
        val lines = raw
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .lineSequence()
            .map { line -> line.replace(Regex("[\\t ]+"), " ").trim() }
            .toList()

        val collapsed = ArrayList<String>(lines.size)
        var blankRun = 0
        for (line in lines) {
            if (line.isEmpty()) {
                blankRun++
                if (blankRun <= 1 && collapsed.isNotEmpty()) {
                    collapsed += ""
                }
            } else {
                blankRun = 0
                collapsed += line
            }
        }
        return collapsed.joinToString("\n").trim()
    }

    fun appendClip(
        existing: List<ScannableTextClip>,
        newClip: ScannableTextClip
    ): Pair<List<ScannableTextClip>, Boolean> {
        val cleaned = normalizeScannableText(newClip.text)
        if (cleaned.isEmpty()) return existing to false
        val normalizedClip = newClip.copy(
            title = newClip.title.trim(),
            url = newClip.url.trim(),
            text = cleaned
        )
        val duplicate = existing.any {
            it.url == normalizedClip.url && it.text == normalizedClip.text
        }
        if (duplicate) return existing to false
        return (existing + normalizedClip) to true
    }

    fun formatCombinedDocument(clips: List<ScannableTextClip>): String {
        if (clips.isEmpty()) return ""
        return clips.joinToString(separator = "\n\n---\n\n") { clip ->
            buildString {
                val heading = clip.title.ifBlank { "Captured Web Notes" }
                append(heading)
                if (clip.url.isNotBlank()) {
                    append("\nSource: ").append(clip.url)
                }
                append("\n\n").append(clip.text)
            }
        }
    }

    fun suggestSourceTitle(
        clips: List<ScannableTextClip>,
        fallbackLinkTitle: String
    ): String {
        val base = fallbackLinkTitle.trim().ifBlank { "Web Notes" }
        if (clips.isEmpty()) return base
        if (clips.size == 1) {
            return clips.first().title.trim().ifBlank { base }.take(64)
        }
        return "$base (${clips.size} pages)"
    }

    fun totalWordCount(clips: List<ScannableTextClip>): Int =
        clips.sumOf { clip ->
            val trimmed = clip.text.trim()
            if (trimmed.isEmpty()) 0 else trimmed.split(Regex("\\s+")).size
        }

    fun encodeClipsJson(clips: List<ScannableTextClip>): String {
        val arr = JSONArray()
        clips.forEach { clip ->
            arr.put(
                JSONObject().apply {
                    put("title", clip.title)
                    put("url", clip.url)
                    put("text", clip.text)
                    put("capturedAt", clip.capturedAt)
                }
            )
        }
        return arr.toString()
    }

    fun decodeClipsJson(rawJson: String?): List<ScannableTextClip> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val text = normalizeScannableText(obj.optString("text", ""))
                    if (text.isNotEmpty()) {
                        add(
                            ScannableTextClip(
                                title = obj.optString("title", "").trim(),
                                url = obj.optString("url", "").trim(),
                                text = text,
                                capturedAt = obj.optLong("capturedAt", 0L)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun unwrapJsJsonString(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.startsWith("{")) return trimmed
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length >= 2) {
            val wrapped = runCatching {
                JSONArray("[$trimmed]").optString(0, "")
            }.getOrNull()
            if (!wrapped.isNullOrBlank()) return wrapped
        }
        return null
    }
}
