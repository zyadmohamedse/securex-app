package com.securex.core.domain.network

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

enum class FirewallStatus { OFF, STARTING, ACTIVE, UPDATING, STOPPING, FAILED }

enum class FirewallMode { ALLOW_SELECTED, BLOCK_SELECTED }

data class FirewallApp(
    val packageName: String,
    val label: String,
    val searchLabels: List<String> = emptyList()
)

data class FirewallState(
    val status: FirewallStatus = FirewallStatus.OFF,
    val selectedPackages: Set<String> = emptySet(),
    val discardedPackets: Long = 0,
    val startedAtMillis: Long? = null,
    val configurationError: Boolean = false,
    val mode: FirewallMode = FirewallMode.ALLOW_SELECTED
)

/** Operational selection and aggregate session counters only; never a traffic inventory. */
interface InternetFirewall {
    val state: StateFlow<FirewallState>
    suspend fun visibleApps(): List<FirewallApp>
    suspend fun restore() = Unit
    fun watchBlocked(packageName: String): Flow<BlockedHistory> = flowOf(BlockedHistory.Unavailable)
    suspend fun saveRules(selectedPackages: Set<String>, mode: FirewallMode)
    fun start(selectedPackages: Set<String>, mode: FirewallMode = FirewallMode.ALLOW_SELECTED)
    fun stop()
}

/** First page 20, subsequent pages 10; usable independently of Compose. */
fun expandedAppLimit(current: Int, total: Int): Int =
    (current.coerceAtLeast(20).toLong() + 10).coerceAtMost(total.toLong()).toInt()
