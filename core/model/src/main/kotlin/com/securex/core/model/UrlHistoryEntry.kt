package com.securex.core.model

data class UrlHistoryEntry(
    val id: Long,
    val host: String,
    val checkedAtMillis: Long,
    val verdict: Verdict,
    val confidence: Confidence,
    val engineKind: EngineKind,
    val engineVersion: String,
    val policyVersion: String
)
