package com.securex.core.ui.health

import com.securex.core.model.health.SecurityDomain

enum class NetworkCheckup { NOT_CHECKED, INCOMPLETE, REVIEW, OK }

/** Shared presentation of the recorded basic checks, independent of optional diagnostics. */
fun HealthUiState.networkCheckup(): NetworkCheckup {
    if (snapshot == null) return NetworkCheckup.NOT_CHECKED
    val saved = assessmentFor(SecurityDomain.NETWORK) ?: return NetworkCheckup.INCOMPLETE
    return when {
        saved.findings.isNotEmpty() -> NetworkCheckup.REVIEW
        failed || busy || loading -> NetworkCheckup.INCOMPLETE
        saved.visible.isNotEmpty() || saved.decisionGaps.isNotEmpty() -> NetworkCheckup.INCOMPLETE
        else -> NetworkCheckup.OK
    }
}
