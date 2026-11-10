package com.securex.core.ui.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain

enum class NetworkCheckup { NOT_CHECKED, INCOMPLETE, REVIEW, OK }

/** Shared presentation of the recorded basic checks, independent of optional diagnostics. */
fun HealthUiState.networkCheckup(): NetworkCheckup {
    val saved = snapshot ?: return NetworkCheckup.NOT_CHECKED
    if (reviewCount(SecurityDomain.NETWORK) > 0) return NetworkCheckup.REVIEW
    if (failed || busy || loading) return NetworkCheckup.INCOMPLETE

    val checks = saved.checks.filter {
        it.availability == CapabilityAvailability.AVAILABLE ||
            it.availability == CapabilityAvailability.LIMITED
    }.associateBy { it.id }
    val encryption = checks[HealthCheckId.WIFI_SECURITY]
    val encrypted = encryption?.observation in setOf(
        HealthObservation.WIFI_PERSONAL,
        HealthObservation.WIFI_ENTERPRISE,
        HealthObservation.WIFI_WPA3,
        HealthObservation.WIFI_ENHANCED_OPEN
    )
    val portal = checks[HealthCheckId.CAPTIVE_PORTAL]
    val internet = checks[HealthCheckId.VALIDATED_CONNECTIVITY]
    return if (encrypted && portal?.outcome == CheckOutcome.PASS &&
        portal.observation == HealthObservation.DISABLED &&
        internet?.outcome == CheckOutcome.PASS && internet.observation == HealthObservation.ENABLED
    ) {
        NetworkCheckup.OK
    } else {
        NetworkCheckup.INCOMPLETE
    }
}
