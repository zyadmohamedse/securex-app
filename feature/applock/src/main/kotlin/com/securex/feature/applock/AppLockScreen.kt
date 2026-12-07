package com.securex.feature.applock

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.galleryHighlight
import com.securex.core.designsystem.theme.gallerySubtle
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
    val footer: (@Composable () -> Unit)? = if (ready) {
        when (state.stage) {
            LockStage.DISCLOSURE, LockStage.CREATE, LockStage.CONFIRM, LockStage.AUTHENTICATE,
            LockStage.RECOVERY_CODE, LockStage.MANAGE, LockStage.DISABLE -> {
                { LockGalleryFooter(state, biometricAvailable, onAction) }
            }

            else -> null
        }
    } else {
        null
    }
    SecureXGalleryPage(
        stringResource(title),
        onBack = { onAction(LockAction.LEAVE) },
        footer = footer,
        separateBackRow = true
    ) {
        val colors = SecureXTheme.colors
        val authenticating = state.stage == LockStage.AUTHENTICATE
        if (state.stage == LockStage.CREATE) LockMethodChoices(state.method, !state.busy, onAction)
        if (authenticating && targetLabel != null) {
            Row(
                Modifier.fillMaxWidth().padding(top = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally)
            ) {
                if (targetPackage != null) appIcon(targetPackage)
                Text(targetLabel, color = colors.ink, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (state.stage in setOf(
                LockStage.DISCLOSURE,
                LockStage.CREATE,
                LockStage.CONFIRM,
                LockStage.AUTHENTICATE
            )
        ) {
            Box(
                Modifier.fillMaxWidth().then(
                    if (state.stage == LockStage.DISCLOSURE) {
                        Modifier.padding(top = 10.dp).heightIn(min = 198.dp)
                            .background(colors.galleryHighlight, SecureXShapes.card)
                    } else {
                        Modifier.padding(top = 4.dp)
                    }
                ),
                contentAlignment = Alignment.Center
            ) {
                if (state.stage == LockStage.DISCLOSURE) {
                    Box(Modifier.size(142.dp), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.size(
                                130.dp
                            ).background(colors.gold.copy(alpha = .28f), CircleShape)
                        )
                        Box(
                            Modifier.size(
                                68.dp,
                                120.dp
                            ).background(colors.paper, SecureXShapes.card)
                                .border(2.dp, colors.ink, SecureXShapes.card),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painterResource(SecureXIcons.Lock),
                                null,
                                Modifier.size(32.dp),
                                tint = colors.ink
                            )
                        }
                        Box(
                            Modifier.align(
                                Alignment.BottomCenter
                            ).padding(end = 76.dp, bottom = 8.dp)
                                .size(49.dp).background(colors.gold, SecureXShapes.control)
                                .border(2.dp, colors.ink, SecureXShapes.control),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painterResource(SecureXIcons.Lock),
                                null,
                                Modifier.size(26.dp),
                                tint = colors.onGold
                            )
                        }
                    }
                } else {
                    ConsumerLockHalo(
                        animationsEnabled,
                        authenticating,
                        pattern =
                            state.stage == LockStage.CREATE && state.method == LockMethod.PATTERN
                    )
                }
            }
        }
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
                SecureXSectionTitle(
                    stringResource(R.string.lock_gallery_before_enabling),
                    Modifier.padding(top = 8.dp)
                )
                SecureXListGroup {
                    SecureXNavRow(
                        SecureXIcons.Eye,
                        stringResource(R.string.lock_gallery_access),
                        supporting = stringResource(R.string.lock_gallery_access_scope)
                    )
                    SecureXListDivider()
                    SecureXNavRow(
                        SecureXIcons.Database,
                        stringResource(R.string.lock_gallery_local),
                        supporting = stringResource(R.string.lock_gallery_local_scope)
                    )
                }
                Row(
                    Modifier.fillMaxWidth().background(
                        colors.gallerySubtle,
                        SecureXShapes.card
                    ).padding(13.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        painterResource(SecureXIcons.Info),
                        null,
                        Modifier.size(19.dp),
                        tint = colors.muted
                    )
                    Text(
                        stringResource(R.string.lock_gallery_limits),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }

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
                Column(
                    Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Box(
                        Modifier.size(76.dp).graphicsLayer { rotationZ = -8f }
                            .background(colors.amberSoft, RoundedCornerShape(23.dp)),
                        Alignment.Center
                    ) {
                        Icon(
                            painterResource(SecureXIcons.Lock),
                            null,
                            Modifier.size(32.dp).graphicsLayer {
                                rotationZ = 8f
                            },
                            tint = colors.amberText
                        )
                    }
                    Text(
                        stringResource(R.string.lock_gallery_disable),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        stringResource(R.string.lock_gallery_auth_required),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = colors.muted
                    )
                }
                SecureXListGroup(framed = false) {
                    SecureXNavRow(
                        SecureXIcons.Apps,
                        stringResource(R.string.lock_gallery_disable_apps),
                        compact = true,
                        plainIcon = true
                    )
                    SecureXListDivider()
                    SecureXNavRow(
                        SecureXIcons.Trash,
                        stringResource(R.string.lock_gallery_disable_data),
                        compact = true,
                        plainIcon = true
                    )
                }
            }

            state.stage == LockStage.UNLOCKED -> Text(
                stringResource(R.string.lock_unlocked),
                color = colors.ink
            )
        }
    }
}

@Composable
private fun LockGalleryFooter(
    state: AppLockUiState,
    biometricAvailable: Boolean,
    onAction: (LockAction) -> Unit
) {
    val colors = SecureXTheme.colors
    Column(
        Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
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
                    { onAction(LockAction.RESET_SCREEN) }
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
                    icon = SecureXIcons.Lock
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

            else -> {
                val (title, action) = when (state.stage) {
                    LockStage.DISCLOSURE -> R.string.lock_accept to LockAction.ACCEPT

                    LockStage.RECOVERY_CODE ->
                        R.string.lock_recovery_saved to
                            LockAction.RECOVERY_SAVED

                    else -> R.string.lock_continue to LockAction.SUBMIT
                }
                SecureXPrimaryButton(
                    stringResource(title),
                    { onAction(action) },
                    enabled = !state.busy,
                    containerColor = colors.gold,
                    contentColor = colors.onGold,
                    icon = when (state.stage) {
                        LockStage.DISCLOSURE -> SecureXIcons.Lock
                        LockStage.RECOVERY_CODE, LockStage.CONFIRM -> SecureXIcons.Check
                        else -> SecureXIcons.ChevronForward
                    }
                )
            }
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

    LockMessage.SERVICE_SETTINGS_FAILED -> R.string.lock_guide_launch_failed

    LockMessage.RESET_DONE -> R.string.lock_reset_done

    LockMessage.RECOVERY_WRONG -> R.string.lock_recovery_wrong
}
