package com.securex.core.domain.health

import com.securex.core.model.AppInspection
import com.securex.core.model.InspectedApp
import com.securex.core.model.SpecialAccess

/** Positive observations for an optional review. Never a verdict or a saved issue. */
data class AppSecurityReview(val app: InspectedApp, val access: List<SpecialAccess>)

private val reviewable = listOf(
    SpecialAccess.ACCESSIBILITY,
    SpecialAccess.NOTIFICATION_LISTENER,
    SpecialAccess.DEVICE_ADMIN
)

fun AppInspection.securityReviews(): List<AppSecurityReview> = apps.mapNotNull { app ->
    val access = reviewable.filter { it in app.reportedEnabledSpecialAccess }
    if (access.isEmpty() && !app.reportedDebuggableBuild) null else AppSecurityReview(app, access)
}.sortedByDescending { it.access.size + if (it.app.reportedDebuggableBuild) 1 else 0 }
