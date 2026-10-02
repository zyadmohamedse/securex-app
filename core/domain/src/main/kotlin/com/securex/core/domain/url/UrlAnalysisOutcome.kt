package com.securex.core.domain.url

import com.securex.core.model.UrlAnalysisResult

/** Everything that can come out of [AnalyzeUrlUseCase]. Failure is explicit, never fake success (U-14). */
sealed interface UrlAnalysisOutcome {
    data class Success(val result: UrlAnalysisResult) : UrlAnalysisOutcome
    data class InvalidInput(val reason: InvalidUrlReason) : UrlAnalysisOutcome
    data object AnalysisFailed : UrlAnalysisOutcome
}

enum class InvalidUrlReason {
    EMPTY,
    TOO_LONG,
    NOT_A_URL,
    UNSUPPORTED_SCHEME,
}
