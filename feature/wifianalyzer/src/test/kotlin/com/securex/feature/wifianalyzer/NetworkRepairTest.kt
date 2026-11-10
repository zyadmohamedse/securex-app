package com.securex.feature.wifianalyzer

import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceCheck
import com.securex.core.domain.health.RouterServiceResult
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.WifiSecurityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkRepairTest {
    @Test fun unreadableEncryptionAndProxyNeverPassFromOldObservations() {
        val state = networkFixture()
        val snapshot = requireNotNull(state.snapshot)
        val unavailable = state.copy(
            snapshot = snapshot.copy(
                checks = snapshot.checks.map {
                    if (it.id == HealthCheckId.WIFI_SECURITY ||
                        it.id == HealthCheckId.NETWORK_PROXY
                    ) {
                        it.copy(availability = CapabilityAvailability.UNAVAILABLE)
                    } else {
                        it
                    }
                }
            )
        )
        assertTrue(
            networkTestRows(unavailable, NetworkTestSession()).all {
                it.status ==
                    TestStatus.UNKNOWN
            }
        )
    }

    @Test fun packetTotalsStayCompactAndLatinInEveryMagnitude() {
        val values = mapOf(
            0L to "0",
            999L to "999",
            1000L to "1K",
            1100L to "1.1K",
            1299L to "1.2K",
            1000000L to "1M",
            1100000L to "1.1M",
            Long.MAX_VALUE to "9223372036.8B"
        )
        values.forEach { (value, text) -> assertEquals(text, compactPacketCount(value)) }
    }

    @Test fun reportedPersonalEncryptionConfirmsPresenceWithoutClaimingStrength() {
        val rows = networkTestRows(networkFixture(WifiSecurityType.PERSONAL), NetworkTestSession())
        val wifi = rows.first { it.title == R.string.network_scan_encryption }
        assertEquals(TestStatus.CONFIRMED, wifi.status)
        assertEquals(R.string.network_repair_encrypted_link, wifi.detail)
        assertFalse(rows.any { it.status == TestStatus.NOT_ENABLED })
    }

    @Test fun onlyExplicitRefusalPassesThePortQuestion() {
        for (result in listOf(
            RouterServiceResult.CONNECTION_REFUSED,
            RouterServiceResult.UNCONFIRMED,
            RouterServiceResult.NOT_REACHABLE
        )) {
            val rows = networkTestRows(
                networkFixture(),
                NetworkTestSession(
                    routerResults = listOf(RouterServiceCheck(RouterService.TELNET, result))
                )
            )
            val port = rows.first { it.title == R.string.network_action_telnet }
            assertEquals(
                result == RouterServiceResult.CONNECTION_REFUSED,
                port.status == TestStatus.CONFIRMED
            )
        }
        assertTrue(
            networkTestRows(networkFixture(), NetworkTestSession()).none {
                it.title == R.string.network_action_telnet
            }
        )
    }
}
