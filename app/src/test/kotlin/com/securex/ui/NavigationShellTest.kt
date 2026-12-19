package com.securex.ui

import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXNavigationIndicator
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.feature.analyze.AnalyzeDestination
import com.securex.feature.analyze.DeviceDestination
import com.securex.feature.awareness.AwarenessDestination
import com.securex.feature.home.HomeDestination
import com.securex.feature.onboarding.navigation.OnboardingGraph
import com.securex.feature.permissioninspector.PermissionInspectorDestination
import com.securex.feature.securityscore.ActionsDestination
import com.securex.feature.securityscore.IssueDetailDestination
import com.securex.feature.securityscore.SecurityScoreDestination
import com.securex.feature.securityscore.navigateToIssueDetail
import com.securex.feature.settings.navigation.SettingsDestination
import com.securex.feature.smsscanner.SmsScannerDestination
import com.securex.feature.urlscanner.navigation.UrlScannerDestination
import com.securex.feature.wifianalyzer.WifiAnalyzerDestination
import com.securex.navigation.TopLevelDestination
import com.securex.navigation.showNextFinding
import com.securex.navigation.showScanResults
import com.securex.share.SharedAnalysisInput
import com.securex.share.SharedAnalysisKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en-w390dp-h844dp", application = android.app.Application::class)
class NavigationShellTest {
    @get:Rule(order = 0)
    val testActivity = ComposeTestActivityRule()

    @get:Rule(order = 1)
    val compose = createComposeRule()
    private lateinit var controller: NavHostController
    private val shared = mutableStateOf<SharedAnalysisInput?>(null)

