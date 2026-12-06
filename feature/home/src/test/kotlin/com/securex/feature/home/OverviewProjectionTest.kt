package com.securex.feature.home

import com.securex.core.model.Severity
import com.securex.core.model.health.DomainCoverage
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthSummary
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.model.health.SecurityIssue
import com.securex.core.ui.health.HealthUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class OverviewProjectionTest {
    private val domain = SecurityDomain.DEVICE_PROTECTION

    private fun state(assessed: Int, total: Int, passed: Int) = HealthUiState(
        summary = HealthSummary(
            domains = listOf(DomainCoverage(domain, assessed, total, passed, review = 0)),
            assessed = assessed,
            total = total,
            passed = passed,
            review = 0,
            unassessed = total - assessed,
            policyVersion = "test"
        ),
        loading = false
    )

    @Test fun onlyCompleteNonemptyPassingDeviceCoverageGetsPositivePresentation() {
        assertEquals(OverviewStatus.UNASSESSED, HealthUiState().overview(domain).status)
        assertEquals(OverviewStatus.UNASSESSED, state(0, 0, 0).overview(domain).status)
        assertEquals(OverviewStatus.PARTIAL, state(1, 5, 1).overview(domain).status)
        assertEquals(OverviewStatus.COMPLETE_PASS, state(5, 5, 5).overview(domain).status)
    }

    @Test fun aRetainedFindingRemainsReviewEvenWhenCurrentCoveragePasses() {
        val issue = SecurityIssue(
            id = "test",
            domain = domain,
            severity = Severity.LOW,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            observedAtMillis = 1234
        )
        val result = state(
            5,
            5,
            5
        ).copy(snapshot = HealthSnapshot(1234, "test", emptyList(), listOf(issue))).overview(domain)
        assertEquals(OverviewStatus.REVIEW, result.status)
        assertEquals(1, result.review)
    }

    @Test fun networkAndAppFactsDoNotAcquireDevicePassPresentation() {
        val initial = state(5, 5, 5)
        val summary = requireNotNull(initial.summary)
        for (other in listOf(SecurityDomain.NETWORK, SecurityDomain.PRIVACY)) {
            val source = initial.copy(
                summary = summary.copy(domains = listOf(DomainCoverage(other, 5, 5, 5, 0)))
            )
            assertEquals(OverviewStatus.PARTIAL, source.overview(other).status)
        }
    }

    @Test fun appTileIncludesTrustCoverageAndRetainedSpecialCapabilityFindings() {
        val issue = SecurityIssue(
            id = "special",
            domain = SecurityDomain.APPLICATION_TRUST,
            severity = Severity.LOW,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            observedAtMillis = 100
        )
        val initial = state(0, 3, 0)
        val source = initial.copy(
            summary = requireNotNull(initial.summary).copy(
                domains = listOf(
                    DomainCoverage(SecurityDomain.PRIVACY, 1, 1, 0, 1),
                    DomainCoverage(SecurityDomain.APPLICATION_TRUST, 0, 2, 0, 0)
                )
            ),
            snapshot = HealthSnapshot(200, "test", emptyList(), listOf(issue))
        )
        val tile = source.overview(SecurityDomain.PRIVACY, SecurityDomain.APPLICATION_TRUST)
        assertEquals(OverviewStatus.REVIEW, tile.status)
        assertEquals(1, tile.assessed)
        assertEquals(3, tile.total)
        assertEquals(1, tile.review)
        val resolved = source.copy(
            summary = requireNotNull(source.summary).copy(
                domains = listOf(DomainCoverage(SecurityDomain.APPLICATION_TRUST, 0, 2, 0, 0))
            ),
            snapshot = source.snapshot?.copy(
                issues = listOf(issue.copy(status = IssueStatus.RESOLVED))
            )
        )
        val resolvedTile = resolved.overview(
            SecurityDomain.PRIVACY,
            SecurityDomain.APPLICATION_TRUST
        )
        assertEquals(OverviewStatus.UNASSESSED, resolvedTile.status)
        assertEquals(0, resolvedTile.review)
    }
}
