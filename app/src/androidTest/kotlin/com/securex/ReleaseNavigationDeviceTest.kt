package com.securex

import android.content.Intent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Runs the real app/Hilt graph. Use a dedicated test installation; never resets storage. */
@RunWith(AndroidJUnit4::class)
class ReleaseNavigationDeviceTest {
    // ActivityScenario matches intent metadata; MainActivity intentionally sanitizes to this shape.
    private val activityScenario = ActivityScenarioRule<MainActivity>(
        Intent(InstrumentationRegistry.getInstrumentation().targetContext, MainActivity::class.java)
    )

    @get:Rule
    val compose = AndroidComposeTestRule(
        activityRule = activityScenario,
        activityProvider = { rule ->
            var activity: MainActivity? = null
            rule.scenario.onActivity { activity = it }
            checkNotNull(activity)
        }
    )

    private fun label(id: Int): String = compose.activity.getString(id)

    private fun tab(id: Int) = compose.onNode(
        hasText(label(id)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected)
    )

    private fun awaitHome() {
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithText(label(R.string.nav_home)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun apkCheckOpensFromContentWithExplicitReferenceChoice() {
        awaitHome()
        tab(R.string.nav_content).performClick()
        val title = label(com.securex.feature.analyze.R.string.apk_check_title)
        compose.onNodeWithText(title).performScrollTo().performClick()
        compose.onNodeWithText(title).assertExists()
        val signal = label(com.securex.feature.analyze.R.string.apk_reference_signal)
        compose.onNodeWithText(signal).performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithText(label(com.securex.feature.analyze.R.string.apk_choose))
            .assertIsEnabled()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText(title).assertExists()
    }

    @Test
    fun existingCameraGrantSurvivesQrReentryWithoutRequestUi() {
        assumeTrue(
            compose.activity.checkSelfPermission(android.Manifest.permission.CAMERA) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        )
        awaitHome()
        repeat(2) {
            if (it == 0) tab(R.string.nav_content).performClick()
            compose.onNodeWithText(label(com.securex.feature.urlscanner.R.string.content_segment_qr))
                .performScrollTo().performClick()
            compose.onNodeWithText(label(com.securex.feature.urlscanner.R.string.qr_allow))
                .assertDoesNotExist()
            compose.onNodeWithText(label(com.securex.feature.urlscanner.R.string.content_qr_manually))
                .assertExists()
            compose.activityRule.scenario.onActivity { activity -> activity.onBackPressedDispatcher.onBackPressed() }
            tab(R.string.nav_content).assertIsSelected()
        }
    }

    @Test
    fun fiveTabsAndFocusedDataControlsRestoreToSettings() {
        awaitHome()
        val dataControls = label(com.securex.feature.settings.R.string.data_title)
        val historyConsent = label(com.securex.feature.settings.R.string.history_enable)
        for (destination in listOf(
            R.string.nav_settings,
            R.string.nav_device,
            R.string.nav_network,
            R.string.nav_content,
            R.string.nav_home
        )) {
            tab(destination).performClick().assertIsSelected()
            tab(R.string.nav_settings).assertExists()
        }
        tab(R.string.nav_settings).performClick().assertIsSelected()
        compose.onNodeWithText(dataControls).performScrollTo().performClick()
        compose.onNodeWithText(historyConsent).performScrollTo().assertExists()
        tab(R.string.nav_settings).assertDoesNotExist()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText(historyConsent).performScrollTo().assertExists()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        tab(R.string.nav_settings).assertIsSelected()
        compose.onNodeWithText(dataControls).performScrollTo().assertExists()
    }

    @Test
    fun externalTextIsRemovedFromActivityIntentAndRepeatedSharesOwnContent() {
        awaitHome()
        fun share(text: String, title: Int) {
            compose.activityRule.scenario.onActivity {
                it.startActivity(
                    Intent(it, MainActivity::class.java).apply {
                        action = Intent.ACTION_SEND
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                        addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                )
            }
            compose.waitForIdle()
            compose.onAllNodesWithText(label(title))[0].assertExists()
            tab(R.string.nav_content).assertDoesNotExist()
            compose.activityRule.scenario.onActivity {
                assertNull(it.intent.getCharSequenceExtra(Intent.EXTRA_TEXT))
            }
        }
        val link = com.securex.feature.urlscanner.R.string.urlscanner_title
        share("https://example.com/phase9?synthetic=one", link)
        share("https://example.com/phase9?synthetic=two", link)
        share("Synthetic message: inspect https://example.com/phase9", com.securex.feature.smsscanner.R.string.smsscanner_title)
    }
}
