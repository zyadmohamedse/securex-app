package com.securex.core.data.health

import com.securex.core.domain.health.AppInspectionPolicy
import com.securex.core.domain.health.AppInspector
import com.securex.core.domain.health.HealthCheckProvider
import com.securex.core.model.health.HealthCheckId
import javax.inject.Inject

class AndroidApplicationHealthProvider @Inject constructor(
    private val inspector: AppInspector,
    private val policy: AppInspectionPolicy
) : HealthCheckProvider {
    override val checkIds = setOf(
        HealthCheckId.APP_PERMISSION_GRANTS,
        HealthCheckId.APP_SPECIAL_CAPABILITIES,
        HealthCheckId.APP_INSTALL_SOURCE
    )
    override suspend fun assess() = policy.evaluate(inspector.inspect())
}
