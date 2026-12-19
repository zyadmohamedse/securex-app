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
    "android.permission.READ_CALL_LOG" to PermissionCluster.PHONE,
    "android.permission.CALL_PHONE" to PermissionCluster.PHONE,
    "android.permission.READ_EXTERNAL_STORAGE" to PermissionCluster.MEDIA,
    "android.permission.READ_MEDIA_IMAGES" to PermissionCluster.MEDIA,
    "android.permission.READ_MEDIA_VIDEO" to PermissionCluster.MEDIA,
    "android.permission.READ_MEDIA_AUDIO" to PermissionCluster.MEDIA,
    "android.permission.READ_MEDIA_VISUAL_USER_SELECTED" to PermissionCluster.MEDIA
)
