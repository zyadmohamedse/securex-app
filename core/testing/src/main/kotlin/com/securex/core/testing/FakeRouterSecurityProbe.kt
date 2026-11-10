package com.securex.core.testing

import com.securex.core.domain.health.RouterSecurityProbe
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceCheck
import com.securex.core.domain.health.RouterServiceResult
import kotlinx.coroutines.delay

class FakeRouterSecurityProbe : RouterSecurityProbe {
    override fun authorizeCurrentNetwork() = Unit
    override fun revokeAuthorization() = Unit
    var calls = 0
    var delayMillis = 0L
    var failure: Exception? = null
    var results = RouterService.entries.map {
        RouterServiceCheck(it, RouterServiceResult.NOT_REACHABLE)
    }
    override suspend fun assess(
        onChecking: (RouterService) -> Unit,
        onResult: (RouterServiceCheck) -> Unit
    ): List<RouterServiceCheck> {
        calls++
        for (result in results) {
            onChecking(result.service)
            delay(delayMillis)
            failure?.let { throw it }
            onResult(result)
        }
        return results
    }
}
