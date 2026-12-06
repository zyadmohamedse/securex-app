package com.securex.core.domain.network

enum class ConnectionProtocol { TCP, UDP }

data class BlockedAttempt(
    val destination: String,
    val port: Int,
    val protocol: ConnectionProtocol,
    val observedAtMillis: Long
)

sealed interface BlockedHistory {
    data object Unavailable : BlockedHistory
    data class Watching(val recent: List<BlockedAttempt>) : BlockedHistory
}
