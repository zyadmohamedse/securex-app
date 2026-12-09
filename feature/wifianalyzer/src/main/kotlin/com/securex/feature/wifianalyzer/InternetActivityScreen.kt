package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.domain.network.TrafficBytes
import com.securex.core.domain.network.TrafficPeriod
import com.securex.core.domain.network.TrafficUsage
import com.securex.core.ui.InstalledAppIcon
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthScaffold

@Composable
internal fun InternetActivityScreen(
    firewall: FirewallState,
    onBack: () -> Unit,
    onStop: (() -> Unit)? = null,
    traffic: NetworkTrafficUi = NetworkTrafficUi(),
    apps: List<FirewallApp> = emptyList(),
    appsReady: Boolean = false,
    appsFailed: Boolean = false,
    onRetryApps: () -> Unit = {},
    onLoadUsage: (TrafficPeriod) -> Unit = {},
    onUsageSettings: () -> Unit = {},
    usageSettingsFailed: Boolean = false,
    onAppActivity: (FirewallApp) -> Unit = {},
    onApps: () -> Unit
) {
    var details by rememberSaveable { mutableStateOf(false) }
    var history by rememberSaveable { mutableStateOf(false) }
    val c = SecureXTheme.colors
    HealthScaffold(title = stringResource(R.string.firewall_activity), onBack = onBack) {
        LiveTrafficCard(traffic.rate, traffic.rateUnavailable)
        TrafficOverview(
            traffic,
            appsReady,
            appsFailed,
            onRetryApps,
            onLoadUsage,
            onUsageSettings,
            usageSettingsFailed
        )
        val usage = traffic.usage as? TrafficUsage.Available
        if (usage != null) AppUsagePanel(usage, apps, onAppActivity)
        val blockedCount = compactPacketCount(firewall.discardedPackets)
        SecureXDisclosure(
            title = stringResource(R.string.network_ref_packets_rule),
            icon = SecureXIcons.Shield,
            compact = true,
            insetSurface = true,
            trailing = {
                Text(blockedCount, style = MaterialTheme.typography.titleMedium, color = c.ink)
            },
            expanded = details,
            onToggle = { details = !details },
            stateLabel = stringResource(
                if (details) HealthR.string.redesign_expanded else HealthR.string.redesign_collapsed
            )
        ) {
            Text(
                stringResource(
                    R.string.network_repair_exact_packets,
                    firewall.discardedPackets.toString()
                ),
                color = c.ink
            )
            Text(stringResource(R.string.firewall_activity_scope), color = c.muted)
            SecureXNavRow(
                icon = SecureXIcons.Shield,
                title = stringResource(R.string.firewall_manage),
                onClick = onApps
            )
            if (firewall.status == FirewallStatus.ACTIVE && onStop != null) {
                SecureXSecondaryButton(stringResource(R.string.firewall_stop), onStop)
            }
        }
        SecureXDisclosure(
            title = stringResource(R.string.activity_history),
            icon = SecureXIcons.List,
            compact = true,
            insetSurface = true,
            expanded = history,
            onToggle = { history = !history },
            stateLabel = stringResource(
                if (history) HealthR.string.redesign_expanded else HealthR.string.redesign_collapsed
            )
        ) {
            Text(stringResource(R.string.activity_history_scope), color = c.muted)
            if (usage != null) {
                Text(
                    stringResource(
                        if (usage.mobileIncluded) {
                            R.string.traffic_scope_mobile
                        } else {
                            R.string.traffic_scope_wifi
                        }
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted
                )
            }
        }
    }
}

@Composable
private fun TrafficOverview(
    ui: NetworkTrafficUi,
    appsReady: Boolean,
    appsFailed: Boolean,
    onRetryApps: () -> Unit,
    onLoad: (TrafficPeriod) -> Unit,
    onSettings: () -> Unit,
    settingsFailed: Boolean
) {
    val c = SecureXTheme.colors
    val usage = ui.usage as? TrafficUsage.Available
    var selected by rememberSaveable(ui.period, usage?.intervals?.firstOrNull()?.window) {
        mutableStateOf<Int?>(null)
    }
    val focused = selected?.let { usage?.intervals?.getOrNull(it) }
    val total = usage?.intervals?.mapNotNull { it.bytes }?.reduceOrNull(TrafficBytes::plus)
    SecureXCard(contentPadding = 11.dp, itemSpacing = 7.dp) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                stringResource(R.string.gallery_activity_title),
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                color = c.ink
            )
            UsageRange(ui.period, onLoad, enabled = appsReady && !appsFailed)
        }
        when {
            appsFailed -> SecureXSecondaryButton(
                stringResource(R.string.firewall_retry),
                onRetryApps
            )

            ui.loading || !appsReady -> Text(
                stringResource(R.string.traffic_reading),
                color = c.muted
            )

            ui.usage == TrafficUsage.NeedsAccess -> {
                Text(stringResource(R.string.traffic_access_scope), color = c.muted)
                SecureXPrimaryButton(stringResource(R.string.traffic_access), onSettings)
                if (settingsFailed) {
                    Text(
                        stringResource(R.string.traffic_settings_failed),
                        color = c.amberText
                    )
                }
            }

            usage == null -> {
                if (ui.usage ==
                    TrafficUsage.Unavailable
                ) {
                    Text(stringResource(R.string.gallery_unavailable), color = c.muted)
                }
                SecureXSecondaryButton(stringResource(R.string.traffic_retry), {
                    onLoad(ui.period)
                })
            }

            else -> {
                TrafficByteTiles(if (focused != null) focused.bytes else total)
                Text(
                    stringResource(R.string.traffic_usage_delay),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted
                )
                if (focused != null) {
                    Text(
                        trafficWindowLabel(focused.window),
                        style = MaterialTheme.typography.labelMedium,
                        color = c.muted
                    )
                }
                if (total != null) {
                    TrafficPeriodChart(usage.intervals, selected) { index ->
                        selected =
                            index.takeUnless { it == selected }
                    }
                } else {
                    Text(
                        stringResource(R.string.traffic_period_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.muted
                    )
                }
            }
        }
    }
}

