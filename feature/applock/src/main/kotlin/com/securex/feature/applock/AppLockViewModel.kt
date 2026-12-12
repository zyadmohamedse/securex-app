package com.securex.feature.applock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.applock.AppLockConfiguration
import com.securex.core.domain.applock.AppLockRepository
import com.securex.core.domain.applock.LockAuthentication
import com.securex.core.domain.applock.LockAuthorizationRequired
import com.securex.core.domain.applock.LockMethod
import com.securex.core.domain.applock.LockSecrets
import com.securex.core.domain.health.AppInspector
import com.securex.core.model.InspectedApp
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LockStage {
    DISCLOSURE,
    CREATE,
    CONFIRM,
    AUTHENTICATE,
    MANAGE,
    RESET,
    RECOVERY_CODE,
    DISABLE,
    UNLOCKED
}
enum class LockMessage {
    NONE,
    MISMATCH,
    TOO_SHORT,
    WRONG,
    WAIT,
    STORAGE_ERROR,
    AUTH_REQUIRED,
    SERVICE_SETTINGS_FAILED,
    RESET_DONE,
    RECOVERY_WRONG,
    EMPTY,
    BIOMETRIC_REJECTED
}

data class AppLockUiState(
    val configuration: AppLockConfiguration = AppLockConfiguration(),
    val stage: LockStage = LockStage.DISCLOSURE,
    val method: LockMethod = LockMethod.PIN,
    val busy: Boolean = false,
    val apps: List<InspectedApp> = emptyList(),
    val appsIncomplete: Boolean = false,
    val appsFailed: Boolean = false,
    val search: String = "",
    val visibleApps: Int = 20,
    val digits: Int = 0,
    val nodes: List<Int> = emptyList(),
    val message: LockMessage = LockMessage.NONE,
    val leave: Boolean = false,
    val recoveryCode: String = "",
    val recoveryInput: String = "",
    val rejectionEvent: Long = 0L,
    val retrySeconds: Int = 0
) {
    val credentialCoolingDown: Boolean get() = stage == LockStage.AUTHENTICATE && retrySeconds > 0
    val credentialInputEnabled: Boolean get() = !busy && !credentialCoolingDown
}

