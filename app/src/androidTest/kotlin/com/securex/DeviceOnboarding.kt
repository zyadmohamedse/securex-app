package com.securex

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.securex.feature.onboarding.R as OnboardingR

/** Prepare a fresh installation through its welcome screen, leaving optional access untouched. */
internal fun AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>.awaitHome() {
    val home = onAllNodes(
        hasText(activity.getString(R.string.nav_home)) and
            SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected)
    )
    val continueToHome = onAllNodes(
        hasText(activity.getString(OnboardingR.string.setup_continue)) and hasClickAction()
    )
    val next = onAllNodes(
        hasText(activity.getString(OnboardingR.string.consumer_next)) and hasClickAction()
    )
    waitUntil(15_000) {
        home.fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() ||
            next.fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() ||
            continueToHome.fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
    }
    if (home.fetchSemanticsNodes(atLeastOneRootRequired = false).isEmpty()) {
        if (next.fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()) {
            next[0].performClick()
            waitUntil(15_000) {
                continueToHome.fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
            }
        }
        continueToHome[0].performClick()
        waitUntil(15_000) { home.fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
    }
}
