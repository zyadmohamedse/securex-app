package com.securex.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXIllustratedLead
import com.securex.core.designsystem.component.SecureXLeadAction
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.health.HealthCheckId
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthUiState

internal data class LeadContent(val headline: Int, val art: Int, val explanation: Int? = null)

internal fun HomeAssessment.content(state: HealthUiState): LeadContent = when (status) {
    HomeAssessmentStatus.FIRST_CHECK -> LeadContent(
        R.string.home_start_title,
        Art.drawable.sx_art_neutral,
        R.string.home_scope
    )

    HomeAssessmentStatus.LOADING -> LeadContent(
        UiR.string.health_visual_loading,
        Art.drawable.sx_art_neutral
    )

    HomeAssessmentStatus.CHECKING -> LeadContent(progressLabel, Art.drawable.sx_art_neutral)

    HomeAssessmentStatus.UNAVAILABLE -> LeadContent(
        when {
            state.readFailed && state.writeFailed -> UiR.string.health_read_and_save_failed
            state.writeFailed -> R.string.home_save_error
            else -> R.string.home_read_error
        },
        Art.drawable.sx_art_error,
        R.string.home_save_recovery.takeIf { state.writeFailed && !state.readFailed }
    )

    HomeAssessmentStatus.REVIEW -> when {
        finding?.issue?.checkId == HealthCheckId.SECURE_LOCK -> LeadContent(
            R.string.home_lock_off,
            Art.drawable.sx_art_shield,
            R.string.home_lock_reason
        )

        finding?.issue?.checkId == HealthCheckId.WIFI_SECURITY && wep -> LeadContent(
            R.string.home_wep,
            Art.drawable.sx_art_router,
            R.string.home_wep_reason
        )

        finding?.issue?.checkId == HealthCheckId.WIFI_SECURITY -> LeadContent(
            R.string.home_open_wifi,
            Art.drawable.sx_art_router,
            R.string.home_open_reason
        )

        else -> LeadContent(R.string.home_summary_needs_review, Art.drawable.sx_art_error)
    }

    HomeAssessmentStatus.UNASSESSED -> LeadContent(
        R.string.home_no_decision,
        Art.drawable.sx_art_unknown,
        R.string.home_scope
    )

    HomeAssessmentStatus.INCOMPLETE -> LeadContent(
        when {
            state.assessment?.previous?.isNotEmpty() == true -> UiR.string.health_previous
            wifiTypeTitle != null -> wifiTypeTitle
            gaps.isNotEmpty() -> UiR.string.health_incomplete
            state.assessment?.connectionHelp?.isNotEmpty() == true -> UiR.string.health_help
            else -> UiR.string.health_optional
        },
        if (showWifiStrength) Art.drawable.sx_art_router else Art.drawable.sx_art_unknown,
        R.string.home_scope
    )

    HomeAssessmentStatus.NO_FINDINGS -> LeadContent(
        R.string.home_summary_completed_clear,
        if (state.assessment?.unanswered.isNullOrEmpty()) {
            Art.drawable.sx_art_completed
        } else {
            Art.drawable.sx_art_neutral
        },
        R.string.home_scope
    )
}

@Composable
internal fun HomeLead(
    state: HealthUiState,
    assessment: HomeAssessment,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOpenFinding: (String) -> Unit,
    onResults: () -> Unit
) {
    val lead = assessment.content(state)
    val working = state.busy || state.loading
    SecureXIllustratedLead(
        title = stringResource(R.string.home_tab),
        artwork = lead.art,
        prioritizeOutcome = working || state.failed
    ) {
        if (!working && !state.failed) {
            state.snapshot?.let { LastCheck(it.checkedAtMillis) }
        }
        Text(
            stringResource(lead.headline),
            Modifier.semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            },
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 25.sp,
                lineHeight = 37.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = illustrationColors.title,
            textAlign = TextAlign.Center
        )
        lead.explanation?.let {
            Text(
                stringResource(it),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = illustrationColors.supporting,
                textAlign = TextAlign.Center
            )
        }
        when {
            working -> ScanProgress(state)

            state.failed -> SecureXLeadAction(
                stringResource(UiR.string.health_retry),
                onRetry,
                Modifier.padding(top = 12.dp).fillMaxWidth(),
                SecureXIcons.Retry
            )

            state.snapshot == null -> SecureXLeadAction(
                stringResource(R.string.home_gallery_start),
                onRefresh,
                Modifier.padding(top = 12.dp).fillMaxWidth(),
                SecureXIcons.Scan
            )

            else -> ResultActions(assessment, onOpenFinding, onRefresh, onResults)
        }
    }
}

