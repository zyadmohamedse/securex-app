package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDateTime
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
        itemSpacing = 11.dp
    ) {
        val panel = Modifier.fillMaxWidth().clip(SecureXShapes.card).background(c.paper)
            .border(1.dp, c.line, SecureXShapes.card)
        Column(panel.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!state.failed && result.tone == Tone.POSITIVE &&
                            link.encryption == R.string.network_link_wpa3
                        ) {
                            Box(
                                Modifier.size(23.dp).background(c.greenText, CircleShape),
                                Alignment.Center
                            ) {
                                Icon(
                                    painterResource(SecureXIcons.Check),
                                    null,
                                    Modifier.size(16.dp),
                                    tint = c.paper
                                )
                            }
                        }
                        Text(
                            stringResource(
                                if (state.failed) R.string.network_scan_failed else result.title
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = c.ink
                        )
                    }
                    state.snapshot?.checkedAtMillis?.let { time ->
                        TextButton(onClick = onLatest) {
                            Text(
                                stringResource(
                                    com.securex.core.ui.R.string.health_checked_at,
                                    secureXDateTime(time, short = true)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = c.muted
                            )
                        }
                    }
                }
                VerticalDivider(Modifier.size(width = 1.dp, height = 64.dp), color = c.line)
                Icon(
                    painterResource(R.drawable.network_ic_wifi_bold),
                    null,
                    Modifier.size(79.dp)
                        .background(c.navActive, SecureXShapes.control).padding(14.dp),
                    tint = c.onGold
                )
            }
            val missing = stringResource(R.string.network_link_unavailable)
            val facts = listOf(
                R.string.network_link_name to (link.name ?: missing),
                R.string.network_link_band to (link.band ?: missing),
                R.string.network_link_encryption to
                    (link.encryption?.let { stringResource(it) } ?: missing)
            )
            if (largeText) {
                facts.forEach { (label, value) -> NetworkLinkFact(label, value) }
            } else {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    facts.forEachIndexed { index, (label, value) ->
                        if (index > 0) VerticalDivider(Modifier.fillMaxHeight(), color = c.line)
                        Box(Modifier.weight(1f), Alignment.Center) {
                            NetworkLinkFact(label, value)
                        }
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onScan,
                modifier = Modifier.weight(1.7f).heightIn(min = 54.dp),
                shape = SecureXShapes.control,
                colors = ButtonDefaults.buttonColors(
                    containerColor = c.gold,
                    contentColor = c.onGold
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(painterResource(SecureXIcons.Scan), null, Modifier.size(27.dp))
                    Text(
                        stringResource(R.string.network_scan_start),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }
            TextButton(onClick = onScanOptions, modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.network_hub_options),
                    color = c.ink,
                    style = MaterialTheme.typography.labelLarge.copy(
                        textDecoration = TextDecoration.Underline
                    )
                )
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
                    if (changing) {
                        R.string.network_ref_protection_working
                    } else {
                        R.string.network_hub_blocking
                    }
                ),
                stringResource(
                    when {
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
                    if (firewall.mode ==
                        FirewallMode.BLOCK_SELECTED
                    ) {
                        R.string.firewall_blocked_count
                    } else {
                        R.string.network_ref_allowed_count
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
                        stringResource(R.string.gallery_activity_title),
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
                R.drawable.network_ic_laptop,
                R.string.discovery_title,
                onClick = onDevices
            )
            SecureXListDivider()
            GalleryToolRow(
                R.drawable.network_ic_tool,
                R.string.network_tools_title,
                onClick = onTools
            )
        }
    }
}

@Composable
private fun NetworkLinkFact(label: Int, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(3.dp)) {
        Text(
            value,
            style = MaterialTheme.typography.titleSmall.copy(textDirection = TextDirection.Content),
            textAlign = TextAlign.Center,
            color = SecureXTheme.colors.ink
        )
        Text(
            stringResource(label),
            style = MaterialTheme.typography.bodySmall,
            color = SecureXTheme.colors.muted
        )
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
