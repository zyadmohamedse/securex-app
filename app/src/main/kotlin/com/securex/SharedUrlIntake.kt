package com.securex

import android.content.Intent
import com.securex.core.domain.url.UrlParseOutcome
import com.securex.core.domain.url.UrlParser
import com.securex.feature.urlscanner.SharedUrlInput

/** Exported boundary: accept one bounded web link, never streams, HTML or arbitrary extras. */
internal object SharedUrlIntake {
    fun read(intent: Intent): SharedUrlInput? {
        if (intent.action != Intent.ACTION_SEND) return null
        val text = try {
            if (intent.type ==
                "text/plain"
            ) {
                intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
            } else {
                null
            }
        } catch (_: RuntimeException) {
            null
        }
        val bounded = text?.takeIf { it.length <= UrlParser.MAX_LENGTH }?.toString()
        val parsed = bounded?.let { UrlParser().parse(it) } as? UrlParseOutcome.Valid
        return SharedUrlInput(System.nanoTime(), parsed?.url?.original)
    }
}
