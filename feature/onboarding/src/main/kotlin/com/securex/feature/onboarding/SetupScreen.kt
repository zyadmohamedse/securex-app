package com.securex.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.SecureXStepPair
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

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
            SecureXStepPair(stringResource(R.string.intro_step_last), second = true)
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

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SecureXSectionTitle(stringResource(R.string.intro_other_access))
            SecureXListGroup {
                SecureXNavRow(
                    icon = if (cameraGranted) Art.drawable.sx_solar_done else SecureXIcons.Camera,
                    title = stringResource(R.string.intro_camera),
                    supporting = stringResource(
                        when {
                            cameraGranted -> R.string.intro_access_granted
                            cameraDenied -> R.string.intro_camera_denied
                            else -> R.string.intro_allow_camera
                        }
                    ),
                    tone = if (cameraGranted) Tone.POSITIVE else Tone.NEUTRAL,
                    enabled = enabled,
                    onClick = onAllowCamera.takeUnless { cameraGranted },
                    compact = true
                )
                SecureXListDivider()
                SecureXNavRow(
                    icon = if (usageGranted) {
                        Art.drawable.sx_solar_done
                    } else {
                        Art.drawable.sx_solar_network_selected
                    },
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
                    icon = Art.drawable.sx_solar_shield_network,
                    title = stringResource(R.string.intro_firewall),
                    supporting = stringResource(R.string.intro_firewall_detail),
                    onClick = onFirewallSetup,
                    enabled = enabled,
                    compact = true
                )
                SecureXListDivider()
                SecureXNavRow(
                    icon = Art.drawable.sx_solar_lock,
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
    }
}
