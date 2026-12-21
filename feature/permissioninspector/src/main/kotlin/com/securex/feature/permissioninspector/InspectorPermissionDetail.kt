package com.securex.feature.permissioninspector

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXGuideSteps
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.model.InspectedApp
import com.securex.core.model.PermissionCluster
import com.securex.core.ui.R as UiR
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
    val granted = cluster in app.grantedClusters
    val permission = stringResource(cluster.titleRes)
    SecureXPage(stringResource(R.string.gallery_permission_title, permission), onBack) {
        if (busy) SecureXWorkIndicator(stringResource(R.string.inspector_busy))
        if (failed) SecureXNote(SecureXIcons.Alert, stringResource(R.string.inspector_failed))
        PermissionRelationship(app, cluster, permission, stringResource(cluster.purposeRes))
        if (granted) {
            SecureXScopeCaption(
                Art.drawable.sx_solar_info,
                stringResource(
                    when (cluster) {
                        PermissionCluster.CAMERA -> R.string.access_camera_impact
                        PermissionCluster.MICROPHONE -> R.string.access_mic_impact
                        else -> R.string.gallery_permission_impact
                    }
                )
            )
        }
        SecureXPrimaryButton(
            stringResource(
                R.string.gallery_open_app_settings,
                app.displayName ?: stringResource(R.string.consumer_app)
            ),
            onSettings,
            enabled = !busy,
            icon = SecureXIcons.External
        )
        if (settingsFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(UiR.string.health_settings_failed)
            )
        }
        var expanded by remember(settingsFailed) { mutableStateOf(settingsFailed) }
        SecureXDisclosure(
            stringResource(R.string.gallery_permission_edit),
            expanded,
            { expanded = !expanded },
            stringResource(
                if (expanded) UiR.string.redesign_expanded else UiR.string.redesign_collapsed
            ),
            icon = Art.drawable.sx_solar_tuning
        ) {
            SecureXGuideSteps(
                listOf(
                    stringResource(R.string.gallery_permission_open_app),
                    if (cluster == PermissionCluster.NOTIFICATIONS) {
                        stringResource(R.string.post_settings)
                    } else {
                        stringResource(R.string.gallery_permission_choose, permission)
                    },
                    stringResource(R.string.gallery_permission_choice)
                )
            )
        }
        if (incomplete) CompactPermissionScope()
        SecureXSecondaryButton(
            stringResource(R.string.inspector_refresh),
            onRefresh,
            enabled = !busy,
            icon = Art.drawable.sx_solar_refresh
        )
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
    PermissionCluster.NOTIFICATIONS -> R.string.inspector_purpose_notifications
    PermissionCluster.NEARBY -> R.string.inspector_purpose_nearby
    PermissionCluster.CALL_LOG -> R.string.inspector_purpose_call_log
    PermissionCluster.ACTIVITY -> R.string.inspector_purpose_activity
    PermissionCluster.SENSORS -> R.string.inspector_purpose_sensors
    PermissionCluster.PHOTOS -> R.string.inspector_purpose_photos
    PermissionCluster.AUDIO -> R.string.inspector_purpose_audio
}
