package com.securex.core.domain.health

import com.securex.core.model.AppInspection
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.PermissionCluster
import com.securex.core.model.SpecialAccess
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppInspectionPolicyTest {
    @Test fun emptyOrPartialVisibilityNeverPasses() {
        listOf(false, true).forEach { partial ->
            assertTrue(
                AppInspectionPolicy().evaluate(AppInspection(emptyList(), partial))
                    .all { it.outcome == CheckOutcome.NOT_ASSESSED }
            )
        }
    }

    @Test fun observedGrantsAndDeclarationsProduceReviewNotMalwareOrTrust() {
        val app = InspectedApp(
            "example.app",
            setOf(PermissionCluster.CAMERA),
            setOf(SpecialAccess.OVERLAY),
            InstallSourceStatus.REPORTED,
            "example.installer"
        )
        val checks = AppInspectionPolicy().evaluate(AppInspection(listOf(app), false)).associateBy {
            it.id
        }
        assertEquals(
            CheckOutcome.WARNING,
            checks.getValue(HealthCheckId.APP_PERMISSION_GRANTS).outcome
        )
        assertEquals(
            CheckOutcome.WARNING,
            checks.getValue(HealthCheckId.APP_SPECIAL_CAPABILITIES).outcome
        )
        assertEquals(
            CheckOutcome.NOT_ASSESSED,
            checks.getValue(HealthCheckId.APP_INSTALL_SOURCE).outcome
        )
        assertEquals(1L, checks.getValue(HealthCheckId.APP_INSTALL_SOURCE).number)
    }

    @Test fun unknownSourceDoesNotBecomeAMissingTrustFailure() {
        val app = InspectedApp("example.app", emptySet(), emptySet(), InstallSourceStatus.UNKNOWN)
        assertTrue(
            AppInspectionPolicy().evaluate(AppInspection(listOf(app), true))
                .all { it.outcome == CheckOutcome.NOT_ASSESSED && it.number == 0L }
        )
    }

    @Test fun reportedEnabledAccessSupportsReviewEvenWhenDeclarationMetadataIsMissing() {
        val app = InspectedApp(
            packageName = "example.app",
            grantedClusters = emptySet(),
            declaredSpecialAccess = emptySet(),
            installSource = InstallSourceStatus.UNKNOWN,
            reportedEnabledSpecialAccess = setOf(SpecialAccess.DEVICE_ADMIN)
        )
        val check = AppInspectionPolicy().evaluate(AppInspection(listOf(app), true))
            .first { it.id == HealthCheckId.APP_SPECIAL_CAPABILITIES }
        assertEquals(CheckOutcome.WARNING, check.outcome)
        assertEquals(1L, check.number)
    }
}
