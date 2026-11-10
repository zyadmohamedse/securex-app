package com.securex.applock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LockRecreationTest {
    @Test fun onlyAnActiveMatchingEnforcementTargetCanSurviveConfigurationRecreation() {
        assertEquals(
            "org.example.synthetic",
            configurationLockTarget(
                true,
                false,
                true,
                "org.example.synthetic",
                "org.example.synthetic"
            )
        )
        for (arguments in listOf(
            Triple(false, false, true),
            Triple(true, true, true),
            Triple(true, false, false)
        )) {
            assertNull(
                configurationLockTarget(
                    arguments.first,
                    arguments.second,
                    arguments.third,
                    "org.example.synthetic",
                    "org.example.synthetic"
                )
            )
        }
        assertNull(configurationLockTarget(true, false, true, "org.example.old", "org.example.new"))
        assertNull(configurationLockTarget(true, false, true, "org.example.synthetic", null))
        assertNull(configurationLockTarget(true, false, true, null, null))
    }
}
