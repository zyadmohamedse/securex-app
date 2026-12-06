package com.securex.feature.urlscanner

import com.securex.core.domain.url.UrlAnalysisProgress
import com.securex.core.domain.url.UrlAnalysisStage
import com.securex.core.model.UrlAnalysisResult
/**
 * Everything the URL screen can show. The screen draws exactly one of these at a time,
 * so impossible combinations (e.g. "loading" and "error" together) cannot happen.
 */
sealed interface UrlScannerUiState {
    data object Idle : UrlScannerUiState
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
