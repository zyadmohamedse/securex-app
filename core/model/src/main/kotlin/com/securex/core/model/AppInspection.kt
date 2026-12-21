package com.securex.core.model

/** Transient observations only. Never write these identities to health storage or logs. */
enum class PermissionCluster {
    CAMERA,
    MICROPHONE,
    LOCATION,
    CONTACTS,
    CALENDAR,
    MESSAGES,
    PHONE,
    MEDIA,
    NOTIFICATIONS,
    NEARBY,
    CALL_LOG,
    ACTIVITY,
    SENSORS,
    PHOTOS,
    AUDIO
}
enum class SpecialAccess {
    ACCESSIBILITY,
    OVERLAY,
    DEVICE_ADMIN,
    NOTIFICATION_LISTENER,
    INSTALL_UNKNOWN_APPS
}
enum class InstallSourceStatus { REPORTED, UNKNOWN, UNSUPPORTED }

data class InspectedApp(
    val packageName: String,
    val grantedClusters: Set<PermissionCluster>,
    val declaredSpecialAccess: Set<SpecialAccess>,
    val installSource: InstallSourceStatus,
    val installerPackageName: String? = null,
    val firstInstallTimeMillis: Long? = null,
    /** Positive OS observations only. Absence never means disabled. */
    val reportedEnabledSpecialAccess: Set<SpecialAccess> = emptySet(),
    /** Transient OS label, never persisted; package identity remains the action target. */
    val displayName: String? = null,
    /** Session-only manifest observations. Only grantedClusters contributes grants. */
    val requestedClusters: Set<PermissionCluster> = emptySet(),
    val unknownGrantClusters: Set<PermissionCluster> = emptySet(),
    /** Positive observation for a non-system package other than SecureX. */
    val reportedDebuggableBuild: Boolean = false
)

data class AppInspection(
    val apps: List<InspectedApp>,
    val incomplete: Boolean,
    val observedAtMillis: Long? = null
)
