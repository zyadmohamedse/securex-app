package com.securex.applock

import android.content.Intent
import com.securex.core.testing.FakeAppLockRepository
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class LockServiceLifecycleTest {
    @Test fun feedbackInterruptionDoesNotLoseBindingButUnbindDoes() {
        // Do not invoke Hilt onCreate: inject the isolated fake before calling these callbacks.
        val service = Robolectric.buildService(AppLockService::class.java).get()
        service.repository = FakeAppLockRepository()
        try {
            AppLockRuntime.mutableReady.value = true
            service.onInterrupt()
            assertTrue(AppLockRuntime.ready.value)
            service.onUnbind(Intent())
            assertFalse(AppLockRuntime.ready.value)
        } finally {
            AppLockRuntime.mutableReady.value = false
            AppLockRuntime.mutableLaunchBlocked.value = false
        }
    }

    @Test fun interruptionDoesNotInventAConnectionOrResolveALaunchFailure() {
        val service = Robolectric.buildService(AppLockService::class.java).get()
        service.repository = FakeAppLockRepository()
        try {
            AppLockRuntime.mutableReady.value = false
            AppLockRuntime.mutableLaunchBlocked.value = true
            service.onInterrupt()
            assertFalse(AppLockRuntime.ready.value)
            assertTrue(AppLockRuntime.launchBlocked.value)
            service.onUnbind(Intent())
            assertFalse(AppLockRuntime.launchBlocked.value)
        } finally {
            AppLockRuntime.mutableReady.value = false
            AppLockRuntime.mutableLaunchBlocked.value = false
        }
    }
}