@HiltViewModel
class AppLockViewModel internal constructor(
    private val repository: AppLockRepository,
    private val inspector: AppInspector,
    private val nowMillis: () -> Long
) : ViewModel() {
    @Inject constructor(repository: AppLockRepository, inspector: AppInspector) :
        this(repository, inspector, System::currentTimeMillis)

    private val mutable = MutableStateFlow(AppLockUiState())
    val state = mutable.asStateFlow()
    private var entry = CharArray(0)
    private var first = CharArray(0)
    private var enforcement = false
    private var initialized = false
    private var changingMethod = false
    private var operation: Job? = null

    init {
        viewModelScope.launch {
            repository.configuration.collectLatest { config ->
                mutable.update { old ->
                    val needsAuthentication = !initialized ||
                        old.stage == LockStage.DISCLOSURE ||
                        (old.stage == LockStage.CREATE && !changingMethod)
                    old.copy(
                        configuration = config,
                        method = if (config.configured &&
                            !changingMethod
                        ) {
                            config.method
                        } else {
                            old.method
                        },
                        stage = if (needsAuthentication &&
                            !config.loading &&
                            config.configured
                        ) {
                            LockStage.AUTHENTICATE
                        } else {
                            old.stage
                        }
                    )
                }
                if (!config.loading) initialized = true
                updateCredentialCountdown(config.retryAtMillis)
            }
        }
        retry()
    }

    private suspend fun updateCredentialCountdown(retryAtMillis: Long) {
        while (true) {
            val remainingMillis = (retryAtMillis - nowMillis()).coerceAtLeast(0L)
            val seconds = if (remainingMillis == 0L) {
                0
            } else {
                ((remainingMillis - 1) / 1_000 + 1).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            }
            if (seconds > 0 && mutable.value.stage == LockStage.AUTHENTICATE &&
                entry.isNotEmpty()
            ) {
                clearEntry()
            }
            mutable.update { state ->
                val cooldownEnded = seconds == 0 && state.stage == LockStage.AUTHENTICATE &&
                    state.message == LockMessage.WAIT
                state.copy(
                    retrySeconds = seconds,
                    message = if (cooldownEnded) LockMessage.NONE else state.message
                )
            }
            if (remainingMillis == 0L) return
            delay((remainingMillis - 1) % 1_000 + 1)
        }
    }

    fun configureForEnforcement(value: Boolean) {
        enforcement = value
    }
    fun retry() = work { repository.load() }
    fun acceptDisclosure() {
        if (mutable.value.configuration.loading || mutable.value.configuration.readFailed) return
        mutable.update { it.copy(stage = LockStage.CREATE, message = LockMessage.NONE) }
    }
    fun method(method: LockMethod) {
        if (mutable.value.stage != LockStage.CREATE || mutable.value.busy) return
        clearEntry()
        mutable.update { it.copy(method = method) }
    }
    fun changeMethod(method: LockMethod) {
        val state = mutable.value
        if (enforcement || state.busy || state.stage != LockStage.MANAGE ||
            !state.configuration.configured || state.configuration.method == method
        ) {
            return
        }
        clearEntry()
        changingMethod = true
        mutable.update {
            it.copy(stage = LockStage.CREATE, method = method, message = LockMessage.NONE)
        }
    }
    fun digit(digit: Int) {
        if (digit !in 0..9 || !mutable.value.credentialInputEnabled || entry.size >= 6) return
        val next = entry + ('0' + digit)
        entry.fill('\u0000')
        entry = next
        mutable.update { it.copy(digits = entry.size, message = LockMessage.NONE) }
        if (entry.size == 6 && mutable.value.method == LockMethod.PIN &&
            mutable.value.stage == LockStage.AUTHENTICATE
        ) {
            submit()
        }
    }
    fun erase() {
        if (!mutable.value.credentialInputEnabled) return
        val next = entry.dropLast(1).toCharArray()
        entry.fill('\u0000')
        entry = next
        mutable.update { it.copy(digits = entry.size) }
    }
    fun node(node: Int) {
        if (!mutable.value.credentialInputEnabled) return
        val nodes = LockSecrets.appendNode(mutable.value.nodes, node)
        if (nodes == mutable.value.nodes) return
        entry.fill('\u0000')
        entry = nodes.map { ('0' + it) }.toCharArray()
        mutable.update { it.copy(nodes = nodes, digits = nodes.size, message = LockMessage.NONE) }
    }
    fun clearEntry() {
        entry.fill('\u0000')
        entry = CharArray(0)
        mutable.update { it.copy(digits = 0, nodes = emptyList()) }
    }
    fun backgrounded() {
        if (changingMethod) {
            repository.clearSession()
            authenticateAgain()
        }
        if (mutable.value.stage in setOf(LockStage.RESET, LockStage.RECOVERY_CODE)) {
            operation?.cancel()
            repository.clearSession()
            mutable.update {
                it.copy(stage = LockStage.AUTHENTICATE, recoveryCode = "", recoveryInput = "")
            }
        }
        if (mutable.value.stage in
            setOf(LockStage.AUTHENTICATE, LockStage.CREATE, LockStage.CONFIRM)
        ) {
            operation?.cancel()
            repository.clearSession()
        }
        clearEntry()
        first.fill('\u0000')
        first = CharArray(0)
        if (mutable.value.stage ==
            LockStage.CONFIRM
        ) {
            mutable.update { it.copy(stage = LockStage.CREATE) }
        }
    }
    fun submit() {
        val current = mutable.value
        if (!current.credentialInputEnabled) return
        if (!LockSecrets.valid(current.method, entry)) {
            val message = if (entry.isEmpty()) LockMessage.EMPTY else LockMessage.TOO_SHORT
            clearEntry()
            reject(message)
            return
        }
        when (current.stage) {
            LockStage.CREATE -> {
                first.fill('\u0000')
                first = entry.copyOf()
                clearEntry()
                mutable.update { it.copy(stage = LockStage.CONFIRM) }
            }

            LockStage.CONFIRM -> {
                if (!first.contentEquals(entry)) {
                    clearEntry()
                    reject(LockMessage.MISMATCH)
                } else {
                    val secret = entry.copyOf()
                    clearEntry()
                    work {
                        try {
                            if (changingMethod) {
                                repository.changeMethod(current.method, secret)
                            } else {
                                repository.setup(current.method, secret)
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            mutable.update { it.copy(stage = LockStage.CREATE) }
                            throw failure
                        } finally {
                            secret.fill('\u0000')
                            first.fill('\u0000')
                        }
                        changingMethod = false
                        mutable.update { it.copy(stage = LockStage.MANAGE) }
                        loadApps()
                    }
                }
            }

            LockStage.AUTHENTICATE -> {
                val secret = entry.copyOf()
                clearEntry()
                work {
                    when (repository.authenticate(secret)) {
                        LockAuthentication.ACCEPTED -> authenticated()
                        LockAuthentication.REJECTED -> reject(LockMessage.WRONG)
                        LockAuthentication.THROTTLED -> reject(LockMessage.WAIT)
                    }
                }
            }

            else -> clearEntry()
        }
    }
    private suspend fun authenticated() {
        mutable.update {
            it.copy(stage = if (enforcement) LockStage.UNLOCKED else LockStage.MANAGE)
        }
        if (!enforcement) loadApps()
    }
    fun biometricSucceeded(challenge: com.securex.core.domain.applock.LockChallenge) = work {
        if (mutable.value.stage != LockStage.AUTHENTICATE) return@work
        repository.biometricAuthenticated(challenge)
        clearEntry()
        authenticated()
    }
    private fun reject(message: LockMessage) {
        mutable.update { it.copy(message = message, rejectionEvent = it.rejectionEvent + 1L) }
    }
    fun biometricRejected() {
        if (!mutable.value.busy && mutable.value.stage in
            setOf(LockStage.AUTHENTICATE, LockStage.RESET)
        ) {
            reject(LockMessage.BIOMETRIC_REJECTED)
        }
    }
    fun platformAuthFailed() {
        mutable.update { it.copy(message = LockMessage.AUTH_REQUIRED) }
    }

    fun serviceSettingsResult(opened: Boolean) {
        mutable.update { current ->
            current.copy(
                message = if (opened) LockMessage.NONE else LockMessage.SERVICE_SETTINGS_FAILED
            )
        }
    }
    fun resetScreen() {
        if (mutable.value.busy) return
        repository.clearSession()
        clearEntry()
        first.fill('\u0000')
        mutable.update { it.copy(stage = LockStage.RESET, message = LockMessage.NONE) }
    }
    fun resetSucceeded(challenge: com.securex.core.domain.applock.LockChallenge) {
        if (mutable.value.stage != LockStage.RESET) return
        work {
            repository.resetAfterBiometric(challenge)
            resetCompleted()
        }
    }
    fun createRecoveryCode() = work {
        val code = repository.createRecoveryCode()
        try {
            mutable.update {
                it.copy(stage = LockStage.RECOVERY_CODE, recoveryCode = code.concatToString())
            }
        } finally {
            code.fill('\u0000')
        }
    }
    fun recoverySaved() {
        mutable.update { it.copy(stage = LockStage.MANAGE, recoveryCode = "") }
    }
    fun recoveryInput(value: String) {
        if (mutable.value.busy) return
        mutable.update { it.copy(recoveryInput = value.take(48), message = LockMessage.NONE) }
    }
    fun resetWithRecovery() {
        if (mutable.value.stage != LockStage.RESET || mutable.value.busy) return
        val code = mutable.value.recoveryInput.toCharArray()
        mutable.update { it.copy(recoveryInput = "") }
        work {
            try {
                when (repository.resetWithRecoveryCode(code)) {
                    LockAuthentication.ACCEPTED -> resetCompleted()
                    LockAuthentication.REJECTED -> reject(LockMessage.RECOVERY_WRONG)
                    LockAuthentication.THROTTLED -> reject(LockMessage.WAIT)
                }
            } finally {
                code.fill('\u0000')
            }
        }
    }
    private fun resetCompleted() {
        mutable.update {
            it.copy(
                stage = LockStage.DISCLOSURE,
                message = LockMessage.RESET_DONE,
                recoveryInput = "",
                recoveryCode = "",
                apps = emptyList(),
                search = ""
            )
        }
    }
    fun cancelReset() {
        if (mutable.value.busy) return
        repository.clearSession()
        mutable.update {
            it.copy(
                recoveryInput = "",
                recoveryCode = "",
                stage = if (it.configuration.configured) {
                    LockStage.AUTHENTICATE
                } else {
                    LockStage.DISCLOSURE
                }
            )
        }
    }
    fun select(name: String, selected: Boolean) = work { repository.select(name, selected) }
    fun biometrics(enabled: Boolean) = work { repository.setBiometrics(enabled) }
    fun disableScreen() {
        mutable.update { it.copy(stage = LockStage.DISABLE) }
    }
    fun disable() = work {
        repository.disable()
        mutable.update { it.copy(stage = LockStage.DISCLOSURE) }
    }
    fun authenticateAgain() {
        changingMethod = false
        operation?.cancel()
        clearEntry()
        first.fill('\u0000')
        mutable.update {
            it.copy(
                stage = if (it.configuration.configured) {
                    LockStage.AUTHENTICATE
                } else {
                    LockStage.DISCLOSURE
                },
                method = it.configuration.method,
                message = LockMessage.NONE
            )
        }
    }
    fun refreshApps() = work { loadApps() }
    fun search(query: String) {
        mutable.update { it.copy(search = query.take(80), visibleApps = 20) }
    }
    fun moreApps() {
        mutable.update { it.copy(visibleApps = (it.visibleApps + 20).coerceAtMost(200)) }
    }
    private suspend fun loadApps() {
        try {
            val result = inspector.inspect()
            mutable.update {
                it.copy(apps = result.apps, appsIncomplete = result.incomplete, appsFailed = false)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            mutable.update { it.copy(appsFailed = true) }
        }
    }
    private fun work(action: suspend () -> Unit) {
        if (mutable.value.busy) return
        mutable.update { it.copy(busy = true, message = LockMessage.NONE) }
        operation = viewModelScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: LockAuthorizationRequired) {
                changingMethod = false
                clearEntry()
                mutable.update {
                    it.copy(
                        stage = LockStage.AUTHENTICATE,
                        method = it.configuration.method,
                        message = LockMessage.AUTH_REQUIRED,
                        recoveryCode = "",
                        recoveryInput = ""
                    )
                }
            } catch (_: Exception) {
                mutable.update { it.copy(message = LockMessage.STORAGE_ERROR) }
            } finally {
                mutable.update { it.copy(busy = false) }
            }
        }
    }
    override fun onCleared() {
        entry.fill('\u0000')
        first.fill('\u0000')
    }
}
