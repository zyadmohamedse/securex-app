package com.securex.feature.settings

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class PrivacyScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private fun verifyDisclosure(dark: Boolean) {
        val context = RuntimeEnvironment.getApplication()
        compose.setContent { SecureXTheme(darkTheme = dark) { PrivacyScreen(onBack = {}) } }
        compose.onNodeWithText(
            context.getString(R.string.gallery_privacy_url_body)
        ).performScrollTo().assertExists()
        compose.onNodeWithText(
            context.getString(R.string.privacy_content_body)
        ).assertDoesNotExist()
        compose.onNodeWithText(
            context.getString(R.string.gallery_privacy_full)
        ).performScrollTo().performClick()
        for (id in listOf(
            R.string.privacy_local_body,
            R.string.privacy_content_body,
            R.string.privacy_storage_body,
            R.string.privacy_observations_body,
            R.string.privacy_permissions_body,
            R.string.privacy_controls_body,
            R.string.privacy_limits_body
        )) {
            compose.onNodeWithText(context.getString(id)).performScrollTo().assertExists()
        }
    }

    @Test
    fun englishLightDisclosureIncludesRetentionControlsAndReleaseLimits() =
        verifyDisclosure(dark = false)

    @Test
    @Config(qualifiers = "ar")
    fun arabicDarkDisclosureIncludesAllSections() = verifyDisclosure(dark = true)
}
