package com.securex.core.domain.health

import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.SecurityDomain

/** Presentation grouping only. Persisted domains and health policy remain unchanged. */
enum class HealthPresentationCategory { DEVICE, NETWORK }

fun SecurityDomain.presentationCategory(): HealthPresentationCategory = when (this) {
    SecurityDomain.DEVICE_PROTECTION, SecurityDomain.PRIVACY,
    SecurityDomain.APPLICATION_TRUST -> HealthPresentationCategory.DEVICE

    SecurityDomain.NETWORK -> HealthPresentationCategory.NETWORK
}

fun HealthPresentationCategory.checkIds(): List<HealthCheckId> =
    HealthCheckId.entries.filter { it.domain.presentationCategory() == this }
