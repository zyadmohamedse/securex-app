package com.securex.feature.securityscore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSegment
import com.securex.core.designsystem.component.SecureXSegments
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.domain.health.scoped
import com.securex.core.model.Severity
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthActions
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthCoverageStrip
import com.securex.core.ui.health.failureMessageRes
import com.securex.core.ui.health.titleRes
import kotlinx.serialization.Serializable

@Serializable data object ActionsDestination

fun NavGraphBuilder.actionCenterScreen(
    onIssue: (String, HealthPresentationCategory?) -> Unit,
    onAssessment: () -> Unit,
    onContent: () -> Unit,
    onTimeline: () -> Unit,
    onBack: (() -> Unit)? = null,
    reviewTools: @Composable () -> Unit
) {
    composable<ActionsDestination> {
        val viewModel: ActionCenterViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        var filter by rememberSaveable { mutableStateOf<HealthPresentationCategory?>(null) }
        ActionCenterScreen(
            state, viewModel::retry, { onIssue(it, filter) }, onAssessment, onContent, onTimeline,
            onBack = onBack,
            reviewTools = reviewTools,
            filter = filter, onFilter = { filter = it }
        )
    }
}

@Composable
internal fun ActionCenterScreen(
    state: ActionCenterUiState,
    onRetry: () -> Unit,
    onIssue: (String) -> Unit,
    onAssessment: () -> Unit,
    onContent: () -> Unit,
    onTimeline: () -> Unit,
    onBack: (() -> Unit)? = null,
    filter: HealthPresentationCategory? = null,
    onFilter: (HealthPresentationCategory?) -> Unit = {},
    reviewTools: @Composable () -> Unit = {}
) {
    val actions = state.actions?.scoped(filter)
    ResultPage(stringResource(R.string.gallery_findings_title), onBack) {
        FindingFilters(filter, onFilter)
        when {
            state.health.loading -> HealthCoverageStrip(state.health)

            state.health.failed -> {
                ResultNotice(
                    Art.drawable.sx_art_error,
                    stringResource(state.health.failureMessageRes)
                )
                SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
            }

            actions == null -> {
                ResultNotice(
                    Art.drawable.sx_art_neutral,
                    stringResource(HealthR.string.health_not_assessed)
                )
                SecureXPrimaryButton(stringResource(R.string.gallery_review_coverage), onAssessment)
                SecureXSecondaryButton(stringResource(R.string.actions_content_open), onContent)
            }

            else -> key(filter) {
                FilteredFindings(actions, filter, onIssue, onAssessment)
                if (filter != HealthPresentationCategory.NETWORK && !state.health.busy) {
                    reviewTools()
                }
            }
        }
        SecureXSecondaryButton(
            stringResource(R.string.gallery_view_changes),
            onTimeline,
            icon = SecureXIcons.History
        )
    }
}

@Composable
private fun FindingFilters(
    filter: HealthPresentationCategory?,
    onFilter: (HealthPresentationCategory?) -> Unit
) {
    val categories =
        listOf(null, HealthPresentationCategory.DEVICE, HealthPresentationCategory.NETWORK)
    val labels = listOf(R.string.actions_all, R.string.actions_device, R.string.actions_network)
        .map { stringResource(it) }
    if (LocalDensity.current.fontScale <= 1.25f) {
        SecureXSegments(
            labels.map { SecureXSegment(it) },
            selected = categories.indexOf(filter),
            onSelect = { onFilter(categories[it]) },
            galleryStyle = true
        )
        return
    }
    val colors = SecureXTheme.colors
    FlowRow(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        labels.forEachIndexed { index, text ->
            val active = categories[index] == filter
            Row(
                Modifier.clip(SecureXShapes.control)
                    .background(if (active) colors.gold else colors.paper)
                    .selectable(active, role = Role.Tab) { onFilter(categories[index]) }
                    .heightIn(min = 48.dp).padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (active) {
                    Icon(
                        painterResource(SecureXIcons.Check),
                        null,
                        Modifier.size(16.dp),
                        tint = colors.onGold
                    )
                }
                Text(
                    text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) colors.onGold else colors.ink
                )
            }
        }
    }
}

@Composable
private fun FilteredFindings(
    actions: HealthActions,
    filter: HealthPresentationCategory?,
    onIssue: (String) -> Unit,
    onAssessment: () -> Unit
) {
    val count = actions.findings.size
    val headline = if (count == 0) {
        stringResource(
            when (filter) {
                HealthPresentationCategory.DEVICE -> R.string.result_missing_device
                HealthPresentationCategory.NETWORK -> R.string.result_missing_network
                null -> R.string.result_zero
            }
        )
    } else {
        pluralStringResource(R.plurals.gallery_open_findings, count, secureXNumber(count))
    }
    val art = when {
        actions.lead?.issue?.domain == SecurityDomain.NETWORK -> Art.drawable.sx_art_router

        count > 0 -> Art.drawable.sx_art_shield

        actions.unanswered.isNotEmpty() ||
            actions.visible.isNotEmpty() -> Art.drawable.sx_art_unknown

        else -> Art.drawable.sx_art_completed
    }
    ResultNotice(art, headline, deviceReviewWhen(actions.source.checkedAtMillis))
    actions.lead?.let { FindingLead(it, onIssue) }
    Column {
        actions.findings.drop(1).forEach {
            FindingLine(it, onIssue, R.string.gallery_review_finding, detailed = true)
        }
        actions.visible.filterNot { it.reconfirmed }.forEach {
            FindingLine(it, onIssue, HealthR.string.health_previous, detailed = true)
        }
        actions.connectionHelp.filter { it.reconfirmed }.forEach {
            FindingLine(it, onIssue, HealthR.string.health_help)
        }
        actions.reviews.filter { it.reconfirmed }.forEach {
            FindingLine(it, onIssue, HealthR.string.health_optional)
        }
    }
    if (actions.unanswered.isNotEmpty()) {
        ResultFold(
            stringResource(R.string.gallery_incomplete_checks),
            SecureXIcons.Question,
            actions.unanswered.joinToStringForDisplay()
        ) {
            actions.unanswered.forEach { id -> key(id) { ObservationLine(actions, id) } }
            SecureXSecondaryButton(stringResource(R.string.gallery_review_coverage), onAssessment)
        }
    }
}

@Composable
private fun List<HealthCheckId>.joinToStringForDisplay() = map {
    stringResource(it.titleRes)
}.joinToString(" · ")

internal val Severity.actionLabel: Int get() = when (this) {
    Severity.NONE -> R.string.actions_severity_none
    Severity.LOW -> R.string.actions_severity_low
    Severity.MEDIUM -> R.string.actions_severity_medium
    Severity.HIGH -> R.string.actions_severity_high
    Severity.CRITICAL -> R.string.actions_severity_critical
}

/** Settings owns this inline projection. The health repository remains the only findings store. */
@Composable
fun ActionCenterPanel(
    onIssue: (String) -> Unit,
    onAssessment: () -> Unit,
    onContent: () -> Unit,
    onTimeline: () -> Unit,
    onAction: (HealthAction) -> Boolean
) {
    val viewModel: ActionCenterViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var failed by rememberSaveable { mutableStateOf(false) }
    ConsumerReviewPanel(
        state,
        viewModel::retry,
        onIssue,
        actionFailed = failed,
        onAction = { failed = !onAction(it) }
    )
}
