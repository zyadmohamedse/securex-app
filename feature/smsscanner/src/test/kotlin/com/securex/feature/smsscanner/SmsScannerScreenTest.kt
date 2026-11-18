package com.securex.feature.smsscanner

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import com.securex.core.model.RecommendedAction
import com.securex.core.model.RiskVerdict
import com.securex.core.model.Severity
import com.securex.core.model.SmsAnalysisResult
import com.securex.core.model.SmsLinkCheck
import com.securex.core.model.SmsLinkStatus
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.Verdict
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class SmsScannerScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `deceptive link displays actual host and expandable explanation`() {
        val verdict = RiskVerdict(
            verdict = Verdict.SUSPICIOUS,
            severity = Severity.MEDIUM,
            confidence = Confidence.LOW,
            evidence = listOf(Evidence(EvidenceType.USER_INFO_TRICK, EvidenceSource.RULE)),
            recommendedActions = listOf(RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL),
            engine = EngineInfo(EngineKind.LOCAL_RULES, "url-rules-1"),
            policyVersion = "1.1"
        )
        val url = UrlAnalysisResult(
            analyzedUrl = "https://google.com@example.com",
            verdict = verdict,
            host = "example.com"
        )
        val result = SmsAnalysisResult(
            message = "Visit the link",
            verdict = verdict.copy(evidence = emptyList()),
            links = listOf(SmsLinkCheck(url.analyzedUrl, SmsLinkStatus.ASSESSED, url)),
            omittedLinkCount = 0,
            detectorFailed = false
        )
        compose.setContent {
            SecureXTheme {
                SmsScannerScreen(SmsScannerUiState.Success(result), result.message, false, {
                }, {}, {}, {}, {})
            }
        }
        compose.onNodeWithText("example.com").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Actual destination host").assertExists()
        compose.onNodeWithText("Text before an @ sign").assertDoesNotExist()
        compose.onAllNodesWithText(
            "Open the service from its official app or known address instead of the link."
        )
            .assertCountEquals(2)
        compose.onNodeWithText("Show reasons").performScrollTo().performClick()
        compose.onNodeWithText("Text before an @ sign").assertExists()
    }

    @Test fun `prefilled text waits for Analyze and Clear is a separate action`() {
        var analyses = 0
        var clears = 0
        compose.setContent {
            SecureXTheme {
                SmsScannerScreen(
                    SmsScannerUiState.Idle,
                    "sample message",
                    false,
                    { analyses++ },
                    {},
                    {},
                    { clears++ },
                    {}
                )
            }
        }
        compose.runOnIdle { assertEquals(0, analyses) }
        compose.onNodeWithText("Review message").performScrollTo().performClick()
        compose.onNodeWithText("Clear text and result").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, analyses)
            assertEquals(1, clears)
        }
    }
}
