package com.securex.core.domain.health

import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot

internal val HealthCheckId.isAggregate: Boolean
    get() = this == HealthCheckId.APP_PERMISSION_GRANTS ||
        this == HealthCheckId.APP_SPECIAL_CAPABILITIES ||
        this == HealthCheckId.APP_INSTALL_SOURCE

/** Preserve a recorded v3/v4 warning for the technical breakdown only. */
internal fun HealthCheck.asCurrentEvidence(): HealthCheck =
    if (id.isAggregate) copy(outcome = CheckOutcome.NOT_ASSESSED) else this

internal fun HealthSnapshot.uniqueReadings(): Map<HealthCheckId, HealthCheck> =
    checks.groupBy { it.id }.mapNotNull { (id, values) ->
        values.distinct().singleOrNull()?.let { id to it.normalizedForAssessment() }
    }.toMap()

/** Validate external or stored codes without upgrading an unassessed input to a pass. */
internal fun HealthCheck.hasSupportedEvidence(): Boolean {
    val enabled = observation == HealthObservation.ENABLED
    val toggle = enabled || observation == HealthObservation.DISABLED
    val context = outcome == CheckOutcome.NOT_ASSESSED
    if (id.isAggregate) {
        val count = number ?: return false
        val legacy = id != HealthCheckId.APP_INSTALL_SOURCE &&
            outcome == CheckOutcome.WARNING && count > 0
        return observation == HealthObservation.OBSERVED_COUNT && count >= 0 && (context || legacy)
    }
    if (id == HealthCheckId.ANDROID_VERSION || id == HealthCheckId.PATCH_AGE) {
        val minimum = if (id == HealthCheckId.ANDROID_VERSION) 1L else 0L
        return observation == HealthObservation.INFORMATION && (number ?: -1) >= minimum && context
    }
    if (number != null) return false
    return when (id) {
        HealthCheckId.SECURE_LOCK, HealthCheckId.STORAGE_ENCRYPTION ->
            toggle && outcome == if (enabled) CheckOutcome.PASS else CheckOutcome.FAIL

        HealthCheckId.VALIDATED_CONNECTIVITY ->
            toggle && outcome == if (enabled) CheckOutcome.PASS else CheckOutcome.WARNING

        HealthCheckId.USB_DEBUGGING, HealthCheckId.DEVELOPER_OPTIONS,
        HealthCheckId.CAPTIVE_PORTAL ->
            toggle && outcome == if (enabled) CheckOutcome.WARNING else CheckOutcome.PASS

        HealthCheckId.WIFI_SECURITY -> when (observation) {
            HealthObservation.WIFI_OPEN, HealthObservation.WIFI_WEP ->
                outcome == CheckOutcome.WARNING

            HealthObservation.WIFI_WPA3, HealthObservation.WIFI_ENHANCED_OPEN ->
                outcome == CheckOutcome.PASS

            HealthObservation.WIFI_PERSONAL, HealthObservation.WIFI_ENTERPRISE -> context

            else -> false
        }

        HealthCheckId.VPN_STATE, HealthCheckId.PRIVATE_DNS,
        HealthCheckId.NETWORK_PROXY -> toggle && context

        else -> false
    }
}
