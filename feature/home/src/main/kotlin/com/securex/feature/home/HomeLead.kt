package com.securex.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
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

    HomeAssessmentStatus.REVIEW -> LeadContent(
        R.string.home_summary_needs_review,
        Art.drawable.sx_art_shield
    )

    HomeAssessmentStatus.UNASSESSED -> LeadContent(
        R.string.home_no_decision,
        Art.drawable.sx_art_unknown,
        R.string.home_scope
    )

    HomeAssessmentStatus.INCOMPLETE -> LeadContent(
        when {
            state.assessment?.previous?.isNotEmpty() == true -> UiR.string.health_previous
            gaps.isNotEmpty() -> UiR.string.health_incomplete
            else -> R.string.home_start_title
        },
        Art.drawable.sx_art_neutral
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
    onResults: () -> Unit
) {
    val lead = assessment.content(state)
    val working = state.busy || state.loading
    SecureXIllustratedLead(
        title = stringResource(R.string.home_tab),
        artwork = lead.art,
        prioritizeOutcome = working || state.failed,
        scanning = working,
        compactArtwork = state.snapshot != null && !working
    ) {
        val activity = if (working && !state.hasMeasuredProgress()) {
            Modifier.progressSemantics()
        } else {
            Modifier
        }
        Text(
            stringResource(lead.headline),
            activity.semantics {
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
        lead.explanation?.takeIf { state.snapshot == null || state.failed }?.let {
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

            else -> ResultActions(onRefresh, onResults)
        }
        val previous = state.snapshot
        if (state.failed && !working && !state.readFailed && previous != null) {
            Text(
                stringResource(R.string.home_previous_check, homeDate(previous.checkedAtMillis)),
                style = MaterialTheme.typography.bodySmall,
                color = illustrationColors.metadata
            )
            SecureXLeadAction(
                stringResource(R.string.home_previous_result),
                onResults,
                Modifier.fillMaxWidth(),
                primary = false
            )
        }
    }
}

@Composable
private fun ResultActions(onRefresh: () -> Unit, onResults: () -> Unit) {
    val scan: @Composable (Modifier) -> Unit = { modifier ->
        SecureXLeadAction(
            stringResource(R.string.home_gallery_check_again),
            onRefresh,
            modifier,
            primary = false
        )
    }
    val report: @Composable (Modifier) -> Unit = { modifier ->
        SecureXLeadAction(
            stringResource(UiR.string.health_breakdown),
            onResults,
            modifier,
            Art.drawable.sx_solar_checklist
        )
    }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 10.dp)) {
        if (maxWidth < 300.dp || LocalDensity.current.fontScale > 1.15f) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                report(Modifier.fillMaxWidth())
                scan(Modifier.fillMaxWidth())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                report(Modifier.weight(1.15f))
                scan(Modifier.weight(1f))
            }
        }
    }
}

@Composable
internal fun homeDate(millis: Long): String = "\u2066${secureXDateTime(millis, short = true)}\u2069"

private fun HealthUiState.hasMeasuredProgress() =
    progress?.let { !it.saving && it.total > 0 } == true

/** Number processed includes unavailable observations. It never means passed. */
@Composable
private fun ScanProgress(state: HealthUiState) {
    val phase = state.progress
    val rail = Modifier.padding(horizontal = 16.dp, vertical = 14.dp).fillMaxWidth()
    if (phase != null && state.hasMeasuredProgress()) {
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
