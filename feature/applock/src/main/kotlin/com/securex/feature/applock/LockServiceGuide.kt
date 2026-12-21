package com.securex.feature.applock

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXGuideSteps
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone

@Composable
internal fun LockServiceGuide(
    connected: Boolean,
    accessGranted: Boolean,
    launchBlocked: Boolean,
    launchFailed: Boolean,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    SecureXPage(stringResource(R.string.lock_guide_title), onBack) {
        val status = when {
            launchBlocked -> R.string.lock_service_launch_blocked
            !accessGranted -> R.string.lock_guide_waiting
            connected -> R.string.lock_service_on
            else -> R.string.lock_service_reconnecting
        }
        val ready = connected && accessGranted && !launchBlocked
        SecureXNavRow(
            Art.drawable.sx_solar_fingerprint,
            stringResource(status),
            supporting = stringResource(R.string.lock_guide_explanation),
            tone = if (ready) Tone.POSITIVE else Tone.INFO,
            compact = true
        )
        if (ready) {
            SecureXPrimaryButton(stringResource(R.string.lock_choose_apps), onBack)
            return@SecureXPage
        }
        if (launchFailed) {
            SecureXNote(
                Art.drawable.sx_solar_warning,
                stringResource(R.string.lock_guide_launch_failed),
                tone = Tone.CAUTION
            )
        }
        SecureXPrimaryButton(
            stringResource(
                if (accessGranted) {
                    R.string.lock_service_review
                } else {
                    R.string.lock_guide_open
                }
            ),
            onOpenSettings,
            icon = R.drawable.lock_ic_external
        )
        SecureXSectionTitle(stringResource(R.string.lock_guide_android))
        SecureXCard {
            SecureXGuideSteps(
                listOf(
                    R.string.lock_guide_step_1,
                    R.string.lock_guide_step_2,
                    R.string.lock_guide_step_3
                ).map { stringResource(it) }
            )
        }
    }
}
