package com.securex.feature.applock

import com.securex.core.domain.applock.AppLockConfiguration
import com.securex.core.domain.applock.LockAuthentication
import com.securex.core.domain.applock.LockMethod
import com.securex.core.testing.FakeAppInspector
import com.securex.core.testing.FakeAppLockRepository
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppLockViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repository = FakeAppLockRepository()
    private val inspector = FakeAppInspector()
    private fun enter(viewModel: AppLockViewModel, value: String) {
        value.forEach { viewModel.digit(it - '0') }
    }

    @Test fun replacingPinWithPatternPreservesAppsAndRequiresConfirmation() = runTest {
        val chosen = setOf("example.locked")
        repository.mutable.value = AppLockConfiguration(
            loading = false,
            configured = true,
            selectedPackages = chosen,
            biometrics = true
        )
        val model = AppLockViewModel(repository, inspector)
        runCurrent()
        enter(model, "123456")
        runCurrent()
        assertEquals(LockStage.MANAGE, model.state.value.stage)
        model.changeMethod(LockMethod.PATTERN)
        listOf(1, 2, 5, 8).forEach(model::node)
        model.submit()
        assertEquals(LockMethod.PIN, repository.mutable.value.method)
        listOf(1, 2, 5, 8).forEach(model::node)
        model.submit()
        runCurrent()
        assertEquals(LockMethod.PATTERN, repository.mutable.value.method)
        assertEquals(chosen, repository.mutable.value.selectedPackages)
        assertEquals(true, repository.mutable.value.biometrics)
        assertEquals(LockStage.MANAGE, model.state.value.stage)
    }

    @Test fun setupRequiresConfirmationAndMismatchNeverSaves() = runTest {
        val model = AppLockViewModel(repository, inspector)
        runCurrent()
        model.acceptDisclosure()
        enter(model, "123456")
        model.submit()
        assertEquals(LockStage.CONFIRM, model.state.value.stage)
        enter(model, "654321")
        model.submit()
        assertEquals(LockMessage.MISMATCH, model.state.value.message)
        assertEquals(0, repository.setupCalls)
        enter(model, "123456")
        model.submit()
        runCurrent()
        assertEquals(1, repository.setupCalls)
        assertEquals(LockStage.MANAGE, model.state.value.stage)
        assertEquals(0, model.state.value.digits)
    }

    @Test fun wrongOrThrottledCredentialNeverUnlocksAndInputClears() = runTest {
        repository.mutable.value = AppLockConfiguration(loading = false, configured = true)
        val model = AppLockViewModel(repository, inspector)
        model.configureForEnforcement(true)
        runCurrent()
        for ((outcome, message) in listOf(
            LockAuthentication.REJECTED to LockMessage.WRONG,
            LockAuthentication.THROTTLED to LockMessage.WAIT
        )) {
            repository.authentication = outcome
            enter(model, "123456")
            model.submit()
            runCurrent()
            assertEquals(LockStage.AUTHENTICATE, model.state.value.stage)
            assertEquals(message, model.state.value.message)
            assertEquals(0, model.state.value.digits)
        }
    }

    @Test fun savedCooldownCountsDownAndReenablesCredentialEntryAtExpiry() = runTest {
        val epoch = 100_000L
        repository.mutable.value = AppLockConfiguration(
            loading = false,
            configured = true,
            retryAtMillis = epoch + 30_000L
        )
        val model = AppLockViewModel(repository, inspector) { epoch + testScheduler.currentTime }
        model.configureForEnforcement(true)
        runCurrent()
        assertEquals(30, model.state.value.retrySeconds)
        assertFalse(model.state.value.credentialInputEnabled)
        enter(model, "123456")
        model.submit()
        assertEquals(0, model.state.value.digits)
        assertEquals(LockStage.AUTHENTICATE, model.state.value.stage)

        advanceTimeBy(1_000)
        runCurrent()
        assertEquals(29, model.state.value.retrySeconds)

        advanceTimeBy(28_999)
        runCurrent()
        assertEquals(1, model.state.value.retrySeconds)
        assertFalse(model.state.value.credentialInputEnabled)

        advanceTimeBy(1)
        runCurrent()
        assertEquals(0, model.state.value.retrySeconds)
        assertTrue(model.state.value.credentialInputEnabled)
        enter(model, "123456")
        runCurrent()
        assertEquals(LockStage.UNLOCKED, model.state.value.stage)
    }

    @Test fun saveFailureRemainsRecoverableAndBackgroundClearsConfirmation() = runTest {
        val model = AppLockViewModel(repository, inspector)
        runCurrent()
        model.acceptDisclosure()
        enter(model, "123456")
        model.submit()
        model.backgrounded()
        assertEquals(LockStage.CREATE, model.state.value.stage)
        enter(model, "123456")
        model.submit()
        enter(model, "123456")
        repository.failure = IllegalStateException()
        model.submit()
        runCurrent()
        assertEquals(LockMessage.STORAGE_ERROR, model.state.value.message)
        assertFalse(model.state.value.busy)
        assertEquals(LockStage.CREATE, model.state.value.stage)
    }

    @Test fun cancellationDoesNotBecomeAnOrdinaryError() = runTest {
        repository.mutable.value = AppLockConfiguration(loading = false, configured = true)
        val model = AppLockViewModel(repository, inspector)
        runCurrent()
        repository.failure = kotlin.coroutines.cancellation.CancellationException()
        enter(model, "123456")
        model.submit()
        runCurrent()
        assertEquals(LockMessage.NONE, model.state.value.message)
        assertFalse(model.state.value.busy)
    }

    @Test fun leavingDuringAuthenticationCannotDeliverAnUnlockLater() = runTest {
        repository.mutable.value = AppLockConfiguration(loading = false, configured = true)
        repository.authenticationDelay = 1000L
        val model = AppLockViewModel(repository, inspector)
        model.configureForEnforcement(true)
        runCurrent()
        enter(model, "123456")
        model.submit()
        runCurrent()
        model.backgrounded()
        advanceUntilIdle()
        assertEquals(LockStage.AUTHENTICATE, model.state.value.stage)
        assertEquals(0, model.state.value.digits)
        assertFalse(model.state.value.busy)
    }

    @Test fun reopeningWithoutAStoredCredentialReturnsToSetup() = runTest {
        val model = AppLockViewModel(repository, inspector)
        runCurrent()
        model.acceptDisclosure()
        enter(model, "123456")
        model.submit()
        model.authenticateAgain()
        assertEquals(LockStage.DISCLOSURE, model.state.value.stage)
        assertEquals(0, model.state.value.digits)
    }

    @Test fun aCredentialSavedWhileBackgroundedRequiresAuthenticationOnReturn() = runTest {
        val model = AppLockViewModel(repository, inspector)
        runCurrent()
        model.acceptDisclosure()
        model.backgrounded()
        repository.mutable.value = AppLockConfiguration(loading = false, configured = true)
        runCurrent()
        assertEquals(LockStage.AUTHENTICATE, model.state.value.stage)
    }

    @Test fun completedPinUnlocksOnceWithoutContinue() = runTest {
        repository.mutable.value = AppLockConfiguration(loading = false, configured = true)
        repository.authenticationDelay = 100L
        val model = AppLockViewModel(repository, inspector)
        model.configureForEnforcement(true)
        runCurrent()
        enter(model, "12345")
        assertEquals(LockStage.AUTHENTICATE, model.state.value.stage)
        model.digit(6)
        assertEquals(true, model.state.value.busy)
        model.digit(7)
        model.submit()
        advanceUntilIdle()
        assertEquals(LockStage.UNLOCKED, model.state.value.stage)
        assertEquals(0, model.state.value.digits)
    }

    @Test fun biometricRetryAfterCancellationAcceptsAndClearsPartialPin() = runTest {
        repository.mutable.value =
            AppLockConfiguration(loading = false, configured = true, biometrics = true)
        val model = AppLockViewModel(repository, inspector)
        model.configureForEnforcement(true)
        runCurrent()
        model.platformAuthFailed()
        enter(model, "123")
        model.biometricSucceeded(repository.biometricChallenge())
        advanceUntilIdle()
        assertEquals(LockStage.UNLOCKED, model.state.value.stage)
        assertEquals(0, model.state.value.digits)
        assertEquals(emptyList<Int>(), model.state.value.nodes)
    }

    @Test fun biometricEnforcementSuccessEndsChallengeWithoutLoadingApplicationList() = runTest {
        repository.mutable.value =
            AppLockConfiguration(loading = false, configured = true, biometrics = true)
        val model = AppLockViewModel(repository, inspector)
        model.configureForEnforcement(true)
        runCurrent()
        model.biometricSucceeded(repository.biometricChallenge())
        advanceUntilIdle()
        assertEquals(LockStage.UNLOCKED, model.state.value.stage)
        assertEquals(emptyList<com.securex.core.model.InspectedApp>(), model.state.value.apps)
        model.backgrounded()
        assertEquals(LockStage.UNLOCKED, model.state.value.stage)
    }

    @Test fun recoveryCodeIsTransientAndFailureNeverResetsConfiguration() = runTest {
        repository.mutable.value = AppLockConfiguration(loading = false, configured = true)
        val model = AppLockViewModel(repository, inspector)
        runCurrent()
        enter(model, "123456")
        runCurrent()
        model.createRecoveryCode()
        runCurrent()
        assertEquals(LockStage.RECOVERY_CODE, model.state.value.stage)
        assertEquals(32, model.state.value.recoveryCode.length)
        model.backgrounded()
        assertEquals("", model.state.value.recoveryCode)
        assertEquals(LockStage.AUTHENTICATE, model.state.value.stage)
        model.resetScreen()
        repository.authentication = LockAuthentication.REJECTED
        model.recoveryInput("wrong")
        model.resetWithRecovery()
        runCurrent()
        assertEquals(LockStage.RESET, model.state.value.stage)
        assertEquals(LockMessage.RECOVERY_WRONG, model.state.value.message)
        assertEquals("", model.state.value.recoveryInput)
        org.junit.Assert.assertTrue(model.state.value.configuration.configured)
        repository.authentication = LockAuthentication.ACCEPTED
        model.recoveryInput("0123456789ABCDEF0123456789ABCDEF")
        model.resetWithRecovery()
        runCurrent()
        assertEquals(LockStage.DISCLOSURE, model.state.value.stage)
        assertEquals(LockMessage.RESET_DONE, model.state.value.message)
        assertFalse(model.state.value.configuration.configured)
    }

    @Test fun biometricResetCallbackAfterLeavingResetIsIgnored() = runTest {
        repository.mutable.value = AppLockConfiguration(loading = false, configured = true)
        val model = AppLockViewModel(repository, inspector)
        runCurrent()
        model.resetScreen()
        val challenge = repository.biometricChallenge()
        model.cancelReset()
        model.resetSucceeded(challenge)
        runCurrent()
        assertEquals(LockStage.AUTHENTICATE, model.state.value.stage)
        org.junit.Assert.assertTrue(model.state.value.configuration.configured)
    }

    @Test fun patternErrorsAreDistinctAndEveryRejectionEmitsFeedback() = runTest {
        repository.mutable.value = AppLockConfiguration(
            loading = false,
            configured = true,
            method = com.securex.core.domain.applock.LockMethod.PATTERN
        )
        repository.authentication = LockAuthentication.REJECTED
        val model = AppLockViewModel(repository, inspector)
        runCurrent()
        model.submit()
        assertEquals(LockMessage.EMPTY, model.state.value.message)
        assertEquals(1L, model.state.value.rejectionEvent)
        model.node(1)
        model.submit()
        assertEquals(LockMessage.TOO_SHORT, model.state.value.message)
        assertEquals(emptyList<Int>(), model.state.value.nodes)
        repeat(2) {
            listOf(1, 2, 5, 8).forEach(model::node)
            model.submit()
            runCurrent()
            assertEquals(LockMessage.WRONG, model.state.value.message)
            assertEquals(3L + it, model.state.value.rejectionEvent)
        }
        model.biometricRejected()
        assertEquals(LockMessage.BIOMETRIC_REJECTED, model.state.value.message)
        assertEquals(5L, model.state.value.rejectionEvent)
        model.platformAuthFailed()
        assertEquals(5L, model.state.value.rejectionEvent)
    }
}
