package com.securex.core.model

/**
 * What a detector reports: its opinion plus evidence. This is NOT the final answer.
 *
 * The domain's risk policy turns a signal into a [RiskVerdict] ("model output is evidence;
 * policy owns the verdict", Phase 0.5 U-05 / M-13).
 */
data class ThreatSignal(
    val verdict: Verdict,
    val confidence: Confidence,
    val evidence: List<Evidence>,
    val engine: EngineInfo,
)
