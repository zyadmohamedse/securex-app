package com.securex.feature.wifianalyzer

import com.securex.core.domain.network.DeviceDiscoveryResult
import com.securex.core.domain.network.DiscoveryScope
import com.securex.core.domain.network.DnsDiagnostics
import com.securex.core.domain.network.EgressDetails
import com.securex.core.domain.network.EndpointSpeed
import com.securex.core.domain.network.LocalDeviceDiscovery
import com.securex.core.domain.network.NetworkDiagnostics
import com.securex.core.domain.network.ResolverNetworkFacts
import com.securex.core.domain.network.ResolverObservation
import com.securex.core.domain.network.ResolverOutcome
import com.securex.core.domain.network.TrafficPeriod
import com.securex.core.domain.network.TrafficReadings
import com.securex.core.domain.network.TrafficSample
import com.securex.core.domain.network.TrafficUsage
import com.securex.core.testing.MainDispatcherRule
import kotlin.coroutines.Continuation
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiagnosticLifecycleTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun defaultNetworkSwitchAndLossDiscardOnlyTheAffectedObservation() = runTest {
        val service = object : NetworkDiagnostics {
            override val host = "measure.example"
            override suspend fun speed(): EndpointSpeed? = error("Wrong tool")
            override suspend fun publicIp() = EgressDetails("192.0.2.1", null, null, null)
        }
        val model = DiagnosticsViewModel(service)
        val session = DefaultLinkSession<Int>(model::clear)
        model.run(false)
        runCurrent()
        session.available(1)
        session.available(1)
        assertEquals("192.0.2.1", model.state.value.egress?.address)
        session.available(2)
        assertEquals(DiagnosticsUi(), model.state.value)
        model.run(false)
        runCurrent()
        session.lost(1)
        assertEquals("192.0.2.1", model.state.value.egress?.address)
        session.lost(2)
        assertEquals(DiagnosticsUi(), model.state.value)
    }

    @Test fun stoppingActivityPreventsLateUsageTotalsFromReturning() = runTest {
        lateinit var late: Continuation<TrafficUsage>
        val source = object : TrafficReadings {
            override fun sample(): TrafficSample? = null
            override suspend fun usage(packages: Set<String>, period: TrafficPeriod) =
                suspendCoroutine<TrafficUsage> { late = it }
        }
        val model = NetworkTrafficViewModel(source)
        model.load(emptyList(), TrafficPeriod.TODAY)
        runCurrent()
        model.stop()
        late.resume(TrafficUsage.Available(emptyList(), mobileIncluded = true))
        runCurrent()
        assertEquals(NetworkTrafficUi(), model.state.value)
    }

    @Test fun cancellationIsNeverReportedAsAnUnavailableReading() = runTest {
        val cancellation = CancellationException()
        val caught = try {
            diagnosticRead(false) { throw cancellation }
            null
        } catch (exception: CancellationException) {
            exception
        }
        assertTrue(caught === cancellation)
    }

    @Test fun cancelledSpeedCannotReplaceNewPublicIp() = runTest {
        lateinit var late: Continuation<EndpointSpeed?>
        val service = object : NetworkDiagnostics {
            override val host = "measure.example"
            override suspend fun speed() = suspendCoroutine<EndpointSpeed?> { late = it }
            override suspend fun publicIp() = EgressDetails("192.0.2.1", null, null, null)
        }
        val model = DiagnosticsViewModel(service)
        model.run(true)
        runCurrent()
        model.clear()
        model.run(false)
        runCurrent()
        late.resume(EndpointSpeed(20.0, null, null))
        runCurrent()
        assertEquals("192.0.2.1", model.state.value.egress?.address)
        assertNull(model.state.value.speed)
    }

    @Test fun deniedMeasurementIsRecoverableAndNeverInventsZero() = runTest {
        var attempts = 0
        val service = object : NetworkDiagnostics {
            override val host = "measure.example"
            override suspend fun speed(): EndpointSpeed {
                if (++attempts == 1) throw SecurityException()
                return EndpointSpeed(null, null, 32)
            }
            override suspend fun publicIp(): EgressDetails? = error("Wrong tool")
        }
        val model = DiagnosticsViewModel(service)
        model.run(true)
        model.run(true)
        runCurrent()
        assertEquals(1, attempts)
        assertEquals(DiagnosticsUi(failed = true), model.state.value)
        model.run(true)
        runCurrent()
        assertEquals(EndpointSpeed(null, null, 32), model.state.value.speed)
        assertFalse(model.state.value.failed)
    }

    @Test fun cancellingLookupDiscardsLateAnswersAndSkipsFurtherReads() = runTest {
        var reads = 0
        lateinit var late: Continuation<ResolverObservation>
        val source = object : DnsDiagnostics {
            override suspend fun readFacts(): ResolverNetworkFacts {
                reads++
                return ResolverNetworkFacts(connectionObserved = true, canTest = true)
            }
            override suspend fun test() = suspendCoroutine<ResolverObservation> { late = it }
        }
        val model = DnsDiagnosticsViewModel(source)
        model.refresh()
        runCurrent()
        model.test()
        runCurrent()
        model.cancel()
        late.resume(ResolverObservation(ResolverOutcome.ANSWERS, 1))
        runCurrent()
        assertNull(model.state.value.observation)
        assertFalse(model.state.value.running)
        assertEquals(1, reads)
    }

    @Test fun staleFactsCannotReenableTestingAfterConnectionLoss() = runTest {
        var reads = 0
        lateinit var late: Continuation<ResolverNetworkFacts>
        val source = object : DnsDiagnostics {
            override suspend fun readFacts() = if (++reads == 1) {
                suspendCoroutine<ResolverNetworkFacts> { late = it }
            } else {
                ResolverNetworkFacts()
            }
            override suspend fun test(): ResolverObservation = error("No eligible connection")
        }
        val model = DnsDiagnosticsViewModel(source)
        model.refresh()
        runCurrent()
        model.refresh()
        runCurrent()
        late.resume(ResolverNetworkFacts(connectionObserved = true, canTest = true))
        runCurrent()
        assertFalse(model.state.value.facts.canTest)
        assertFalse(model.state.value.loading)
    }

    @Test fun leavingDiscoveryDropsNonCooperativeResult() = runTest {
        lateinit var late: Continuation<DeviceDiscoveryResult>
        val service = object : LocalDeviceDiscovery {
            override fun currentScope() = object : DiscoveryScope {}
            override suspend fun discover(scope: DiscoveryScope) =
                suspendCoroutine<DeviceDiscoveryResult> { late = it }
        }
        val model = NetworkDevicesViewModel(service)
        model.ask()
        model.start()
        runCurrent()
        assertTrue(model.state.value.running)
        model.clear()
        late.resume(DeviceDiscoveryResult.Complete(emptyList(), partial = true))
        runCurrent()
        assertEquals(DevicesUi(), model.state.value)
    }
}
