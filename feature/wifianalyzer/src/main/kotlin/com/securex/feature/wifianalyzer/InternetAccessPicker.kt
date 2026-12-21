package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.FirewallState

@Composable
internal fun InternetAccessMode(
    ui: InternetAccessState,
    firewall: FirewallState,
    active: Boolean,
    busy: Boolean,
    onModeChange: () -> Unit,
    onOverview: (() -> Unit)?
) {
    val c = SecureXTheme.colors
    Column(
        Modifier.padding(bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        InternetAccessStatus(ui, firewall, onOverview)
        if (!active) {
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
                            enabled = !active && !busy,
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

@Composable
internal fun InternetAccessSearch(query: String, onQuery: (String) -> Unit) {
    val c = SecureXTheme.colors
    OutlinedTextField(
        value = query,
        onValueChange = onQuery,
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
        shape = SecureXShapes.control,
        label = { Text(stringResource(R.string.firewall_search)) },
        leadingIcon = { Icon(painterResource(R.drawable.network_ic_search), null) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                TextButton(onClick = { onQuery("") }) {
                    Text(stringResource(R.string.access_clear), color = c.blueText)
                }
            }
        } else {
            null
        },
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = c.paper,
            focusedContainerColor = c.paper
        )
    )
}

@Composable
internal fun InternetAccessFilters(
    filter: InternetAppFilter,
    onFilter: (InternetAppFilter) -> Unit
) {
    val c = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                        SecureXShapes.control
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
