package com.securex.core.model.health

/** Stable codes, not user-facing copy or raw platform objects. */
enum class HealthCheckId(val domain: SecurityDomain) {
    SECURE_LOCK(SecurityDomain.DEVICE_PROTECTION),
    ANDROID_VERSION(SecurityDomain.DEVICE_PROTECTION),
    PATCH_AGE(SecurityDomain.DEVICE_PROTECTION),
    DEVELOPER_OPTIONS(SecurityDomain.DEVICE_PROTECTION),
    USB_DEBUGGING(SecurityDomain.DEVICE_PROTECTION),
    WIFI_SECURITY(SecurityDomain.NETWORK),
    CAPTIVE_PORTAL(SecurityDomain.NETWORK),
    VALIDATED_CONNECTIVITY(SecurityDomain.NETWORK),
    VPN_STATE(SecurityDomain.NETWORK),
    PRIVATE_DNS(SecurityDomain.NETWORK),
    APP_PERMISSION_GRANTS(SecurityDomain.PRIVACY),
    APP_SPECIAL_CAPABILITIES(SecurityDomain.APPLICATION_TRUST),
    APP_INSTALL_SOURCE(SecurityDomain.APPLICATION_TRUST),
    NETWORK_PROXY(SecurityDomain.NETWORK),
    STORAGE_ENCRYPTION(SecurityDomain.DEVICE_PROTECTION)
}

enum class HealthObservation {
    ENABLED,
    DISABLED,
    INFORMATION,
    UNKNOWN,
    READ_ERROR,
    NO_CONNECTION,
    WIFI_OPEN,
    WIFI_WEP,
    WIFI_PERSONAL,
    WIFI_ENTERPRISE,
    WIFI_WPA3,
    WIFI_ENHANCED_OPEN,
    OBSERVED_COUNT
}
enum class HealthAction { SECURITY_SETTINGS, SYSTEM_SETTINGS, DEVELOPER_SETTINGS, NETWORK_SETTINGS }

enum class WifiSecurityType { UNKNOWN, OPEN, WEP, PERSONAL, ENTERPRISE, WPA3, ENHANCED_OPEN }

data class HealthCheck(
    val id: HealthCheckId,
    val availability: CapabilityAvailability,
    val outcome: CheckOutcome,
    val observation: HealthObservation,
    val number: Long? = null
)

/** Latest assessment; coded timeline changes are separate. No inventories or network identifiers. */
data class HealthSnapshot(
    val checkedAtMillis: Long,
    val policyVersion: String,
    val checks: List<HealthCheck>,
    val issues: List<SecurityIssue>
)

data class DomainCoverage(
    val domain: SecurityDomain,
    val assessed: Int,
    val total: Int,
    val passed: Int,
    val review: Int
)

data class HealthSummary(
    val domains: List<DomainCoverage>,
    val assessed: Int,
    val total: Int,
    val passed: Int,
    val review: Int,
    val unassessed: Int,
    val policyVersion: String,
    val actions: HealthActions? = null
)
