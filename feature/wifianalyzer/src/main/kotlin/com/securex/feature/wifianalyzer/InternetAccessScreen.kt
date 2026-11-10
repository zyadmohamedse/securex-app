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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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

/** Reference-led editor with draft selection, explicit Apply and Android consent. */
@Composable
internal fun InternetAccessScreen(
    ui: InternetAccessState,
    firewall: FirewallState,
    onBack: () -> Unit,
    onSelect: (String, Boolean) -> Unit,
    onQuery: (String) -> Unit,
    onMore: () -> Unit,
    onReload: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onFilter: (InternetAppFilter) -> Unit = {},
    onModeChange: () -> Unit = {}
) {
    val c = SecureXTheme.colors
    val active =
        firewall.status == FirewallStatus.ACTIVE || firewall.status == FirewallStatus.UPDATING
    val busy =
        firewall.status == FirewallStatus.STARTING || firewall.status == FirewallStatus.STOPPING ||
            firewall.status == FirewallStatus.UPDATING
    var disclosure by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(c.canvas)) {
        Box(Modifier.weight(1f)) {
            SecureXLazyPage(
                title = stringResource(R.string.network_ref_app_access),
                onBack = onBack
            ) {
                item(key = "heading") {
                    Text(
                        stringResource(
                            if (ui.blocksSelection) {
                                R.string.firewall_choose_blocked
                            } else {
                                R.string.firewall_choose
                            }
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        color = c.ink
                    )
                }
                item(key = "master") {
                    NetworkMasterRule(
                        active = active,
                        enabled = !busy && ui.loaded && !ui.failed && (active || ui.canStart),
                        title = stringResource(
                            if (ui.blocksSelection) {
                                R.string.firewall_block_selected
                            } else {
                                R.string.network_ref_default_deny
                            }
                        ),
                        supporting = stringResource(
                            if (active) {
                                R.string.network_ref_network_types
                            } else {
                                R.string.network_repair_off_scope
                            }
                        ),
                        onChange = { if (it) disclosure = true else onStop() }
                    )
                }
                if (!active && !busy && ui.loaded && !ui.failed) {
                    item(key = "mode") {
                        TextButton(onClick = onModeChange) {
                            Text(
                                stringResource(
                                    if (ui.blocksSelection) {
                                        R.string.network_ref_default_deny
                                    } else {
                                        R.string.firewall_block_selected
                                    }
                                )
                            )
                        }
                    }
                }
                item(key = "count") {
                    Box(Modifier.fillMaxWidth(), Alignment.CenterEnd) {
                        NetworkBadge(
                            stringResource(
                                if (active) {
                                    if (ui.blocksSelection) {
                                        R.string.firewall_blocked_count
                                    } else {
                                        R.string.network_ref_allowed_count
                                    }
                                } else {
                                    R.string.network_repair_list_count
                                },
                                ui.selection.size.toString()
                            )
                        )
                    }
                }
                item(key = "search") {
                    OutlinedTextField(
                        value = ui.query,
                        onValueChange = onQuery,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = SecureXShapes.control,
                        label = { Text(stringResource(R.string.firewall_search)) },
                        leadingIcon = { Icon(painterResource(R.drawable.network_ic_search), null) },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = c.paper,
                            focusedContainerColor = c.paper
                        )
                    )
                }
                item(key = "filters") {
                    InternetAccessFilters(ui.filter, active, ui.blocksSelection, onFilter)
                }
                if (busy) item(key = "busy") { CircularProgressIndicator() }
                if (firewall.status == FirewallStatus.FAILED || firewall.configurationError ||
                    ui.consentFailed
                ) {
                    item(key = "activation-error") {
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
                        if (firewall.configurationError && !active && !busy && !ui.failed) {
                            SecureXSecondaryButton(stringResource(R.string.firewall_retry), onStop)
                        }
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
            Modifier.fillMaxWidth().background(c.paper).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                stringResource(
                    if (active) {
                        R.string.network_repair_live_hint
                    } else {
                        if (ui.blocksSelection) {
                            R.string.firewall_block_selected_hint
                        } else {
                            R.string.network_repair_draft_hint
                        }
                    }
                ),
                style = MaterialTheme.typography.bodySmall,
                color = c.muted
            )
            SecureXPrimaryButton(
                stringResource(
                    if (active) R.string.firewall_stop else R.string.network_repair_activate_list
                ),
                onClick = { if (active) onStop() else disclosure = true },
                enabled =
                    ui.loaded && !ui.failed && !busy && (active || ui.canStart)
            )
        }
    }
    if (disclosure) {
        AlertDialog(
            onDismissRequest = { disclosure = false },
            title = { Text(stringResource(R.string.firewall_start)) },
            text = {
                Text(
                    stringResource(
                        if (ui.blocksSelection) {
                            R.string.firewall_block_selected_disclosure
                        } else {
                            R.string.firewall_disclosure
                        }
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    disclosure = false
                    onStart()
                }) { Text(stringResource(R.string.firewall_start)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    disclosure = false
                }) { Text(stringResource(R.string.firewall_cancel)) }
            }
        )
    }
}

@Composable
private fun InternetAccessFilters(
    filter: InternetAppFilter,
    active: Boolean,
    blocksSelection: Boolean,
    onFilter: (InternetAppFilter) -> Unit
) {
    val c = SecureXTheme.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InternetAppFilter.entries.forEach { item ->
            val selected = item == filter
            Surface(
                color = if (selected) c.gold else c.paper,
                contentColor = if (selected) c.onGold else c.ink,
                shape = SecureXShapes.control,
                modifier = Modifier.weight(1f).selectable(
                    selected = selected,
                    role = Role.Tab,
                    onClick = { onFilter(item) }
                ).heightIn(min = 48.dp)
            ) {
                Box(Modifier.padding(8.dp), Alignment.Center) {
                    Text(
                        stringResource(
                            when (item) {
                                InternetAppFilter.ALL -> R.string.network_ref_all

                                InternetAppFilter.ALLOWED -> if (active) {
                                    if (blocksSelection) {
                                        R.string.network_ref_blocked
                                    } else {
                                        R.string.firewall_allowed
                                    }
                                } else {
                                    R.string.network_repair_in_list
                                }

                                InternetAppFilter.BLOCKED -> if (active) {
                                    if (blocksSelection) {
                                        R.string.firewall_allowed
                                    } else {
                                        R.string.network_ref_blocked
                                    }
                                } else {
                                    R.string.network_repair_outside_list
                                }
                            }
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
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
        Modifier.fillMaxWidth().clip(SecureXShapes.control).background(c.paper)
            .border(1.dp, c.line, SecureXShapes.control)
            .semantics { stateDescription = status }
            .toggleable(selected, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 58.dp).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InstalledAppIcon(app.packageName)
        Text(
            app.label,
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            color = c.ink
        )
        Text(
            status,
            style = MaterialTheme.typography.labelMedium,
            color = if (allowed && active) {
                c.greenText
            } else if (active) {
                c.coralText
            } else if (selected) {
                c.goldText
            } else {
                c.muted
            }
        )
        Switch(
            checked = selected,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedTrackColor = if (active &&
                    blocksSelection
                ) {
                    c.coral
                } else if (active) {
                    c.green
                } else {
                    c.gold
                },
                checkedThumbColor = c.paper,
                uncheckedTrackColor = c.line,
                uncheckedThumbColor = c.paper,
                uncheckedBorderColor = c.muted,
                disabledCheckedTrackColor = if (active &&
                    blocksSelection
                ) {
                    c.coral
                } else if (active) {
                    c.green
                } else {
                    c.gold
                },
                disabledCheckedThumbColor = c.paper,
                disabledUncheckedTrackColor = c.line,
                disabledUncheckedThumbColor = c.paper,
                disabledUncheckedBorderColor = c.muted
            )
        )
    }
}
