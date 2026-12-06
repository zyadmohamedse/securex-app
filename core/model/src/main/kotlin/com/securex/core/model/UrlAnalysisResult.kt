package com.securex.core.model

/** Complete URL forms live only in memory; storage keeps separate host-only summaries. */
data class UrlAnalysisResult(
    val analyzedUrl: String,
    val verdict: RiskVerdict,
    val analyticalUrl: String = analyzedUrl,
    val host: String = "",
    val reputation: UrlReputation? = null
)
