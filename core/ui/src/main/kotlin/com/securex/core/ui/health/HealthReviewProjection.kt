package com.securex.core.ui.health

import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R

/** Display existing open findings, including retained observations; never change health policy. */
fun HealthUiState.reviewCount(domain: SecurityDomain? = null): Int {
    val current = if (domain == null) {
        summary?.review
    } else {
        summary?.domains?.firstOrNull { it.domain == domain }?.review
    }
    val open = snapshot?.issues.orEmpty().count {
        it.status == IssueStatus.OPEN && (domain == null || it.domain == domain)
    }
    return maxOf(current ?: 0, open)
}

fun HealthUiState.retainedReviewCount(domain: SecurityDomain? = null): Int =
    snapshot?.let { saved ->
        saved.issues.count {
            it.status == IssueStatus.OPEN && it.observedAtMillis != saved.checkedAtMillis &&
                (domain == null || it.domain == domain)
        }
    } ?: 0

val HealthUiState.failureMessageRes: Int get() = when {
    readFailed && writeFailed -> R.string.health_read_and_save_failed
    writeFailed -> R.string.health_save_failed
    else -> R.string.health_read_failed
}
