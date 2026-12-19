package com.securex.core.domain.health

import com.securex.core.model.health.HealthCheckId
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthProvider
import com.securex.core.testing.FakeHealthRepository
import com.securex.core.testing.GraduationHealthFixture
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HealthRefreshSharingTest {
    @Test fun verificationCannotJoinSomeoneElsesScanOrReuseDeletedOrChangedEvidence() = runTest {
        val fixture = GraduationHealthFixture()
        val before = fixture.scan(lock = false)
        val repository = fixture.repository
        val provider = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply {
            delayMillis = 100
        }
        val runner = RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock(1))
        val owner = async { runner() }
        runCurrent()
        assertNull(runner.verify(before))
        val changed = owner.await()
        assertEquals(before.checkedAtMillis, changed.checkedAtMillis)
        assertNull(runner.verify(before))
        assertEquals(2, repository.writes)
        runner.clearSavedResults()
        assertNull(runner.verify(changed))
        assertNull(repository.saved.value)
        assertNull(runner.progress.value)
    }

    @Test fun verificationCommitsOnceEvenWhenTimeHasNotAdvanced() = runTest {
        val fixture = GraduationHealthFixture()
        val before = fixture.scan(lock = false)
        val runner = RunSecurityHealthRefresh(emptySet(), fixture.repository, FakeHealthClock(1))
        val result = runner.verify(before)
        assertNotNull(result)
        assertEquals(result, fixture.repository.saved.value)
        assertEquals(2, fixture.repository.writes)
    }

    @Test fun concurrentRequestsShareOneAssessmentAndOneCommittedSnapshot() = runTest {
        val repository = FakeHealthRepository()
        val provider = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply {
            delayMillis = 100
        }
        val runner = RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock())
        val owner = async { runner() }
        runCurrent()
        assertNotNull(runner.progress.value)
        val joining = async { runner() }
        advanceUntilIdle()
        assertEquals(owner.await(), joining.await())
        assertEquals(1, repository.writes)
        assertEquals(100L, testScheduler.currentTime)
        assertNull(runner.progress.value)
    }

    @Test fun cancellingAJoiningScreenDoesNotCancelTheOwnersSave() = runTest {
        val repository = FakeHealthRepository()
        val provider = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply {
            delayMillis = 100
        }
        val runner = RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock())
        val owner = async { runner() }
        runCurrent()
        val joining = async { runner() }
        runCurrent()
        joining.cancelAndJoin()
        assertFalse(owner.isCancelled)
        advanceUntilIdle()
        owner.await()
        assertEquals(1, repository.writes)
        assertNull(runner.progress.value)
    }

    @Test fun ownerCancellationCancelsJoinersWithoutSavingAndAllowsRetry() = runTest {
        val repository = FakeHealthRepository()
        val provider = FakeHealthProvider(setOf(HealthCheckId.SECURE_LOCK)).apply {
            delayMillis = 100
        }
        val runner = RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock())
        val owner = async { runner() }
        runCurrent()
        val joining = async { runner() }
        runCurrent()
        owner.cancelAndJoin()
        runCurrent()
        assertTrue(joining.isCancelled)
        assertEquals(0, repository.writes)
        assertNull(runner.progress.value)
        runner()
        assertEquals(1, repository.writes)
    }

    @Test fun failedSaveClearsBusyAndExplicitRetryCanCommit() = runTest {
        val repository = FakeHealthRepository().apply { writeFailure = IllegalStateException() }
        val runner = RunSecurityHealthRefresh(emptySet(), repository, FakeHealthClock())
        val failed = runCatching { runner() }
        assertTrue(failed.isFailure)
        assertNull(runner.progress.value)
        assertNull(repository.saved.value)
        assertTrue(runner.failed.value)
        repository.writeFailure = null
        runner()
        assertEquals(1, repository.writes)
        assertNotNull(repository.saved.value)
        assertFalse(runner.failed.value)
    }
}
