package com.securex.core.domain.network

enum class TrafficEventKind { UPLOAD, DOWNLOAD, RULE_DROP, ENGINE_DROP }

data class TrafficSessionSnapshot(
    val uploadBytes: Long = 0,
    val downloadBytes: Long = 0,
    val ruleDroppedPackets: Long = 0,
    val engineDroppedPackets: Long = 0
)

/**
 * Accounting at the forwarding engine's packet boundary. The engine owner serializes calls.
 * A generation prevents queued events from restoring cleared data.
 */
class TrafficSessionTotals {
    private var generation = 0L
    var snapshot: TrafficSessionSnapshot = TrafficSessionSnapshot()
        private set

    fun reset(): Long {
        snapshot = TrafficSessionSnapshot()
        return ++generation
    }

    fun record(session: Long, kind: TrafficEventKind, bytes: Int) {
        if (session != generation || generation == 0L || bytes <= 0) return
        snapshot = when (kind) {
            TrafficEventKind.UPLOAD -> snapshot.copy(uploadBytes = snapshot.uploadBytes.add(bytes))

            TrafficEventKind.DOWNLOAD -> snapshot.copy(
                downloadBytes = snapshot.downloadBytes.add(bytes)
            )

            TrafficEventKind.RULE_DROP -> snapshot.copy(
                ruleDroppedPackets = snapshot.ruleDroppedPackets.add(1)
            )

            TrafficEventKind.ENGINE_DROP -> snapshot.copy(
                engineDroppedPackets = snapshot.engineDroppedPackets.add(1)
            )
        }
    }

    private fun Long.add(amount: Int): Long = coerceAtMost(Long.MAX_VALUE - amount) + amount
}