@Composable
private fun AppUsagePanel(
    usage: TrafficUsage.Available,
    apps: List<FirewallApp>,
    onApp: (FirewallApp) -> Unit
) {
    val c = SecureXTheme.colors
    SecureXCard(contentPadding = 10.dp, itemSpacing = 5.dp) {
        Text(
            stringResource(R.string.traffic_apps_title),
            style = MaterialTheme.typography.titleMedium,
            color = c.ink
        )
        val byPackage = apps.associateBy { it.packageName }
        val ranked = usage.apps.filter { it.bytes.received > 0 || it.bytes.sent > 0 }
            .sortedByDescending { it.bytes.received + it.bytes.sent }.take(3)
        if (ranked.isEmpty()) Text(stringResource(R.string.traffic_no_activity), color = c.muted)
        val topBytes = ranked.firstOrNull()?.bytes?.let { it.received + it.sent } ?: 1L
        val magnitude = Math.pow(10.0, kotlin.math.floor(kotlin.math.log10(topBytes.toDouble())))
        val barLimit = kotlin.math.ceil(topBytes / magnitude) * magnitude
        Column {
            ranked.forEachIndexed { index, total ->
                val group = total.packages.mapNotNull(byPackage::get)
                val app = group.firstOrNull() ?: return@forEachIndexed
                val bytes = total.bytes.received + total.bytes.sent
                val fraction = (bytes / barLimit).toFloat().coerceIn(0f, 1f)
                if (index > 0) SecureXListDivider()
                val large = LocalDensity.current.fontScale > 1.3f
                Row(
                    Modifier.fillMaxWidth().clickable(role = Role.Button) {
                        onApp(app)
                    }.heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    InstalledAppIcon(app.packageName, Modifier.size(27.dp))
                    Text(
                        group.joinToString {
                            it.label
                        },
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        color = c.ink
                    )
                    if (!large) {
                        Box(
                            Modifier.weight(1.25f).height(8.dp).background(c.line, CircleShape),
                            contentAlignment = AbsoluteAlignment.CenterLeft
                        ) {
                            Box(
                                Modifier.fillMaxWidth(
                                    fraction
                                ).height(8.dp).background(c.gold, CircleShape)
                            )
                        }
                    }
                    Text(
                        trafficBytesLabel(bytes),
                        Modifier.widthIn(min = 54.dp),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            textDirection = TextDirection.Ltr
                        ),
                        color = c.ink
                    )
                }
            }
        }
    }
}

@Composable
internal fun UsageRange(
    period: TrafficPeriod,
    onLoad: (TrafficPeriod) -> Unit,
    enabled: Boolean = true
) {
    val colors = SecureXTheme.colors
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        Row(
            Modifier.clickable(enabled = enabled, role = Role.Button) {
                expanded = true
            }.heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier.background(colors.line.copy(alpha = .22f), SecureXShapes.control)
                    .border(
                        1.dp,
                        colors.line,
                        SecureXShapes.control
                    ).padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val label = period.label
                Text(
                    stringResource(label),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.ink
                )
                Icon(
                    painterResource(SecureXIcons.ChevronForward),
                    null,
                    Modifier.size(14.dp).rotate(
                        if (androidx.compose.ui.platform.LocalLayoutDirection.current ==
                            androidx.compose.ui.unit.LayoutDirection.Rtl
                        ) {
                            -90f
                        } else {
                            90f
                        }
                    ),
                    tint = colors.muted
                )
            }
        }
        DropdownMenu(expanded, { expanded = false }) {
            for (option in TrafficPeriod.entries) {
                DropdownMenuItem(text = { Text(stringResource(option.label)) }, onClick = {
                    expanded = false
                    onLoad(option)
                })
            }
            DropdownMenuItem(text = { Text(stringResource(R.string.traffic_retry)) }, onClick = {
                expanded = false
                onLoad(period)
            })
        }
    }
}
