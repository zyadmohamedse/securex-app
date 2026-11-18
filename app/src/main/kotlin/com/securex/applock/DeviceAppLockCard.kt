package com.securex.applock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun DeviceAppLockCard(onOpen: () -> Unit) {
    val connected by AppLockRuntime.ready.collectAsStateWithLifecycle()
    val blocked by AppLockRuntime.launchBlocked.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var accessGranted by remember { mutableStateOf(false) }
    LifecycleResumeEffect(context) {
        accessGranted = ownAppLockAccessGranted(context)
        onPauseOrDispose {}
    }
    com.securex.feature.applock.DeviceAppLockCard(connected, blocked, accessGranted, onOpen)
}
