package com.securex.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
/** Bundled disclosure: no WebView, browser launch, network read or preference mutation. */
@Composable
internal fun PrivacyScreen(onBack: () -> Unit) {
    SettingsScaffold(
        title = stringResource(R.string.privacy_title),
        eyebrow = stringResource(R.string.privacy_date),
        subtitle = stringResource(R.string.privacy_summary),
        onBack = onBack
    ) {
        androidx.compose.material3.Text(
            stringResource(R.string.privacy_date),
            color = com.securex.core.designsystem.theme.SecureXTheme.colors.muted
        )
        SecureXNote(
            icon = SecureXIcons.Lock,
            title = stringResource(R.string.privacy_local_title),
            body = stringResource(R.string.privacy_local_body),
            tone = Tone.POSITIVE
        )
        SecureXNote(
            icon = SecureXIcons.Message,
            title = stringResource(R.string.privacy_content_title),
            body = stringResource(R.string.privacy_content_body),
            tone = Tone.INFO
        )
        SecureXNote(
            icon = SecureXIcons.Clock,
            title = stringResource(R.string.privacy_storage_title),
            body = stringResource(R.string.privacy_storage_body),
            tone = Tone.INFO
        )
        SecureXNote(
            icon = SecureXIcons.Apps,
            title = stringResource(R.string.privacy_observations_title),
            body = stringResource(R.string.privacy_observations_body),
            tone = Tone.NEUTRAL
        )
        SecureXNote(
            icon = SecureXIcons.Camera,
            title = stringResource(R.string.privacy_permissions_title),
            body = stringResource(R.string.privacy_permissions_body),
            tone = Tone.NEUTRAL
        )
        SecureXNote(
            icon = SecureXIcons.Trash,
            title = stringResource(R.string.privacy_controls_title),
            body = stringResource(R.string.privacy_controls_body),
            tone = Tone.CAUTION
        )
        SecureXNote(
            icon = SecureXIcons.Alert,
            title = stringResource(R.string.privacy_limits_title),
            body = stringResource(R.string.privacy_limits_body),
            tone = Tone.CAUTION
        )
    }
}
