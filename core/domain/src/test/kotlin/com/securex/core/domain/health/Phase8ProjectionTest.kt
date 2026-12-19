package com.securex.core.domain.health

import com.securex.core.model.Severity
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase8ProjectionTest {
    private fun issue(id: HealthCheckId, severity: Severity = Severity.HIGH, time: Long = 100) =
        SecurityIssue(
            id = id.name,
            domain = id.domain,
            severity = severity,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = id,
            observedAtMillis = time
        )

    @Test fun categoriesPartitionEveryCheckAndPreserveOldSnapshotCoverage() {
        val grouped = HealthPresentationCategory.entries.flatMap { it.checkIds() }
        assertEquals(HealthCheckId.entries.toSet(), grouped.toSet())
        assertEquals(grouped.size, grouped.distinct().size)
        val old = HealthSnapshot(
            100,
            "health-coverage-1",
            listOf(
                HealthCheck(
                    id = HealthCheckId.SECURE_LOCK,
                    availability = CapabilityAvailability.AVAILABLE,
                    outcome = CheckOutcome.PASS,
                    observation = HealthObservation.ENABLED
                )
            ),
            emptyList()
        )
        val summary = CalculateSecurityHealth()(old)!!
        assertEquals(1, summary.assessed)
        assertEquals(HealthCheckId.entries.size - 1, summary.unassessed)
        val actions = ProjectHealthActions()(old)
        assertEquals(summary.unassessed, actions.unassessed.size)
        assertEquals(summary.total, grouped.size)
        assertEquals(summary.passed, summary.domains.sumOf { it.passed })
        assertEquals(summary.review, summary.domains.sumOf { it.review })
        assertEquals(summary.assessed, summary.domains.sumOf { it.assessed })
    }

    @Test fun previousAndOptionalItemsDeduplicateAndKeepTheLatestObservation() {
        val a = issue(HealthCheckId.SECURE_LOCK, time = 100)
        val b = issue(HealthCheckId.USB_DEBUGGING, severity = Severity.LOW, time = 300)
        val c = issue(HealthCheckId.DEVELOPER_OPTIONS, time = 200)
        val result = ProjectHealthActions()(
            HealthSnapshot(
                300,
                "test",
                emptyList(),
                listOf(
                    b,
                    a,
                    c,
                    a.copy(observedAtMillis = 50),
                    b.copy(status = IssueStatus.RESOLVED)
                )
            )
        )
        assertEquals(listOf(a.id, b.id, c.id), result.visible.map { it.issue.id })
        assertEquals(a, result.previous.single().issue)
        assertTrue(result.visible.none { it.reconfirmed })
    }

    @Test fun unavailableReviewAndOldTimestampAreNotReconfirmed() {
        val id = HealthCheckId.WIFI_SECURITY
        val finding = issue(id)
        val review = HealthCheck(
            id = id,
            availability = CapabilityAvailability.AVAILABLE,
            outcome = CheckOutcome.WARNING,
            observation = HealthObservation.WIFI_OPEN
        )
        val snapshot = HealthSnapshot(100, "test", listOf(review), listOf(finding))
        assertTrue(ProjectHealthActions()(snapshot).findings.single().reconfirmed)
        assertFalse(
            ProjectHealthActions()(
                snapshot.copy(checkedAtMillis = 200)
            ).previous.single().reconfirmed
        )
        val unknown = snapshot.copy(
            checks = listOf(review.copy(availability = CapabilityAvailability.UNAVAILABLE))
        )
        assertFalse(ProjectHealthActions()(unknown).previous.single().reconfirmed)
        assertTrue(id in ProjectHealthActions()(unknown).unassessed)
    }

    @Test fun categoryCoveragePreservesMixedPassReviewAndUnknownTotals() {
        val outcomes =
            listOf(
                CheckOutcome.PASS,
                CheckOutcome.WARNING,
                CheckOutcome.FAIL,
                CheckOutcome.NOT_ASSESSED
            )
        val snapshot = HealthSnapshot(
            100,
            "test",
            HealthCheckId.entries.mapIndexed { index, id ->
                HealthCheck(
                    id = id,
                    availability = CapabilityAvailability.LIMITED,
                    outcome = outcomes[index % outcomes.size],
                    observation = HealthObservation.ENABLED
                )
            },
            emptyList()
        )
        val summary = CalculateSecurityHealth()(snapshot)!!
        val grouped = HealthPresentationCategory.entries.map { category ->
            summary.domains.filter { it.domain.presentationCategory() == category }
        }
        assertEquals(summary.total, grouped.sumOf { domains -> domains.sumOf { it.total } })
        assertEquals(summary.assessed, grouped.sumOf { domains -> domains.sumOf { it.assessed } })
        assertEquals(summary.passed, grouped.sumOf { domains -> domains.sumOf { it.passed } })
        assertEquals(summary.review, grouped.sumOf { domains -> domains.sumOf { it.review } })
        assertEquals(
            summary.unassessed,
            grouped.sumOf { domains ->
                domains.sumOf {
                    it.total -
                        it.assessed
                }
            }
        )
    }

    @Test fun usbReviewPrecedesDeveloperOptionsRegardlessOfInputOrder() {
        val first = issue(HealthCheckId.DEVELOPER_OPTIONS, time = 100)
        val second = issue(HealthCheckId.USB_DEBUGGING, time = 100)
        val actions =
            ProjectHealthActions()(HealthSnapshot(100, "test", emptyList(), listOf(second, first)))
        assertEquals(listOf(second.id, first.id), actions.reviews.map { it.issue.id })
    }
}
