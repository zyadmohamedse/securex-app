package com.securex.core.data.applock

import android.content.Context
import android.os.SystemClock
import com.securex.core.domain.applock.AppLockConfiguration
import com.securex.core.domain.applock.AppLockRepository
import com.securex.core.domain.applock.LockAuthentication
import com.securex.core.domain.applock.LockAuthorizationRequired
import com.securex.core.domain.applock.LockChallenge
import com.securex.core.domain.applock.LockMethod
import com.securex.core.domain.applock.LockSecrets
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

@Singleton
class AndroidAppLockRepository internal constructor(
    private val storage: LockStorage,
    private val elapsed: () -> Long,
    private val wall: () -> Long,
    private val credential: BoundLockCredential
) : AppLockRepository {
    @Inject constructor(@ApplicationContext context: Context) : this(
        EncryptedLockFile(context),
        SystemClock::elapsedRealtime,
        System::currentTimeMillis,
        KeystoreLockCredential()
    )
    private val mutable = MutableStateFlow(AppLockConfiguration())
    override val configuration = mutable.asStateFlow()
    private val pending = MutableStateFlow<String?>(null)
    override val pendingPackage = pending.asStateFlow()
    private val mutex = Mutex()
    private val runtimeLock = Any()
    private var generation = 0L
    private var record: JSONObject? = null

    @Volatile private var authorizedUntil = 0L

    @Volatile private var allowedPackage: String? = null

    override suspend fun load() = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                val raw = storage.read()
                val parsed = raw?.let(::JSONObject)
                if (parsed != null) {
                    require(parsed.getInt("version") in 1..2)
                    require(LockMethod.valueOf(parsed.getString("method")) in LockMethod.entries)
                    require(decode(parsed.getString("salt")).size == 32)
                    require(decode(parsed.getString("verifier")).size == 32)
                    require(parsed.getJSONArray("packages").length() <= 200)
                    if (parsed.has("recovery")) {
                        require(decode(parsed.getString("recovery")).size == 32)
                        require(decode(parsed.getString("recoverySalt")).size == 32)
                    }
                }
                record = parsed
                publish()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                clearSession()
                mutable.value = AppLockConfiguration(loading = false, readFailed = true)
            }
        }
    }

    override suspend fun setup(method: LockMethod, secret: CharArray) =
        withContext(Dispatchers.IO) {
            try {
                mutex.withLock {
                    check(!mutable.value.loading && !mutable.value.readFailed)
                    check(record == null)
                    val request = runtimeStamp()
                    require(LockSecrets.valid(method, secret))
                    val salt = LockCredential.salt()
                    val verifier = credential.derive(secret, salt)
                    val next = JSONObject().put("version", 2).put("method", method.name)
                        .put("salt", encode(salt)).put("verifier", encode(verifier))
                        .put("packages", JSONArray()).put("biometrics", false)
                        .put("attempts", 0).put("retry", 0L)
                    coroutineContext.ensureActive()
                    commit(next)
                    coroutineContext.ensureActive()
                    grant(request)
                }
            } finally {
                secret.fill('\u0000')
            }
        }

    override suspend fun changeMethod(method: LockMethod, secret: CharArray) {
        try {
            withContext(Dispatchers.IO) {
                mutex.withLock {
                    requireAuthorization()
                    val previous = checkNotNull(record)
                    require(LockSecrets.valid(method, secret))
                    val salt = LockCredential.salt()
                    val verifier = credential.derive(secret, salt)
                    val next = JSONObject(previous.toString())
                        .put("version", 2)
                        .put("method", method.name)
                        .put("salt", encode(salt))
                        .put("verifier", encode(verifier))
                        .put("attempts", 0)
                        .put("retry", 0L)
                    coroutineContext.ensureActive()
                    requireAuthorization()
                    commit(next)
                }
            }
        } finally {
            secret.fill('\u0000')
        }
    }

    override suspend fun authenticate(secret: CharArray): LockAuthentication =
        withContext(Dispatchers.IO) {
            try {
                mutex.withLock {
                    check(!mutable.value.readFailed)
                    val old = checkNotNull(record)
                    val request = runtimeStamp()
                    val retryAt = old.optLong("retry")
                    if (retryAt > wall()) return@withLock LockAuthentication.THROTTLED
                    val valid =
                        LockSecrets.valid(LockMethod.valueOf(old.getString("method")), secret) &&
                            LockCredential.matches(
                                if (old.getInt("version") == 1) {
                                    LockCredential.derive(secret, decode(old.getString("salt")))
                                } else {
                                    credential.derive(secret, decode(old.getString("salt")))
                                },
                                decode(old.getString("verifier"))
                            )
                    coroutineContext.ensureActive()
                    val next = JSONObject(old.toString())
                    if (valid) {
                        if (old.getInt("version") == 1) {
                            val salt = LockCredential.salt()
                            next.put("version", 2).put("salt", encode(salt))
                                .put("verifier", encode(credential.derive(secret, salt)))
                        }
                        if (old.getInt("version") == 1 ||
                            old.optInt("attempts") != 0 || old.optLong("retry") != 0L
                        ) {
                            next.put("attempts", 0).put("retry", 0L)
                            commit(next)
                        }
                        coroutineContext.ensureActive()
                        grant(request)
                        LockAuthentication.ACCEPTED
                    } else {
                        // An expired deadline starts a fresh group, including for older records.
                        val attempts = if (retryAt == 0L) old.optInt("attempts") else 0
                        if (attempts >= MAX_CREDENTIAL_ATTEMPTS - 1) {
                            next.put("attempts", 0)
                            next.put("retry", wall() + CREDENTIAL_COOLDOWN_MILLIS)
                            commit(next)
                            LockAuthentication.THROTTLED
                        } else {
                            next.put("attempts", attempts + 1).put("retry", 0L)
                            commit(next)
                            LockAuthentication.REJECTED
                        }
                    }
                }
            } finally {
                secret.fill('\u0000')
            }
        }

    override suspend fun select(packageName: String, selected: Boolean) = mutate { next ->
        require(packageName.length in 3..250 && packageName.matches(PACKAGE))
        val packages = mutable.value.selectedPackages.toMutableSet()
        if (selected) packages.add(packageName) else packages.remove(packageName)
        require(packages.size <= 200)
        next.put("packages", JSONArray(packages.sorted()))
    }

    override suspend fun setBiometrics(enabled: Boolean) = mutate { it.put("biometrics", enabled) }

    override suspend fun disable() = withContext(Dispatchers.IO) {
        mutex.withLock {
            requireAuthorization()
            storage.clear()
            record = null
            clearSession()
            publish()
        }
    }

    override fun biometricChallenge(): LockChallenge = synchronized(runtimeLock) {
        LockChallenge(generation, pending.value)
    }

    override fun biometricAuthenticated(challenge: LockChallenge) {
        synchronized(runtimeLock) {
            check(mutable.value.configured && mutable.value.biometrics && !mutable.value.readFailed)
            if (challenge.packageName != pending.value || challenge.generation != generation) {
                throw CancellationException("Authentication target changed")
            }
            authorizedUntil = elapsed() + AUTH_WINDOW
            allowedPackage = pending.value
            generation++
            pending.value = null
        }
    }

    override suspend fun resetAfterBiometric(challenge: LockChallenge) =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                // Platform callback is private; reject stale, backgrounded or changed targets.
                synchronized(runtimeLock) {
                    checkChallenge(challenge)
                    storage.clear()
                    record = null
                    clearSession()
                    publish()
                }
            }
        }

    override suspend fun createRecoveryCode(): CharArray = withContext(Dispatchers.IO) {
        mutex.withLock {
            requireAuthorization()
            val stamp = runtimeStamp()
            val bytes = ByteArray(16).also(java.security.SecureRandom()::nextBytes)
            val alphabet = "0123456789ABCDEF"
            val code = CharArray(32) { index ->
                val byte = bytes[index / 2].toInt() and 255
                alphabet[if (index % 2 == 0) byte ushr 4 else byte and 15]
            }
            bytes.fill(0)
            try {
                val salt = LockCredential.salt()
                val next = JSONObject(checkNotNull(record).toString())
                    .put("recoverySalt", encode(salt))
                    .put("recovery", encode(credential.derive(code, salt)))
                    .put("recoveryAttempts", 0).put("recoveryRetry", 0L)
                coroutineContext.ensureActive()
                synchronized(runtimeLock) {
                    checkChallenge(LockChallenge(stamp.generation, stamp.target))
                    requireAuthorization()
                    commit(next)
                }
                code.copyOf()
            } finally {
                code.fill('\u0000')
            }
        }
    }

    override suspend fun resetWithRecoveryCode(code: CharArray): LockAuthentication =
        withContext(Dispatchers.IO) {
            try {
                mutex.withLock {
                    check(!mutable.value.readFailed)
                    val old = checkNotNull(record)
                    val stamp = runtimeStamp()
                    if (old.optLong("recoveryRetry") > wall()) {
                        return@withLock LockAuthentication.THROTTLED
                    }
                    val normalized = code.filter { it != '-' && !it.isWhitespace() }
                        .map { it.uppercaseChar() }.toCharArray()
                    val valid = try {
                        normalized.size == 32 && normalized.all { it in "0123456789ABCDEF" } &&
                            old.has("recovery") && LockCredential.matches(
                                credential.derive(
                                    normalized,
                                    decode(old.getString("recoverySalt"))
                                ),
                                decode(old.getString("recovery"))
                            )
                    } finally {
                        normalized.fill('\u0000')
                    }
                    coroutineContext.ensureActive()
                    synchronized(runtimeLock) {
                        checkChallenge(LockChallenge(stamp.generation, stamp.target))
                        if (valid) {
                            storage.clear()
                            record = null
                            clearSession()
                            publish()
                            LockAuthentication.ACCEPTED
                        } else {
                            val count = (old.optInt("recoveryAttempts") + 1).coerceAtMost(100)
                            val next = JSONObject(old.toString()).put("recoveryAttempts", count)
                            if (count >= 5) next.put("recoveryRetry", wall() + 30_000L)
                            commit(next)
                            LockAuthentication.REJECTED
                        }
                    }
                }
            } finally {
                code.fill('\u0000')
            }
        }

    private fun checkChallenge(challenge: LockChallenge) {
        if (challenge.generation != generation || challenge.packageName != pending.value) {
            throw CancellationException("Authentication session changed")
        }
    }

    override fun requestLock(packageName: String): Boolean = synchronized(runtimeLock) {
        val config = mutable.value
        if (!config.configured || config.readFailed || packageName !in config.selectedPackages ||
            packageName == allowedPackage || pending.value == packageName
        ) {
            return@synchronized false
        }
        generation++
        pending.value = packageName
        true
    }

    override fun foregroundChanged(packageName: String) {
        synchronized(runtimeLock) {
            val changed = (allowedPackage != null && packageName != allowedPackage) ||
                (pending.value != null && packageName != pending.value)
            if (changed) generation++
            if (packageName != allowedPackage) allowedPackage = null
            if (packageName != pending.value) pending.value = null
        }
    }

    override fun clearSession() {
        synchronized(runtimeLock) {
            generation++
            authorizedUntil = 0L
            allowedPackage = null
            pending.value = null
        }
    }

    private data class RuntimeStamp(val generation: Long, val target: String?)
    private fun runtimeStamp(): RuntimeStamp = synchronized(runtimeLock) {
        RuntimeStamp(generation, pending.value)
    }
    private fun grant(request: RuntimeStamp) {
        synchronized(runtimeLock) {
            if (request.generation != generation || request.target != pending.value) {
                throw CancellationException("Authentication session changed")
            }
            authorizedUntil = elapsed() + AUTH_WINDOW
            allowedPackage = request.target
            generation++
            pending.value = null
        }
    }

    private suspend fun mutate(change: (JSONObject) -> Unit) = withContext(Dispatchers.IO) {
        mutex.withLock {
            requireAuthorization()
            val next = JSONObject(checkNotNull(record).toString())
            change(next)
            coroutineContext.ensureActive()
            commit(next)
        }
    }
    private fun requireAuthorization() {
        if (mutable.value.readFailed || elapsed() >= authorizedUntil) {
            throw LockAuthorizationRequired()
        }
    }
    private fun commit(next: JSONObject) {
        storage.write(next.toString())
        record = next
        publish()
    }
    private fun publish() {
        val current = record
        val packages = current?.getJSONArray("packages")
        mutable.value = AppLockConfiguration(
            loading = false,
            configured = current != null,
            method = current?.getString("method")?.let(LockMethod::valueOf) ?: LockMethod.PIN,
            selectedPackages = packages?.let { array ->
                (0 until array.length()).map { array.getString(it) }.toSet()
            }.orEmpty(),
            biometrics = current?.optBoolean("biometrics") ?: false,
            retryAtMillis = current?.optLong("retry") ?: 0L,
            recoveryReady = current?.has("recovery") == true
        )
    }
    private fun encode(bytes: ByteArray) = Base64.getEncoder().encodeToString(bytes)
    private fun decode(value: String) = Base64.getDecoder().decode(value)
    private companion object {
        const val AUTH_WINDOW = 120_000L
        const val MAX_CREDENTIAL_ATTEMPTS = 5
        const val CREDENTIAL_COOLDOWN_MILLIS = 30_000L
        val PACKAGE = Regex("[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+")
    }
}
