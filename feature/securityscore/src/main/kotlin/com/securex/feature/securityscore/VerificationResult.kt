package com.securex.feature.securityscore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXGuideSteps
import com.securex.core.designsystem.component.SecureXObservation
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthActions
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthVerification
import com.securex.core.ui.health.titleRes

internal val HealthCheckId.isConnectionHelp: Boolean
    get() = this == HealthCheckId.CAPTIVE_PORTAL || this == HealthCheckId.VALIDATED_CONNECTIVITY

@Composable
internal fun ManualSettingsPath(id: HealthCheckId) {
    val path = when (id) {
        HealthCheckId.STORAGE_ENCRYPTION -> HealthR.string.health_encryption_path

        HealthCheckId.SECURE_LOCK -> HealthR.string.verify_lock_path

        HealthCheckId.USB_DEBUGGING, HealthCheckId.DEVELOPER_OPTIONS ->
            HealthR.string.verify_dev_path

        else -> HealthR.string.verify_net_path
    }
    val step = when (id) {
        HealthCheckId.STORAGE_ENCRYPTION -> HealthR.string.health_encryption_step
        HealthCheckId.SECURE_LOCK -> R.string.result_set_lock
        HealthCheckId.USB_DEBUGGING -> R.string.device_usb_disable
        HealthCheckId.DEVELOPER_OPTIONS -> R.string.result_dev_step
        HealthCheckId.CAPTIVE_PORTAL -> R.string.result_portal_step
        HealthCheckId.WIFI_SECURITY -> R.string.review_wifi_step
        HealthCheckId.VALIDATED_CONNECTIVITY -> R.string.review_reconnect
        else -> R.string.result_network_step
    }
    SecureXGuideSteps(
        listOf(
            stringResource(path),
            stringResource(step),
            stringResource(R.string.device_usb_recheck)
        )
    )
}

@Composable
internal fun VerificationResult(
    proof: HealthVerification,
    actions: HealthActions,
    unanswered: List<HealthCheckId>,
    onNext: (String) -> Unit,
    onBack: () -> Unit,
    onAll: () -> Unit
) {
    val id = proof.id
    val latest = actions.readings.firstOrNull { it.id == id }
    val heading = when {
        id.isConnectionHelp && id in actions.informational -> HealthR.string.verify_observed

        id !in actions.assessed -> HealthR.string.verify_unknown

        id == HealthCheckId.DEVELOPER_OPTIONS || id == HealthCheckId.USB_DEBUGGING ->
            if (latest?.outcome == CheckOutcome.PASS) R.string.review_off else R.string.review_on

        id != HealthCheckId.SECURE_LOCK -> HealthR.string.verify_observed

        latest?.outcome == CheckOutcome.PASS -> HealthR.string.verify_confirmed

        else -> HealthR.string.verify_unchanged
    }
    val tone = when (heading) {
        HealthR.string.verify_confirmed -> Tone.POSITIVE
        HealthR.string.verify_unchanged -> Tone.REVIEW
        HealthR.string.verify_unknown -> Tone.CAUTION
        else -> Tone.INFO
    }
    val art = when {
        id.domain == SecurityDomain.NETWORK -> Art.drawable.sx_art_router
        tone == Tone.POSITIVE -> Art.drawable.sx_art_completed
        tone == Tone.REVIEW -> Art.drawable.sx_art_shield
        tone == Tone.CAUTION -> Art.drawable.sx_art_unknown
        else -> Art.drawable.sx_art_neutral
    }
    ResultNotice(art, stringResource(heading), stringResource(id.titleRes))
    Column(
        Modifier.fillMaxWidth().background(
            SecureXTheme.colors.paper,
            SecureXShapes.card
        ).padding(horizontal = 16.dp)
    ) {
        ComparisonLine(
            title = stringResource(
                if (proof.previous == null) {
                    R.string.result_earlier
                } else {
                    R.string.result_before
                }
            ),
            value = proof.previous?.let { readingLabel(it) },
            time = deviceReviewWhen(proof.observedAt),
            tone = Tone.NEUTRAL,
            previous = true,
            icon = SecureXIcons.History
        )
        ComparisonLine(
            title = stringResource(R.string.result_latest),
            value = readingLabel(latest),
            time = stringResource(
                R.string.result_saved_at,
                deviceReviewWhen(proof.saved.checkedAtMillis)
            ),
            tone = tone,
            previous = false,
            icon = when (tone) {
                Tone.POSITIVE -> Art.drawable.sx_solar_protection
                Tone.REVIEW -> SecureXIcons.Unlock
                Tone.CAUTION -> SecureXIcons.Question
                else -> id.resultIcon
            }
        )
    }
    if (id.domain == SecurityDomain.NETWORK) {
        SecureXScopeCaption(SecureXIcons.Wifi, stringResource(R.string.actions_network_history))
    }
    val gaps = unanswered.map { stringResource(it.titleRes) }
    if (gaps.isNotEmpty()) {
        SecureXScopeCaption(
            SecureXIcons.Info,
            stringResource(HealthR.string.verify_missing, gaps.joinToString(" · "))
        )
    }
    val next = actions.next(id)?.issue
    if (next != null) {
        SecureXPrimaryButton(
            stringResource(
                HealthR.string.verify_next,
                stringResource(requireNotNull(next.checkId).titleRes)
            ),
            { onNext(next.id) },
            containerColor = SecureXTheme.colors.gold,
            contentColor = SecureXTheme.colors.onGold
        )
    } else {
        SecureXPrimaryButton(
            stringResource(HealthR.string.verify_results),
            onBack,
            containerColor = SecureXTheme.colors.gold,
            contentColor = SecureXTheme.colors.onGold
        )
    }
    TextButton(onClick = onAll) { Text(stringResource(HealthR.string.verify_all)) }
}

@Composable
private fun ComparisonLine(
    title: String,
    value: String?,
    time: String,
    tone: Tone,
    previous: Boolean,
    icon: Int
) {
    SecureXObservation(icon, tone, first = previous, last = !previous) {
        ResultCaption(title, tone.colors().accent)
        if (value != null) {
            Text(
                value,
                style = if (previous) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.titleLarge
                },
                color = SecureXTheme.colors.ink
            )
        }
        ResultCaption(time, SecureXTheme.colors.muted)
    }
}
