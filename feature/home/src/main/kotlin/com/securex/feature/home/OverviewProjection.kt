package com.securex.feature.home

import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.health.HealthUiState

internal enum class OverviewStatus { UNASSESSED, PARTIAL, COMPLETE_PASS, REVIEW }

internal data class OverviewProjection(
    val status: OverviewStatus,
    val assessed: Int,
    val total: Int,
    val review: Int
)

/** Presentation of existing coverage only; no score, risk-policy change or new persisted truth. */
internal fun HealthUiState.overview(vararg domains: SecurityDomain): OverviewProjection {
    val coverage = summary?.domains.orEmpty().filter { it.domain in domains }
    val assessed = coverage.sumOf { it.assessed }
    val total = coverage.sumOf { it.total }
    val passed = coverage.sumOf { it.passed }
    val retained =
        snapshot?.issues?.count { it.domain in domains && it.status == IssueStatus.OPEN } ?: 0
    val review = maxOf(coverage.sumOf { it.review }, retained)
    val status = when {
        review > 0 -> OverviewStatus.REVIEW

        assessed == 0 -> OverviewStatus.UNASSESSED

        SecurityDomain.DEVICE_PROTECTION in domains &&
            assessed == total && passed == total ->
            OverviewStatus.COMPLETE_PASS

        else -> OverviewStatus.PARTIAL
    }
    return OverviewProjection(status, assessed, total, review)
}
