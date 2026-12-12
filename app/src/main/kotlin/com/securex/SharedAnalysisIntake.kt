package com.securex

import android.content.Intent
import com.securex.core.domain.sms.SmsTextNormalizer
import com.securex.core.domain.url.UrlParseOutcome
import com.securex.core.domain.url.UrlParser

enum class SharedAnalysisKind { URL, SMS }
data class SharedAnalysisInput(val id: Long, val kind: SharedAnalysisKind, val text: String?)

/** One exported boundary for plain-text shares. Payloads remain in app memory only. */
internal object SharedAnalysisIntake {
    fun read(intent: Intent, restoringActivity: Boolean = false): SharedAnalysisInput? {
        // Android can redeliver the original task intent after restoring an activity.
        val launchedFromHistory = (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0
        if (restoringActivity || launchedFromHistory || intent.action != Intent.ACTION_SEND) {
            return null
        }
        val text = try {
            if (intent.type == "text/plain" &&
                !intent.hasExtra(Intent.EXTRA_STREAM)
            ) {
                intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
            } else {
                null
            }
        } catch (_: RuntimeException) {
            null
        }
        val bounded = text?.takeIf {
            it.length <= SmsTextNormalizer.MAX_LENGTH
        }?.toString()?.takeIf { it.isNotBlank() }
        val isUrl = bounded?.let { UrlParser().parse(it) } is UrlParseOutcome.Valid
        return SharedAnalysisInput(
            System.nanoTime(),
            if (isUrl) SharedAnalysisKind.URL else SharedAnalysisKind.SMS,
            if (isUrl) SharedUrlIntake.read(intent)?.text else bounded
        )
    }
}
