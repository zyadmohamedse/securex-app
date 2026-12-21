package com.securex.feature.smsscanner

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.domain.sms.SmsAnalysisStage
import com.securex.core.domain.sms.SmsEvidenceRules
import com.securex.core.domain.sms.SmsTextNormalizer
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
import com.securex.core.model.ThreatSignal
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

    @Test fun remoteAccessAdviceTakesPriorityOverUrgency() {
        val message = "Urgent. Install AnyDesk and send the verification code"
        val verdict = RiskVerdictPolicy().toSmsVerdict(
            signal = ThreatSignal(
                Verdict.UNCERTAIN,
                Confidence.LOW,
                emptyList(),
                EngineInfo(EngineKind.UNAVAILABLE, "unavailable")
            ),
            rules = SmsEvidenceRules(SmsTextNormalizer()).evaluate(message),
            incompleteLinks = false
        )
        val result = SmsAnalysisResult(
            message = message,
            verdict = verdict,
            links = emptyList(),
            omittedLinkCount = 0,
            detectorFailed = false
        )
        compose.setContent {
            SecureXTheme {
                SmsResultPage(SmsScannerUiState.Success(result), {}, {}, {})
            }
        }
        compose.onNodeWithText("Remote access request").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Do not grant access", substring = true).assertExists()
        compose.onNodeWithText("Verification-code request").assertExists()
    }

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
        val original = "https://google.com@example.com/a(b)?q=%2B&next=2#part"
        val url = UrlAnalysisResult(
            analyzedUrl = original,
            analyticalUrl = "https://example.com/a(b)?q=%2B&next=2",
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
        var transferred: String? = null
        val state = mutableStateOf(SmsScannerUiState.Success(result))
        compose.setContent {
            SecureXTheme {
                SmsScannerScreen(
                    state.value, result.message, false, {}, {}, {}, {},
                    onBack = { state.value = state.value.copy(selectedLink = null) },
                    onSelectLink = { state.value = state.value.copy(selectedLink = it) },
                    onReviewLink = { transferred = it }
                )
            }
        }
        compose.onNodeWithText("Verify before acting").assertIsDisplayed()
        compose.onNodeWithText("The sender’s identity is unverified.").assertExists()
        compose.onNodeWithText("example.com").performScrollTo().performClick()
        compose.onNodeWithText("example.com").assertIsDisplayed()
        compose.onNodeWithText("Text before an @ sign").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(original).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(url.analyticalUrl).assertDoesNotExist()
        compose.onNodeWithText("This review is local.", substring = true).assertExists()
        compose.runOnIdle { assertEquals(null, transferred) }
        compose.onNodeWithText("Review link separately").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(url.analyzedUrl, transferred) }
        compose.onNodeWithText(
            "Open the official app to verify the request."
        ).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Link details").performScrollTo().performClick()
        compose.onNodeWithText(url.analyticalUrl).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Text before an @ sign").assertExists()
        compose.onNodeWithText("Return to message").performClick()
        compose.onNodeWithText("Message result").assertIsDisplayed()
        compose.onNodeWithText("Clear text and result").assertIsDisplayed()
    }

    @Test fun `inconclusive message shows English verification guidance`() {
        showUncertainResult()
        compose.onNodeWithText("Inconclusive result").assertIsDisplayed()
        compose.onNodeWithText("Verify before acting").assertDoesNotExist()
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
        compose.onNodeWithText("النتيجة غير حاسمة").assertIsDisplayed()
        compose.onNodeWithText(
            "افتح تطبيق الجهة الرسمي للتحقق من الطلب."
        ).performScrollTo().assertIsDisplayed()
    }

    @Test fun `invalid link stays local without a draft action`() {
        showUncertainResult(SmsLinkCheck(url = "https://", status = SmsLinkStatus.INVALID))
        compose.onNodeWithText("Website name unavailable").assertExists()
        compose.onNodeWithText("Link was not assessed", substring = true).assertExists()
        compose.onNodeWithText("Review link separately").assertDoesNotExist()
    }

    private fun showUncertainResult(link: SmsLinkCheck? = null) {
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
            links = listOfNotNull(link),
            omittedLinkCount = 0,
            detectorFailed = false
        )
        compose.setContent {
            SecureXTheme {
                SmsResultPage(
                    state = SmsScannerUiState.Success(
                        result = result,
                        selectedLink = if (link != null) 0 else null
                    ),
                    onSelectLink = {},
                    onClear = {},
                    onBack = {},
                    onReviewLink = { error("Invalid link must stay local") }
                )
            }
        }
    }

    @Test fun `blank message offers paste and waits for review after editing`() {
        val input = mutableStateOf("")
        var reviews = 0
        compose.setContent {
            SecureXTheme {
                SmsScannerScreen(
                    state = SmsScannerUiState.Idle,
                    input = input.value,
                    clipboardEmpty = false,
                    onAnalyze = { reviews++ },
                    onInputChanged = { input.value = it },
                    onPaste = { input.value = "Pasted message" },
                    onClear = {},
                    onBack = {}
                )
            }
        }
        compose.onNodeWithText("Review message").assertIsNotEnabled()
        compose.onNodeWithText("Paste message").performScrollTo().performClick()
        compose.onNodeWithText("Pasted message").assertExists()
        compose.onNodeWithText("Review message").assertIsEnabled()
        compose.runOnIdle { assertEquals(0, reviews) }
    }

    @Test fun `link stage hides message and offers no submission`() {
        compose.setContent {
            SecureXTheme {
                SmsScannerScreen(
                    state = SmsScannerUiState.Loading(SmsAnalysisStage.LINKS),
                    input = "private text",
                    clipboardEmpty = false,
                    onAnalyze = {},
                    onInputChanged = {},
                    onPaste = {},
                    onClear = {},
                    onBack = {},
                    animateScan = false
                )
            }
        }
        compose.onNodeWithText("Reviewing links").assertIsDisplayed()
        compose.onNodeWithText("private text").assertDoesNotExist()
        compose.onNodeWithText("Review message").assertDoesNotExist()
        compose.onNodeWithText("Review link separately").assertDoesNotExist()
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
