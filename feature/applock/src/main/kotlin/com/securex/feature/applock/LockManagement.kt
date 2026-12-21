package com.securex.feature.applock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXGallerySwitch
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScanSweep
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSegment
import com.securex.core.designsystem.component.SecureXSegments
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.LockMethod

/** The app inventory stays transient; every selection is an authenticated repository write. */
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
    var filter by rememberSaveable { mutableStateOf(0) }
    var optionsOpen by remember { mutableStateOf(false) }
    var methodOpen by rememberSaveable { mutableStateOf(false) }
    val expanded = stringResource(R.string.lock_expanded)
    val collapsed = stringResource(R.string.lock_collapsed)
    val status = when {
        serviceLaunchBlocked -> R.string.lock_service_launch_blocked
        !serviceAccessGranted -> R.string.lock_service_off
        serviceEnabled -> R.string.lock_service_on
        else -> R.string.lock_service_reconnecting
    }
    val connected = serviceAccessGranted && serviceEnabled && !serviceLaunchBlocked
    val count = state.configuration.selectedPackages.size
    SecureXListGroup {
        SecureXNavRow(
            if (connected) Art.drawable.sx_solar_lock else Art.drawable.sx_solar_unlock,
            stringResource(status),
            supporting = pluralStringResource(
                R.plurals.lock_selected_count,
                count,
                secureXNumber(count)
            ),
            compact = true,
            tone = when {
                connected -> Tone.POSITIVE
                serviceLaunchBlocked -> Tone.REVIEW
                else -> Tone.CAUTION
            },
            trailing = {
                if (state.busy) {
                    SecureXScanSweep(Modifier.size(24.dp).progressSemantics(), colors.goldText)
                }
            }
        )
        if (!connected) {
            Column(
                Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(
                        when {
                            serviceLaunchBlocked -> R.string.lock_blocked_steps
                            serviceAccessGranted -> R.string.lock_service_reconnect_steps
                            else -> R.string.lock_service_steps
                        }
                    ),
                    color = colors.ink,
                    style = MaterialTheme.typography.bodyMedium
                )
                SecureXPrimaryButton(
                    stringResource(
                        if (serviceAccessGranted) {
                            R.string.lock_service_review
                        } else {
                            R.string.lock_enable_service
                        }
                    ),
                    { onAction(LockAction.SERVICE) },
                    enabled = !state.busy,
                    containerColor = colors.gold,
                    contentColor = colors.onGold
                )
            }
        }
    }
    val pin = state.configuration.method == LockMethod.PIN
    SecureXListGroup {
        SecureXNavRow(
            Art.drawable.sx_solar_lock,
            stringResource(R.string.lock_methods_heading),
            modifier = Modifier.semantics {
                stateDescription =
                    if (methodOpen) expanded else collapsed
            },
            onClick = { methodOpen = !methodOpen },
            compact = true,
            tone = Tone.INFO,
            endIcon = if (methodOpen) SecureXIcons.ChevronDown else SecureXIcons.ChevronForward,
            supporting = stringResource(if (pin) R.string.lock_pin else R.string.lock_pattern)
        )
        if (methodOpen) {
            HorizontalDivider(color = colors.line)
            SecureXNavRow(
                if (pin) SecureXIcons.Apps else Art.drawable.sx_solar_lock,
                stringResource(if (pin) R.string.lock_pattern else R.string.lock_pin),
                supporting = stringResource(R.string.lock_method_change),
                enabled = !state.busy,
                onClick = {
                    onAction(if (pin) LockAction.CHANGE_PATTERN else LockAction.CHANGE_PIN)
                }
            )
            if (biometricAvailable) {
                LockToggle(
                    stringResource(R.string.lock_biometric),
                    state.configuration.biometrics,
                    !state.busy
                ) { onAction(LockAction.TOGGLE_BIOMETRIC) }
            }
        }
    }
    val search = stringResource(R.string.lock_search)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        SecureXTextField(
            state.search,
            onSearch,
            search,
            modifier = Modifier.weight(1f),
            placeholder = search,
            leadingIcon = SecureXIcons.Search,
            enabled = !state.busy,
            showLabel = false
        )
        IconButton(onClick = { onAction(LockAction.REFRESH_APPS) }, enabled = !state.busy) {
            Icon(
                painterResource(Art.drawable.sx_solar_refresh),
                stringResource(R.string.lock_refresh_apps),
                Modifier.size(22.dp)
            )
        }
    }
    LockSelectionFilters(filter) { filter = it }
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
            (
                state.search.isBlank() || it.displayName.orEmpty().contains(state.search, true) ||
                    it.packageName.contains(state.search, true)
                )
    }
        .sortedWith(
            compareByDescending<com.securex.core.model.InspectedApp> {
                it.packageName in state.configuration.selectedPackages
            }.thenBy { it.displayName.orEmpty().lowercase() }
        )
    if (shown.isEmpty() && !state.busy && !state.appsFailed) {
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.lock_no_apps))
        if (filter != 0 || state.search.isNotEmpty()) {
            TextButton(onClick = {
                filter = 0
                onSearch("")
            }) {
                Text(stringResource(R.string.lock_clear_filters))
            }
        }
    }
    Column {
        for (app in shown.take(state.visibleApps)) {
            val selected = app.packageName in state.configuration.selectedPackages
            Row(
                Modifier.fillMaxWidth().heightIn(min = 54.dp)
                    .toggleable(
                        selected,
                        enabled = !state.busy,
                        role = Role.Switch,
                        onValueChange = { onSelect(app.packageName, it) }
                    ).padding(vertical = 4.dp),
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
                SecureXGallerySwitch(checked = selected, enabled = !state.busy)
            }
            HorizontalDivider(color = colors.line)
        }
    }
    SecureXScopeCaption(SecureXIcons.Apps, stringResource(R.string.lock_visibility_short))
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
        icon = Art.drawable.sx_solar_tuning
    ) {
        SecureXScopeCaption(Art.drawable.sx_solar_key, stringResource(R.string.lock_code_before))
        if (state.configuration.recoveryReady) {
            SecureXNote(
                Art.drawable.sx_solar_warning,
                stringResource(R.string.lock_code_replace),
                tone = Tone.CAUTION
            )
        }
        SecureXNavRow(
            Art.drawable.sx_solar_key,
            stringResource(
                if (state.configuration.recoveryReady) {
                    R.string.lock_replace_recovery
                } else {
                    R.string.lock_create_recovery
                }
            ),
            supporting = stringResource(R.string.lock_recovery_option_caption),
            enabled = !state.busy,
            onClick = { onAction(LockAction.CREATE_RECOVERY) }
        )
        SecureXNavRow(
            Art.drawable.sx_solar_lock,
            stringResource(R.string.lock_reset),
            enabled = !state.busy,
            onClick = { onAction(LockAction.RESET_SCREEN) }
        )
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.lock_gallery_limits))
    }
}

/** Let whole filters move to the next line before a label would break mid-word. */
@Composable
private fun LockSelectionFilters(selected: Int, onSelect: (Int) -> Unit) {
    val labels = listOf(
        R.string.lock_filter_all,
        R.string.lock_selected,
        R.string.lock_not_selected
    )
        .map { stringResource(it) }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth / LocalDensity.current.fontScale >= 316.dp) {
            SecureXSegments(
                labels.map { SecureXSegment(it) },
                selected = selected,
                onSelect = onSelect,
                accentSelection = true
            )
        } else {
            val colors = SecureXTheme.colors
            FlowRow(
                Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                labels.forEachIndexed { index, label ->
                    val active = index == selected
                    Box(
                        Modifier.heightIn(min = 48.dp).clip(SecureXShapes.control)
                            .background(if (active) colors.garnetSoft else colors.paper)
                            .selectable(active, role = Role.Tab) { onSelect(index) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) colors.garnetText else colors.muted
                        )
                    }
                }
            }
        }
    }
}
