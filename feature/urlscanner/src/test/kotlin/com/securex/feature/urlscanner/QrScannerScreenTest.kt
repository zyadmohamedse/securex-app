package com.securex.feature.urlscanner

import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class QrScannerScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun deniedCameraOffersExplicitPermissionSettingsAndManualFallback() {
        var allowed = 0
        var settings = 0
        var manual = 0
        compose.setContent {
            SecureXTheme {
                QrScannerScreen(
                    granted = false,
                    failed = false,
                    onAllow = { allowed++ },
                    onSettings = { settings++ },
                    onRetry = {},
                    onBack = { manual++ },
                    preview = { Text("synthetic preview") },
                    settingsFailed = true
                )
            }
        }
        compose.onNodeWithText("synthetic preview").assertDoesNotExist()
        compose.onNodeWithText(
            "Could not open settings. Open the device Settings app manually."
        ).assertExists()
        compose.onNodeWithText("Allow camera").performScrollTo().performClick()
        compose.onNodeWithText("Open camera settings").performScrollTo().performClick()
        compose.onNodeWithText("Return to link input").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf(1, 1, 1), listOf(allowed, settings, manual)) }
    }
}
