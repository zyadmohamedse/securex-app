package com.securex.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthCoverageStrip
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.NetworkCheckup
import com.securex.core.ui.health.failureMessageRes
import com.securex.core.ui.health.networkCheckup

@Composable
internal fun HomeLead(
    state: HealthUiState,
    assessment: HomeAssessment,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOpenFinding: (String) -> Unit,
    onOpenDevice: () -> Unit,
    onOpenNetwork: () -> Unit
) {
    val colors = SecureXTheme.colors
    val device = state.overview(
        SecurityDomain.DEVICE_PROTECTION,
        SecurityDomain.PRIVACY,
        SecurityDomain.APPLICATION_TRUST
    )
    val network = state.overview(SecurityDomain.NETWORK)
    // Rows always describe saved readings, including during a new scan.
    val networkStatus = when (
        state.copy(
            busy = false,
            loading = false,
            readFailed = false,
            writeFailed = false
        ).networkCheckup()
    ) {
        NetworkCheckup.NOT_CHECKED -> OverviewStatus.UNASSESSED

        NetworkCheckup.INCOMPLETE ->
            if (network.assessed > 0) OverviewStatus.PARTIAL else OverviewStatus.UNASSESSED

        NetworkCheckup.REVIEW -> OverviewStatus.REVIEW

        NetworkCheckup.OK -> OverviewStatus.COMPLETE_PASS
    }
    Column(
        Modifier.fillMaxWidth()
            .background(colors.homeSummary, SecureXShapes.card)
            .border(1.dp, colors.line, SecureXShapes.card)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeQuickMark(QuickMark.SHIELD, iconSize = 37.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.home_summary_title),
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                if (assessment.status == HomeAssessmentStatus.FIRST_CHECK) {
                    Text(
                        stringResource(R.string.home_gallery_scope),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }
        if (assessment.status != HomeAssessmentStatus.FIRST_CHECK) {
            HomeResultBanner(state, assessment)
        }
        Column(
            Modifier.fillMaxWidth().clip(SecureXShapes.control)
                .background(colors.homeReading)
                .border(1.dp, colors.line, SecureXShapes.control)
        ) {
            HomeSummaryRow(
                state = state,
                overview = device,
                finding = assessment.deviceFinding,
                title = R.string.home_domain_device,
                artwork = QuickMark.DEVICE,
                openLabel = R.string.home_summary_open_device,
                noFindings = R.string.consumer_no_findings,
                onOpen = onOpenDevice,
                onOpenFinding = onOpenFinding
            )
            HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = colors.line)
            HomeSummaryRow(
                state = state,
                overview = network.copy(status = networkStatus),
                finding = assessment.networkFinding,
                title = R.string.home_domain_network,
                artwork = QuickMark.NETWORK,
                openLabel = R.string.home_summary_open_network,
                noFindings = UiR.string.network_checkup_ok,
                onOpen = onOpenNetwork,
                onOpenFinding = onOpenFinding
            )
        }
        if (state.busy) HealthCoverageStrip(state)
        HomeSummaryFooter(state, onRefresh, onRetry)
    }
}

@Composable
private fun HomeResultBanner(state: HealthUiState, assessment: HomeAssessment) {
    val colors = SecureXTheme.colors
    val status = assessment.status
    val urgent = assessment.finding.isUrgent()
    val label = when (status) {
        HomeAssessmentStatus.LOADING -> UiR.string.health_visual_loading

        HomeAssessmentStatus.CHECKING -> R.string.home_consumer_working

        HomeAssessmentStatus.UNAVAILABLE -> R.string.home_gallery_unavailable

        HomeAssessmentStatus.UNASSESSED -> UiR.string.health_visual_no_assessment

        HomeAssessmentStatus.NO_FINDINGS -> R.string.home_summary_completed_clear

        HomeAssessmentStatus.REVIEW -> if (urgent) {
            R.string.home_summary_urgent
        } else {
            R.string.home_summary_needs_review
        }

        HomeAssessmentStatus.FIRST_CHECK -> R.string.home_gallery_scope
    }
    val (background, foreground, icon) = when (status) {
        HomeAssessmentStatus.REVIEW -> if (urgent) {
            Triple(colors.coralSoft, colors.coralText, SecureXIcons.Alert)
        } else {
            Triple(colors.amberSoft, colors.amberText, SecureXIcons.Alert)
        }

        HomeAssessmentStatus.NO_FINDINGS -> Triple(
            colors.mint,
            colors.greenText,
            SecureXIcons.Check
        )

        HomeAssessmentStatus.UNAVAILABLE -> Triple(colors.sky, colors.blueText, SecureXIcons.Info)

        else -> Triple(colors.homeReading, colors.ink, SecureXIcons.Info)
    }

    Row(
        Modifier.fillMaxWidth().background(background, SecureXShapes.control)
            .padding(horizontal = 11.dp, vertical = 10.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(icon), null, Modifier.size(19.dp), tint = foreground)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                stringResource(label),
                style = MaterialTheme.typography.titleSmall,
                color = foreground
            )
            if (status in listOf(HomeAssessmentStatus.REVIEW, HomeAssessmentStatus.NO_FINDINGS) &&
                (state.summary?.unassessed ?: 0) > 0
            ) {
                Text(
                    stringResource(R.string.home_gallery_checked_scope),
                    style = MaterialTheme.typography.bodySmall,
                    color = foreground
                )
            }
            if (state.failed && !state.loading && !state.busy) {
                Text(
                    stringResource(state.failureMessageRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = foreground
                )
            }
        }
    }
}

@Composable
private fun HomeSummaryFooter(state: HealthUiState, onRefresh: () -> Unit, onRetry: () -> Unit) {
    val colors = SecureXTheme.colors
    val saved = state.snapshot
    val enabled = !state.loading && !state.busy
    val retry = state.failed && enabled
    val label = stringResource(
        when {
            retry -> UiR.string.health_retry
            state.busy -> R.string.home_check_in_progress
            saved != null -> R.string.home_gallery_check_again
            else -> R.string.home_gallery_start
        }
    )
    val onClick = if (retry) onRetry else onRefresh
    if (saved == null) {
        SecureXPrimaryButton(
            label,
            onClick,
            icon = SecureXIcons.Scan,
            enabled = enabled,
            containerColor = colors.homeAction,
            contentColor = colors.onGold
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.home_summary_saved_at, homeDate(saved.checkedAtMillis)),
                Modifier.padding(horizontal = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
            SecureXSecondaryButton(
                label,
                onClick,
                icon = R.drawable.home_ic_refresh,
                enabled = enabled
            )
        }
    }
}

@Composable
internal fun homeDate(millis: Long): String = "\u2066${secureXDateTime(millis, short = true)}\u2069"
