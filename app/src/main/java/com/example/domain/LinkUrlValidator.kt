package com.example.domain

import java.net.URI
import java.util.Locale

sealed class UrlValidationResult {
    data class Valid(val normalizedUrl: String) : UrlValidationResult()
    data class Invalid(val message: String) : UrlValidationResult()
}

object LinkUrlValidator {

    fun validate(rawUrl: String): UrlValidationResult {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            return UrlValidationResult.Invalid("Enter a link URL starting with http:// or https://")
        }
        if (trimmed.any { it.isWhitespace() }) {
            return UrlValidationResult.Invalid("URL cannot contain spaces.")
        }

        val uri = runCatching { URI(trimmed) }.getOrNull()
            ?: return UrlValidationResult.Invalid("Enter a valid http:// or https:// URL.")

        val scheme = uri.scheme?.lowercase(Locale.US)
        if (scheme != "http" && scheme != "https") {
            return UrlValidationResult.Invalid("Only http:// and https:// links are allowed.")
        }

        val host = uri.host
        if (host.isNullOrBlank()) {
            return UrlValidationResult.Invalid("URL must include a valid website host.")
        }

        return UrlValidationResult.Valid(trimmed)
    }

    fun isSafeWebUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        return validate(rawUrl) is UrlValidationResult.Valid
    }
}
