package com.securex.feature.wifianalyzer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.domain.network.TrafficRate
import com.securex.core.ui.InstalledAppIcon
import com.securex.core.ui.health.HealthUiState

@Composable
internal fun NetworkHubScreen(
    state: HealthUiState,
    session: NetworkTestSession,
    firewall: FirewallState,
    onBack: (() -> Unit)?,
    onApps: () -> Unit,
    onActivity: () -> Unit,
    onScan: () -> Unit,
    onAdditional: () -> Unit,
    onSettings: () -> Unit,
    onIssue: (String) -> Unit,
    onStop: () -> Unit = {},
    onEnable: () -> Unit = onApps,
    onLatest: () -> Unit = onScan,
    settingsFailed: Boolean = false,
    onScanOptions: () -> Unit = onLatest,
    firewallReady: Boolean = true,
    firewallConsentFailed: Boolean = false,
    onTools: () -> Unit = onAdditional,
    onDevices: () -> Unit = onTools,
    trafficRate: TrafficRate? = null,
    trafficRateUnavailable: Boolean = false,
    link: NetworkLinkDetails = rememberNetworkLinkDetails().value
) {
    val c = SecureXTheme.colors
    val largeText = LocalDensity.current.fontScale > 1.3f
    val active =
        firewall.status == FirewallStatus.ACTIVE || firewall.status == FirewallStatus.UPDATING
    val changing =
        firewall.status == FirewallStatus.STARTING || firewall.status == FirewallStatus.STOPPING ||
            firewall.status == FirewallStatus.UPDATING
    SecureXPage(
        title = stringResource(R.string.network_scan_title),
        onBack = onBack,
        titleIcon = SecureXIcons.Wifi,
        itemSpacing = 11.dp
    ) {
        NetworkConnectionPanel(
            link = link,
            state = state,
            session = session,
            onScan = onScan,
            onOptions = onScanOptions
        )
        if (firewallConsentFailed && !active && !changing) {
            SecureXNote(SecureXIcons.Alert, stringResource(R.string.network_consent_missing))
        }
        if (firewall.status == FirewallStatus.FAILED || firewall.configurationError) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(
                    if (firewall.configurationError) {
                        R.string.network_repair_change_failed
                    } else {
                        R.string.firewall_failed
                    }
                )
            )
        }
        SecureXListGroup {
            NetworkMasterRule(
                active,
                !changing && firewallReady,
                stringResource(
                    if (changing) {
                        R.string.network_ref_protection_working
                    } else {
                        R.string.network_hub_blocking
                    }
                ),
                stringResource(
                    when {
                        firewall.status == FirewallStatus.STARTING -> R.string.firewall_starting

                        changing -> R.string.firewall_changing

                        !active -> R.string.firewall_inactive

                        firewall.mode == FirewallMode.BLOCK_SELECTED -> {
                            R.string.firewall_block_selected
                        }

                        else -> R.string.network_ref_default_deny
                    }
                ),
                mirrorActiveThumb = true,
                onChange = { if (it) onEnable() else onStop() }
            )
            SecureXListDivider()
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onApps)
                    .heightIn(min = 52.dp).padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val count = stringResource(
                    when {
                        !active || changing -> R.string.network_saved_count

                        firewall.mode == FirewallMode.BLOCK_SELECTED ->
                            R.string.firewall_blocked_count

                        else -> R.string.network_ref_allowed_count
                    },
                    firewall.selectedPackages.size.toString()
                )
                Column(Modifier.weight(1f)) {
                    if (largeText) {
                        Text(
                            stringResource(R.string.network_ref_manage_apps),
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Text(count, style = MaterialTheme.typography.bodySmall, color = c.ink)
                }
                firewall.selectedPackages.take(if (largeText) 1 else 3).forEach { pkg ->
                    InstalledAppIcon(pkg, Modifier.size(23.dp), showFallback = false)
                }
                if (!largeText) {
                    Text(
                        stringResource(R.string.network_ref_manage_apps),
                        color = c.muted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.widthIn(max = 99.dp)
                    )
                }
                Icon(
                    painterResource(SecureXIcons.ChevronForward),
                    null,
                    Modifier.size(17.dp),
                    tint = c.ink
                )
            }
        }
        if (state.snapshot != null || state.failed) {
            NetworkSavedReading(state, onLatest)
        }
        NetworkActionFindings(state, state.busy || session.busy, onIssue)
        if (state.snapshot != null && !state.failed && !state.busy && !session.busy) {
            NetworkDirectActions(state, session, onSettings, onAdditional)
        }
        SecureXListGroup {
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onActivity)
                    .heightIn(min = 68.dp).padding(horizontal = 13.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(R.drawable.network_ic_activity),
                    null,
                    Modifier.size(24.dp),
                    tint = c.ink
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        stringResource(R.string.traffic_live_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = c.ink
                    )
                    if (trafficRate != null) {
                        TrafficRateLine(trafficRate)
                    } else {
                        Text(
                            stringResource(
                                if (trafficRateUnavailable) {
                                    R.string.traffic_empty_rates
                                } else {
                                    R.string.traffic_live_wait
                                }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = c.muted
                        )
                    }
                }
                if (!largeText) {
                    Text(
                        stringResource(R.string.network_ref_show_activity),
                        style = MaterialTheme.typography.labelMedium,
                        color = c.muted
                    )
                }
                Icon(
                    painterResource(SecureXIcons.ChevronForward),
                    null,
                    Modifier.size(16.dp),
                    tint = c.ink
                )
            }
        }
        if (settingsFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(com.securex.core.ui.R.string.health_settings_failed)
            )
        }
        SecureXListGroup {
            GalleryToolRow(
                Art.drawable.sx_solar_device_selected,
                R.string.discovery_title,
                onClick = onDevices
            )
            SecureXListDivider()
            GalleryToolRow(
                Art.drawable.sx_solar_tuning,
                R.string.network_tools_title,
                onClick = onTools
            )
        }
    }
}

@Composable
internal fun NetworkAdditionalEntry(onAdditional: () -> Unit) {
    val c = SecureXTheme.colors
    SecureXCard(
        Modifier.clickable(role = Role.Button, onClick = onAdditional),
        containerColor = c.amberSoft
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painterResource(SecureXIcons.Shield),
                null,
                Modifier.size(28.dp),
                tint = c.amberText
            )
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.network_additional_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.ink
                )
            }
            Icon(
                painterResource(SecureXIcons.ChevronForward),
                null,
                Modifier.size(20.dp),
                tint = c.muted
            )
        }
    }
}
