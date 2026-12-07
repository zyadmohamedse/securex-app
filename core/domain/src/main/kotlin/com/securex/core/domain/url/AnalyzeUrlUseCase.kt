package com.securex.core.domain.url

import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.UrlLookupQuota
import com.securex.core.model.UrlReputation
import com.securex.core.model.UrlReputationStatus
import java.time.Instant
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/** Observations for the active check. The reported subject is a canonical host only. */
enum class UrlAnalysisStage { DESTINATION, LOCAL_ANALYSIS, REPUTATION }

data class UrlAnalysisProgress(val stage: UrlAnalysisStage, val host: String? = null)

class AnalyzeUrlUseCase @Inject constructor(
    private val detector: UrlThreatDetector,
    private val policy: RiskVerdictPolicy,
    private val parser: UrlParser = UrlParser(),
    private val rules: UrlEvidenceRules = UrlEvidenceRules(),
    private val reputation: UrlReputationLookup = UrlReputationLookup.Disabled
) {
    val onlineConfigured: Boolean get() = reputation.configured

    suspend fun onlineQuota(): UrlLookupQuota? = try {
        reputation.quota()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    suspend operator fun invoke(
        rawInput: String,
        online: Boolean = false,
        cachedQuota: UrlLookupQuota? = null,
        onProgress: (UrlAnalysisProgress) -> Unit = {}
    ): UrlAnalysisOutcome {
        onProgress(UrlAnalysisProgress(UrlAnalysisStage.DESTINATION))
        val parsed = when (val outcome = parser.parse(rawInput)) {
            is UrlParseOutcome.Invalid -> return UrlAnalysisOutcome.InvalidInput(outcome.reason)
            is UrlParseOutcome.Valid -> outcome.url
        }
        onProgress(UrlAnalysisProgress(UrlAnalysisStage.LOCAL_ANALYSIS, parsed.asciiHost))
        val signal = try {
            detector.analyze(parsed.analytical)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return UrlAnalysisOutcome.AnalysisFailed
        }
        val onlineResult = when {
            !online -> null

            parsed.hasUserInfo -> UrlReputation(UrlReputationStatus.UNAVAILABLE)

            cachedQuota?.remaining == 0 &&
                Instant.now().epochSecond < cachedQuota.resetEpochSeconds ->
                UrlReputation(UrlReputationStatus.LIMIT_REACHED, cachedQuota)

            else -> {
                if (reputation.configured) {
                    onProgress(UrlAnalysisProgress(UrlAnalysisStage.REPUTATION, parsed.asciiHost))
                }
                try {
                    reputation.lookup(parsed.analytical.substringBefore('#'))
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    UrlReputation(status = UrlReputationStatus.UNAVAILABLE)
                }
            }
        }
        return UrlAnalysisOutcome.Success(
            UrlAnalysisResult(
                parsed.original,
                policy.toUrlVerdict(
                    signal,
                    rules.evaluate(parsed),
                    onlineResult?.status
                ),
                parsed.analytical,
                parsed.asciiHost,
                onlineResult
            )
        )
    }

    companion object {
        const val MAX_URL_LENGTH = UrlParser.MAX_LENGTH
    }
}
