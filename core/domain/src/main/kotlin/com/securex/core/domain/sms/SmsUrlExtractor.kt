package com.securex.core.domain.sms

import javax.inject.Inject

data class ExtractedSmsUrls(val candidates: List<String>, val omittedCount: Int)

class SmsUrlExtractor @Inject constructor() {
    /** Candidates still go through UrlParser; extraction is not validation or a network request. */
    fun extract(message: String): ExtractedSmsUrls {
        val all = pattern.findAll(message).map { match ->
            removeProseWrapper(message, match)
        }
            .filter { it.isNotEmpty() }.distinct().toList()
        return ExtractedSmsUrls(all.take(MAX_LINKS), (all.size - MAX_LINKS).coerceAtLeast(0))
    }

    /** Only remove a surrounding prose bracket, never arbitrary valid URL punctuation. */
    private fun removeProseWrapper(message: String, match: MatchResult): String {
        val candidate = match.value
        val opening = message.getOrNull(match.range.first - 1)
        val closing = when (opening) {
            '(' -> ')'
            '[' -> ']'
            '{' -> '}'
            else -> return candidate
        }
        val end = candidate.lastIndexOf(closing)
        if (end < 0 || !proseSuffix.matches(candidate.substring(end + 1))) return candidate
        val beforeClosing = candidate.substring(0, end)
        // A closing bracket paired inside the URL belongs to its path/query.
        if (beforeClosing.count { it == opening } !=
            beforeClosing.count { it == closing }
        ) {
            return candidate
        }
        return beforeClosing
    }

    private val pattern =
        Regex(
            "(?i)(?<![\\p{L}\\p{N}@.-])(?:https?://[^\\s<>\"']+|(?:www\\.)?[\\p{L}\\p{N}](?:[\\p{L}\\p{N}-]*\\.)+[\\p{L}]{2,63}(?::\\d+)?(?:[/?#][^\\s<>\"']*)?)"
        )
    private val proseSuffix = Regex("[.,;:!?،؛]*")
    companion object {
        const val MAX_LINKS = 5
    }
}
