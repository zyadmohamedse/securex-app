package com.securex.core.domain.url

import java.net.IDN
import java.net.URI
import java.util.Locale
import javax.inject.Inject

data class ParsedUrl(
    val original: String,
    val analytical: String,
    val asciiHost: String,
    val unicodeHost: String,
    val scheme: String,
    val port: Int,
    val hasUserInfo: Boolean,
    val isIpAddress: Boolean
)

sealed interface UrlParseOutcome {
    data class Valid(val url: ParsedUrl) : UrlParseOutcome
    data class Invalid(val reason: InvalidUrlReason) : UrlParseOutcome
}

/** Structural parsing only. No DNS lookup, redirect resolution or URL opening. */
class UrlParser @Inject constructor() {
    fun parse(input: String): UrlParseOutcome {
        if (input.length > MAX_LENGTH) return invalid(InvalidUrlReason.TOO_LONG)
        val original = input.trim()
        if (original.isEmpty()) return invalid(InvalidUrlReason.EMPTY)
        if (original.any {
                it.isWhitespace() || it.isISOControl() || it == '\\' ||
                    Character.getType(it) == Character.FORMAT.toInt()
            }
        ) {
            return invalid(InvalidUrlReason.NOT_A_URL)
        }
        val schemeLikePrefix = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").find(original)?.value
        val explicitScheme = schemeLikePrefix?.takeIf { original.startsWith("$it//") }
        if (schemeLikePrefix != null && explicitScheme == null && !schemeLikePrefix.contains('.')) {
            return invalid(InvalidUrlReason.UNSUPPORTED_SCHEME)
        }
        return try {
            val uri = URI(if (explicitScheme == null) "https://$original" else original)
            val scheme = uri.scheme.lowercase(Locale.ROOT)
            if (scheme !in
                setOf("https", "http")
            ) {
                return invalid(InvalidUrlReason.UNSUPPORTED_SCHEME)
            }
            val authority = uri.rawAuthority ?: return invalid(InvalidUrlReason.NOT_A_URL)
            if (authority.count { it == '@' } > 1) return invalid(InvalidUrlReason.NOT_A_URL)
            val userInfo = authority.contains('@')
            val hostPort = authority.substringAfterLast('@')
            val host: String
            val portText: String?
            val ipv6 = hostPort.startsWith('[')
            if (ipv6) {
                val end = hostPort.indexOf(']')
                if (end < 0 || uri.host == null) return invalid(InvalidUrlReason.NOT_A_URL)
                host = hostPort.substring(0, end + 1).lowercase(Locale.ROOT)
                val tail = hostPort.substring(end + 1)
                if (tail.isNotEmpty() &&
                    !tail.startsWith(':')
                ) {
                    return invalid(InvalidUrlReason.NOT_A_URL)
                }
                portText = tail.takeIf { it.isNotEmpty() }?.drop(1)
            } else {
                if (hostPort.count { it == ':' } > 1) return invalid(InvalidUrlReason.NOT_A_URL)
                host = hostPort.substringBefore(':').removeSuffix(".")
                portText = if (hostPort.contains(':')) hostPort.substringAfter(':') else null
            }
            val port = if (portText == null) {
                -1
            } else {
                if (portText.isEmpty() ||
                    portText.any { it !in '0'..'9' }
                ) {
                    return invalid(InvalidUrlReason.NOT_A_URL)
                }
                portText.toIntOrNull()?.takeIf { it in 1..65535 }
                    ?: return invalid(InvalidUrlReason.NOT_A_URL)
            }
            val ascii = if (ipv6) {
                host
            } else {
                IDN.toASCII(
                    host,
                    IDN.USE_STD3_ASCII_RULES
                ).lowercase(Locale.ROOT)
            }
            if (ascii.isEmpty() || ascii.length > 253) return invalid(InvalidUrlReason.NOT_A_URL)
            val numericHost = ascii.all { it in '0'..'9' || it == '.' }
            val ipv4 = numericHost && ascii.split('.').let { parts ->
                parts.size == 4 &&
                    parts.all { it.isNotEmpty() && it.length <= 3 && it.toIntOrNull() in 0..255 }
            }
            if (!ipv6 &&
                (!ascii.contains('.') || (numericHost && !ipv4))
            ) {
                return invalid(InvalidUrlReason.NOT_A_URL)
            }
            if (!ipv6 &&
                ascii.split('.').any { it.isEmpty() || it.length > 63 }
            ) {
                return invalid(InvalidUrlReason.NOT_A_URL)
            }
            val normalizedAuthority =
                (if (userInfo) authority.substringBeforeLast('@') + "@" else "") + ascii +
                    (if (port >= 0) ":$port" else "")
            // Preserve raw path/query/fragment and encodings: changing them can change meaning.
            val analytical = "$scheme://$normalizedAuthority" + (uri.rawPath ?: "") +
                (uri.rawQuery?.let { "?$it" } ?: "") + (uri.rawFragment?.let { "#$it" } ?: "")
            UrlParseOutcome.Valid(
                ParsedUrl(
                    original,
                    analytical,
                    ascii,
                    if (ipv6) ascii else IDN.toUnicode(ascii),
                    scheme,
                    port,
                    userInfo,
                    ipv4 || ipv6
                )
            )
        } catch (_: IllegalArgumentException) {
            invalid(InvalidUrlReason.NOT_A_URL)
        } catch (_: java.net.URISyntaxException) {
            invalid(InvalidUrlReason.NOT_A_URL)
        }
    }

    private fun invalid(reason: InvalidUrlReason) = UrlParseOutcome.Invalid(reason)

    companion object {
        const val MAX_LENGTH = 2048
    }
}
