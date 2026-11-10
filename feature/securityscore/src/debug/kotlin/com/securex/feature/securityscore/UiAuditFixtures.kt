package com.securex.feature.securityscore
import androidx.compose.runtime.Composable
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.ProjectHealthActions
import com.securex.core.model.Severity
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import com.securex.core.ui.health.HealthUiState
/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderSecurityscoreAudit(name: String) {
    val id = HealthCheckId.SECURE_LOCK
    val issue =
        SecurityIssue(
            id = id.name,
            domain = id.domain,
            severity = Severity.HIGH,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = id,
            observedAtMillis = 1791763200000,
            action = HealthAction.SECURITY_SETTINGS
        )
    val snapshot = if (name.endsWith("finding") ||
        name == "issue"
    ) {
        HealthSnapshot(
            checkedAtMillis = 1791763200000,
            policyVersion = "ui-fixture",
            checks = emptyList(),
            issues = listOf(issue)
        )
    } else {
        null
    }
    val health =
        HealthUiState(
            snapshot = snapshot,
            summary = CalculateSecurityHealth()(snapshot),
            loading = name.endsWith("loading"),
            readFailed = name.endsWith("error")
        )
    when {
        name.startsWith("actions") -> ActionCenterScreen(
            ActionCenterUiState(
                health,
                snapshot?.let {
                    ProjectHealthActions()(it)
                }
            ),
            {},
            {},
            {},
            {},
            {}
        )

        name.startsWith("timeline") -> HealthTimelineScreen(
            HealthTimelineUiState(
                loading =
                    name == "timeline-loading",
                failed = name == "timeline-error"
            ),
            {},
            {}
        )

        name == "issue" -> IssueDetailScreen(id.name, health, {}, {})

        else -> SecurityScoreScreen(health, {}, {}, {}, {})
    }
}

/** Uses the real inline projection with explicitly unassessed synthetic state. */
@Composable
fun RenderInlineReviewAudit() {
    ConsumerReviewPanel(ActionCenterUiState(health = HealthUiState(loading = false)), {
    }, {}, false, {})
}
