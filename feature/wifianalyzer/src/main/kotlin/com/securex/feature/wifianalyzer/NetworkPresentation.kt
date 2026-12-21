package com.securex.feature.wifianalyzer

import com.securex.core.designsystem.component.Tone
import com.securex.core.domain.health.normalizedForAssessment
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.NetworkCheckup
import com.securex.core.ui.health.assessmentFor
import com.securex.core.ui.health.networkCheckup

/** Presentation of existing codes only; this does not classify or score a network. */
internal fun HealthUiState.networkChecks(): List<HealthCheck> =
    assessmentFor(SecurityDomain.NETWORK)?.readings
        ?: snapshot?.checks.orEmpty().filter { it.id.domain == SecurityDomain.NETWORK }
            .map { it.normalizedForAssessment() }

internal data class NetworkMessage(val title: Int, val body: Int, val tone: Tone)

internal fun HealthUiState.networkMessage(): NetworkMessage {
    val checks = networkChecks()
    val status = networkCheckup()
    val wifi = checks.firstOrNull { it.id == HealthCheckId.WIFI_SECURITY }
    return when {
        snapshot == null -> NetworkMessage(
            R.string.network_scan_ready,
            R.string.network_scan_intro,
            Tone.NEUTRAL
        )

        status == NetworkCheckup.REVIEW -> NetworkMessage(
            R.string.network_scan_review,
            R.string.network_scan_review_body,
            Tone.CAUTION
        )

        checks.any { it.observation == HealthObservation.NO_CONNECTION } -> NetworkMessage(
            R.string.network_scan_offline,
            R.string.network_scan_offline_body,
            Tone.NEUTRAL
        )

        assessmentFor(SecurityDomain.NETWORK)?.connectionHelp?.any {
            it.reconfirmed
        } == true -> NetworkMessage(
            R.string.network_help_title,
            if (checks.any {
                    it.id == HealthCheckId.CAPTIVE_PORTAL &&
                        it.observation == HealthObservation.ENABLED
                }
            ) {
                R.string.network_scan_portal
            } else {
                R.string.network_scan_validation
            },
            Tone.INFO
        )

        status == NetworkCheckup.OK -> NetworkMessage(
            R.string.network_checks_complete,
            R.string.network_basic_complete,
            Tone.POSITIVE
        )

        wifi?.observation == HealthObservation.WIFI_PERSONAL ||
            wifi?.observation == HealthObservation.WIFI_ENTERPRISE -> NetworkMessage(
            if (wifi.observation == HealthObservation.WIFI_PERSONAL) {
                R.string.network_personal_title
            } else {
                R.string.network_enterprise_title
            },
            R.string.network_strength_advice,
            Tone.INFO
        )

        else -> NetworkMessage(
            R.string.network_scan_limited,
            incompleteReason(this),
            Tone.INFO
        )
    }
}

internal val HealthCheck.networkAdvice: Int get() = when (id) {
    HealthCheckId.WIFI_SECURITY -> when (observation) {
        HealthObservation.WIFI_OPEN -> R.string.network_scan_open
        HealthObservation.WIFI_WEP -> R.string.network_scan_wep
        else -> R.string.network_scan_wifi_unknown
    }

    HealthCheckId.CAPTIVE_PORTAL -> R.string.network_scan_portal

    HealthCheckId.VALIDATED_CONNECTIVITY -> R.string.network_scan_validation

    else -> R.string.network_scan_review_body
}

internal fun incompleteReason(state: HealthUiState): Int {
    val section = state.assessmentFor(SecurityDomain.NETWORK)
    val checks = state.networkChecks()
    return when {
        section?.previous?.isNotEmpty() == true -> R.string.network_scan_historical

        checks.any {
            it.id == HealthCheckId.WIFI_SECURITY && it.observation == HealthObservation.UNKNOWN
        } -> wifiUnavailableReason(checks)

        else -> R.string.network_checkup_missing_readings
    }
}

internal fun wifiUnavailableReason(checks: List<HealthCheck>): Int {
    val wifi = checks.firstOrNull { it.id == HealthCheckId.WIFI_SECURITY }
    return when {
        wifi?.observation == HealthObservation.NO_CONNECTION -> R.string.network_scan_offline_body

        checks.any {
            it.id == HealthCheckId.VPN_STATE && it.observation == HealthObservation.ENABLED
        } -> R.string.network_checkup_vpn_scope

        wifi?.availability == CapabilityAvailability.UNSUPPORTED -> R.string.network_wifi_legacy

        else -> R.string.network_wifi_unreported
    }
}
