package com.securex.feature.permissioninspector

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.PermissionCluster
import com.securex.core.model.SpecialAccess
import com.securex.core.ui.R as UiR

@Composable
internal fun InspectorScope(incomplete: Boolean) {
    com.securex.core.designsystem.component.SecureXScopeCaption(
        SecureXIcons.Info,
        stringResource(R.string.inspector_scope)
    )
    if (incomplete) {
        com.securex.core.designsystem.component.SecureXNote(
            SecureXIcons.Alert,
            stringResource(R.string.inspector_incomplete)
        )
    }
}

internal val SpecialAccess.titleRes: Int get() = when (this) {
    SpecialAccess.ACCESSIBILITY -> R.string.inspector_accessibility
    SpecialAccess.OVERLAY -> R.string.inspector_overlay
    SpecialAccess.DEVICE_ADMIN -> R.string.inspector_admin
    SpecialAccess.NOTIFICATION_LISTENER -> R.string.inspector_listener
    SpecialAccess.INSTALL_UNKNOWN_APPS -> R.string.inspector_install
}

internal val PermissionCluster.titleRes: Int get() = when (this) {
    PermissionCluster.CAMERA -> R.string.inspector_camera
    PermissionCluster.MICROPHONE -> R.string.inspector_microphone
    PermissionCluster.LOCATION -> R.string.inspector_location
    PermissionCluster.CONTACTS -> R.string.inspector_contacts
    PermissionCluster.CALENDAR -> R.string.inspector_calendar
    PermissionCluster.MESSAGES -> R.string.inspector_messages
    PermissionCluster.PHONE -> R.string.inspector_phone
    PermissionCluster.MEDIA -> R.string.inspector_media
    PermissionCluster.NOTIFICATIONS -> R.string.inspector_notifications
    PermissionCluster.NEARBY -> R.string.inspector_nearby
    PermissionCluster.CALL_LOG -> R.string.inspector_call_log
    PermissionCluster.ACTIVITY -> R.string.inspector_activity
    PermissionCluster.SENSORS -> R.string.inspector_sensors
    PermissionCluster.PHOTOS -> R.string.inspector_photos
    PermissionCluster.AUDIO -> R.string.inspector_audio
}

@Composable
internal fun AppAccessDetails(app: InspectedApp, newlyVisible: Boolean) {
    var access by remember(app.packageName) { mutableStateOf(false) }
    var source by remember(app.packageName) { mutableStateOf(false) }
    val open = stringResource(UiR.string.redesign_expanded)
    val closed = stringResource(UiR.string.redesign_collapsed)
    val none = stringResource(R.string.inspector_none_observed)
    val enabled = app.reportedEnabledSpecialAccess.sortedBy { it.ordinal }
        .map { stringResource(it.titleRes) }.joinToString(" · ")
    SecureXDisclosure(
        stringResource(R.string.gallery_special_title),
        access,
        { access = !access },
        if (access) open else closed,
        icon = Art.drawable.sx_solar_profile,
        supporting = if (enabled.isEmpty()) {
            none
        } else {
            stringResource(R.string.gallery_app_reported_access, enabled)
        }
    ) {
        val declared = app.declaredSpecialAccess.sortedBy { it.ordinal }
            .map { stringResource(it.titleRes) }.joinToString(" · ")
        SecureXNavRow(
            Art.drawable.sx_solar_layers,
            stringResource(R.string.access_declaration),
            supporting = declared.ifEmpty { none },
            tone = Tone.BRAND
        )
        SecureXNavRow(
            Art.drawable.sx_solar_eye,
            stringResource(R.string.access_reported),
            supporting = enabled.ifEmpty { none },
            tone = Tone.INFO
        )
        SecureXScopeCaption(
            Art.drawable.sx_solar_info,
            stringResource(R.string.gallery_special_scope)
        )
        SecureXScopeCaption(Art.drawable.sx_solar_question, stringResource(R.string.access_absent))
    }
    SecureXDisclosure(
        stringResource(R.string.gallery_install_source),
        source,
        { source = !source },
        if (source) open else closed,
        icon = Art.drawable.sx_solar_box,
        supporting = stringResource(R.string.gallery_android_source)
    ) {
        val installer = when (app.installSource) {
            InstallSourceStatus.REPORTED -> "\u2066${app.installerPackageName.orEmpty()}\u2069"
            InstallSourceStatus.UNKNOWN -> stringResource(R.string.inspector_source_unknown)
            InstallSourceStatus.UNSUPPORTED -> stringResource(R.string.inspector_source_unsupported)
        }
        Text("\u2066${app.packageName}\u2069", style = MaterialTheme.typography.titleSmall)
        Text(installer)
        app.firstInstallTimeMillis?.let {
            Text(stringResource(R.string.inspector_installed, "\u2066${secureXDateTime(it)}\u2069"))
        }
        if (newlyVisible) Text(stringResource(R.string.inspector_newly_visible))
        SecureXScopeCaption(
            Art.drawable.sx_solar_info,
            stringResource(R.string.access_installer_limit)
        )
    }
}

@Composable
internal fun InspectorAppRow(
    app: InspectedApp,
    newlyVisible: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val grants = app.grantedClusters.sortedBy { it.ordinal }.map { stringResource(it.titleRes) }
        .joinToString(stringResource(R.string.inspector_separator))
    val detail = if (grants.isNotEmpty()) {
        stringResource(R.string.inspector_grants, grants)
    } else {
        stringResource(R.string.inspector_none_observed)
    }
    val enabledAccess = app.reportedEnabledSpecialAccess.sortedBy { it.ordinal }
        .map {
            stringResource(it.titleRes)
        }.joinToString(stringResource(R.string.inspector_separator))
    val declared = app.declaredSpecialAccess.sortedBy { it.ordinal }
        .map {
            stringResource(it.titleRes)
        }.joinToString(stringResource(R.string.inspector_separator))
    val summary = listOf(
        detail,
        if (enabledAccess.isNotEmpty()) {
            stringResource(
                R.string.inspector_enabled_short,
                enabledAccess
            )
        } else {
            ""
        },
        if (declared.isNotEmpty()) {
            stringResource(
                R.string.inspector_declared_short,
                declared
            )
        } else {
            ""
        }
    )
        .filter { it.isNotEmpty() }.joinToString("\n")
    SecureXNavRow(
        SecureXIcons.Apps,
        app.displayName?.take(80) ?: stringResource(R.string.consumer_app),
        supporting = summary,
        onClick = onClick,
        enabled = enabled,
        leading = { com.securex.core.ui.InstalledAppIcon(app.packageName) }
    )
}
