package com.securex.feature.securityscore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.domain.health.isReconfirmed
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthScaffold
import com.securex.core.ui.health.HealthSummaryCard
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.bodyRes
import com.securex.core.ui.health.checkStatus
import com.securex.core.ui.health.titleRes
import kotlinx.serialization.Serializable

@Serializable
data class IssueDetailDestination(val id: String)

fun NavController.navigateToIssueDetail(id: String) = navigate(IssueDetailDestination(id))

fun NavGraphBuilder.issueDetailScreen(
    onBack: () -> Unit,
    onAction: (HealthAction) -> Boolean,
    onApplications: () -> Unit = {}
) {
    composable<IssueDetailDestination> { entry ->
        val viewModel: SecurityHealthViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val id = entry.toRoute<IssueDetailDestination>().id
        var actionFailed by rememberSaveable(id) { mutableStateOf(false) }
        IssueDetailScreen(id, state, onBack, {
            actionFailed = !onAction(it)
        }, actionFailed, viewModel::reload, onApplications)
    }
}

@Composable
internal fun IssueDetailScreen(
    id: String,
    state: HealthUiState,
    onBack: () -> Unit,
    onAction: (HealthAction) -> Unit,
    actionFailed: Boolean = false,
    onRetry: () -> Unit = {},
    onApplications: () -> Unit = {}
) {
    val issue = state.snapshot?.issues?.firstOrNull { it.id == id }
    val checkId = issue?.checkId
    HealthScaffold(title = stringResource(HealthR.string.health_issue_detail), onBack = onBack) {
        if (state.loading || state.failed) HealthSummaryCard(state)
        if (state.failed) SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
        if (issue == null || checkId == null) {
            if (!state.loading &&
                !state.failed
            ) {
                SecureXNote(
                    SecureXIcons.Info,
                    stringResource(HealthR.string.health_issue_missing)
                )
            }
        } else {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(checkId.titleRes),
                body = stringResource(checkId.bodyRes),
                tone = com.securex.core.designsystem.component.Tone.REVIEW
            )
            state.snapshot?.checks?.firstOrNull { it.id == checkId }?.let { check ->
                com.securex.core.designsystem.component.SecureXScopeCaption(
                    SecureXIcons.Info,
                    checkStatus(check)
                )
            }
            com.securex.core.designsystem.component.SecureXScopeCaption(
                SecureXIcons.Clock,
                stringResource(
                    HealthR.string.health_checked_at,
                    "\u2066${secureXDateTime(issue.observedAtMillis)}\u2069"
                )
            )
            com.securex.core.designsystem.component.SecureXScopeCaption(
                SecureXIcons.Alert,
                stringResource(
                    if (state.snapshot?.isReconfirmed(issue) == true) {
                        R.string.actions_reconfirmed
                    } else {
                        R.string.actions_previous
                    }
                ) + " · " +
                    stringResource(
                        R.string.actions_severity,
                        stringResource(issue.severity.actionLabel)
                    )
            )
            if (issue.domain == SecurityDomain.NETWORK) {
                com.securex.core.designsystem.component.SecureXScopeCaption(
                    SecureXIcons.Wifi,
                    stringResource(R.string.actions_network_history)
                )
            }
            com.securex.core.designsystem.component.SecureXScopeCaption(
                SecureXIcons.Info,
                stringResource(R.string.actions_verify)
            )
            if (checkId == com.securex.core.model.health.HealthCheckId.APP_PERMISSION_GRANTS ||
                checkId == com.securex.core.model.health.HealthCheckId.APP_SPECIAL_CAPABILITIES
            ) {
                SecureXPrimaryButton(stringResource(R.string.repair_review_apps), onApplications)
            } else if (issue.action != HealthAction.SYSTEM_SETTINGS) {
                SecureXPrimaryButton(stringResource(HealthR.string.health_open_settings), {
                    onAction(issue.action)
                })
            }
            if (actionFailed) {
                SecureXNote(
                    SecureXIcons.Alert,
                    stringResource(HealthR.string.health_settings_failed)
                )
            }
        }
    }
}
