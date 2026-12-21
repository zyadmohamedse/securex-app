package com.securex.core.data.health

import android.content.pm.PackageInfo
import com.securex.core.model.PermissionCluster

/** Explicit allowlist: requested permissions are not grants. No name-prefix risk inference. */
internal fun grantedClusters(names: Array<String>?, flags: IntArray?): Set<PermissionCluster> =
    names.orEmpty().mapIndexedNotNull { index, name ->
        if (((flags?.getOrNull(index) ?: 0) and PackageInfo.REQUESTED_PERMISSION_GRANTED) ==
            0
        ) {
            null
        } else {
            clusters[name]
        }
    }.toSet()

internal fun requestedClusters(names: Array<String>?): Set<PermissionCluster> =
    names.orEmpty().mapNotNull { clusters[it] }.toSet()

/** An observed grant wins when a different member of the same group lacks flags. */
internal fun unknownGrantClusters(names: Array<String>?, flags: IntArray?): Set<PermissionCluster> =
    names.orEmpty().mapIndexedNotNull { index, name ->
        if (flags?.getOrNull(index) == null) clusters[name] else null
    }.toSet() - grantedClusters(names, flags)

private val clusters = mapOf(
    "android.permission.CAMERA" to PermissionCluster.CAMERA,
    "android.permission.RECORD_AUDIO" to PermissionCluster.MICROPHONE,
    "android.permission.ACCESS_COARSE_LOCATION" to PermissionCluster.LOCATION,
    "android.permission.ACCESS_FINE_LOCATION" to PermissionCluster.LOCATION,
    "android.permission.ACCESS_BACKGROUND_LOCATION" to PermissionCluster.LOCATION,
    "android.permission.READ_CONTACTS" to PermissionCluster.CONTACTS,
    "android.permission.WRITE_CONTACTS" to PermissionCluster.CONTACTS,
    "android.permission.READ_CALENDAR" to PermissionCluster.CALENDAR,
    "android.permission.WRITE_CALENDAR" to PermissionCluster.CALENDAR,
    "android.permission.READ_SMS" to PermissionCluster.MESSAGES,
    "android.permission.RECEIVE_SMS" to PermissionCluster.MESSAGES,
    "android.permission.SEND_SMS" to PermissionCluster.MESSAGES,
    "android.permission.READ_PHONE_STATE" to PermissionCluster.PHONE,
    "android.permission.CALL_PHONE" to PermissionCluster.PHONE,
    "android.permission.READ_EXTERNAL_STORAGE" to PermissionCluster.MEDIA,
    "android.permission.READ_PHONE_NUMBERS" to PermissionCluster.PHONE,
    "android.permission.ANSWER_PHONE_CALLS" to PermissionCluster.PHONE,
    "com.android.voicemail.permission.ADD_VOICEMAIL" to PermissionCluster.PHONE,
    "android.permission.USE_SIP" to PermissionCluster.PHONE,
    "android.permission.ACCEPT_HANDOVER" to PermissionCluster.PHONE,
    "android.permission.RECEIVE_MMS" to PermissionCluster.MESSAGES,
    "android.permission.RECEIVE_WAP_PUSH" to PermissionCluster.MESSAGES,
    "android.permission.GET_ACCOUNTS" to PermissionCluster.CONTACTS,
    "android.permission.WRITE_EXTERNAL_STORAGE" to PermissionCluster.MEDIA,
    "android.permission.POST_NOTIFICATIONS" to PermissionCluster.NOTIFICATIONS,
    "android.permission.BLUETOOTH_CONNECT" to PermissionCluster.NEARBY,
    "android.permission.BLUETOOTH_ADVERTISE" to PermissionCluster.NEARBY,
    "android.permission.BLUETOOTH_SCAN" to PermissionCluster.NEARBY,
    "android.permission.NEARBY_WIFI_DEVICES" to PermissionCluster.NEARBY,
    "android.permission.UWB_RANGING" to PermissionCluster.NEARBY,
    "android.permission.READ_CALL_LOG" to PermissionCluster.CALL_LOG,
    "android.permission.WRITE_CALL_LOG" to PermissionCluster.CALL_LOG,
    "android.permission.PROCESS_OUTGOING_CALLS" to PermissionCluster.CALL_LOG,
    "android.permission.ACTIVITY_RECOGNITION" to PermissionCluster.ACTIVITY,
    "android.permission.BODY_SENSORS" to PermissionCluster.SENSORS,
    "android.permission.BODY_SENSORS_BACKGROUND" to PermissionCluster.SENSORS,
    "android.permission.READ_MEDIA_IMAGES" to PermissionCluster.PHOTOS,
    "android.permission.READ_MEDIA_VIDEO" to PermissionCluster.PHOTOS,
    "android.permission.READ_MEDIA_VISUAL_USER_SELECTED" to PermissionCluster.PHOTOS,
    "android.permission.READ_MEDIA_AUDIO" to PermissionCluster.AUDIO
)

// Keep indices aligned with requestedPermissionsFlags while excluding obsolete grants.
internal fun applicablePermissions(names: Array<String>?, sdk: Int, target: Int): Array<String>? =
    names?.map { name ->
        val supported = when (name) {
            "android.permission.POST_NOTIFICATIONS",
            "android.permission.READ_MEDIA_IMAGES",
            "android.permission.READ_MEDIA_VIDEO",
            "android.permission.READ_MEDIA_AUDIO",
            "android.permission.NEARBY_WIFI_DEVICES" -> sdk >= 33

            "android.permission.READ_MEDIA_VISUAL_USER_SELECTED" -> sdk >= 34

            "android.permission.WRITE_EXTERNAL_STORAGE" -> sdk < 30 || target < 30

            "android.permission.READ_EXTERNAL_STORAGE" -> sdk < 33 || target < 33

            else -> true
        }
        if (supported) name else ""
    }?.toTypedArray()
