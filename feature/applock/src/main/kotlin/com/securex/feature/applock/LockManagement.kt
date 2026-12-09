package com.securex.feature.applock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXGallerySwitch
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSegment
import com.securex.core.designsystem.component.SecureXSegments
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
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
    var methodOpen by rememberSaveable { mutableStateOf(false) }
    val expanded = stringResource(R.string.lock_expanded)
    val collapsed = stringResource(R.string.lock_collapsed)
    Column {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val status = if (serviceEnabled && !serviceLaunchBlocked) colors.green else colors.amber
            Box(Modifier.size(8.dp).background(status, CircleShape))
            Box(Modifier.weight(1f)) {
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
            }
            Text(
                pluralStringResource(
                    R.plurals.lock_selected_count,
                    state.configuration.selectedPackages.size,
                    secureXNumber(state.configuration.selectedPackages.size)
                ),
                color = colors.muted,
                style = MaterialTheme.typography.bodySmall
            )
            if (state.busy) {
                CircularProgressIndicator(Modifier.size(24.dp), color = colors.blueText)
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
    HorizontalDivider(color = colors.line)
    val pin = state.configuration.method == LockMethod.PIN
    SecureXListGroup(framed = false) {
        SecureXNavRow(
            SecureXIcons.Lock,
            stringResource(R.string.lock_methods_heading),
            modifier = Modifier.semantics {
                stateDescription =
                    if (methodOpen) expanded else collapsed
            },
            onClick = { methodOpen = !methodOpen },
            compact = true,
            plainIcon = true,
            endIcon = if (methodOpen) SecureXIcons.ChevronDown else SecureXIcons.ChevronForward,
            trailing = {
                Text(
                    stringResource(if (pin) R.string.lock_pin else R.string.lock_pattern),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.ink
                )
            }
        )
        if (methodOpen) {
            HorizontalDivider(color = colors.line)
            SecureXNavRow(
                if (pin) SecureXIcons.Apps else SecureXIcons.Lock,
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
    HorizontalDivider(color = colors.line)
    val search = stringResource(R.string.lock_search)
    SecureXTextField(
        state.search,
        onSearch,
        search,
        placeholder = search,
        leadingIcon = SecureXIcons.Search,
        enabled = !state.busy,
        showLabel = false
    )
    SecureXSegments(
        listOf(R.string.lock_filter_all, R.string.lock_filter_locked, R.string.lock_filter_unlocked)
            .map { SecureXSegment(stringResource(it)) },
        selected = filter,
        onSelect = { filter = it },
        galleryStyle = true
    )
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
        icon = SecureXIcons.Settings
    ) {
        SecureXNavRow(
            SecureXIcons.Shield,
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
            SecureXIcons.Lock,
            stringResource(R.string.lock_reset),
            enabled = !state.busy,
            onClick = { onAction(LockAction.RESET_SCREEN) }
        )
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.lock_limits))
    }
    TextButton(onClick = { onAction(LockAction.REFRESH_APPS) }, enabled = !state.busy) {
        Text(stringResource(R.string.lock_refresh_apps))
    }
}
