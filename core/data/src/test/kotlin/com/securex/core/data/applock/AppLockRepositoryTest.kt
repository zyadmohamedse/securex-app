package com.securex.core.data.applock

import com.securex.core.domain.applock.LockAuthentication
import com.securex.core.domain.applock.LockMethod
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class AppLockRepositoryTest {
    private fun repository(storage: LockStorage, elapsed: () -> Long, wall: () -> Long) =
        AndroidAppLockRepository(
            storage,
            elapsed,
            wall,
            BoundLockCredential { secret, salt ->
                javax.crypto.Mac.getInstance("HmacSHA256").run {
                    init(javax.crypto.spec.SecretKeySpec(ByteArray(32) { 42 }, "HmacSHA256"))
                    update(salt)
                    doFinal(secret.concatToString().toByteArray())
                }
            }
        )

    private class Storage : LockStorage {
        var raw: String? = null
        var fail = false
        var onWrite: (() -> Unit)? = null
        override fun read(): String? = raw
        override fun write(json: String) {
            check(!fail)
            raw = json
            onWrite?.invoke()
        }
        override fun clear() {
            check(!fail)
            raw = null
        }
    }

    @Test fun selectedAppsRequireSuccessfulAuthenticationAndRelockOnLeave() = runBlocking {
        val storage = Storage()
        var elapsed = 10L
        val repository = repository(storage, { elapsed }, { 100_000L })
        repository.load()
        val secret = "123456".toCharArray()
        repository.setup(LockMethod.PIN, secret)
        assertTrue(secret.all { it == '\u0000' })
        repository.select("org.example.app", true)
        elapsed = 130_000L
        assertTrue(runCatching { repository.select("org.example.other", true) }.isFailure)
        assertTrue(repository.requestLock("org.example.app"))
        repository.foregroundChanged("org.example.home")
        assertNull(repository.pendingPackage.value)
        assertTrue(repository.requestLock("org.example.app"))
        assertEquals(LockAuthentication.ACCEPTED, repository.authenticate("123456".toCharArray()))
        assertNull(repository.pendingPackage.value)
        assertFalse(repository.requestLock("org.example.app"))
        repository.foregroundChanged("org.example.home")
        assertTrue(repository.requestLock("org.example.app"))
        repository.clearSession()
        assertTrue(repository.requestLock("org.example.app"))
    }

    @Test fun fifthWrongPinOrPatternStartsAFullCooldownThatSurvivesReload() = runBlocking {
        for (method in LockMethod.entries) {
            val secret = if (method == LockMethod.PIN) "123456" else "1258"
            val wrong = if (method == LockMethod.PIN) "999999" else "1478"
            var now = 100_000L
            val storage = Storage()
            val repository = repository(storage, { 10L }, { now })
            repository.load()
            repository.setup(method, secret.toCharArray())
            repeat(4) {
                assertEquals(
                    LockAuthentication.REJECTED,
                    repository.authenticate(wrong.toCharArray())
                )
                assertEquals(0L, repository.configuration.value.retryAtMillis)
            }
            assertEquals(LockAuthentication.THROTTLED, repository.authenticate(wrong.toCharArray()))
            assertEquals(130_000L, repository.configuration.value.retryAtMillis)

            now = 129_999L
            val reopened = repository(storage, { 10L }, { now })
            reopened.load()
            assertEquals(LockAuthentication.THROTTLED, reopened.authenticate(secret.toCharArray()))
            assertEquals(130_000L, reopened.configuration.value.retryAtMillis)

            now = 130_000L
            repeat(4) {
                assertEquals(
                    LockAuthentication.REJECTED,
                    reopened.authenticate(wrong.toCharArray())
                )
                assertEquals(0L, reopened.configuration.value.retryAtMillis)
            }
            assertEquals(LockAuthentication.THROTTLED, reopened.authenticate(wrong.toCharArray()))
            now = 160_000L
            assertEquals(LockAuthentication.REJECTED, reopened.authenticate(wrong.toCharArray()))
            assertEquals(0L, reopened.configuration.value.retryAtMillis)
            assertEquals(LockAuthentication.ACCEPTED, reopened.authenticate(secret.toCharArray()))
        }
    }

    @Test fun methodReplacementIsAuthorizedAtomicAndPreservesLockChoices() = runBlocking {
        val storage = Storage()
        val repository = repository(storage, { 10L }, { 100_000L })
        repository.load()
        repository.setup(LockMethod.PIN, "123456".toCharArray())
        repository.select("org.example.app", true)
        repository.setBiometrics(true)
        repository.clearSession()
        val rejected = "1258".toCharArray()
        assertTrue(runCatching { repository.changeMethod(LockMethod.PATTERN, rejected) }.isFailure)
        assertTrue(rejected.all { it == '\u0000' })
        assertEquals(LockAuthentication.ACCEPTED, repository.authenticate("123456".toCharArray()))
        storage.fail = true
        assertTrue(
            runCatching {
                repository.changeMethod(LockMethod.PATTERN, "1258".toCharArray())
            }.isFailure
        )
        assertEquals(LockMethod.PIN, repository.configuration.value.method)
        storage.fail = false
        repository.changeMethod(LockMethod.PATTERN, "1258".toCharArray())
        val reopened = repository(storage, { 10L }, { 100_000L })
        reopened.load()
        assertEquals(setOf("org.example.app"), reopened.configuration.value.selectedPackages)
        assertTrue(reopened.configuration.value.biometrics)
        assertEquals(LockAuthentication.REJECTED, reopened.authenticate("123456".toCharArray()))
        assertEquals(LockAuthentication.ACCEPTED, reopened.authenticate("1258".toCharArray()))
    }

    @Test fun failedWriteDoesNotPublishSelectionOrSuccessfulReset() = runBlocking {
        val storage = Storage()
        val repository = repository(storage, { 10L }, { 100_000L })
        repository.load()
        repository.setup(LockMethod.PIN, "123456".toCharArray())
        storage.fail = true
        assertTrue(runCatching { repository.select("org.example.app", true) }.isFailure)
        assertTrue(repository.configuration.value.selectedPackages.isEmpty())
        assertTrue(
            runCatching {
                repository.resetAfterBiometric(repository.biometricChallenge())
            }.isFailure
        )
        assertTrue(repository.configuration.value.configured)
    }

    @Test fun unreadableStoragePreservedUntilTrustedDeviceReset() = runBlocking {
        val storage = Storage().apply { raw = "unreadable" }
        val repository = repository(storage, { 10L }, { 100_000L })
        repository.load()
        assertTrue(repository.configuration.value.readFailed)
        assertEquals("unreadable", storage.raw)
        assertFalse(repository.requestLock("org.example.app"))
        repository.resetAfterBiometric(repository.biometricChallenge())
        assertNull(storage.raw)
        assertFalse(repository.configuration.value.readFailed)
        assertFalse(repository.configuration.value.configured)
    }

    @Test fun credentialCommitCannotRestoreAnEndedAuthenticationSession() = runBlocking {
        val storage = Storage()
        val repository = repository(storage, { 10L }, { 100_000L })
        repository.load()
        repository.setup(LockMethod.PIN, "123456".toCharArray())
        repository.select("org.example.app", true)
        assertTrue(repository.requestLock("org.example.app"))
        repository.authenticate("999999".toCharArray())
        storage.onWrite = { repository.clearSession() }
        val result = runCatching { repository.authenticate("123456".toCharArray()) }
        assertTrue(result.exceptionOrNull() is kotlin.coroutines.cancellation.CancellationException)
        assertTrue(repository.requestLock("org.example.app"))
        assertTrue(runCatching { repository.select("org.example.other", true) }.isFailure)
    }

    @Test fun verifierUsesRandomSaltAndNoRawSecretIsStored() {
        val first = LockCredential.salt()
        val second = LockCredential.salt()
        assertFalse(first.contentEquals(second))
        val one = LockCredential.derive("123456".toCharArray(), first)
        assertTrue(
            LockCredential.matches(one, LockCredential.derive("123456".toCharArray(), first))
        )
        assertFalse(
            LockCredential.matches(one, LockCredential.derive("123456".toCharArray(), second))
        )
    }

    @Test fun biometricSuccessIsBoundToCurrentTargetAndDoesNotImmediatelyRelock() = runBlocking {
        val repository = repository(Storage(), { 10L }, { 100_000L })
        repository.load()
        repository.setup(LockMethod.PIN, "123456".toCharArray())
        repository.select("org.example.app", true)
        repository.setBiometrics(true)
        repository.clearSession()
        assertTrue(repository.requestLock("org.example.app"))
        assertTrue(
            runCatching {
                repository.biometricAuthenticated(
                    repository.biometricChallenge().copy(packageName = "org.example.other")
                )
            }.exceptionOrNull()
                is kotlin.coroutines.cancellation.CancellationException
        )
        assertEquals("org.example.app", repository.pendingPackage.value)
        val stale = repository.biometricChallenge()
        repository.clearSession()
        assertTrue(repository.requestLock("org.example.app"))
        assertTrue(
            runCatching { repository.biometricAuthenticated(stale) }.exceptionOrNull()
                is kotlin.coroutines.cancellation.CancellationException
        )
        repository.biometricAuthenticated(repository.biometricChallenge())
        assertNull(repository.pendingPackage.value)
        assertFalse(repository.requestLock("org.example.app"))
        repository.foregroundChanged("org.example.home")
        assertTrue(repository.requestLock("org.example.app"))
    }

    @Test fun legacyVerifierMigratesOnlyAfterCorrectCredentialAndSuccessfulWrite() = runBlocking {
        val salt = LockCredential.salt()
        val legacy = org.json.JSONObject().put("version", 1).put("method", "PIN")
            .put("salt", java.util.Base64.getEncoder().encodeToString(salt))
            .put(
                "verifier",
                java.util.Base64.getEncoder().encodeToString(
                    LockCredential.derive("123456".toCharArray(), salt)
                )
            )
            .put("packages", org.json.JSONArray().put("org.example.app"))
            .put("biometrics", true).put("attempts", 0).put("retry", 0)
        val storage = Storage().apply { raw = legacy.toString() }
        val repository = repository(storage, { 10L }, { 100_000L })
        repository.load()
        assertEquals(LockAuthentication.REJECTED, repository.authenticate("654321".toCharArray()))
        assertEquals(1, org.json.JSONObject(storage.raw!!).getInt("version"))
        storage.fail = true
        assertTrue(runCatching { repository.authenticate("123456".toCharArray()) }.isFailure)
        assertEquals(1, org.json.JSONObject(storage.raw!!).getInt("version"))
        assertTrue(runCatching { repository.select("org.example.other", true) }.isFailure)
        storage.fail = false
        assertEquals(LockAuthentication.ACCEPTED, repository.authenticate("123456".toCharArray()))
        assertEquals(2, org.json.JSONObject(storage.raw!!).getInt("version"))
        assertTrue(repository.configuration.value.biometrics)
        assertEquals(setOf("org.example.app"), repository.configuration.value.selectedPackages)
        val reopened = repository(storage, { 10L }, { 100_001L })
        reopened.load()
        assertEquals(LockAuthentication.ACCEPTED, reopened.authenticate("123456".toCharArray()))
    }

    @Test fun recoveryRequiresManagementAndReplacementInvalidatesPreviousCode() = runBlocking {
        val storage = Storage()
        val repository = repository(storage, { 10L }, { 100_000L })
        repository.load()
        repository.setup(LockMethod.PATTERN, "1258".toCharArray())
        val old = repository.createRecoveryCode()
        val next = repository.createRecoveryCode()
        assertEquals(32, next.size)
        assertFalse(old.contentEquals(next))
        assertFalse(storage.raw!!.contains(next.concatToString()))
        assertTrue(repository.configuration.value.recoveryReady)
        repository.clearSession()
        assertTrue(runCatching { repository.createRecoveryCode() }.isFailure)
        assertEquals(LockAuthentication.REJECTED, repository.resetWithRecoveryCode(old))
        assertTrue(old.all { it == '\u0000' })
        assertTrue(repository.configuration.value.configured)
        val reopened = repository(storage, { 10L }, { 100_001L })
        reopened.load()
        assertEquals(LockAuthentication.ACCEPTED, reopened.resetWithRecoveryCode(next))
        assertTrue(next.all { it == '\u0000' })
        assertNull(storage.raw)
        assertFalse(reopened.configuration.value.configured)
    }

    @Test fun staleBiometricResetNeverClearsAndRecoveryFailuresThrottle() = runBlocking {
        val storage = Storage()
        val repository = repository(storage, { 10L }, { 100_000L })
        repository.load()
        repository.setup(LockMethod.PIN, "123456".toCharArray())
        repository.createRecoveryCode().fill('\u0000')
        val stale = repository.biometricChallenge()
        repository.clearSession()
        assertTrue(
            runCatching { repository.resetAfterBiometric(stale) }.exceptionOrNull()
                is kotlin.coroutines.cancellation.CancellationException
        )
        repeat(5) {
            assertEquals(
                LockAuthentication.REJECTED,
                repository.resetWithRecoveryCode("0".repeat(32).toCharArray())
            )
        }
        val reopened = repository(storage, { 10L }, { 100_001L })
        reopened.load()
        assertEquals(
            LockAuthentication.THROTTLED,
            reopened.resetWithRecoveryCode("0".repeat(32).toCharArray())
        )
        assertTrue(reopened.configuration.value.configured)
    }
}
