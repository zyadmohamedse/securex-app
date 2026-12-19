package com.securex.feature.securityscore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXLeadAction
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthScanScope
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.assessmentFor
import com.securex.core.ui.health.failureMessageRes

@Composable
internal fun DeviceReading(
    state: HealthUiState,
    onDetails: (() -> Unit)?,
    onIssue: ((String) -> Unit)?,
    onRefresh: () -> Unit,
    onRetry: () -> Unit
) {
    val snapshot = state.snapshot
    if (snapshot == null && state.failed) {
        SecureXDevicePanel(
            stringResource(state.failureMessageRes),
            artwork = Art.drawable.sx_art_error
        ) {
            SecureXLeadAction(
                stringResource(HealthR.string.health_retry),
                onRetry,
                Modifier.fillMaxWidth(),
                Art.drawable.sx_solar_refresh
            )
        }
        return
    }
    val section = state.assessmentFor(SecurityDomain.DEVICE_PROTECTION)
    val currentReview = section?.reviews?.firstOrNull { it.reconfirmed }
    val issue = section?.lead?.issue ?: section?.takeIf {
        it.previous.isEmpty() && it.decisionGaps.isEmpty()
    }?.let { currentReview?.issue }
    val lock = issue?.checkId == HealthCheckId.SECURE_LOCK
    val title = when {
        snapshot == null -> HealthR.string.health_visual_not_checked
        lock -> R.string.device_lock_at_check
        issue?.checkId == HealthCheckId.USB_DEBUGGING -> R.string.device_usb_at_check
        issue != null -> R.string.device_assessment_review
        section == null -> R.string.device_assessment_partial
        section.previous.isNotEmpty() -> HealthR.string.health_previous
        section.decisionGaps.isNotEmpty() -> R.string.device_assessment_partial
        section.visible.isNotEmpty() -> HealthR.string.health_optional
        else -> R.string.device_assessment_clear
    }
    val description = when {
        snapshot == null -> R.string.device_assessment_scope
        lock -> R.string.device_lock_observation
        issue?.checkId == HealthCheckId.USB_DEBUGGING -> R.string.device_usb_observation
        title == R.string.device_assessment_clear -> R.string.device_assessment_clear_scope
        else -> null
    }
    SecureXDevicePanel(
        stringResource(title),
        description?.let { stringResource(it) },
        artwork = Art.drawable.sx_art_phone,
        badge = snapshot?.let {
            stringResource(
                HealthR.string.health_checked_at,
                "\u2066${secureXDateTime(it.checkedAtMillis, short = true)}\u2069"
            )
        }
    ) {
        if (snapshot != null && onDetails != null) {
            if (issue != null && onIssue != null) {
                SecureXLeadAction(
                    stringResource(
                        if (lock) {
                            R.string.device_review_lock
                        } else {
                            R.string.device_review_issue
                        }
                    ),
                    { onIssue(issue.id) },
                    Modifier.fillMaxWidth(),
                    if (lock) Art.drawable.sx_solar_lock else Art.drawable.sx_solar_tuning
                )
            } else {
                SecureXLeadAction(
                    stringResource(R.string.device_assessment_details),
                    onDetails,
                    Modifier.fillMaxWidth(),
                    Art.drawable.sx_solar_checklist
                )
            }
        } else if (!state.failed && snapshot == null) {
            SecureXLeadAction(
                stringResource(R.string.device_start_scan),
                onRefresh,
                Modifier.fillMaxWidth(),
                Art.drawable.sx_solar_device_selected
            )
        }
    }
    if (state.failed) {
        SecureXNote(Art.drawable.sx_solar_warning, stringResource(state.failureMessageRes))
        SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
    } else if (snapshot != null) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TextButton(onClick = onRefresh, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(painterResource(Art.drawable.sx_solar_refresh), null, Modifier.size(18.dp))
                Text(stringResource(R.string.device_recheck), Modifier.padding(horizontal = 6.dp))
            }
            if (issue != null && onDetails != null && onIssue != null) {
                TextButton(onClick = onDetails, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.device_assessment_details))
                }
            }
        }
        HealthScanScope()
    }
}
