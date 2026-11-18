package com.securex.feature.permissioninspector

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.InspectedApp
import com.securex.core.model.PermissionCluster
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthScaffold
/** Explains a possible purpose, never diagnoses whether this particular app needs its grant. */
@Composable
internal fun InspectorPermissionDetail(
    app: InspectedApp,
    cluster: PermissionCluster,
    busy: Boolean,
    failed: Boolean,
    settingsFailed: Boolean,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onRefresh: () -> Unit,
    incomplete: Boolean = false
) {
    HealthScaffold(stringResource(cluster.titleRes), onBack) {
        if (failed) SecureXNote(SecureXIcons.Alert, stringResource(R.string.inspector_failed))
        if (busy) SecureXNote(SecureXIcons.Apps, stringResource(R.string.inspector_busy))
        InspectorScope(incomplete)
        SecureXCard {
            Text(
                app.displayName ?: app.packageName,
                style = MaterialTheme.typography.titleMedium,
                color = SecureXTheme.colors.ink
            )
            Text("\u2066${app.packageName}\u2069", color = SecureXTheme.colors.ink)
            Text(
                stringResource(R.string.inspector_grants, stringResource(cluster.titleRes)),
                color = SecureXTheme.colors.ink
            )
        }
        SecureXNote(SecureXIcons.Info, stringResource(cluster.purposeRes))
        SecureXNote(SecureXIcons.Info, stringResource(R.string.inspector_grant_note))
        SecureXCard {
            Text(
                stringResource(R.string.inspector_step_permissions),
                color = SecureXTheme.colors.ink
            )
            Text(
                stringResource(R.string.inspector_step_cluster, stringResource(cluster.titleRes)),
                color = SecureXTheme.colors.ink
            )
            Text(stringResource(R.string.inspector_step_choice), color = SecureXTheme.colors.ink)
            SecureXPrimaryButton(
                stringResource(R.string.inspector_app_action),
                onSettings,
                enabled = !busy
            )
        }
        if (settingsFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(UiR.string.health_settings_failed)
            )
        }
        SecureXNote(SecureXIcons.Alert, stringResource(R.string.inspector_change_impact))
        SecureXPrimaryButton(stringResource(R.string.inspector_refresh), onRefresh, enabled = !busy)
    }
}

private val PermissionCluster.purposeRes: Int get() = when (this) {
    PermissionCluster.CAMERA -> R.string.inspector_purpose_camera
    PermissionCluster.MICROPHONE -> R.string.inspector_purpose_microphone
    PermissionCluster.LOCATION -> R.string.inspector_purpose_location
    PermissionCluster.CONTACTS -> R.string.inspector_purpose_contacts
    PermissionCluster.CALENDAR -> R.string.inspector_purpose_calendar
    PermissionCluster.MESSAGES -> R.string.inspector_purpose_messages
    PermissionCluster.PHONE -> R.string.inspector_purpose_phone
    PermissionCluster.MEDIA -> R.string.inspector_purpose_media
}
