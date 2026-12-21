package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXMetric
import com.securex.core.designsystem.component.SecureXMetrics
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceResult
import com.securex.core.domain.health.SecureConnectionResult
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.assessmentFor

internal enum class TestStatus(val tone: Tone, val label: Int, val icon: Int) {
    CONFIRMED(Tone.POSITIVE, R.string.network_action_confirmed, SecureXIcons.Check),
    REVIEW(Tone.CAUTION, R.string.network_action_review, SecureXIcons.Alert),
    UNKNOWN(Tone.NEUTRAL, R.string.network_result_unavailable, SecureXIcons.Clock),
    NOT_ENABLED(Tone.NEUTRAL, R.string.network_result_unrequested, SecureXIcons.Info),
    OBSERVED(Tone.INFO, R.string.network_result_observed, SecureXIcons.Info)
}

internal data class NetworkTestRow(val title: Int, val status: TestStatus, val detail: Int)

/** Map existing evidence to visuals without changing the durable health policy. */
internal fun networkTestRows(
    state: HealthUiState,
    session: NetworkTestSession
): List<NetworkTestRow> {
    val checks = if (state.failed) emptyList() else state.networkChecks()
    val wifi = checks.firstOrNull { it.id == HealthCheckId.WIFI_SECURITY }?.takeIf {
        it.availability == CapabilityAvailability.AVAILABLE ||
            it.availability == CapabilityAvailability.LIMITED
    }
    val proxy = checks.firstOrNull { it.id == HealthCheckId.NETWORK_PROXY }?.takeIf {
        it.availability == CapabilityAvailability.AVAILABLE ||
            it.availability == CapabilityAvailability.LIMITED
    }
    val local = listOf(
        NetworkTestRow(
            R.string.network_scan_encryption,
            when (wifi?.observation) {
                HealthObservation.WIFI_WPA3, HealthObservation.WIFI_ENHANCED_OPEN ->
                    TestStatus.CONFIRMED

                HealthObservation.WIFI_PERSONAL, HealthObservation.WIFI_ENTERPRISE ->
                    TestStatus.OBSERVED

                HealthObservation.WIFI_OPEN, HealthObservation.WIFI_WEP -> TestStatus.REVIEW

                else -> TestStatus.UNKNOWN
            },
            when (wifi?.observation) {
                HealthObservation.WIFI_OPEN -> R.string.network_action_open
                HealthObservation.WIFI_WEP -> R.string.network_action_wep
                HealthObservation.WIFI_WPA3 -> R.string.network_action_wpa3
                HealthObservation.WIFI_ENHANCED_OPEN -> R.string.network_action_owe
                HealthObservation.WIFI_PERSONAL -> R.string.network_observed_psk
                HealthObservation.WIFI_ENTERPRISE -> R.string.network_observed_eap
                else -> wifiUnavailableReason(checks)
            }
        ),
        NetworkTestRow(
            R.string.network_scan_proxy_step,
            when (proxy?.observation) {
                HealthObservation.ENABLED, HealthObservation.DISABLED -> TestStatus.OBSERVED
                else -> TestStatus.UNKNOWN
            },
            when (proxy?.observation) {
                HealthObservation.ENABLED -> R.string.network_action_proxy_present
                HealthObservation.DISABLED -> R.string.network_action_proxy_absent
                else -> R.string.network_action_wifi_unknown
            }
        ),
        NetworkTestRow(
            R.string.network_action_https,
            when (session.result) {
                SecureConnectionResult.VERIFIED -> TestStatus.CONFIRMED
                SecureConnectionResult.CERTIFICATE_REJECTED -> TestStatus.REVIEW
                SecureConnectionResult.NOT_REQUESTED -> TestStatus.NOT_ENABLED
                else -> TestStatus.UNKNOWN
            },
            when (session.result) {
                SecureConnectionResult.VERIFIED -> R.string.network_action_tls_verified
                SecureConnectionResult.CERTIFICATE_REJECTED -> R.string.network_action_tls_rejected
                SecureConnectionResult.REDIRECT_RESPONSE -> R.string.privacy_tls_redirect
                SecureConnectionResult.UNEXPECTED_RESPONSE -> R.string.privacy_tls_unexpected
                SecureConnectionResult.NETWORK_CHANGED -> R.string.network_action_changed
                SecureConnectionResult.NOT_REQUESTED -> R.string.network_action_not_requested
                else -> R.string.network_action_tls_unavailable
            }
        )
    )
    return (
        local.take(2) + RouterService.entries.map { service ->
            val result = session.routerResults.firstOrNull { it.service == service }?.result
            NetworkTestRow(
                service.title,
                when (result) {
                    RouterServiceResult.SERVICE_RESPONDED -> {
                        if (service == RouterService.SSH) TestStatus.OBSERVED else TestStatus.REVIEW
                    }

                    RouterServiceResult.NOT_REQUESTED, null -> TestStatus.NOT_ENABLED

                    RouterServiceResult.CONNECTION_REFUSED -> TestStatus.CONFIRMED

                    RouterServiceResult.NOT_REACHABLE, RouterServiceResult.HTTPS_REDIRECT -> {
                        TestStatus.OBSERVED
                    }

                    else -> TestStatus.UNKNOWN
                },
                when (result) {
                    RouterServiceResult.SERVICE_RESPONDED -> when (service) {
                        RouterService.TELNET -> R.string.network_action_telnet_found
                        RouterService.FTP -> R.string.network_action_ftp_found
                        RouterService.HTTP -> R.string.network_action_http_found
                        RouterService.SSH -> R.string.network_action_ssh_found
                        RouterService.UPNP -> R.string.network_action_upnp_found
                    }

                    RouterServiceResult.NOT_REACHABLE -> R.string.network_action_service_closed

                    RouterServiceResult.CONNECTION_REFUSED -> R.string.network_repair_port_refused

                    RouterServiceResult.HTTPS_REDIRECT -> R.string.network_action_https_redirect

                    RouterServiceResult.NOT_APPLICABLE -> R.string.network_action_router_unavailable

                    RouterServiceResult.NETWORK_CHANGED -> R.string.network_action_changed

                    RouterServiceResult.NOT_AUTHORIZED -> R.string.network_action_changed

                    RouterServiceResult.NOT_REQUESTED, null -> {
                        R.string.network_action_router_not_requested
                    }

                    else -> R.string.network_action_service_unknown
                }
            )
        } + local.takeLast(1)
        ).filter { it.status != TestStatus.NOT_ENABLED }
}

