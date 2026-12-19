package com.securex.feature.onboarding

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [28],
    qualifiers = "en-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class OnboardingAccessTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun accessChoicesRequireExplicitTapsAndCanBeDeclined() {
        val actions = mutableListOf<String>()
        val cameraDenied = mutableStateOf(false)
        val usageGranted = mutableStateOf(false)
        compose.setContent {
            SecureXTheme {
                SetupScreen(
                    onContinue = { actions += "home" },
                    onBack = {},
                    cameraDenied = cameraDenied.value,
                    usageGranted = usageGranted.value,
                    onAllowCamera = {
                        actions += "camera"
                        cameraDenied.value = true
                    },
                    onUsageSettings = {
                        actions += "usage"
                        usageGranted.value = true
                    },
                    onFirewallSetup = { actions += "firewall" },
                    onAppLockSetup = { actions += "app lock" }
                )
            }
        }

        compose.runOnIdle { assertEquals(emptyList<String>(), actions) }
        node(R.string.intro_allow_camera).performClick()
        node(R.string.intro_camera_denied).assertIsDisplayed()
        node(R.string.intro_usage).performScrollTo().performClick()
        node(R.string.intro_access_granted).assertIsDisplayed()
        node(R.string.intro_firewall).performScrollTo().performClick()
        node(R.string.intro_app_lock).performScrollTo().performClick()
        node(R.string.setup_continue).performClick()
        compose.runOnIdle {
            assertEquals(listOf("camera", "usage", "firewall", "app lock", "home"), actions)
        }
    }

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun canSkipEveryGrantAfterAnAccessFailure() {
        val actions = mutableListOf<String>()
        compose.setContent {
            SecureXTheme {
                SetupScreen(
                    onContinue = { actions += "home" },
                    onBack = {},
                    usageSettingsFailed = true,
                    onAllowCamera = { actions += "camera" },
                    onUsageSettings = { actions += "usage" }
                )
            }
        }
        node(R.string.intro_settings_failed).performScrollTo().assertIsDisplayed()
        node(R.string.setup_continue).performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf("home"), actions) }
    }

    private fun node(resource: Int) =
        compose.onNodeWithText(RuntimeEnvironment.getApplication().getString(resource))
}
