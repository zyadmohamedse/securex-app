package com.securex.feature.wifianalyzer

import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDateTime
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "ar", application = android.app.Application::class)
class NetworkNumberingTest {
    @get:Rule val compose = createComposeRule()

    @Test fun arabicCopyCountsAndDatesKeepLatinDigitsAndActivityContext() {
        var formatted = ""
        var activityAvailable = false
        compose.setContent {
            SecureXTheme {
                val context = LocalContext.current
                activityAvailable = generateSequence(context) {
                    (it as? android.content.ContextWrapper)?.baseContext
                }.any { it is android.app.Activity }
                formatted = stringResource(R.string.network_scan_coverage, 3, 5) +
                    secureXNumber(123) + secureXDateTime(1793145600000)
                Text(formatted)
            }
        }
        compose.runOnIdle {
            assertTrue(formatted.contains("3 من 5"))
            assertTrue(formatted.contains("123"))
            assertFalse(formatted.any { it in '٠'..'٩' || it in '۰'..'۹' })
            assertTrue(activityAvailable)
        }
    }
}
