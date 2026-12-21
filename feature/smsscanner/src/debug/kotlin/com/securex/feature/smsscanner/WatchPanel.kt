package com.securex.feature.smsscanner

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.ui.content.ContentButton
import com.securex.core.ui.content.ContentButtonStyle
import com.securex.core.ui.content.ContentNote

@Composable
internal fun WatchPanel() {
    val ctx = LocalContext.current
    val prefs = remember(ctx) { ctx.getSharedPreferences("sms_watch", Context.MODE_PRIVATE) }
    val needed = remember {
        buildList {
            add(Manifest.permission.RECEIVE_SMS)
            if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
        }.toTypedArray()
    }
    fun allowed() =
        needed.all { ctx.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED } &&
            ctx.getSystemService(android.app.NotificationManager::class.java)?.let {
                it.areNotificationsEnabled() &&
                    it.getNotificationChannel("sms_security")?.importance !=
                    android.app.NotificationManager.IMPORTANCE_NONE
            } == true
    fun optedIn() = prefs.getBoolean("on", false) &&
        prefs.getLong("test_until", Long.MAX_VALUE) > System.currentTimeMillis()
    var active by remember { mutableStateOf(optedIn()) }
    var failed by remember { mutableStateOf(false) }
    fun update(enabled: Boolean) {
        active = enabled && allowed()
        failed = enabled && !active
        prefs.edit().remove("test_until").putBoolean("on", active).apply()
        if (!active) ctx.getSystemService(android.app.NotificationManager::class.java)?.cancel(124)
    }
    LifecycleResumeEffect(ctx) {
        active = optedIn()
        if (active && !allowed()) update(true)
        onPauseOrDispose {}
    }
    val request =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            update(true)
        }
    ContentNote(
        SecureXIcons.Info,
        stringResource(if (failed) R.string.watch_denied else R.string.watch_explain),
        Tone.CAUTION
    )
    ContentButton(
        stringResource(if (active) R.string.watch_off else R.string.watch_on),
        SecureXIcons.Alert,
        {
            if (active) {
                update(false)
            } else if (allowed()) {
                update(true)
            } else {
                request.launch(needed)
            }
        },
        ContentButtonStyle.OUTLINE
    )
}
