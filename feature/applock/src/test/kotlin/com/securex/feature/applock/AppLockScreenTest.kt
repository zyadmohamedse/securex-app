package com.securex.feature.applock

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.AppLockConfiguration
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class AppLockScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun galleryToggleKeepsOneLabeledControlInBothStates() {
        val checked = androidx.compose.runtime.mutableStateOf(false)
        val enabled = androidx.compose.runtime.mutableStateOf(true)
        compose.setContent {
            SecureXTheme {
                LockToggle("Biometrics", checked.value, enabled.value) {
                    checked.value = !checked.value
                }
            }
        }

        val row = compose.onNodeWithText("Biometrics")
        row.assertIsOff().performClick()
        row.assertIsOn()
        compose.runOnIdle { enabled.value = false }
        row.assertIsOn().assertIsNotEnabled()
    }

    @Test fun patternAuthenticationHasNoContinueOrLongHintAndBiometricRetryAcceptsPartialEntry() {
        var action: LockAction? = null
        compose.setContent {
            SecureXTheme {
                AppLockScreen(
                    state = AppLockUiState(
                        configuration = AppLockConfiguration(
                            loading = false,
                            configured = true,
                            biometrics = true
                        ),
                        stage = LockStage.AUTHENTICATE,
                        method = com.securex.core.domain.applock.LockMethod.PATTERN,
                        nodes = listOf(1, 2),
                        digits = 2
                    ),
                    serviceEnabled = true, biometricAvailable = true, targetLabel = null,
                    excludedPackages = emptySet(), onAction = { action = it }, onDigit = {},
                    onNode = {}, onSelect = { _, _ -> }
                )
            }
        }
        compose.onNodeWithText("Continue").assertDoesNotExist()
        compose.onNodeWithText(
            "Draw and release to continue. When tapping nodes, use Continue."
        ).assertDoesNotExist()
        compose.onNodeWithText("Unlock with biometrics")
            .performScrollTo().assertIsDisplayed().performClick()
        assertEquals(LockAction.BIOMETRIC, action)
    }

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-mdpi")
    fun permissionGrantDoesNotClaimABoundServiceOrAskToEnableAnExistingGrant() {
        var action: LockAction? = null
        compose.setContent {
            SecureXTheme {
                AppLockScreen(
                    state = AppLockUiState(
                        configuration = AppLockConfiguration(loading = false, configured = true),
                        stage = LockStage.MANAGE
                    ),
                    serviceEnabled = false, serviceAccessGranted = true,
                    biometricAvailable = false, targetLabel = null,
                    excludedPackages = emptySet(), onAction = { action = it }, onDigit = {},
                    onNode = {}, onSelect = { _, _ -> }
                )
            }
        }
        compose.onNodeWithText("Access enabled · service disconnected").assertExists()
        compose.onNodeWithText("App Lock connected").assertDoesNotExist()
        compose.onNodeWithText("Review service connection").performScrollTo().performClick()
        compose.onNodeWithText("Allow App Lock").assertExists()
        compose.onNodeWithText("Access enabled · service disconnected").assertExists()
        compose.onNodeWithText("Open Android settings to allow access").assertDoesNotExist()
        assertEquals(null, action)
        compose.onNodeWithText("Review service connection").performClick()
        compose.runOnIdle { assertEquals(LockAction.SERVICE, action) }
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Allow App Lock").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-mdpi")
    fun savedSelectionsStayVisibleWhileAndroidAccessIsOff() {
        compose.setContent {
            SecureXTheme {
                AppLockScreen(
                    state = AppLockUiState(
                        configuration = AppLockConfiguration(
                            loading = false,
                            configured = true,
                            selectedPackages = setOf("com.example.fixture")
                        ),
                        stage = LockStage.MANAGE
                    ),
                    serviceEnabled = true, serviceAccessGranted = false,
                    biometricAvailable = false, targetLabel = null,
                    excludedPackages = emptySet(), onAction = {}, onDigit = {},
                    onNode = {}, onSelect = { _, _ -> }
                )
            }
        }
        compose.onNodeWithText("App Lock is inactive").assertExists()
        compose.onNodeWithText("App Lock connected").assertDoesNotExist()
        compose.onNodeWithText("1 app selected").assertExists()
        compose.onNodeWithText("Selected").performScrollTo().assertExists()
        compose.onNodeWithText("Locked").assertDoesNotExist()
        compose.onNodeWithText("Enable App Lock in Android").performScrollTo().performClick()
        compose.onNodeWithText("Waiting for permission from Android").assertExists()
    }

    @Test fun disclosureHasExplicitConsentActionAndNoAutomaticSetup() {
        var action: LockAction? = null
        compose.setContent {
            SecureXTheme {
                AppLockScreen(
                    state = AppLockUiState(configuration = AppLockConfiguration(loading = false)),
                    serviceEnabled = false, biometricAvailable = false, targetLabel = null,
                    excludedPackages = emptySet(), onAction = { action = it }, onDigit = {},
                    onNode = {}, onSelect = { _, _ -> }
                )
            }
        }
        assertEquals(null, action)
        compose.onNodeWithText("Not now").performScrollTo().performClick()
        assertEquals(LockAction.LEAVE, action)
        compose.onNodeWithText("Agree and set up").performScrollTo().performClick()
        assertEquals(LockAction.ACCEPT, action)
    }

    @Test fun busyCredentialSubmitCannotBeRepeated() {
        compose.setContent {
            SecureXTheme {
                AppLockScreen(
                    state = AppLockUiState(
                        configuration = AppLockConfiguration(loading = false, configured = true),
                        stage = LockStage.AUTHENTICATE,
                        busy = true
                    ),
                    serviceEnabled = true, biometricAvailable = false, targetLabel = null,
                    excludedPackages = emptySet(), onAction = {}, onDigit = {}, onNode = {},
                    onSelect = { _, _ -> }
                )
            }
        }
        compose.onNodeWithText("Continue").assertDoesNotExist()
        compose.onNodeWithText("1").performScrollTo().assertIsNotEnabled()
    }

    @Test fun cooldownShowsRemainingSecondsAndDisablesPinAndPatternInput() {
        val state = androidx.compose.runtime.mutableStateOf(
            AppLockUiState(
                configuration = AppLockConfiguration(loading = false, configured = true),
                stage = LockStage.AUTHENTICATE,
                retrySeconds = 30
            )
        )
        compose.setContent {
            SecureXTheme {
                AppLockScreen(
                    state = state.value,
                    serviceEnabled = true, biometricAvailable = false, targetLabel = null,
                    excludedPackages = emptySet(), onAction = {}, onDigit = {},
                    onNode = {}, onSelect = { _, _ -> }
                )
            }
        }
        compose.onNodeWithText("Too many attempts. Try again in 30 seconds.").assertExists()
        compose.onNodeWithText("1").performScrollTo().assertIsNotEnabled()

        compose.runOnIdle {
            state.value = state.value.copy(
                method = com.securex.core.domain.applock.LockMethod.PATTERN,
                retrySeconds = 1
            )
        }
        compose.onNodeWithText("Too many attempts. Try again in 1 second.").assertExists()
        compose.onNodeWithContentDescription("Node 1").performScrollTo().assertIsNotEnabled()
        compose.runOnIdle { state.value = state.value.copy(retrySeconds = 0) }
        compose.onNodeWithText("Too many attempts. Try again in 1 second.").assertDoesNotExist()
        compose.onNodeWithContentDescription("Node 1").assertIsEnabled()
    }

    @Test fun unreadableStorageAllowsBiometricRecoveryWithoutPhoneCredential() {
        var action: LockAction? = null
        compose.setContent {
            SecureXTheme {
                AppLockScreen(
                    state = AppLockUiState(
                        configuration = AppLockConfiguration(loading = false, readFailed = true),
                        stage = LockStage.RESET
                    ),
                    serviceEnabled = false, biometricAvailable = true, targetLabel = null,
                    excludedPackages = emptySet(), onAction = { action = it }, onDigit = {},
                    onNode = {}, onSelect = { _, _ -> }
                )
            }
        }
        compose.onNodeWithText(
            "Confirm biometric and reset"
        ).performScrollTo().performClick()
        assertEquals(LockAction.RESET_BIOMETRIC, action)
    }

    @Test fun patternNodesAreAccessibleAndPhysicalOrderDoesNotMirror() {
        var node = 0
        compose.setContent {
            SecureXTheme {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalLayoutDirection provides
                        androidx.compose.ui.unit.LayoutDirection.Rtl
                ) {
                    LockSecretInput(
                        AppLockUiState(method = com.securex.core.domain.applock.LockMethod.PATTERN),
                        {},
                        {},
                        { node = it },
                        {}
                    )
                }
            }
        }
        val first = compose.onNodeWithContentDescription("Node 1")
        val third = compose.onNodeWithContentDescription("Node 3")
        org.junit.Assert.assertTrue(
            first.fetchSemanticsNode().boundsInRoot.left <
                third.fetchSemanticsNode().boundsInRoot.left
        )
        first.performClick()
        assertEquals(1, node)
    }

    @Test fun methodChoiceDispatchesAndIsDisabledDuringSave() {
        val busy = androidx.compose.runtime.mutableStateOf(false)
        var action: LockAction? = null
        compose.setContent {
            SecureXTheme {
                LockMethodChoices(com.securex.core.domain.applock.LockMethod.PIN, !busy.value) {
                    action = it
                }
            }
        }
        compose.onNodeWithText("Pattern").performClick()
        assertEquals(LockAction.PATTERN, action)
        compose.runOnIdle { busy.value = true }
        compose.onNodeWithText("Pattern").assertIsNotEnabled()
    }

    @Test fun connectedGuideReturnsToSelectionWithoutReopeningSettings() {
        var settings = 0
        var returns = 0
        compose.setContent {
            SecureXTheme {
                LockServiceGuide(
                    connected = true,
                    accessGranted = true,
                    launchBlocked = false,
                    launchFailed = false,
                    onOpenSettings = { settings++ },
                    onBack = { returns++ }
                )
            }
        }
        compose.onNodeWithText("Review service connection").assertDoesNotExist()
        compose.onNodeWithText("Choose apps").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, returns)
            assertEquals(0, settings)
        }
    }

    @Test fun managementSearchIsIntegratedAndOptionsStartCollapsed() {
        var query = ""
        var action: LockAction? = null
        compose.setContent {
            SecureXTheme {
                AppLockScreen(
                    state = AppLockUiState(
                        configuration = AppLockConfiguration(
                            loading = false,
                            configured = true,
                            recoveryReady = true
                        ),
                        stage = LockStage.MANAGE
                    ),
                    serviceEnabled = true, biometricAvailable = true, targetLabel = null,
                    excludedPackages = emptySet(), onAction = {
                        action = it
                    }, onDigit = {}, onNode = {},
                    onSelect = { _, _ -> }, onSearch = { query = it }
                )
            }
        }
        compose.onNodeWithText("Replace recovery code").assertDoesNotExist()
        compose.onNode(
            androidx.compose.ui.test.hasSetTextAction()
        ).performScrollTo().performTextInput("Example")
        assertEquals("Example", query)
        compose.onNodeWithText("Disable App Lock")
            .performScrollTo().assertIsDisplayed().performClick()
        assertEquals(LockAction.DISABLE_SCREEN, action)
    }
}
