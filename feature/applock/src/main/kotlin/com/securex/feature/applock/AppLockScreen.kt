package com.securex.feature.applock

import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXWordmark
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.LockMethod

/** Stateless full-screen surface. Platform authentication and persistence live outside it. */
@Composable
fun AppLockScreen(
    state: AppLockUiState,
    serviceEnabled: Boolean,
    biometricAvailable: Boolean,
    targetLabel: String?,
    excludedPackages: Set<String>,
    targetPackage: String? = null,
    animationsEnabled: Boolean = false,
    themeReadFailed: Boolean = false,
    themeLoading: Boolean = false,
    onAction: (LockAction) -> Unit,
    onDigit: (Int) -> Unit,
    onNode: (Int) -> Unit,
    onSelect: (String, Boolean) -> Unit,
    onSearch: (String) -> Unit = {},
    onRecoveryInput: (String) -> Unit = {},
    resetBiometricAvailable: Boolean = biometricAvailable,
    serviceAccessGranted: Boolean = serviceEnabled,
    serviceLaunchBlocked: Boolean = false,
    appIcon: @Composable (String) -> Unit = {}
) {
    val colors = SecureXTheme.colors
    val credentialStage =
        state.stage in setOf(LockStage.CREATE, LockStage.CONFIRM, LockStage.AUTHENTICATE)
    val rejected = state.message in setOf(
        LockMessage.EMPTY,
        LockMessage.TOO_SHORT,
        LockMessage.WRONG,
        LockMessage.MISMATCH,
        LockMessage.WAIT,
        LockMessage.RECOVERY_WRONG,
        LockMessage.BIOMETRIC_REJECTED,
        LockMessage.STORAGE_ERROR
    )
    val rejectionOffset = lockRejectionOffset(
        state.rejectionEvent,
        animationsEnabled,
        inputActive =
            state.digits > 0 || state.nodes.isNotEmpty() || state.recoveryInput.isNotEmpty()
    )
    Column(
        Modifier.fillMaxSize().background(
            colors.canvas
        ).verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalLayoutDirection provides
                androidx.compose.ui.unit.LayoutDirection.Ltr
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SecureXWordmark()
                Box(Modifier.weight(1f))
                TextButton(onClick = {
                    onAction(LockAction.LEAVE)
                }) { Text(stringResource(R.string.lock_close)) }
            }
        }
        val authenticating = state.stage == LockStage.AUTHENTICATE
        if (authenticating && targetLabel != null) {
            Row(
                Modifier.fillMaxWidth().padding(top = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally)
            ) {
                if (targetPackage != null) appIcon(targetPackage)
                Text(targetLabel, color = colors.ink, style = MaterialTheme.typography.titleMedium)
            }
        }
        if (state.stage in setOf(
                LockStage.DISCLOSURE,
                LockStage.CREATE,
                LockStage.CONFIRM,
                LockStage.AUTHENTICATE
            )
        ) {
            ConsumerLockHalo(animationsEnabled, authenticating)
        }
        Text(
            stringResource(
                when (state.stage) {
                    LockStage.AUTHENTICATE -> R.string.lock_fidelity_only_you
                    LockStage.CREATE -> R.string.lock_fidelity_privacy
                    LockStage.CONFIRM -> R.string.lock_fidelity_confirm
                    LockStage.RESET -> R.string.lock_reset
                    LockStage.RECOVERY_CODE -> R.string.lock_save_recovery
                    LockStage.MANAGE -> R.string.lock_fidelity_choices
                    else -> R.string.lock_title
                }
            ),
            color = colors.ink,
            style = if (authenticating) {
                MaterialTheme.typography.headlineSmall
            } else {
                MaterialTheme.typography.titleLarge
            },
            modifier = Modifier.fillMaxWidth(),
            textAlign = if (state.stage == LockStage.MANAGE || state.stage == LockStage.RESET ||
                state.stage == LockStage.RECOVERY_CODE
            ) {
                androidx.compose.ui.text.style.TextAlign.Start
            } else {
                androidx.compose.ui.text.style.TextAlign.Center
            }
        )
        if (themeLoading || (state.busy && state.stage != LockStage.MANAGE && !credentialStage) ||
            state.configuration.loading
        ) {
            CircularProgressIndicator(color = colors.goldText)
        }
        val errorResource = messageResource(state.message, state.method)
        if (themeReadFailed) {
            SecureXNote(SecureXIcons.Info, stringResource(R.string.lock_theme_error))
            TextButton(onClick = { onAction(LockAction.RETRY_THEME) }) {
                Text(stringResource(R.string.lock_retry))
            }
        }
        if (errorResource != null && !credentialStage) {
            val message = stringResource(errorResource)
            Box(
                Modifier.fillMaxWidth().graphicsLayer {
                    translationX = rejectionOffset
                }.semantics(mergeDescendants = true) {
                    liveRegion = LiveRegionMode.Polite
                    if (rejected) error(message)
                }
            ) {
                SecureXNote(
                    if (rejected) SecureXIcons.Alert else SecureXIcons.Info,
                    message,
                    tone = if (rejected) Tone.REVIEW else Tone.INFO
                )
            }
        }
        when {
            state.configuration.readFailed && state.stage != LockStage.RESET -> {
                SecureXNote(SecureXIcons.Alert, stringResource(R.string.lock_unreadable))
                SecureXPrimaryButton(stringResource(R.string.lock_retry), {
                    onAction(LockAction.RETRY)
                }, enabled = !state.busy)
                TextButton(onClick = {
                    onAction(LockAction.RESET_SCREEN)
                }) { Text(stringResource(R.string.lock_reset)) }
            }

            state.configuration.loading -> Unit

            state.stage == LockStage.DISCLOSURE -> {
                Text(stringResource(R.string.lock_disclosure), color = colors.ink)
                SecureXNote(SecureXIcons.Info, stringResource(R.string.lock_limits))
                SecureXPrimaryButton(stringResource(R.string.lock_accept), {
                    onAction(LockAction.ACCEPT)
                }, enabled = !state.busy)
            }

            state.stage in setOf(LockStage.CREATE, LockStage.CONFIRM, LockStage.AUTHENTICATE) -> {
                LockInputStatus(state, errorResource, rejected, rejectionOffset)
                if (state.stage ==
                    LockStage.CREATE
                ) {
                    LockMethodChoices(state.method, !state.busy, onAction)
                }
                val secretInput = @Composable {
                    Box(Modifier.graphicsLayer { translationX = rejectionOffset }) {
                        LockSecretInput(state, onDigit, {
                            onAction(LockAction.ERASE)
                        }, onNode, { onAction(LockAction.CLEAR) }, { onAction(LockAction.SUBMIT) })
                    }
                }
                if (state.stage == LockStage.CREATE) {
                    com.securex.core.designsystem.component.SecureXCard {
                        Text(
                            stringResource(
                                if (state.method ==
                                    LockMethod.PIN
                                ) {
                                    R.string.lock_fidelity_six_digits
                                } else {
                                    R.string.lock_fidelity_your_pattern
                                }
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                        Column(
                            Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            secretInput()
                        }
                    }
                } else {
                    secretInput()
                }
                if (state.stage != LockStage.AUTHENTICATE) {
                    SecureXPrimaryButton(stringResource(R.string.lock_continue), {
                        onAction(LockAction.SUBMIT)
                    }, enabled = !state.busy)
                }
                if (state.stage == LockStage.AUTHENTICATE) {
                    if (biometricAvailable && state.configuration.biometrics) {
                        TextButton(
                            onClick = { onAction(LockAction.BIOMETRIC) },
                            enabled = !state.busy
                        ) {
                            Icon(
                                painterResource(SecureXIcons.Fingerprint),
                                null,
                                Modifier.size(26.dp),
                                tint = colors.blueText
                            )
                            Text(
                                stringResource(R.string.lock_biometric),
                                Modifier.padding(horizontal = 10.dp),
                                color = colors.muted
                            )
                        }
                    }
                    TextButton(onClick = {
                        onAction(LockAction.RESET_SCREEN)
                    }) { Text(stringResource(R.string.lock_forgot)) }
                }
            }

            state.stage == LockStage.MANAGE -> LockManagement(
                state,
                serviceEnabled,
                biometricAvailable,
                excludedPackages,
                onAction,
                onSelect,
                onSearch,
                appIcon,
                serviceAccessGranted,
                serviceLaunchBlocked
            )

            state.stage == LockStage.RESET -> LockRecovery(
                state,
                resetBiometricAvailable,
                onAction,
                onRecoveryInput
            )

            state.stage == LockStage.RECOVERY_CODE -> LockRecoveryCode(state, onAction)

            state.stage == LockStage.DISABLE -> {
                Text(stringResource(R.string.lock_disable_body), color = colors.ink)
                SecureXPrimaryButton(stringResource(R.string.lock_disable), {
                    onAction(LockAction.DISABLE)
                }, enabled = !state.busy)
                TextButton(onClick = {
                    onAction(LockAction.AUTH_AGAIN)
                }) { Text(stringResource(R.string.lock_cancel)) }
            }

            state.stage == LockStage.UNLOCKED -> Text(
                stringResource(R.string.lock_unlocked),
                color = colors.ink
            )
        }
    }
}

