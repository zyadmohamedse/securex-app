package com.securex.core.security

import com.securex.core.domain.url.UrlParseOutcome
import com.securex.core.domain.url.UrlParser

/** Allowlist, not a blacklist: only the canonical host can cross the storage boundary. */
object UrlRedactor {
    fun hostOnly(input: String): String? =
        (UrlParser().parse(input) as? UrlParseOutcome.Valid)?.url?.asciiHost
}
