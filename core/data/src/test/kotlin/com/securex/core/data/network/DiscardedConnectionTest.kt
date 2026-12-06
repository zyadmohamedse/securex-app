package com.securex.core.data.network

import android.system.OsConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class DiscardedConnectionTest {
    private fun ipv4Udp() = ByteArray(28).apply {
        this[0] = 0x45
        this[3] = 28
        this[9] = OsConstants.IPPROTO_UDP.toByte()
        this[12] = 10
        this[16] = 203.toByte()
        this[17] = 0
        this[18] = 113
        this[19] = 9
        this[20] = 12
        this[21] = 32
        this[23] = 53
        this[25] = 8
    }

    @Test fun readsOnlyTheTupleFromACompleteHeader() {
        val packet = ipv4Udp()
        val tuple = requireNotNull(discardedConnection(packet, packet.size))
        assertEquals("203.0.113.9", tuple.destination.address.hostAddress)
        assertEquals(53, tuple.destination.port)
        assertEquals(3104, tuple.source.port)
    }

    @Test fun rejectsTruncatedFragmentedAndInconsistentHeaders() {
        val packet = ipv4Udp()
        assertNull(discardedConnection(packet, 24))
        assertNull(discardedConnection(packet.copyOf().apply { this[6] = 0x20 }, packet.size))
        assertNull(discardedConnection(packet.copyOf().apply { this[25] = 18 }, packet.size))
        assertNull(discardedConnection(packet.copyOf().apply { this[0] = 0x4f }, packet.size))
    }
}
