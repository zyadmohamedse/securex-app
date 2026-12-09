package com.securex.feature.smsscanner

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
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
        val state = mutableStateOf(SmsScannerUiState.Success(result))
        compose.setContent {
            SecureXTheme {
                SmsScannerScreen(
                    state.value, result.message, false, {}, {}, {}, {},
                    onBack = { state.value = state.value.copy(selectedLink = null) },
                    onSelectLink = { state.value = state.value.copy(selectedLink = it) }
                )
            }
        }
        compose.onNodeWithText("Verify before acting").assertIsDisplayed()
        compose.onNodeWithText("example.com").performScrollTo().performClick()
        compose.onNodeWithText("example.com").assertIsDisplayed()
        compose.onNodeWithText("Text before an @ sign").assertDoesNotExist()
        compose.onNodeWithText(
            "Open the official app to verify the request."
        ).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Link details").performScrollTo().performClick()
        compose.onNodeWithText("Text before an @ sign").assertExists()
        compose.onNodeWithText("Return to message").performClick()
        compose.onNodeWithText("Message result").assertIsDisplayed()
        compose.onNodeWithText("Clear text and result").assertIsDisplayed()
    }

    @Test fun `inconclusive message shows English verification guidance`() {
        showUncertainResult()
        compose.onNodeWithText("Verify before acting").assertIsDisplayed()
        compose.onNodeWithText(
            "There is not enough evidence for a reliable conclusion."
        ).assertIsDisplayed()
        compose.onNodeWithText(
            "Open the official app to verify the request."
        ).performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(sdk = [28], qualifiers = "ar-ldrtl", application = android.app.Application::class)
    fun `inconclusive message shows Arabic verification guidance`() {
        showUncertainResult()
        compose.onNodeWithText("تحقّق قبل اتخاذ إجراء").assertIsDisplayed()
        compose.onNodeWithText(
            "افتح تطبيق الجهة الرسمي للتحقق من الطلب."
        ).performScrollTo().assertIsDisplayed()
    }

    private fun showUncertainResult() {
        val result = SmsAnalysisResult(
            message = "Fixture",
            verdict = RiskVerdict(
                verdict = Verdict.UNCERTAIN,
                severity = Severity.LOW,
                confidence = Confidence.LOW,
                evidence = emptyList(),
                recommendedActions = listOf(RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL),
                engine = EngineInfo(EngineKind.LOCAL_RULES, "sms-rules-1"),
                policyVersion = "1.1"
            ),
            links = emptyList(),
            omittedLinkCount = 0,
            detectorFailed = false
        )
        compose.setContent {
            SecureXTheme {
                SmsResultPage(SmsScannerUiState.Success(result), {}, {}, {})
            }
        }
    }

    @Test fun `prefilled text waits for the explicit review action`() {
        var analyses = 0
        compose.setContent {
            SecureXTheme {
                SmsScannerScreen(
                    SmsScannerUiState.Idle,
                    "sample message",
                    false,
                    { analyses++ },
                    {},
                    {},
                    {},
                    {}
                )
            }
        }
        compose.runOnIdle { assertEquals(0, analyses) }
        compose.onNodeWithText("Review message").performClick()
        compose.runOnIdle {
            assertEquals(1, analyses)
        }
    }
}
