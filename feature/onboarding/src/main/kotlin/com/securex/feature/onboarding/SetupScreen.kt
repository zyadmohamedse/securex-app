package com.securex.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

/** Only the coded step is saved. Android owns the camera grant. */
@Composable
internal fun SetupScreen(
    onContinue: () -> Unit,
    onBack: () -> Unit,
    state: OnboardingUiState = OnboardingUiState(),
    cameraGranted: Boolean = false,
    onAllowCamera: () -> Unit = {}
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val enabled = !state.busy && !state.completed
    val back: () -> Unit = { if (step > 0) step-- else onBack() }
    BackHandler(enabled = step > 0) { if (enabled) step-- }
    OnboardingFrame(step + 1, onContinue, enabled, footer = {
        if (state.failed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(R.string.consumer_save_failed)
            )
        }
        if (state.busy) SecureXWorkIndicator(stringResource(R.string.consumer_saving))
        SecureXPrimaryButton(
            stringResource(
                if (step <
                    2
                ) {
                    R.string.consumer_next
                } else {
                    R.string.setup_continue
                }
            ),
            { if (step < 2) step++ else onContinue() },
            enabled = enabled
        )
        TextButton(onClick = back, enabled = enabled) {
            Text(stringResource(R.string.consumer_previous), color = SecureXTheme.colors.muted)
        }
    }) {
        when (step) {
            0 -> {
                OnboardingArtwork(R.drawable.consumer_welcome)
                IntroductionTitle(R.string.onboarding_fidelity_jobs)
                SecureXNavRow(
                    SecureXIcons.Link,
                    stringResource(R.string.onboarding_fidelity_link),
                    supporting = stringResource(R.string.onboarding_fidelity_link_hint)
                )
                SecureXNavRow(
                    SecureXIcons.Message,
                    stringResource(R.string.onboarding_fidelity_message),
                    supporting = stringResource(R.string.onboarding_fidelity_message_hint)
                )
                SecureXNavRow(
                    SecureXIcons.Qr,
                    stringResource(R.string.onboarding_fidelity_qr),
                    supporting = stringResource(R.string.onboarding_fidelity_qr_hint)
                )
            }

            1 -> {
                IntroductionTitle(R.string.onboarding_fidelity_access)
                Text(
                    stringResource(R.string.setup_access_optional),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecureXTheme.colors.muted,
                    textAlign = TextAlign.Center
                )
                SecureXNavRow(
                    if (cameraGranted) SecureXIcons.Check else SecureXIcons.Camera,
                    stringResource(if (cameraGranted) R.string.setup_camera_allowed else R.string.setup_allow_camera),
                    supporting = stringResource(R.string.setup_camera_reason),
                    onClick = onAllowCamera.takeUnless { cameraGranted },
                    enabled = enabled
                )
                SecureXNavRow(
                    SecureXIcons.Shield,
                    stringResource(R.string.setup_firewall_access),
                    supporting = stringResource(R.string.setup_firewall_reason)
                )
                SecureXNavRow(
                    SecureXIcons.Lock,
                    stringResource(R.string.setup_applock_access),
                    supporting = stringResource(R.string.setup_applock_reason)
                )
            }

            else -> {
                IntroductionTitle(R.string.onboarding_fidelity_privacy)
                Text(
                    stringResource(R.string.onboarding_fidelity_privacy_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecureXTheme.colors.muted,
                    textAlign = TextAlign.Center
                )
                SecureXNavRow(
                    SecureXIcons.Message,
                    stringResource(R.string.onboarding_fidelity_memory),
                    supporting = stringResource(R.string.onboarding_fidelity_memory_hint)
                )
                SecureXNavRow(
                    SecureXIcons.Database,
                    stringResource(R.string.onboarding_fidelity_summary),
                    supporting = stringResource(R.string.onboarding_fidelity_summary_hint)
                )
                SecureXNavRow(
                    SecureXIcons.Clock,
                    stringResource(R.string.onboarding_fidelity_history),
                    supporting = stringResource(R.string.onboarding_fidelity_history_hint)
                )
                SecureXScopeCaption(SecureXIcons.Camera, stringResource(R.string.consumer_context))
            }
        }
    }
}

@Composable
private fun IntroductionTitle(resource: Int) {
    Text(
        stringResource(resource),
        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp),
        color = SecureXTheme.colors.ink,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics { heading() }
    )
}