@Composable
internal fun LockToggle(label: String, value: Boolean, enabled: Boolean, change: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).toggleable(
            value = value,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = { change() }
        ).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(1f), color = SecureXTheme.colors.ink)
        androidx.compose.material3.Switch(
            checked = value,
            onCheckedChange = null,
            enabled = enabled
        )
    }
}

enum class LockAction {
    CHANGE_PIN,
    CHANGE_PATTERN,
    LEAVE,
    RETRY,
    ACCEPT,
    PIN,
    PATTERN,
    ERASE,
    CLEAR,
    SUBMIT,
    BIOMETRIC,
    RESET_SCREEN,
    SERVICE,
    TOGGLE_BIOMETRIC,
    REFRESH_APPS,
    AUTH_AGAIN,
    RESET_BIOMETRIC,
    RESET_RECOVERY,
    CREATE_RECOVERY,
    RECOVERY_SAVED,
    CANCEL_RESET,
    DISABLE_SCREEN,
    DISABLE,
    MORE_APPS,
    RETRY_THEME
}

private fun messageResource(message: LockMessage, method: LockMethod): Int? = when (message) {
    LockMessage.NONE -> null

    LockMessage.EMPTY -> if (method ==
        LockMethod.PATTERN
    ) {
        R.string.lock_pattern_empty
    } else {
        R.string.lock_pin_empty
    }

    LockMessage.BIOMETRIC_REJECTED -> R.string.lock_biometric_rejected

    LockMessage.MISMATCH -> if (method ==
        LockMethod.PATTERN
    ) {
        R.string.lock_pattern_mismatch
    } else {
        R.string.lock_pin_mismatch
    }

    LockMessage.TOO_SHORT -> if (method ==
        LockMethod.PATTERN
    ) {
        R.string.lock_pattern_short
    } else {
        R.string.lock_pin_short
    }

    LockMessage.WRONG -> if (method ==
        LockMethod.PATTERN
    ) {
        R.string.lock_pattern_wrong
    } else {
        R.string.lock_pin_wrong
    }

    LockMessage.WAIT -> R.string.lock_wait

    LockMessage.STORAGE_ERROR -> R.string.lock_storage_error

    LockMessage.AUTH_REQUIRED -> R.string.lock_auth_failed

    LockMessage.RESET_DONE -> R.string.lock_reset_done

    LockMessage.RECOVERY_WRONG -> R.string.lock_recovery_wrong
}
