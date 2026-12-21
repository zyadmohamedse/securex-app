package com.securex.core.data.health

import com.securex.core.model.health.HealthCheckId
import org.junit.Assert.assertEquals
import org.junit.Test

/** Existing strings are a storage contract. Additions/renames require compatibility review. */
class StoredCodeCompatibilityTest {
    @Test fun recordedCheckIdsKeepTheirStoredDomainMeaning() {
        val expected = mapOf(
            "SECURE_LOCK" to "DEVICE_PROTECTION",
            "ANDROID_VERSION" to "DEVICE_PROTECTION",
            "PATCH_AGE" to "DEVICE_PROTECTION",
            "DEVELOPER_OPTIONS" to "DEVICE_PROTECTION",
            "USB_DEBUGGING" to "DEVICE_PROTECTION",
            "WIFI_SECURITY" to "NETWORK",
            "CAPTIVE_PORTAL" to "NETWORK",
            "VALIDATED_CONNECTIVITY" to "NETWORK",
            "VPN_STATE" to "NETWORK",
            "PRIVATE_DNS" to "NETWORK",
            "APP_PERMISSION_GRANTS" to "PRIVACY",
            "APP_SPECIAL_CAPABILITIES" to "APPLICATION_TRUST",
            "APP_INSTALL_SOURCE" to "APPLICATION_TRUST",
            "NETWORK_PROXY" to "NETWORK",
            "STORAGE_ENCRYPTION" to "DEVICE_PROTECTION"
        )
        assertEquals(expected, HealthCheckId.entries.associate { it.name to it.domain.name })
    }

    @Test fun persistedCodesRemainCompatibleWithV1AndV2Rows() {
        assertEquals(
            listOf(
                "SECURE_LOCK",
                "ANDROID_VERSION",
                "PATCH_AGE",
                "DEVELOPER_OPTIONS",
                "USB_DEBUGGING",
                "WIFI_SECURITY",
                "CAPTIVE_PORTAL",
                "VALIDATED_CONNECTIVITY",
                "VPN_STATE",
                "PRIVATE_DNS",
                "APP_PERMISSION_GRANTS",
                "APP_SPECIAL_CAPABILITIES",
                "APP_INSTALL_SOURCE",
                "NETWORK_PROXY",
                "STORAGE_ENCRYPTION"
            ),
            com.securex.core.model.health.HealthCheckId.entries.map {
                it.name
            }
        )
        assertEquals(
            listOf(
                "ENABLED",
                "DISABLED",
                "INFORMATION",
                "UNKNOWN",
                "READ_ERROR",
                "NO_CONNECTION",
                "WIFI_OPEN",
                "WIFI_WEP",
                "WIFI_PERSONAL",
                "WIFI_ENTERPRISE",
                "WIFI_WPA3",
                "WIFI_ENHANCED_OPEN",
                "OBSERVED_COUNT"
            ),
            com.securex.core.model.health.HealthObservation.entries.map {
                it.name
            }
        )
        assertEquals(
            listOf(
                "SECURITY_SETTINGS",
                "SYSTEM_SETTINGS",
                "DEVELOPER_SETTINGS",
                "NETWORK_SETTINGS"
            ),
            com.securex.core.model.health.HealthAction.entries.map {
                it.name
            }
        )
        assertEquals(
            listOf("FINDING_OPENED", "FINDING_CLEARED", "CHECK_CHANGED"),
            com.securex.core.model.health.HealthChange.entries.map {
                it.name
            }
        )
        assertEquals(
            listOf("AVAILABLE", "LIMITED", "PERMISSION_REQUIRED", "UNAVAILABLE", "UNSUPPORTED"),
            com.securex.core.model.health.CapabilityAvailability.entries.map {
                it.name
            }
        )
        assertEquals(
            listOf("PASS", "WARNING", "FAIL", "NOT_APPLICABLE", "NOT_ASSESSED"),
            com.securex.core.model.health.CheckOutcome.entries.map {
                it.name
            }
        )
        assertEquals(
            listOf("OPEN", "RESOLVED", "DISMISSED"),
            com.securex.core.model.health.IssueStatus.entries.map {
                it.name
            }
        )
        assertEquals(
            listOf("NO_SIGNIFICANT_RISK", "SUSPICIOUS", "PHISHING", "UNCERTAIN"),
            com.securex.core.model.Verdict.entries.map {
                it.name
            }
        )
        assertEquals(
            listOf("LOW", "MEDIUM", "HIGH"),
            com.securex.core.model.Confidence.entries.map {
                it.name
            }
        )
        assertEquals(
            listOf("NONE", "LOW", "MEDIUM", "HIGH", "CRITICAL"),
            com.securex.core.model.Severity.entries.map {
                it.name
            }
        )
        assertEquals(
            listOf("DEVELOPMENT_STUB", "ON_DEVICE_MODEL", "LOCAL_RULES", "UNAVAILABLE"),
            com.securex.core.model.EngineKind.entries.map {
                it.name
            }
        )
    }
}
