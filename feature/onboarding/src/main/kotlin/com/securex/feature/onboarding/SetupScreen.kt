package com.securex.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.content.ContentArt
import com.securex.core.ui.content.ContentIllustration

@Composable
internal fun SetupScreen(
    onContinue: () -> Unit,
    onBack: () -> Unit,
    state: OnboardingUiState = OnboardingUiState(),
    cameraGranted: Boolean = false,
    cameraDenied: Boolean = false,
    usageGranted: Boolean = false,
    usageSettingsFailed: Boolean = false,
    onAllowCamera: () -> Unit = {},
    onUsageSettings: () -> Unit = {},
    onFirewallSetup: () -> Unit = {},
    onAppLockSetup: () -> Unit = {}
) {
    val enabled = !state.busy && !state.completed
    BackHandler { if (enabled) onBack() }

    OnboardingFrame(
        enabled = enabled,
        onBack = onBack,
        footer = { ContinueToHome(state, onContinue, enabled) }
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.intro_access_title),
                style = MaterialTheme.typography.headlineLarge,
                color = SecureXTheme.colors.ink,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                stringResource(R.string.intro_access_optional),
                style = MaterialTheme.typography.bodyMedium,
                color = SecureXTheme.colors.muted
            )
        }
        CameraAccess(cameraGranted, cameraDenied, enabled, onAllowCamera)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SecureXSectionTitle(stringResource(R.string.intro_other_access))
            SecureXListGroup(framed = false) {
                SecureXNavRow(
                    icon = if (usageGranted) SecureXIcons.Check else SecureXIcons.Wifi,
                    title = stringResource(R.string.intro_usage),
                    supporting = stringResource(
                        if (usageGranted) {
                            R.string.intro_access_granted
                        } else {
                            R.string.intro_usage_detail
                        }
                    ),
                    tone = if (usageGranted) Tone.POSITIVE else Tone.NEUTRAL,
                    onClick = onUsageSettings.takeUnless { usageGranted },
                    enabled = enabled,
                    compact = true
                )
                SecureXListDivider()
                SecureXNavRow(
                    icon = SecureXIcons.Shield,
                    title = stringResource(R.string.intro_firewall),
                    supporting = stringResource(R.string.intro_firewall_detail),
                    onClick = onFirewallSetup,
                    enabled = enabled,
                    compact = true
                )
                SecureXListDivider()
                SecureXNavRow(
                    icon = SecureXIcons.Lock,
                    title = stringResource(R.string.intro_app_lock),
                    supporting = stringResource(R.string.intro_app_lock_detail),
                    onClick = onAppLockSetup,
                    enabled = enabled,
                    compact = true
                )
            }
            if (usageSettingsFailed) {
                SecureXNote(SecureXIcons.Alert, stringResource(R.string.intro_settings_failed))
            }
        }
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.intro_privacy_detail))
    }
}

@Composable
private fun CameraAccess(
    granted: Boolean,
    denied: Boolean,
    enabled: Boolean,
    onRequest: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.intro_camera),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    stringResource(R.string.intro_camera_detail),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecureXTheme.colors.muted
                )
            }
            ContentIllustration(ContentArt.QR, Modifier.size(86.dp, 70.dp))
        }
        if (granted) {
            SecureXNote(
                SecureXIcons.Check,
                stringResource(R.string.intro_access_granted),
                tone = Tone.POSITIVE
            )
        } else {
            SecureXSecondaryButton(
                stringResource(R.string.intro_allow_camera),
                onRequest,
                enabled,
                SecureXIcons.Camera
            )
            if (denied) {
                SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.intro_camera_denied))
            }
        }
    }
}
