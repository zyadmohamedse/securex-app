package com.securex.core.ui.health

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GraduationNetworkTest {
    @Test fun validatedInternetCannotEstablishWifiStrength() = runTest {
        val fixture = GraduationHealthFixture()
        val snapshot = fixture.scan()
        val calculate = CalculateSecurityHealth()
        val saved =
            HealthUiState(snapshot = snapshot, summary = calculate(snapshot), loading = false)
        assertEquals(NetworkCheckup.OK, saved.networkCheckup())
        val expected = NetworkCheckup.INCOMPLETE
        for (type in listOf(WifiSecurityType.PERSONAL, WifiSecurityType.ENTERPRISE)) {
            val next = fixture.scan(wifi = type)
            val limited = saved.copy(snapshot = next, summary = calculate(next))
            assertEquals(type.name, expected, limited.networkCheckup())
        }
    }
}
