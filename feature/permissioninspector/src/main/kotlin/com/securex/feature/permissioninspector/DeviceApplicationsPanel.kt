package com.securex.feature.permissioninspector

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScanButton
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.model.SpecialAccess

/** Inline app facts, assessed explicitly and kept transient. No inferred malware verdict. */
@Composable
fun DeviceApplicationsPanel(onAppSettings: (String) -> Boolean) {
    val viewModel: PermissionInspectorViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var count by rememberSaveable { mutableStateOf(12) }
    var failed by rememberSaveable { mutableStateOf(false) }
    InspectorScope(state.report?.incomplete == true)
    SecureXScanButton(
        stringResource(R.string.inspector_refresh),
        viewModel::refresh,
        enabled = !state.busy,
        busy = state.busy
    )
    if (state.busy) SecureXWorkIndicator(stringResource(R.string.inspector_busy))
    if (state.failed) SecureXNote(SecureXIcons.Alert, stringResource(R.string.inspector_failed))
    InspectorSearch(state.query, {
        count = 12
        viewModel.search(it)
    })
    val apps = state.report?.apps.orEmpty().filter {
        it.displayName.orEmpty().contains(state.query, true)
    }
    apps.take(count).forEach { app ->
        InspectorAppRow(app, false, !state.busy) { failed = !onAppSettings(app.packageName) }
    }
    if (apps.size >
        count
    ) {
        SecureXPrimaryButton(stringResource(R.string.consumer_more), { count += 12 })
    }
    if (failed) {
        SecureXNote(
            SecureXIcons.Alert,
            stringResource(com.securex.core.ui.R.string.health_settings_failed)
        )
    }
    SecureXNote(SecureXIcons.Info, stringResource(R.string.inspector_grant_note))
}

/** OS categories only: a missing public observation never establishes disabled access. */
@Composable
fun DeviceSpecialAccessPanel(onSettings: (SpecialAccess) -> Boolean) {
    var failed by rememberSaveable { mutableStateOf(false) }
    SecureXNote(SecureXIcons.Info, stringResource(R.string.inspector_special_limits))
    SpecialAccess.entries.forEach { access ->
        SecureXNavRow(
            SecureXIcons.Eye,
            stringResource(
                access.titleRes
            ),
            supporting = stringResource(R.string.inspector_manual),
            onClick = {
                failed =
                    !onSettings(access)
            }
        )
    }
    if (failed) {
        SecureXNote(
            SecureXIcons.Alert,
            stringResource(com.securex.core.ui.R.string.health_settings_failed)
        )
    }
}
