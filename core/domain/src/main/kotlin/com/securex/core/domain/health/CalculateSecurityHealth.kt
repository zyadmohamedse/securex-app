package com.securex.core.domain.health

import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.DomainCoverage
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthSummary
import com.securex.core.model.health.SecurityDomain
import javax.inject.Inject

/** Versioned coverage: count observed outcomes; no invented global risk grade. */
class CalculateSecurityHealth @Inject constructor() {
    operator fun invoke(snapshot: HealthSnapshot?): HealthSummary? {
        if (snapshot == null) return null
        val byId = snapshot.uniqueReadings()
        val domains = SecurityDomain.entries.map { domain ->
            val ids = HealthCheckId.entries.filter { it.domain == domain }
            val outcomes = ids.map { id ->
                val check = byId[id]
                if (check?.availability == CapabilityAvailability.AVAILABLE ||
                    check?.availability == CapabilityAvailability.LIMITED
                ) {
                    check.outcome
                } else {
                    CheckOutcome.NOT_ASSESSED
                }
            }
            DomainCoverage(
                domain = domain,
                assessed = outcomes.count { it.isAssessed },
                total = ids.size,
                passed = outcomes.count { it == CheckOutcome.PASS },
                review = outcomes.count { it == CheckOutcome.FAIL || it == CheckOutcome.WARNING }
            )
        }
        return HealthSummary(
            domains = domains,
            assessed = domains.sumOf { it.assessed },
            total = domains.sumOf { it.total },
            passed = domains.sumOf { it.passed },
            review = domains.sumOf { it.review },
            unassessed = domains.sumOf { it.total - it.assessed },
            policyVersion = RunSecurityHealthRefresh.POLICY_VERSION,
            actions = ProjectHealthActions()(snapshot)
        )
    }
}

internal val CheckOutcome.isAssessed: Boolean
    get() = this == CheckOutcome.PASS || this == CheckOutcome.WARNING || this == CheckOutcome.FAIL
