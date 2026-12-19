package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.securex.core.designsystem.component.SecureXGallerySwitch
import com.securex.core.designsystem.component.SecureXLazyPage
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.FirewallMode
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
    onModeChange: () -> Unit = {},
    onUndo: () -> Unit = {},
    onStop: (() -> Unit)? = null
) {
    val c = SecureXTheme.colors
    val draft = ui.hasDraft(firewall)
    val active =
        firewall.status == FirewallStatus.ACTIVE || firewall.status == FirewallStatus.UPDATING
    val busy =
        firewall.status == FirewallStatus.STARTING || firewall.status == FirewallStatus.STOPPING ||
            firewall.status == FirewallStatus.UPDATING || ui.saving || ui.loading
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
                        InternetAccessStatus(ui, firewall, onStop)
                        if (ui.loaded && !active && !ui.failed) {
                            Text(
                                stringResource(R.string.access_mode_reset),
                                style = MaterialTheme.typography.bodySmall,
                                color = c.muted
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
                        val hint = if (ui.blocksSelection) {
                            R.string.access_block_switch
                        } else {
                            R.string.access_allow_switch
                        }
                        Text(
                            stringResource(hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.ink
                        )
                    }
                }
                item(key = "search") {
                    OutlinedTextField(
                        value = ui.query,
                        onValueChange = onQuery,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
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
                    InternetAccessFilters(ui.filter, onFilter)
                }
                if (ui.loaded && !ui.failed) {
                    item(key = "count") {
                        val allowed = ui.apps.count { ui.allows(it.packageName) }
                        RuleDistribution(allowed, ui.apps.size - allowed)
                    }
                }
                if (busy && !ui.loading) item(key = "busy") { CircularProgressIndicator() }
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
                                active = firewall.status == FirewallStatus.ACTIVE,
                                savedAllowed = (app.packageName in firewall.selectedPackages) !=
                                    (firewall.mode == FirewallMode.BLOCK_SELECTED),
                                enabled = !busy,
                                draft = draft,
                                allowed = ui.allows(app.packageName),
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
        InternetAccessActions(ui, active, busy, draft, onUndo, onSave)
    }
}

@Composable
private fun InternetAccessFilters(
    filter: InternetAppFilter,
    onFilter: (InternetAppFilter) -> Unit
) {
    val c = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        for ((item, label) in listOf(
            InternetAppFilter.ALL to R.string.network_ref_all,
            InternetAppFilter.ALLOWED to R.string.firewall_allowed,
            InternetAppFilter.BLOCKED to R.string.network_ref_blocked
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
    savedAllowed: Boolean,
    enabled: Boolean,
    draft: Boolean,
    allowed: Boolean,
    onChange: (Boolean) -> Unit
) {
    val c = SecureXTheme.colors
    val status = stringResource(
        when {
            draft && selected -> R.string.network_rule_selected
            draft -> R.string.network_rule_unselected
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
        Column(Modifier.weight(1f)) {
            Text(
                app.label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = c.ink
            )
            val changed = draft && (!active || allowed != savedAllowed)
            val rule = when {
                changed && allowed -> R.string.access_draft_allow
                changed -> R.string.access_draft_block
                active && allowed -> R.string.firewall_allowed
                active -> R.string.firewall_blocked_now
                allowed -> R.string.access_saved_allow
                else -> R.string.access_saved_block
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (changed && active) {
                    val applied = if (savedAllowed) {
                        R.string.firewall_allowed
                    } else {
                        R.string.firewall_blocked_now
                    }
                    Text(
                        stringResource(R.string.access_now, stringResource(applied)),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted
                    )
                }
                Text(
                    stringResource(rule),
                    style = MaterialTheme.typography.labelMedium,
                    color = when {
                        changed -> c.goldText
                        allowed -> c.blueText
                        else -> c.amberText
                    }
                )
            }
        }
        SecureXGallerySwitch(selected, enabled)
    }
}

/** Preview is over the whole visible inventory, independent of the current search or filter. */
@Composable
private fun RuleDistribution(allowed: Int, blocked: Int) {
    val colors = SecureXTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            stringResource(R.string.access_counts, allowed.toString(), blocked.toString()),
            color = colors.ink,
            style = MaterialTheme.typography.labelLarge
        )
        Row(
            Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (allowed > 0) {
                Spacer(Modifier.weight(allowed.toFloat()).height(7.dp).background(colors.blueText))
            }
            if (blocked > 0) {
                Spacer(Modifier.weight(blocked.toFloat()).height(7.dp).background(colors.amberText))
            }
        }
    }
}
