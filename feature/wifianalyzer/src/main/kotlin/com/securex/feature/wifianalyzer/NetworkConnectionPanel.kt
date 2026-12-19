package com.securex.feature.wifianalyzer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.failureMessageRes

@Composable
internal fun NetworkConnectionPanel(
    link: NetworkLinkDetails,
    state: HealthUiState,
    session: NetworkTestSession,
    onScan: () -> Unit,
    onOptions: () -> Unit
) {
    val colors = SecureXTheme.colors
    val busy = state.busy || session.busy
    val hasWifi = link.name != null || link.band != null || link.encryption != null
    val missing = stringResource(R.string.network_link_unavailable)
    val details = if (hasWifi) {
        listOf(
            link.band ?: stringResource(R.string.network_missing_band),
            link.encryption?.let { stringResource(it) }
                ?: stringResource(R.string.network_missing_encryption)
        ).joinToString("  ·  ") { "\u2068$it\u2069" }
    } else {
        null
    }
    SecureXDevicePanel(
        title = if (hasWifi) {
            link.name?.let { "\u2068$it\u2069" }
                ?: stringResource(R.string.network_link_name) + " · " + missing
        } else {
            stringResource(R.string.network_no_live_details)
        },
        badge = stringResource(
            if (hasWifi) R.string.network_connected_now else R.string.network_live_heading
        ),
        badgeIcon = Art.drawable.sx_solar_network_selected,
        description = details,
        artwork = Art.drawable.sx_art_router
    ) {
        Text(
            stringResource(HealthR.string.verify_scope),
            style = MaterialTheme.typography.bodySmall,
            color = illustrationColors.supporting
        )
        SecureXPrimaryButton(
            text = stringResource(
                when {
                    busy -> R.string.network_scan_working
                    state.loading -> R.string.network_scan_loading
                    else -> R.string.network_scan_start
                }
            ),
            onClick = onScan,
            enabled = !busy && !state.loading,
            containerColor = colors.gold,
            contentColor = colors.onGold,
            icon = SecureXIcons.Scan
        )
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                stringResource(session.optionsLabel),
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = illustrationColors.metadata
            )
            TextButton(onClick = onOptions, enabled = !busy) {
                Icon(
                    painterResource(Art.drawable.sx_solar_tuning),
                    null,
                    Modifier.size(18.dp),
                    tint = illustrationColors.highlight
                )
                Text(
                    stringResource(R.string.network_hub_options),
                    color = illustrationColors.highlight
                )
            }
        }
    }
}

internal val NetworkTestSession.optionsLabel: Int
    get() = when {
        consented && routerAuthorized -> R.string.network_selected_both
        consented -> R.string.network_selected_https
        routerAuthorized -> R.string.network_selected_router
        else -> R.string.gallery_basic
    }

@Composable
internal fun NetworkSavedReading(state: HealthUiState, onLatest: () -> Unit) {
    val result = state.networkMessage()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (state.failed) {
            SecureXNavRow(
                icon = SecureXIcons.Alert,
                title = stringResource(R.string.network_scan_failed),
                supporting = stringResource(state.failureMessageRes),
                tone = Tone.CAUTION,
                onClick = onLatest
            )
        }
        state.snapshot?.checkedAtMillis?.let { time ->
            SecureXNavRow(
                icon = SecureXIcons.History,
                title = stringResource(R.string.network_saved_heading),
                supporting = "\u2066${secureXDateTime(time, short = true)}\u2069 · " +
                    stringResource(result.title),
                tone = if (state.failed || state.busy) Tone.NEUTRAL else result.tone,
                onClick = onLatest,
                compact = true
            )
        }
    }
}
