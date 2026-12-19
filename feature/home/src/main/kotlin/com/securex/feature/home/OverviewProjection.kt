package com.securex.feature.home

import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.health.HealthUiState

internal enum class OverviewStatus { UNASSESSED, PARTIAL, COMPLETE_PASS, REVIEW, OPTIONAL, HELP }

internal data class OverviewProjection(
    val status: OverviewStatus,
    val assessed: Int,
    val total: Int,
    val review: Int
)

/** Presentation of existing coverage only; no score, risk-policy change or new persisted truth. */
internal fun HealthUiState.overview(vararg domains: SecurityDomain): OverviewProjection {
    val coverage = summary?.domains.orEmpty().filter { it.domain in domains }
    val section = assessment?.forDomains(domains.toSet())
    val assessed = section?.assessed?.size ?: coverage.sumOf { it.assessed }
    val total = coverage.sumOf { it.total }
    val review = section?.findings?.size ?: 0
    val passed = coverage.sumOf { it.passed }
    val status = when {
        review > 0 -> OverviewStatus.REVIEW

        section?.previous?.isNotEmpty() == true -> OverviewStatus.PARTIAL

        section?.decisionGaps?.isEmpty() == true && section.reviews.isNotEmpty() ->
            OverviewStatus.OPTIONAL

        section?.decisionGaps?.isEmpty() == true && section.connectionHelp.isNotEmpty() ->
            OverviewStatus.HELP

        section?.visible?.isNotEmpty() == true -> OverviewStatus.PARTIAL

        assessed == 0 -> OverviewStatus.UNASSESSED

        SecurityDomain.DEVICE_PROTECTION in domains &&
            section?.decisionGaps?.isEmpty() == true ->
            OverviewStatus.COMPLETE_PASS

        snapshot == null && SecurityDomain.DEVICE_PROTECTION in domains &&
            passed == total && assessed == total -> OverviewStatus.COMPLETE_PASS

        else -> OverviewStatus.PARTIAL
    }
    return OverviewProjection(status, assessed, total, review)
}
