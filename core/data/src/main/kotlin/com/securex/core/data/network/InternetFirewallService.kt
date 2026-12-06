package com.securex.core.data.network

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.system.Os
import android.system.OsConstants
import android.system.StructPollfd
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.securex.core.data.R
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallStatus
import dagger.hilt.android.AndroidEntryPoint
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import kotlin.concurrent.thread
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Local discard-only VPN. Never forwards, logs or persists packets. */
@AndroidEntryPoint
class InternetFirewallService : VpnService() {
    @Inject lateinit var controller: AndroidInternetFirewall
    private val packetCount = AtomicLong(0)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var command: Job? = null
    private var session: DiscardSession? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            command?.cancel()
            closeTunnel()
            val run = controller.generation
            command = scope.launch {
                var saveFailed = false
                try {
                    val state = controller.state.value
                    val packages = if (controller.clearSelectionOnStop) {
                        emptySet()
                    } else {
                        state.selectedPackages
                    }
                    controller.rules.write(SavedFirewallRules(false, packages, state.mode))
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    saveFailed = true
                }
                controller.stopped(run, saveFailed)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelfResult(startId)
            }
            return START_NOT_STICKY
        }
        try {
            showNotification(active = session != null)
        } catch (_: Exception) {
            closeTunnel()
            controller.failed(keepActive = false)
            stopSelf()
            return START_NOT_STICKY
        }
        command?.cancel()
        command = scope.launch {
            if (intent == null) {
                controller.resumeSaved()
                if (controller.state.value.status !=
                    FirewallStatus.STARTING
                ) {
                    stopSelfResult(startId)
                }
            } else {
                applyRules(startId)
            }
        }
        return START_STICKY
    }

    private suspend fun applyRules(startId: Int) {
        val run = controller.generation
        val previous = controller.state.value.selectedPackages
        val previousMode = controller.state.value.mode
        val hadSession = session != null
        var wrote = false
        try {
            if (prepare(this) != null || controller.state.value.status !in
                setOf(FirewallStatus.STARTING, FirewallStatus.UPDATING)
            ) {
                throw IOException()
            }
            val requested = controller.pendingPackages
            val mode = controller.pendingMode
            controller.rules.write(SavedFirewallRules(true, requested, mode))
            wrote = true
            if (run != controller.generation) return
            // establish() replaces the system interface only on success. Keep the old FD until then.
            val opened = createDiscardTunnel(requested, mode) ?: throw IOException()
            closeTunnel()
            if (!hadSession) packetCount.set(0)
            val next = DiscardSession(opened, run)
            session = next
            controller.active(run)
            showNotification(active = true)
            next.worker = thread(name = "securex-local-firewall", isDaemon = true) { discard(next) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            val kept = hadSession && session?.generation != run
            if (!kept) closeTunnel()
            if (wrote) {
                try {
                    controller.rules.write(SavedFirewallRules(kept, previous, previousMode))
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) { /* Report the operational/save failure together. */ }
            }
            controller.failed(run, keepActive = kept)
            if (!kept) {
                stopSelfResult(startId)
            }
        }
    }

    private fun discard(current: DiscardSession) {
        var lastPublished = SystemClock.elapsedRealtime()
        try {
            val poll = StructPollfd().apply {
                fd = current.descriptor.fileDescriptor
                events = OsConstants.POLLIN.toShort()
            }
            val buffer = ByteArray(32767)
            while (current.running.get()) {
                if (Os.poll(arrayOf(poll), 100) > 0) {
                    if (poll.revents.toInt() and OsConstants.POLLIN == 0) throw IOException()
                    val count = Os.read(current.descriptor.fileDescriptor, buffer, 0, buffer.size)
                    if (count <= 0) throw IOException()
                    packetCount.incrementAndGet()
                    controller.recordBlocked(buffer, count, current.generation)
                }
                val now = SystemClock.elapsedRealtime()
                if (now - lastPublished >= 500) {
                    controller.discarded(current.generation, packetCount.get())
                    lastPublished = now
                }
            }
        } catch (_: Exception) {
            if (current.running.getAndSet(false)) {
                scope.launch {
                    if (session === current) {
                        closeTunnel()
                        controller.failed(current.generation, keepActive = false)
                        stopSelf()
                    }
                }
            }
        }
    }

    private fun showNotification(active: Boolean = false) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                getString(R.string.firewall_service_name),
                NotificationManager.IMPORTANCE_LOW
            )
        )
        ServiceCompat.startForeground(
            this,
            7201,
            notification(active = active),
            if (Build.VERSION.SDK_INT >= 34) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SYSTEM_EXEMPTED
            } else {
                0
            }
        )
    }

    private fun notification(active: Boolean): android.app.Notification {
        val stop = PendingIntent.getService(
            this,
            0,
            Intent(this, InternetFirewallService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle(getString(R.string.firewall_service_name))
            .setContentText(
                getString(
                    if (active) {
                        R.string.firewall_service_running
                    } else {
                        R.string.firewall_service_starting
                    }
                )
            )
            .setOngoing(true)
            .addAction(0, getString(R.string.firewall_service_stop), stop).build()
    }

    private fun closeTunnel() {
        val current = session ?: return
        session = null
        current.running.set(false)
        controller.discarded(current.generation, packetCount.get())
        try {
            current.descriptor.close()
        } catch (_: IOException) { /* Never log packet or platform exception details. */ }
        current.worker?.interrupt()
    }

    override fun onRevoke() {
        controller.stop()
    }

    override fun onDestroy() {
        command?.cancel()
        closeTunnel()
        scope.cancel()
        if (controller.state.value.status !=
            FirewallStatus.FAILED
        ) {
            controller.stopped(controller.generation)
        }
        super.onDestroy()
    }

    private class DiscardSession(val descriptor: ParcelFileDescriptor, val generation: Long) {
        val running = AtomicBoolean(true)
        var worker: Thread? = null
    }

    companion object {
        private const val CHANNEL = "local-internet-firewall"
        internal const val ACTION_STOP = "com.securex.firewall.STOP"
    }
}

/** Kept independently callable so host tests can inspect the actual Android Builder calls. */
internal fun VpnService.createDiscardTunnel(
    selectedPackages: Set<String>,
    mode: FirewallMode = FirewallMode.ALLOW_SELECTED
): ParcelFileDescriptor? {
    require(mode != FirewallMode.BLOCK_SELECTED || selectedPackages.isNotEmpty())
    val builder = Builder().setSession(getString(R.string.firewall_service_name))
        .setMtu(1500).addAddress("10.203.0.2", 32).addAddress("fd53:ec00::2", 128)
        .addRoute("0.0.0.0", 0).addRoute("::", 0)
        .addDnsServer("10.203.0.1").setBlocking(false)
    // Excluded apps use ordinary internet. All other covered traffic is discarded.
    selectedPackages.forEach {
        when (mode) {
            FirewallMode.ALLOW_SELECTED -> builder.addDisallowedApplication(it)
            FirewallMode.BLOCK_SELECTED -> builder.addAllowedApplication(it)
        }
    }
    return builder.establish()
}
