package com.securex.core.ui.health

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.SecurityDomain
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthReviewProjectionTest {
    @Test fun retainedOpenFindingsRemainSeparateFromCurrentActions() = runTest {
        val fixture = GraduationHealthFixture()
        fixture.scan(wifi = WifiSecurityType.OPEN)
        val saved = fixture.scan(lock = false, wifi = WifiSecurityType.PERSONAL)
        val state = HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false)
        assertEquals(1, state.reviewCount())
        assertEquals(0, state.reviewCount(SecurityDomain.NETWORK))
        assertEquals(1, state.reviewCount(SecurityDomain.DEVICE_PROTECTION))
        assertEquals(1, state.retainedReviewCount())
        assertEquals(1, state.retainedReviewCount(SecurityDomain.NETWORK))
        assertEquals(0, state.retainedReviewCount(SecurityDomain.PRIVACY))
        assertEquals(NetworkCheckup.INCOMPLETE, state.networkCheckup())
        // PERSONAL alone cannot confirm Wi-Fi strength. Connection help is separate.
        assertEquals(
            setOf(
                HealthCheckId.SECURE_LOCK,
                HealthCheckId.STORAGE_ENCRYPTION,
                HealthCheckId.USB_DEBUGGING,
                HealthCheckId.DEVELOPER_OPTIONS
            ),
            state.assessment?.assessed?.toSet()
        )
        assertEquals(listOf(HealthCheckId.WIFI_SECURITY), state.assessment?.decisionGaps)
    }
}
