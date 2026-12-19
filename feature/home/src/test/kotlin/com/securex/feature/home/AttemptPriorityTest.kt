package com.securex.feature.home

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthUiState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [28],
    qualifiers = "en-w360dp-h800dp-mdpi",
    application = android.app.Application::class
)
class AttemptPriorityTest {
    @get:Rule val compose = createComposeRule()

    private fun assertFirstHeading(text: String) {
        val headings = compose.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
        )
        headings[0].assertTextEquals(text).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        )
    }

    private fun baseline(): HealthUiState {
        val saved = runBlocking { GraduationHealthFixture().scan() }
        return HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false)
    }

    @Test fun saveFailureOwnsTheHeadlineEvenOverAClearResult() {
        val state = mutableStateOf(baseline())
        var retries = 0
        compose.setContent {
            SecureXTheme { HomeScreen(state.value, onRetry = { retries++ }) }
        }
        compose.onNodeWithText("No findings in completed checks").assertExists()
        compose.runOnIdle { state.value = state.value.copy(writeFailed = true) }
        compose.onNodeWithText("No findings in completed checks").assertDoesNotExist()
        assertFirstHeading("Couldn’t save this check")
        compose.onNodeWithText("Couldn’t save this check").assertIsDisplayed()
        compose.onNodeWithText("Previous check", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Retry").performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test fun failedAttemptLabelsOldFindingsAndKeepsTheDatedResult() {
        val old = runBlocking { GraduationHealthFixture().scan(lock = false) }
        val state = HealthUiState(
            old,
            CalculateSecurityHealth()(old),
            loading = false,
            writeFailed = true
        )
        var opened = false
        compose.setContent {
            SecureXTheme { HomeScreen(state, onOpenSecurityScore = { opened = true }) }
        }
        compose.onNodeWithText("Screen lock was off").assertDoesNotExist()
        compose.onNodeWithText("Earlier alert · ", substring = true).assertExists()
        compose.onNodeWithText("View previous check").performClick()
        compose.runOnIdle { assertEquals(true, opened) }
    }

    @Test fun failedFirstSaveDoesNotOfferResultsOrImplyFirstUse() {
        val state = HealthUiState(loading = false, writeFailed = true)
        compose.setContent { SecureXTheme { HomeScreen(state) } }
        assertFirstHeading("Couldn’t save this check")
        compose.onNodeWithText("Couldn’t save this check").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertIsDisplayed()
        compose.onNodeWithText("Start phone check").assertDoesNotExist()
        compose.onNodeWithText("Previous check", substring = true).assertDoesNotExist()
        compose.onNodeWithText("All results").assertDoesNotExist()
        compose.onNodeWithText("Changes between checks").assertDoesNotExist()
    }

    @Test fun progressUsesProcessedReadingsAndDisappearsDuringSave() {
        val saved = baseline()
        val progress =
            HealthRefreshProgress(emptySet(), requireNotNull(saved.snapshot).checks.take(2), 14)
        val state = mutableStateOf(saved.copy(busy = true, progress = progress))
        compose.setContent { SecureXTheme { HomeScreen(state.value) } }
        compose.onNodeWithText("2 of 14 processed").assertIsDisplayed()
        compose.onNodeWithText("No findings in completed checks").assertDoesNotExist()
        compose.runOnIdle {
            state.value = state.value.copy(progress = progress.copy(saving = true))
        }
        compose.onNodeWithText("2 of 14 processed").assertDoesNotExist()
        assertFirstHeading("Saving assessment…")
    }

    @Test fun savingReplacesOldSuccessRows() {
        val state = baseline().copy(
            busy = true,
            progress = HealthRefreshProgress(emptySet(), emptyList(), 14, saving = true)
        )
        compose.setContent { SecureXTheme { HomeScreen(state) } }
        assertFirstHeading("Saving assessment…")
        compose.onNodeWithText("Saving assessment…").assertIsDisplayed()
        compose.onNodeWithText("Previous check", substring = true).assertIsDisplayed()
        compose.onNodeWithText("No findings in completed checks").assertDoesNotExist()
        compose.onNodeWithText("Check again").assertDoesNotExist()
    }
}
