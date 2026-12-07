package com.securex.applock

import android.app.KeyguardManager
import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.securex.feature.applock.R as LockR

@Suppress("DEPRECATION")
internal fun Context.hasAppLockBiometrics(): Boolean = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> getSystemService(BiometricManager::class.java)
        .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
        BiometricManager.BIOMETRIC_SUCCESS

    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> getSystemService(BiometricManager::class.java)
        .canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS

    Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ->
        packageManager.hasSystemFeature("android.hardware.fingerprint") &&
            getSystemService(KeyguardManager::class.java).isDeviceSecure

    else -> false
}

/** Delivers Android prompt events to the caller that owns the authorization session. */
@RequiresApi(Build.VERSION_CODES.P)
internal fun Context.showAppLockBiometricPrompt(
    @StringRes title: Int,
    cancellation: CancellationSignal,
    onCancelled: () -> Unit,
    onRejected: () -> Unit,
    onAuthenticated: () -> Unit
) {
    val executor = ContextCompat.getMainExecutor(this)
    val builder = BiometricPrompt.Builder(this)
        .setTitle(getString(title))
        .setSubtitle(getString(LockR.string.lock_title))
        .setNegativeButton(getString(LockR.string.lock_cancel), executor) { _, _ -> onCancelled() }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        builder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
    }
    builder.build().authenticate(
        cancellation,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationFailed() = onRejected()

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) =
                onAuthenticated()

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) =
                onCancelled()
        }
    )
}
