package com.securex.core.domain.policy

import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import com.securex.core.model.RecommendedAction
import com.securex.core.model.RiskVerdict
import com.securex.core.model.Severity
import com.securex.core.model.ThreatSignal
import com.securex.core.model.UrlReputationStatus
import com.securex.core.model.Verdict
import javax.inject.Inject

/**
 * Turns a detector's [ThreatSignal] into the user-facing [RiskVerdict].
 *
 * Keeping this step in the domain means the model never decides alone what the user sees
 * (Phase 0.5, U-05 / M-13). Later versions will combine model output with rule-based evidence
 * and calibrated thresholds; every change bumps [POLICY_VERSION].
 */
class RiskVerdictPolicy @Inject constructor() {

    fun toUrlVerdict(
        signal: ThreatSignal,
        rules: List<Evidence>,
        reputationStatus: UrlReputationStatus? = null
    ): RiskVerdict {
        val reputationMatch = reputationStatus == UrlReputationStatus.MATCH
        val incomplete = reputationStatus == UrlReputationStatus.LIMIT_REACHED ||
            reputationStatus == UrlReputationStatus.UNAVAILABLE
        val modelAvailable = signal.engine.kind == EngineKind.ON_DEVICE_MODEL
        val reviewIndicators =
            setOf(
                EvidenceType.MIXED_SCRIPT_HOST,
                EvidenceType.USER_INFO_TRICK,
                EvidenceType.BRAND_OUTSIDE_OFFICIAL_DOMAIN
            )
        val review = rules.any { it.type in reviewIndicators }
        val verdict = when {
            reputationMatch || (modelAvailable && signal.verdict == Verdict.PHISHING) -> {
                Verdict.PHISHING
            }

            review || (modelAvailable && signal.verdict == Verdict.SUSPICIOUS) -> Verdict.SUSPICIOUS

            !incomplete && modelAvailable && signal.verdict == Verdict.NO_SIGNIFICANT_RISK &&
                rules.isEmpty() -> {
                Verdict.NO_SIGNIFICANT_RISK
            }

            else -> Verdict.UNCERTAIN
        }
        val confidence = if (modelAvailable &&
            verdict == signal.verdict
        ) {
            signal.confidence
        } else {
            Confidence.LOW
        }
        val evidence = rules + (if (modelAvailable) signal.evidence else emptyList()) +
            if (reputationMatch) {
                listOf(
                    Evidence(EvidenceType.URL_REPUTATION_MATCH, EvidenceSource.EXTERNAL_REPUTATION)
                )
            } else {
                emptyList()
            }
        return toVerdict(
            ThreatSignal(
                verdict,
                confidence,
                evidence.distinct(),
                if (modelAvailable) {
                    signal.engine
                } else {
                    EngineInfo(
                        EngineKind.LOCAL_RULES,
                        "url-rules-1"
                    )
                }
            )
        ).let { if (reputationStatus != null) it.copy(policyVersion = "1.3") else it }
    }

    fun toVerdict(signal: ThreatSignal): RiskVerdict = RiskVerdict(
        verdict = signal.verdict,
        severity = severityFor(signal.verdict),
        confidence = signal.confidence,
        evidence = signal.evidence,
        recommendedActions = actionsFor(signal.verdict),
        engine = signal.engine,
        policyVersion = POLICY_VERSION
    )

    fun toSmsVerdict(
        signal: ThreatSignal,
        rules: List<Evidence>,
        incompleteLinks: Boolean
    ): RiskVerdict {
        val available = signal.engine.kind == EngineKind.ON_DEVICE_MODEL
        val review = rules.any {
            it.type in setOf(
                EvidenceType.SMS_OTP_REQUEST,
                EvidenceType.SMS_CREDENTIAL_REQUEST,
                EvidenceType.SMS_PAYMENT_PRESSURE,
                EvidenceType.SMS_SUSPICIOUS_LINK,
                EvidenceType.SMS_REMOTE_ACCESS,
                EvidenceType.SMS_MONEY_REDIRECTION
            )
        }
        val verdict = when {
            available && signal.verdict == Verdict.PHISHING -> Verdict.PHISHING

            review || (available && signal.verdict == Verdict.SUSPICIOUS) -> Verdict.SUSPICIOUS

            available && signal.verdict == Verdict.NO_SIGNIFICANT_RISK && rules.isEmpty() &&
                !incompleteLinks -> Verdict.NO_SIGNIFICANT_RISK

            else -> Verdict.UNCERTAIN
        }
        return toVerdict(
            ThreatSignal(
                verdict,
                if (available && verdict == signal.verdict) signal.confidence else Confidence.LOW,
                (rules + if (available) signal.evidence else emptyList()).distinct(),
                if (available) signal.engine else EngineInfo(EngineKind.LOCAL_RULES, "sms-rules-2")
            )
        ).copy(policyVersion = "sms-2")
    }

    private fun severityFor(verdict: Verdict): Severity = when (verdict) {
        Verdict.PHISHING -> Severity.HIGH
        Verdict.SUSPICIOUS -> Severity.MEDIUM
        Verdict.UNCERTAIN -> Severity.LOW
        Verdict.NO_SIGNIFICANT_RISK -> Severity.NONE
    }

    private fun actionsFor(verdict: Verdict): List<RecommendedAction> = when (verdict) {
        Verdict.PHISHING -> listOf(
            RecommendedAction.DO_NOT_OPEN,
            RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL
        )

        Verdict.SUSPICIOUS, Verdict.UNCERTAIN -> listOf(
            RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL,
            RecommendedAction.PROCEED_WITH_CARE
        )

        Verdict.NO_SIGNIFICANT_RISK -> listOf(RecommendedAction.NO_ACTION_NEEDED)
    }

    companion object {
        const val POLICY_VERSION = "1.1"
    }
}
