package com.securex.core.domain.network

data class EndpointSpeed(
    val downloadMbps: Double?,
    val uploadMbps: Double?,
    val latencyMillis: Long?,
    val downloadSamples: List<DownloadSample> = emptyList()
)

/** Average download rate for the interval ending at this monotonic offset. */
data class DownloadSample(val elapsedNanos: Long, val mbps: Double)

data class EgressDetails(
    val address: String,
    val countryCode: String?,
    val asn: Long?,
    val organization: String?
)

/** Explicit, one-shot HTTPS measurements to the build's configured operator. */
interface NetworkDiagnostics {
    val host: String?
    suspend fun speed(): EndpointSpeed?
    suspend fun publicIp(): EgressDetails?
}
