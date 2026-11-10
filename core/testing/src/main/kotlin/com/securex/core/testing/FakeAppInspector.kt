package com.securex.core.testing

import com.securex.core.domain.health.AppInspector
import com.securex.core.model.AppInspection
import kotlinx.coroutines.delay

class FakeAppInspector : AppInspector {
    private val session = kotlinx.coroutines.flow.MutableStateFlow<AppInspection?>(null)
    override val latest: kotlinx.coroutines.flow.StateFlow<AppInspection?> = session

    var report = AppInspection(emptyList(), false)
    var failure: Exception? = null
    var delayMillis = 0L
    var calls = 0
    override suspend fun inspect(): AppInspection {
        calls++
        delay(delayMillis)
        failure?.let { throw it }
        session.value = report
        return report
    }
}
