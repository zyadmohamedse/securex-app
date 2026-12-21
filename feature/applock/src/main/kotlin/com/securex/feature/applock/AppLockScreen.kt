package com.securex.feature.applock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXGallerySwitch
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScanSweep
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXStepPair
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.domain.applock.LockMethod
import com.securex.core.designsystem.R as Art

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
    val title = when (state.stage) {
        LockStage.CREATE -> if (state.method == LockMethod.PATTERN) {
            R.string.lock_gallery_create_pattern
        } else {
            R.string.lock_gallery_create
        }

        LockStage.CONFIRM -> R.string.lock_gallery_confirm

        LockStage.AUTHENTICATE -> R.string.lock_gallery_unlock

        LockStage.MANAGE -> R.string.lock_gallery_manage

        LockStage.RESET -> R.string.lock_gallery_recover

        LockStage.RECOVERY_CODE -> R.string.lock_recovery_code

        LockStage.DISABLE -> R.string.lock_gallery_disable_title

        else -> R.string.lock_title
    }
    val ready = !state.configuration.loading && !state.configuration.readFailed
    var serviceGuide by rememberSaveable(state.stage) { mutableStateOf(false) }
    if (ready && state.stage == LockStage.MANAGE && serviceGuide) {
        LockServiceGuide(
            connected = serviceEnabled,
            accessGranted = serviceAccessGranted,
            launchBlocked = serviceLaunchBlocked,
            launchFailed = state.message == LockMessage.SERVICE_SETTINGS_FAILED,
            onOpenSettings = { onAction(LockAction.SERVICE) },
            onBack = { serviceGuide = false }
        )
        return
    }
    SecureXPage(
        stringResource(title),
        onBack = { onAction(LockAction.LEAVE) },
        itemSpacing = 12.dp
    ) {
        val colors = SecureXTheme.colors
        val authenticating = state.stage == LockStage.AUTHENTICATE
        if (ready && credentialStage) {
            if (!authenticating) {
                val confirming = state.stage == LockStage.CONFIRM
                SecureXStepPair(
                    stringResource(
                        if (confirming) R.string.lock_step_last else R.string.lock_step_first
                    ),
                    second = confirming
                )
            }
            if (state.stage == LockStage.CREATE) {
                LockMethodChoices(state.method, !state.busy, onAction)
            }
            if (authenticating && targetLabel != null) {
                SecureXNavRow(
                    Art.drawable.sx_solar_lock,
                    targetLabel,
                    supporting = stringResource(R.string.lock_challenge),
                    leading = if (targetPackage != null) {
                        { appIcon(targetPackage) }
                    } else {
                        null
                    }
                )
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                ConsumerLockHalo(
                    animationsEnabled,
                    authenticating,
                    pattern = state.method == LockMethod.PATTERN
                )
            }
        }
        if (themeLoading || (state.busy && state.stage != LockStage.MANAGE && !credentialStage) ||
            state.configuration.loading
        ) {
            SecureXScanSweep(Modifier.size(42.dp).progressSemantics(), colors.goldText)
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

            state.stage == LockStage.DISCLOSURE -> LockConsent(state.busy, onAction)

            state.stage in setOf(LockStage.CREATE, LockStage.CONFIRM, LockStage.AUTHENTICATE) -> {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LockInputStatus(state, errorResource, rejected, rejectionOffset)
                    Box(Modifier.graphicsLayer { translationX = rejectionOffset }) {
                        LockSecretInput(state, onDigit, {
                            onAction(LockAction.ERASE)
                        }, onNode, { onAction(LockAction.CLEAR) }, { onAction(LockAction.SUBMIT) })
                    }
                }
            }

            state.stage == LockStage.MANAGE -> LockManagement(
                state,
                serviceEnabled,
                biometricAvailable,
                excludedPackages,
                { action ->
                    if (action == LockAction.SERVICE) serviceGuide = true else onAction(action)
                },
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

            state.stage == LockStage.RECOVERY_CODE -> LockRecoveryCode(state)

            state.stage == LockStage.DISABLE -> {
                SecureXDevicePanel(
                    stringResource(R.string.lock_gallery_disable),
                    stringResource(R.string.lock_gallery_auth_required),
                    symbol = Art.drawable.sx_solar_unlock,
                    tint = ToolTint.PACKAGE
                )
                SecureXListGroup {
                    SecureXNavRow(
                        Art.drawable.sx_solar_apps,
                        stringResource(R.string.lock_gallery_disable_apps),
                        tone = Tone.CAUTION
                    )
                    SecureXListDivider()
                    SecureXNavRow(
                        Art.drawable.sx_solar_key,
                        stringResource(R.string.lock_gallery_disable_data),
                        tone = Tone.REVIEW
                    )
                }
            }

            state.stage == LockStage.UNLOCKED -> Text(
                stringResource(R.string.lock_unlocked),
                color = colors.ink
            )
        }
        if (ready) LockActions(state, biometricAvailable, onAction)
    }
}

@Composable
private fun LockActions(
    state: AppLockUiState,
    biometricAvailable: Boolean,
    onAction: (LockAction) -> Unit
) {
    val colors = SecureXTheme.colors
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        when (state.stage) {
            LockStage.AUTHENTICATE -> {
                if (biometricAvailable && state.configuration.biometrics) {
                    SecureXSecondaryButton(
                        stringResource(R.string.lock_biometric),
                        {
                            onAction(LockAction.BIOMETRIC)
                        },
                        enabled = !state.busy
                    )
                }
                SecureXSecondaryButton(
                    stringResource(R.string.lock_forgot),
                    { onAction(LockAction.RESET_SCREEN) },
                    enabled = !state.busy
                )
            }

            LockStage.MANAGE -> {
                TextButton(
                    onClick = { onAction(LockAction.DISABLE_SCREEN) },
                    enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.lock_gallery_disable_entry))
                }
            }

            LockStage.DISABLE -> {
                SecureXPrimaryButton(
                    stringResource(R.string.lock_gallery_keep),
                    { onAction(LockAction.AUTH_AGAIN) },
                    enabled = !state.busy,
                    icon = Art.drawable.sx_solar_lock
                )
                SecureXPrimaryButton(
                    stringResource(R.string.lock_gallery_disable_confirm),
                    {
                        onAction(LockAction.DISABLE)
                    },
                    enabled = !state.busy,
                    containerColor = colors.coralSoft,
                    contentColor = colors.coralText,
                    icon = SecureXIcons.Trash
                )
            }

            LockStage.RECOVERY_CODE -> SecureXPrimaryButton(
                stringResource(R.string.lock_recovery_saved),
                { onAction(LockAction.RECOVERY_SAVED) },
                enabled = !state.busy,
                icon = Art.drawable.sx_solar_done
            )

            else -> Unit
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
        SecureXGallerySwitch(checked = value, enabled = enabled)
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

    LockMessage.SERVICE_SETTINGS_FAILED -> R.string.lock_guide_launch_failed

    LockMessage.RESET_DONE -> R.string.lock_reset_done

    LockMessage.RECOVERY_WRONG -> R.string.lock_recovery_wrong
}
