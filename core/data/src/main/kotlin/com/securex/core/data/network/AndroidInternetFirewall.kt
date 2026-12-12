package com.securex.core.data.network

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.core.content.ContextCompat
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.domain.network.InternetFirewall
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

@Singleton
class AndroidInternetFirewall @Inject constructor(
    @ApplicationContext private val context: Context
) : InternetFirewall {
    private val mutableState = MutableStateFlow(FirewallState())
    internal val rules = FirewallRuleStore(context)
    internal var pendingPackages: Set<String> = emptySet()
        private set
    internal var pendingMode = FirewallMode.ALLOW_SELECTED
        private set
    internal var clearSelectionOnStop = false
        private set
    internal var generation: Long = 0
        private set
    override val state = mutableState.asStateFlow()
    private var savingRules = false

    override suspend fun saveRules(selectedPackages: Set<String>, mode: FirewallMode) {
        synchronized(this) {
            check(!savingRules)
            if (state.value.status == FirewallStatus.ACTIVE) {
                check(state.value.mode == mode)
                check(mode != FirewallMode.BLOCK_SELECTED || selectedPackages.isNotEmpty())
                start(selectedPackages, mode)
                return
            }
            check(
                state.value.status == FirewallStatus.OFF ||
                    state.value.status == FirewallStatus.FAILED
            )
            savingRules = true
        }
        withContext(NonCancellable) {
            try {
                rules.read() // Preserve unreadable configuration for recovery.
                rules.write(SavedFirewallRules(false, selectedPackages, mode))
                synchronized(this@AndroidInternetFirewall) {
                    generation++
                    mutableState.value = state.value.copy(
                        status = FirewallStatus.OFF,
                        selectedPackages = selectedPackages.toSet(),
                        mode = mode,
                        configurationError = false
                    )
                }
            } finally {
                synchronized(this@AndroidInternetFirewall) { savingRules = false }
            }
        }
    }

    override suspend fun restore() {
        val run = synchronized(this) { generation }
        val saved = try {
            rules.read()
        } catch (failure: java.io.IOException) {
            failed()
            throw failure
        }
        synchronized(this) {
            if (!savingRules && run == generation && state.value.status == FirewallStatus.OFF) {
                mutableState.value =
                    state.value.copy(selectedPackages = saved.packages, mode = saved.mode)
            }
        }
    }

    internal suspend fun resumeSaved() {
        val run = synchronized(this) {
            if (savingRules || state.value.status != FirewallStatus.OFF) return
            generation
        }
        try {
            val saved = rules.read()
            synchronized(this) {
                // A new user action takes precedence over a delayed boot or service restart.
                if (savingRules || run != generation || state.value.status != FirewallStatus.OFF) {
                    return
                }
                if (saved.enabled) start(saved.packages, saved.mode)
            }
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed(run)
        }
    }

    override suspend fun visibleApps(): List<FirewallApp> = withContext(Dispatchers.IO) {
        val manager = context.packageManager
        val helpers = NETWORK_HELPERS.mapNotNull { name ->
            try {
                manager.getApplicationInfo(name, 0)
            } catch (_: PackageManager.NameNotFoundException) {
                null
            }
        }
        val launchers = manager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            0
        ).asSequence().map { it.activityInfo.applicationInfo }
        (helpers.asSequence() + launchers).distinctBy { it.packageName }
            .take(MAX_VISIBLE_APPS)
            .map { info ->
                val names = listOf("ar", "en").mapNotNull { language ->
                    try {
                        val configuration = Configuration(context.resources.configuration)
                        configuration.setLocale(Locale.forLanguageTag(language))
                        val localized = context.createPackageContext(info.packageName, 0)
                            .createConfigurationContext(configuration).resources
                        if (info.labelRes != 0) localized.getString(info.labelRes) else null
                    } catch (_: Exception) {
                        null
                    }
                }
                FirewallApp(info.packageName, manager.getApplicationLabel(info).toString(), names)
            }
            .sortedBy { it.label.lowercase() }.toList()
    }

    @Synchronized
    override fun start(selectedPackages: Set<String>, mode: FirewallMode) {
        if (savingRules || state.value.status == FirewallStatus.STARTING ||
            state.value.status == FirewallStatus.UPDATING ||
            state.value.status == FirewallStatus.STOPPING
        ) {
            return
        }
        if (state.value.status == FirewallStatus.ACTIVE && state.value.mode != mode) return
        if (mode == FirewallMode.BLOCK_SELECTED && selectedPackages.isEmpty()) {
            if (state.value.status == FirewallStatus.ACTIVE) stop(clearSelection = true)
            return
        }
        if (selectedPackages.size > MAX_VISIBLE_APPS) {
            failed()
            return
        }
        generation++
        clearSelectionOnStop = false
        pendingPackages = selectedPackages.toSet()
        pendingMode = mode
        mutableState.value = state.value.copy(
            status = if (state.value.status == FirewallStatus.ACTIVE) {
                FirewallStatus.UPDATING
            } else {
                FirewallStatus.STARTING
            },
            discardedPackets = if (state.value.status ==
                FirewallStatus.ACTIVE
            ) {
                state.value.discardedPackets
            } else {
                0
            },
            startedAtMillis = if (state.value.status ==
                FirewallStatus.ACTIVE
            ) {
                state.value.startedAtMillis
            } else {
                null
            },
            configurationError = false
        )
        try {
            ContextCompat.startForegroundService(
                context,
                Intent(context, InternetFirewallService::class.java)
            )
        } catch (_: RuntimeException) {
            failed()
        }
    }

    override fun stop() = stop(clearSelection = false)

    private fun stop(clearSelection: Boolean) {
        val previous = state.value.status
        synchronized(this) {
            if (savingRules) return
            generation++
            clearSelectionOnStop = clearSelection
            mutableState.value = state.value.copy(status = FirewallStatus.STOPPING)
        }
        try {
            // A VPN can remain bound: stopService/onDestroy alone does not close its interface.
            context.startService(
                Intent(context, InternetFirewallService::class.java)
                    .setAction(InternetFirewallService.ACTION_STOP)
            )
        } catch (_: RuntimeException) {
            mutableState.value = state.value.copy(
                status = if (previous == FirewallStatus.ACTIVE ||
                    previous == FirewallStatus.UPDATING
                ) {
                    FirewallStatus.ACTIVE
                } else {
                    FirewallStatus.FAILED
                },
                configurationError = true
            )
        }
    }

    private val blockedAttempts = BlockedAttemptRecorder(context)

    override fun watchBlocked(packageName: String) = blockedAttempts.watch(packageName, state)

    internal fun recordBlocked(packet: ByteArray, size: Int, run: Long) {
        if (run == generation &&
            state.value.status == FirewallStatus.ACTIVE
        ) {
            blockedAttempts.record(packet, size)
        }
    }

    @Synchronized
    internal fun active(run: Long) {
        if (run != generation || state.value.status !in
            setOf(FirewallStatus.STARTING, FirewallStatus.UPDATING)
        ) {
            return
        }
        mutableState.value = state.value.copy(
            status = FirewallStatus.ACTIVE,
            selectedPackages = pendingPackages,
            mode = pendingMode,
            startedAtMillis = state.value.startedAtMillis ?: System.currentTimeMillis()
        )
    }

    @Synchronized
    internal fun discarded(run: Long, total: Long) {
        if (run == generation &&
            (
                state.value.status == FirewallStatus.ACTIVE ||
                    state.value.status == FirewallStatus.UPDATING ||
                    state.value.status == FirewallStatus.STOPPING
                )
        ) {
            mutableState.value = state.value.copy(discardedPackets = total)
        }
    }

    @Synchronized
    internal fun failed(
        run: Long = generation,
        keepActive: Boolean = state.value.status == FirewallStatus.UPDATING
    ) {
        if (run != generation || state.value.status == FirewallStatus.STOPPING) return
        mutableState.value = state.value.copy(
            status = if (keepActive) {
                FirewallStatus.ACTIVE
            } else {
                FirewallStatus.FAILED
            },
            configurationError = true
        )
    }

    @Synchronized
    internal fun stopped(run: Long, saveFailed: Boolean = false) {
        if (run != generation) return
        mutableState.value = state.value.copy(
            status = FirewallStatus.OFF,
            selectedPackages = if (clearSelectionOnStop &&
                !saveFailed
            ) {
                emptySet()
            } else {
                state.value.selectedPackages
            },
            configurationError = saveFailed
        )
        clearSelectionOnStop = false
    }

    companion object {
        const val MAX_VISIBLE_APPS = 500
        private val NETWORK_HELPERS = listOf(
            "com.google.android.gms",
            "com.google.android.gsf",
            "com.android.providers.downloads"
        )
    }
}
