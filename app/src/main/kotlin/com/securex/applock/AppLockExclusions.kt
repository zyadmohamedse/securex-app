package com.securex.applock

import android.content.Context
import android.content.Intent
import android.provider.Settings

/** Keep recovery, phone and privilege controls accessible through narrowly scoped handler queries. */
internal fun appLockExclusions(context: Context): Set<String> = buildSet {
    addAll(
        listOf(
            context.packageName, "android", "com.android.settings", "com.android.systemui",
            "com.android.permissioncontroller", "com.google.android.permissioncontroller",
            "com.android.dialer", "com.google.android.dialer", "com.android.phone"
        )
    )
    for (request in listOf(
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
        Intent(Settings.ACTION_SETTINGS),
        Intent(Intent.ACTION_DIAL)
    )) {
        try {
            context.packageManager.resolveActivity(
                request,
                0
            )?.activityInfo?.packageName?.let(::add)
        } catch (_: Exception) {
            // Preserve known essential exclusions when an OEM cannot resolve a handler.
        }
    }
}
