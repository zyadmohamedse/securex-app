package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXLazyPage
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.ui.InstalledAppIcon

/** Rule editor for draft selections and explicit saves. */
@Composable
internal fun InternetAccessScreen(
    ui: InternetAccessState,
    firewall: FirewallState,
    onBack: () -> Unit,
    onSelect: (String, Boolean) -> Unit,
    onQuery: (String) -> Unit,
    onMore: () -> Unit,
    onReload: () -> Unit,
    onSave: () -> Unit,
    onFilter: (InternetAppFilter) -> Unit = {},
    onModeChange: () -> Unit = {}
) {
    val c = SecureXTheme.colors
    val active =
        firewall.status == FirewallStatus.ACTIVE || firewall.status == FirewallStatus.UPDATING
    val busy =
        firewall.status == FirewallStatus.STARTING || firewall.status == FirewallStatus.STOPPING ||
            firewall.status == FirewallStatus.UPDATING || ui.saving
    Column(Modifier.fillMaxSize().background(c.canvas)) {
        Box(Modifier.weight(1f)) {
            SecureXLazyPage(
                title = stringResource(R.string.network_ref_manage_apps),
                onBack = onBack,
                quietBack = true,
                itemSpacing = 0.dp
            ) {
                item(key = "mode") {
                    Column(
                        Modifier.padding(bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val statusColor = if (active) c.greenText else c.muted
                        Row(
                            Modifier.fillMaxWidth().background(
                                if (active) c.mint else c.line.copy(alpha = .38f),
                                SecureXShapes.control
                            )
                                .border(
                                    1.dp,
                                    if (active) c.greenText.copy(alpha = .35f) else c.line,
                                    SecureXShapes.control
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(painterResource(SecureXIcons.Shield), null, tint = statusColor)
                            val label = when (firewall.status) {
                                FirewallStatus.ACTIVE -> R.string.firewall_active

                                FirewallStatus.STARTING -> R.string.firewall_starting

                                FirewallStatus.UPDATING, FirewallStatus.STOPPING -> {
                                    R.string.firewall_changing
                                }

                                FirewallStatus.OFF, FirewallStatus.FAILED -> {
                                    R.string.firewall_inactive
                                }
                            }
                            Text(
                                stringResource(label),
                                color = statusColor,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth().selectableGroup().border(
                                1.dp,
                                c.line,
                                SecureXShapes.control
                            )
                        ) {
                            for (blocksSelection in listOf(true, false)) {
                                val selected = ui.blocksSelection == blocksSelection
                                Row(
                                    Modifier.weight(1f).clip(SecureXShapes.control)
                                        .background(if (selected) c.gold else c.paper).selectable(
                                            selected = selected,
                                            enabled =
                                                !active && !busy && ui.loaded && !ui.failed,
                                            role = Role.RadioButton,
                                            onClick = {
                                                if (!selected) onModeChange()
                                            }
                                        ).heightIn(min = 48.dp).padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            painterResource(SecureXIcons.Check),
                                            null,
                                            Modifier.padding(end = 4.dp).size(18.dp),
                                            tint = c.onGold
                                        )
                                    }
                                    Text(
                                        stringResource(
                                            if (blocksSelection) {
                                                R.string.firewall_mode_block
                                            } else {
                                                R.string.firewall_mode_allow
                                            }
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) c.onGold else c.ink,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
                item(key = "search") {
                    OutlinedTextField(
                        value = ui.query,
                        onValueChange = onQuery,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                        shape = SecureXShapes.control,
                        placeholder = { Text(stringResource(R.string.firewall_search)) },
                        leadingIcon = { Icon(painterResource(R.drawable.network_ic_search), null) },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = c.paper,
                            focusedContainerColor = c.paper
                        )
                    )
                }
                item(key = "filters") {
                    InternetAccessFilters(ui.filter, ui.blocksSelection, onFilter)
                }
                if (ui.loaded && !ui.failed) {
                    item(key = "count") {
                        val allowed = ui.apps.count {
                            (it.packageName in ui.selection) !=
                                ui.blocksSelection
                        }
                        Box(
                            Modifier.fillMaxWidth().padding(
                                start = 4.dp,
                                end = 4.dp,
                                bottom = 9.dp
                            ),
                            Alignment.CenterStart
                        ) {
                            Text(
                                stringResource(
                                    R.string.firewall_rule_counts,
                                    allowed.toString(),
                                    (
                                        ui.apps.size -
                                            allowed
                                        ).toString()
                                ),
                                color = c.muted,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
                if (busy) item(key = "busy") { CircularProgressIndicator() }
                if (firewall.status == FirewallStatus.FAILED || firewall.configurationError ||
                    ui.saveFailed
                ) {
                    item(key = "activation-error") {
                        SecureXNote(
                            SecureXIcons.Alert,
                            stringResource(
                                if (firewall.configurationError || ui.saveFailed) {
                                    R.string.network_repair_change_failed
                                } else {
                                    R.string.firewall_failed
                                }
                            )
                        )
                    }
                }
                when {
                    ui.loading -> item { CircularProgressIndicator() }

                    ui.failed -> item {
                        SecureXNote(
                            SecureXIcons.Alert,
                            stringResource(R.string.firewall_load_failed)
                        )
                        SecureXSecondaryButton(stringResource(R.string.firewall_retry), onReload)
                    }

                    ui.matching.isEmpty() -> item {
                        Text(stringResource(R.string.firewall_empty), color = c.muted)
                    }

                    else -> {
                        items(ui.matching.take(ui.limit), key = { it.packageName }) { app ->
                            HorizontalDivider(color = c.line)
                            InternetAccessAppRow(
                                app,
                                app.packageName in ui.selection,
                                active,
                                !busy,
                                blocksSelection = ui.blocksSelection,
                                onChange = { onSelect(app.packageName, it) }
                            )
                        }
                        if (ui.limit < ui.matching.size) {
                            item(key = "more") {
                                SecureXSecondaryButton(
                                    stringResource(R.string.firewall_more),
                                    onMore
                                )
                            }
                        }
                    }
                }
                item(key = "scope") {
                    Text(
                        stringResource(
                            if (ui.blocksSelection) {
                                R.string.firewall_block_selected_scope
                            } else {
                                R.string.firewall_partial
                            }
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted
                    )
                }
                if (!ui.blocksSelection) {
                    item(key = "new-apps") {
                        SecureXNote(
                            SecureXIcons.Lock,
                            stringResource(R.string.network_ref_new_apps)
                        )
                    }
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().background(
                c.paper
            ).padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (active && !ui.canStart) {
                Text(stringResource(R.string.firewall_keep_one_blocked), color = c.muted)
            }
            SecureXPrimaryButton(
                stringResource(R.string.firewall_save_rules),
                onClick = onSave,
                containerColor = c.gold,
                contentColor = c.onGold,
                enabled = ui.loaded && !ui.failed && !busy && (!active || ui.canStart) &&
                    (ui.mode != firewall.mode || ui.selection != firewall.selectedPackages)
            )
        }
    }
}

@Composable
private fun InternetAccessFilters(
    filter: InternetAppFilter,
    blocksSelection: Boolean,
    onFilter: (InternetAppFilter) -> Unit
) {
    val c = SecureXTheme.colors
    val allowed = if (blocksSelection) InternetAppFilter.BLOCKED else InternetAppFilter.ALLOWED
    val blocked = if (blocksSelection) InternetAppFilter.ALLOWED else InternetAppFilter.BLOCKED
    Row(
        Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        for ((item, label) in listOf(
            InternetAppFilter.ALL to R.string.network_ref_all,
            allowed to R.string.firewall_allowed,
            blocked to R.string.network_ref_blocked
        )) {
            val selected = item == filter
            Box(
                Modifier.weight(1f).selectable(selected, role = Role.Tab, onClick = {
                    onFilter(item)
                }).heightIn(min = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(label),
                    Modifier.fillMaxWidth().background(
                        if (selected) c.gold else c.line.copy(alpha = .42f),
                        CircleShape
                    )
                        .padding(horizontal = 4.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = if (selected) c.onGold else c.ink
                )
            }
        }
    }
}

@Composable
private fun InternetAccessAppRow(
    app: FirewallApp,
    selected: Boolean,
    active: Boolean,
    enabled: Boolean,
    blocksSelection: Boolean,
    onChange: (Boolean) -> Unit
) {
    val c = SecureXTheme.colors
    val allowed = selected != blocksSelection
    val status = stringResource(
        when {
            active && allowed -> R.string.firewall_allowed
            active -> R.string.firewall_blocked_now
            selected -> R.string.network_repair_in_list
            else -> R.string.network_repair_outside_list
        }
    )
    Row(
        Modifier.fillMaxWidth().background(c.paper)
            .semantics { stateDescription = status }
            .toggleable(selected, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 48.dp).padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InstalledAppIcon(app.packageName, Modifier.size(28.dp))
        Text(
            app.label,
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = c.ink
        )
        val track = if (selected) {
            c.gold
        } else {
            androidx.compose.ui.graphics.lerp(
                c.line,
                c.muted,
                .30f
            )
        }
        Box(
            Modifier.size(width = 44.dp, height = 25.dp).background(track, CircleShape)
                .border(
                    1.dp,
                    if (selected) c.gold else c.line,
                    CircleShape
                ).padding(horizontal = 3.dp),
            contentAlignment = if (selected) {
                AbsoluteAlignment.CenterRight
            } else {
                AbsoluteAlignment.CenterLeft
            }
        ) {
            Box(Modifier.size(19.dp).background(c.paper, CircleShape))
        }
    }
}
