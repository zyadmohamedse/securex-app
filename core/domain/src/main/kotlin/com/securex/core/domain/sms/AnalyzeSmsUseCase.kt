package com.securex.core.domain.sms

import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.domain.url.UrlAnalysisOutcome
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import com.securex.core.model.SmsAnalysisResult
import com.securex.core.model.SmsLinkCheck
import com.securex.core.model.SmsLinkStatus
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

enum class InvalidSmsReason { EMPTY, TOO_LONG, INVALID_TEXT }
enum class SmsAnalysisStage { TEXT, LINKS }

sealed interface SmsAnalysisOutcome {
    data class Success(val result: SmsAnalysisResult) : SmsAnalysisOutcome
    data class InvalidInput(val reason: InvalidSmsReason) : SmsAnalysisOutcome
}

class AnalyzeSmsUseCase @Inject constructor(
    private val detector: SmsThreatDetector,
    private val analyzeUrl: AnalyzeUrlUseCase,
    private val policy: RiskVerdictPolicy,
    private val normalizer: SmsTextNormalizer,
    private val rules: SmsEvidenceRules,
    private val extractor: SmsUrlExtractor
) {
    suspend operator fun invoke(
        rawInput: String,
        onProgress: (SmsAnalysisStage) -> Unit = {}
    ): SmsAnalysisOutcome {
        if (rawInput.length >
            SmsTextNormalizer.MAX_LENGTH
        ) {
            return SmsAnalysisOutcome.InvalidInput(InvalidSmsReason.TOO_LONG)
        }
        if (rawInput.isBlank()) return SmsAnalysisOutcome.InvalidInput(InvalidSmsReason.EMPTY)
        if (rawInput.any {
                it.isISOControl() && it !in "\n\r\t"
            }
        ) {
            return SmsAnalysisOutcome.InvalidInput(InvalidSmsReason.INVALID_TEXT)
        }
        onProgress(SmsAnalysisStage.TEXT)
        val message = normalizer.normalize(rawInput)
        var detectorFailed = false
        val signal = try {
            detector.analyze(message)
        } catch (
            e: CancellationException
        ) {
            throw e
        } catch (_: Exception) {
            detectorFailed = true
            ThreatSignal(
                Verdict.UNCERTAIN,
                Confidence.LOW,
                emptyList(),
                EngineInfo(EngineKind.UNAVAILABLE, "unavailable")
            )
        }
        // Extract from the original text: rule normalization must never modify a link.
        onProgress(SmsAnalysisStage.LINKS)
        val extracted = extractor.extract(rawInput)
        val links = extracted.candidates.map { url ->
            when (val outcome = analyzeUrl(url)) {
                is UrlAnalysisOutcome.Success -> SmsLinkCheck(
                    url,
                    SmsLinkStatus.ASSESSED,
                    outcome.result
                )

                is UrlAnalysisOutcome.InvalidInput -> SmsLinkCheck(url, SmsLinkStatus.INVALID)

                UrlAnalysisOutcome.AnalysisFailed -> SmsLinkCheck(url, SmsLinkStatus.FAILED)
            }
        }
        val evidence = rules.evaluate(message).toMutableList()
        if (links.any {
                it.result?.verdict?.verdict in setOf(Verdict.SUSPICIOUS, Verdict.PHISHING)
            }
        ) {
            evidence += Evidence(EvidenceType.SMS_SUSPICIOUS_LINK, EvidenceSource.RULE)
        }
        val incomplete =
            extracted.omittedCount > 0 ||
                links.any {
                    it.status != SmsLinkStatus.ASSESSED ||
                        it.result?.verdict?.verdict == Verdict.UNCERTAIN
                }
        return SmsAnalysisOutcome.Success(
            SmsAnalysisResult(
                rawInput.trim(),
                policy.toSmsVerdict(signal, evidence, incomplete),
                links,
                extracted.omittedCount,
                detectorFailed
            )
        )
    }
}
