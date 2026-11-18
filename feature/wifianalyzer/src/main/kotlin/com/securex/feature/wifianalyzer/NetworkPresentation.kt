package com.securex.feature.wifianalyzer

import com.securex.core.designsystem.component.Tone
import com.securex.core.domain.health.normalizedForAssessment
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.reviewCount

/** Presentation of existing codes only; this does not classify or score a network. */
internal fun HealthUiState.networkChecks(): List<HealthCheck> =
    snapshot?.checks.orEmpty().filter { it.id.domain == SecurityDomain.NETWORK }
        .map { it.normalizedForAssessment() }

internal data class NetworkMessage(val title: Int, val body: Int, val tone: Tone)

internal fun HealthUiState.networkMessage(): NetworkMessage {
    val checks = networkChecks()
    val wifi = checks.firstOrNull { it.id == HealthCheckId.WIFI_SECURITY }
    return when {
        snapshot == null -> NetworkMessage(
            R.string.network_scan_ready,
            R.string.network_scan_intro,
            Tone.NEUTRAL
        )

        reviewCount(SecurityDomain.NETWORK) > 0 || checks.any {
            it.outcome == CheckOutcome.WARNING || it.outcome == CheckOutcome.FAIL
        } -> NetworkMessage(
            R.string.network_scan_review,
            R.string.network_scan_review_body,
            Tone.CAUTION
        )

        checks.any { it.observation == HealthObservation.NO_CONNECTION } -> NetworkMessage(
            R.string.network_scan_offline,
            R.string.network_scan_offline_body,
            Tone.NEUTRAL
        )

        wifi?.outcome == CheckOutcome.PASS -> NetworkMessage(
            R.string.network_scan_clear,
            R.string.network_scan_clear_body,
            Tone.POSITIVE
        )

        wifi?.observation == HealthObservation.WIFI_PERSONAL ||
            wifi?.observation == HealthObservation.WIFI_ENTERPRISE -> NetworkMessage(
            R.string.network_scan_encrypted,
            R.string.network_scan_limited_body,
            Tone.INFO
        )

        else -> NetworkMessage(
            R.string.network_scan_limited,
            R.string.network_scan_limited_body,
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
