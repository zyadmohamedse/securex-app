package com.securex.feature.securityscore

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
internal fun WatchStatus() {
    val ctx = LocalContext.current
    var enabled by remember { mutableStateOf(false) }
    LifecycleResumeEffect(ctx) {
        val manager = ctx.getSystemService(android.app.NotificationManager::class.java)
        enabled =
            ctx.getSharedPreferences("sms_watch", Context.MODE_PRIVATE).getBoolean("on", false) &&
            ctx.getSharedPreferences("sms_watch", Context.MODE_PRIVATE)
                .getLong("test_until", Long.MAX_VALUE) > System.currentTimeMillis() &&
            ctx.checkSelfPermission(Manifest.permission.RECEIVE_SMS) ==
            PackageManager.PERMISSION_GRANTED &&
            manager?.areNotificationsEnabled() == true &&
            manager.getNotificationChannel("sms_security")?.importance !=
            android.app.NotificationManager.IMPORTANCE_NONE
        onPauseOrDispose {}
    }
    Text(stringResource(if (enabled) R.string.watch_active else R.string.watch_inactive))
}
