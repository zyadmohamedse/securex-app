package com.securex.feature.urlscanner

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.url.UrlAnalysisProgress
import com.securex.core.domain.url.UrlAnalysisStage
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import com.securex.core.model.RecommendedAction
import com.securex.core.model.RiskVerdict
import com.securex.core.model.Severity
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.UrlLookupQuota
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

    @Test fun reducedMotionPreservesTheActiveStageAndDestinationWithoutInventingProgress() {
        val loading = mutableStateOf(UrlScannerUiState.Loading())
        compose.setContent {
            SecureXTheme {
                LinkProgressPage(loading.value, onBack = {}, animate = false)
            }
        }
        val indeterminate = SemanticsMatcher.expectValue(
            SemanticsProperties.ProgressBarRangeInfo,
            ProgressBarRangeInfo.Indeterminate
        )
        compose.onNodeWithText("Reading the destination…").assert(indeterminate)
        compose.runOnIdle {
            loading.value = UrlScannerUiState.Loading(
                progress = UrlAnalysisProgress(UrlAnalysisStage.LOCAL_ANALYSIS, "example.com")
            )
        }
        compose.onNodeWithText("Checking the address on your phone…")
            .assert(indeterminate)
            .assert(
                SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
            )
        compose.onNodeWithText("example.com").assertExists()
    }

    @Test fun sharedInputNeedsAnExplicitButtonPressEvenAfterKeyboardDone() {
        val link = "https://Example.com/orders%2Ftoday?a=1&a=2#receipt"
        var checks = 0
        compose.setContent {
            SecureXTheme {
                UrlScannerScreen(
                    UrlScannerUiState.Shared,
                    link,
                    false,
                    { checks++ },
                    {},
                    {},
                    {},
                    {},
                    onlineConfigured = true,
                    inputHost = "example.com"
                )
            }
        }
        compose.onNodeWithText("Shared link").assertExists()
        compose.onNodeWithText(link).performClick().performImeAction()
        compose.onNodeWithText("example.com").assertExists()
        compose.onNodeWithText(
            "including query parameters, to SecureX and Google",
            substring = true
        )
            .performScrollTo()
        compose.runOnIdle { assertEquals(0, checks) }
        compose.onNode(hasText("Check link") and hasClickAction()).performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, checks) }
    }

    @Test fun emptyDraftOffersPasteAndKeepsSubmissionDisabled() {
        var pastes = 0
        compose.setContent {
            SecureXTheme {
                UrlScannerScreen(
                    UrlScannerUiState.Idle,
                    "",
                    false,
                    {},
                    {},
                    { pastes++ },
                    {},
                    {}
                )
            }
        }
        compose.onNode(hasText("Check link") and hasClickAction()).assertIsNotEnabled()
        compose.onNodeWithContentDescription("Paste from clipboard").performClick()
        compose.runOnIdle { assertEquals(1, pastes) }
    }

    @Test fun unsupportedCodeOnlyOffersRecovery() {
        var scans = 0
        compose.setContent {
            SecureXTheme {
                UrlScannerScreen(
                    UrlScannerUiState.Error(UrlScannerError.NON_URL_QR),
                    "",
                    false,
                    {},
                    {},
                    {},
                    { scans++ },
                    {}
                )
            }
        }
        compose.onNodeWithText("Check link").assertDoesNotExist()
        compose.onNodeWithText("Scan another code").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, scans) }
    }

    @Test fun decodedDestinationIsLabeledAndWaitsForExplicitAnalysis() {
        var analyses = 0
        compose.setContent {
            SecureXTheme {
                UrlScannerScreen(
                    UrlScannerUiState.Decoded(
                        "example.com",
                        "https://trusted.example@example.com/account%2Fone?a=1&a=2#section"
                    ),
                    "https://trusted.example@EXAMPLE.com/account%2Fone?a=1&a=2#section",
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
        compose.onNodeWithText(
            "https://trusted.example@EXAMPLE.com/account%2Fone?a=1&a=2#section"
        ).assertExists()
        compose.runOnIdle { assertEquals(0, analyses) }
        compose.onNodeWithText("Check link").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, analyses) }
    }

    @Test fun unavailableReputationKeepsDisclosureBesideExplicitRetry() {
        var retries = 0
        val result = result(Verdict.UNCERTAIN, UrlReputationStatus.UNAVAILABLE)
        compose.setContent {
            SecureXTheme {
                UrlScannerScreen(
                    UrlScannerUiState.Success(result),
                    result.analyzedUrl,
                    false,
                    { retries++ },
                    {},
                    {},
                    {},
                    {},
                    onlineConfigured = true
                )
            }
        }
        compose.onNodeWithText("Online reputation check unavailable.").assertExists()
        compose.onNodeWithText("example.com").assertExists()
        compose.onNodeWithText(
            "including query parameters, to SecureX and Google",
            substring = true
        )
            .performScrollTo()
        compose.runOnIdle { assertEquals(0, retries) }
        compose.onNodeWithText("Check link again").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test fun incompleteOnlineCheckCanBeClearedWithoutSendingAgain() {
        var next: String? = null
        val result = result(Verdict.UNCERTAIN, UrlReputationStatus.UNAVAILABLE)
        compose.setContent {
            SecureXTheme {
                UrlScannerScreen(
                    UrlScannerUiState.Success(result),
                    result.analyzedUrl,
                    false,
                    onAnalyze = { error("Clearing the draft cannot request a lookup") },
                    onInputChanged = { next = it },
                    onPaste = {},
                    onScanQr = {},
                    onBack = {},
                    onlineConfigured = true
                )
            }
        }
        compose.onNodeWithText("Inconclusive result").assertExists()
        compose.onNodeWithText("Check another link").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("", next) }
    }

    @Test fun noMatchExplainsLimitsWithoutRequiringDetails() {
        val result = result(Verdict.NO_SIGNIFICANT_RISK, UrlReputationStatus.NO_MATCH)
        compose.setContent {
            SecureXTheme {
                UrlScannerScreen(
                    UrlScannerUiState.Success(result),
                    result.analyzedUrl,
                    false,
                    {},
                    {},
                    {},
                    {},
                    {}
                )
            }
        }
        compose.onNodeWithText("No match on the online phishing list.").assertExists()
        compose.onNodeWithText("This is not a guarantee.", substring = true).assertExists()
        compose.onNodeWithText("The link destination or content may change.").assertExists()
        compose.onNodeWithText("Check another link").performScrollTo()
    }

    @Test fun disabledOnlineServiceDoesNotOfferAnImpossibleRetry() {
        val result = result(Verdict.UNCERTAIN, UrlReputationStatus.UNAVAILABLE)
        showLimitedResult(result, online = false)
        compose.onNodeWithText("Online checks are off for this version.").assertExists()
        compose.onNodeWithText("Check link again").assertDoesNotExist()
        compose.onNodeWithText("Check another link").performScrollTo()
    }

    @Test fun signInDetailsExplainWhyTheAddressWasNotSent() {
        val link = result(Verdict.SUSPICIOUS, UrlReputationStatus.UNAVAILABLE)
        val withUser = link.copy(
            analyzedUrl = "https://user@example.com/a",
            verdict = link.verdict.copy(
                evidence = listOf(Evidence(EvidenceType.USER_INFO_TRICK, EvidenceSource.RULE))
            )
        )
        showLimitedResult(withUser, online = true)
        compose.onNodeWithText("This link was kept on your phone", substring = true).assertExists()
        compose.onNodeWithText("example.com").assertExists()
        compose.onNodeWithText("Check link again").assertDoesNotExist()
    }

    @Test fun dailyLimitOnlyOffersRetryAfterQuotaReturns() {
        val result = result(Verdict.UNCERTAIN, UrlReputationStatus.LIMIT_REACHED)
        val quota = mutableStateOf(UrlLookupQuota(5, 0, 2_000_000_000L))
        var retries = 0
        compose.setContent {
            SecureXTheme {
                UrlScannerScreen(
                    UrlScannerUiState.Success(result),
                    result.analyzedUrl,
                    false,
                    { retries++ },
                    {}, {}, {}, {},
                    onlineConfigured = true,
                    quota = quota.value
                )
            }
        }
        compose.onNodeWithText("Daily limit reached.", substring = true).assertExists()
        compose.onNodeWithText("Check link again").assertDoesNotExist()
        compose.runOnIdle { quota.value = quota.value.copy(remaining = 5) }
        compose.onNodeWithText("Daily limit reached.", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Check link again").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    private fun showLimitedResult(result: UrlAnalysisResult, online: Boolean) {
        compose.setContent {
            SecureXTheme {
                UrlScannerScreen(
                    UrlScannerUiState.Success(result),
                    result.analyzedUrl,
                    false,
                    { error("No lookup") },
                    {}, {}, {}, {},
                    onlineConfigured = online
                )
            }
        }
    }

    private fun result(verdict: Verdict, status: UrlReputationStatus) = UrlAnalysisResult(
        analyzedUrl = "https://example.com/",
        host = "example.com",
        verdict = RiskVerdict(
            verdict = verdict,
            severity = if (verdict == Verdict.UNCERTAIN) Severity.LOW else Severity.NONE,
            confidence = Confidence.LOW,
            evidence = emptyList(),
            recommendedActions = emptyList(),
            engine = EngineInfo(EngineKind.ON_DEVICE_MODEL, "test"),
            policyVersion = "test"
        ),
        reputation = UrlReputation(status)
    )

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
        compose.onNodeWithText("This link is on the phishing list.").assertExists()
        compose.onNodeWithText("Check details").performScrollTo().performClick()
        compose.onNodeWithText("The on-device check covers the link address only.").assertExists()
        compose.onNodeWithText(
            "online reputation were not checked",
            substring = true
        ).assertDoesNotExist()
    }
}
