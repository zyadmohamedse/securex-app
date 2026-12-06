package com.securex

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.securex.core.designsystem.theme.withLatinDigits
import com.securex.feature.urlscanner.R as UrlR
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Opt-in test. Its isolated backend starts with 49 of 50 daily lookups used. */
@RunWith(AndroidJUnit4::class)
class WebRiskQuotaDeviceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val scenario =
        ActivityScenarioRule<MainActivity>(Intent(context, MainActivity::class.java))

    @get:Rule
    val compose = AndroidComposeTestRule(activityRule = scenario, activityProvider = { rule ->
        var activity: MainActivity? = null
        rule.scenario.onActivity { activity = it }
        checkNotNull(activity)
    })

    @Test
    fun usesCombinedScanThenFallsBackAtDailyLimit() {
        org.junit.Assume.assumeTrue(
            InstrumentationRegistry.getArguments().getString("webRiskPilot") == "true"
        )
        share("http://testsafebrowsing.appspot.com/s/phishing.html")
        val scan = label(UrlR.string.urlscanner_analyze)
        val lastRemaining = allowance(1)
        await(lastRemaining)
        compose.onNode(hasText(scan) and hasClickAction()).assertIsEnabled().performClick()
        await(label(com.securex.core.ui.R.string.ui_verdict_phishing_title))
        await(allowance(0))
        capture("online-match")

        share("https://www.wikipedia.org/")
        await(scan)
        compose.onNode(hasText(scan) and hasClickAction()).assertIsEnabled().performClick()
        val limit = label(UrlR.string.urlscanner_online_limit)
        await(limit)
        await(label(com.securex.core.ui.R.string.ui_verdict_uncertain_title))
        compose.onNodeWithText(limit).performScrollTo()
        capture("daily-limit")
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

    private fun label(id: Int): String = compose.activity.getString(id)

    private fun allowance(remaining: Int): String =
        String.format(
            compose.activity.resources.configuration.locales[0].withLatinDigits(),
            label(UrlR.string.urlscanner_online_remaining),
            remaining,
            50
        )

    private fun await(label: String) = compose.waitUntil(25_000) {
        compose.onAllNodesWithText(label)
            .fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
    }

    private fun capture(name: String) {
        val directory = File(compose.activity.getExternalFilesDir(null), "webrisk-integration")
        check(directory.mkdirs() || directory.isDirectory)
        val image = compose.onNode(isRoot()).captureToImage().asAndroidBitmap()
        File(directory, "$name.png").outputStream().use {
            check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }
}
