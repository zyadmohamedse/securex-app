package com.securex.feature.home

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.ui.health.HealthUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class HomeScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun anAttemptedButUnassessedDomainDoesNotClaimItWasNeverChecked() {
        val snapshot = HealthSnapshot(
            checkedAtMillis = 1000,
            policyVersion = "test",
            checks = emptyList(),
            issues = emptyList()
        )
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    {},
                    {},
                    {},
                    {},
                    {},
                    state = HealthUiState(
                        snapshot = snapshot,
                        summary = CalculateSecurityHealth()(snapshot),
                        loading = false
                    )
                )
            }
        }
        compose.onNodeWithText("Not checked yet").assertDoesNotExist()
        compose.onNodeWithText("Readings without an assessment").assertExists()
    }

    @Test fun refreshDisabledDuringLoadingAndBusyThenDispatchesWhenReady() {
        val state = mutableStateOf(HealthUiState())
        var refreshes = 0
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    {},
                    {},
                    {},
                    {},
                    {},
                    state = state.value,
                    onRefresh = { refreshes++ }
                )
            }
        }
        compose.onNodeWithText("Start checking").performScrollTo().assertIsNotEnabled()
        compose.runOnIdle { state.value = HealthUiState(loading = false, busy = true) }
        compose.onNodeWithText("Checking now").assertIsNotEnabled()
        compose.runOnIdle { state.value = HealthUiState(loading = false) }
        compose.onNodeWithText("Start checking").performClick()
        compose.runOnIdle { assertEquals(1, refreshes) }
    }

    @Test fun quickToolsHaveDirectLabeledCallbacks() {
        var qr = 0
        var sms = 0
        var actions = 0
        var settings = 0
        compose.setContent {
            SecureXTheme {
                HomeScreen(
                    {}, {}, {}, {}, {},
                    state = HealthUiState(loading = false), onOpenQrScanner = { qr++ },
                    onOpenSmsScanner = {
                        sms++
                    }, onOpenActions = { actions++ }, onOpenSettings = { settings++ }
                )
            }
        }
        compose.onNodeWithText("QR code").performScrollTo().performClick()
        compose.onNodeWithText("Message").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf(1, 1), listOf(qr, sms)) }
    }
}