@Composable
private fun ResultActions(
    assessment: HomeAssessment,
    onOpenFinding: (String) -> Unit,
    onRefresh: () -> Unit,
    onResults: () -> Unit
) {
    val issue = assessment.finding?.issue
    val lock = issue?.checkId == HealthCheckId.SECURE_LOCK
    val resultsFirst = assessment.showWifiStrength
    val action: @Composable (Modifier) -> Unit = { modifier ->
        SecureXLeadAction(
            text = stringResource(
                when {
                    issue == null -> R.string.home_gallery_check_again
                    lock -> R.string.home_review_lock
                    issue.checkId == HealthCheckId.WIFI_SECURITY -> R.string.home_review_wifi
                    else -> R.string.home_gallery_review
                }
            ),
            icon = when {
                issue == null -> SecureXIcons.Retry
                lock -> SecureXIcons.Unlock
                issue.checkId == HealthCheckId.WIFI_SECURITY -> Art.drawable.sx_solar_network
                else -> SecureXIcons.Alert
            },
            onClick = { if (issue == null) onRefresh() else onOpenFinding(issue.id) },
            modifier = modifier,
            primary = !resultsFirst
        )
    }
    val results: @Composable (Modifier) -> Unit = { modifier ->
        SecureXLeadAction(
            stringResource(UiR.string.health_breakdown),
            onResults,
            modifier,
            primary = resultsFirst
        )
    }
    val primary = if (resultsFirst) results else action
    val secondary = if (resultsFirst) action else results
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 12.dp)) {
        val narrow = maxWidth < 350.dp
        if (maxWidth < 320.dp || LocalDensity.current.fontScale > 1.1f) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                primary(Modifier.fillMaxWidth())
                secondary(Modifier.fillMaxWidth())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                primary(Modifier.weight(if (narrow) 1.85f else 1.62f))
                secondary(Modifier.weight(if (resultsFirst) 1.45f else 1f))
            }
        }
    }
}

@Composable
private fun LastCheck(time: Long) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(SecureXIcons.Clock),
            null,
            Modifier.size(16.dp),
            tint = illustrationColors.metadata
        )
        Text(
            stringResource(R.string.home_last_check, homeDate(time)),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = illustrationColors.metadata,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun homeDate(millis: Long): String = "\u2066${secureXDateTime(millis, short = true)}\u2069"

/** Number processed includes unavailable observations. It never means passed. */
@Composable
private fun ScanProgress(state: HealthUiState) {
    val phase = state.progress
    val rail = Modifier.padding(horizontal = 16.dp, vertical = 14.dp).fillMaxWidth()
    if (phase == null || phase.saving || phase.total <= 0) {
        LinearProgressIndicator(
            modifier = rail,
            color = illustrationColors.highlight,
            trackColor = illustrationColors.outline
        )
    } else {
        val processed = phase.completed.size.coerceAtMost(phase.total)
        LinearProgressIndicator(
            progress = { processed.toFloat() / phase.total },
            modifier = rail,
            color = illustrationColors.highlight,
            trackColor = illustrationColors.outline
        )
        Text(
            stringResource(
                R.string.home_processed,
                secureXNumber(processed),
                secureXNumber(phase.total)
            ),
            style = MaterialTheme.typography.labelLarge,
            color = illustrationColors.supporting
        )
    }
}
