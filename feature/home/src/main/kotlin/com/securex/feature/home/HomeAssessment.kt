package com.securex.feature.home

import com.securex.core.domain.health.HealthActionItem
import com.securex.core.domain.health.ProjectHealthActions
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.reviewCount

internal enum class HomeAssessmentStatus {
    FIRST_CHECK,
    LOADING,
    CHECKING,
    UNAVAILABLE,
    REVIEW,
    UNASSESSED,
    NO_FINDINGS
}

internal data class HomeAssessment(
    val status: HomeAssessmentStatus,
    val finding: HealthActionItem?,
    val deviceFinding: HealthActionItem?,
    val networkFinding: HealthActionItem?
)

private val projectHealthActions = ProjectHealthActions()

/** Projects the same recorded findings as the review screen, in its existing priority order. */
internal fun HealthUiState.homeAssessment(): HomeAssessment {
    val findings = snapshot?.let { projectHealthActions(it).findings }.orEmpty()
    val review = reviewCount()
    val status = when {
        busy -> HomeAssessmentStatus.CHECKING
        loading -> HomeAssessmentStatus.LOADING
        snapshot == null && failed -> HomeAssessmentStatus.UNAVAILABLE
        snapshot == null -> HomeAssessmentStatus.FIRST_CHECK
        review > 0 -> HomeAssessmentStatus.REVIEW
        (summary?.assessed ?: 0) == 0 -> HomeAssessmentStatus.UNASSESSED
        else -> HomeAssessmentStatus.NO_FINDINGS
    }
    return HomeAssessment(
        status = status,
        finding = findings.firstOrNull(),
        deviceFinding = findings.firstOrNull { it.issue.domain != SecurityDomain.NETWORK },
        networkFinding = findings.firstOrNull { it.issue.domain == SecurityDomain.NETWORK }
    )
}
