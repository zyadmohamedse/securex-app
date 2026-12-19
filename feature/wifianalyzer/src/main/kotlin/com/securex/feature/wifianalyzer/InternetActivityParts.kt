package com.securex.feature.wifianalyzer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSymbol
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.TrafficPeriod
import com.securex.core.domain.network.TrafficUsage

@Composable
internal fun TrafficHeading(
    title: String,
    period: TrafficPeriod,
    enabled: Boolean,
    onLoad: (TrafficPeriod) -> Unit
) {
    val c = SecureXTheme.colors
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth < 280.dp || LocalDensity.current.fontScale > 1.3f) {
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.ink)
                UsageRange(period, onLoad, enabled)
            }
        } else {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecureXSymbol(Art.drawable.sx_solar_apps)
                Text(
                    title,
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.ink
                )
                UsageRange(period, onLoad, enabled)
            }
        }
    }
}

@Composable
internal fun TrafficScope(usage: TrafficUsage.Available) {
    val network = if (usage.mobileIncluded) {
        R.string.traffic_scope_mobile
    } else {
        R.string.traffic_scope_wifi
    }
    val c = SecureXTheme.colors
    Text(stringResource(network), style = MaterialTheme.typography.bodySmall, color = c.muted)
    Text(
        stringResource(R.string.traffic_usage_delay),
        style = MaterialTheme.typography.bodySmall,
        color = c.muted
    )
}

@Composable
internal fun TrafficRecovery(
    usage: TrafficUsage?,
    onSettings: () -> Unit,
    settingsFailed: Boolean,
    onRefresh: () -> Unit
) {
    val c = SecureXTheme.colors
    if (usage == TrafficUsage.NeedsAccess) {
        Text(stringResource(R.string.traffic_access_scope), color = c.muted)
        if (settingsFailed) {
            Text(stringResource(R.string.traffic_settings_failed), color = c.amberText)
        }
        SecureXPrimaryButton(
            stringResource(R.string.traffic_access),
            onSettings,
            containerColor = c.gold,
            contentColor = c.onGold,
            icon = Art.drawable.sx_solar_key
        )
    } else {
        if (usage == TrafficUsage.Unavailable) {
            Text(stringResource(R.string.gallery_unavailable), color = c.muted)
        }
        SecureXSecondaryButton(stringResource(R.string.traffic_retry), onRefresh)
    }
}
