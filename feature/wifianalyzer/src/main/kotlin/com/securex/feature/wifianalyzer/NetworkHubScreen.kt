package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.designsystem.component.SecureXPage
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
    link: NetworkLinkDetails = rememberNetworkLinkDetails().value
) {
    val c = SecureXTheme.colors
    val result = state.networkMessage()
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
        itemSpacing = 10.dp,
        footer = {
            Row(
                Modifier.fillMaxWidth().background(c.canvas).padding(horizontal = 20.dp, vertical = 8.dp)
                    .height(IntrinsicSize.Min)
                    .clip(SecureXShapes.control).background(c.gold),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecureXPrimaryButton(
                    stringResource(R.string.network_scan_start),
                    onScan,
                    modifier = Modifier.weight(2f),
                    containerColor = c.gold,
                    contentColor = c.onGold
                )
                VerticalDivider(
                    Modifier.fillMaxHeight().padding(vertical = 12.dp),
                    color = c.onGold.copy(alpha = .32f)
                )
                TextButton(onClick = onScanOptions, modifier = Modifier.weight(1f)) {
                    if (largeText) {
                        Icon(
                            painterResource(SecureXIcons.Settings),
                            contentDescription = stringResource(R.string.network_hub_options),
                            tint = c.onGold
                        )
                    } else {
                        Text(stringResource(R.string.network_hub_options), color = c.onGold)
                    }
                }
            }
        }
    ) {
        val summary: @Composable (Modifier) -> Unit = { modifier ->
            Column(
                modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NetworkScanMark(
                    82.dp,
                    working = session.busy,
                    warning = result.tone == Tone.CAUTION,
                    overview = true
                )
                Text(
                    stringResource(if (state.failed) R.string.network_scan_failed else result.title),
                    style = MaterialTheme.typography.titleLarge,
                    color = c.ink,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                if (state.snapshot != null) {
                    TextButton(onClick = onLatest) {
                        Text(stringResource(R.string.network_hub_view_result), color = c.goldText)
                    }
                }
            }
        }
        val facts: @Composable (Modifier) -> Unit = { modifier ->
            Column(
                modifier.background(c.canvas).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
            ) {
                val unavailable = stringResource(R.string.network_link_unavailable)
                NetworkLinkFact(R.string.network_link_name, link.name ?: unavailable)
                HorizontalDivider(color = c.line)
                NetworkLinkFact(R.string.network_link_band, link.band ?: unavailable)
                HorizontalDivider(color = c.line)
                NetworkLinkFact(
                    R.string.network_link_encryption,
                    link.encryption?.let { stringResource(it) } ?: unavailable
                )
                val explanation = when (link.encryption) {
                    R.string.network_link_open -> R.string.network_link_open_explanation
                    R.string.network_link_wep -> R.string.network_link_wep_explanation
                    R.string.network_link_owe -> R.string.network_link_owe_explanation
                    R.string.network_link_personal, R.string.network_link_enterprise ->
                        R.string.network_link_generic_explanation
                    R.string.network_link_wpa3 -> R.string.network_link_wpa3_explanation
                    else -> null
                }
                if (explanation != null) {
                    Text(
                        stringResource(explanation),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted
                    )
                }
            }
        }
        val panel = Modifier.fillMaxWidth().clip(SecureXShapes.card).background(c.paper)
            .border(1.dp, c.line, SecureXShapes.card)
        if (largeText) {
            Column(panel) {
                summary(Modifier.fillMaxWidth())
                HorizontalDivider(color = c.line)
                facts(Modifier.fillMaxWidth())
            }
        } else {
            Row(panel.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                summary(Modifier.weight(1.2f))
                VerticalDivider(Modifier.fillMaxHeight(), color = c.line)
                facts(Modifier.weight(1f).fillMaxHeight())
            }
        }
        NetworkActionFindings(state, state.busy || session.busy, onSettings, onIssue)
        if (state.snapshot != null && !state.failed && !state.busy && !session.busy) {
            NetworkDirectActions(state, session, onSettings, onAdditional)
        }
        if (firewallConsentFailed) {
            SecureXNote(SecureXIcons.Alert, stringResource(R.string.firewall_failed))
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
                    if (changing) R.string.network_ref_protection_working else R.string.network_hub_blocking
                ),
                stringResource(if (active) R.string.firewall_active else R.string.firewall_inactive),
                onChange = { if (it) onEnable() else onStop() }
            )
            SecureXListDivider()
            SecureXNavRow(
                icon = SecureXIcons.Apps,
                title = stringResource(R.string.network_ref_manage_apps),
                supporting = stringResource(
                    if (firewall.mode == FirewallMode.BLOCK_SELECTED) R.string.firewall_blocked_count
                    else R.string.network_ref_allowed_count,
                    firewall.selectedPackages.size.toString()
                ),
                onClick = onApps
            )
        }
        SecureXNavRow(
            icon = R.drawable.network_ic_block,
            title = stringResource(R.string.network_ref_show_activity),
            supporting = stringResource(
                R.string.network_hub_packet_count,
                compactPacketCount(firewall.discardedPackets)
            ),
            onClick = onActivity
        )
        if (settingsFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(com.securex.core.ui.R.string.health_settings_failed)
            )
        }
        SecureXNavRow(
            icon = SecureXIcons.Settings,
            title = stringResource(R.string.network_tools_title),
            onClick = onTools
        )
    }
}

@Composable
private fun NetworkLinkFact(label: Int, value: String) {
    Column {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.bodySmall,
            color = SecureXTheme.colors.muted
        )
        Text(
            value,
            style = MaterialTheme.typography.titleSmall.copy(textDirection = TextDirection.Content),
            color = SecureXTheme.colors.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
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
