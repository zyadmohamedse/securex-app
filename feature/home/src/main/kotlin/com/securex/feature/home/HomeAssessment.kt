package com.securex.feature.home

import com.securex.core.model.health.HealthActionItem
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.reviewCount

internal enum class HomeAssessmentStatus {
    FIRST_CHECK,
    LOADING,
    CHECKING,
    UNAVAILABLE,
    REVIEW,
    UNASSESSED,
    INCOMPLETE,
    NO_FINDINGS
}

internal data class HomeAssessment(
    val status: HomeAssessmentStatus,
    val finding: HealthActionItem?,
    val deviceFinding: HealthActionItem?,
    val networkFinding: HealthActionItem?,
    val wep: Boolean,
    val wifiTypeTitle: Int?,
    val gaps: List<HealthCheckId>,
    val progressLabel: Int
) {
    val showWifiStrength: Boolean get() = wifiTypeTitle != null
}

/** Projects the same recorded findings as the review screen, in its existing priority order. */
internal fun HealthUiState.homeAssessment(): HomeAssessment {
    val findings = assessment?.findings.orEmpty()
    val earlier = assessment?.previous.orEmpty()
    val wifi = assessment?.readings?.firstOrNull { it.id == HealthCheckId.WIFI_SECURITY }
        ?.observation
    val review = reviewCount()
    val status = when {
        busy -> HomeAssessmentStatus.CHECKING

        loading -> HomeAssessmentStatus.LOADING

        failed -> HomeAssessmentStatus.UNAVAILABLE

        snapshot == null -> HomeAssessmentStatus.FIRST_CHECK

        review > 0 -> HomeAssessmentStatus.REVIEW

        earlier.isNotEmpty() -> HomeAssessmentStatus.INCOMPLETE

        assessment?.assessed.isNullOrEmpty() -> HomeAssessmentStatus.UNASSESSED

        assessment?.let { it.decisionGaps.isNotEmpty() || it.visible.isNotEmpty() } == true ->
            HomeAssessmentStatus.INCOMPLETE

        else -> HomeAssessmentStatus.NO_FINDINGS
    }
    return HomeAssessment(
        status = status,
        finding = findings.firstOrNull().takeIf { status == HomeAssessmentStatus.REVIEW },
        wep = wifi == HealthObservation.WIFI_WEP,
        wifiTypeTitle = if (status == HomeAssessmentStatus.INCOMPLETE &&
            earlier.isEmpty() && assessment?.connectionHelp.isNullOrEmpty() &&
            assessment?.decisionGaps?.singleOrNull() == HealthCheckId.WIFI_SECURITY
        ) {
            when (wifi) {
                HealthObservation.WIFI_PERSONAL -> R.string.home_wifi_personal
                HealthObservation.WIFI_ENTERPRISE -> R.string.home_wifi_enterprise
                else -> null
            }
        } else {
            null
        },
        gaps = assessment?.decisionGaps.orEmpty().filterNot { id ->
            assessment?.visible.orEmpty().any { !it.reconfirmed && it.issue.checkId == id }
        },
        progressLabel = progressLabel(),
        deviceFinding = (findings + earlier).firstOrNull {
            it.issue.domain != SecurityDomain.NETWORK
        },
        networkFinding = (findings + earlier).firstOrNull {
            it.issue.domain ==
                SecurityDomain.NETWORK
        }
    )
}

private fun HealthUiState.progressLabel(): Int {
    val active = progress?.activeChecks.orEmpty().map { it.domain }.distinct()
    return when {
        progress?.saving == true -> UiR.string.health_saving

        active.singleOrNull() == SecurityDomain.DEVICE_PROTECTION -> R.string.home_check_device

        active.singleOrNull() == SecurityDomain.NETWORK -> R.string.home_check_network

        active.isNotEmpty() && active.all {
            it == SecurityDomain.PRIVACY || it == SecurityDomain.APPLICATION_TRUST
        } -> R.string.home_check_apps

        else -> R.string.home_check_in_progress
    }
}
