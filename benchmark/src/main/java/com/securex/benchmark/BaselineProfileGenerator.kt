package com.securex.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Collect actual ART methods from a release-like app; no handwritten or simulated profile. */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun startup() = rule.collect(
        packageName = APP_PACKAGE,
        includeInStartupProfile = true
    ) {
        pressHome()
        startActivityAndWait()
    }

    @Test
    fun navigation() = rule.collect(
        packageName = APP_PACKAGE,
        includeInStartupProfile = false
    ) {
        pressHome()
        startActivityAndWait()
        primaryNavigation(device)
    }
}
