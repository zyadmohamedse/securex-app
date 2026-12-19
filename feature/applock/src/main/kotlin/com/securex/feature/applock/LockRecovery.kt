package com.securex.feature.applock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint

@Composable
internal fun LockRecovery(
    state: AppLockUiState,
    biometricAvailable: Boolean,
    onAction: (LockAction) -> Unit,
    onRecoveryInput: (String) -> Unit
) {
    val colors = SecureXTheme.colors
    SecureXDevicePanel(
        stringResource(R.string.lock_reset_methods),
        stringResource(R.string.lock_reset_short),
        symbol = Art.drawable.sx_solar_key,
        tint = ToolTint.PACKAGE
    )
    if (biometricAvailable) {
        SecureXPrimaryButton(
            stringResource(R.string.lock_reset_biometric),
            { onAction(LockAction.RESET_BIOMETRIC) },
            enabled = !state.busy,
            icon = Art.drawable.sx_solar_fingerprint
        )
    }
    if (state.configuration.recoveryReady && !state.configuration.readFailed) {
        SecureXCard {
            Text(
                stringResource(
                    if (biometricAvailable) {
                        R.string.lock_use_recovery
                    } else {
                        R.string.lock_code_only
                    }
                ),
                color = colors.ink,
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
                value = state.recoveryInput, onValueChange = onRecoveryInput,
                label = { Text(stringResource(R.string.lock_recovery_code)) },
                singleLine = true, enabled = !state.busy,
                modifier = Modifier.fillMaxWidth(), shape = SecureXShapes.control,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    textDirection = TextDirection.Ltr,
                    textAlign = if (LocalLayoutDirection.current ==
                        LayoutDirection.Rtl
                    ) {
                        TextAlign.Right
                    } else {
                        TextAlign.Left
                    }
                ),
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
            TextButton(
                onClick = { onAction(LockAction.RESET_RECOVERY) },
                enabled = !state.busy && state.recoveryInput.isNotBlank()
            ) {
                Text(stringResource(R.string.lock_reset_with_code))
            }
        }
    } else {
        SecureXScopeCaption(
            SecureXIcons.Info,
            stringResource(
                if (state.configuration.readFailed) {
                    R.string.lock_unreadable_code
                } else {
                    R.string.lock_recovery_missing
                }
            )
        )
    }
    SecureXScopeCaption(SecureXIcons.Shield, stringResource(R.string.lock_no_phone_pin))
    TextButton(onClick = { onAction(LockAction.CANCEL_RESET) }, enabled = !state.busy) {
        Text(stringResource(R.string.lock_cancel))
    }
}

@Composable
internal fun LockRecoveryCode(state: AppLockUiState) {
    val colors = SecureXTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SecureXDevicePanel(
            stringResource(R.string.lock_gallery_keep_code),
            stringResource(R.string.lock_recovery_once),
            symbol = Art.drawable.sx_solar_key,
            tint = ToolTint.MESSAGE
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                Modifier.fillMaxWidth().background(
                    colors.sky,
                    SecureXShapes.card
                ).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                state.recoveryCode.chunked(16).forEach { line ->
                    Text(
                        line.chunked(4).joinToString("  "),
                        color = colors.blueText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        }
        SecureXNote(
            Art.drawable.sx_solar_key,
            stringResource(R.string.lock_gallery_code_warning),
            tone = com.securex.core.designsystem.component.Tone.CAUTION
        )
    }
}
