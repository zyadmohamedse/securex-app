package com.securex.core.model

/** Sensitive text and links are in-memory only. An absent link result is never a pass. */
data class SmsAnalysisResult(
    val message: String,
    val verdict: RiskVerdict,
    val links: List<SmsLinkCheck>,
    val omittedLinkCount: Int,
    val detectorFailed: Boolean
)

data class SmsLinkCheck(
    val url: String,
    val status: SmsLinkStatus,
    val result: UrlAnalysisResult? = null
)
enum class SmsLinkStatus { ASSESSED, INVALID, FAILED }
