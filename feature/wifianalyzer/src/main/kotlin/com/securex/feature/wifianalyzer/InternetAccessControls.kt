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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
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
        firewall.status == FirewallStatus.FAILED -> R.string.firewall_failed
        firewall.status != FirewallStatus.OFF -> null
        ui.consentFailed -> R.string.access_retry_consent
        else -> null
    }
    val mode = if (firewall.mode == FirewallMode.BLOCK_SELECTED) {
        R.string.firewall_mode_block
    } else {
        R.string.firewall_mode_allow
    }
    val stopLink = onStop != null && firewall.status == FirewallStatus.ACTIVE &&
        (ui.failed || !ui.loaded || ui.canSave(firewall))
    val supporting = buildList {
        if (ui.loaded && !ui.failed) {
            add(
                stringResource(
                    R.string.access_saved,
                    stringResource(mode),
                    firewall.selectedPackages.size.toString()
                )
            )
        }
        if (stopLink) {
            add(stringResource(R.string.access_stop_link))
        } else if (help != null) {
            add(stringResource(help))
        }
    }
    SecureXNavRow(
        icon = Art.drawable.sx_solar_shield_network,
        title = stringResource(status),
        supporting = supporting.joinToString("\n").ifBlank { null },
        onClick = if (stopLink) onStop else null,
        compact = true,
        tone = when (firewall.status) {
            FirewallStatus.ACTIVE -> Tone.POSITIVE
            FirewallStatus.FAILED -> Tone.CAUTION
            else -> Tone.INFO
        }
    )
}

@Composable
internal fun InternetAccessActions(
    ui: InternetAccessState,
    firewall: FirewallState,
    busy: Boolean,
    onUndo: () -> Unit,
    onSave: () -> Unit,
    onOverview: (() -> Unit)?,
    showApps: (InternetAppFilter) -> Unit
) {
    val c = SecureXTheme.colors
    val draft = ui.hasDraft(firewall)
    val active = firewall.status == FirewallStatus.ACTIVE
    val stopFirst = active && (!ui.canStart || ui.mode != firewall.mode)
    val message = when {
        ui.saving -> R.string.access_saving
        firewall.status == FirewallStatus.UPDATING -> R.string.firewall_changing
        firewall.status == FirewallStatus.STOPPING -> R.string.access_stopping
        firewall.status == FirewallStatus.STARTING -> R.string.firewall_starting
        stopFirst -> R.string.access_stop_first
        ui.saveFailed || firewall.configurationError -> R.string.access_save_error
        !ui.blocksSelection && ui.selection.isEmpty() -> R.string.access_allow_empty
        draft && active -> R.string.access_apply_now
        draft -> R.string.access_save_off
        active -> R.string.firewall_active
        firewall.status == FirewallStatus.FAILED -> R.string.access_failed
        ui.canStart -> R.string.access_saved_off
        else -> null
    }
    Column(
        Modifier.fillMaxWidth().background(c.paper).padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (ui.selection.isNotEmpty() && !busy) {
                val reviewing = ui.filter == ui.selectedFilter && ui.query.isEmpty()
                TextButton(
                    onClick = {
                        showApps(if (reviewing) InternetAppFilter.ALL else ui.selectedFilter)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (reviewing) {
                            stringResource(R.string.access_show_all)
                        } else {
                            stringResource(R.string.access_review, ui.selection.size.toString())
                        },
                        color = c.blueText
                    )
                }
            }
            if (message != null) {
                Text(
                    stringResource(message),
                    modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (stopFirst || ui.saveFailed || firewall.configurationError) {
                        c.amberText
                    } else {
                        c.ink
                    }
                )
            }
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
            when {
                draft && !stopFirst -> SecureXPrimaryButton(
                    stringResource(R.string.firewall_save_rules),
                    onClick = onSave,
                    modifier = Modifier.weight(1.35f),
                    containerColor = c.gold,
                    contentColor = c.onGold,
                    enabled = ui.canSave(firewall)
                )

                busy -> Unit

                active && onOverview != null -> SecureXSecondaryButton(
                    stringResource(R.string.access_stop_link),
                    onOverview
                )

                !ui.canStart -> SecureXSecondaryButton(
                    stringResource(R.string.firewall_choose_blocked),
                    onClick = { showApps(InternetAppFilter.ALL) }
                )

                onOverview != null -> SecureXPrimaryButton(
                    stringResource(R.string.access_start_link),
                    onClick = onOverview,
                    containerColor = c.gold,
                    contentColor = c.onGold
                )

                else -> Unit
            }
        }
    }
}
