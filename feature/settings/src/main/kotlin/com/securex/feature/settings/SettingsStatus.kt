package com.securex.feature.settings

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun SettingsStatus(state: SettingsUiState, onReload: () -> Unit) {
    if (state.loading || state.busy) CircularProgressIndicator(color = SecureXTheme.colors.brand)
    val error = state.error ?: return
    val message = when (error) {
        SettingsError.READ_FAILED -> R.string.settings_read_failed
        SettingsError.WRITE_FAILED -> R.string.settings_write_failed
        SettingsError.LANGUAGE_FAILED -> R.string.settings_language_failed
    }
    SecureXNote(SecureXIcons.Info, stringResource(message), tone = Tone.CAUTION)
    if (error == SettingsError.READ_FAILED) {
        SecureXPrimaryButton(stringResource(R.string.settings_reload), onReload)
    }
}
