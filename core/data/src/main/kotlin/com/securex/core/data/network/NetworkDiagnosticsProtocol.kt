package com.securex.core.data.network

import android.util.JsonReader
import android.util.JsonToken
import java.io.IOException
import java.io.InputStream
import java.io.StringReader
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.util.Locale
import java.util.concurrent.CancellationException

/** Shared limits for the proposed owner-operated diagnostic endpoints. */
internal object NetworkDiagnosticsProtocol {
    const val DOWNLOAD_LIMIT = 24L * 1024 * 1024
    const val UPLOAD_LIMIT = 8L * 1024 * 1024
    const val RESPONSE_LIMIT = 4 * 1024

    fun throughputMbps(bytes: Long, elapsedNanos: Long, byteLimit: Long): Double? {
        if (byteLimit !in 1..DOWNLOAD_LIMIT || bytes !in 1..byteLimit || elapsedNanos <= 0) {
            return null
        }
        return bytes * 8_000.0 / elapsedNanos
    }

    fun readUploadAcknowledgment(body: InputStream, sentBytes: Long): Long? {
        if (sentBytes !in 1..UPLOAD_LIMIT) return null
        return decodeObject(body) { reader ->
            var version: Long? = null
            var received: Long? = null
            val seen = mutableSetOf<String>()
            while (reader.hasNext()) {
                val field = reader.nextName()
                if (!seen.add(field)) return@decodeObject null
                when (field) {
                    "schema" -> version = reader.readUnsignedInteger()
                    "receivedBytes" -> received = reader.readUnsignedInteger()
                    else -> return@decodeObject null
                }
            }
            received?.takeIf { version == 1L && it == sentBytes }
        }
    }

    fun readPublicIp(body: InputStream): PublicIpResponse? = decodeObject(body) { reader ->
        var version: Long? = null
        var address: PublicIpLiteral? = null
        var country: String? = null
        var asn: Long? = null
        var organization: String? = null
        val seen = mutableSetOf<String>()
        while (reader.hasNext()) {
            val field = reader.nextName()
            if (!seen.add(field)) return@decodeObject null
            when (field) {
                "schema" -> version = reader.readUnsignedInteger()

                "ip" ->
                    address =
                        parsePublicIpLiteral(reader.readStringField() ?: return@decodeObject null)

                "countryCode" -> country = reader.readStringField()?.takeIf { it in isoCountries }

                "asn" -> {
                    if (reader.peek() == JsonToken.NULL) {
                        reader.nextNull()
                    } else {
                        asn = reader.readUnsignedInteger()?.takeIf { it in 1..0xffff_ffffL }
                            ?: return@decodeObject null
                    }
                }

                "organization" -> organization = reader.readStringField()?.let(::cleanOrganization)

                else -> return@decodeObject null
            }
        }
        if (version != 1L || address == null) return@decodeObject null
        PublicIpResponse(address, country, asn, organization)
    }

    /** Read only the public address and optional country. Never persist the trace. */
    fun readTrace(body: InputStream): PublicIpResponse? {
        val bytes = ByteArray(RESPONSE_LIMIT + 1)
        var size = 0
        while (size < bytes.size) {
            val count = body.read(bytes, size, bytes.size - size)
            if (count < 0) break
            if (count == 0) return null
            size += count
        }
        if (size > RESPONSE_LIMIT) return null
        var address: PublicIpLiteral? = null
        var region: String? = null
        for (line in String(bytes, 0, size, Charsets.UTF_8).lineSequence()) {
            when {
                line.startsWith("ip=") -> {
                    if (address != null) return null
                    address = parsePublicIpLiteral(line.drop(3)) ?: return null
                }

                line.startsWith("loc=") -> {
                    if (region != null) return null
                    region = line.drop(4)
                }
            }
        }
        return PublicIpResponse(
            address = address ?: return null,
            countryCode = region?.takeIf { it in isoCountries },
            asn = null,
            organization = null
        )
    }

    private fun <T> decodeObject(body: InputStream, read: (JsonReader) -> T?): T? {
        return try {
            val bytes = ByteArray(RESPONSE_LIMIT + 1)
            var size = 0
            while (size < bytes.size) {
                val count = body.read(bytes, size, bytes.size - size)
                if (count < 0) break
                if (count == 0) return null
                size += count
            }
            if (size > RESPONSE_LIMIT) return null
            val json = Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes, 0, size)).toString()
            JsonReader(StringReader(json)).use { reader ->
                reader.beginObject()
                val result = read(reader) ?: return null
                reader.endObject()
                result.takeIf { reader.peek() == JsonToken.END_DOCUMENT }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            null
        } catch (_: IllegalStateException) {
            null
        }
    }

    private fun JsonReader.readUnsignedInteger(): Long? {
        check(peek() == JsonToken.NUMBER)
        return nextString().takeIf { it.all { char -> char in '0'..'9' } }?.toLongOrNull()
    }

    private fun JsonReader.readStringField(): String? {
        if (peek() == JsonToken.NULL) {
            nextNull()
            return null
        }
        check(peek() == JsonToken.STRING)
        return nextString()
    }

    private fun cleanOrganization(value: String): String? {
        if (value.codePointCount(0, value.length) > 128) return null
        return value.filterNot {
            it.isISOControl() || Character.getType(it) == Character.FORMAT.toInt()
        }.trim().takeIf { it.isNotEmpty() }
    }

    private val isoCountries = Locale.getISOCountries().toSet()
}

internal data class PublicIpResponse(
    val address: PublicIpLiteral,
    val countryCode: String?,
    val asn: Long?,
    val organization: String?
)
