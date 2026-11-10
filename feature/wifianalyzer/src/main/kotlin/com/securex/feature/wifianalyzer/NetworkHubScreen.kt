package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.ui.InstalledAppIcon
import com.securex.core.ui.health.HealthScaffold
import com.securex.core.ui.health.HealthUiState

/** Composition pinned by the owner; illustrative threat alerts never enter production. */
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
    settingsFailed: Boolean = false
) {
    val c = SecureXTheme.colors
    val scanLabel = stringResource(R.string.network_ref_start_scan)
    val active =
        firewall.status == FirewallStatus.ACTIVE || firewall.status == FirewallStatus.UPDATING
    val changing =
        firewall.status == FirewallStatus.STARTING || firewall.status == FirewallStatus.STOPPING ||
            firewall.status == FirewallStatus.UPDATING
    HealthScaffold(title = stringResource(R.string.network_scan_title), onBack = onBack) {
        SecureXCard {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier.semantics { contentDescription = scanLabel }
                        .clickable(role = Role.Button, onClick = onScan).padding(8.dp)
                ) {
                    NetworkScanMark(112.dp, working = session.busy)
                }
                Text(
                    stringResource(
                        R.string.network_ref_connection_scan
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    color = c.ink
                )
                Text(
                    stringResource(R.string.network_ref_scan_scope),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = c.muted
                )
                androidx.compose.material3.TextButton(onClick = onScan) {
                    Text(stringResource(R.string.network_ref_start_scan), color = c.goldText)
                }
                if (state.snapshot != null) {
                    androidx.compose.material3.TextButton(onClick = onLatest) {
                        Text(stringResource(R.string.network_ref_last_result), color = c.goldText)
                    }
                }
            }
            NetworkMasterRule(
                active,
                !changing,
                stringResource(
                    if (changing) {
                        R.string.network_ref_protection_working
                    } else {
                        R.string.network_protection_title
                    }
                ),
                stringResource(R.string.network_ref_local_vpn),
                localVpnChip = true,
                onChange = {
                    if (it) onEnable() else onStop()
                }
            )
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
        SecureXCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    painterResource(SecureXIcons.Apps),
                    null,
                    Modifier.size(28.dp),
                    tint = c.goldText
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        stringResource(R.string.network_ref_app_access),
                        style = MaterialTheme.typography.titleLarge,
                        color = c.ink
                    )
                    Text(
                        stringResource(
                            if (active) {
                                if (firewall.mode ==
                                    FirewallMode.BLOCK_SELECTED
                                ) {
                                    R.string.firewall_blocked_count
                                } else {
                                    R.string.network_ref_allowed_count
                                }
                            } else {
                                R.string.network_repair_list_count
                            },
                            firewall.selectedPackages.size.toString()
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.muted
                    )
                }
                SelectedAppsCollage(
                    firewall.selectedPackages.toList().sorted().take(4),
                    blocksSelection = firewall.mode == FirewallMode.BLOCK_SELECTED
                )
            }
            SecureXPrimaryButton(stringResource(R.string.network_ref_manage_apps), onApps)
        }
        SecureXCard(Modifier.clickable(role = Role.Button, onClick = onActivity)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    painterResource(R.drawable.network_ic_block),
                    null,
                    Modifier.size(28.dp),
                    tint = c.coralText
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        stringResource(R.string.network_ref_packets_rule),
                        style = MaterialTheme.typography.titleSmall,
                        color = c.ink
                    )
                    Text(
                        stringResource(R.string.network_ref_show_activity),
                        style = MaterialTheme.typography.labelMedium,
                        color = c.goldText
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        compactPacketCount(firewall.discardedPackets),
                        style = MaterialTheme.typography.headlineMedium,
                        color = c.ink
                    )
                    Text(
                        stringResource(R.string.network_ref_packets),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted
                    )
                }
            }
        }
        NetworkActionFindings(state, state.busy || session.busy, onSettings, onIssue)
        if (state.snapshot != null && !state.failed && !state.busy && !session.busy) {
            NetworkDirectActions(state, session, onSettings, onAdditional)
        }
        if (settingsFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(com.securex.core.ui.R.string.health_settings_failed)
            )
        }
        NetworkAdditionalEntry(onAdditional)
    }
}

@Composable
private fun SelectedAppsCollage(packages: List<String>, blocksSelection: Boolean) {
    val c = SecureXTheme.colors
    Column(
        Modifier.clip(SecureXShapes.control).background(c.canvas).padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (packages.isEmpty()) {
            Icon(
                painterResource(R.drawable.network_ic_block),
                stringResource(
                    if (blocksSelection) {
                        R.string.firewall_no_blocked
                    } else {
                        R.string.network_repair_no_allowed
                    }
                ),
                Modifier.size(48.dp),
                tint = c.muted
            )
        }
        packages.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                pair.forEach { InstalledAppIcon(it, Modifier.size(28.dp)) }
            }
        }
    }
}

@Composable
internal fun NetworkAdditionalEntry(onAdditional: () -> Unit) {
    val c = SecureXTheme.colors
    SecureXCard(Modifier.clickable(role = Role.Button, onClick = onAdditional)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painterResource(SecureXIcons.Settings),
                null,
                Modifier.size(28.dp),
                tint = c.goldText
            )
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.network_additional_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.ink
                )
                Text(
                    stringResource(R.string.network_ref_optional_steps),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted
                )
            }
            NetworkBadge(stringResource(R.string.network_ref_diy))
            Icon(
                painterResource(SecureXIcons.ChevronForward),
                null,
                Modifier.size(20.dp),
                tint = c.muted
            )
        }
    }
}
