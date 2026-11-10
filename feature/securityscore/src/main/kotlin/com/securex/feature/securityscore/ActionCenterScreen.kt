package com.securex.feature.securityscore

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.domain.health.presentationCategory
import com.securex.core.model.Severity
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthScaffold
import com.securex.core.ui.health.HealthSummaryCard
import com.securex.core.ui.health.bodyRes
import com.securex.core.ui.health.titleRes
import kotlinx.serialization.Serializable
@Serializable data object ActionsDestination

fun NavGraphBuilder.actionCenterScreen(
    onIssue: (String) -> Unit,
    onAssessment: () -> Unit,
    onContent: () -> Unit,
    onTimeline: () -> Unit,
    onAction: (HealthAction) -> Boolean,
    onBack: (() -> Unit)? = null
) {
    composable<ActionsDestination> {
        val viewModel: ActionCenterViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        var filter by rememberSaveable { mutableStateOf<HealthPresentationCategory?>(null) }
        var actionFailed by rememberSaveable { mutableStateOf(false) }
        ActionCenterScreen(
            state, viewModel::retry, onIssue, onAssessment, onContent, onTimeline,
            onBack = onBack,
            filter = filter, onFilter = { filter = it }, actionFailed = actionFailed,
            onAction = { actionFailed = !onAction(it) }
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
    actionFailed: Boolean = false,
    onAction: (HealthAction) -> Unit = {}
) {
    HealthScaffold(title = stringResource(R.string.actions_title), onBack = onBack) {
        HealthSummaryCard(state.health)
        if (state.health.failed) {
            SecureXPrimaryButton(
                stringResource(HealthR.string.health_retry),
                onRetry
            )
        }
        SecureXNote(SecureXIcons.Info, stringResource(R.string.actions_verify))
        if (actionFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(HealthR.string.health_settings_failed)
            )
        }
        FlowRow {
            FilterChip(
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                shape = SecureXShapes.control,
                selected = filter == null,
                onClick = { onFilter(null) },
                label = { Text(stringResource(R.string.actions_all)) }
            )
            HealthPresentationCategory.entries.forEach { category ->
                FilterChip(
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                    shape = SecureXShapes.control,
                    selected = filter == category,
                    onClick = { onFilter(category) },
                    label = {
                        Text(
                            stringResource(
                                if (category == HealthPresentationCategory.DEVICE) {
                                    R.string.actions_device
                                } else {
                                    R.string.actions_network
                                }
                            )
                        )
                    }
                )
            }
        }
        val actions = state.actions
        if (actions != null) {
            val findings = actions.findings.filter {
                filter == null ||
                    it.issue.domain.presentationCategory() == filter
            }
            SecureXSectionTitle(stringResource(HealthR.string.health_issues))
            if (findings.isEmpty()) {
                SecureXNote(
                    SecureXIcons.Info,
                    stringResource(R.string.actions_empty)
                )
            }
            findings.forEach { item ->
                val issue = item.issue
                val checkId = requireNotNull(issue.checkId)
                val observed = "\u2066${secureXDateTime(issue.observedAtMillis)}\u2069"
                SecureXNavRow(
                    icon = SecureXIcons.Alert,
                    title = stringResource(checkId.titleRes),
                    supporting =
                        stringResource(
                            R.string.actions_severity,
                            stringResource(issue.severity.actionLabel)
                        ) +
                            "\n" +
                            stringResource(HealthR.string.health_checked_at, observed) + "\n" +
                            stringResource(
                                if (item.reconfirmed) {
                                    R.string.actions_reconfirmed
                                } else {
                                    R.string.actions_previous
                                }
                            ) +
                            "\n" +
                            stringResource(checkId.bodyRes) + "\n" +
                            stringResource(R.string.actions_details),
                    tone = Tone.REVIEW,
                    onClick = { onIssue(issue.id) }
                )
                SecureXPrimaryButton(stringResource(HealthR.string.health_open_settings), {
                    onAction(issue.action)
                })
                if (issue.domain == SecurityDomain.NETWORK) {
                    SecureXNote(SecureXIcons.Wifi, stringResource(R.string.actions_network_history))
                }
            }
            SecureXSectionTitle(stringResource(R.string.actions_missing))
            actions.unassessed.filter {
                filter == null || it.domain.presentationCategory() == filter
            }.forEach { id ->
                SecureXNavRow(
                    SecureXIcons.Info,
                    stringResource(id.titleRes),
                    supporting = stringResource(R.string.actions_unassessed),
                    tone = Tone.NEUTRAL
                )
            }
        }
        SecureXPrimaryButton(stringResource(R.string.actions_assessment), onAssessment)
        SecureXNavRow(
            SecureXIcons.Book,
            stringResource(R.string.timeline_title),
            onClick = onTimeline
        )
        SecureXSectionTitle(stringResource(R.string.actions_content_title))
        SecureXNote(SecureXIcons.Info, stringResource(R.string.actions_content_body))
        SecureXNavRow(
            SecureXIcons.Scan,
            stringResource(R.string.actions_content_open),
            onClick = onContent
        )
    }
}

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
