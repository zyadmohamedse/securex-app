package com.securex.feature.home

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.SecurityDomain
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthUiState
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GraduationHomeTest {
    @Test fun limitedWifiNeverOverridesHigherPriorityOrMissingEvidence() = runTest {
        fun assessment(saved: com.securex.core.model.health.HealthSnapshot) =
            HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false).homeAssessment()

        val wifi = WifiSecurityType.ENTERPRISE
        val sample = GraduationHealthFixture()
        assertEquals(true, assessment(sample.scan(wifi = wifi)).showWifiStrength)
        assertEquals(false, assessment(sample.scan(wifi = wifi, portal = true)).showWifiStrength)
        assertEquals(false, assessment(sample.scan(wifi = wifi, lock = false)).showWifiStrength)
        assertEquals(false, assessment(sample.scan(wifi = wifi, lock = null)).showWifiStrength)
        assertEquals(false, assessment(sample.scan(wifi = WifiSecurityType.WPA3)).showWifiStrength)
    }

    @Test fun missingAndUnreadableRecordsOfferDifferentRecovery() {
        val empty = HealthUiState(loading = false)
        assertEquals(HomeAssessmentStatus.FIRST_CHECK, empty.homeAssessment().status)
        val failed = empty.copy(readFailed = true).homeAssessment()
        assertEquals(HomeAssessmentStatus.UNAVAILABLE, failed.status)
        assertNull(failed.finding)
    }

    @Test fun reviewAndConnectionHelpDoNotImplyMissingChecksOrPriorityActions() = runTest {
        val saved = GraduationHealthFixture().scan(usb = true, portal = true)
        val state = HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false)
        assertNull(state.homeAssessment().finding)
        assertEquals(
            OverviewStatus.OPTIONAL,
            state.overview(SecurityDomain.DEVICE_PROTECTION).status
        )
        assertEquals(OverviewStatus.HELP, state.overview(SecurityDomain.NETWORK).status)
        assertEquals(0, state.assessment?.unanswered?.size)
    }

    @Test fun mixedLeadAndCategoryRoutesUseTheSameSnapshot() = runTest {
        val saved = GraduationHealthFixture().mixed()
        val home = HealthUiState(
            snapshot = saved,
            summary = CalculateSecurityHealth()(saved),
            loading = false
        ).homeAssessment()
        assertEquals(HealthCheckId.WIFI_SECURITY, home.networkFinding?.issue?.checkId)
        assertEquals(HealthCheckId.WIFI_SECURITY, home.finding?.issue?.checkId)
        assertNull(home.deviceFinding)
    }
}
