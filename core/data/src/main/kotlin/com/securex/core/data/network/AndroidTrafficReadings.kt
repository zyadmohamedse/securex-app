package com.securex.core.data.network

import android.app.AppOpsManager
import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.os.Build
import android.os.Process
import android.os.RemoteException
import android.os.SystemClock
import com.securex.core.domain.network.AppTrafficTotal
import com.securex.core.domain.network.TrafficBytes
import com.securex.core.domain.network.TrafficInterval
import com.securex.core.domain.network.TrafficPeriod
import com.securex.core.domain.network.TrafficReadings
import com.securex.core.domain.network.TrafficSample
import com.securex.core.domain.network.TrafficUsage
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Android owns the counters. Reads retain only totals for visible packages in the current profile. */
@Suppress("DEPRECATION") // The network-type overload is public across the supported SDKs.
class AndroidTrafficReadings @Inject constructor(@ApplicationContext private val context: Context) :
    TrafficReadings {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)

    override fun sample(): TrafficSample? {
        if (Build.VERSION.SDK_INT >= 31) {
            val network = connectivity?.activeNetwork
            val caps = network?.let { connectivity?.getNetworkCapabilities(it) }
            val name = if (network != null &&
                caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == false
            ) {
                connectivity?.getLinkProperties(network)?.interfaceName
            } else {
                null
            }
            if (name != null && network != null) {
                val arrived = TrafficStats.getRxBytes(name)
                val departed = TrafficStats.getTxBytes(name)
                if (arrived >= 0 && departed >= 0 && connectivity?.activeNetwork == network) {
                    return TrafficSample(
                        TrafficBytes(arrived, departed),
                        SystemClock.elapsedRealtime(),
                        network.networkHandle
                    )
                }
            }
        }
        val received = TrafficStats.getTotalRxBytes()
        val sent = TrafficStats.getTotalTxBytes()
        if (received < 0 || sent < 0) return null
        return TrafficSample(TrafficBytes(received, sent), SystemClock.elapsedRealtime())
    }

    override suspend fun usage(packages: Set<String>, period: TrafficPeriod): TrafficUsage =
        withContext(Dispatchers.IO) {
            val ops =
                context.getSystemService(AppOpsManager::class.java)
                    ?: return@withContext TrafficUsage.Unavailable
            val manager =
                context.getSystemService(NetworkStatsManager::class.java)
                    ?: return@withContext TrafficUsage.Unavailable
            val end = System.currentTimeMillis()
            val windows = period.windows(end, ZoneId.systemDefault())
            try {
                fun hasAccess(): Boolean = ops.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                ) ==
                    AppOpsManager.MODE_ALLOWED
                if (!hasAccess()) return@withContext TrafficUsage.NeedsAccess
                val byUid = packages.mapNotNull { name ->
                    ensureActive()
                    try {
                        context.packageManager.getApplicationInfo(name, 0).uid to name
                    } catch (_: PackageManager.NameNotFoundException) {
                        null
                    }
                }.groupBy({ it.first }, { it.second })
                val totals = mutableMapOf<Int, TrafficBytes>()
                val mobile = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                val types = if (mobile) {
                    listOf(ConnectivityManager.TYPE_WIFI, ConnectivityManager.TYPE_MOBILE)
                } else {
                    listOf(ConnectivityManager.TYPE_WIFI)
                }
                val bytesByWindow = mutableListOf<Map<Int, TrafficBytes>>()
                val intervals = windows.map { window ->
                    val windowTotals = mutableMapOf<Int, TrafficBytes>()
                    var intervalBytes: TrafficBytes? = null
                    for (type in types) {
                        ensureActive()
                        val stats =
                            manager.querySummary(type, null, window.startMillis, window.endMillis)
                                ?: return@withContext TrafficUsage.Unavailable
                        stats.use {
                            val bucket = NetworkStats.Bucket()
                            while (stats.hasNextBucket() && stats.getNextBucket(bucket)) {
                                ensureActive()
                                if (bucket.uid !in byUid || bucket.rxBytes < 0 ||
                                    bucket.txBytes < 0
                                ) {
                                    continue
                                }
                                val bytes = TrafficBytes(bucket.rxBytes, bucket.txBytes)
                                totals.merge(bucket.uid, bytes, TrafficBytes::plus)
                                windowTotals.merge(bucket.uid, bytes, TrafficBytes::plus)
                                intervalBytes = (intervalBytes ?: TrafficBytes(0, 0)) + bytes
                            }
                        }
                    }
                    bytesByWindow.add(windowTotals)
                    TrafficInterval(window, intervalBytes)
                }
                if (!hasAccess()) return@withContext TrafficUsage.NeedsAccess
                TrafficUsage.Available(
                    byUid.mapNotNull { (uid, names) ->
                        totals[uid]?.let { bytes ->
                            AppTrafficTotal(
                                names.toSet(),
                                bytes,
                                windows.mapIndexed { index, window ->
                                    TrafficInterval(window, bytesByWindow[index][uid])
                                }
                            )
                        }
                    },
                    mobileIncluded = mobile,
                    intervals = intervals
                )
            } catch (_: SecurityException) {
                TrafficUsage.NeedsAccess
            } catch (_: RemoteException) {
                TrafficUsage.Unavailable
            } catch (_: IllegalStateException) {
                TrafficUsage.Unavailable
            }
        }
}
