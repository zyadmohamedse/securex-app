package com.securex.core.testing

import com.securex.core.domain.applock.AppLockConfiguration
import com.securex.core.domain.applock.AppLockRepository
import com.securex.core.domain.applock.LockAuthentication
import com.securex.core.domain.applock.LockMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAppLockRepository : AppLockRepository {
    val mutable = MutableStateFlow(AppLockConfiguration(loading = false))
    override val configuration = mutable.asStateFlow()
    private val pending = MutableStateFlow<String?>(null)
    override val pendingPackage = pending.asStateFlow()
    var failure: Exception? = null
    var setupCalls = 0
    var authentication = LockAuthentication.ACCEPTED
    var authenticationDelay = 0L
    override suspend fun load() {
        failure?.let { throw it }
    }
    override suspend fun setup(method: LockMethod, secret: CharArray) {
        try {
            failure?.let { throw it }
            setupCalls++
            mutable.value =
                AppLockConfiguration(loading = false, configured = true, method = method)
        } finally {
            secret.fill('\u0000')
        }
    }
    override suspend fun authenticate(secret: CharArray): LockAuthentication {
        secret.fill('\u0000')
        kotlinx.coroutines.delay(authenticationDelay)
        failure?.let { throw it }
        return authentication
    }
    override suspend fun changeMethod(method: LockMethod, secret: CharArray) {
        try {
            failure?.let { throw it }
            mutable.value = mutable.value.copy(method = method)
        } finally {
            secret.fill('\u0000')
        }
    }
    override suspend fun select(packageName: String, selected: Boolean) {
        failure?.let { throw it }
        mutable.value = mutable.value.copy(
            selectedPackages = if (selected) {
                mutable.value.selectedPackages + packageName
            } else {
                mutable.value.selectedPackages - packageName
            }
        )
    }
    override suspend fun setBiometrics(enabled: Boolean) {
        failure?.let { throw it }
        mutable.value = mutable.value.copy(biometrics = enabled)
    }
    override suspend fun disable() {
        failure?.let { throw it }
        mutable.value = AppLockConfiguration(loading = false)
    }
    override fun biometricChallenge() =
        com.securex.core.domain.applock.LockChallenge(0, pending.value)
    override fun biometricAuthenticated(challenge: com.securex.core.domain.applock.LockChallenge) {
        failure?.let { throw it }
    }
    override suspend fun resetAfterBiometric(
        challenge: com.securex.core.domain.applock.LockChallenge
    ) = disable()
    override suspend fun createRecoveryCode(): CharArray {
        failure?.let { throw it }
        mutable.value = mutable.value.copy(recoveryReady = true)
        return "0123456789ABCDEF0123456789ABCDEF".toCharArray()
    }
    override suspend fun resetWithRecoveryCode(code: CharArray): LockAuthentication {
        code.fill('\u0000')
        failure?.let { throw it }
        if (authentication == LockAuthentication.ACCEPTED) disable()
        return authentication
    }
    override fun requestLock(packageName: String) = false
    override fun foregroundChanged(packageName: String) = Unit
    override fun clearSession() = Unit
}
