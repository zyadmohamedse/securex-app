package com.securex.feature.securityscore

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.domain.health.ProjectHealthActions
import com.securex.core.model.health.HealthChange
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthTimelineEvent
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.HealthVerification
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
    qualifiers = "en-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class ResultJourneyTest {
    @get:Rule val compose = createComposeRule()
    private val fixture = GraduationHealthFixture()
    private val lock = HealthCheckId.SECURE_LOCK

    @Test fun missingReadingsOfferRecoveryWithoutClaimingSuccess() {
        val wifi = HealthCheckId.WIFI_SECURITY
        assertEquals(
            R.string.missing_connection,
            missingReadingAdvice(wifi, HealthObservation.NO_CONNECTION)
        )
        assertEquals(
            R.string.missing_wifi,
            missingReadingAdvice(wifi, HealthObservation.READ_ERROR)
        )
        assertEquals(R.string.missing_lock, missingReadingAdvice(lock, null))
        assertEquals(
            R.string.missing_special,
            missingReadingAdvice(HealthCheckId.APP_SPECIAL_CAPABILITIES, null)
        )
    }

    @Test fun wifiTypeIsPartialOnlyWhenEvidenceSupportsIt() {
        val enterprise = runBlocking { fixture.scan(wifi = WifiSecurityType.ENTERPRISE) }
        val actions = ProjectHealthActions()(enterprise)
        assertEquals(true, actions.wifiTypeOnly)
        assertEquals(listOf(HealthCheckId.WIFI_SECURITY), actions.decisionGaps)
        val missing = ProjectHealthActions()(
            enterprise.copy(
                checks = enterprise.checks.filterNot {
                    it.id == HealthCheckId.WIFI_SECURITY
                }
            )
        )
        assertEquals(false, missing.wifiTypeOnly)
        assertEquals(R.string.result_gap_count, missing.decisionGroups().first().label)
    }

    @Test fun threeCategoryLegendKeepsCountsAndLabelsInOneRow() {
        val saved = runBlocking {
            fixture.scan(usb = true, developer = true, wifi = WifiSecurityType.PERSONAL)
        }
        val actions = ProjectHealthActions()(saved)
        compose.setContent { SecureXTheme { DecisionSummary(actions) } }
        val cells = listOf("Partial · 1", "Optional · 2", "No findings · 2").map {
            compose.onNodeWithContentDescription(it).getUnclippedBoundsInRoot()
        }
        assertEquals(1, cells.map { it.top }.distinct().size)
        assertEquals(3, cells.map { it.left }.distinct().size)
    }

    @Test fun segmentsPartitionOnlyDecisionsEvenWhenAnEarlierFindingIsRetained() {
        val snapshots = runBlocking {
            listOf(
                fixture.scan(),
                fixture.scan(lock = false, wifi = WifiSecurityType.OPEN),
                fixture.scan(lock = null, wifi = WifiSecurityType.PERSONAL),
                fixture.scan(wifi = WifiSecurityType.PERSONAL),
                fixture.scan(usb = true, developer = true, portal = true, validated = false)
            )
        }
        snapshots.forEachIndexed { index, saved ->
            val actions = ProjectHealthActions()(saved)
            val ids = actions.decisionGroups().flatMap { it.ids }
            assertEquals(5, ids.size)
            assertEquals(10, actions.informational.size)
            assertEquals(HealthCheckId.entries.toSet(), (ids + actions.informational).toSet())
            assertEquals(listOf(5, 5, 3, 4, 5)[index], actions.assessed.size)
            assertEquals(listOf(0, 0, 2, 1, 0)[index], actions.unanswered.size)
            if (index == 2) assertEquals(2, actions.previous.size)
            if (index == 4) assertEquals(0, actions.findings.size)
        }
    }

    @Test fun disclosureSeparatesContextFromActionsAndOpensTheRightFinding() {
        val saved = runBlocking { fixture.scan(lock = false, wifi = WifiSecurityType.PERSONAL) }
        var opened: String? = null
        compose.setContent {
            SecureXTheme {
                SecurityScoreScreen(saved.ui(), {}, {}, {}, { opened = it })
            }
        }
        compose.onNodeWithText("All results").assertExists()
        compose.onNodeWithText("Look for WPA2", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Review screen lock").assertHeightIsAtLeast(48.dp).performClick()
        compose.runOnIdle { assertEquals(lock.name, opened) }
        compose.onNodeWithText(
            "Personal (PSK)",
            substring = true
        ).assertHasClickAction().performClick()
        compose.onNodeWithText("Personal (PSK)", substring = true).assertExists()
        compose.onNodeWithText("Look for WPA2", substring = true).assertExists()
        compose.onNodeWithTag("segment-VALIDATED_CONNECTIVITY").assertDoesNotExist()
        compose.onNodeWithTag("segment-CAPTIVE_PORTAL").assertDoesNotExist()
        compose.onNodeWithText("Details").performScrollTo().performClick()
        compose.onNodeWithTag("reading-APP_PERMISSION_GRANTS").performScrollTo().assertExists()
        compose.onNodeWithTag("segment-APP_PERMISSION_GRANTS").assertDoesNotExist()
        compose.onNodeWithText("Scan details and storage").performScrollTo().assertExists()
        compose.onNodeWithText("Assessed 4 · Informational 10 · Unanswered 1").assertExists()
        compose.onNodeWithText("Unassessed 9", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Technical record").performScrollTo().performClick()
        compose.onNodeWithText("Unassessed 9", substring = true).assertExists()
        compose.onNodeWithText("Raw totals include", substring = true).assertExists()
        compose.onNodeWithText(
            "aggregate counts",
            substring = true
        ).performScrollTo().assertExists()
    }

    @Test fun scopedEmptyViewStillShowsOptionalReviewAndMissingChecks() {
        val saved = runBlocking { fixture.scan(usb = true, wifi = WifiSecurityType.PERSONAL) }
        val filter = mutableStateOf<HealthPresentationCategory?>(HealthPresentationCategory.DEVICE)
        compose.setContent {
            SecureXTheme {
                ActionCenterScreen(
                    ActionCenterUiState(saved.ui()),
                    {},
                    {},
                    {},
                    {},
                    {},
                    filter = filter.value,
                    onFilter = { filter.value = it }
                )
            }
        }
        compose.onNodeWithText("No open device actions in this scan.").assertExists()
        compose.onNodeWithText("Optional review").assertHasClickAction()
        compose.onNodeWithText("Network").performClick().assertIsSelected()
        compose.onNodeWithText("No open network actions in this scan.").assertExists()
        compose.onNodeWithText("Incomplete checks").assertHasClickAction()
        compose.onNodeWithText("Optional review").assertDoesNotExist()
    }

    @Test fun manualPathAndStaleComparisonCannotConfirmAMismatchedSave() {
        val earlier = runBlocking { fixture.scan(lock = false) }
        val other = runBlocking { fixture.scan() }
        val state = mutableStateOf(earlier.ui())
        compose.setContent {
            SecureXTheme { IssueDetailScreen(lock.name, state.value, {}, {}) }
        }
        compose.onNodeWithText("Choose a PIN", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Manual steps").performScrollTo().performClick()
        compose.onNodeWithText("Choose a PIN", substring = true).performScrollTo().assertExists()
        val proof =
            HealthVerification(
                lock,
                earlier.checks.first {
                    it.id == lock
                },
                earlier.checkedAtMillis,
                other
            )
        compose.runOnIdle { state.value = earlier.ui().copy(verification = proof) }
        compose.onNodeWithText("Screen lock is now enabled").assertDoesNotExist()
        compose.runOnIdle {
            state.value =
                other.copy(checks = other.checks.reversed()).ui().copy(verification = proof)
        }
        compose.onNodeWithText("Screen lock is now enabled").assertExists()
        compose.runOnIdle {
            state.value = other.ui().copy(verification = proof, writeFailed = true)
        }
        compose.onNodeWithText("Screen lock is now enabled").assertDoesNotExist()
    }

    @Test fun filteredNetworkCannotAdvanceToDeviceAndShowsTheOriginalConcern() {
        val original = runBlocking { fixture.scan(lock = false, wifi = WifiSecurityType.OPEN) }
        val partial = runBlocking { fixture.scan(lock = false, wifi = WifiSecurityType.PERSONAL) }
        val final = runBlocking { fixture.scan(lock = false, wifi = WifiSecurityType.WPA3) }
        val wifi = HealthCheckId.WIFI_SECURITY
        val state = mutableStateOf(
            partial.ui().copy(
                verification = HealthVerification(
                    id = wifi,
                    previous = original.checks.first { it.id == wifi },
                    observedAt = original.checkedAtMillis,
                    saved = partial
                )
            )
        )
        compose.setContent {
            SecureXTheme {
                IssueDetailScreen(
                    wifi.name,
                    state.value,
                    {},
                    {},
                    category = HealthPresentationCategory.NETWORK
                )
            }
        }
        compose.onNodeWithText("Could not verify this finding").assertExists()
        compose.onNodeWithText("Open, without Wi-Fi link encryption").assertExists()
        compose.onNodeWithText("Personal (PSK)", substring = true).assertExists()
        compose.runOnIdle {
            state.value = final.ui().copy(
                verification = HealthVerification(
                    id = wifi,
                    previous = null,
                    observedAt = original.checkedAtMillis,
                    saved = final
                )
            )
        }
        compose.onNodeWithText("WPA3 reported", substring = true).assertExists()
        compose.onNodeWithText("Earlier finding").assertExists()
        compose.onNodeWithText("Next · Secure screen lock").assertDoesNotExist()
        compose.onNodeWithText("Historical network observation", substring = true).assertExists()
    }

    @Test fun appReviewIsSeparateFromTheSavedDecisionCountAndOnlyOnSecurity() {
        val saved = runBlocking { fixture.scan() }
        compose.setContent {
            SecureXTheme {
                SecurityScoreScreen(
                    saved.ui(),
                    {},
                    {},
                    {},
                    {},
                    onManualCheck = { true },
                    appReview = { at -> androidx.compose.material3.Text("Session $at") }
                )
            }
        }
        val label = "Session ${saved.checkedAtMillis}"
        compose.onNodeWithText(label).performScrollTo().assertExists()
        compose.onNodeWithText("Details").performScrollTo().performClick()
        compose.onNodeWithText(label).assertDoesNotExist()
        compose.onNodeWithText("Tools").performScrollTo().performClick()
        compose.onNodeWithText(label).assertDoesNotExist()
    }

    @Test fun manualChecksRequireAnExplicitTapAndRecoverFromMissingSettings() {
        val saved = runBlocking { fixture.scan() }
        val opened = mutableListOf<ManualCheck>()
        compose.setContent {
            SecureXTheme {
                SecurityScoreScreen(
                    saved.ui(),
                    {},
                    {},
                    {},
                    {},
                    onManualCheck = {
                        opened += it
                        it != ManualCheck.DISPLAY
                    }
                )
            }
        }
        compose.onNodeWithText("Tools").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(emptyList<ManualCheck>(), opened) }
        compose.onNodeWithText("Screen timeout").performScrollTo().performClick()
        compose.onNodeWithText("Could not open settings", substring = true).assertExists()
        compose.onNodeWithText("Automatic time").performScrollTo().performClick()
        compose.onNodeWithText("Could not open settings", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Software updates").performScrollTo().performClick()
        compose.runOnIdle {
            val expected = listOf(ManualCheck.DISPLAY, ManualCheck.CLOCK, ManualCheck.UPDATES)
            assertEquals(expected, opened)
        }
    }

    @Test fun verifiedUsbUsesResultsInsteadOfSystemBack() {
        val id = HealthCheckId.USB_DEBUGGING
        val before = runBlocking { fixture.scan(usb = true) }
        val after = runBlocking { fixture.scan(usb = false) }
        val proof = HealthVerification(
            id = id,
            previous = before.checks.single { it.id == id },
            observedAt = before.checkedAtMillis,
            saved = after
        )
        var results = 0
        compose.setContent {
            SecureXTheme {
                IssueDetailScreen(
                    id.name,
                    after.ui().copy(verification = proof),
                    onBack = { error("Wrong destination") },
                    onAction = {},
                    onResults = { results++ }
                )
            }
        }
        compose.onNodeWithText("Disabled at the latest check").assertExists()
        compose.onNodeWithText("Back to results").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, results) }
    }

    @Test fun wepGuidanceOnlyAppearsWithCurrentEvidence() {
        val wep = runBlocking { fixture.scan(wifi = WifiSecurityType.WEP) }
        val state = mutableStateOf(wep.ui())
        compose.setContent {
            SecureXTheme {
                IssueDetailScreen(HealthCheckId.WIFI_SECURITY.name, state.value, {}, {})
            }
        }
        compose.onNodeWithText("WEP encryption is weak", substring = true).assertExists()
        val next = runBlocking { fixture.scan(wifi = WifiSecurityType.PERSONAL) }
        compose.runOnIdle { state.value = next.ui() }
        compose.onNodeWithText("WEP encryption is weak", substring = true).assertDoesNotExist()
    }

    @Test fun oldPolicyAppearsOnceAndLegacyEventsRemainNeutral() {
        val events = listOf(HealthCheckId.WIFI_SECURITY, HealthCheckId.APP_PERMISSION_GRANTS).map {
            HealthTimelineEvent(it, HealthChange.FINDING_CLEARED, 1000L, "old-policy")
        }
        compose.setContent {
            SecureXTheme {
                HealthTimelineScreen(HealthTimelineUiState(false, events = events), {}, {})
            }
        }
        compose.onAllNodesWithText("old-policy", substring = true).assertCountEquals(1)
        compose.onNodeWithText("Earlier app access observation").assertExists()
        compose.onNodeWithText("different network", substring = true).assertExists()
        compose.onNodeWithText("Cleared in a later scan").assertDoesNotExist()
    }
}

internal fun HealthSnapshot.ui() =
    HealthUiState(this, CalculateSecurityHealth()(this), loading = false)
