package com.securex.core.domain.health

import com.securex.core.model.AppInspection
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import javax.inject.Inject

interface AppInspector {
    /** Last completed bounded report in process memory only; explicit reads always run afresh. */
    val latest: kotlinx.coroutines.flow.StateFlow<AppInspection?>

    /** Bounded, main-safe, explicit foreground observation. No persisted inventory. */
    suspend fun inspect(): AppInspection
}

class AppInspectionPolicy @Inject constructor() {
    fun evaluate(report: AppInspection): List<HealthCheck> {
        val grants = report.apps.count { it.grantedClusters.isNotEmpty() }
        val special = report.apps.count {
            it.declaredSpecialAccess.isNotEmpty() || it.reportedEnabledSpecialAccess.isNotEmpty()
        }
        val sources = report.apps.count { it.installSource == InstallSourceStatus.REPORTED }
        return listOf(
            review(HealthCheckId.APP_PERMISSION_GRANTS, grants),
            review(HealthCheckId.APP_SPECIAL_CAPABILITIES, special),
            policyHealthCheck(
                id = HealthCheckId.APP_INSTALL_SOURCE,
                availability = CapabilityAvailability.LIMITED,
                outcome = CheckOutcome.NOT_ASSESSED,
                observation = HealthObservation.OBSERVED_COUNT,
                number = sources.toLong()
            )
        )
    }

    private fun review(id: HealthCheckId, count: Int) = policyHealthCheck(
        id = id,
        availability = CapabilityAvailability.LIMITED,
        // A positive observation supports review. Incomplete visibility never establishes a PASS.
        outcome = if (count > 0) CheckOutcome.WARNING else CheckOutcome.NOT_ASSESSED,
        observation = HealthObservation.OBSERVED_COUNT,
        number = count.toLong()
    )
}
