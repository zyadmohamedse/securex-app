package com.securex.core.ui.health

import com.securex.core.model.Severity
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.model.health.SecurityIssue
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthReviewProjectionTest {
    @Test fun retainedOpenFindingsCountWithoutTurningUnknownCoverageIntoPasses() {
        val old = SecurityIssue(
            id = "old",
            domain = SecurityDomain.NETWORK,
            severity = Severity.LOW,
            evidence = emptyList(),
            status = IssueStatus.OPEN,
            observedAtMillis = 100
        )
        val state = HealthUiState(
            loading = false,
            snapshot = HealthSnapshot(
                200,
                "test",
                emptyList(),
                listOf(
                    old,
                    old.copy(id = "current", observedAtMillis = 200),
                    old.copy(id = "resolved", status = IssueStatus.RESOLVED)
                )
            )
        )
        assertEquals(2, state.reviewCount())
        assertEquals(2, state.reviewCount(SecurityDomain.NETWORK))
        assertEquals(0, state.reviewCount(SecurityDomain.PRIVACY))
        assertEquals(1, state.retainedReviewCount())
        assertEquals(1, state.retainedReviewCount(SecurityDomain.NETWORK))
        assertEquals(0, state.retainedReviewCount(SecurityDomain.PRIVACY))
        assertEquals(null, state.summary)
    }
}
