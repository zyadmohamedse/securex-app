package com.securex.feature.securityscore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.designsystem.component.SecureXGuideSteps
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.domain.health.isReconfirmed
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthCheckId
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
    if (issue != null && checkId == HealthCheckId.USB_DEBUGGING) {
        SecureXGalleryPage(
            stringResource(HealthR.string.health_issue_detail),
            onBack,
            separateBackRow = true,
            footer = {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (actionFailed) {
                        SecureXScopeCaption(
                            SecureXIcons.Alert,
                            stringResource(HealthR.string.health_settings_failed)
                        )
                    }
                    DeveloperSettingsActions(onAction)
                }
            }
        ) {
            if (state.loading || state.failed) HealthSummaryCard(state)
            if (state.failed) {
                SecureXPrimaryButton(
                    stringResource(HealthR.string.health_retry),
                    onRetry
                )
            }
            val colors = SecureXTheme.colors
            Column(
                Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 7.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                HorizontalDivider(color = colors.line)
                SecureXScopeCaption(
                    SecureXIcons.Clock,
                    stringResource(
                        R.string.gallery_observed_when,
                        deviceReviewWhen(issue.observedAtMillis)
                    )
                )
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(61.dp).background(colors.amberSoft, SecureXShapes.card),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painterResource(R.drawable.device_ic_usb),
                            null,
                            Modifier.size(33.dp),
                            tint = colors.amberText
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            stringResource(R.string.gallery_usb_detail_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            stringResource(
                                if (state.snapshot?.isReconfirmed(issue) ==
                                    true
                                ) {
                                    R.string.gallery_usb_was_on
                                } else {
                                    R.string.gallery_previous_short
                                }
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.amberText
                        )
                    }
                }
            }
            HorizontalDivider(color = colors.line)
            SecureXSectionTitle(
                stringResource(R.string.gallery_usb_when),
                Modifier.padding(top = 4.dp)
            )
            Text(
                stringResource(R.string.device_usb_advice),
                color = colors.muted,
                style = MaterialTheme.typography.bodyMedium
            )
            SecureXGuideSteps(
                listOf(
                    stringResource(R.string.device_usb_find),
                    stringResource(R.string.device_usb_disable),
                    stringResource(R.string.device_usb_recheck)
                )
            )
        }
        return
    }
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
            } else if (issue.action == HealthAction.DEVELOPER_SETTINGS) {
                DeveloperSettingsActions(onAction)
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
