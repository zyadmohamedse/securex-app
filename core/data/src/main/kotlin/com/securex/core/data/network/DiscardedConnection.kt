package com.securex.core.data.network

import android.system.OsConstants
import java.net.InetAddress
import java.net.InetSocketAddress

internal data class DiscardedConnection(
    val protocol: Int,
    val source: InetSocketAddress,
    val destination: InetSocketAddress
)

/** Extract only a complete TCP/UDP tuple for local OS attribution. */
internal fun discardedConnection(packet: ByteArray, count: Int): DiscardedConnection? {
    if (count !in 20..packet.size) return null
    fun u8(offset: Int) = packet[offset].toInt() and 255
    fun u16(offset: Int) = u8(offset) * 256 + u8(offset + 1)
    val version = u8(0) ushr 4
    val offset: Int
    val protocol: Int
    val source: Int
    val addressSize: Int
    val declaredSize: Int
    when (version) {
        4 -> {
            offset = (u8(0) and 15) * 4
            if (offset < 20 || u16(6) and 0x3fff != 0) return null
            declaredSize = u16(2)
            protocol = u8(9)
            source = 12
            addressSize = 4
        }

        6 -> {
            if (count < 40) return null
            offset = 40
            declaredSize = 40 + u16(4)
            protocol = u8(6)
            source = 8
            addressSize = 16
        }

        else -> return null
    }
    val headerLength = when (protocol) {
        OsConstants.IPPROTO_TCP -> 20
        OsConstants.IPPROTO_UDP -> 8
        else -> return null
    }
    if (declaredSize > count || offset + headerLength > declaredSize) return null
    val payloadSize = declaredSize - offset
    if (protocol == OsConstants.IPPROTO_TCP) {
        val tcpHeaderSize = (u8(offset + 12) ushr 4) * 4
        if (tcpHeaderSize !in 20..payloadSize) return null
    } else if (u16(offset + 4) != payloadSize) {
        return null
    }
    val localPort = u16(offset)
    val remotePort = u16(offset + 2)
    if (localPort == 0 || remotePort == 0) return null
    fun socket(addressOffset: Int, port: Int) = InetSocketAddress(
        InetAddress.getByAddress(packet.copyOfRange(addressOffset, addressOffset + addressSize)),
        port
    )
    return DiscardedConnection(
        protocol,
        socket(source, localPort),
        socket(source + addressSize, remotePort)
    )
}
