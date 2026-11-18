package com.securex.feature.applock

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.AppLockConfiguration
import com.securex.core.domain.applock.LockMethod
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class LockInputFeedbackTest {
    @get:Rule val compose = createComposeRule()

    @Test fun patternStartsOnDownAndFastStrokeSubmitsOnceOnRelease() {
        val nodes = mutableStateOf(emptyList<Int>())
        var completions = 0
        compose.setContent {
            SecureXTheme {
                Box(Modifier.testTag("pattern")) {
                    PatternInput(
                        nodes.value,
                        true,
                        { nodes.value = nodes.value + it },
                        { completions++ }
                    )
                }
            }
        }
        compose.onNodeWithTag("pattern").performTouchInput { down(Offset(40f, 40f)) }
        compose.runOnIdle {
            assertEquals(listOf(1), nodes.value)
            assertEquals(0, completions)
        }
        compose.onNodeWithTag("pattern").performTouchInput {
            moveTo(Offset(200f, 40f), delayMillis = 8)
            up()
        }
        compose.runOnIdle {
            assertEquals(listOf(1, 2, 3), nodes.value)
            assertEquals(1, completions)
        }
    }

    @Test fun sequentialAccessibleNodesRetainExplicitCompletionWithoutVisibleContinue() {
        var completions = 0
        val nodes = mutableStateOf(emptyList<Int>())
        compose.setContent {
            SecureXTheme {
                PatternInput(nodes.value, true, { nodes.value += it }, { completions++ })
            }
        }
        for (node in listOf(1, 2, 3, 6, 9)) {
            compose.onNodeWithContentDescription("Node $node").performClick()
        }
        compose.runOnIdle { assertEquals(0, completions) }
        val actions = compose.onNodeWithTag("lock-pattern-input").fetchSemanticsNode().config[
            androidx.compose.ui.semantics.SemanticsActions.CustomActions
        ]
        compose.runOnIdle { check(actions.single { it.label == "Confirm pattern" }.action()) }
        compose.runOnIdle { assertEquals(1, completions) }
    }

    @Test fun cancelledPatternNeverSubmits() {
        var completions = 0
        compose.setContent {
            SecureXTheme {
                Box(Modifier.testTag("pattern")) {
                    PatternInput(emptyList(), true, {}, { completions++ })
                }
            }
        }
        compose.onNodeWithTag("pattern").performTouchInput {
            down(Offset(40f, 40f))
            moveTo(Offset(200f, 200f))
            cancel()
        }
        compose.runOnIdle { assertEquals(0, completions) }
    }

    @Test fun repeatedRejectionsUseHapticsEvenWhenAnimationsAreDisabled() {
        val event = mutableLongStateOf(0L)
        var pulses = 0
        val feedback = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                assertEquals(HapticFeedbackType.Reject, hapticFeedbackType)
                pulses++
            }
        }
        compose.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides feedback) {
                lockRejectionOffset(event.longValue, false)
            }
        }
        compose.runOnIdle { event.longValue = 1 }
        compose.waitForIdle()
        compose.runOnIdle { event.longValue = 1 }
        compose.waitForIdle()
        compose.runOnIdle { event.longValue = 2 }
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(2, pulses) }
    }

    @Test fun patternErrorCopyNeverMentionsPinAndNodesRemainAccessible() {
        val message = mutableStateOf(LockMessage.EMPTY)
        compose.setContent {
            SecureXTheme {
                AppLockScreen(
                    AppLockUiState(
                        configuration = AppLockConfiguration(
                            loading = false,
                            configured = true,
                            method = LockMethod.PATTERN
                        ),
                        method = LockMethod.PATTERN,
                        stage = LockStage.AUTHENTICATE,
                        message = message.value
                    ),
                    serviceEnabled = true, biometricAvailable = false, targetLabel = null,
                    excludedPackages = emptySet(), onAction = {}, onDigit = {}, onNode = {},
                    onSelect = { _, _ -> }
                )
            }
        }
        compose.onNodeWithText("Draw your pattern to continue.").assertExists()
        compose.onNodeWithText("Enter your PIN to continue.").assertDoesNotExist()
        compose.onNodeWithContentDescription("Node 1").assertExists()
        compose.runOnIdle { message.value = LockMessage.WRONG }
        compose.onNodeWithText("Incorrect pattern. Try again.").assertExists()
    }

    @Test fun validationAndVerificationKeepPatternPositionStable() {
        val state = mutableStateOf(
            AppLockUiState(
                configuration = AppLockConfiguration(
                    loading = false,
                    configured = true,
                    method = LockMethod.PATTERN
                ),
                method = LockMethod.PATTERN,
                stage = LockStage.AUTHENTICATE
            )
        )
        compose.setContent {
            SecureXTheme {
                AppLockScreen(
                    state.value, serviceEnabled = true, biometricAvailable = false,
                    targetLabel = null, excludedPackages = emptySet(), onAction = {}, onDigit = {},
                    onNode = {}, onSelect = { _, _ -> }
                )
            }
        }
        val grid = compose.onNodeWithTag("lock-pattern-input")
        grid.performScrollTo()
        val before = grid.fetchSemanticsNode().boundsInRoot.top
        compose.runOnIdle { state.value = state.value.copy(message = LockMessage.WRONG) }
        assertEquals(before, grid.fetchSemanticsNode().boundsInRoot.top)
        compose.runOnIdle {
            state.value = state.value.copy(message = LockMessage.NONE, busy = true)
        }
        assertEquals(before, grid.fetchSemanticsNode().boundsInRoot.top)
    }

    @Test fun rejectionMovesBrieflyAndNewInputStopsMotionWithoutAnotherPulse() {
        val event = mutableLongStateOf(0L)
        val active = mutableStateOf(false)
        var offset = 0f
        var pulses = 0
        val feedback = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                pulses++
            }
        }
        compose.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides feedback) {
                offset = lockRejectionOffset(event.longValue, true, active.value)
            }
        }
        compose.mainClock.autoAdvance = false
        try {
            compose.runOnIdle { event.longValue = 1 }
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
            compose.mainClock.advanceTimeBy(96)
            compose.runOnIdle {
                org.junit.Assert.assertTrue(
                    "offset=$offset, pulses=$pulses",
                    kotlin.math.abs(offset) > .1f
                )
            }
            compose.runOnIdle { active.value = true }
            compose.mainClock.advanceTimeBy(48)
            compose.runOnIdle {
                assertEquals(0f, offset)
                assertEquals(1, pulses)
            }
        } finally {
            compose.mainClock.autoAdvance = true
        }
    }
}
