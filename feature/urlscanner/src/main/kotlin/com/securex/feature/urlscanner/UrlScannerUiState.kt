package com.securex.feature.urlscanner

import com.securex.core.domain.url.UrlAnalysisProgress
import com.securex.core.domain.url.UrlAnalysisStage
import com.securex.core.model.EvidenceType
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.UrlLookupQuota
import com.securex.core.model.UrlReputationStatus
/**
 * Everything the URL screen can show. The screen draws exactly one of these at a time,
 * so impossible combinations (e.g. "loading" and "error" together) cannot happen.
 */
sealed interface UrlScannerUiState {
    data object Idle : UrlScannerUiState
    data object Shared : UrlScannerUiState
    data class Loading(
        val progress: UrlAnalysisProgress = UrlAnalysisProgress(UrlAnalysisStage.DESTINATION),
        val saving: Boolean = false
    ) : UrlScannerUiState
    data class Decoded(val host: String, val analyticalUrl: String = "") : UrlScannerUiState
    data class Success(val result: UrlAnalysisResult, val historyFailed: Boolean = false) :
        UrlScannerUiState
    data class Error(val reason: UrlScannerError) : UrlScannerUiState
}

/** Typed errors instead of message strings, so the UI can show them in Arabic or English. */
enum class UrlScannerError {
    EMPTY_INPUT,
    NOT_A_URL,
    UNSUPPORTED_SCHEME,
    TOO_LONG,
    ANALYSIS_FAILED,
    NON_URL_QR,
    INVALID_SHARE
}

/** Explain coverage separately from risk. Only offer a repeat if a lookup can run. */
internal enum class LookupNotice(val text: Int, val retry: Boolean = false) {
    LOCAL_ONLY(R.string.lookup_local_only),
    WITHHELD(R.string.lookup_withheld),
    EXHAUSTED(R.string.urlscanner_online_limit),
    AVAILABLE_AGAIN(R.string.lookup_available_again, retry = true),
    TEMPORARY(R.string.urlscanner_online_unavailable, retry = true)
}

internal val UrlAnalysisResult.lookupWithheld: Boolean
    get() = verdict.evidence.any { it.type == EvidenceType.USER_INFO_TRICK }

internal fun UrlAnalysisResult.lookupNotice(
    configured: Boolean,
    quota: UrlLookupQuota?
): LookupNotice? {
    val status = reputation?.status
    val incomplete = status == UrlReputationStatus.UNAVAILABLE ||
        status == UrlReputationStatus.LIMIT_REACHED
    return when {
        !incomplete -> null

        !configured -> LookupNotice.LOCAL_ONLY

        lookupWithheld -> LookupNotice.WITHHELD

        status == UrlReputationStatus.LIMIT_REACHED -> {
            val original = reputation?.quota
            val refreshed = quota != null && quota.remaining > 0 && (
                original == null || quota.resetEpochSeconds > original.resetEpochSeconds
                )
            if (refreshed) LookupNotice.AVAILABLE_AGAIN else LookupNotice.EXHAUSTED
        }

        quota?.remaining == 0 -> LookupNotice.EXHAUSTED

        else -> LookupNotice.TEMPORARY
    }
}
