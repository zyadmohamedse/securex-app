package com.securex.feature.wifianalyzer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthScaffold
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.failureMessageRes
import com.securex.core.ui.health.titleRes

/** Counts describe evidence, never a percentage of network safety. */
@Composable
internal fun WifiAnalyzerScreen(
    state: HealthUiState,
    settingsFailed: Boolean,
    onBack: (() -> Unit)?,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onIssue: (String) -> Unit,
    onSettings: () -> Unit,
    session: NetworkTestSession = NetworkTestSession(),
    onScan: ((Boolean) -> Unit)? = null,
    onOnlineChange: (Boolean) -> Unit = {},
    onRouterChange: (Boolean) -> Unit = {},
    onCancel: () -> Unit = {},
    onAdditional: (() -> Unit)? = null,
    requestScan: Boolean = false,
    onRequestConsumed: () -> Unit = {},
    firewallStatus: FirewallStatus = FirewallStatus.OFF,
    onStopFirewall: () -> Unit = {},
    firewallActionLabel: Int = R.string.firewall_stop,
    onPrivateDnsGuide: (() -> Unit)? = null,
    initiallyShowOptions: Boolean = false
) {
    var online by remember { mutableStateOf(session.consented) }
    var consentDialog by remember { mutableStateOf(false) }
    var router by remember { mutableStateOf(session.routerAuthorized) }
    var routerDialog by remember { mutableStateOf(false) }
    var optionsExpanded by rememberSaveable(initiallyShowOptions) {
        mutableStateOf(initiallyShowOptions)
    }
    LaunchedEffect(session.routerAuthorized) {
        if (!session.routerAuthorized && router) {
            router = false
        }
    }
    val working = state.busy || state.loading || session.busy
    val networkBlocking = firewallStatus == FirewallStatus.ACTIVE ||
        firewallStatus == FirewallStatus.UPDATING ||
        firewallStatus == FirewallStatus.STARTING || firewallStatus == FirewallStatus.STOPPING
    val beginScan: () -> Unit = {
        when {
            networkBlocking -> onRefresh()
            onScan == null -> onRefresh()
            else -> onScan(online)
        }
    }
    LaunchedEffect(requestScan, working) {
        if (requestScan && !working) {
            onRequestConsumed()
            beginScan()
        }
    }
    val options: @Composable () -> Unit = {
        com.securex.core.designsystem.component.SecureXDisclosure(
            title = stringResource(R.string.network_scan_options),
            supporting = stringResource(R.string.network_scan_options_hint),
            expanded = optionsExpanded,
            onToggle = { optionsExpanded = !optionsExpanded },
            stateLabel = stringResource(
                if (optionsExpanded) {
                    HealthR.string.redesign_expanded
                } else {
                    HealthR.string.redesign_collapsed
                }
            )
        ) {
            if (onPrivateDnsGuide != null && state.networkChecks().any {
                    it.id == HealthCheckId.PRIVATE_DNS &&
                        it.observation == com.securex.core.model.health.HealthObservation.DISABLED
                }
            ) {
                SecureXNavRow(
                    icon = SecureXIcons.Lock,
                    title = stringResource(R.string.network_dns_setup),
                    supporting = stringResource(R.string.network_dns_steps),
                    onClick = onPrivateDnsGuide
                )
            }
            SecureXNavRow(
                icon = SecureXIcons.Wifi,
                title = stringResource(R.string.network_action_router),
                supporting = stringResource(
                    if (router) {
                        R.string.network_action_online_on
                    } else {
                        R.string.network_action_online_off
                    }
                ),
                tone = if (router) Tone.INFO else Tone.NEUTRAL,
                onClick = {
                    if (router) {
                        router = false
                        onRouterChange(false)
                    } else {
                        routerDialog = true
                    }
                }
            )
            SecureXNavRow(
                icon = SecureXIcons.Lock,
                title = stringResource(R.string.network_action_online),
                supporting = stringResource(
                    if (online) {
                        R.string.network_action_online_on
                    } else {
                        R.string.network_action_online_off
                    }
                ),
                tone = if (online) Tone.INFO else Tone.NEUTRAL,
                onClick = {
                    if (online) {
                        online = false
                        onOnlineChange(false)
                    } else {
                        consentDialog = true
                    }
                }
            )
        }
    }
    HealthScaffold(
        title = stringResource(
            if (initiallyShowOptions) {
                R.string.network_scan_options
            } else if (!working &&
                state.snapshot != null
            ) {
                R.string.network_ref_scan_result
            } else {
                R.string.network_ref_connection_scan
            }
        ),
        onBack = onBack
    ) {
        if (networkBlocking && !working) {
            SecureXNote(SecureXIcons.Info, stringResource(R.string.network_ref_pause_scope))
            SecureXSecondaryButton(
                stringResource(firewallActionLabel),
                onStopFirewall,
                enabled = firewallStatus == FirewallStatus.ACTIVE
            )
        }
        if (!working && initiallyShowOptions) {
            options()
            SecureXPrimaryButton(
                stringResource(R.string.network_scan_start),
                beginScan
            )
            return@HealthScaffold
        }
        NetworkScanVisuals(
            state,
            session,
            working,
            beginScan,
            onSettings,
            onCancel,
            onRouterAdvice = onAdditional
        )
        if (state.failed) {
            SecureXNote(SecureXIcons.Alert, stringResource(state.failureMessageRes))
            SecureXPrimaryButton(
                stringResource(HealthR.string.health_retry),
                onRetry,
                enabled = !working
            )
        }
        if (session.cancelled) {
            SecureXNote(
                SecureXIcons.Info,
                stringResource(R.string.network_action_cancelled)
            )
        }
        NetworkActionFindings(state, working, onSettings, onIssue)
        if (!working) {
            if (state.snapshot != null) {
                NetworkTestDetails(state, session)
                NetworkRescanButton(beginScan)
            }
            if (!initiallyShowOptions) options()
        }
        if (!working && onAdditional != null) NetworkAdditionalEntry(onAdditional)
        if (settingsFailed) {
            SecureXNote(SecureXIcons.Alert, stringResource(HealthR.string.health_settings_failed))
            SecureXSecondaryButton(
                stringResource(HealthR.string.health_connection_settings),
                onSettings
            )
        }
    }
    if (consentDialog) {
        NetworkConsentDialog(
            title = R.string.network_action_consent_title,
            body = R.string.network_action_consent_body,
            confirm = R.string.network_action_allow,
            onConfirm = {
                online = true
                onOnlineChange(true)
                consentDialog = false
            },
            onKeepLocal = { consentDialog = false },
            onDismiss = { consentDialog = false }
        )
    }
    if (routerDialog) {
        NetworkConsentDialog(
            title = R.string.network_action_router_consent,
            body = R.string.network_action_router_body,
            confirm = R.string.network_action_router_allow,
            onConfirm = {
                router = true
                onRouterChange(true)
                routerDialog = false
            },
            onKeepLocal = { routerDialog = false },
            onDismiss = { routerDialog = false }
        )
    }
}

@Composable
internal fun NetworkActionFindings(
    state: HealthUiState,
    working: Boolean,
    onSettings: () -> Unit,
    onIssue: (String) -> Unit
) {
    state.snapshot?.issues.orEmpty().filter {
        it.domain == SecurityDomain.NETWORK && it.status == IssueStatus.OPEN
    }.forEach { issue ->
        val historical =
            state.failed || working || issue.observedAtMillis != state.snapshot?.checkedAtMillis
        if (historical || issue.checkId != HealthCheckId.WIFI_SECURITY) {
            SecureXNavRow(
                SecureXIcons.Alert,
                stringResource(issue.checkId?.titleRes ?: HealthR.string.health_issue_detail),
                supporting = if (historical) {
                    stringResource(R.string.network_action_previous) +
                        " · \u2066${secureXDateTime(issue.observedAtMillis, short = true)}\u2069"
                } else {
                    stringResource(R.string.network_action_connection)
                },
                tone = Tone.CAUTION,
                onClick = { if (historical) onIssue(issue.id) else onSettings() }
            )
        }
    }
}
