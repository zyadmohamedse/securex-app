package com.securex.feature.home

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.Severity
import com.securex.core.model.health.DomainCoverage
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthSummary
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.model.health.SecurityIssue
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthUiState
import kotlinx.coroutines.test.runTest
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

    @Test fun aRetainedFindingRequiresRecheckWithoutCountingAFreshAction() = runTest {
        val fixture = GraduationHealthFixture()
        fixture.scan(lock = false)
        val saved = fixture.scan(lock = null)
        val state = HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false)
        assertEquals(OverviewStatus.PARTIAL, state.overview(domain).status)
        assertEquals(0, state.overview(domain).review)
        assertEquals(false, state.homeAssessment().deviceFinding?.reconfirmed)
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

    @Test fun legacyAppWarningDoesNotBecomeAnAction() {
        val id = HealthCheckId.APP_SPECIAL_CAPABILITIES
        val issue = SecurityIssue(
            id = id.name,
            domain = id.domain,
            severity = Severity.LOW,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            checkId = id,
            observedAtMillis = 100
        )
        val saved = HealthSnapshot(200, "health-coverage-4", emptyList(), listOf(issue))
        val source = HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false)
        val tile = source.overview(SecurityDomain.PRIVACY, SecurityDomain.APPLICATION_TRUST)
        assertEquals(0, tile.review)
        assertEquals(3, tile.total)
        assertEquals(OverviewStatus.UNASSESSED, tile.status)
        assertEquals(issue, source.assessment?.legacy?.single()?.issue)
    }
}
