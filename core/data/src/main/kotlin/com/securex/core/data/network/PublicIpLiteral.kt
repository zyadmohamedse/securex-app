package com.securex.core.data.network

import android.system.Os
import android.system.OsConstants

internal enum class PublicIpFamily { IPV4, IPV6 }

internal data class PublicIpLiteral(val address: String, val family: PublicIpFamily)

/** Numeric literals only. Neither path resolves a host name. */
internal fun parsePublicIpLiteral(value: String): PublicIpLiteral? {
    if (value.length !in 1..45 || value.any { it !in "0123456789abcdefABCDEF.:" }) return null
    if (':' !in value) {
        val parts = value.split('.')
        if (parts.size != 4) return null
        val bytes = parts.map { part ->
            val number = part.toIntOrNull() ?: return null
            if (number !in 0..255 || number.toString() != part) return null
            number
        }
        if (!isPublicIpv4(bytes)) return null
        return PublicIpLiteral(value, PublicIpFamily.IPV4)
    }
    val address = Os.inet_pton(OsConstants.AF_INET6, value) ?: return null
    val bytes = address.address.map { it.toInt() and 0xff }
    if (bytes.size != 16 || !isPublicIpv6(bytes)) return null
    return PublicIpLiteral(address.hostAddress ?: return null, PublicIpFamily.IPV6)
}

private fun isPublicIpv4(bytes: List<Int>): Boolean {
    val (a, b, c) = bytes
    return when {
        a in setOf(0, 10, 127) || a >= 224 -> false
        a == 100 && b in 64..127 -> false
        a == 169 && b == 254 -> false
        a == 172 && b in 16..31 -> false
        a == 192 && (b == 168 || (b == 0 && c in setOf(0, 2)) || (b == 88 && c == 99)) -> false
        a == 198 && (b in 18..19 || (b == 51 && c == 100)) -> false
        a == 203 && b == 0 && c == 113 -> false
        else -> true
    }
}

private fun isPublicIpv6(bytes: List<Int>): Boolean {
    val (a, b, c, d) = bytes
    return when {
        a !in 0x20..0x3f -> false
        a == 0x20 && b == 0x01 && c < 0x02 -> false
        a == 0x20 && b == 0x01 && c == 0x0d && d == 0xb8 -> false
        a == 0x20 && b == 0x02 -> false
        a == 0x3f && b == 0xff && c < 0x10 -> false
        else -> true
    }
}
