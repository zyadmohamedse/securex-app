package com.securex.core.data.network

import com.securex.core.domain.network.DownloadSample
import java.io.IOException
import java.net.URI
import java.net.URL
import java.security.SecureRandom
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.net.ssl.HttpsURLConnection
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Fixed-origin transport for the diagnostics protocol. The caller supplies an approved
 * origin and a connection factory for the selected network. Construction performs no I/O.
 */
internal class NetworkDiagnosticsClient(
    origin: URI,
    private val worker: CoroutineScope,
    private val open: (URL) -> HttpsURLConnection
) {
    private val origin = origin.also {
        require(
            it.scheme == "https" && it.host != null && it.userInfo == null &&
                it.query == null && it.fragment == null && it.path in listOf("", "/")
        )
    }
    private val cloudflare = origin.host == "speed.cloudflare.com"
    private val busy = AtomicBoolean()

    suspend fun publicIp(): PublicIpResponse? = runBounded(8_000) { session ->
        if (cloudflare) {
            return@runBounded session.request("/cdn-cgi/trace", 200) { response ->
                if (response.contentType?.substringBefore(';') != "text/plain") return@request null
                response.inputStream.use(NetworkDiagnosticsProtocol::readTrace)
            }
        }
        session.request("/v1/network/public-ip", 200) { response ->
            if (!response.contentType.orEmpty().startsWith("application/json")) return@request null
            response.inputStream.use(NetworkDiagnosticsProtocol::readPublicIp)
        }
    }

    suspend fun speed(): SpeedObservation? = runBounded(30_000) { session ->
        val latencyEnd = System.nanoTime() + 5_000_000_000L
        val samples = buildList {
            repeat(5) {
                if (System.nanoTime() < latencyEnd) {
                    val start = System.nanoTime()
                    val path = if (cloudflare) "/__down?bytes=0" else "/v1/network/latency"
                    session.request(path, if (cloudflare) 200 else 204) { response ->
                        if (cloudflare && !response.emptyResponse("application/octet-stream")) {
                            return@request null
                        }
                        (System.nanoTime() - start) / 1_000_000
                    }?.let(::add)
                }
            }
        }.sorted()
        val downloadSamples = mutableListOf<DownloadSample>()
        val downloadBytes = if (cloudflare) {
            4L * 1024 * 1024
        } else {
            NetworkDiagnosticsProtocol.DOWNLOAD_LIMIT
        }
        val downloadPath = if (cloudflare) {
            "/__down?bytes=$downloadBytes"
        } else {
            "/v1/network/download"
        }
        val download = session.request(downloadPath, 200, timeoutMillis = 10_000) { response ->
            if (response.contentType?.substringBefore(';') != "application/octet-stream") {
                return@request null
            }
            val limit = downloadBytes
            if (response.contentLengthLong !in listOf(-1L, limit)) return@request null
            response.inputStream.use { body ->
                val buffer = ByteArray(64 * 1024)
                val start = System.nanoTime()
                var bytes = 0L
                var sampleStart = start
                var sampleBytes = 0L
                while (bytes < limit) {
                    session.checkActive()
                    val size = body.read(
                        buffer,
                        0,
                        minOf(buffer.size.toLong(), limit - bytes).toInt()
                    )
                    if (size <= 0) break
                    bytes += size
                    val now = System.nanoTime()
                    if (now - sampleStart >= 500_000_000L) {
                        NetworkDiagnosticsProtocol.throughputMbps(
                            bytes - sampleBytes,
                            now - sampleStart,
                            limit
                        )
                            ?.let { downloadSamples += DownloadSample(now - start, it) }
                        sampleStart = now
                        sampleBytes = bytes
                    }
                }
                if (bytes != limit) return@use null
                val end = System.nanoTime()
                if (bytes > sampleBytes) {
                    NetworkDiagnosticsProtocol.throughputMbps(
                        bytes - sampleBytes,
                        end - sampleStart,
                        limit
                    )
                        ?.let { downloadSamples += DownloadSample(end - start, it) }
                }
                NetworkDiagnosticsProtocol.throughputMbps(bytes, end - start, limit)
            }
        }
        val uploadStarted = System.nanoTime()
        val uploadBytes = if (cloudflare) 1024L * 1024 else NetworkDiagnosticsProtocol.UPLOAD_LIMIT
        val upload = session.request(
            if (cloudflare) "/__up" else "/v1/network/upload",
            200,
            method = "POST",
            timeoutMillis = 8_000,
            write = { connection ->
                val limit = uploadBytes
                connection.setFixedLengthStreamingMode(limit)
                connection.setRequestProperty("Content-Type", "application/octet-stream")
                val buffer = ByteArray(64 * 1024).also(SecureRandom()::nextBytes)
                connection.outputStream.use { output ->
                    repeat((limit / buffer.size).toInt()) {
                        session.checkActive()
                        output.write(buffer)
                    }
                }
            }
        ) { response ->
            val limit = uploadBytes
            val acknowledged = if (cloudflare) {
                // Cloudflare returns an empty 200 after the fixed-length POST, no byte receipt.
                if (!response.emptyResponse("text/plain")) return@request null
                limit
            } else {
                response.inputStream.use {
                    NetworkDiagnosticsProtocol.readUploadAcknowledgment(it, limit)
                } ?: return@request null
            }
            NetworkDiagnosticsProtocol.throughputMbps(
                acknowledged,
                System.nanoTime() - uploadStarted,
                limit
            )
        }
        SpeedObservation(
            samples,
            download,
            upload,
            downloadSamples.takeIf {
                download != null
            }.orEmpty()
        )
    }

    private fun HttpsURLConnection.emptyResponse(type: String): Boolean =
        contentType?.substringBefore(';') == type && inputStream.use { it.read() == -1 }

    private suspend fun <T> runBounded(timeoutMillis: Long, block: (Session) -> T?): T? {
        if (!busy.compareAndSet(false, true)) return null
        val session = Session()
        return try {
            withTimeoutOrNull(timeoutMillis) {
                suspendCancellableCoroutine { continuation ->
                    val job = worker.launch(Dispatchers.IO) {
                        val result = block(session)
                        if (continuation.isActive) continuation.resume(result)
                    }
                    job.invokeOnCompletion { failure ->
                        busy.set(false)
                        if (failure != null && continuation.isActive) continuation.cancel(failure)
                    }
                    continuation.invokeOnCancellation { session.cancel() }
                }
            }
        } finally {
            session.cancel()
        }
    }

    private inner class Session {
        private val stopped = AtomicBoolean()
        private val active = AtomicReference<HttpsURLConnection>()

        fun cancel() {
            stopped.set(true)
            active.getAndSet(null)?.disconnect()
        }

        fun checkActive() {
            if (stopped.get()) throw IOException("Diagnostics cancelled")
        }

        fun <T> request(
            path: String,
            status: Int,
            timeoutMillis: Int = 4_000,
            method: String = "GET",
            write: ((HttpsURLConnection) -> Unit)? = null,
            read: (HttpsURLConnection) -> T?
        ): T? {
            if (stopped.get()) return null
            val connection = try {
                open(origin.resolve(path).toURL())
            } catch (_: IOException) {
                return null
            }
            active.set(connection)
            return try {
                checkActive()
                connection.instanceFollowRedirects = false
                connection.useCaches = false
                connection.connectTimeout = minOf(timeoutMillis, 4_000)
                connection.readTimeout = minOf(timeoutMillis, 4_000)
                connection.requestMethod = method
                if (cloudflare) {
                    connection.setRequestProperty(
                        "User-Agent",
                        "SecureX/0.2 (Android; graduation project)"
                    )
                    connection.setRequestProperty("Cache-Control", "no-store")
                }
                connection.setRequestProperty("Accept-Encoding", "identity")
                connection.setRequestProperty("Connection", "close")
                if (write != null) {
                    connection.doOutput = true
                    write(connection)
                }
                if (connection.responseCode != status ||
                    connection.contentEncoding?.equals("identity", ignoreCase = true) == false
                ) {
                    return null
                }
                read(connection)
            } catch (_: IOException) {
                null
            } finally {
                active.compareAndSet(connection, null)
                connection.disconnect()
            }
        }
    }
}

internal data class SpeedObservation(
    val responseTimeSamplesMillis: List<Long>,
    val downloadMbps: Double?,
    val uploadMbps: Double?,
    val downloadSamples: List<DownloadSample>
)
