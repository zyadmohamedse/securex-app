package com.securex.applock

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings

internal fun appLockSettingsIntent(context: Context): Intent =
    Intent("android.settings.ACCESSIBILITY_DETAILS_SETTINGS").putExtra(
        Intent.EXTRA_COMPONENT_NAME,
        ComponentName(context, AppLockService::class.java).flattenToString()
    )

/** OEMs can omit the AOSP details handler; preserve a visible, supported manual fallback. */
internal fun openAppLockSettings(context: Context): Boolean {
    for (intent in listOf(
        appLockSettingsIntent(context),
        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    )) {
        try {
            context.startActivity(intent)
            return true
        } catch (_: ActivityNotFoundException) {
            // Try the public accessibility list.
        } catch (_: SecurityException) {
            // A vendor may restrict the details action.
        }
    }
    return false
}

/** Enabled is permission only, not evidence that Android has bound the service. */
internal fun ownAppLockAccessGranted(context: android.content.Context): Boolean {
    val manager =
        context.getSystemService(android.view.accessibility.AccessibilityManager::class.java)
            ?: return false
    val expected = android.content.ComponentName(context, AppLockService::class.java)
    return manager.getEnabledAccessibilityServiceList(
        android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK
    ).any { info ->
        val service = info.resolveInfo?.serviceInfo
        service != null &&
            android.content.ComponentName(service.packageName, service.name) == expected
    }
}
