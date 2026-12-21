package com.securex.feature.securityscore

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.SecureXSegment
import com.securex.core.designsystem.component.SecureXSegments
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.health.HealthActions
import com.securex.core.model.health.HealthSummary
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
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
    onManualCheck: ((ManualCheck) -> Boolean)? = null,
    appReview: @Composable (Long) -> Unit = {}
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
            val tools = !state.failed && onManualCheck != null
            var page by rememberSaveable(actions.source.checkedAtMillis, tools) {
                mutableIntStateOf(0)
            }
            val options = buildList {
                add(SecureXSegment(stringResource(R.string.report_security)))
                add(SecureXSegment(stringResource(R.string.report_facts)))
                if (tools) add(SecureXSegment(stringResource(R.string.report_tools)))
            }
            SecureXSegments(options, page, { page = it }, galleryStyle = true)
            when (page) {
                0 -> {
                    DecisionOverview(actions, onIssue)
                    if (!state.failed && !device) appReview(actions.source.checkedAtMillis)
                    ResultReadings(actions, includeContext = false)
                    if (!state.failed) HealthScanScope()
                }

                1 -> {
                    ResultDate(actions.source.checkedAtMillis)
                    ResultContext(actions, dated = device)
                    ScanEvidence(actions, summary, device)
                }

                else -> {
                    if (!device) {
                        reviewTools()
                        WatchStatus()
                    }
                    onManualCheck?.let { ManualChecks(it) }
                }
            }
        }
        if (!state.failed) {
            if (actions == null) HealthScanScope()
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
    SecureXSectionTitle(stringResource(R.string.result_evidence))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ResultCaption(
            stringResource(
                HealthR.string.health_section_counts,
                actions.assessed.size,
                actions.informational.size,
                actions.unanswered.size
            )
        )
        ResultCaption(stringResource(R.string.report_rules_brief))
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
        ResultFold(
            stringResource(R.string.report_technical),
            supporting = stringResource(R.string.report_technical_hint)
        ) {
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
            ResultCaption(stringResource(HealthR.string.health_storage))
        }
    }
}
