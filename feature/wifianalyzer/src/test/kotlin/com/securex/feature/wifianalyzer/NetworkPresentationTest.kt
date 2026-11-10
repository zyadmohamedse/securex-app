package com.securex.feature.wifianalyzer

import com.securex.core.designsystem.component.Tone
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import org.junit.Assert.assertEquals
import org.junit.Test

class NetworkPresentationTest {
    @Test fun oldSnapshotMissingWifiIsNotModernOrPassed() {
        val state = networkFixture()
        val snapshot = requireNotNull(state.snapshot)
        val old = state.copy(
            snapshot = snapshot.copy(
                checks = snapshot.checks.filter { it.id != HealthCheckId.WIFI_SECURITY }
            )
        )
        assertEquals(R.string.network_scan_limited, old.networkMessage().title)
        assertEquals(Tone.INFO, old.networkMessage().tone)
    }

    @Test fun unavailableStoredPassCannotProduceGreenConclusion() {
        val state = networkFixture()
        val snapshot = requireNotNull(state.snapshot)
        val unreadable = state.copy(
            snapshot = snapshot.copy(
                checks = snapshot.checks.map {
                    if (it.id == HealthCheckId.WIFI_SECURITY) {
                        it.copy(
                            availability = CapabilityAvailability.UNAVAILABLE,
                            outcome = CheckOutcome.PASS
                        )
                    } else {
                        it
                    }
                }
            )
        )
        assertEquals(R.string.network_scan_limited, unreadable.networkMessage().title)
        assertEquals(CheckOutcome.NOT_ASSESSED, unreadable.networkChecks().first().outcome)
    }

    @Test fun readErrorCannotProduceGreenConclusion() {
        val state = networkFixture()
        val snapshot = requireNotNull(state.snapshot)
        val unreadable = state.copy(
            snapshot = snapshot.copy(
                checks = snapshot.checks.map {
                    if (it.id == HealthCheckId.WIFI_SECURITY) {
                        it.copy(observation = HealthObservation.READ_ERROR)
                    } else {
                        it
                    }
                }
            )
        )
        assertEquals(R.string.network_scan_limited, unreadable.networkMessage().title)
    }
}
