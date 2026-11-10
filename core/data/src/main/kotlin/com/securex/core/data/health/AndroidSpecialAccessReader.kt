package com.securex.core.data.health

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.securex.core.model.SpecialAccess
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Caller-independent public observations. Never infer an absent package is disabled. */
class AndroidSpecialAccessReader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun read(): Map<SpecialAccess, Set<String>> = mapOf(
        SpecialAccess.ACCESSIBILITY to observe {
            context.getSystemService(AccessibilityManager::class.java)
                ?.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .orEmpty().mapNotNull { it.resolveInfo?.serviceInfo?.packageName }.toSet()
        },
        SpecialAccess.DEVICE_ADMIN to observe {
            context.getSystemService(DevicePolicyManager::class.java)?.activeAdmins
                .orEmpty().map { it.packageName }.toSet()
        },
        SpecialAccess.NOTIFICATION_LISTENER to observe {
            // Same backend as AndroidX, read afresh: its helper retains a process-wide stale
            // package set when this setting becomes null. Missing is unknown, never disabled.
            Settings.Secure.getString(context.contentResolver, ENABLED_NOTIFICATION_LISTENERS)
                ?.splitToSequence(':')
                ?.mapNotNull(ComponentName::unflattenFromString)
                ?.map { it.packageName }
                ?.toSet().orEmpty()
        }
    )

    private fun observe(read: () -> Set<String>): Set<String> = try {
        read()
    } catch (_: SecurityException) {
        emptySet()
    } catch (_: UnsupportedOperationException) {
        emptySet()
    }

    private companion object {
        // AndroidX compatibility key, not an SDK availability guarantee; see ADR-0010.
        const val ENABLED_NOTIFICATION_LISTENERS = "enabled_notification_listeners"
    }
}
