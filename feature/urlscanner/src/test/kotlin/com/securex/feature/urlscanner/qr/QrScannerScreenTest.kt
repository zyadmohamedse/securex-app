package com.securex.feature.urlscanner.qr

import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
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

    @Test fun revocationRemovesTheViewfinderAndExposesSettings() {
        val granted = mutableStateOf(true)
        compose.setContent {
            SecureXTheme {
                QrScannerScreen(
                    granted = granted.value,
                    failed = false,
                    onAllow = {},
                    onSettings = {},
                    onRetry = {},
                    onBack = {},
                    preview = { Text("synthetic preview") },
                    permissionRequested = true
                )
            }
        }
        compose.onNodeWithText("synthetic preview").assertExists()
        compose.onNodeWithText("Open camera settings").assertDoesNotExist()
        compose.runOnIdle { granted.value = false }
        compose.onNodeWithText("synthetic preview").assertDoesNotExist()
        compose.onNodeWithText("Camera access is off").assertExists()
        compose.onNodeWithText("Open camera settings").performScrollTo()
        compose.onNodeWithText("Enter a link manually").performScrollTo()
    }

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
        compose.onNodeWithText("Allow camera").performClick()
        compose.onNodeWithText("Open camera settings").performScrollTo().performClick()
        compose.onNodeWithText("Enter a link manually").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf(1, 1, 1), listOf(allowed, settings, manual)) }
    }
}
