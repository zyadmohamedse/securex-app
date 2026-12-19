package com.securex.feature.securityscore
import androidx.compose.runtime.Composable
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.ProjectHealthActions
import com.securex.core.model.Severity
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthChange
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthTimelineEvent
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import com.securex.core.ui.health.HealthUiState
/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderSecurityscoreAudit(name: String) {
    val id = if (name in setOf("issue-usb", "actions-usb-finding")) {
        HealthCheckId.USB_DEBUGGING
    } else {
        HealthCheckId.SECURE_LOCK
    }
    val usb = id == HealthCheckId.USB_DEBUGGING
    val issue =
        SecurityIssue(
            id = id.name,
            domain = id.domain,
            severity = if (usb) Severity.LOW else Severity.HIGH,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = id,
            observedAtMillis = 1791763200000,
            action = if (usb) HealthAction.DEVELOPER_SETTINGS else HealthAction.SECURITY_SETTINGS
        )
    val snapshot = if (name.endsWith("finding") ||
        name.startsWith("issue")
    ) {
        HealthSnapshot(
            checkedAtMillis = 1791763200000,
            policyVersion = "ui-fixture",
            checks = if (usb) {
                listOf(
                    HealthCheck(
                        id,
                        CapabilityAvailability.AVAILABLE,
                        CheckOutcome.WARNING,
                        HealthObservation.ENABLED
                    )
                )
            } else if (name == "device-root-finding") {
                listOf(
                    HealthCheck(
                        id,
                        CapabilityAvailability.AVAILABLE,
                        CheckOutcome.FAIL,
                        HealthObservation.DISABLED
                    )
                )
            } else {
                emptyList()
            },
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
        name.startsWith("device-root") -> DeviceAssessmentCard(
            state = health,
            onRefresh = {},
            onRetry = {},
            onIssue = {},
            onDetails = {}
        )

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
            {},
            onBack = if (usb) ({}) else null
        )

        name.startsWith("timeline") -> HealthTimelineScreen(
            HealthTimelineUiState(
                loading =
                    name == "timeline-loading",
                failed = name == "timeline-error",
                events = if (name == "timeline-sample") {
                    listOf(
                        HealthTimelineEvent(
                            HealthCheckId.USB_DEBUGGING,
                            HealthChange.FINDING_CLEARED,
                            1791763200000,
                            "ui-fixture"
                        ),
                        HealthTimelineEvent(
                            HealthCheckId.SECURE_LOCK,
                            HealthChange.CHECK_CHANGED,
                            1791763200000,
                            "ui-fixture"
                        ),
                        HealthTimelineEvent(
                            HealthCheckId.USB_DEBUGGING,
                            HealthChange.FINDING_OPENED,
                            1791676800000,
                            "ui-fixture"
                        )
                    )
                } else {
                    emptyList()
                }
            ),
            {},
            {}
        )

        name.startsWith("issue") -> IssueDetailScreen(id.name, health, {}, {})

        else -> SecurityScoreScreen(health, {}, {}, {}, {})
    }
}

/** Uses the real inline projection with explicitly unassessed synthetic state. */
@Composable
fun RenderInlineReviewAudit() {
    ConsumerReviewPanel(ActionCenterUiState(health = HealthUiState(loading = false)), {
    }, {}, false, {})
}
