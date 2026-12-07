package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.BlockedHistory
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.TrafficPeriod
import com.securex.core.domain.network.TrafficUsage
import com.securex.core.ui.InstalledAppIcon
import com.securex.core.ui.R as UiR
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
    actionFailed: Boolean = false,
    onRange: (TrafficPeriod) -> Unit = {},
    onBlock: () -> Unit
) {
    val c = SecureXTheme.colors
    val usage = traffic.usage as? TrafficUsage.Available
    val total = usage?.apps?.firstOrNull { app.packageName in it.packages }
    var showUsage by rememberSaveable { mutableStateOf(true) }
    var details by rememberSaveable { mutableStateOf(false) }
    SecureXPage(
        stringResource(
            R.string.traffic_app_title,
            app.label
        ),
        back,
        itemSpacing = 8.dp,
        footer = {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                SecureXPrimaryButton(
                    stringResource(
                        if (isBlocked) R.string.traffic_app_blocked else R.string.traffic_block_app
                    ),
                    onBlock,
                    enabled = blockEnabled && !isBlocked,
                    containerColor = c.ink,
                    contentColor = c.paper,
                    icon = com.securex.core.designsystem.icon.SecureXIcons.Shield
                )
            }
        }
    ) {
        SecureXCard(contentPadding = 12.dp, itemSpacing = 10.dp) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InstalledAppIcon(app.packageName, Modifier.size(40.dp))
                Text(
                    app.label,
                    Modifier.weight(1f),
                    color = c.ink,
                    style = MaterialTheme.typography.titleLarge
                )
                UsageRange(traffic.period, onRange)
            }
            TrafficByteTiles(total?.bytes)
            if (total != null && total.packages.size > 1) {
                Text(
                    stringResource(R.string.traffic_scope_shared),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted
                )
            }
            NetworkChoicePair(showUsage, R.string.traffic_app_usage, R.string.network_ref_blocked) {
                showUsage =
                    it
            }
            if (showUsage) {
                val points = total?.intervals.orEmpty()
                if (points.any { it.bytes != null }) {
                    var selected by remember(app.packageName, traffic.period, points) {
                        mutableStateOf<Int?>(null)
                    }
                    val focused = selected?.let(points::get)
                    if (focused != null) {
                        Text(
                            trafficWindowLabel(focused.window),
                            color = c.muted,
                            style = MaterialTheme.typography.labelMedium
                        )
                        TrafficByteTiles(focused.bytes)
                    }
                    TrafficPeriodChart(points, selected) { index ->
                        selected =
                            index.takeUnless { it == selected }
                    }
                } else if (usage != null) {
                    Text(
                        stringResource(R.string.traffic_period_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted
                    )
                }
            } else if (isBlocked) {
                BlockedAttemptsPanel(app.packageName, blocked)
            } else {
                Text(
                    stringResource(R.string.traffic_enable_block_history),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted
                )
            }
        }
        com.securex.core.designsystem.component.SecureXDisclosure(
            title = stringResource(R.string.traffic_connection_details),
            expanded = details,
            onToggle = {
                details =
                    !details
            },
            compact = true,
            insetSurface = true,
            stateLabel = stringResource(
                if (details) {
                    UiR.string.redesign_expanded
                } else {
                    UiR.string.redesign_collapsed
                }
            )
        ) {
            Text(stringResource(R.string.traffic_scope_shared), color = c.muted)
            Text(stringResource(R.string.measure_blocked_scope), color = c.muted)
        }
        if (traffic.usage == TrafficUsage.NeedsAccess) {
            Text(stringResource(R.string.traffic_access_scope), color = c.muted)
            SecureXSecondaryButton(stringResource(R.string.traffic_access), onUsageSettings)
            if (usageSettingsFailed) {
                Text(
                    stringResource(R.string.traffic_settings_failed),
                    color = c.amberText
                )
            }
        } else if (usage == null) {
            SecureXSecondaryButton(
                stringResource(
                    if (traffic.loading) R.string.traffic_reading else R.string.traffic_retry
                ),
                onRefresh,
                enabled = !traffic.loading
            )
        }
        if (actionFailed) Text(stringResource(R.string.traffic_block_failed), color = c.amberText)
    }
}

@Composable
private fun BlockedAttemptsPanel(packageName: String, blocked: () -> Flow<BlockedHistory>) {
    val c = SecureXTheme.colors
    var watching by remember(packageName) { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { watching = false }
    Text(
        stringResource(R.string.traffic_blocked_session),
        color = c.muted,
        style = MaterialTheme.typography.bodySmall
    )
    if (!watching) {
        SecureXSecondaryButton(stringResource(R.string.measure_blocked_start), { watching = true })
        return
    }
    val flow = remember(packageName) { blocked() }
    val history by flow.collectAsState(initial = null)
    when (val current = history) {
        null -> Text(stringResource(R.string.traffic_reading), color = c.muted)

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
                            Text(
                                stringResource(R.string.traffic_blocked_badge),
                                Modifier.background(
                                    c.amberSoft,
                                    CircleShape
                                ).padding(horizontal = 8.dp, vertical = 5.dp),
                                color = c.amberText,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
    SecureXSecondaryButton(stringResource(R.string.measure_blocked_stop), { watching = false })
}
