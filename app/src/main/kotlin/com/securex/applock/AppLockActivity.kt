package com.securex.applock

import android.app.KeyguardManager
import android.content.Intent
import android.graphics.Bitmap
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.AppLockRepository
import com.securex.core.domain.applock.LockMethod
import com.securex.core.domain.preferences.UserPreferencesRepository
import com.securex.core.model.preferences.ThemeMode
import com.securex.feature.applock.AppLockScreen
import com.securex.feature.applock.AppLockViewModel
import com.securex.feature.applock.LockAction
import com.securex.feature.applock.LockStage
import com.securex.feature.applock.R as LockR
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Private, separate task: no external intents, raw credential saved state or screenshots. */
@AndroidEntryPoint
class AppLockActivity : AppCompatActivity() {
    @Inject lateinit var repository: AppLockRepository

    @Inject lateinit var preferences: UserPreferencesRepository
    private val viewModel: AppLockViewModel by viewModels()
    private var enforcing by mutableStateOf(false)
    private var theme by mutableStateOf(ThemeMode.SYSTEM)
    private var themeReadFailed by mutableStateOf(false)
    private var themeLoading by mutableStateOf(true)
    private val exclusions by lazy { appLockExclusions(this) }
    private var signal: CancellationSignal? = null
    private var promptSession = 0L
    private var enforcedPackage: String? = null
    private var automaticBiometricOffered = false
    private var serviceAccessGranted by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        if (Build.VERSION.SDK_INT >= 33) setRecentsScreenshotEnabled(false)
        enforcing = enforcementMode(savedInstanceState, intent)
        setIntent(Intent(this, AppLockActivity::class.java))
        viewModel.configureForEnforcement(enforcing)
        enforcedPackage = if (enforcing) repository.pendingPackage.value else null
        if (enforcing && repository.pendingPackage.value == null) {
            leave()
            return
        }
        lifecycleScope.launch {
            try {
                preferences.preferences.collect {
                    theme = it.themeMode
                    themeReadFailed = false
                    themeLoading = false
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Cosmetic fallback with visible retry; never changes preferences or consent.
                theme = ThemeMode.SYSTEM
                themeReadFailed = true
                themeLoading = false
            }
        }
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val lifecycleState by lifecycle.currentStateFlow.collectAsStateWithLifecycle()
            val ready by AppLockRuntime.ready.collectAsStateWithLifecycle()
            val launchBlocked by AppLockRuntime.launchBlocked.collectAsStateWithLifecycle()
            val pending by repository.pendingPackage.collectAsStateWithLifecycle()
            val targetName by produceState<String?>(null, pending) {
                value = null
                pending?.let { name ->
                    value = withContext(Dispatchers.IO) { appLabel(name) }
                }
            }
            val dark = when (theme) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }
            androidx.compose.runtime.DisposableEffect(dark) {
                val bars = if (dark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
                onDispose {}
            }
            LaunchedEffect(state.stage) {
                if (enforcing && state.stage == LockStage.UNLOCKED) finish()
            }
            LaunchedEffect(
                state.stage,
                state.busy,
                state.configuration,
                themeLoading,
                lifecycleState
            ) {
                if (enforcing && lifecycleState == androidx.lifecycle.Lifecycle.State.RESUMED &&
                    state.stage == LockStage.AUTHENTICATE &&
                    !state.busy && !state.configuration.loading && !themeLoading &&
                    state.configuration.biometrics && !state.configuration.readFailed &&
                    biometricsAvailable() && !automaticBiometricOffered
                ) {
                    automaticBiometricOffered = true
                    biometric()
                }
            }
            BackHandler { leave() }
            SecureXTheme(darkTheme = dark) {
                Box(
                    Modifier.fillMaxSize().background(
                        SecureXTheme.colors.canvas
                    ).safeDrawingPadding()
                ) {
                    AppLockScreen(
                        state = state,
                        serviceEnabled = ready,
                        serviceAccessGranted = serviceAccessGranted,
                        serviceLaunchBlocked = launchBlocked,
                        biometricAvailable = biometricsAvailable(),
                        resetBiometricAvailable =
                            Build.VERSION.SDK_INT >= 30 && biometricsAvailable(),
                        targetLabel = targetName,
                        targetPackage = pending,
                        excludedPackages = exclusions,
                        animationsEnabled = android.animation.ValueAnimator.areAnimatorsEnabled(),
                        themeReadFailed = themeReadFailed,
                        themeLoading = themeLoading,
                        onAction = ::act,
                        onDigit = viewModel::digit,
                        onNode = viewModel::node,
                        onSelect = viewModel::select,
                        onSearch = viewModel::search,
                        onRecoveryInput = viewModel::recoveryInput,
                        appIcon = { AppIcon(it) }
                    )
                }
            }
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        promptSession++
        signal?.cancel()
        signal = null
        automaticBiometricOffered = false
        enforcing = intent.getBooleanExtra(ENFORCE, false)
        setIntent(Intent(this, AppLockActivity::class.java))
        viewModel.configureForEnforcement(enforcing)
        enforcedPackage = if (enforcing) repository.pendingPackage.value else null
        viewModel.authenticateAgain()
    }
    override fun onResume() {
        super.onResume()
        serviceAccessGranted = ownAppLockAccessGranted(this)
        if (enforcing) enforcedPackage?.let(repository::requestLock)
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(ENFORCE, enforcing)
        super.onSaveInstanceState(outState)
    }
    override fun onStop() {
        AppLockRuntime.biometricPromptActive = false
        promptSession++
        signal?.cancel()
        signal = null
        val configurationTarget = configurationLockTarget(
            changingConfigurations = isChangingConfigurations,
            finishing = isFinishing,
            enforcing = enforcing,
            activityTarget = enforcedPackage,
            pendingTarget = repository.pendingPackage.value
        )
        viewModel.backgrounded()
        // Revocation above invalidates old credentials/prompts. Re-requesting creates no grant;
        // it keeps only an eligible transient target for the replacement configuration host.
        configurationTarget?.let(repository::requestLock)
        if (!enforcing &&
            viewModel.state.value.stage in setOf(LockStage.MANAGE, LockStage.DISABLE)
        ) {
            repository.clearSession()
            viewModel.authenticateAgain()
        }
        super.onStop()
    }
    override fun onDestroy() {
        if (!enforcing && !isChangingConfigurations) repository.clearSession()
        super.onDestroy()
    }
    private fun act(action: LockAction) {
        when (action) {
            LockAction.LEAVE -> leave()

            LockAction.RETRY -> viewModel.retry()

            LockAction.ACCEPT -> {
                if (!getSystemService(KeyguardManager::class.java).isDeviceSecure) {
                    viewModel.platformAuthFailed()
                    startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                } else {
                    viewModel.acceptDisclosure()
                }
            }

            LockAction.PIN -> viewModel.method(LockMethod.PIN)

            LockAction.PATTERN -> viewModel.method(LockMethod.PATTERN)

            LockAction.CHANGE_PIN -> viewModel.changeMethod(LockMethod.PIN)

            LockAction.CHANGE_PATTERN -> viewModel.changeMethod(LockMethod.PATTERN)

            LockAction.ERASE -> viewModel.erase()

            LockAction.CLEAR -> viewModel.clearEntry()

            LockAction.SUBMIT -> viewModel.submit()

            LockAction.BIOMETRIC -> biometric()

            LockAction.RESET_SCREEN -> viewModel.resetScreen()

            LockAction.SERVICE -> {
                if (!openAppLockSettings(this)) viewModel.platformAuthFailed()
            }

            LockAction.TOGGLE_BIOMETRIC -> viewModel.biometrics(
                !viewModel.state.value.configuration.biometrics
            )

            LockAction.REFRESH_APPS -> viewModel.refreshApps()

            LockAction.AUTH_AGAIN -> viewModel.authenticateAgain()

            LockAction.RESET_BIOMETRIC -> biometric(reset = true)

            LockAction.CREATE_RECOVERY -> viewModel.createRecoveryCode()

            LockAction.RECOVERY_SAVED -> viewModel.recoverySaved()

            LockAction.RESET_RECOVERY -> viewModel.resetWithRecovery()

            LockAction.CANCEL_RESET -> viewModel.cancelReset()

            LockAction.DISABLE_SCREEN -> viewModel.disableScreen()

            LockAction.DISABLE -> viewModel.disable()

            LockAction.MORE_APPS -> viewModel.moreApps()

            LockAction.RETRY_THEME -> recreate()
        }
    }

