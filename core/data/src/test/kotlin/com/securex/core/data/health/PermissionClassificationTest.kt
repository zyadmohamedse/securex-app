package com.securex.core.data.health

import com.securex.core.model.PermissionCluster
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionClassificationTest {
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
}
