package com.securex.feature.urlscanner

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
class UrlScannerScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun decodedDestinationIsLabeledAndWaitsForExplicitAnalysis() {
        var analyses = 0
        compose.setContent {
            SecureXTheme {
                UrlScannerScreen(
                    UrlScannerUiState.Decoded("example.com"),
                    "https://trusted.example@example.com/account",
                    false,
                    { analyses++ },
                    {},
                    {},
                    {},
                    {}
                )
            }
        }
        compose.onNodeWithText("Actual destination host").assertExists()
        compose.onNodeWithText("example.com").assertExists()
        compose.runOnIdle { assertEquals(0, analyses) }
        compose.onNodeWithText("Check link").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, analyses) }
    }
}