    private fun biometric(reset: Boolean = false) {
        val current = viewModel.state.value
        if (signal != null || current.busy ||
            (
                !reset && (
                    current.stage != LockStage.AUTHENTICATE ||
                        !current.configuration.biometrics
                    )
                )
        ) {
            return
        }
        if (!biometricsAvailable() || (
                reset &&
                    (Build.VERSION.SDK_INT < 30 || viewModel.state.value.stage != LockStage.RESET)
                )
        ) {
            viewModel.platformAuthFailed()
            return
        }
        val session = ++promptSession
        val challenge = repository.biometricChallenge()
        val requestedTarget = challenge.packageName
        val cancel = CancellationSignal().also { signal = it }
        AppLockRuntime.biometricPromptActive = true
        val executor = ContextCompat.getMainExecutor(this)
        val builder = BiometricPrompt.Builder(this)
            .setTitle(
                getString(
                    if (reset) LockR.string.lock_reset_biometric else LockR.string.lock_biometric
                )
            )
            .setSubtitle(getString(LockR.string.lock_title))
            .setNegativeButton(getString(LockR.string.lock_cancel), executor) { _, _ ->
                biometricCancelled(session)
            }
        if (Build.VERSION.SDK_INT >= 30) {
            builder.setAllowedAuthenticators(
                android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG
            )
        }
        builder.build().authenticate(
            cancel,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationFailed() {
                    if (session == promptSession && !isFinishing && !isDestroyed &&
                        lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED)
                    ) {
                        viewModel.biometricRejected()
                    }
                }
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    if (!lifecycle.currentState.isAtLeast(
                            androidx.lifecycle.Lifecycle.State.STARTED
                        ) ||
                        isFinishing || isDestroyed
                    ) {
                        return
                    }
                    if (session != promptSession ||
                        requestedTarget != repository.pendingPackage.value
                    ) {
                        return
                    }
                    promptSession++
                    AppLockRuntime.biometricPromptActive = false
                    signal = null
                    if (reset) {
                        viewModel.resetSucceeded(challenge)
                    } else {
                        viewModel.biometricSucceeded(challenge)
                    }
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (session != promptSession) return
                    biometricCancelled(session)
                }
            }
        )
    }

    private fun biometricCancelled(session: Long) {
        if (session != promptSession) return
        promptSession++
        AppLockRuntime.biometricPromptActive = false
        signal = null
        viewModel.platformAuthFailed()
    }

    @Suppress("DEPRECATION")
    private fun biometricsAvailable(): Boolean = when {
        Build.VERSION.SDK_INT >= 30 -> getSystemService(
            android.hardware.biometrics.BiometricManager::class.java
        )
            .canAuthenticate(
                android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG
            ) ==
            android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS

        Build.VERSION.SDK_INT >= 29 -> getSystemService(
            android.hardware.biometrics.BiometricManager::class.java
        )
            .canAuthenticate() == android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS

        Build.VERSION.SDK_INT >= 28 -> packageManager.hasSystemFeature(
            "android.hardware.fingerprint"
        ) &&
            getSystemService(KeyguardManager::class.java).isDeviceSecure

        else -> false
    }
    private fun leave() {
        repository.clearSession()
        if (enforcing) {
            startActivity(
                Intent(
                    Intent.ACTION_MAIN
                ).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
        finish()
    }
    private fun appLabel(name: String): String = try {
        packageManager.getApplicationLabel(
            packageManager.getApplicationInfo(name, 0)
        ).toString().let(::appLockDisplayLabel).ifBlank {
            getString(LockR.string.lock_unnamed_app)
        }
    } catch (_: Exception) {
        getString(LockR.string.lock_unnamed_app)
    }

    @Composable
    private fun AppIcon(name: String) {
        val bitmap by produceState<Bitmap?>(null, name) {
            value = null
            value = withContext(Dispatchers.IO) {
                try {
                    packageManager.getApplicationIcon(name).toBitmap(48, 48)
                } catch (
                    _: Exception
                ) {
                    null
                }
            }
        }
        Box(Modifier.size(32.dp)) {
            bitmap?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize()) }
        }
    }
    companion object {
        internal const val ENFORCE = "securex.internal.app-lock.enforce"
    }
}

/** Only this nonsensitive mode is restored; package identities and secrets are never saved. */
internal fun enforcementMode(saved: Bundle?, intent: Intent): Boolean =
    saved?.getBoolean(AppLockActivity.ENFORCE)
        ?: intent.getBooleanExtra(AppLockActivity.ENFORCE, false)
