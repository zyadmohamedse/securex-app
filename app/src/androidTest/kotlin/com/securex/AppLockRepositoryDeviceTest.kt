package com.securex

import android.content.ContextWrapper
import android.os.Bundle
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.securex.core.data.applock.AndroidAppLockRepository
import com.securex.core.domain.applock.LockAuthentication
import com.securex.core.domain.applock.LockMethod
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Production adapter, isolated file and synthetic inputs; owner's configuration is untouched. */
@RunWith(AndroidJUnit4::class)
class AppLockRepositoryDeviceTest {
    @Test fun pinAndPatternUnlockOnlyAfterTheCooldownOnDevice() = runBlocking {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(base.cacheDir, "lock-cooldown-test-${SystemClock.elapsedRealtime()}")
        check(directory.mkdirs())
        val fixtures = LockMethod.entries.map { method -> File(directory, method.name) }
        try {
            val credentials = LockMethod.entries.zip(fixtures).map { (method, path) ->
                check(path.mkdir())
                val context = object : ContextWrapper(base) {
                    override fun getNoBackupFilesDir(): File = path
                }
                val repository = AndroidAppLockRepository(context)
                val correct = if (method == LockMethod.PIN) "135790" else "1258"
                val wrong = if (method == LockMethod.PIN) "999999" else "1478"
                repository.load()
                repository.setup(method, correct.toCharArray())
                repeat(4) {
                    assertEquals(
                        LockAuthentication.REJECTED,
                        repository.authenticate(wrong.toCharArray())
                    )
                }
                assertEquals(
                    LockAuthentication.THROTTLED,
                    repository.authenticate(wrong.toCharArray())
                )
                val reopened = AndroidAppLockRepository(context)
                reopened.load()
                assertEquals(
                    LockAuthentication.THROTTLED,
                    reopened.authenticate(correct.toCharArray())
                )
                reopened to correct
            }
            val retryAt = credentials.maxOf { (repository, _) ->
                repository.configuration.value.retryAtMillis
            }
            delay((retryAt - System.currentTimeMillis()).coerceAtLeast(0L) + 20L)
            for ((repository, correct) in credentials) {
                assertEquals(
                    LockAuthentication.ACCEPTED,
                    repository.authenticate(correct.toCharArray())
                )
            }
        } finally {
            for (path in fixtures) {
                File(path, "app-lock-v1.bin").delete()
                path.delete()
            }
            directory.delete()
        }
    }

    @Test fun deviceBoundPinPatternAndRecovery() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val base = instrumentation.targetContext
        val directory = File(base.cacheDir, "lock-test-${SystemClock.elapsedRealtime()}")
        check(directory.mkdirs())
        val context = object : ContextWrapper(base) {
            override fun getNoBackupFilesDir(): File = directory
        }
        try {
            for ((method, value) in listOf(
                LockMethod.PIN to "135790",
                LockMethod.PATTERN to "1258"
            )) {
                val repository = AndroidAppLockRepository(context)
                repository.load()
                repository.setup(method, value.toCharArray())
                repository.select("org.example.synthetic", true)
                val samples = (1..6).map {
                    repository.clearSession()
                    assertTrue(repository.requestLock("org.example.synthetic"))
                    val start = SystemClock.elapsedRealtime()
                    assertEquals(
                        LockAuthentication.ACCEPTED,
                        repository.authenticate(value.toCharArray())
                    )
                    val duration = SystemClock.elapsedRealtime() - start
                    assertFalse(repository.requestLock("org.example.synthetic"))
                    duration
                }
                instrumentation.sendStatus(
                    0,
                    Bundle().apply {
                        putString(
                            "synthetic_repository_${method.name.lowercase()}_ms",
                            samples.joinToString(",")
                        )
                    }
                )
                assertTrue("Bound verifier unexpectedly slow", samples.all { it < 1500 })
                repository.setBiometrics(true)
                repository.clearSession()
                assertTrue(repository.requestLock("org.example.synthetic"))
                val oldChallenge = repository.biometricChallenge()
                val configurationTarget = com.securex.applock.configurationLockTarget(
                    changingConfigurations = true,
                    finishing = false,
                    enforcing = true,
                    activityTarget = "org.example.synthetic",
                    pendingTarget = repository.pendingPackage.value
                )
                repository.clearSession()
                assertTrue(repository.requestLock(checkNotNull(configurationTarget)))
                var staleRejected = false
                try {
                    repository.biometricAuthenticated(oldChallenge)
                } catch (_: kotlin.coroutines.cancellation.CancellationException) {
                    staleRejected = true
                }
                assertTrue("Rotation must invalidate the old prompt", staleRejected)
                assertEquals("org.example.synthetic", repository.pendingPackage.value)
                assertEquals(
                    LockAuthentication.ACCEPTED,
                    repository.authenticate(value.toCharArray())
                )
                val code = repository.createRecoveryCode()
                val reopened = AndroidAppLockRepository(context)
                reopened.load()
                assertTrue(reopened.configuration.value.recoveryReady)
                assertEquals(
                    LockAuthentication.REJECTED,
                    reopened.resetWithRecoveryCode("wrong".toCharArray())
                )
                assertEquals(LockAuthentication.ACCEPTED, reopened.resetWithRecoveryCode(code))
                assertTrue(code.all { it == '\u0000' })
                assertFalse(reopened.configuration.value.configured)
            }
        } finally {
            // Only this test-created file, never the real no-backup directory or Keystore keys.
            File(directory, "app-lock-v1.bin").delete()
            directory.delete()
        }
    }
}
