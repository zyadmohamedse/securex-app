package com.securex.core.testing

import com.securex.core.domain.health.HealthCheckProvider
import com.securex.core.domain.health.HealthClock
import com.securex.core.domain.health.HealthRepository
import com.securex.core.domain.health.healthTimelineChanges
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthTimelineEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

class FakeHealthRepository : HealthRepository {
    val saved = MutableStateFlow<HealthSnapshot?>(null)
    val events = MutableStateFlow<List<HealthTimelineEvent>>(emptyList())
    var readFailure: Exception? = null
    val snapshotReadDelays = ArrayDeque<Long>()
    val snapshotReadFailures = ArrayDeque<Exception?>()
    var writeFailure: Exception? = null
    var writes = 0
    var clears = 0
    override val snapshot = flow {
        delay(snapshotReadDelays.removeFirstOrNull() ?: 0L)
        val failure = if (snapshotReadFailures.isEmpty()) {
            readFailure
        } else {
            snapshotReadFailures.removeFirst()
        }
        failure?.let { throw it }
        emitAll(saved)
    }
    override val timeline = flow {
        readFailure?.let { throw it }
        emitAll(events)
    }
    override suspend fun replace(snapshot: HealthSnapshot) {
        writeFailure?.let { throw it }
        writes++
        events.value =
            (healthTimelineChanges(saved.value, snapshot).reversed() + events.value).take(100)
        saved.value = snapshot
    }
    override suspend fun clear() {
        writeFailure?.let { throw it }
        clears++
        saved.value = null
        events.value = emptyList()
    }
}

class FakeHealthClock(private val now: Long = 1000L) : HealthClock {
    override fun nowMillis() = now
}

class FakeHealthProvider(
    override val checkIds: Set<HealthCheckId>,
    var checks: List<HealthCheck> = emptyList()
) : HealthCheckProvider {
    var failure: Exception? = null
    var delayMillis = 0L
    override suspend fun assess(): List<HealthCheck> {
        delay(delayMillis)
        failure?.let { throw it }
        return checks
    }
}
