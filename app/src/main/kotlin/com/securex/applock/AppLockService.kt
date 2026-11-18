package com.securex.applock

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import com.securex.core.domain.applock.AppLockRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object AppLockRuntime {
    internal var biometricPromptActive: Boolean = false
    internal val mutableReady = MutableStateFlow(false)
    val ready = mutableReady.asStateFlow()
    internal val mutableLaunchBlocked = MutableStateFlow(false)
    val launchBlocked = mutableLaunchBlocked.asStateFlow()
}

/** Foreground package events only. Never request window content, text or interaction capability. */
@AndroidEntryPoint
class AppLockService : AccessibilityService() {
    @Inject lateinit var repository: AppLockRepository
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var receiverRegistered = false
    private var configurationJob: Job? = null
    private val exclusions by lazy { appLockExclusions(this) }
    private val screenOff = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) repository.clearSession()
        }
    }
    override fun onServiceConnected() {
        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = 0
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 50
            flags = 0
        }
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        if (!receiverRegistered) {
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(screenOff, filter, RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(screenOff, filter)
            }
            receiverRegistered = true
        }
        configurationJob?.cancel()
        configurationJob = scope.launch {
            repository.load()
            repository.configuration.collect { config ->
                AppLockRuntime.mutableReady.value = lockObservationEnabled(config)
                serviceInfo = serviceInfo.apply {
                    eventTypes = if (lockObservationEnabled(config)) {
                        AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                    } else {
                        0
                    }
                }
            }
        }
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!lockObservationEnabled(repository.configuration.value)) return
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val name = event.packageName?.toString() ?: return
        if (isSystemAuthenticationSurface(this, name, AppLockRuntime.biometricPromptActive)) return
        if (name in exclusions) {
            if (name != packageName && name !in setOf("android", "com.android.systemui")) {
                repository.foregroundChanged(name)
            }
            return
        }
        repository.foregroundChanged(name)
        if (!repository.requestLock(name)) return
        try {
            startActivity(
                Intent(this, AppLockActivity::class.java).putExtra(AppLockActivity.ENFORCE, true)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
            AppLockRuntime.mutableLaunchBlocked.value = false
        } catch (_: Exception) {
            repository.clearSession()
            AppLockRuntime.mutableLaunchBlocked.value = true
        }
    }
    override fun onInterrupt() {
        repository.clearSession()
        // Android interrupted accessibility feedback, not the service binding. It may never
        // call onServiceConnected again, so do not permanently mark this live service inactive.
    }
    override fun onUnbind(intent: Intent?): Boolean {
        disconnect()
        return super.onUnbind(intent)
    }
    private fun disconnect() {
        configurationJob?.cancel()
        configurationJob = null
        repository.clearSession()
        AppLockRuntime.mutableReady.value = false
        AppLockRuntime.mutableLaunchBlocked.value = false
    }
    override fun onDestroy() {
        if (receiverRegistered) unregisterReceiver(screenOff)
        scope.cancel()
        disconnect()
        super.onDestroy()
    }
}

/** Successful explicit setup is the durable opt-in; unreadable or absent setup grants nothing. */
internal fun lockObservationEnabled(
    config: com.securex.core.domain.applock.AppLockConfiguration
): Boolean = config.configured && !config.loading && !config.readFailed
