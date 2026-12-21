package com.securex.feature.wifianalyzer

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceCheck
import com.securex.core.domain.health.RouterServiceResult
import com.securex.core.domain.health.SecureConnectionResult
import com.securex.core.domain.network.ResolverNetworkFacts
import com.securex.core.domain.network.ResolverObservation
import com.securex.core.domain.network.ResolverOutcome
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthUiState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class NetworkScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun hubScanAndOptionsHaveIndependentActions() {
        var scans = 0
        var options = 0
        compose.setContent {
            SecureXTheme {
                NetworkHubScreen(
                    state = HealthUiState(loading = false),
                    session = NetworkTestSession(),
                    firewall = com.securex.core.domain.network.FirewallState(),
                    onBack = null,
                    onApps = {},
                    onActivity = {},
                    onScan = { scans++ },
                    onAdditional = {},
                    onSettings = {},
                    onIssue = {},
                    onScanOptions = { options++ }
                )
            }
        }
        compose.onNodeWithText("Options").performClick()
        compose.runOnIdle {
            assertEquals(1, options)
            assertEquals(0, scans)
        }
        compose.onNodeWithText("Scan network").performClick()
        compose.runOnIdle { assertEquals(1, scans) }
    }

    @Test fun resolverRequiresConfirmationAndKeepsResultDistinct() {
        val facts = ResolverNetworkFacts(connectionObserved = true, canTest = true)
        val state = mutableStateOf(DnsDiagnosticsUiState(facts = facts, loading = false))
        var tests = 0
        compose.setContent {
            SecureXTheme {
                DnsDiagnosticsContent(state.value, {}, { false }, {}, {
                    tests++
                    state.value = state.value.copy(running = true)
                }, { state.value = state.value.copy(running = false, observation = null) })
            }
        }
        compose.onNodeWithText("Test DNS").assertIsDisplayed().performClick()
        compose.onNodeWithText("Run one DNS lookup?").assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, tests) }
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Test DNS").performClick()
        compose.onNodeWithText("Start test").performClick()
        compose.runOnIdle { assertEquals(1, tests) }
        compose.onNodeWithText("Cancel").assertIsDisplayed().performClick()
        compose.onNodeWithText("Test DNS").assertIsDisplayed()
        compose.runOnIdle {
            state.value =
                state.value.copy(observation = ResolverObservation(ResolverOutcome.ANSWERS, 2, 36))
        }
        compose.onNodeWithText("DNS test result").assertIsDisplayed()
        compose.onNodeWithText("DNS returned an answer").assertIsDisplayed()
        compose.onNodeWithText("Answers counted").assertDoesNotExist()
        compose.onNodeWithText("Lookup details").performScrollTo().performClick()
        compose.onNodeWithText("Answers counted").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("36").assertExists()
        compose.onNodeWithText("Test again").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, tests) }
    }

    @Test fun privateDnsGuideKeepsSettingsExplicitAndOffersFallbackOnFailure() {
        var settingsOpens = 0
        compose.setContent {
            SecureXTheme {
                NetworkAdditionalScreen(
                    onOpenPrivateDns = { ++settingsOpens > 1 },
                    onBack = {}
                )
            }
        }
        compose.onNodeWithText("dns.google").assertDoesNotExist()
        compose.onNodeWithText("Set up Private DNS").performScrollTo().performClick()
        compose.onNodeWithText("Copy").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(0, settingsOpens)
            val clipboard = androidx.test.core.app.ApplicationProvider
                .getApplicationContext<android.app.Application>()
                .getSystemService(android.content.ClipboardManager::class.java)
            assertEquals("dns.google", clipboard?.primaryClip?.getItemAt(0)?.text)
        }
        val open = "Open network settings"
        compose.onNodeWithText(open).performScrollTo().performClick()
        val failure = "Could not open settings. Open the device Settings app manually."
        compose.onNodeWithText(failure).performScrollTo().assertExists()
        compose.onNodeWithText(open).performScrollTo().performClick()
        compose.onNodeWithText(failure).assertDoesNotExist()
        compose.runOnIdle { assertEquals(2, settingsOpens) }
    }

    @Test fun offSelectionIsClearlyADraftAndDoesNotStartBlocking() {
        var starts = 0
        var undos = 0
        var selections = 0
        compose.setContent {
            SecureXTheme {
                InternetAccessScreen(
                    ui = InternetAccessState(
                        loaded = true,
                        apps = listOf(
                            com.securex.core.domain.network.FirewallApp("synthetic.a", "Alpha")
                        ),
                        selection = setOf("synthetic.a")
                    ),
                    firewall = com.securex.core.domain.network.FirewallState(),
                    onBack = {},
                    onSelect = { _, _ -> selections++ },
                    onQuery = {},
                    onMore = {},
                    onReload = {},
                    onSave = { starts++ },
                    onUndo = { undos++ }
                )
            }
        }
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Alpha"))
        compose.onNodeWithText("Alpha").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Selected in draft")
        ).performClick()
        compose.onNodeWithText("Undo changes").performClick()
        compose.runOnIdle {
            assertEquals(1, undos)
            assertEquals(0, starts)
        }
        compose.onNodeWithText("Save rules").assertIsEnabled().performClick()
        compose.runOnIdle {
            assertEquals(1, selections)
            assertEquals(1, starts)
        }
    }

    @Test fun activeFirewallAllowsBasicScanButKeepsDirectTestsOff() {
        var stopped = 0
        var scans = 0
        var basicScans = 0
        compose.setContent {
            SecureXTheme {
                WifiAnalyzerScreen(
                    HealthUiState(loading = false), false, null, { basicScans++ }, {}, {}, {},
                    onScan = { scans++ },
                    firewallStatus = com.securex.core.domain.network.FirewallStatus.ACTIVE,
                    onStopFirewall = { stopped++ }
                )
            }
        }
        compose.onNodeWithContentDescription("Scan network").performClick()
        compose.onNodeWithText("Stop blocking").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, stopped)
            assertEquals(0, scans)
            assertEquals(1, basicScans)
        }
    }

    @Test fun routerProgressComesFromTheActiveSession() {
        show(
            networkFixture(),
            NetworkTestSession(
                work = NetworkWork.ROUTER,
                routerAuthorized = true,
                routerActive = RouterService.FTP
            )
        )
        compose.onNodeWithText("Checking router services…").assertExists()
        compose.onNodeWithText("Router services").assertExists()
        compose.onNodeWithText("FTP service").assertExists()
        compose.onNodeWithText("Router HTTP response").assertDoesNotExist()
    }

    @Test fun sharedLocalRefreshNeverPretendsToRunOptionalTests() {
        show(
            networkFixture().copy(busy = true),
            NetworkTestSession(consented = true, routerAuthorized = true)
        )
        compose.onNodeWithText("Checking your connection…").assertExists()
        compose.onNodeWithText("Stage 1 of 1").assertDoesNotExist()
        compose.onNodeWithText("Cancel test").assertDoesNotExist()
        compose.onNodeWithText("FTP service").assertDoesNotExist()
        compose.onNodeWithText("Verified HTTPS connection").assertDoesNotExist()
    }

    @Test fun resultsAreVisualAndReadingGuideIsAbsent() {
        show(networkFixture())
        compose.onNodeWithText("Checks complete").assertExists()
        compose.onNodeWithText("Confirmed").assertDoesNotExist()
        compose.onNodeWithText("Strengthen router protection").assertDoesNotExist()
        compose.onNodeWithText("VPN connection").assertDoesNotExist()
        compose.onNodeWithText("Expected response", substring = true).assertDoesNotExist()
    }

    @Test fun optionalPortSilenceDoesNotOverrideBasicResult() {
        show(
            networkFixture(),
            NetworkTestSession(
                routerResults = listOf(
                    RouterServiceCheck(RouterService.FTP, RouterServiceResult.UNCONFIRMED)
                )
            )
        )
        compose.onNodeWithText("Some checks were inconclusive").assertExists()
        compose.onNodeWithText("Checks complete").assertDoesNotExist()
        compose.onNodeWithText("FTP service").assertDoesNotExist()
    }

    @Test fun unavailableHttpsDoesNotImplyACompleteScan() {
        show(networkFixture(), NetworkTestSession(result = SecureConnectionResult.UNAVAILABLE))
        compose.onNodeWithText("Some checks were inconclusive").assertExists()
        compose.onNodeWithText(
            "An optional test was inconclusive.",
            substring = true
        ).assertExists()
        compose.onNodeWithText("Checks complete").assertDoesNotExist()
        compose.onNodeWithText("Verified HTTPS connection").assertDoesNotExist()
    }

    @Test fun explicitCertificateRejectionIsVisibleInsteadOfAnAllGoodResult() {
        show(
            networkFixture(),
            NetworkTestSession(result = SecureConnectionResult.CERTIFICATE_REJECTED)
        )
        compose.onNodeWithText("Connection certificate needs review").assertExists()
        compose.onNodeWithText("Checks complete", substring = true).assertDoesNotExist()
        compose.onNodeWithText("in the basic checks", substring = true).assertExists()
    }

    @Test fun openWifiHasDirectSettingsActionOutsideAnyFold() {
        var settings = 0
        show(networkFixture(WifiSecurityType.OPEN), onSettings = { settings++ })
        compose.onNodeWithText("No network encryption").assertExists()
        compose.onNodeWithText("Choose another connection").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, settings) }
    }

    @Test fun encryptionStrengthIsNeverInventedForPskAndMissingEvidence() {
        val rows = networkTestRows(networkFixture(WifiSecurityType.PERSONAL), NetworkTestSession())
        assertEquals(TestStatus.OBSERVED, rows.first().status)
        assertEquals(R.string.network_observed_psk, rows.first().detail)
        assertEquals(TestStatus.OBSERVED, rows[1].status)
        val missing =
            networkTestRows(networkFixture(WifiSecurityType.UNKNOWN), NetworkTestSession())
        assertEquals(TestStatus.UNKNOWN, missing.first().status)
    }

    @Test fun routerServiceReviewIsSeparateFromProxyInformation() {
        show(
            networkFixture(proxyConfigured = true),
            NetworkTestSession(
                routerResults = listOf(
                    RouterServiceCheck(RouterService.TELNET, RouterServiceResult.SERVICE_RESPONDED)
                )
            )
        )
        compose.onNodeWithText("Telnet service").assertExists()
        compose.onNodeWithText("Proxy configured.", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Choose another connection").assertExists()
    }

    @Test fun localScanNeverEnablesHttpsOrRouterTestsImplicitly() {
        var online: Boolean? = null
        var authorized = false
        compose.setContent {
            SecureXTheme {
                WifiAnalyzerScreen(HealthUiState(loading = false), false, null, {
                }, {}, {}, {}, onScan = {
                    online =
                        it
                }, onRouterChange = { authorized = it })
            }
        }
        compose.onNodeWithContentDescription("Scan network").performClick()
        compose.runOnIdle {
            assertEquals(false, online)
            assertFalse(authorized)
        }
    }

    @Test fun httpsOptInRequiresDisclosureAndCanBeDisabled() {
        var allowed = false
        compose.setContent {
            SecureXTheme {
                WifiAnalyzerScreen(HealthUiState(loading = false), false, null, {
                }, {}, {}, {}, onOnlineChange = {
                    allowed =
                        it
                })
            }
        }
        compose.onNodeWithText("Test options").performScrollTo().performClick()
        compose.onNodeWithText("Include HTTPS test").performScrollTo().performClick()
        compose.onNodeWithText("connectivitycheck.gstatic.com", substring = true).assertExists()
        compose.runOnIdle { assertFalse(allowed) }
        compose.onNodeWithText("Enable for this session").performClick()
        compose.runOnIdle { assertEquals(true, allowed) }
        compose.onNodeWithText("Include HTTPS test").performScrollTo().performClick()
        compose.runOnIdle { assertFalse(allowed) }
    }

    @Test fun focusedOptionsApplyOnlyOnSaveAndDoNotStartAScan() {
        var online = false
        var returns = 0
        var scans = 0
        compose.setContent {
            SecureXTheme {
                WifiAnalyzerScreen(
                    state = HealthUiState(loading = false),
                    settingsFailed = false,
                    onBack = { returns++ },
                    onRefresh = { scans++ },
                    onRetry = {}, onIssue = {}, onSettings = {},
                    onOnlineChange = { online = it },
                    initiallyShowOptions = true
                )
            }
        }
        compose.onNodeWithText("Include HTTPS test").performScrollTo().performClick()
        compose.onNodeWithText("Enable for this session").performClick()
        compose.runOnIdle { assertFalse(online) }
        compose.onNodeWithText("Save options").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(true, online)
            assertEquals(1, returns)
            assertEquals(0, scans)
        }
    }

    @Test fun routerOwnershipIsRequiredBeforeEnablingTests() {
        var allowed = false
        compose.setContent {
            SecureXTheme {
                WifiAnalyzerScreen(HealthUiState(loading = false), false, null, {
                }, {}, {}, {}, onRouterChange = {
                    allowed =
                        it
                })
            }
        }
        compose.onNodeWithText("Test options").performScrollTo().performClick()
        compose.onNodeWithText("Include router tests").performScrollTo().performClick()
        compose.onNodeWithText(
            "Do you own this network or have permission to test it?"
        ).assertExists()
        compose.runOnIdle { assertFalse(allowed) }
        compose.onNodeWithText("Allow for this session").performClick()
        compose.runOnIdle { assertEquals(true, allowed) }
    }

    @Test fun realWorkDisablesRepeatedTapsAndOffersCancellation() {
        var cancelled = 0
        compose.setContent {
            SecureXTheme {
                WifiAnalyzerScreen(
                    networkFixture(), false, null, {
                    }, {
                    }, {
                    }, {
                    },
                    session = NetworkTestSession(
                        work = NetworkWork.HTTPS,
                        consented = true
                    ),
                    onCancel = {
                        cancelled++
                    }
                )
            }
        }
        compose.onNodeWithContentDescription("Scan network").assertDoesNotExist()
        compose.onNodeWithText("Checking the HTTPS connection…").assertExists()
        compose.onNodeWithText("Verified HTTPS connection").assertDoesNotExist()
        compose.onNodeWithText("Cancel test").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, cancelled) }
    }

    @Test fun historicalAlertsRemainVisibleDuringAndAfterFailedWork() {
        show(networkFixture(WifiSecurityType.OPEN).copy(writeFailed = true))
        compose.onNodeWithText("Earlier unresolved alert", substring = true).assertExists()
        compose.onNodeWithText("Retry").performScrollTo().assertIsEnabled()
        compose.onNodeWithText("Scan again").assertDoesNotExist()
        compose.onNodeWithText("Scan details").assertDoesNotExist()
        compose.onNodeWithText("Confirmed").assertDoesNotExist()
    }

    @Test fun httpsFailureCannotBecomeVerifiedOrGreen() {
        val state = networkFixture()
        for (result in SecureConnectionResult.entries.filter {
            it != SecureConnectionResult.VERIFIED
        }) {
            val row = networkTestRows(state, NetworkTestSession(result = result))
                .firstOrNull { it.title == R.string.network_action_https }
            if (result == SecureConnectionResult.NOT_REQUESTED) {
                assertEquals(null, row)
            } else {
                assertFalse(requireNotNull(row).status == TestStatus.CONFIRMED)
            }
        }
    }

    @Test fun themeChangePreservesResultAndControlGeometry() {
        val dark = mutableStateOf(false)
        compose.setContent {
            SecureXTheme(darkTheme = dark.value) {
                WifiAnalyzerScreen(networkFixture(), false, null, {}, {}, {}, {})
            }
        }
        val before = compose.onNodeWithText(
            "Scan again"
        ).fetchSemanticsNode().boundsInRoot
        compose.runOnIdle { dark.value = true }
        assertEquals(
            before,
            compose.onNodeWithText("Scan again").fetchSemanticsNode().boundsInRoot
        )
    }

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun arabicLargeTextControlsAndDisclosureRemainReachable() {
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(1f, 2f)
            ) {
                SecureXTheme(darkTheme = true) {
                    WifiAnalyzerScreen(networkFixture(), false, null, {}, {}, {}, {})
                }
            }
        }
        compose.onNodeWithText("تفاصيل الفحص").performScrollTo().performClick()
        compose.onAllNodesWithText("لم يُختبر · اختبارات الراوتر متوقفة").assertCountEquals(0)
        compose.onNodeWithText("خيارات الفحص").performScrollTo().performClick()
        compose.onNodeWithText("إضافة اختبار HTTPS").performScrollTo().assertIsEnabled()
    }

    @Test fun reportedTypeIsVisibleWithoutExpandingDetails() {
        show(networkFixture(WifiSecurityType.ENTERPRISE))
        compose.onNodeWithText("Enterprise (EAP) ·", substring = true).assertExists()
        compose.onNodeWithText("sign-in method only", substring = true).assertExists()
        compose.onNodeWithText("No sign-in required").assertDoesNotExist()
    }

    @Test fun noLiveFieldsUseOneMessageAndNeverAssertAConnection() {
        compose.setContent {
            SecureXTheme {
                NetworkConnectionPanel(
                    NetworkLinkDetails(),
                    networkFixture(),
                    NetworkTestSession(),
                    {},
                    {}
                )
            }
        }
        compose.onNodeWithText("Wi-Fi details unavailable").assertExists()
        compose.onNodeWithText("Connected now").assertDoesNotExist()
        compose.onNodeWithText("Unavailable").assertDoesNotExist()
    }

    @Test fun signInOffersConnectionHelpRatherThanAnEncryptionWarning() {
        val saved = runBlocking { GraduationHealthFixture().scan(portal = true, validated = false) }
        show(HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false))
        compose.onNodeWithText("This network may need sign-in", substring = true).assertExists()
        compose.onNodeWithText("Open connection settings").performScrollTo().assertIsEnabled()
        compose.onNodeWithText("Checks complete").assertDoesNotExist()
    }

    @Test fun previousConcernAndUnknownStrengthRemainDistinct() {
        val saved = runBlocking {
            val fixture = GraduationHealthFixture()
            fixture.scan(wifi = WifiSecurityType.OPEN)
            fixture.scan(wifi = WifiSecurityType.PERSONAL)
        }
        show(HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false))
        compose.onNodeWithText("Personal Wi-Fi (PSK)").assertExists()
        compose.onNodeWithText("Earlier unresolved alert", substring = true).assertExists()
        compose.onNodeWithText("No network encryption").assertDoesNotExist()
    }

    @Test fun offlineOffersReconnectAndRescan() {
        show(networkFixture(connected = false))
        compose.onNodeWithText("No connection to check").assertExists()
        compose.onNodeWithText("Connect to a network, then scan again.").assertExists()
        compose.onNodeWithText("Scan again").performScrollTo().assertIsEnabled()
    }

    @Test fun privacyActionsAndUnverifiedRedirectAreVisibleWithoutExpandingDetails() {
        var wifi = 0
        var dns = 0
        compose.setContent {
            SecureXTheme {
                WifiAnalyzerScreen(
                    networkFixture(proxyConfigured = true), false, {}, {}, {}, {}, { wifi++ },
                    NetworkTestSession(result = SecureConnectionResult.REDIRECT_RESPONSE),
                    onPrivateDnsGuide = { dns++ }
                )
            }
        }
        compose.onNodeWithText("The test returned a redirect", substring = true).assertExists()
        compose.onNodeWithText("Proxy configured").performScrollTo().performClick()
        compose.onNodeWithText("Private DNS inactive").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, wifi)
            assertEquals(1, dns)
        }
        compose.onNodeWithText("Connection facts").assertDoesNotExist()
    }

    @Test fun proxyAdvicePrecedesExpandableFacts() {
        show(networkFixture(proxyConfigured = true))
        compose.onNodeWithText("A proxy alone", substring = true).assertExists()
        compose.onNodeWithText("Proxy configured.", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Scan details").performScrollTo().performClick()
        compose.onNodeWithText("Proxy configured.", substring = true).assertExists()
        compose.onNodeWithText("Connection facts").performScrollTo().assertExists()
        compose.onNodeWithText("VPN connection").performScrollTo().assertExists()
    }

    @Test fun decliningRouterConsentAndSavingCannotStartWork() {
        var scans = 0
        var router = false
        compose.setContent {
            SecureXTheme {
                WifiAnalyzerScreen(
                    HealthUiState(loading = false), false, {}, { scans++ }, {}, {}, {},
                    onScan = { scans++ },
                    onRouterChange = { router = it },
                    initiallyShowOptions = true
                )
            }
        }
        compose.onNodeWithText("Include router tests").performScrollTo().performClick()
        compose.onNodeWithText("Leave off").performClick()
        compose.onNodeWithText("Save options").performClick()
        compose.runOnIdle {
            assertFalse(router)
            assertEquals(0, scans)
        }
    }

    private fun show(
        state: HealthUiState,
        session: NetworkTestSession = NetworkTestSession(),
        onSettings: () -> Unit = {
        }
    ) {
        compose.setContent {
            SecureXTheme { WifiAnalyzerScreen(state, false, null, {}, {}, {}, onSettings, session) }
        }
    }
}
