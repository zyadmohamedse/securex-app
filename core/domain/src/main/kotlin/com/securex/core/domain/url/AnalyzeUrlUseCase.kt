package com.securex.core.domain.url

import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.model.UrlAnalysisResult
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * USE CASE: "analyze this URL". The single entry point the UI uses for URL analysis.
 *
 * Steps: validate the input → ask the detector → apply the risk policy.
 * Phase 3 adds normalization and rule-based evidence here, without changing the UI.
 */
class AnalyzeUrlUseCase @Inject constructor(
    private val detector: UrlThreatDetector,
    private val policy: RiskVerdictPolicy,
) {
    suspend operator fun invoke(rawInput: String): UrlAnalysisOutcome {
        val url = rawInput.trim()
        validate(url)?.let { reason -> return UrlAnalysisOutcome.InvalidInput(reason) }

        val signal = try {
            detector.analyze(url)
        } catch (e: CancellationException) {
            throw e // The screen was closed; let coroutine cancellation propagate.
        } catch (e: Exception) {
            return UrlAnalysisOutcome.AnalysisFailed
        }

        return UrlAnalysisOutcome.Success(
            UrlAnalysisResult(analyzedUrl = url, verdict = policy.toVerdict(signal)),
        )
    }

    /** Minimal structural checks. Full parsing and normalization arrive in Phase 3 (U-06). */
    private fun validate(url: String): InvalidUrlReason? {
        if (url.isEmpty()) return InvalidUrlReason.EMPTY
        if (url.length > MAX_URL_LENGTH) return InvalidUrlReason.TOO_LONG
        if (url.any { it.isWhitespace() }) return InvalidUrlReason.NOT_A_URL

        val schemeEnd = url.indexOf("://")
        if (schemeEnd >= 0) {
            val scheme = url.substring(0, schemeEnd).lowercase()
            if (scheme !in SUPPORTED_SCHEMES) return InvalidUrlReason.UNSUPPORTED_SCHEME
        } else {
            // Things like "javascript:alert(1)" or "mailto:x" are not web links.
            val beforePath = url.substringBefore('/')
            if (beforePath.contains(':') && !beforePath.contains('.')) {
                return InvalidUrlReason.UNSUPPORTED_SCHEME
            }
        }

        val host = extractHost(url)
        return if (host.isEmpty() || !host.contains('.')) InvalidUrlReason.NOT_A_URL else null
    }

    private fun extractHost(url: String): String {
        val afterScheme = url.substringAfter("://", url)
        val authority = afterScheme.takeWhile { it != '/' && it != '?' && it != '#' }
        return authority.substringAfterLast('@').substringBefore(':')
    }

    companion object {
        const val MAX_URL_LENGTH = 2048
        private val SUPPORTED_SCHEMES = setOf("http", "https")
    }
}