internal val RouterService.title: Int get() = when (this) {
    RouterService.TELNET -> R.string.network_action_telnet
    RouterService.FTP -> R.string.network_action_ftp
    RouterService.HTTP -> R.string.network_action_http
    RouterService.SSH -> R.string.network_action_ssh
    RouterService.UPNP -> R.string.network_action_upnp
}

@Composable
internal fun NetworkResultSummary(state: HealthUiState, session: NetworkTestSession) {
    val rows = networkTestRows(state, session)
    SecureXMetrics(
        listOf(TestStatus.CONFIRMED, TestStatus.REVIEW, TestStatus.OBSERVED).map { status ->
            SecureXMetric(
                secureXNumber(
                    rows.count {
                        it.status == status
                    }
                ),
                stringResource(status.label),
                status.tone
            )
        }
    )
}

@Composable
internal fun NetworkDirectActions(
    state: HealthUiState,
    session: NetworkTestSession,
    onSettings: () -> Unit,
    onRouterAdvice: (() -> Unit)? = null
) {
    val review = networkReviewRows(state, session)
    if (review.isNotEmpty()) {
        SecureXCard {
            review.forEach { NetworkTestStatus(it) }
            if (review.any { !it.isRouterReview }) {
                SecureXPrimaryButton(
                    stringResource(R.string.network_action_change_network),
                    onSettings
                )
            }
            val routerFinding = review.any { it.isRouterReview }
            if (onRouterAdvice != null && routerFinding) {
                SecureXPrimaryButton(
                    stringResource(R.string.network_router_services_action),
                    onRouterAdvice
                )
            }
        }
    }
}

internal fun networkReviewRows(state: HealthUiState, session: NetworkTestSession) =
    networkTestRows(state, session).filter {
        it.status == TestStatus.REVIEW
    }

internal val NetworkTestRow.isRouterReview: Boolean get() =
    title != R.string.network_scan_encryption && title != R.string.network_action_https

