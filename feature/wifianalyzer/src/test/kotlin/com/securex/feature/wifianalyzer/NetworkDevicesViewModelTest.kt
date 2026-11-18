package com.securex.feature.wifianalyzer

import com.securex.core.domain.network.DeviceDiscoveryResult
import com.securex.core.domain.network.DiscoveryScope
import com.securex.core.domain.network.LocalDeviceDiscovery
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NetworkDevicesViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun decliningConsentPreventsDiscovery() = runTest {
        val discovery = FakeDiscovery()
        val model = NetworkDevicesViewModel(discovery)
        model.ask()
        assertTrue(model.state.value.consent)
        model.clear()
        model.start()
        runCurrent()
        assertEquals(0, discovery.starts)
    }

    @Test fun duplicateConfirmationStartsOnceAndLeavingCancels() = runTest {
        val discovery = FakeDiscovery()
        val model = NetworkDevicesViewModel(discovery)
        model.ask()
        model.start()
        model.start()
        runCurrent()
        assertEquals(1, discovery.starts)
        assertTrue(model.state.value.running)
        model.clear()
        runCurrent()
        assertTrue(discovery.cancelled)
        assertFalse(model.state.value.running)
    }

    private class FakeDiscovery : LocalDeviceDiscovery {
        private val scope = object : DiscoveryScope {}
        var starts = 0
        var cancelled = false

        override fun currentScope(): DiscoveryScope = scope

        override suspend fun discover(scope: DiscoveryScope): DeviceDiscoveryResult {
            starts++
            return try {
                awaitCancellation()
            } finally {
                cancelled = true
            }
        }
    }
}
