package com.securex.core.data.network

import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.SystemClock
import android.system.OsConstants
import androidx.annotation.RequiresApi
import com.securex.core.domain.network.BlockedAttempt
import com.securex.core.domain.network.BlockedHistory
import com.securex.core.domain.network.ConnectionProtocol
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

/** One foreground observer. The actual drop path keeps its existing rules and counters. */
internal class BlockedAttemptRecorder(private val context: Context) {
    private class Watch(val uid: Int) {
        val entries = MutableStateFlow<List<BlockedAttempt>>(emptyList())
        var nextLookup = 0L
    }

    private val observer = AtomicReference<Watch?>()
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)

    fun watch(packageName: String, firewall: StateFlow<FirewallState>) = flow {
        val uid = if (Build.VERSION.SDK_INT >= 29 &&
            connectivity != null
        ) {
            withContext(Dispatchers.IO) {
                try {
                    val info = context.packageManager.getApplicationInfo(packageName, 0)
                    val aliases = context.packageManager.getPackagesForUid(info.uid)
                    if (aliases?.singleOrNull() == packageName) info.uid else null
                } catch (_: PackageManager.NameNotFoundException) {
                    null
                } catch (_: SecurityException) {
                    null
                }
            }
        } else {
            null
        }
        if (uid == null) {
            emit(BlockedHistory.Unavailable)
            return@flow
        }
        val watch = Watch(uid)
        observer.set(watch)
        try {
            emitAll(
                combine(firewall, watch.entries) { state, attempts ->
                    val selected = packageName in state.selectedPackages
                    val blocked = if (state.mode ==
                        FirewallMode.BLOCK_SELECTED
                    ) {
                        selected
                    } else {
                        !selected
                    }
                    if (state.status != FirewallStatus.ACTIVE || !blocked) {
                        watch.entries.value = emptyList()
                        BlockedHistory.Unavailable
                    } else {
                        BlockedHistory.Watching(attempts)
                    }
                }
            )
        } finally {
            observer.compareAndSet(watch, null)
        }
    }

    fun record(packet: ByteArray, size: Int) {
        if (Build.VERSION.SDK_INT < 29) return
        val watch = observer.get() ?: return
        val manager = connectivity ?: return
        val now = SystemClock.elapsedRealtime()
        if (now < watch.nextLookup) return
        val connection = discardedConnection(packet, size) ?: return
        watch.nextLookup = now + 125
        if (connectionOwner(manager, connection) != watch.uid) return
        val host = connection.destination.address?.hostAddress ?: return
        val protocol = if (connection.protocol ==
            OsConstants.IPPROTO_TCP
        ) {
            ConnectionProtocol.TCP
        } else {
            ConnectionProtocol.UDP
        }
        val port = connection.destination.port
        val item = BlockedAttempt(host, port, protocol, System.currentTimeMillis())
        watch.entries.value = (
            listOf(item) + watch.entries.value.filterNot {
                it.destination == host && it.port == port && it.protocol == protocol
            }
            ).take(30)
    }

    @RequiresApi(29)
    private fun connectionOwner(
        manager: ConnectivityManager,
        connection: DiscardedConnection
    ): Int? = try {
        manager.getConnectionOwnerUid(
            connection.protocol,
            connection.source,
            connection.destination
        )
    } catch (_: SecurityException) {
        null
    } catch (_: IllegalStateException) {
        null
    }
}
