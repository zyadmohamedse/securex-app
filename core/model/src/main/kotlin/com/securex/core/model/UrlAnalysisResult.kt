package com.securex.core.model

/** Result of analyzing one URL. Lives only in memory; it is not persisted in Phase 1. */
data class UrlAnalysisResult(
    val analyzedUrl: String,
    val verdict: RiskVerdict,
)
