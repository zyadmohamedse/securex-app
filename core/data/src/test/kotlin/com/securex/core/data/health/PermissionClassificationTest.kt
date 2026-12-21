package com.securex.core.data.health

import com.securex.core.model.PermissionCluster
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionClassificationTest {
    @Test fun missingFlagsAreUnknownUnlessAGroupMemberWasGranted() {
        val names = arrayOf(
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.CAMERA",
            "android.permission.RECORD_AUDIO",
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.CAMERA_EXTRA"
        )
        val flags = intArrayOf(2, 0)
        assertEquals(
            setOf(
                PermissionCluster.CAMERA,
                PermissionCluster.LOCATION,
                PermissionCluster.MICROPHONE
            ),
            requestedClusters(names)
        )
        assertEquals(setOf(PermissionCluster.MICROPHONE), unknownGrantClusters(names, flags))
        assertEquals(setOf(PermissionCluster.LOCATION), grantedClusters(names, flags))
        assertEquals(requestedClusters(names), unknownGrantClusters(names, null))
        assertTrue(requestedClusters(null).isEmpty())
    }

    @Test fun requestedIsNotGrantedAndUnknownNamesDoNotMatchPrefixes() {
        assertEquals(
            setOf(PermissionCluster.CAMERA),
            grantedClusters(
                arrayOf(
                    "android.permission.CAMERA",
                    "android.permission.READ_SMS",
                    "android.permission.CAMERA_EXTRA"
                ),
                intArrayOf(2, 0, 2)
            )
        )
    }

    @Test fun missingFlagsAndNamesAreNotGrants() {
        assertTrue(grantedClusters(null, null).isEmpty())
        assertTrue(grantedClusters(arrayOf("android.permission.CAMERA"), intArrayOf()).isEmpty())
    }

    @Test fun locationScopesAreClusteredWithoutClaimingExactPrecision() {
        assertEquals(
            setOf(PermissionCluster.LOCATION),
            grantedClusters(
                arrayOf(
                    "android.permission.ACCESS_FINE_LOCATION",
                    "android.permission.ACCESS_COARSE_LOCATION"
                ),
                intArrayOf(2, 3)
            )
        )
    }

    @Test fun newerGrantsRemainDistinctAndKeepFlagAlignmentAcrossAndroidVersions() {
        val names = arrayOf(
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.POST_NOTIFICATIONS",
            "android.permission.BLUETOOTH_SCAN",
            "android.permission.READ_CALL_LOG",
            "android.permission.READ_MEDIA_AUDIO",
            "android.permission.READ_MEDIA_VISUAL_USER_SELECTED",
            "android.permission.ACTIVITY_RECOGNITION",
            "android.permission.BODY_SENSORS",
            "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE"
        )
        val flags = IntArray(names.size) { 2 }
        val current = applicablePermissions(names, sdk = 34, target = 34)
        assertEquals(
            setOf(
                PermissionCluster.NOTIFICATIONS,
                PermissionCluster.NEARBY,
                PermissionCluster.CALL_LOG,
                PermissionCluster.AUDIO,
                PermissionCluster.PHOTOS,
                PermissionCluster.ACTIVITY,
                PermissionCluster.SENSORS
            ),
            grantedClusters(current, flags)
        )
        val older = applicablePermissions(names, sdk = 32, target = 32)
        assertEquals(
            setOf(
                PermissionCluster.MEDIA,
                PermissionCluster.NEARBY,
                PermissionCluster.CALL_LOG,
                PermissionCluster.ACTIVITY,
                PermissionCluster.SENSORS
            ),
            grantedClusters(older, flags)
        )
        flags[1] = 0
        assertTrue(PermissionCluster.NOTIFICATIONS !in grantedClusters(current, flags))
        assertEquals(
            setOf(PermissionCluster.NOTIFICATIONS),
            grantedClusters(
                arrayOf("android.permission.POST_NOTIFICATIONS"),
                intArrayOf(2)
            )
        )
    }
}
