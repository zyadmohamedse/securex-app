package com.securex

import android.content.Intent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Synthetic visual input only: never touches the real enforcement activity or owner's pattern. */
@RunWith(AndroidJUnit4::class)
class PatternGestureDeviceTest {
    private val scenario = ActivityScenarioRule<UiAuditActivity>(
        Intent(
            InstrumentationRegistry.getInstrumentation().targetContext,
            UiAuditActivity::class.java
        )
            .putExtra("auditConfig", "en-light")
    )

    @get:Rule val compose = AndroidComposeTestRule(scenario) { rule ->
        var activity: UiAuditActivity? = null
        rule.scenario.onActivity { activity = it }
        checkNotNull(activity)
    }

    @Test fun rapidPatternReleaseReachesSyntheticRejectionUi() {
        scenario.scenario.onActivity { it.show("app-lock-pattern") }
        compose.waitForIdle()
        compose.onNodeWithTag("lock-pattern-input").performScrollTo().performTouchInput {
            down(Offset(width / 6f, height / 6f))
            moveTo(Offset(width * 5 / 6f, height / 6f), delayMillis = 8)
            moveTo(Offset(width * 5 / 6f, height * 5 / 6f), delayMillis = 8)
            up()
        }
        compose.onNodeWithText(
            "Incorrect pattern. Try again."
        ).performScrollTo().assertIsDisplayed()
    }
}
