package com.securex.feature.wifianalyzer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthScanScope
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.assessmentFor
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
    var online by remember(session.consented) { mutableStateOf(session.consented) }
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
        if (requestScan) {
            onRequestConsumed()
            if (!working) beginScan()
        }
    }
    val choices: @Composable () -> Unit = {
        SecureXListGroup {
            NetworkMasterRule(
                active = online,
                enabled = !networkBlocking,
                title = stringResource(R.string.network_action_online),
                supporting = stringResource(R.string.network_https_timing),
                icon = Art.drawable.sx_solar_lock,
                scanOption = true
            ) { enabled ->
                if (enabled) {
                    consentDialog = true
                } else {
                    online = false
                    if (!initiallyShowOptions) onOnlineChange(false)
                }
            }
            SecureXListDivider()
            NetworkMasterRule(
                active = router,
                enabled = !networkBlocking,
                title = stringResource(R.string.network_action_router),
                supporting = stringResource(R.string.network_router_timing),
                icon = Art.drawable.sx_solar_server,
                scanOption = true
            ) { enabled ->
                if (enabled) {
                    routerDialog = true
                } else {
                    router = false
                    if (!initiallyShowOptions) onRouterChange(false)
                }
            }
        }
    }
    val options: @Composable () -> Unit = {
        SecureXDisclosure(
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
                        it.observation == HealthObservation.DISABLED
                }
            ) {
                SecureXNavRow(
                    icon = SecureXIcons.Lock,
                    title = stringResource(R.string.network_dns_setup),
                    supporting = stringResource(R.string.network_dns_steps),
                    onClick = onPrivateDnsGuide
                )
            }
            choices()
        }
    }
    SecureXPage(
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
        onBack = onBack,
        itemSpacing = if (initiallyShowOptions) 18.dp else 14.dp,
        footer = {
            val c = SecureXTheme.colors
            when {
                working && session.busy -> Column(
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    NetworkCancelButton(stringResource(R.string.network_action_cancel), onCancel)
                }

                !working && initiallyShowOptions -> Column(
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    SecureXPrimaryButton(stringResource(R.string.gallery_save_options), {
                        onOnlineChange(online)
                        if (router != session.routerAuthorized) onRouterChange(router)
                        onBack?.invoke()
                    }, containerColor = c.gold, contentColor = c.onGold)
                }

                !working && !state.failed && state.snapshot != null && onBack != null -> {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        SecureXPrimaryButton(
                            stringResource(R.string.gallery_done),
                            onBack,
                            containerColor = c.ink,
                            contentColor = c.paper
                        )
                        TextButton(onClick = beginScan, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                stringResource(R.string.network_scan_again),
                                color = c.ink,
                                style = MaterialTheme.typography.labelLarge,
                                textDecoration = TextDecoration.Underline
                            )
                        }
                    }
                }
            }
        }
    ) {
        if (!working && initiallyShowOptions) {
            SecureXDevicePanel(
                title = stringResource(R.string.gallery_basic),
                description = stringResource(HealthR.string.verify_scope),
                artwork = Art.drawable.sx_art_router,
                badge = stringResource(R.string.network_included),
                badgeIcon = Art.drawable.sx_solar_checklist
            ) {
                Text(
                    stringResource(R.string.network_basic_scope),
                    style = MaterialTheme.typography.bodySmall,
                    color = illustrationColors.supporting
                )
            }
            Text(
                stringResource(R.string.gallery_optional),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                stringResource(R.string.network_options_timing),
                style = MaterialTheme.typography.bodyMedium,
                color = SecureXTheme.colors.muted
            )
            if (networkBlocking) {
                NetworkBlockingNote(firewallStatus, firewallActionLabel, onStopFirewall)
            }
            choices()
            return@SecureXPage
        }
        if (!working && state.snapshot == null && !state.failed) HealthScanScope()
        if (session.cancelled && !working) {
            SecureXNote(SecureXIcons.Info, stringResource(R.string.network_action_cancelled))
        }
        NetworkScanVisuals(
            state,
            session,
            working,
            beginScan,
            onSettings,
            onRouterAdvice = onAdditional
        )
        if (!working && state.failed) {
            if (state.writeFailed) HealthScanScope()
            SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
        }
        if (!working && networkBlocking) {
            NetworkBlockingNote(firewallStatus, firewallActionLabel, onStopFirewall)
        }
        NetworkActionFindings(state, working, onIssue)
        if (!working) {
            if (state.snapshot != null && !state.failed) {
                NetworkTestDetails(state, session)
                HealthScanScope()
                if (onBack == null) NetworkRescanButton(beginScan)
            }
            if (!initiallyShowOptions && !state.failed &&
                (onBack == null || state.snapshot == null)
            ) {
                options()
            }
        }
        if (!working && !state.failed && onAdditional != null) NetworkAdditionalEntry(onAdditional)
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
                if (!initiallyShowOptions) onOnlineChange(true)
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
                if (!initiallyShowOptions) onRouterChange(true)
                routerDialog = false
            },
            onKeepLocal = { routerDialog = false },
            onDismiss = { routerDialog = false }
        )
    }
}

@Composable
private fun NetworkBlockingNote(status: FirewallStatus, label: Int, onStop: () -> Unit) {
    SecureXNote(SecureXIcons.Info, stringResource(R.string.network_ref_pause_scope))
    SecureXSecondaryButton(stringResource(label), onStop, enabled = status == FirewallStatus.ACTIVE)
}

@Composable
internal fun NetworkActionFindings(
    state: HealthUiState,
    working: Boolean,
    onIssue: (String) -> Unit
) {
    val network = state.assessmentFor(SecurityDomain.NETWORK)
    network?.visible?.forEach { item ->
        val help = item in network.connectionHelp
        val issue = item.issue
        val historical = state.failed || working || !item.reconfirmed
        if (issue.checkId != null) {
            SecureXNavRow(
                if (help) Art.drawable.sx_solar_globe else SecureXIcons.Alert,
                stringResource(issue.checkId?.titleRes ?: HealthR.string.health_issue_detail),
                supporting = if (historical) {
                    stringResource(R.string.network_action_previous) +
                        " · \u2066${secureXDateTime(issue.observedAtMillis, short = true)}\u2069"
                } else if (help) {
                    stringResource(HealthR.string.health_help)
                } else {
                    stringResource(
                        HealthR.string.health_checked_at,
                        secureXDateTime(issue.observedAtMillis)
                    )
                },
                tone = if (help || historical) Tone.INFO else Tone.CAUTION,
                onClick = { onIssue(issue.id) }
            )
        }
    }
}
