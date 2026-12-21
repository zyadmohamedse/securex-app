package com.securex.core.data.health

import android.content.Context
import android.net.ConnectivityManager
import com.securex.core.domain.health.SecureConnectionProbe
import com.securex.core.domain.health.SecureConnectionResult
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.net.URL
import java.security.cert.CertificateException
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/** No content/identifiers enter this request. No global TLS, proxy or cookie settings are changed. */
@Singleton
class AndroidSecureConnectionProbe @Inject constructor(
    @ApplicationContext private val context: Context
) : SecureConnectionProbe {
    // A platform DNS call can outlive cancellation. Never queue a second request behind it.
    private val inFlight = AtomicBoolean(false)
    private val worker = Executors.newSingleThreadExecutor { task ->
        Thread(task, "securex-connection-test").apply { isDaemon = true }
    }

    override suspend fun assess(): SecureConnectionResult {
        if (!inFlight.compareAndSet(false, true)) return SecureConnectionResult.UNAVAILABLE
        return withTimeoutOrNull(10_000) {
            suspendCancellableCoroutine { continuation ->
                val connection = AtomicReference<HttpsURLConnection?>()
                continuation.invokeOnCancellation { connection.get()?.disconnect() }
                worker.execute {
                    val result = try {
                        runProbe(connection) { continuation.isActive }
                    } catch (_: Exception) {
                        // Worker exceptions never reach an uncaught handler or sensitive log.
                        SecureConnectionResult.UNAVAILABLE
                    } finally {
                        connection.get()?.disconnect()
                        inFlight.set(false)
                    }
                    if (continuation.isActive) continuation.resume(result)
                }
            }
        } ?: SecureConnectionResult.UNAVAILABLE
    }

    private fun runProbe(
        connection: AtomicReference<HttpsURLConnection?>,
        isActive: () -> Boolean
    ): SecureConnectionResult {
        try {
            val manager = context.getSystemService(ConnectivityManager::class.java)
                ?: return SecureConnectionResult.UNAVAILABLE
            val network = manager.activeNetwork ?: return SecureConnectionResult.NO_NETWORK
            if (!isActive()) return SecureConnectionResult.UNAVAILABLE
            val request = network.openConnection(URL(ENDPOINT)) as? HttpsURLConnection
                ?: return SecureConnectionResult.UNAVAILABLE
            connection.set(request)
            if (!isActive()) return SecureConnectionResult.UNAVAILABLE
            request.apply {
                connectTimeout = 4_000
                readTimeout = 4_000
                instanceFollowRedirects = false
                useCaches = false
                requestMethod = "GET"
                setRequestProperty("User-Agent", "SecureX-Network-Test")
                setRequestProperty("Cache-Control", "no-store")
                // Fixed endpoint only. Never send authentication, cookies or user input.
            }
            val response = try {
                classifySecureResponse(request.responseCode)
            } catch (_: SSLPeerUnverifiedException) {
                SecureConnectionResult.CERTIFICATE_REJECTED
            } catch (error: SSLHandshakeException) {
                classifyHandshakeFailure(error)
            } catch (_: IOException) {
                SecureConnectionResult.UNAVAILABLE
            }
            return if (manager.activeNetwork != network) {
                SecureConnectionResult.NETWORK_CHANGED
            } else {
                response
            }
        } catch (_: SecurityException) {
            return SecureConnectionResult.UNAVAILABLE
        } catch (_: IOException) {
            return SecureConnectionResult.UNAVAILABLE
        } catch (_: UnsupportedOperationException) {
            return SecureConnectionResult.UNAVAILABLE
        }
    }

    private companion object {
        const val ENDPOINT = "https://connectivitycheck.gstatic.com/generate_204"
    }
}

internal fun classifySecureResponse(status: Int): SecureConnectionResult = when (status) {
    204 -> SecureConnectionResult.VERIFIED
    301, 302, 303, 307, 308 -> SecureConnectionResult.REDIRECT_RESPONSE
    else -> SecureConnectionResult.UNEXPECTED_RESPONSE
}

internal fun classifyHandshakeFailure(error: SSLHandshakeException): SecureConnectionResult =
    if (generateSequence<Throwable>(error) { it.cause }.take(16).any {
            it is CertificateException || it is java.security.cert.CertPathValidatorException
        }
    ) {
        SecureConnectionResult.CERTIFICATE_REJECTED
    } else {
        SecureConnectionResult.UNAVAILABLE
    }