@Composable
internal fun NetworkTestDetails(
    state: HealthUiState,
    session: NetworkTestSession,
    onSettings: (() -> Unit)? = null,
    onPrivateDnsGuide: (() -> Unit)? = null
) {
    val rows = networkTestRows(state, session)
    // Keep the evidence in Details when the headline and the action already cover it.
    val headline = rows.firstOrNull { it.status == TestStatus.REVIEW }
    val wifiActionVisible = state.assessmentFor(SecurityDomain.NETWORK)?.visible?.any {
        it.reconfirmed && it.issue.checkId == HealthCheckId.WIFI_SECURITY
    } == true
    val primary = rows.filter { row ->
        when (row.title) {
            R.string.network_scan_encryption ->
                row.status != TestStatus.UNKNOWN && !(row == headline && wifiActionVisible)

            R.string.network_action_https -> row.status != TestStatus.REVIEW

            else -> false
        }
    }
    if (primary.isNotEmpty()) {
        SecureXCard(contentPadding = 12.dp, itemSpacing = 2.dp) {
            primary.forEachIndexed { index, row ->
                if (index > 0) SecureXListDivider()
                NetworkTestStatus(row, compact = row.status == TestStatus.CONFIRMED)
            }
        }
    }
    // Radio strength may already describe a different network than the saved assessment.
    val offline = state.networkChecks().any { it.observation == HealthObservation.NO_CONNECTION }
    val signal = if (offline) {
        null
    } else {
        rememberNetworkLinkDetails(
            signalOnly = true
        ).value.signalDbm
    }
    signal?.let {
        Text(
            stringResource(R.string.network_signal_now, it.toString()),
            style = MaterialTheme.typography.bodyMedium,
            color = SecureXTheme.colors.muted
        )
    }
    NetworkPrivacyPanel(state, onSettings, onPrivateDnsGuide)
    var expanded by rememberSaveable(state.snapshot?.checkedAtMillis) { mutableStateOf(false) }
    SecureXDisclosure(
        title = stringResource(R.string.network_scan_details),
        icon = Art.drawable.sx_solar_checklist,
        expanded = expanded,
        onToggle = { expanded = !expanded },
        stateLabel = stringResource(
            if (expanded) HealthR.string.redesign_expanded else HealthR.string.redesign_collapsed
        )
    ) {
        if (rows.any { it.detail == R.string.network_action_router_unavailable }) {
            NetworkTestStatus(
                NetworkTestRow(
                    R.string.network_ref_router_services,
                    TestStatus.UNKNOWN,
                    R.string.network_action_router_unavailable
                )
            )
        }
        rows.filterNot {
            it.detail == R.string.network_action_router_unavailable ||
                it in primary
        }
            .forEach { NetworkTestStatus(it) }
        session.checkedAtMillis?.let {
            Text(
                stringResource(
                    R.string.network_action_tls_time,
                    "\u2066${secureXDateTime(it, short = true)}\u2069"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted
            )
        }
        session.routerCheckedAtMillis?.let {
            Text(
                stringResource(
                    R.string.network_action_router_time,
                    "\u2066${secureXDateTime(it, short = true)}\u2069"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted
            )
        }
        if (session.result != SecureConnectionResult.NOT_REQUESTED) {
            Text(
                stringResource(R.string.network_action_test_limit),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted
            )
        }
        NetworkScanDetails(state)
    }
}

@Composable
private fun NetworkTestStatus(row: NetworkTestRow, compact: Boolean = false) {
    val c = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.then(
            if (compact) Modifier.heightIn(min = 53.dp).padding(vertical = 6.dp) else Modifier
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (compact) {
            Box(
                Modifier.size(27.dp).background(c.mint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(Art.drawable.sx_solar_done),
                    stringResource(row.status.label),
                    Modifier.size(19.dp),
                    tint = c.greenText
                )
            }
        } else {
            Icon(
                painterResource(row.status.icon),
                stringResource(row.status.label),
                Modifier.size(24.dp),
                tint = row.status.tone.colors().accent
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            val title = if (row.title == R.string.network_action_https &&
                row.status != TestStatus.CONFIRMED
            ) {
                R.string.network_https_stage
            } else if (!compact) {
                row.title
            } else {
                when (row.title) {
                    R.string.network_scan_encryption -> R.string.network_scan_encrypted
                    else -> row.title
                }
            }
            val detail = if (!compact) {
                row.detail
            } else {
                when (row.detail) {
                    R.string.network_action_tls_verified -> R.string.network_scan_short_https
                    R.string.network_action_wpa3 -> R.string.network_scan_wpa3
                    else -> row.detail
                }
            }
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp),
                color = c.ink
            )
            if (detail != 0) {
                Text(
                    stringResource(detail),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted
                )
            }
        }
    }
}
