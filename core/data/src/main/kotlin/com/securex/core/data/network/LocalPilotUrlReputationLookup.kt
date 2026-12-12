package com.securex.core.data.network

import android.content.Context
import android.content.pm.ApplicationInfo
import com.securex.core.domain.url.UrlReputationLookup
import com.securex.core.model.UrlLookupQuota
import com.securex.core.model.UrlReputation
import com.securex.core.model.UrlReputationStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.net.Proxy
import java.net.URL
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.cert.CertificateFactory
import javax.inject.Inject
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/** Debug-only transport for the enrolled HTTPS pilot and the USB test backend. */
class LocalPilotUrlReputationLookup @Inject constructor(@ApplicationContext context: Context) :
    UrlReputationLookup {
    private val directory = File(context.noBackupFilesDir, "webrisk-pilot")
    private val certificate = File(directory, "server.crt")
    private val token = File(directory, "client-token.txt")
    private val hostedDirectory = File(context.noBackupFilesDir, "webrisk-hosted")
    private val hostedEndpoint = File(hostedDirectory, "endpoint.txt")
    private val hostedToken = File(hostedDirectory, "client-token.txt")
    private val debuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    private val hostedConfigured: Boolean
        get() = hostedEndpoint.isFile && hostedToken.isFile

    override val configured: Boolean
        get() = debuggable && (hostedConfigured || (certificate.isFile && token.isFile))

    override suspend fun quota(): UrlLookupQuota? {
        val (code, body) = request()
        return if (code == 200) body?.readQuota() else null
    }

    override suspend fun lookup(url: String): UrlReputation {
        val (code, body) = request(url)
        return parseResponse(code, body)
    }

    internal fun parseResponse(code: Int, body: JSONObject?): UrlReputation {
        val threats = body?.optJSONArray("threat_types")
        val status = when {
            code == 200 && body?.optString("status") == "match" &&
                threats?.optString(0) == "SOCIAL_ENGINEERING" ->
                UrlReputationStatus.MATCH

            code == 200 && body?.optString("status") == "no_match" &&
                (!body.has("threat_types") || threats?.length() == 0) ->
                UrlReputationStatus.NO_MATCH

            code == 429 && body?.optString("status") == "limit_reached" ->
                UrlReputationStatus.LIMIT_REACHED

            else -> UrlReputationStatus.UNAVAILABLE
        }
        val quota = if (code == 200 || code == 429) body?.readQuota() else null
        return UrlReputation(status = status, quota = quota)
    }

    private suspend fun request(url: String? = null): Pair<Int, JSONObject?> =
        withContext(Dispatchers.IO) {
            if (!configured) return@withContext 0 to null
            val hosted = hostedConfigured
            val operation = if (url == null) "quota" else "lookup"
            try {
                val credential = (if (hosted) hostedToken else token).readText().trim()
                if (!credential.matches(CREDENTIAL_FORMAT)) {
                    if (hosted) logHostedPilotResult(operation, "invalid credential format")
                    return@withContext 0 to null
                }
                val base = if (hosted) {
                    hostedEndpoint.readText().trim().trimEnd('/').also {
                        if (!HOSTED_BASE.matches(it)) {
                            logHostedPilotResult(operation, "invalid endpoint")
                            return@withContext 0 to null
                        }
                    }
                } else {
                    "https://127.0.0.1:8443"
                }
                val suffix = if (url == null) "/quota" else ""
                val endpoint = URL("$base/v1/url-reputation$suffix")
                val connection = if (hosted) {
                    endpoint.openConnection() as HttpsURLConnection
                } else {
                    endpoint.openConnection(Proxy.NO_PROXY) as HttpsURLConnection
                }
                try {
                    if (!hosted) connection.sslSocketFactory = localSecurity().socketFactory
                    connection.instanceFollowRedirects = false
                    connection.useCaches = false
                    connection.connectTimeout = if (hosted) 6000 else 3000
                    connection.readTimeout = if (hosted) 20000 else 7000
                    connection.setRequestProperty("Authorization", "Bearer $credential")
                    if (url != null) {
                        val body = JSONObject().put(
                            "url",
                            url
                        ).toString().toByteArray(Charsets.UTF_8)
                        connection.requestMethod = "POST"
                        connection.setRequestProperty("Content-Type", "application/json")
                        connection.doOutput = true
                        connection.setFixedLengthStreamingMode(body.size)
                        connection.outputStream.use { it.write(body) }
                    }
                    val code = connection.responseCode
                    val stream = if (code == 200) connection.inputStream else connection.errorStream
                    val reply = stream?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                        val buffer = CharArray(2049)
                        var length = 0
                        while (length < buffer.size) {
                            val count = reader.read(buffer, length, buffer.size - length)
                            if (count < 0) break
                            if (count == 0) throw IOException()
                            length += count
                        }
                        if (length <= 2048) JSONObject(String(buffer, 0, length)) else null
                    }
                    if (hosted) {
                        val quota = if (reply?.readQuota() == null) "missing" else "parsed"
                        logHostedPilotResult(operation, "HTTP $code, quota $quota")
                    }
                    code to reply
                } finally {
                    connection.disconnect()
                }
            } catch (error: IOException) {
                if (hosted) logHostedPilotResult(operation, error.javaClass.simpleName)
                0 to null
            } catch (error: GeneralSecurityException) {
                if (hosted) logHostedPilotResult(operation, error.javaClass.simpleName)
                0 to null
            } catch (_: JSONException) {
                if (hosted) logHostedPilotResult(operation, "invalid JSON response")
                0 to null
            }
        }

    private fun localSecurity(): SSLContext {
        val cert = certificate.inputStream().use {
            CertificateFactory.getInstance("X.509").generateCertificate(it)
        }
        val store = KeyStore.getInstance(KeyStore.getDefaultType()).apply {
            load(null, null)
            setCertificateEntry("local-pilot", cert)
        }
        val managers = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        managers.init(store)
        return SSLContext.getInstance("TLS").apply {
            init(null, managers.trustManagers, null)
        }
    }

    private companion object {
        val CREDENTIAL_FORMAT = Regex("[A-Za-z0-9_-]{32,128}")
        val HOSTED_BASE = Regex(
            "https://securex-webrisk-pilot-[a-z0-9-]+\\.[a-z0-9-]+\\.run\\.app"
        )
    }

    private fun JSONObject.readQuota(): UrlLookupQuota? {
        val quota = optJSONObject("quota") ?: return null
        val limit = quota.optInt("limit", -1)
        val remaining = quota.optInt("remaining", -1)
        val reset = quota.optLong("reset_at", 0)
        return if (limit > 0 && remaining in 0..limit && reset > 0) {
            UrlLookupQuota(limit, remaining, reset)
        } else {
            null
        }
    }
}
