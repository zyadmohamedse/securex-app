package com.securex.core.domain.health

import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthTimelineEvent
import kotlinx.coroutines.flow.Flow

interface HealthCheckProvider {
    val checkIds: Set<HealthCheckId>

    /** Main-safe. Do not log exceptions, observations or platform identifiers. */
    suspend fun assess(): List<HealthCheck>
}

interface HealthRepository {
    val snapshot: Flow<HealthSnapshot?>
    val timeline: Flow<List<HealthTimelineEvent>>

    /** Commit latest snapshot and bounded coded changes atomically. */
    suspend fun replace(snapshot: HealthSnapshot)
    suspend fun clear()
}

interface HealthClock {
    fun nowMillis(): Long
}
