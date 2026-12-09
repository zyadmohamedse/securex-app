package com.securex.core.domain.network

import java.time.Instant
import java.time.ZoneId

enum class TrafficPeriod {
    FIVE_MINUTES,
    HOUR,
    TODAY;

    fun windows(endMillis: Long, zone: ZoneId): List<TrafficWindow> {
        val start = when (this) {
            FIVE_MINUTES -> endMillis - 300_000

            HOUR -> endMillis - 3_600_000

            TODAY -> Instant.ofEpochMilli(endMillis).atZone(zone).toLocalDate()
                .atStartOfDay(zone).toInstant().toEpochMilli()
        }
        val duration = endMillis - start
        val count = minOf(duration, if (this == FIVE_MINUTES) 5L else 6L).toInt()
        return List(count) { index ->
            TrafficWindow(start + duration * index / count, start + duration * (index + 1) / count)
        }
    }
}

data class TrafficWindow(val startMillis: Long, val endMillis: Long)
data class TrafficInterval(val window: TrafficWindow, val bytes: TrafficBytes?)

data class TrafficBytes(val received: Long, val sent: Long) {
    operator fun plus(other: TrafficBytes) = TrafficBytes(
        received + other.received,
        sent + other.sent
    )
}

data class TrafficSample(
    val bytes: TrafficBytes,
    val elapsedMillis: Long,
    val interfaceToken: Long? = null
) {
    fun rateSince(previous: TrafficSample): TrafficRate? {
        val duration = elapsedMillis - previous.elapsedMillis
        val received = bytes.received - previous.bytes.received
        val sent = bytes.sent - previous.bytes.sent
        if (interfaceToken != previous.interfaceToken || duration <= 0 || received < 0 ||
            sent < 0
        ) {
            return null
        }
        return TrafficRate(
            downloadMbps = received * .008 / duration,
            uploadMbps = sent * .008 / duration,
            elapsedMillis = elapsedMillis,
            defaultInterfaceOnly = interfaceToken != null,
            sampledBytes = TrafficBytes(received, sent)
        )
    }
}

data class TrafficRate(
    val downloadMbps: Double,
    val uploadMbps: Double,
    val elapsedMillis: Long = 0,
    val defaultInterfaceOnly: Boolean = false,
    val sampledBytes: TrafficBytes? = null
)

data class AppTrafficTotal(
    val packages: Set<String>,
    val bytes: TrafficBytes,
    val intervals: List<TrafficInterval> = emptyList()
)

sealed interface TrafficUsage {
    data object NeedsAccess : TrafficUsage
    data object Unavailable : TrafficUsage
    data class Available(
        val apps: List<AppTrafficTotal>,
        val mobileIncluded: Boolean,
        val intervals: List<TrafficInterval> = emptyList()
    ) : TrafficUsage
}

interface TrafficReadings {
    fun sample(): TrafficSample?
    suspend fun usage(packages: Set<String>, period: TrafficPeriod): TrafficUsage
}
