package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXGallerySwitch
import com.securex.core.designsystem.component.SecureXLazyPage
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXScanSweep
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.icon.SecureXIcons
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
    val listState = rememberLazyListState()
    val focus = LocalFocusManager.current
    val matches = remember(ui) { ui.matching }
    val ready = ui.loaded && !ui.failed && !ui.loading
    // The route's onStop callback opens Overview. It never changes VPN state here.
    val onOverview = onStop
    val showApps: (InternetAppFilter) -> Unit = {
        focus.clearFocus()
        onQuery("")
        onFilter(it)
        listState.requestScrollToItem(1) // Search follows the mode panel.
    }
    SecureXLazyPage(
        title = stringResource(R.string.network_ref_manage_apps),
        onBack = onBack,
        quietBack = true,
        itemSpacing = 0.dp,
        listState = listState,
        footer = {
            if (ready) {
                InternetAccessActions(
                    ui,
                    firewall,
                    busy,
                    onUndo,
                    onSave,
                    onOverview,
                    showApps
                )
            }
        }
    ) {
        if (!ready) {
            item {
                InternetAccessStatus(ui, firewall, onOverview)
                if (ui.failed) {
                    SecureXNote(SecureXIcons.Alert, stringResource(R.string.firewall_load_failed))
                    SecureXSecondaryButton(stringResource(R.string.firewall_retry), onReload)
                } else {
                    SecureXScanSweep(Modifier.size(42.dp).progressSemantics())
                }
            }
            return@SecureXLazyPage
        }
        item(key = "mode") {
            InternetAccessMode(ui, firewall, active, busy, onModeChange, onOverview)
        }
        item(key = "search") {
            InternetAccessSearch(ui.query, onQuery)
        }
        item(key = "filters") {
            InternetAccessFilters(ui.filter) {
                focus.clearFocus()
                onFilter(it)
            }
        }
        item(key = "count") {
            val selected = ui.apps.count { it.packageName in ui.selection }
            val allowed = if (ui.blocksSelection) ui.apps.size - selected else selected
            RuleDistribution(allowed, ui.apps.size - allowed)
            if (selected < ui.selection.size) {
                Text(
                    stringResource(
                        R.string.access_unlisted,
                        (ui.selection.size - selected).toString()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.amberText
                )
            }
            if (matches.isNotEmpty() &&
                (ui.query.isNotBlank() || ui.filter != InternetAppFilter.ALL)
            ) {
                Text(
                    stringResource(R.string.access_matches, matches.size.toString()),
                    style = MaterialTheme.typography.labelMedium,
                    color = c.muted
                )
            }
        }
        if (matches.isEmpty()) {
            item {
                Text(stringResource(R.string.firewall_empty), color = c.muted)
                if (ui.query.isNotEmpty() || ui.filter != InternetAppFilter.ALL) {
                    SecureXSecondaryButton(
                        stringResource(R.string.access_reset_search),
                        onClick = { showApps(InternetAppFilter.ALL) }
                    )
                } else if (!draft) {
                    SecureXSecondaryButton(stringResource(R.string.firewall_retry), onReload)
                }
            }
        }
        items(matches.take(ui.limit), key = { it.packageName }) { app ->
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
        if (ui.limit < matches.size) {
            item(key = "more") {
                SecureXSecondaryButton(stringResource(R.string.firewall_more), onMore)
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
            val changed = draft && allowed != savedAllowed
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
                        R.string.network_ref_blocked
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
