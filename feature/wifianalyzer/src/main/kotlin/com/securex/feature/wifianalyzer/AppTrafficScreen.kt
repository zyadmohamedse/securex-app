package com.securex.feature.wifianalyzer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.AppTrafficTotal
import com.securex.core.domain.network.BlockedHistory
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.TrafficPeriod
import com.securex.core.domain.network.TrafficUsage
import kotlinx.coroutines.flow.Flow

@Composable
internal fun AppTrafficScreen(
    app: FirewallApp,
    traffic: NetworkTrafficUi,
    back: () -> Unit,
    onRefresh: () -> Unit,
    onUsageSettings: () -> Unit,
    usageSettingsFailed: Boolean,
    blocked: () -> Flow<BlockedHistory>,
    isBlocked: Boolean = false,
    blockEnabled: Boolean = true,
    hasDraft: Boolean = false,
    actionFailed: Boolean = false,
    onRange: (TrafficPeriod) -> Unit = {},
    consentFailed: Boolean = false,
    onBlock: () -> Unit
) {
    val c = SecureXTheme.colors
    val usage = traffic.usage as? TrafficUsage.Available
    val total = usage?.apps?.firstOrNull { app.packageName in it.packages }
    var showUsage by rememberSaveable { mutableStateOf(true) }
    SecureXPage(
        stringResource(R.string.traffic_app_title, app.label),
        back,
        itemSpacing = 8.dp,
        footer = {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                SecureXPrimaryButton(
                    stringResource(
                        if (isBlocked) R.string.traffic_app_blocked else R.string.traffic_block_app
                    ),
                    onBlock,
                    enabled = blockEnabled && !isBlocked && !hasDraft,
                    containerColor = c.ink,
                    contentColor = c.paper,
                    icon = Art.drawable.sx_solar_shield_network
                )
            }
        }
    ) {
        SecureXDevicePanel(
            title = stringResource(R.string.network_hub_blocking),
            description = stringResource(
                when {
                    hasDraft -> R.string.network_draft_hint
                    consentFailed -> R.string.access_retry_consent
                    actionFailed -> R.string.traffic_block_failed
                    isBlocked -> R.string.traffic_app_blocked
                    else -> R.string.access_volume
                }
            ),
            symbol = Art.drawable.sx_solar_shield_network
        )
        NetworkChoicePair(showUsage, R.string.traffic_app_usage, R.string.network_ref_blocked) {
            showUsage = it
        }
        SecureXCard(contentPadding = 14.dp, itemSpacing = 10.dp) {
            if (showUsage) {
                TrafficHeading(
                    stringResource(R.string.access_usage),
                    traffic.period,
                    enabled = !traffic.loading,
                    onLoad = onRange
                )
                when {
                    traffic.loading -> Text(
                        stringResource(R.string.traffic_reading),
                        color = c.muted
                    )

                    usage == null -> TrafficRecovery(
                        traffic.usage,
                        onUsageSettings,
                        usageSettingsFailed,
                        onRefresh
                    )

                    else -> {
                        AppUsageChart(total)
                        TrafficScope(usage)
                    }
                }
            } else if (isBlocked) {
                BlockedAttemptsPanel(app.packageName, blocked)
            } else {
                Text(
                    stringResource(R.string.access_inactive_watch),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted
                )
            }
        }
        if (!isBlocked && !hasDraft) {
            Text(
                stringResource(R.string.access_optional),
                color = c.muted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun AppUsageChart(total: AppTrafficTotal?) {
    val c = SecureXTheme.colors
    if (total == null) {
        Text(stringResource(R.string.traffic_period_empty), color = c.muted)
        return
    }
    val points = total.intervals
    var selected by remember(points) { mutableStateOf<Int?>(null) }
    val focused = selected?.let(points::getOrNull)
    if (focused != null) {
        Text(
            trafficWindowLabel(focused.window),
            color = c.ink,
            style = MaterialTheme.typography.labelLarge
        )
    }
    TrafficByteTiles(if (focused == null) total.bytes else focused.bytes)
    if (total.packages.size > 1) {
        Text(
            stringResource(R.string.traffic_scope_shared),
            style = MaterialTheme.typography.bodySmall,
            color = c.muted
        )
    }
    if (points.any { it.bytes != null }) {
        TrafficPeriodChart(points, selected) { index ->
            selected = index.takeUnless { it == selected }
        }
    }
}

@Composable
private fun BlockedAttemptsPanel(packageName: String, blocked: () -> Flow<BlockedHistory>) {
    val c = SecureXTheme.colors
    var watching by remember(packageName) { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { watching = false }
    Text(
        stringResource(R.string.measure_blocked_scope),
        color = c.muted,
        style = MaterialTheme.typography.bodySmall
    )
    Text(
        stringResource(R.string.access_observe),
        color = c.muted,
        style = MaterialTheme.typography.bodySmall
    )
    if (!watching) {
        SecureXSecondaryButton(stringResource(R.string.measure_blocked_start), { watching = true })
        return
    }
    SecureXSecondaryButton(stringResource(R.string.measure_blocked_stop), { watching = false })
    val flow = remember(packageName) { blocked() }
    val history by flow.collectAsState(initial = null)
    when (val current = history) {
        null -> Text(stringResource(R.string.traffic_blocked_session), color = c.muted)

        BlockedHistory.Unavailable -> Text(
            stringResource(R.string.measure_blocked_unavailable),
            color = c.muted
        )

        is BlockedHistory.Watching -> {
            if (current.recent.isEmpty()) {
                Text(
                    stringResource(R.string.measure_blocked_empty),
                    color = c.muted
                )
            }
            if (current.recent.isNotEmpty()) {
                SecureXListGroup {
                    current.recent.forEachIndexed { index, entry ->
                        if (index > 0) SecureXListDivider()
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painterResource(SecureXIcons.Globe),
                                null,
                                Modifier.size(21.dp),
                                tint = c.ink
                            )
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                val host = if (':' in
                                    entry.destination
                                ) {
                                    "[${entry.destination}]"
                                } else {
                                    entry.destination
                                }
                                Text(
                                    "\u2066$host:${entry.port}\u2069",
                                    color = c.ink,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                val time = trafficClock(entry.observedAtMillis)
                                Text(
                                    stringResource(
                                        R.string.measure_blocked_protocol,
                                        entry.protocol.name,
                                        time
                                    ),
                                    color = c.muted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
