package com.securex.feature.permissioninspector

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.PermissionCluster
import com.securex.core.model.SpecialAccess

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
}

@Composable
internal fun InspectorAppDetails(app: InspectedApp, newlyVisible: Boolean) {
    val grants = app.grantedClusters.sortedBy { it.ordinal }.map { stringResource(it.titleRes) }
        .joinToString(stringResource(R.string.inspector_separator))
    val special = app.declaredSpecialAccess.sortedBy {
        it.ordinal
    }.map { stringResource(it.titleRes) }
        .joinToString(stringResource(R.string.inspector_separator))
    val none = stringResource(R.string.inspector_none_observed)
    val enabledAccess = app.reportedEnabledSpecialAccess.sortedBy { it.ordinal }
        .map {
            stringResource(it.titleRes)
        }.joinToString(stringResource(R.string.inspector_separator))
    val source = when (app.installSource) {
        InstallSourceStatus.REPORTED -> "\u2066${app.installerPackageName.orEmpty()}\u2069"
        InstallSourceStatus.UNKNOWN -> stringResource(R.string.inspector_source_unknown)
        InstallSourceStatus.UNSUPPORTED -> stringResource(R.string.inspector_source_unsupported)
    }
    val date =
        app.firstInstallTimeMillis?.let { secureXDateTime(it) }
            ?: none
    val details = listOf(
        stringResource(R.string.inspector_grants, grants.ifEmpty { none }),
        stringResource(R.string.inspector_declared, special.ifEmpty { none }),
        stringResource(R.string.inspector_reported_enabled, enabledAccess.ifEmpty { none }),
        stringResource(R.string.inspector_source, source),
        stringResource(R.string.inspector_installed, "\u2066$date\u2069"),
        if (newlyVisible) stringResource(R.string.inspector_newly_visible) else "",
        stringResource(R.string.inspector_app_action)
    ).filter { it.isNotEmpty() }.joinToString("\n")
    com.securex.core.designsystem.component.SecureXNote(
        SecureXIcons.Info,
        "\u2066${app.packageName}\u2069",
        body = details
    )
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
