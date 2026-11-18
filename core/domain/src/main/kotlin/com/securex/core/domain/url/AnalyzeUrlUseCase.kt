package com.securex.core.domain.url

import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.model.UrlAnalysisResult
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class AnalyzeUrlUseCase @Inject constructor(
    private val detector: UrlThreatDetector,
    private val policy: RiskVerdictPolicy,
    private val parser: UrlParser = UrlParser(),
    private val rules: UrlEvidenceRules = UrlEvidenceRules()
) {
    suspend operator fun invoke(rawInput: String): UrlAnalysisOutcome {
        val parsed = when (val outcome = parser.parse(rawInput)) {
            is UrlParseOutcome.Invalid -> return UrlAnalysisOutcome.InvalidInput(outcome.reason)
            is UrlParseOutcome.Valid -> outcome.url
        }
        val signal = try {
            detector.analyze(parsed.analytical)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return UrlAnalysisOutcome.AnalysisFailed
        }
        return UrlAnalysisOutcome.Success(
            UrlAnalysisResult(
                parsed.original,
                policy.toUrlVerdict(signal, rules.evaluate(parsed)),
                parsed.analytical,
                parsed.asciiHost
            )
        )
    }

    companion object {
        const val MAX_URL_LENGTH = UrlParser.MAX_LENGTH
    }
}
