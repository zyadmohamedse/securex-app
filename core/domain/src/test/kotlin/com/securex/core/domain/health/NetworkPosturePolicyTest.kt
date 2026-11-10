package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.WifiSecurityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkPosturePolicyTest {
    private val policy = NetworkPosturePolicy()
    private fun facts(type: WifiSecurityType = WifiSecurityType.OPEN) = NetworkPostureFacts(
        connected = true,
        wifiAvailability = CapabilityAvailability.AVAILABLE,
        wifiSecurity = type,
        captivePortal = false,
        validated = true,
        vpn = false,
        privateDnsAvailability = CapabilityAvailability.LIMITED,
        privateDns = false
    )
    private fun outcomes(facts: NetworkPostureFacts) = policy.evaluate(facts).associate {
        it.id to
            it.outcome
    }

    @Test fun openAndWepNeedReviewWhileUnknownAndPskDoNotPass() {
        listOf(WifiSecurityType.OPEN, WifiSecurityType.WEP).forEach {
            assertEquals(CheckOutcome.WARNING, outcomes(facts(it))[HealthCheckId.WIFI_SECURITY])
        }
        listOf(
            WifiSecurityType.UNKNOWN,
            WifiSecurityType.PERSONAL,
            WifiSecurityType.ENTERPRISE
        ).forEach {
            assertEquals(
                CheckOutcome.NOT_ASSESSED,
                outcomes(facts(it))[HealthCheckId.WIFI_SECURITY]
            )
        }
        listOf(WifiSecurityType.WPA3, WifiSecurityType.ENHANCED_OPEN).forEach {
            assertEquals(CheckOutcome.PASS, outcomes(facts(it))[HealthCheckId.WIFI_SECURITY])
        }
    }

    @Test fun absentNetworkCannotPass() {
        assertTrue(
            outcomes(facts().copy(connected = false)).values.all {
                it ==
                    CheckOutcome.NOT_ASSESSED
            }
        )
    }

    @Test fun vpnAndDnsAreInformationWhetherEnabledOrDisabled() {
        listOf(true, false).forEach { enabled ->
            val result = outcomes(facts().copy(vpn = enabled, privateDns = enabled))
            assertEquals(CheckOutcome.NOT_ASSESSED, result[HealthCheckId.VPN_STATE])
            assertEquals(CheckOutcome.NOT_ASSESSED, result[HealthCheckId.PRIVATE_DNS])
        }
    }

    @Test fun proxyPresenceIsInformationAndNeverASafetyOrAttackVerdict() {
        listOf(true, false, null).forEach { configured ->
            val checks = policy.evaluate(facts().copy(proxyConfigured = configured)).associateBy {
                it.id
            }
            assertEquals(
                CheckOutcome.NOT_ASSESSED,
                checks.getValue(HealthCheckId.NETWORK_PROXY).outcome
            )
            assertEquals(
                when (configured) {
                    true -> com.securex.core.model.health.HealthObservation.ENABLED
                    false -> com.securex.core.model.health.HealthObservation.DISABLED
                    null -> com.securex.core.model.health.HealthObservation.UNKNOWN
                },
                checks.getValue(HealthCheckId.NETWORK_PROXY).observation
            )
        }
    }

    @Test fun oldSnapshotCannotGainProxyAssessmentOrLoseItsRecordedPolicy() {
        val checks = policy.evaluate(facts()).filter { it.id != HealthCheckId.NETWORK_PROXY }
        val snapshot = com.securex.core.model.health.HealthSnapshot(
            checkedAtMillis = 1234,
            policyVersion = "health-coverage-3",
            checks = checks,
            issues = emptyList()
        )
        val summary = requireNotNull(CalculateSecurityHealth()(snapshot))
        val network = summary.domains.first {
            it.domain ==
                com.securex.core.model.health.SecurityDomain.NETWORK
        }
        assertEquals(6, network.total)
        assertEquals(3, network.assessed)
        assertEquals("health-coverage-3", snapshot.policyVersion)
        assertEquals("health-coverage-4", summary.policyVersion)
    }

    @Test fun portalAndValidationWarningsDoNotChangeOtherFacts() {
        val result = outcomes(facts().copy(captivePortal = true, validated = false))
        assertEquals(CheckOutcome.WARNING, result[HealthCheckId.CAPTIVE_PORTAL])
        assertEquals(CheckOutcome.WARNING, result[HealthCheckId.VALIDATED_CONNECTIVITY])
        assertEquals(CheckOutcome.NOT_ASSESSED, result[HealthCheckId.VPN_STATE])
    }

    @Test fun permissionAndUnsupportedCannotProducePassingWifi() {
        listOf(
            CapabilityAvailability.PERMISSION_REQUIRED,
            CapabilityAvailability.UNSUPPORTED
        ).forEach {
            assertEquals(
                CheckOutcome.NOT_ASSESSED,
                outcomes(
                    facts(WifiSecurityType.WPA3).copy(wifiAvailability = it)
                )[HealthCheckId.WIFI_SECURITY]
            )
        }
    }
}
