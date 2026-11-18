package com.securex.navigation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.securex.core.model.SpecialAccess

private val packagePattern = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+")

internal fun openInspectedAppSettings(context: Context, packageName: String): Boolean {
    if (packageName.length > 255 || !packagePattern.matches(packageName)) return false
    return openInspectorIntent(
        context,
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        )
    )
}

internal fun openSpecialAccessSettings(context: Context, access: SpecialAccess): Boolean {
    val action = when (access) {
        SpecialAccess.ACCESSIBILITY -> Settings.ACTION_ACCESSIBILITY_SETTINGS

        SpecialAccess.OVERLAY -> Settings.ACTION_MANAGE_OVERLAY_PERMISSION

        // Public security landing page; the owner chooses Device admin apps there.
        SpecialAccess.DEVICE_ADMIN -> Settings.ACTION_SECURITY_SETTINGS

        SpecialAccess.NOTIFICATION_LISTENER -> Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS

        SpecialAccess.INSTALL_UNKNOWN_APPS -> Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES
    }
    return openInspectorIntent(context, Intent(action))
}

private fun openInspectorIntent(context: Context, intent: Intent): Boolean = try {
    context.startActivity(intent)
    true
} catch (_: ActivityNotFoundException) {
    false
} catch (_: SecurityException) {
    false
}
