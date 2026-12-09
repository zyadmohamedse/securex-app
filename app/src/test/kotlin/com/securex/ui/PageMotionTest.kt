package com.securex.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.component.SecureXPageTransition
import com.securex.core.designsystem.theme.SecureXTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class PageMotionTest {
    @get:Rule val compose = createComposeRule()

    @Test fun detailEntersFromTheRightAndBackEntersFromTheLeftInLtr() {
        checkTraversal(LayoutDirection.Ltr, trailingSign = 1)
    }

    @Test fun detailEntersFromTheLeftAndBackEntersFromTheRightInRtl() {
        checkTraversal(LayoutDirection.Rtl, trailingSign = -1)
    }

    private fun checkTraversal(direction: LayoutDirection, trailingSign: Int) {
        val page = mutableIntStateOf(0)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme {
                    SecureXPageTransition(page.intValue, label = "test-pages", depth = { it }) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(if (it == 0) "Overview" else "Detail")
                        }
                    }
                }
            }
        }
        val center = centerOf("Overview")
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { page.intValue = 1 }
        compose.mainClock.advanceTimeBy(48)
        assertTrue((centerOf("Detail") - center) * trailingSign > 0f)
        compose.onNodeWithText("Overview").assertDoesNotExist()

        compose.mainClock.advanceTimeBy(300)
        compose.runOnIdle { page.intValue = 0 }
        compose.mainClock.advanceTimeBy(48)
        assertTrue((centerOf("Overview") - center) * trailingSign < 0f)
        compose.onNodeWithText("Detail").assertDoesNotExist()
    }

    private fun centerOf(text: String): Float =
        compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot.center.x
}
