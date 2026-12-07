package com.securex.feature.urlscanner

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.RecommendedAction
import com.securex.core.model.RiskVerdict
import com.securex.core.model.Severity
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.UrlReputation
import com.securex.core.model.UrlReputationStatus
import com.securex.core.model.Verdict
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
        compose.onNodeWithText("Check link").performClick()
        compose.runOnIdle { assertEquals(1, analyses) }
    }

    @Test fun expandedLinkDetailsDescribeTheLocalPartOfACompletedOnlineCheck() {
        val result = UrlAnalysisResult(
            analyzedUrl = "https://example.com/",
            verdict = RiskVerdict(
                verdict = Verdict.PHISHING,
                severity = Severity.HIGH,
                confidence = Confidence.HIGH,
                evidence = emptyList(),
                recommendedActions = listOf(RecommendedAction.DO_NOT_OPEN),
                engine = EngineInfo(EngineKind.ON_DEVICE_MODEL, "test"),
                policyVersion = "test"
            ),
            host = "example.com",
            reputation = UrlReputation(UrlReputationStatus.MATCH)
        )
        compose.setContent {
            SecureXTheme {
                UrlScannerScreen(UrlScannerUiState.Success(result), result.analyzedUrl, false, {
                }, {}, {}, {}, {})
            }
        }
        compose.onNodeWithText("The reputation check found a match.").assertExists()
        compose.onNodeWithText("Check details").performScrollTo().performClick()
        compose.onNodeWithText("The on-device check covers the link address only.").assertExists()
        compose.onNodeWithText(
            "online reputation were not checked",
            substring = true
        ).assertDoesNotExist()
    }
}