    @Test fun brandingAndIndicatorKeepTheirGeometryAcrossThemesAndDirections() {
        val dark = mutableStateOf(false)
        val rtl = mutableStateOf(false)
        val branded = mutableStateOf(true)
        var backs = 0
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides
                    if (rtl.value) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                SecureXTheme(darkTheme = dark.value) {
                    Column {
                        SecureXMasthead("Review", onBack = {
                            backs++
                        }, showWordmark = branded.value)
                        SecureXNavigationIndicator(
                            true,
                            SecureXIcons.Home
                        )
                    }
                }
            }
        }
        for (isDark in listOf(false, true)) {
            for (isRtl in listOf(false, true)) {
                compose.runOnIdle {
                    dark.value = isDark
                    rtl.value = isRtl
                }
                val brand = compose.onNodeWithContentDescription(
                    "SecureX"
                ).getUnclippedBoundsInRoot()
                assertEquals(20.dp, brand.left)
                assertEquals(112.dp, brand.right - brand.left)
                assertEquals(32.dp, brand.bottom - brand.top)
                compose.onNodeWithTag(
                    "navigation-indicator"
                ).assertWidthIsEqualTo(64.dp).assertHeightIsEqualTo(32.dp)
                compose.onNodeWithContentDescription("Back").performClick()
            }
        }
        compose.runOnIdle { assertEquals(4, backs) }
        compose.runOnIdle { branded.value = false }
        compose.onNodeWithContentDescription("SecureX").assertDoesNotExist()
        compose.onNodeWithText("Review").assertExists()
        compose.onNodeWithContentDescription("Back").assertExists()
    }

    @Test fun focusedNetworkWorkspaceHidesRootBarAndRestoresNetworkSelection() {
        val focused = mutableStateOf(false)
        compose.setContent { TestShell(networkFocused = focused.value) }
        compose.onNodeWithText("Network").performClick().assertIsSelected()
        compose.runOnIdle { focused.value = true }
        compose.onNodeWithText("network body").assertExists()
        compose.onNodeWithText("Home").assertDoesNotExist()
        compose.onNodeWithText("Settings").assertDoesNotExist()
        compose.runOnIdle { focused.value = false }
        compose.onNodeWithText("Network").assertIsSelected()
        compose.onNodeWithText("Settings").assertExists()
    }

    private fun showShell() = compose.setContent { TestShell() }

    @Composable
    private fun TestShell(
        startOnboarding: Boolean = false,
        networkFocused: Boolean = false,
        contentFocused: Boolean = false
    ) {
        SecureXTheme {
            controller = rememberNavController()
            SecureXNavigationShell(
                controller,
                shared.value,
                networkFocused = networkFocused,
                contentFocused = contentFocused
            ) { modifier ->
                NavHost(
                    controller,
                    startDestination = if (startOnboarding) OnboardingGraph else HomeDestination,
                    modifier = modifier
                ) {
                    // Reuse a compiled feature route as a harmless test-only setup stand-in.
                    navigation<OnboardingGraph>(startDestination = AwarenessDestination) {
                        composable<AwarenessDestination> { Text("setup body") }
                    }
                    composable<HomeDestination> { Text("home body") }
                    composable<DeviceDestination> { Text("device body") }
                    composable<PermissionInspectorDestination> {
                        Text("permission workspace")
                    }
                    composable<WifiAnalyzerDestination> { Text("network body") }
                    composable<AnalyzeDestination> { Text("content body") }
                    composable<ActionsDestination> { Text("actions body") }
                    composable<IssueDetailDestination> { Text("detail body") }
                    composable<SecurityScoreDestination> { Text("results body") }
                    composable<SettingsDestination> { Text("settings body") }
                    composable<UrlScannerDestination> { Text("url body") }
                    composable<SmsScannerDestination> { Text("sms body") }
                }
            }
        }
    }

    @Test fun fiveLabeledTabsAndHomeSettingsReturnToHome() {
        assertEquals(
            listOf("HOME", "DEVICE", "NETWORK", "CONTENT", "SETTINGS"),
            TopLevelDestination.visible.map {
                it.name
            }
        )
        showShell()
        for (label in listOf("Home", "Device", "Network", "Content", "Settings")) {
            compose.onNodeWithText(label).performClick().assertIsSelected()
            compose.onNodeWithText("Settings").assertExists()
        }
        compose.onNodeWithText("Home").performClick().assertIsSelected()
        compose.onNodeWithText("Settings").performClick().assertIsSelected()
        compose.onNodeWithText("settings body").assertExists()
        compose.runOnIdle { controller.popBackStack() }
        compose.onNodeWithText("home body").assertExists()
        compose.onNodeWithText("Home").assertIsSelected()
    }

    @Test fun contentCheckTemporarilyHidesRootNavigation() {
        val focused = mutableStateOf(false)
        compose.setContent { TestShell(contentFocused = focused.value) }
        compose.onNodeWithText("Content").performClick().assertIsSelected()
        compose.runOnIdle { focused.value = true }
        compose.onNodeWithText("Content").assertDoesNotExist()
        compose.onNodeWithText("content body").assertExists()
        compose.runOnIdle { focused.value = false }
        compose.onNodeWithText("Content").assertIsSelected()
    }

    @Test fun shareAndRepeatedShareBelongToContentWithoutDuplicateToolsOrRawArguments() {
        showShell()
        compose.runOnIdle {
            shared.value =
                SharedAnalysisInput(1, SharedAnalysisKind.URL, "https://example.com/?private=1")
        }
        compose.onNodeWithText("Content").assertDoesNotExist()
        compose.onNodeWithText("url body").assertExists()
        compose.runOnIdle {
            assertEquals(false, controller.currentBackStackEntry!!.arguments!!.getBoolean("scanQr"))
            assertTrue(
                controller.currentBackStackEntry!!.destination.hasRoute(
                    UrlScannerDestination::class
                )
            )
            shared.value =
                SharedAnalysisInput(2, SharedAnalysisKind.URL, "https://example.com/?private=2")
        }
        compose.onNodeWithText("url body").assertExists()
        compose.runOnIdle {
            shared.value = null
            controller.popBackStack()
        }
        compose.onNodeWithText("content body").assertExists()
        compose.onNodeWithText("Content").assertIsSelected()
        compose.runOnIdle {
            shared.value =
                SharedAnalysisInput(3, SharedAnalysisKind.SMS, "synthetic message")
        }
        compose.onNodeWithText("Content").assertDoesNotExist()
        compose.onNodeWithText("sms body").assertExists()
    }

    @Test
    @Config(qualifiers = "ar-w360dp-h800dp")
    fun arabicLargeTextHasFiveSelectedLabeledDestinations() {
        compose.setContent {
            CompositionLocalProvider(
                LocalDensity provides androidx.compose.ui.unit.Density(1f, 1.8f)
            ) {
                SecureXTheme {
                    controller = rememberNavController()
                    SecureXNavigationShell(controller) { modifier ->
                        NavHost(
                            controller,
                            startDestination = HomeDestination,
                            modifier = modifier
                        ) {
                            composable<HomeDestination> {}
                            composable<DeviceDestination> {}
                            composable<WifiAnalyzerDestination> {}
                            composable<AnalyzeDestination> {}
                            composable<ActionsDestination> {}
                            composable<SettingsDestination> {}
                        }
                    }
                }
            }
        }
        for (label in listOf("الرئيسية", "الجهاز", "الشبكة", "المحتوى", "الإعدادات")) {
            compose.onNodeWithText("التنقل").performClick()
            compose.onNodeWithText(label).performClick()
            compose.onNodeWithText("التنقل").performClick()
            compose.onNodeWithText(label).assertIsSelected()
            compose.onNodeWithText("الإعدادات").assertExists()
            compose.onNodeWithText("إغلاق").performClick()
        }
    }

    @Test fun restorationKeepsContentRouteAndSelectedTabWithOnlyCodedArguments() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { TestShell() }
        compose.runOnIdle {
            shared.value =
                SharedAnalysisInput(1, SharedAnalysisKind.URL, "https://example.com/?secret=1")
        }
        compose.onNodeWithText("url body").assertExists()
        compose.runOnIdle { shared.value = null }
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("url body").assertExists()
        compose.onNodeWithText("Content").assertDoesNotExist()
        compose.runOnIdle {
            val arguments = controller.currentBackStackEntry!!.arguments!!
            val routeIntentKey = "android-support-nav:controller:deepLinkIntent"
            assertEquals(setOf("scanQr", routeIntentKey), arguments.keySet().toSet())
            // Navigation creates a synthetic intent for its coded route, not the incoming share.
            val routeIntent = arguments.getParcelable<android.content.Intent>(routeIntentKey)!!
            assertEquals(false, routeIntent.hasExtra(android.content.Intent.EXTRA_TEXT))
            assertEquals(false, routeIntent.toUri(0).contains("example.com"))
            assertEquals(false, routeIntent.toUri(0).contains("secret=1"))
        }
    }

    @Test fun pendingShareWaitsForOnboardingAndBackNeverReturnsToSetup() {
        shared.value = SharedAnalysisInput(1, SharedAnalysisKind.URL, "https://example.com/")
        compose.setContent { TestShell(startOnboarding = true) }
        compose.onNodeWithText("setup body").assertExists()
        compose.onNodeWithText("Content").assertDoesNotExist()
        compose.runOnIdle {
            controller.navigate(HomeDestination) { popUpTo<OnboardingGraph> { inclusive = true } }
        }
        compose.onNodeWithText("url body").assertExists()
        compose.onNodeWithText("Content").assertDoesNotExist()
        compose.runOnIdle {
            shared.value = null
            controller.popBackStack()
        }
        compose.onNodeWithText("content body").assertExists()
        compose.onNodeWithText("setup body").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "en-w840dp-h800dp")
    fun wideLayoutUsesTheSameFiveLabeledDestinations() {
        showShell()
        for (label in listOf("Settings", "Home", "Device", "Network", "Content")) {
            compose.onNodeWithText(label).performClick().assertIsSelected()
        }
        compose.onNodeWithText("Settings").assertExists()
    }

    @Test fun replayingTheIntroductionReturnsToOneHome() {
        showShell()
        compose.onNodeWithText("Settings").performClick()
        compose.runOnIdle { controller.navigate(OnboardingGraph) }
        compose.onNodeWithText("setup body").assertExists()
        compose.runOnIdle { com.securex.navigation.finishIntroduction(controller) }
        compose.onNodeWithText("home body").assertExists()
        compose.runOnIdle { assertEquals(false, controller.popBackStack()) }
    }

    @Test fun resultsFromHomeReplaceDetailAndReuseAnExistingReport() {
        showShell()
        compose.runOnIdle { controller.navigateToIssueDetail("USB_DEBUGGING") }
        compose.onNodeWithText("detail body").assertExists()
        compose.runOnIdle { controller.showScanResults() }
        compose.onNodeWithText("results body").assertExists()
        val report = compose.runOnIdle { controller.currentBackStackEntry }
        compose.runOnIdle { controller.navigateToIssueDetail("SECURE_LOCK") }
        compose.onNodeWithText("detail body").assertExists()
        compose.runOnIdle { controller.showScanResults() }
        compose.runOnIdle {
            assertEquals(report, controller.currentBackStackEntry)
            controller.popBackStack()
        }
        compose.onNodeWithText("home body").assertExists()
    }

    @Test fun nextReplacesDetailAndBackRestoresTheOriginalFindingsEntry() {
        showShell()
        compose.runOnIdle { controller.navigate(ActionsDestination) }
        compose.onNodeWithText("actions body").assertExists()
        val opener = compose.runOnIdle { controller.currentBackStackEntry }
        compose.runOnIdle {
            controller.navigateToIssueDetail("CAPTIVE_PORTAL", HealthPresentationCategory.NETWORK)
        }
        compose.onNodeWithText("detail body").assertExists()
        compose.runOnIdle {
            controller.showNextFinding("WIFI_SECURITY", HealthPresentationCategory.NETWORK)
        }
        compose.runOnIdle {
            val route = controller.currentBackStackEntry!!.toRoute<IssueDetailDestination>()
            assertEquals("NETWORK", route.category)
            assertEquals("WIFI_SECURITY", route.id)
            assertTrue(controller.popBackStack())
            assertEquals(opener, controller.currentBackStackEntry)
        }
        compose.onNodeWithText("actions body").assertExists()
    }

    @Test fun appAccessRetainsDeviceNavigationAndBackParent() {
        showShell()
        compose.onNodeWithText("Device").performClick()
        compose.runOnIdle {
            controller.navigate(
                PermissionInspectorDestination
            )
        }
        compose.onNodeWithText("permission workspace").assertExists()
        compose.onNodeWithText("Device").assertIsSelected()
        compose.onNodeWithText("Settings").assertExists()
        compose.runOnIdle { controller.popBackStack() }
        compose.onNodeWithText("device body").assertExists()
        compose.onNodeWithText("Device").assertIsSelected()
    }
}

/** Registers the Compose host only in Robolectric's package manager. */
class ComposeTestActivityRule : ExternalResource() {
    override fun before() {
        val context = RuntimeEnvironment.getApplication()
        shadowOf(context.packageManager).addOrUpdateActivity(
            ActivityInfo().apply {
                name = ComponentActivity::class.java.name
                packageName = context.packageName
                applicationInfo = context.applicationInfo
                exported = false
            }
        )
    }
}
