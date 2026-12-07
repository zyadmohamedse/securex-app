package com.securex.feature.securityscore

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.SecureXSegment
import com.securex.core.designsystem.component.SecureXSegments
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.domain.health.presentationCategory
import com.securex.core.model.Severity
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthSummaryCard
import com.securex.core.ui.health.icon
import com.securex.core.ui.health.titleRes
import kotlinx.serialization.Serializable
@Serializable data object ActionsDestination

fun NavGraphBuilder.actionCenterScreen(
    onIssue: (String) -> Unit,
    onAssessment: () -> Unit,
    onContent: () -> Unit,
    onTimeline: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    composable<ActionsDestination> {
        val viewModel: ActionCenterViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        var filter by rememberSaveable { mutableStateOf<HealthPresentationCategory?>(null) }
        ActionCenterScreen(
            state, viewModel::retry, onIssue, onAssessment, onContent, onTimeline,
            onBack = onBack,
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
    onFilter: (HealthPresentationCategory?) -> Unit = {}
) {
    val actions = state.actions
    SecureXGalleryPage(
        title = stringResource(R.string.gallery_findings_title),
        onBack = onBack,
        separateBackRow = true,
        footer = {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 11.dp)) {
                SecureXSecondaryButton(
                    stringResource(R.string.gallery_view_changes),
                    onTimeline,
                    icon = SecureXIcons.Clock
                )
            }
        }
    ) {
        val colors = SecureXTheme.colors
        if (actions == null || state.health.loading || state.health.failed) {
            HealthSummaryCard(state.health)
        } else {
            val count = actions.findings.size
            DeviceReviewLead(
                pluralStringResource(R.plurals.gallery_open_findings, count, secureXNumber(count)),
                stringResource(R.string.gallery_findings_saved_scope),
                SecureXIcons.List
            )
        }
        if (state.health.failed) {
            SecureXPrimaryButton(
                stringResource(HealthR.string.health_retry),
                onRetry
            )
        }
        val categories =
            listOf(null, HealthPresentationCategory.DEVICE, HealthPresentationCategory.NETWORK)
        SecureXSegments(
            listOf(R.string.actions_all, R.string.actions_device, R.string.actions_network)
                .map { SecureXSegment(stringResource(it)) },
            selected = categories.indexOf(filter),
            onSelect = { onFilter(categories[it]) },
            galleryStyle = true
        )
        if (actions != null) {
            val findings = actions.findings.filter {
                filter == null ||
                    it.issue.domain.presentationCategory() == filter
            }
            if (findings.isEmpty()) {
                SecureXNote(
                    SecureXIcons.Info,
                    stringResource(R.string.actions_empty)
                )
            }
            if (findings.isNotEmpty()) {
                SecureXListGroup {
                    findings.forEachIndexed { index, item ->
                        if (index > 0) SecureXListDivider()
                        val issue = item.issue
                        val checkId = requireNotNull(issue.checkId)
                        val historical = stringResource(R.string.actions_previous)
                        val observed = deviceReviewWhen(issue.observedAtMillis)
                        val network = issue.domain == SecurityDomain.NETWORK
                        val severity = stringResource(
                            R.string.actions_severity,
                            stringResource(issue.severity.actionLabel)
                        )
                        SecureXNavRow(
                            icon = if (checkId ==
                                HealthCheckId.USB_DEBUGGING
                            ) {
                                R.drawable.device_ic_usb
                            } else {
                                checkId.icon
                            },
                            title = stringResource(
                                if (checkId == HealthCheckId.USB_DEBUGGING && item.reconfirmed) {
                                    R.string.gallery_usb_enabled
                                } else {
                                    checkId.titleRes
                                }
                            ),
                            supporting = when {
                                network ->
                                    "$severity\n$observed\n" +
                                        if (item.reconfirmed) {
                                            stringResource(
                                                R.string.actions_reconfirmed
                                            )
                                        } else {
                                            historical
                                        }

                                !item.reconfirmed -> "$observed\n${stringResource(
                                    R.string.gallery_previous_short
                                )}"

                                else -> observed
                            },
                            tone = if (issue.severity <=
                                Severity.LOW
                            ) {
                                Tone.CAUTION
                            } else {
                                Tone.REVIEW
                            },
                            onClick = { onIssue(issue.id) },
                            compact = true
                        )
                        if (network) {
                            SecureXNote(
                                SecureXIcons.Wifi,
                                stringResource(R.string.actions_network_history)
                            )
                        }
                    }
                }
            }
            val unassessed = actions.unassessed.filter {
                filter == null || it.domain.presentationCategory() == filter
            }
            if (unassessed.isNotEmpty()) {
                SecureXSectionTitle(
                    stringResource(R.string.gallery_findings_coverage),
                    Modifier.padding(top = 8.dp)
                )
                var expanded by rememberSaveable(filter) { mutableStateOf(false) }
                SecureXDisclosure(
                    title = stringResource(R.string.gallery_incomplete_checks),
                    expanded = expanded,
                    onToggle = { expanded = !expanded },
                    stateLabel = stringResource(
                        if (expanded) {
                            HealthR.string.redesign_expanded
                        } else {
                            HealthR.string.redesign_collapsed
                        }
                    ),
                    supporting = stringResource(R.string.gallery_incomplete_scope),
                    compact = true
                ) {
                    unassessed.forEach { id ->
                        Text(
                            stringResource(id.titleRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                    }
                    SecureXSecondaryButton(
                        stringResource(R.string.gallery_review_coverage),
                        onAssessment
                    )
                }
            }
        }
        if (actions == null && !state.health.loading && !state.health.failed) {
            SecureXPrimaryButton(stringResource(R.string.gallery_review_coverage), onAssessment)
            SecureXSecondaryButton(stringResource(R.string.actions_content_open), onContent)
        }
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
