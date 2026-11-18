package com.securex.feature.applock

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun LockRecovery(
    state: AppLockUiState,
    biometricAvailable: Boolean,
    onAction: (LockAction) -> Unit,
    onRecoveryInput: (String) -> Unit
) {
    val colors = SecureXTheme.colors
    SecureXNote(SecureXIcons.Trash, stringResource(R.string.lock_reset_short))
    if (biometricAvailable) {
        SecureXPrimaryButton(
            stringResource(R.string.lock_reset_biometric),
            { onAction(LockAction.RESET_BIOMETRIC) },
            enabled = !state.busy
        )
    }
    if (state.configuration.recoveryReady && !state.configuration.readFailed) {
        SecureXCard {
            Text(
                stringResource(R.string.lock_use_recovery),
                color = colors.ink,
                style = MaterialTheme.typography.titleMedium
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = state.recoveryInput, onValueChange = onRecoveryInput,
                    label = { Text(stringResource(R.string.lock_recovery_code)) },
                    singleLine = true, enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth(), shape = SecureXShapes.control,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.ink,
                        unfocusedTextColor = colors.ink,
                        focusedBorderColor = colors.blueText,
                        unfocusedBorderColor = colors.line,
                        focusedLabelColor = colors.blueText,
                        unfocusedLabelColor = colors.muted,
                        cursorColor = colors.blueText
                    )
                )
            }
            TextButton(
                onClick = { onAction(LockAction.RESET_RECOVERY) },
                enabled = !state.busy && state.recoveryInput.isNotBlank()
            ) {
                Text(stringResource(R.string.lock_reset_with_code))
            }
        }
    } else {
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.lock_recovery_missing))
    }
    SecureXScopeCaption(SecureXIcons.Shield, stringResource(R.string.lock_no_phone_pin))
    TextButton(onClick = { onAction(LockAction.CANCEL_RESET) }, enabled = !state.busy) {
        Text(stringResource(R.string.lock_cancel))
    }
}

@Composable
internal fun LockRecoveryCode(state: AppLockUiState, onAction: (LockAction) -> Unit) {
    val colors = SecureXTheme.colors
    SecureXCard {
        Text(
            stringResource(R.string.lock_recovery_keep),
            color = colors.muted,
            style = MaterialTheme.typography.bodyMedium
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column {
                state.recoveryCode.chunked(16).forEach { line ->
                    Text(
                        line.chunked(4).joinToString("  "),
                        color = colors.ink,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        }
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.lock_recovery_once))
        SecureXPrimaryButton(
            stringResource(R.string.lock_recovery_saved),
            { onAction(LockAction.RECOVERY_SAVED) },
            enabled = !state.busy
        )
    }
}
