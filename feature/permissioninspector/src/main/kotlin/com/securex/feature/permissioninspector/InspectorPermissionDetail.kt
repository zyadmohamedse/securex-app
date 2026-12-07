package com.securex.feature.permissioninspector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.designsystem.component.SecureXGuideSteps
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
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
    SecureXGalleryPage(
        stringResource(R.string.gallery_permission_title, stringResource(cluster.titleRes)),
        onBack,
        separateBackRow = true,
        footer = {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 11.dp)) {
                SecureXPrimaryButton(
                    stringResource(
                        R.string.gallery_open_app_settings,
                        app.displayName ?: stringResource(R.string.consumer_app)
                    ),
                    onSettings,
                    enabled = !busy,
                    icon = SecureXIcons.External
                )
            }
        }
    ) {
        PermissionAppIdentity(app)
        if (failed) {
            SecureXNote(SecureXIcons.Alert, stringResource(R.string.inspector_failed))
            SecureXSecondaryButton(
                stringResource(R.string.inspector_refresh),
                onRefresh,
                enabled = !busy
            )
        }
        if (busy) SecureXNote(SecureXIcons.Apps, stringResource(R.string.inspector_busy))
        val colors = SecureXTheme.colors
        SecureXCard(containerColor = colors.sky, contentPadding = 18.dp) {
            Column(
                Modifier.fillMaxWidth().heightIn(min = 102.dp),
                verticalArrangement = Arrangement.spacedBy(
                    6.dp,
                    androidx.compose.ui.Alignment.CenterVertically
                )
            ) {
                Icon(
                    painterResource(cluster.galleryIcon),
                    null,
                    Modifier.size(34.dp),
                    tint = colors.blueText
                )
                Text(
                    stringResource(
                        R.string.gallery_permission_can_use,
                        stringResource(cluster.titleRes)
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.blueText
                )
                Text(
                    stringResource(cluster.purposeRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.blueText
                )
            }
        }
        SecureXSectionTitle(
            stringResource(R.string.gallery_permission_edit),
            Modifier.padding(top = 9.dp)
        )
        SecureXGuideSteps(
            listOf(
                stringResource(R.string.gallery_permission_open_app),
                stringResource(
                    R.string.gallery_permission_choose,
                    stringResource(cluster.titleRes)
                ),
                stringResource(R.string.gallery_permission_choice)
            )
        )
        if (incomplete) CompactPermissionScope()
        if (settingsFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(UiR.string.health_settings_failed)
            )
        }
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.gallery_permission_impact))
    }
}

internal val PermissionCluster.shortPurposeRes: Int? get() = when (this) {
    PermissionCluster.CAMERA -> R.string.gallery_camera_uses
    PermissionCluster.MICROPHONE -> R.string.gallery_mic_uses
    else -> null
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
