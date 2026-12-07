package com.securex.core.domain.applock

import kotlinx.coroutines.flow.StateFlow

enum class LockMethod { PIN, PATTERN }
enum class LockAuthentication { ACCEPTED, REJECTED, THROTTLED }

class LockAuthorizationRequired : IllegalStateException()

/** A transient native-prompt challenge; never persisted or supplied by an external intent. */
data class LockChallenge(val generation: Long, val packageName: String?)

data class AppLockConfiguration(
    val loading: Boolean = true,
    val readFailed: Boolean = false,
    val configured: Boolean = false,
    val method: LockMethod = LockMethod.PIN,
    val selectedPackages: Set<String> = emptySet(),
    val biometrics: Boolean = false,
    val retryAtMillis: Long = 0,
    val recoveryReady: Boolean = false
)

/** Only selected identities are durable; foreground events and authorization stay transient. */
interface AppLockRepository {
    val configuration: StateFlow<AppLockConfiguration>
    val pendingPackage: StateFlow<String?>
    suspend fun load()
    suspend fun setup(method: LockMethod, secret: CharArray)

    /** Authenticated management only. Replaces the verifier while preserving app choices. */
    suspend fun changeMethod(method: LockMethod, secret: CharArray)
    suspend fun authenticate(secret: CharArray): LockAuthentication
    suspend fun select(packageName: String, selected: Boolean)
    suspend fun setBiometrics(enabled: Boolean)
    suspend fun disable()

    /** Trusted app-shell callback after the native biometric prompt actually succeeds. */
    fun biometricChallenge(): LockChallenge
    fun biometricAuthenticated(challenge: LockChallenge)

    /** Trusted strong-biometric callback, bound to a fresh foreground challenge. */
    suspend fun resetAfterBiometric(challenge: LockChallenge)

    /** Authenticated management only. Replaces the previous code; caller wipes the returned array. */
    suspend fun createRecoveryCode(): CharArray
    suspend fun resetWithRecoveryCode(code: CharArray): LockAuthentication
    fun requestLock(packageName: String): Boolean
    fun foregroundChanged(packageName: String)
    fun clearSession()
}

/** Android-style midpoint inclusion; physical node order is LTR in both locales. */
object LockSecrets {
    fun valid(method: LockMethod, secret: CharArray): Boolean = when (method) {
        LockMethod.PIN -> secret.size == 6 && secret.all { it in '0'..'9' }

        LockMethod.PATTERN -> secret.size in 4..9 && secret.all { it in '1'..'9' } &&
            secret.toSet().size == secret.size
    }

    fun appendNode(nodes: List<Int>, node: Int): List<Int> {
        if (node !in 1..9 || node in nodes) return nodes
        val last = nodes.lastOrNull() ?: return listOf(node)
        val x = (last - 1) % 3
        val y = (last - 1) / 3
        val dx = (node - 1) % 3 - x
        val dy = (node - 1) / 3 - y
        val midpoint = if ((dx == 0 || kotlin.math.abs(dx) == 2) &&
            (dy == 0 || kotlin.math.abs(dy) == 2)
        ) {
            (y + dy / 2) * 3 + x + dx / 2 + 1
        } else {
            null
        }
        return nodes + listOfNotNull(midpoint?.takeIf { it !in nodes && it != node }) + node
    }
}
