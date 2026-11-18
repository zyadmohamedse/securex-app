package com.securex.feature.securityscore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.domain.health.presentationCategory
import com.securex.core.model.health.HealthAction
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.bodyRes
import com.securex.core.ui.health.titleRes

/** Inline Settings projection; every action still refers to the retained repository finding. */
@Composable
internal fun ConsumerReviewPanel(
    state: ActionCenterUiState,
    onRetry: () -> Unit,
    onIssue: (String) -> Unit,
    actionFailed: Boolean,
    onAction: (HealthAction) -> Unit
) {
    when {
        state.health.loading -> SecureXWorkIndicator(stringResource(R.string.device_scan_working))

        state.health.failed -> {
            SecureXNote(SecureXIcons.Alert, stringResource(HealthR.string.health_error))
            SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
        }
    }
    if (actionFailed) {
        SecureXNote(
            SecureXIcons.Alert,
            stringResource(HealthR.string.health_settings_failed)
        )
    }
    val actions = state.actions
    if (actions == null) {
        SecureXScopeCaption(SecureXIcons.Clock, stringResource(HealthR.string.health_not_assessed))
        return
    }
    if (actions.findings.isEmpty()) {
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.actions_empty))
    }
    actions.findings.filter {
        it.issue.severity == com.securex.core.model.Severity.CRITICAL
    }.forEach { finding ->
        finding.issue.checkId?.let { check ->
            SecureXNote(SecureXIcons.Alert, stringResource(check.titleRes), tone = Tone.REVIEW)
        }
    }
    actions.findings.groupBy {
        it.issue.domain.presentationCategory()
    }.forEach { (category, findings) ->
        var expanded by rememberSaveable(category) { mutableStateOf(false) }
        val network = category == HealthPresentationCategory.NETWORK
        SecureXDisclosure(
            title = findings.mapNotNull { it.issue.checkId }.map { stringResource(it.titleRes) }
                .joinToString(" · "),
            expanded = expanded,
            onToggle = { expanded = !expanded },
            stateLabel = stringResource(
                if (expanded) {
                    HealthR.string.redesign_expanded
                } else {
                    HealthR.string.redesign_collapsed
                }
            ),
            icon = if (network) SecureXIcons.Wifi else SecureXIcons.Lock,
            supporting = stringResource(
                if (network) R.string.review_fidelity_network else R.string.review_fidelity_recorded
            )
        ) {
            findings.forEach { finding ->
                val issue = finding.issue
                val check = requireNotNull(issue.checkId)
                SecureXNote(
                    SecureXIcons.Alert,
                    stringResource(check.titleRes),
                    body = stringResource(check.bodyRes),
                    tone = Tone.REVIEW
                )
                SecureXScopeCaption(
                    SecureXIcons.Clock,
                    stringResource(
                        HealthR.string.health_checked_at,
                        "\u2066${secureXDateTime(issue.observedAtMillis)}\u2069"
                    ) +
                        "\n" +
                        stringResource(
                            if (finding.reconfirmed) {
                                R.string.actions_reconfirmed
                            } else {
                                R.string.actions_previous
                            }
                        ) +
                        "\n" +
                        stringResource(
                            R.string.actions_severity,
                            stringResource(issue.severity.actionLabel)
                        )
                )
                SecureXPrimaryButton(stringResource(HealthR.string.health_open_settings), {
                    onAction(issue.action)
                })
                SecureXNavRow(
                    SecureXIcons.Info,
                    stringResource(
                        R.string.actions_details
                    ),
                    onClick = {
                        onIssue(issue.id)
                    }
                )
            }
        }
    }
    if (actions.unassessed.isNotEmpty()) {
        var expanded by rememberSaveable { mutableStateOf(false) }
        SecureXDisclosure(
            stringResource(R.string.actions_missing),
            expanded,
            {
                expanded = !expanded
            },
            stringResource(
                if (expanded) {
                    HealthR.string.redesign_expanded
                } else {
                    HealthR.string.redesign_collapsed
                }
            )
        ) {
            actions.unassessed.forEach { check ->
                SecureXNavRow(SecureXIcons.Info, stringResource(check.titleRes))
            }
        }
    }
}
