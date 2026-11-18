package com.securex.feature.wifianalyzer

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.NetworkPostureFacts
import com.securex.core.domain.health.NetworkPosturePolicy
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.Severity
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.ui.health.HealthUiState

/** Synthetic coded network fixtures using the real policy; never a device or detector result. */
internal fun networkFixture(
    security: WifiSecurityType = WifiSecurityType.WPA3,
    connected: Boolean = true,
    proxyConfigured: Boolean? = false
): HealthUiState {
    val checks = NetworkPosturePolicy().evaluate(
        NetworkPostureFacts(
            connected = connected,
            wifiAvailability = CapabilityAvailability.AVAILABLE,
            wifiSecurity = security,
            captivePortal = false,
            validated = true,
            vpn = false,
            privateDnsAvailability = CapabilityAvailability.AVAILABLE,
            privateDns = false,
            proxyConfigured = proxyConfigured
        )
    )
    val snapshot = HealthSnapshot(
        checkedAtMillis = 1793145600000,
        policyVersion = RunSecurityHealthRefresh.POLICY_VERSION,
        checks = checks,
        issues = checks.filter { it.outcome == CheckOutcome.WARNING }.map { check ->
            SecurityIssue(
                id = check.id.name,
                domain = check.id.domain,
                severity = Severity.LOW,
                evidence = emptyList(),
                status = IssueStatus.OPEN,
                checkId = check.id,
                observedAtMillis = 1793145600000,
                action = HealthAction.NETWORK_SETTINGS
            )
        }
    )
    return HealthUiState(
        snapshot = snapshot,
        summary = CalculateSecurityHealth()(snapshot),
        loading = false
    )
}
