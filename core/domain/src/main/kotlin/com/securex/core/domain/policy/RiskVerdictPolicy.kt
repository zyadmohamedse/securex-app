package com.securex.core.domain.policy

import com.securex.core.model.RecommendedAction
import com.securex.core.model.RiskVerdict
import com.securex.core.model.Severity
import com.securex.core.model.ThreatSignal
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

    fun toVerdict(signal: ThreatSignal): RiskVerdict = RiskVerdict(
        verdict = signal.verdict,
        severity = severityFor(signal.verdict),
        confidence = signal.confidence,
        evidence = signal.evidence,
        recommendedActions = actionsFor(signal.verdict),
        engine = signal.engine,
        policyVersion = POLICY_VERSION,
    )

    private fun severityFor(verdict: Verdict): Severity = when (verdict) {
        Verdict.PHISHING -> Severity.HIGH
        Verdict.SUSPICIOUS -> Severity.MEDIUM
        Verdict.UNCERTAIN -> Severity.LOW
        Verdict.NO_SIGNIFICANT_RISK -> Severity.NONE
    }

    private fun actionsFor(verdict: Verdict): List<RecommendedAction> = when (verdict) {
        Verdict.PHISHING -> listOf(
            RecommendedAction.DO_NOT_OPEN,
            RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL,
        )
        Verdict.SUSPICIOUS, Verdict.UNCERTAIN -> listOf(
            RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL,
            RecommendedAction.PROCEED_WITH_CARE,
        )
        Verdict.NO_SIGNIFICANT_RISK -> listOf(RecommendedAction.NO_ACTION_NEEDED)
    }

    companion object {
        const val POLICY_VERSION = "0.1-dev"
    }
}
