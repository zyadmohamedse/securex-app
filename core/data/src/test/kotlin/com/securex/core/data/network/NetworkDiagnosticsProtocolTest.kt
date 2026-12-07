package com.securex.core.data.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class NetworkDiagnosticsProtocolTest {
    @Test
    fun throughputRequiresPositiveTimeAndBoundedBytes() {
        val measured = NetworkDiagnosticsProtocol.throughputMbps(
            1_000_000,
            1_000_000_000,
            1_000_000
        )
        assertEquals(8.0, measured)
        assertNull(NetworkDiagnosticsProtocol.throughputMbps(1_000_001, 1_000_000_000, 1_000_000))
        assertNull(NetworkDiagnosticsProtocol.throughputMbps(1_000_000, 0, 1_000_000))
    }

    @Test
    fun uploadMustAcknowledgeExactlyTheSentBytes() {
        assertEquals(4096L, acknowledgment("""{"schema":1,"receivedBytes":4096}"""))
        assertNull(acknowledgment("""{"schema":1,"receivedBytes":4095}"""))
        assertNull(acknowledgment("""{"schema":1,"receivedBytes":4096,"receivedBytes":4096}"""))
        assertNull(acknowledgment("""{"schema":1,"receivedBytes":"4096"}"""))
        assertNull(acknowledgment("""{"schema":1,"receivedBytes":4096}{}"""))
    }

    @Test
    fun responseLimitIncludesTrailingWhitespace() {
        val valid = """{"schema":1,"receivedBytes":4096}"""
        assertEquals(4096L, acknowledgment(valid.padEnd(NetworkDiagnosticsProtocol.RESPONSE_LIMIT)))
        assertNull(acknowledgment(valid.padEnd(NetworkDiagnosticsProtocol.RESPONSE_LIMIT + 1)))
    }

    @Test
    fun publicIpRejectsHostnamesAndWrongJsonTypesBeforeParsingAnAddress() {
        val hostname = """{"schema":1,"ip":"example.com"}"""
        val wrongType = """{"schema":1,"ip":123}"""
        assertNull(NetworkDiagnosticsProtocol.readPublicIp(hostname.byteInputStream()))
        assertNull(NetworkDiagnosticsProtocol.readPublicIp(wrongType.byteInputStream()))
    }

    private fun acknowledgment(json: String): Long? =
        NetworkDiagnosticsProtocol.readUploadAcknowledgment(json.byteInputStream(), 4096)
}
