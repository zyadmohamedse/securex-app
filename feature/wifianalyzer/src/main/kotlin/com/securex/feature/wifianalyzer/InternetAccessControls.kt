package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus

/** Approval stays below the disclosure even in landscape or with enlarged text. */
@Composable
internal fun InternetAccessConsent(
    mode: FirewallMode,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val c = SecureXTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = SecureXShapes.card, color = c.paper, contentColor = c.ink) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecureXDevicePanel(
                    title = stringResource(R.string.firewall_start),
                    description = stringResource(R.string.access_vpn_conflict),
                    symbol = Art.drawable.sx_solar_shield_network
                )
                val effect = if (mode == FirewallMode.BLOCK_SELECTED) {
                    R.string.access_vpn_block
                } else {
                    R.string.access_vpn_allow
                }
                Text(stringResource(effect), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.access_vpn_scope),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    stringResource(R.string.access_vpn_local),
                    style = MaterialTheme.typography.bodyMedium
                )
                SecureXPrimaryButton(
                    stringResource(R.string.firewall_start),
                    onConfirm,
                    containerColor = c.gold,
                    contentColor = c.onGold
                )
                SecureXSecondaryButton(stringResource(R.string.firewall_cancel), onDismiss)
            }
        }
    }
}

@Composable
internal fun InternetAccessStatus(
    ui: InternetAccessState,
    firewall: FirewallState,
    onStop: (() -> Unit)?
) {
    val status = when (firewall.status) {
        FirewallStatus.STARTING -> R.string.firewall_starting
        FirewallStatus.ACTIVE -> R.string.firewall_active
        FirewallStatus.STOPPING -> R.string.access_stopping
        FirewallStatus.UPDATING -> R.string.firewall_changing
        FirewallStatus.FAILED -> R.string.access_failed
        FirewallStatus.OFF -> R.string.firewall_inactive
    }
    val help = when {
        ui.saving -> R.string.access_saving
        ui.saveFailed || firewall.configurationError -> R.string.access_save_error
        firewall.status == FirewallStatus.ACTIVE -> R.string.access_active
        firewall.status == FirewallStatus.FAILED -> R.string.firewall_failed
        firewall.status != FirewallStatus.OFF -> null
        ui.consentFailed -> R.string.access_retry_consent
        else -> R.string.access_off
    }
    val mode = if (firewall.mode == FirewallMode.BLOCK_SELECTED) {
        R.string.firewall_mode_block
    } else {
        R.string.firewall_mode_allow
    }
    SecureXDevicePanel(
        title = stringResource(status),
        description = help?.let { stringResource(it) },
        badge = if (ui.loaded && !ui.failed) {
            stringResource(
                R.string.access_saved,
                stringResource(mode),
                firewall.selectedPackages.size.toString()
            )
        } else {
            null
        },
        badgeIcon = Art.drawable.sx_solar_checklist,
        artwork = if (firewall.status ==
            FirewallStatus.ACTIVE
        ) {
            Art.drawable.sx_art_shield
        } else {
            null
        },
        symbol = Art.drawable.sx_solar_shield_network,
        tint = when (firewall.status) {
            FirewallStatus.ACTIVE -> ToolTint.CONFIRMED
            FirewallStatus.FAILED -> ToolTint.CONCERN
            else -> ToolTint.LINK
        }
    ) {
        if (onStop != null && firewall.status == FirewallStatus.ACTIVE) {
            SecureXSecondaryButton(stringResource(R.string.network_back_to_controls), onStop)
        }
    }
}

@Composable
internal fun InternetAccessActions(
    ui: InternetAccessState,
    active: Boolean,
    busy: Boolean,
    draft: Boolean,
    onUndo: () -> Unit,
    onSave: () -> Unit
) {
    val c = SecureXTheme.colors
    Column(
        Modifier.fillMaxWidth().background(c.paper).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (draft) {
            val message = when {
                ui.saving -> R.string.access_saving
                ui.saveFailed -> R.string.access_save_error
                active && !ui.canStart -> R.string.firewall_keep_one_blocked
                !ui.blocksSelection && ui.selection.isEmpty() -> R.string.access_allow_empty
                else -> R.string.access_draft
            }
            Text(
                stringResource(message),
                style = MaterialTheme.typography.bodySmall,
                color = if (ui.saveFailed) c.amberText else c.muted
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (draft) {
                TextButton(onClick = onUndo, enabled = !busy, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.network_rule_undo), color = c.ink)
                }
            }
            SecureXPrimaryButton(
                stringResource(R.string.firewall_save_rules),
                onClick = onSave,
                modifier = Modifier.weight(1.35f),
                containerColor = c.gold,
                contentColor = c.onGold,
                enabled = ui.loaded && !ui.failed && !busy && (!active || ui.canStart) && draft
            )
        }
    }
}
