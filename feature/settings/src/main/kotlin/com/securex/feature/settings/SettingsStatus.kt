package com.securex.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun SettingsStatus(state: SettingsUiState, onReload: () -> Unit) {
    if (state.loading || state.busy) {
        SettingsProgress(if (state.loading) R.string.settings_loading else R.string.settings_saving)
    }
    val error = state.error ?: return
    if (error == SettingsError.WRITE_FAILED) {
        SettingsFailure(R.string.gallery_appearance_failed)
        Text(
            stringResource(R.string.gallery_appearance_previous),
            style = MaterialTheme.typography.bodyMedium,
            color = SecureXTheme.colors.ink
        )
        Text(
            stringResource(R.string.gallery_appearance_retry),
            style = MaterialTheme.typography.bodySmall,
            color = SecureXTheme.colors.muted
        )
    } else if (error == SettingsError.LANGUAGE_FAILED) {
        SettingsFailure(R.string.settings_language_failed)
    } else {
        SettingsFailure(R.string.settings_read_failed)
        SecureXPrimaryButton(stringResource(R.string.settings_reload), onReload)
    }
}

@Composable
internal fun SettingsFailure(message: Int) {
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        SettingsNote(
            Art.drawable.sx_solar_warning,
            stringResource(message),
            SecureXTheme.colors.amberSoft,
            SecureXTheme.colors.amberText
        )
    }
}

@Composable
internal fun SettingsProgress(message: Int) {
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Text(
            stringResource(message),
            style = MaterialTheme.typography.bodySmall,
            color = SecureXTheme.colors.muted
        )
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = SecureXTheme.colors.blueText,
            trackColor = SecureXTheme.colors.sky
        )
    }
}
