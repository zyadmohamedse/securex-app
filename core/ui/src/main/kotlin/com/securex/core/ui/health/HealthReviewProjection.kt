package com.securex.core.ui.health

import com.securex.core.model.health.HealthActions
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R

fun HealthUiState.assessmentFor(domain: SecurityDomain?): HealthActions? =
    if (domain == null) assessment else assessment?.forDomains(setOf(domain))

fun HealthUiState.reviewCount(domain: SecurityDomain? = null): Int =
    assessmentFor(domain)?.findings?.size ?: 0

fun HealthUiState.retainedReviewCount(domain: SecurityDomain? = null): Int =
    assessmentFor(domain)?.visible?.count { !it.reconfirmed } ?: 0

val HealthUiState.failureMessageRes: Int get() = when {
    readFailed && writeFailed -> R.string.health_read_and_save_failed
    writeFailed -> R.string.health_save_failed
    else -> R.string.health_read_failed
}
