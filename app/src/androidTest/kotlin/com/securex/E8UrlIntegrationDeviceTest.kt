package com.securex

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.securex.core.ml.e8.E8UrlThreatDetector
import com.securex.core.model.EngineKind
import com.securex.core.model.Verdict
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Screenshots use public or reserved synthetic URLs with real inference. */
@RunWith(AndroidJUnit4::class)
class E8UrlIntegrationDeviceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val scenario = ActivityScenarioRule<MainActivity>(
        Intent(context, MainActivity::class.java)
    )

    @get:Rule
    val compose = AndroidComposeTestRule(activityRule = scenario, activityProvider = { rule ->
        var activity: MainActivity? = null
        rule.scenario.onActivity { activity = it }
        checkNotNull(activity)
    })

    @Test
    fun realDetectorAndScreenUseLocalCoverage() {
        compose.awaitHome()
        val detector = E8UrlThreatDetector(context)
        runBlocking {
            assertEquals(
                EngineKind.UNAVAILABLE,
                detector.analyze("https://[2001:db8::1]/").engine.kind
            )
            assertEquals(
                EngineKind.ON_DEVICE_MODEL,
                detector.analyze("https://www.wikipedia.org/").engine.kind
            )
        }
        share("https://www.wikipedia.org/")
        scanAndCapture("public-url")
        val fixtures = listOf(
            "https://paypal-verify-account-login.invalid/secure/signin",
            "http://secure-paypal-account.invalid/login/verify/password",
            "http://192.0.2.1/account/verify/login",
            "https://account-verify-security-update.invalid/payment/confirm"
        )
        val flagged = runBlocking {
            fixtures.firstOrNull { detector.analyze(it).verdict == Verdict.PHISHING }
        }
        checkNotNull(flagged) { "No synthetic fixture triggered the model warning" }
        share(flagged)
        scanAndCapture("synthetic-warning")
        val warning = compose.activity.getString(
            com.securex.core.ui.R.string.ui_verdict_phishing_title
        )
        assertTrue(compose.onAllNodesWithText(warning).fetchSemanticsNodes().isNotEmpty())
    }

    private fun share(url: String) {
        scenario.scenario.onActivity {
            it.startActivity(
                Intent(context, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    .setAction(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, url)
            )
        }
    }

    private fun scanAndCapture(name: String) {
        val analyze = compose.activity.getString(
            com.securex.feature.urlscanner.R.string.urlscanner_analyze
        )
        val scanButton = hasText(analyze) and hasClickAction()
        compose.waitUntil(20_000) {
            compose.onAllNodes(scanButton)
                .fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        }
        compose.onNode(scanButton).performClick()
        val resultTitle = compose.activity.getString(
            com.securex.feature.urlscanner.R.string.content_link_result
        )
        compose.waitUntil(20_000) {
            compose.onAllNodesWithText(resultTitle)
                .fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        }
        compose.waitForIdle()
        val directory = File(compose.activity.getExternalFilesDir(null), "e8-integration")
        check(directory.mkdirs() || directory.isDirectory)
        val image = compose.onNode(isRoot()).captureToImage().asAndroidBitmap()
        File(directory, "$name.png").outputStream().use {
            check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }
}
