package com.securex.core.ui.health

import com.securex.core.model.health.HealthSnapshot
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HealthStateControllerTest {
    private val snapshot = HealthSnapshot(1, "test", emptyList(), emptyList())

    @Test fun cancellationDuringAwaitSetupAlwaysReleasesBusyState() = runTest {
        val controller =
            HealthStateController(backgroundScope, MutableStateFlow(snapshot), {
                snapshot
            }, { null })
        runCurrent()
        val task = launch(start = CoroutineStart.UNDISPATCHED) { controller.refreshAndAwait() }
        task.cancelAndJoin()
        runCurrent()
        assertFalse(controller.state.value.busy)
        assertFalse(controller.state.value.failed)
    }

    @Test fun observerFailureSurvivesSaveAndExplicitReloadRecoversDeletion() = runTest {
        val saved = MutableStateFlow<HealthSnapshot?>(snapshot)
        var reads = 0
        val controller = HealthStateController(
            backgroundScope,
            flow {
                if (++reads == 2) error("synthetic read failure")
                saved.collect { emit(it) }
            },
            {
                delay(100)
                snapshot
            },
            { null }
        )
        runCurrent()
        controller.refresh()
        runCurrent()
        advanceTimeBy(100)
        runCurrent()
        assertTrue(controller.state.value.readFailed)
        assertFalse(controller.state.value.writeFailed)
        saved.value = null
        controller.retry()
        runCurrent()
        assertFalse(controller.state.value.failed)
        assertEquals(null, controller.state.value.snapshot)
    }

    @Test fun delayedReadCannotClearWriteFailureAndRepeatedTapsAreGuarded() = runTest {
        var reads = 0
        var writes = 0
        val controller = HealthStateController(
            backgroundScope,
            flow {
                if (++reads > 1) delay(100)
                emit(snapshot)
            },
            {
                writes++
                error("synthetic save failure")
            },
            { null }
        )
        runCurrent()
        controller.refresh()
        controller.refresh()
        runCurrent()
        advanceTimeBy(100)
        runCurrent()
        assertEquals(1, writes)
        assertTrue(controller.state.value.writeFailed)
        assertFalse(controller.state.value.readFailed)
        assertFalse(controller.state.value.busy)
    }

    @Test fun cancellationIsNotAnOrdinaryWriteFailure() = runTest {
        val controller = HealthStateController(
            backgroundScope,
            MutableStateFlow(snapshot),
            { throw CancellationException() },
            { null }
        )
        runCurrent()
        controller.refresh()
        runCurrent()
        assertFalse(controller.state.value.failed)
        assertFalse(controller.state.value.busy)
    }

    @Test fun retryAfterAFailedSaveRepeatsTheExplicitAssessment() = runTest {
        var writes = 0
        var fail = true
        val controller = HealthStateController(
            backgroundScope,
            MutableStateFlow(snapshot),
            {
                writes++
                if (fail) error("synthetic save failure")
                snapshot
            },
            { null }
        )
        runCurrent()
        controller.refresh()
        runCurrent()
        assertTrue(controller.state.value.writeFailed)
        fail = false
        controller.retry()
        runCurrent()
        assertEquals(2, writes)
        assertFalse(controller.state.value.failed)
    }
}
