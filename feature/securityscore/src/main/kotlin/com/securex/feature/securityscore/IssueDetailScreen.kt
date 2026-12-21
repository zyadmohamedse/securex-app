package com.securex.feature.securityscore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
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
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.domain.health.ProjectHealthActions
import com.securex.core.domain.health.scoped
import com.securex.core.model.Severity
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthActionItem
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthCoverageStrip
import com.securex.core.ui.health.HealthScanScope
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.bodyRes
import com.securex.core.ui.health.failureMessageRes
import com.securex.core.ui.health.titleRes
import kotlinx.serialization.Serializable

@Serializable
data class IssueDetailDestination(val id: String, val category: String? = null)

fun NavController.navigateToIssueDetail(id: String, category: HealthPresentationCategory? = null) =
    navigate(IssueDetailDestination(id, category?.name))

fun NavGraphBuilder.issueDetailScreen(
    onBack: () -> Unit,
    onAction: (HealthAction) -> Boolean,
    onNext: (String, HealthPresentationCategory?) -> Unit,
    onAll: () -> Unit,
    onResults: () -> Unit
) {
    composable<IssueDetailDestination> { entry ->
        val viewModel: SecurityHealthViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val route = entry.toRoute<IssueDetailDestination>()
        val id = route.id
        val category = HealthPresentationCategory.entries.firstOrNull { it.name == route.category }
        var actionFailed by rememberSaveable(id) { mutableStateOf(false) }
        IssueDetailScreen(
            id, state, onBack, {
                actionFailed = !onAction(it)
            }, actionFailed, viewModel::reload,
            category = category,
            onVerify = viewModel::verify,
            onNext = { onNext(it, category) },
            onAll = onAll,
            onResults = onResults
        )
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
    category: HealthPresentationCategory? = null,
    onVerify: (HealthCheckId) -> Unit = {},
    onNext: (String) -> Unit = {},
    onAll: () -> Unit = {},
    onResults: () -> Unit = onBack
) {
    val assessment = state.assessment ?: state.snapshot?.let(ProjectHealthActions()::invoke)
    val actions = assessment?.scoped(category)
    val proof = state.verification?.takeIf {
        it.id.name == id && it.matches(state.snapshot) && !state.failed && !state.busy &&
            !state.loading && actions?.let { section ->
                it.id in section.assessed || it.id in section.decisionGaps ||
                    (
                        it.id.isConnectionHelp &&
                            (it.id in section.informational || it.id in section.unanswered)
                        )
            } == true
    }
    if (proof != null && actions != null) {
        ResultPage(stringResource(R.string.result_verify_title), onBack) {
            VerificationResult(proof, actions, assessment.unanswered, onNext, onResults, onAll)
        }
        return
    }
    ResultPage(stringResource(HealthR.string.health_issue_detail), onBack) {
        if (state.busy || state.loading) {
            HealthCoverageStrip(state)
            return@ResultPage
        }
        val item = actions?.visible?.firstOrNull { it.issue.id == id }
        if (state.failed) {
            ResultNotice(Art.drawable.sx_art_error, stringResource(state.failureMessageRes))
            if (state.readFailed || item == null) {
                if (state.writeFailed) HealthScanScope()
                SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
                return@ResultPage
            }
        }
        if (item == null) {
            val saved = actions?.readings?.firstOrNull { it.id.name == id }
            if (saved != null && saved.id in actions.assessed) {
                ResultNotice(
                    Art.drawable.sx_art_neutral,
                    stringResource(saved.id.titleRes),
                    readingLabel(saved)
                )
                ResultDate(actions.source.checkedAtMillis)
                if (saved.id.domain == SecurityDomain.NETWORK) {
                    ResultCaption(stringResource(R.string.actions_network_history))
                }
            } else {
                ResultNotice(
                    Art.drawable.sx_art_unknown,
                    stringResource(HealthR.string.health_issue_missing)
                )
            }
            return@ResultPage
        }
        val checkId = requireNotNull(item.issue.checkId)
        val latest = actions.readings.firstOrNull { it.id == checkId }
        FindingObservation(item, latest, actions.source.checkedAtMillis)
        SettingsHandoff(item, latest, actionFailed, onAction)
        SecureXScopeCaption(SecureXIcons.Retry, stringResource(R.string.actions_verify))
        HealthScanScope()
        SecureXSecondaryButton(
            stringResource(
                if (state.writeFailed) HealthR.string.health_retry else HealthR.string.verify_again
            ),
            { onVerify(checkId) },
            icon = SecureXIcons.Scan
        )
    }
}

@Composable
private fun FindingObservation(item: HealthActionItem, latest: HealthCheck?, checkedAt: Long) {
    val issue = item.issue
    val id = requireNotNull(issue.checkId)
    val network = id.domain == SecurityDomain.NETWORK
    val art = when {
        !item.reconfirmed -> Art.drawable.sx_art_unknown
        network -> Art.drawable.sx_art_router
        id == HealthCheckId.SECURE_LOCK -> Art.drawable.sx_art_shield
        else -> Art.drawable.sx_art_neutral
    }
    val fact = if (item.reconfirmed) {
        readingLabel(latest)
    } else {
        stringResource(R.string.result_earlier)
    }
    ResultNotice(art, stringResource(id.titleRes), fact)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        ResultDate(checkedAt)
        if (!item.reconfirmed) {
            ResultCaption(
                stringResource(
                    R.string.gallery_observed_when,
                    deviceReviewWhen(issue.observedAtMillis)
                )
            )
        }
        ResultCaption(
            stringResource(
                if (item.reconfirmed) R.string.actions_reconfirmed else R.string.actions_previous
            )
        )
        if (!item.reconfirmed) {
            ResultCaption(readingLabel(latest))
        }
        if (network) ResultCaption(stringResource(R.string.actions_network_history))
    }
}

