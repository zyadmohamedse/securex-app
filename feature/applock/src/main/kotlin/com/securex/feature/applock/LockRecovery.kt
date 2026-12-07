package com.securex.feature.applock

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.galleryHighlight

@Composable
internal fun LockRecovery(
    state: AppLockUiState,
    biometricAvailable: Boolean,
    onAction: (LockAction) -> Unit,
    onRecoveryInput: (String) -> Unit
) {
    val colors = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(54.dp).background(colors.galleryHighlight, SecureXShapes.control),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(SecureXIcons.Fingerprint),
                null,
                Modifier.size(29.dp),
                tint = colors.ink
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                stringResource(R.string.lock_gallery_restore),
                style = MaterialTheme.typography.titleLarge
            )
            if (biometricAvailable && state.configuration.recoveryReady) {
                Text(
                    stringResource(R.string.lock_gallery_restore_scope),
                    color = colors.muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
    SecureXNote(
        SecureXIcons.Alert,
        stringResource(R.string.lock_reset_short),
        tone = com.securex.core.designsystem.component.Tone.CAUTION
    )
    if (biometricAvailable) {
        SecureXPrimaryButton(
            stringResource(R.string.lock_reset_biometric),
            { onAction(LockAction.RESET_BIOMETRIC) },
            enabled = !state.busy,
            icon = SecureXIcons.Fingerprint
        )
    }
    if (state.configuration.recoveryReady && !state.configuration.readFailed) {
        SecureXCard {
            Text(
                stringResource(R.string.lock_use_recovery),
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
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.lock_recovery_missing))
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
        Box(
            Modifier.fillMaxWidth().padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.size(156.dp, 145.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(130.dp).background(colors.galleryHighlight, CircleShape))
                Box(
                    Modifier.size(120.dp, 96.dp).background(colors.paper, SecureXShapes.control)
                        .border(2.dp, colors.ink, SecureXShapes.control),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.HorizontalDivider(
                        Modifier.align(
                            Alignment.TopCenter
                        ).padding(top = 19.dp, start = 2.dp, end = 2.dp),
                        color = colors.line
                    )
                    Icon(
                        painterResource(R.drawable.lock_ic_key),
                        null,
                        Modifier.size(38.dp),
                        tint = colors.ink
                    )
                }
                Box(
                    Modifier.align(
                        Alignment.BottomEnd
                    ).padding(end = 4.dp, bottom = 8.dp).size(50.dp)
                        .background(colors.gold, SecureXShapes.control)
                        .border(2.dp, colors.ink, SecureXShapes.control),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(R.drawable.lock_ic_key),
                        null,
                        Modifier.size(26.dp),
                        tint = colors.onGold
                    )
                }
            }
        }
        SecureXSectionTitle(stringResource(R.string.lock_gallery_keep_code))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                Modifier.fillMaxWidth().background(
                    colors.galleryHighlight,
                    SecureXShapes.card
                ).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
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
        SecureXNote(
            R.drawable.lock_ic_key,
            stringResource(R.string.lock_gallery_code_warning),
            tone = com.securex.core.designsystem.component.Tone.CAUTION
        )
    }
}
