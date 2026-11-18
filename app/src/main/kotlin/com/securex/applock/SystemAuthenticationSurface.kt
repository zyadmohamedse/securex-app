package com.securex.applock

import android.content.Context
import android.content.pm.ApplicationInfo

/** Ignore only a known preinstalled OEM prompt while our native biometric request is active.
 * Other foreground apps still invalidate the pending target; this never authorizes an unlock.
 */
internal fun isSystemAuthenticationSurface(
    context: Context,
    name: String,
    promptActive: Boolean
): Boolean {
    if (!promptActive || name !in setOf("com.samsung.android.biometrics.app.setting")) return false
    return try {
        val info = context.packageManager.getApplicationInfo(name, 0)
        info.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
    } catch (_: Exception) {
        false
    }
}