@Composable
private fun SettingsHandoff(
    item: HealthActionItem,
    latest: HealthCheck?,
    actionFailed: Boolean,
    onAction: (HealthAction) -> Unit
) {
    val issue = item.issue
    val id = requireNotNull(issue.checkId)
    val colors = SecureXTheme.colors
    val reason = when (id) {
        HealthCheckId.STORAGE_ENCRYPTION -> if (item.reconfirmed) {
            HealthR.string.health_encryption_risk
        } else {
            HealthR.string.health_encryption_body
        }

        HealthCheckId.SECURE_LOCK -> if (item.reconfirmed) {
            R.string.result_lock_risk
        } else {
            HealthR.string.health_lock_body
        }

        HealthCheckId.WIFI_SECURITY -> when {
            !item.reconfirmed -> R.string.result_wifi_saved
            latest?.observation == HealthObservation.WIFI_WEP -> R.string.review_wep
            else -> R.string.review_open
        }

        HealthCheckId.CAPTIVE_PORTAL -> R.string.review_portal

        HealthCheckId.VALIDATED_CONNECTIVITY -> R.string.review_connection

        HealthCheckId.USB_DEBUGGING -> R.string.device_usb_advice

        else -> id.bodyRes
    }
    val tone = when {
        !item.reconfirmed -> Tone.CAUTION
        issue.severity == Severity.HIGH -> Tone.REVIEW
        id == HealthCheckId.WIFI_SECURITY -> Tone.REVIEW
        else -> Tone.INFO
    }
    Column(
        Modifier.fillMaxWidth().background(
            tone.colors().container,
            SecureXShapes.card
        ).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(reason), style = MaterialTheme.typography.titleSmall)
        ResultCaption(
            stringResource(R.string.actions_severity, stringResource(issue.severity.actionLabel)),
            tone.colors().accent
        )
        if (issue.action == HealthAction.DEVELOPER_SETTINGS) {
            DeveloperSettingsActions(onAction)
        } else if (issue.action != HealthAction.SYSTEM_SETTINGS) {
            SecureXPrimaryButton(
                stringResource(HealthR.string.health_open_settings),
                { onAction(issue.action) },
                containerColor = colors.gold,
                contentColor = colors.onGold,
                icon = SecureXIcons.External
            )
        }
    }
    if (actionFailed) {
        SecureXNote(SecureXIcons.Alert, stringResource(HealthR.string.health_settings_failed))
        ManualSettingsPath(id)
    } else {
        ResultFold(stringResource(R.string.result_manual), SecureXIcons.Book) {
            ManualSettingsPath(id)
        }
    }
}
