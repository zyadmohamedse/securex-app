package com.securex.feature.home

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.Severity
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import com.securex.core.ui.health.HealthUiState

internal val usbWarning = HealthCheck(
    id = HealthCheckId.USB_DEBUGGING,
    availability = CapabilityAvailability.AVAILABLE,
    outcome = CheckOutcome.WARNING,
    observation = HealthObservation.ENABLED
)

internal val lockOff = usbWarning.copy(
    id = HealthCheckId.SECURE_LOCK,
    outcome = CheckOutcome.FAIL,
    observation = HealthObservation.DISABLED
)

internal val usbDisabled = usbWarning.copy(
    outcome = CheckOutcome.PASS,
    observation = HealthObservation.DISABLED
)

internal val openWifi = HealthCheck(
    id = HealthCheckId.WIFI_SECURITY,
    availability = CapabilityAvailability.AVAILABLE,
    outcome = CheckOutcome.WARNING,
    observation = HealthObservation.WIFI_OPEN
)

internal fun homeTestAssessment(
    vararg checks: HealthCheck,
    checkedAt: Long = 1_795_942_800_000,
    retained: List<SecurityIssue> = emptyList()
): HealthUiState {
    val findings = checks.filter {
        it.outcome == CheckOutcome.WARNING ||
            it.outcome == CheckOutcome.FAIL
    }.map {
        SecurityIssue(
            id = it.id.name,
            domain = it.id.domain,
            severity = if (it.outcome == CheckOutcome.FAIL) Severity.HIGH else Severity.LOW,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = it.id,
            observedAtMillis = checkedAt
        )
    }
    val snapshot = HealthSnapshot(
        checkedAtMillis = checkedAt,
        policyVersion = RunSecurityHealthRefresh.POLICY_VERSION,
        checks = checks.toList(),
        issues = findings + retained
    )
    return HealthUiState(
        snapshot = snapshot,
        summary = CalculateSecurityHealth()(snapshot),
        loading = false
    )
}
