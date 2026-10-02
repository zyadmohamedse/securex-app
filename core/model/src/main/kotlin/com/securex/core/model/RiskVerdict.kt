package com.securex.core.model

/** The final, user-facing result of an on-demand analysis (Phase 0.5 §0.5.7). */
data class RiskVerdict(
    val verdict: Verdict,
    val severity: Severity,
    val confidence: Confidence,
    val evidence: List<Evidence>,
    val recommendedActions: List<RecommendedAction>,
    val engine: EngineInfo,
    val policyVersion: String,
) {
    /** True while a development stub, not a real detector, produced this result. */
    val isDevelopmentResult: Boolean
        get() = engine.kind == EngineKind.DEVELOPMENT_STUB
}
