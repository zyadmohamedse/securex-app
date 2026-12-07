package com.securex.core.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.DnsResolver
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.annotation.RequiresApi
import com.securex.core.domain.network.DnsDiagnostics
import com.securex.core.domain.network.ResolverNetworkFacts
import com.securex.core.domain.network.ResolverObservation
import com.securex.core.domain.network.ResolverOutcome
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

@Singleton
class AndroidDnsDiagnostics @Inject constructor(@ApplicationContext context: Context) :
    DnsDiagnostics {
    private val manager = context.getSystemService(ConnectivityManager::class.java)
    private val busy = AtomicBoolean()

    override suspend fun readFacts(): ResolverNetworkFacts = withContext(Dispatchers.IO) {
        try {
            val connectivity = manager ?: return@withContext ResolverNetworkFacts()
            val network = connectivity.activeNetwork ?: return@withContext ResolverNetworkFacts()
            val caps = connectivity.getNetworkCapabilities(network)
                ?: return@withContext ResolverNetworkFacts()
            val privateDns = if (Build.VERSION.SDK_INT >= 28) {
                try {
                    connectivity.getLinkProperties(network)?.isPrivateDnsActive
                } catch (_: SecurityException) {
                    null
                }
            } else {
                null
            }
            if (connectivity.activeNetwork != network) return@withContext ResolverNetworkFacts()
            ResolverNetworkFacts(
                connectionObserved = true,
                captivePortal = caps.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL
                ),
                validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
                privateDns = privateDns,
                canTest =
                    Build.VERSION.SDK_INT >= 29 &&
                        !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
            )
        } catch (_: SecurityException) {
            ResolverNetworkFacts()
        }
    }

    override suspend fun test(): ResolverObservation = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT <
            29
        ) {
            return@withContext ResolverObservation(ResolverOutcome.UNAVAILABLE)
        }
        if (!busy.compareAndSet(
                false,
                true
            )
        ) {
            return@withContext ResolverObservation(ResolverOutcome.BUSY)
        }
        try {
            val connectivity =
                manager ?: return@withContext ResolverObservation(ResolverOutcome.UNAVAILABLE)
            val network = connectivity.activeNetwork
                ?: return@withContext ResolverObservation(ResolverOutcome.UNAVAILABLE)
            val caps = connectivity.getNetworkCapabilities(network)
            if (caps == null || caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                return@withContext ResolverObservation(ResolverOutcome.UNAVAILABLE)
            }
            if (connectivity.activeNetwork !=
                network
            ) {
                return@withContext ResolverObservation(ResolverOutcome.NETWORK_CHANGED)
            }
            val started = SystemClock.elapsedRealtime()
            val result = withTimeoutOrNull(5_000) { query(network) }
                ?: ResolverObservation(ResolverOutcome.TIMEOUT)
            if (connectivity.activeNetwork == network) {
                result.copy(elapsedMillis = SystemClock.elapsedRealtime() - started)
            } else {
                ResolverObservation(ResolverOutcome.NETWORK_CHANGED)
            }
        } catch (_: SecurityException) {
            ResolverObservation(ResolverOutcome.UNAVAILABLE)
        } finally {
            busy.set(false)
        }
    }

    @RequiresApi(29)
    private suspend fun query(network: Network): ResolverObservation =
        suspendCancellableCoroutine { continuation ->
            val signal = CancellationSignal()
            continuation.invokeOnCancellation { signal.cancel() }
            DnsResolver.getInstance().query(
                network,
                "connectivitycheck.gstatic.com",
                DnsResolver.FLAG_NO_RETRY,
                { command -> command.run() },
                signal,
                object : DnsResolver.Callback<List<InetAddress>> {
                    override fun onAnswer(answer: List<InetAddress>, rcode: Int) {
                        if (continuation.isActive) {
                            continuation.resume(
                                classifyDnsAnswer(answer.size, rcode)
                            )
                        }
                    }

                    override fun onError(error: DnsResolver.DnsException) {
                        if (continuation.isActive) {
                            continuation.resume(
                                ResolverObservation(ResolverOutcome.UNAVAILABLE)
                            )
                        }
                    }
                }
            )
        }
}

internal fun classifyDnsAnswer(count: Int, rcode: Int): ResolverObservation = when {
    rcode == 3 -> ResolverObservation(ResolverOutcome.NAME_NOT_FOUND)
    rcode != 0 -> ResolverObservation(ResolverOutcome.UNAVAILABLE)
    count == 0 -> ResolverObservation(ResolverOutcome.NO_ANSWERS)
    else -> ResolverObservation(ResolverOutcome.ANSWERS, count.coerceAtMost(16))
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DnsDiagnosticsModule {
    @Binds
    abstract fun bindDnsDiagnostics(implementation: AndroidDnsDiagnostics): DnsDiagnostics
}
