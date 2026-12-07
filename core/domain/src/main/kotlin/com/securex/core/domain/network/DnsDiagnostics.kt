package com.securex.core.domain.network

data class ResolverNetworkFacts(
    val connectionObserved: Boolean = false,
    val captivePortal: Boolean? = null,
    val validated: Boolean? = null,
    val privateDns: Boolean? = null,
    val canTest: Boolean = false
)

enum class ResolverOutcome {
    ANSWERS,
    NO_ANSWERS,
    NAME_NOT_FOUND,
    TIMEOUT,
    NETWORK_CHANGED,
    UNAVAILABLE,
    BUSY
}

data class ResolverObservation(
    val outcome: ResolverOutcome,
    val answerCount: Int = 0,
    val elapsedMillis: Long? = null
)

interface DnsDiagnostics {
    suspend fun readFacts(): ResolverNetworkFacts
    suspend fun test(): ResolverObservation
}
