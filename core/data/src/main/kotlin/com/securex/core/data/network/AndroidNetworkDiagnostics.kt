package com.securex.core.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.securex.core.data.R
import com.securex.core.domain.network.EgressDetails
import com.securex.core.domain.network.EndpointSpeed
import com.securex.core.domain.network.NetworkDiagnostics
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.net.URI
import javax.inject.Inject
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.coroutineScope

class AndroidNetworkDiagnostics @Inject constructor(@ApplicationContext context: Context) :
    NetworkDiagnostics {
    private val manager = context.getSystemService(ConnectivityManager::class.java)
    private val origin = context.getString(R.string.network_diagnostics_origin).let { text ->
        if (text.isBlank()) null else URI(text).takeIf { it.host != null }
    }
    override val host: String? get() = origin?.host

    override suspend fun speed(): EndpointSpeed? = measure { client ->
        val result = client.speed() ?: return@measure null
        val latency = result.responseTimeSamplesMillis.takeIf { it.isNotEmpty() }?.let { samples ->
            (samples[(samples.size - 1) / 2] + samples[samples.size / 2]) / 2
        }
        if (result.downloadMbps == null && result.uploadMbps == null &&
            latency == null
        ) {
            return@measure null
        }
        EndpointSpeed(result.downloadMbps, result.uploadMbps, latency, result.downloadSamples)
    }

    override suspend fun publicIp(): EgressDetails? = measure { client ->
        client.publicIp()?.let {
            EgressDetails(it.address.address, it.countryCode, it.asn, it.organization)
        }
    }

    private suspend fun <T> measure(run: suspend (NetworkDiagnosticsClient) -> T?): T? =
        coroutineScope {
            val endpoint = origin ?: return@coroutineScope null
            val connectivity = manager ?: return@coroutineScope null
            val network = connectivity.activeNetwork ?: return@coroutineScope null
            if (!isEligible(connectivity, network)) return@coroutineScope null
            val client = NetworkDiagnosticsClient(endpoint, this) { url ->
                if (!isEligible(connectivity, network)) throw IOException()
                (network.openConnection(url) as? HttpsURLConnection) ?: throw IOException()
            }
            run(client)?.takeIf { isEligible(connectivity, network) }
        }

    private fun isEligible(connectivity: ConnectivityManager, network: Network): Boolean =
        connectivity.activeNetwork == network &&
            connectivity.getNetworkCapabilities(network)?.let {
                val allowed = host != "speed.cloudflare.com" ||
                    it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                allowed && !it.hasTransport(NetworkCapabilities.TRANSPORT_VPN) &&
                    it.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            } == true
}
