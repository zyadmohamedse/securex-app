package com.securex.navigation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.securex.core.model.health.HealthAction
import com.securex.feature.securityscore.ManualCheck

/** Network repair opens the actual Wi-Fi controls instead of an informational app subpage. */
internal fun openWifiSettings(context: Context): Boolean {
    try {
        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
        return true
    } catch (_: ActivityNotFoundException) {
        return openHealthSettings(context, HealthAction.NETWORK_SETTINGS)
    } catch (_: SecurityException) {
        return openHealthSettings(context, HealthAction.NETWORK_SETTINGS)
    }
}

internal fun openHealthSettings(context: Context, action: HealthAction): Boolean {
    val settingsAction = when (action) {
        HealthAction.SECURITY_SETTINGS -> Settings.ACTION_SECURITY_SETTINGS
        HealthAction.SYSTEM_SETTINGS -> Settings.ACTION_SETTINGS
        HealthAction.DEVELOPER_SETTINGS -> Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
        HealthAction.NETWORK_SETTINGS -> Settings.ACTION_WIRELESS_SETTINGS
    }
    val targets = when {
        action == HealthAction.DEVELOPER_SETTINGS -> listOf(
            settingsAction,
            Settings.ACTION_SETTINGS
        )

        action == HealthAction.NETWORK_SETTINGS && Build.VERSION.SDK_INT >= 29 ->
            listOf(Settings.Panel.ACTION_INTERNET_CONNECTIVITY, settingsAction)

        else -> listOf(settingsAction)
    }
    return openSettings(context, targets)
}

internal fun openPrivateDnsSetup(context: Context): Boolean =
    openSettings(context, listOf(Settings.ACTION_WIRELESS_SETTINGS, Settings.ACTION_SETTINGS))

internal fun openDeveloperOptions(context: Context): Boolean =
    openSettings(context, listOf(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))

internal fun openManualCheck(context: Context, check: ManualCheck): Boolean {
    val target = when (check) {
        ManualCheck.DISPLAY -> Settings.ACTION_DISPLAY_SETTINGS

        ManualCheck.CLOCK -> Settings.ACTION_DATE_SETTINGS

        ManualCheck.UPDATES -> if (Build.VERSION.SDK_INT >= 37) {
            Settings.ACTION_SYSTEM_UPDATE_SETTINGS
        } else {
            Settings.ACTION_SETTINGS
        }
    }
    return openSettings(context, listOf(target, Settings.ACTION_SETTINGS).distinct())
}

private fun openSettings(context: Context, targets: List<String>): Boolean {
    for (target in targets) {
        try {
            context.startActivity(Intent(target))
            return true
        } catch (_: ActivityNotFoundException) {
            // Try the next public Settings destination, if available.
        } catch (_: SecurityException) {
            // OEM restrictions must not crash the caller or resolve a finding.
        }
    }
    return false
}
