package com.securex.feature.wifianalyzer

import android.app.Application
import android.content.ClipboardManager
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.DeviceDiscoveryResult
import com.securex.core.domain.network.ResolverNetworkFacts
import com.securex.core.domain.network.VisibleDevice
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = Application::class)
class NetworkToolsReviewTest {
    @get:Rule val compose = createComposeRule()

    @Test fun publicOperatorRequiresSeparateConsentForEachTool() {
        val mode = mutableStateOf(true)
        compose.setContent {
            SecureXTheme {
                NetworkMeasurementContent(
                    mode.value,
                    DiagnosticsUi(),
                    NetworkLinkDetails(),
                    "speed.cloudflare.com",
                    {},
                    { error("No automatic measurement") },
                    {}
                )
            }
        }
        compose.onNodeWithText("Start speed test").performClick()
        compose.onNodeWithText("5 MiB", substring = true).assertExists()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle { mode.value = false }
        compose.onNodeWithText("Check public IP").performClick()
        compose.onNodeWithText("approximate country", substring = true).assertExists()
        compose.onNodeWithText("5 MiB", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Cancel").performClick()
    }

    @Test fun measurementWaitsForConfirmationAndDismissalNeverStartsWork() {
        var runs = 0
        compose.setContent {
            SecureXTheme {
                NetworkMeasurementContent(
                    speed = true,
                    ui = DiagnosticsUi(),
                    link = NetworkLinkDetails(),
                    host = "measure.example",
                    back = {},
                    onRun = { runs++ },
                    onCancel = {}
                )
            }
        }
        compose.onNodeWithText("Start speed test").performClick()
        compose.onNodeWithText("measure.example", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Cancel").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(0, runs) }
        compose.onNodeWithText("Start speed test").performClick()
        compose.onNode(hasText("Start speed test") and hasAnyAncestor(isDialog()))
            .performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, runs) }
    }

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun enlargedArabicConsentKeepsBothDecisionsReachable() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        var declined = 0
        compose.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, 2f)
            ) {
                SecureXTheme {
                    NetworkConsentDialog(
                        R.string.network_action_router_consent,
                        R.string.network_action_router_body,
                        R.string.network_action_router_allow,
                        onConfirm = { error("Approval must be explicit") },
                        onKeepLocal = { declined++ },
                        onDismiss = {}
                    )
                }
            }
        }
        for (id in listOf(R.string.network_consent_timing, R.string.network_action_router_allow)) {
            compose.onNodeWithText(app.getString(id)).performScrollTo().assertIsDisplayed()
        }
        compose.onNodeWithText(app.getString(R.string.network_keep_disabled))
            .performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, declined) }
    }

    @Test fun partialSearchSeparatesPhoneAndRequiresAnotherConfirmation() {
        var requests = 0
        val result = DeviceDiscoveryResult.Complete(
            devices = listOf(VisibleDevice(address = "192.0.2.10", advertisedName = null)),
            partial = true,
            localAddress = "192.0.2.11"
        )
        compose.setContent {
            SecureXTheme {
                NetworkDevicesScreen(
                    ui = DevicesUi(result = result),
                    link = NetworkLinkDetails(),
                    onBack = {},
                    onSearch = { requests++ },
                    onStart = { error("No consent") },
                    onClear = {}
                )
            }
        }
        compose.onNodeWithText("Other addresses found · 1").assertIsDisplayed()
        compose.onNodeWithText("For the full list", substring = true).assertExists()
        compose.onNodeWithText("The search was incomplete.", substring = true).assertExists()
        compose.onNodeWithText("This phone").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Search again").performClick()
        compose.runOnIdle { assertEquals(1, requests) }
    }

    @Test fun discoveryCanBeCancelledAndDoesNotCountThePhoneAsAnotherDevice() {
        val ui = mutableStateOf(DevicesUi(running = true))
        var cancelled = false
        compose.setContent {
            SecureXTheme {
                NetworkDevicesScreen(ui.value, NetworkLinkDetails(), {
                }, {}, {}, { cancelled = true })
            }
        }
        compose.onNodeWithText("Listening on Wi-Fi…").assertExists()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle {
            assertEquals(true, cancelled)
            ui.value = DevicesUi(
                result = DeviceDiscoveryResult.Complete(emptyList(), false, "192.0.2.2")
            )
        }
        compose.onNodeWithText("No other devices visible").assertExists()
        compose.onNodeWithText("Other addresses found", substring = true).assertDoesNotExist()
        compose.onNodeWithText("This phone").performScrollTo().assertIsDisplayed()
    }

    @Test fun missingServiceKeepsLocalFactsSeparateAndOffersNoMeasurement() {
        val speed = mutableStateOf(true)
        val address = "2001:db8:1234:5678:9abc:def0:1234:5678"
        compose.setContent {
            SecureXTheme {
                NetworkMeasurementContent(
                    speed = speed.value,
                    ui = DiagnosticsUi(),
                    link = NetworkLinkDetails(
                        wifiReceiveMbps = 433,
                        localAddresses = listOf(address)
                    ),
                    host = null,
                    back = {},
                    onRun = { error("No measurement service") },
                    onCancel = {}
                )
            }
        }
        compose.onNodeWithText("Speed test unavailable").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Start speed test").assertDoesNotExist()
        compose.onNodeWithText("Wi-Fi link rate").assertExists()
        compose.onNodeWithText("Download speed").assertDoesNotExist()
        compose.runOnIdle { speed.value = false }
        compose.onNodeWithText("Public IP unavailable").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Check public IP").assertDoesNotExist()
        compose.onNodeWithText("Your public address").assertDoesNotExist()
        compose.onNodeWithText("Device IPv6").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(address).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Copy local address").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(address, clipboardText()) }
    }

    @Test fun signInIsActionableEvenWithoutLookupSupport() {
        var opens = 0
        compose.setContent {
            SecureXTheme {
                DnsDiagnosticsContent(
                    state = DnsDiagnosticsUiState(
                        loading = false,
                        facts = ResolverNetworkFacts(
                            connectionObserved = true,
                            captivePortal = true
                        )
                    ),
                    onBack = {},
                    onOpenWifiSettings = { ++opens > 1 },
                    onPrivateDnsGuide = {},
                    onTest = { error("Lookup unavailable") },
                    onCancel = {}
                )
            }
        }
        compose.onNodeWithText("Sign-in required").assertIsDisplayed()
        compose.onNodeWithText("Test DNS").assertDoesNotExist()
        val settings = compose.onNodeWithText("Open Wi-Fi settings")
        val failure = compose.onNodeWithText("Could not open settings.", substring = true)
        settings.performScrollTo().performClick()
        failure.assertExists()
        settings.performScrollTo().performClick()
        failure.assertDoesNotExist()
        compose.runOnIdle { assertEquals(2, opens) }
    }

    @Test fun providerChangeCopiesTheCompleteSelectedHostnameOnly() {
        compose.setContent {
            SecureXTheme {
                NetworkAdditionalScreen(
                    showPrivateDns = true,
                    onOpenPrivateDns = { error("Copy must not open settings") },
                    onBack = {}
                )
            }
        }
        compose.onNodeWithText("dns.google").assertExists()
        compose.onNodeWithText("Cloudflare").performScrollTo().performClick()
        compose.onNodeWithText("Cloudflare").assertIsSelected()
        compose.onNodeWithText("dns.google").assertDoesNotExist()
        compose.onNodeWithText("one.one.one.one").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Copy").performScrollTo().performClick()
        compose.onNodeWithText("Hostname copied").assertExists()
        compose.runOnIdle { assertEquals("one.one.one.one", clipboardText()) }
        compose.onNodeWithText("Google").performScrollTo().performClick()
        compose.onNodeWithText("Hostname copied").assertDoesNotExist()
    }

    private fun clipboardText(): String? = ApplicationProvider.getApplicationContext<Application>()
        .getSystemService(ClipboardManager::class.java)
        ?.primaryClip?.getItemAt(0)?.text?.toString()
}
