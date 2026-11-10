package com.securex.feature.applock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.LockMethod

/** App choices stay transient; every selection is an authenticated repository write. */
@Composable
internal fun LockManagement(
    state: AppLockUiState,
    serviceEnabled: Boolean,
    biometricAvailable: Boolean,
    excludedPackages: Set<String>,
    onAction: (LockAction) -> Unit,
    onSelect: (String, Boolean) -> Unit,
    onSearch: (String) -> Unit,
    appIcon: @Composable (String) -> Unit,
    serviceAccessGranted: Boolean = serviceEnabled,
    serviceLaunchBlocked: Boolean = false
) {
    val colors = SecureXTheme.colors
    var filter by remember { mutableStateOf(0) }
    var optionsOpen by remember { mutableStateOf(false) }
    val expanded = stringResource(R.string.lock_expanded)
    val collapsed = stringResource(R.string.lock_collapsed)
    SecureXCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(painterResource(SecureXIcons.Lock), null, Modifier.size(28.dp), colors.blueText)
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(
                        when {
                            serviceLaunchBlocked -> R.string.lock_service_launch_blocked
                            serviceEnabled -> R.string.lock_service_on
                            serviceAccessGranted -> R.string.lock_service_reconnecting
                            else -> R.string.lock_service_off
                        }
                    ),
                    color = colors.ink,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    pluralStringResource(
                        R.plurals.lock_selected_count,
                        state.configuration.selectedPackages.size,
                        secureXNumber(state.configuration.selectedPackages.size)
                    ),
                    color = colors.muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Box(Modifier.size(24.dp)) {
                if (state.busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = colors.blueText
                    )
                }
            }
        }
        if (!serviceEnabled || serviceLaunchBlocked) {
            TextButton(onClick = { onAction(LockAction.SERVICE) }, enabled = !state.busy) {
                Text(
                    stringResource(
                        if (serviceAccessGranted) {
                            R.string.lock_service_review
                        } else {
                            R.string.lock_enable_service
                        }
                    )
                )
            }
            SecureXScopeCaption(
                SecureXIcons.Info,
                stringResource(
                    if (serviceAccessGranted) {
                        R.string.lock_service_reconnect_steps
                    } else {
                        R.string.lock_service_steps
                    }
                )
            )
        }
    }
    SecureXCard {
        Text(stringResource(R.string.lock_methods_heading), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.lock_methods_caption), style = MaterialTheme.typography.bodySmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LockMethod.entries.forEach { method ->
                val current = state.configuration.method == method
                val label = stringResource(if (method == LockMethod.PIN) R.string.lock_pin else R.string.lock_pattern)
                Surface(
                    onClick = { onAction(if (method == LockMethod.PIN) LockAction.CHANGE_PIN else LockAction.CHANGE_PATTERN) },
                    enabled = !current && !state.busy,
                    modifier = Modifier.weight(1f),
                    shape = SecureXShapes.control,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (current) colors.goldText else colors.line),
                    color = if (current) colors.amberSoft else colors.paper
                ) {
                    Column(
                        Modifier.padding(9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(painterResource(if (method == LockMethod.PIN) SecureXIcons.Lock else SecureXIcons.Apps), null, tint = colors.goldText)
                        Text(label, color = colors.ink, style = MaterialTheme.typography.titleSmall)
                        Text(
                            stringResource(if (current) R.string.lock_method_current else R.string.lock_method_change),
                            color = colors.muted,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
        if (biometricAvailable) {
            LockToggle(
                stringResource(R.string.lock_biometric),
                state.configuration.biometrics,
                !state.busy
            ) { onAction(LockAction.TOGGLE_BIOMETRIC) }
        }
    }
    SecureXTextField(state.search, onSearch, stringResource(R.string.lock_search), enabled = !state.busy)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(R.string.lock_filter_all, R.string.lock_filter_locked, R.string.lock_filter_unlocked)
            .forEachIndexed { index, label ->
                FilterChip(
                    selected = index == filter,
                    onClick = { filter = index },
                    label = { Text(stringResource(label)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.gold,
                        selectedLabelColor = colors.onGold
                    )
                )
            }
    }
    SecureXScopeCaption(SecureXIcons.Apps, stringResource(R.string.lock_visibility_short))
    if (state.appsIncomplete || state.appsFailed) {
        SecureXNote(
            SecureXIcons.Info,
            stringResource(
                if (state.appsFailed) {
                    R.string.lock_apps_failed
                } else {
                    R.string.lock_partial
                }
            )
        )
    }
    val shown = state.apps.filter {
        val selected = it.packageName in state.configuration.selectedPackages
        it.packageName !in excludedPackages && (filter == 0 || selected == (filter == 1)) &&
            (state.search.isBlank() || it.displayName.orEmpty().contains(state.search, true))
    }
        .sortedWith(
            compareByDescending<com.securex.core.model.InspectedApp> {
                it.packageName in state.configuration.selectedPackages
            }.thenBy { it.displayName.orEmpty().lowercase() }
        )
    if (shown.isEmpty() && !state.busy) {
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.lock_no_apps))
    }
    for (app in shown.take(state.visibleApps)) {
        val selected = app.packageName in state.configuration.selectedPackages
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp)
                .background(colors.paper, SecureXShapes.card)
                .toggleable(
                    selected,
                    enabled = !state.busy,
                    role = Role.Switch,
                    onValueChange = { onSelect(app.packageName, it) }
                ).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            appIcon(app.packageName)
            Text(
                app.displayName ?: stringResource(R.string.lock_unnamed_app),
                Modifier.weight(1f),
                color = colors.ink,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                stringResource(if (selected) R.string.lock_app_locked else R.string.lock_app_unlocked),
                color = if (selected) colors.greenText else colors.muted,
                style = MaterialTheme.typography.labelSmall
            )
            Switch(
                checked = selected,
                onCheckedChange = null,
                enabled = !state.busy,
                colors = SwitchDefaults.colors(checkedTrackColor = colors.gold, checkedThumbColor = colors.onGold)
            )
        }
    }
    if (shown.size > state.visibleApps) {
        TextButton(onClick = { onAction(LockAction.MORE_APPS) }, enabled = !state.busy) {
            Text(stringResource(R.string.lock_more_apps))
        }
    }
    if ((state.configuration.selectedPackages - state.apps.map { it.packageName }.toSet())
            .isNotEmpty()
    ) {
        SecureXNote(SecureXIcons.Info, stringResource(R.string.lock_hidden_selected))
    }
    SecureXDisclosure(
        title = stringResource(R.string.lock_protection_options),
        expanded = optionsOpen,
        onToggle = { optionsOpen = !optionsOpen },
        stateLabel = if (optionsOpen) expanded else collapsed,
        icon = SecureXIcons.Settings
    ) {
        SecureXNavRow(
            SecureXIcons.Shield,
            stringResource(
                if (state.configuration.recoveryReady) R.string.lock_replace_recovery
                else R.string.lock_create_recovery
            ),
            supporting = stringResource(R.string.lock_recovery_option_caption),
            enabled = !state.busy,
            onClick = { onAction(LockAction.CREATE_RECOVERY) }
        )
        SecureXNavRow(
            SecureXIcons.Lock,
            stringResource(R.string.lock_reset),
            enabled = !state.busy,
            onClick = { onAction(LockAction.RESET_SCREEN) }
        )
        SecureXNavRow(
            SecureXIcons.Trash,
            stringResource(R.string.lock_disable),
            enabled = !state.busy,
            onClick = { onAction(LockAction.DISABLE_SCREEN) }
        )
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.lock_limits))
    }
    TextButton(onClick = { onAction(LockAction.REFRESH_APPS) }, enabled = !state.busy) {
        Text(stringResource(R.string.lock_refresh_apps))
    }
}
