package com.securex.feature.securityscore

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.health.HealthActions
import com.securex.core.model.health.HealthSummary
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.AssessmentCounts
import com.securex.core.ui.health.HealthCoverageStrip
import com.securex.core.ui.health.HealthScanScope
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.failureMessageRes
import com.securex.core.ui.health.titleRes

@Composable
internal fun SavedResults(
    state: HealthUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onIssue: (String) -> Unit,
    domain: SecurityDomain?,
    reviewTools: @Composable () -> Unit = {},
    onManualCheck: ((ManualCheck) -> Boolean)? = null
) {
    val device = domain == SecurityDomain.DEVICE_PROTECTION
    val title = if (device) R.string.gallery_device_protection else HealthR.string.health_breakdown
    val summary = state.summary?.takeIf { state.assessment != null }
        ?: remember(state.snapshot) { CalculateSecurityHealth()(state.snapshot) }
    val actions = summary?.actions?.let { if (domain == null) it else it.forDomains(setOf(domain)) }
    ResultPage(stringResource(title), onBack) {
        if (state.busy || state.loading) {
            HealthCoverageStrip(state, domain)
            SecureXPrimaryButton(
                stringResource(HealthR.string.health_refresh),
                onRefresh,
                enabled = false
            )
            return@ResultPage
        }
        if (state.failed) {
            ResultNotice(Art.drawable.sx_art_error, stringResource(state.failureMessageRes))
            if (state.writeFailed) HealthScanScope()
            SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
            if (state.readFailed || actions == null) return@ResultPage
        }
        if (actions == null) {
            ResultNotice(
                Art.drawable.sx_art_neutral,
                stringResource(HealthR.string.health_not_assessed)
            )
        } else {
            DecisionSummary(actions)
            ResultPriorities(actions, onIssue, dated = device)
            if (!device && !state.failed) reviewTools()
            ResultReadings(actions, dated = device)
            if (onManualCheck != null && !state.failed) ManualChecks(onManualCheck)
            ScanEvidence(actions, summary, device)
        }
        if (!state.failed) {
            HealthScanScope()
            SecureXSecondaryButton(
                stringResource(HealthR.string.health_refresh),
                onRefresh,
                icon = SecureXIcons.Retry
            )
        }
    }
}

@Composable
internal fun ResultNotice(art: Int, title: String, supporting: String? = null) {
    Row(
        Modifier.fillMaxWidth().semantics {
            liveRegion = LiveRegionMode.Polite
        }.padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(art), null, Modifier.size(88.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            if (supporting != null) ResultCaption(supporting)
        }
    }
}

@Composable
private fun ScanEvidence(actions: HealthActions, summary: HealthSummary, device: Boolean) {
    ResultFold(stringResource(R.string.result_evidence), SecureXIcons.Scan) {
        AssessmentCounts(actions)
        if (!device) {
            summary.domains.forEach { coverage ->
                val section = actions.forDomains(setOf(coverage.domain))
                EvidenceLine(coverage.domain, section)
            }
        }
        if (actions.legacy.isNotEmpty()) {
            Text(stringResource(HealthR.string.health_legacy))
            actions.legacy.forEach { item ->
                ResultCaption(stringResource(requireNotNull(item.issue.checkId).titleRes))
                ResultCaption(deviceReviewWhen(item.issue.observedAtMillis))
            }
        }
        if (actions.source.policyVersion != summary.policyVersion) {
            ResultCaption(stringResource(HealthR.string.redesign_policy_changed))
        }
        ResultFold(stringResource(R.string.result_policy), Art.drawable.sx_solar_tuning) {
            if (device) {
                ResultCaption(
                    stringResource(R.string.timeline_policy, actions.source.policyVersion)
                )
                ResultCaption(stringResource(HealthR.string.health_policy, summary.policyVersion))
            } else {
                ResultCaption(
                    stringResource(
                        HealthR.string.health_raw_counts,
                        actions.source.policyVersion,
                        summary.policyVersion,
                        summary.passed,
                        summary.review,
                        summary.unassessed
                    )
                )
                ResultCaption(stringResource(R.string.result_unrated_note))
            }
        }
        ResultCaption(stringResource(HealthR.string.health_storage))
    }
}

@Composable
private fun EvidenceLine(domain: SecurityDomain, section: HealthActions) {
    val icon = when (domain) {
        SecurityDomain.DEVICE_PROTECTION -> Art.drawable.sx_solar_device_selected
        SecurityDomain.NETWORK -> Art.drawable.sx_solar_network_selected
        SecurityDomain.PRIVACY -> Art.drawable.sx_solar_lock
        SecurityDomain.APPLICATION_TRUST -> SecureXIcons.Apps
    }
    HorizontalDivider(color = SecureXTheme.colors.line)
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ResultIcon(icon, if (section.unanswered.isEmpty()) Tone.INFO else Tone.CAUTION)
        Column(Modifier.weight(1f)) {
            Text(stringResource(domain.titleRes), style = MaterialTheme.typography.titleSmall)
            val counts = listOf(
                R.string.result_assessed to section.assessed.size,
                R.string.result_information to section.informational.size,
                R.string.result_gap_count to section.unanswered.size
            )
            ResultCaption(
                counts.filter { it.second > 0 }.map { (label, count) ->
                    stringResource(label, secureXNumber(count))
                }.joinToString("   ")
            )
        }
    }
}
