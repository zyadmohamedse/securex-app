package com.securex.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.component.SecureXPageTransition
import com.securex.core.designsystem.component.secureXDetailOffset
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
    @get:Rule(order = 0)
    val testActivity = ComposeTestActivityRule()

    @get:Rule(order = 1)
    val compose = createComposeRule()

    @Test fun ltrUsesTheRightSideForDetailsAndReturnsToOverview() {
        checkTraversal(LayoutDirection.Ltr, trailingSign = 1)
    }

    @Test fun rtlUsesTheLeftSideForDetailsAndReturnsToOverview() {
        checkTraversal(LayoutDirection.Rtl, trailingSign = -1)
    }

    private fun checkTraversal(direction: LayoutDirection, trailingSign: Int) {
        val page = mutableIntStateOf(0)
        var distance = 0
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme {
                    val detailOffset = secureXDetailOffset()
                    SideEffect { distance = detailOffset }
                    SecureXPageTransition(page.intValue, label = "test-pages", depth = { it }) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                if (it == 0) "Overview" else "Detail",
                                modifier = Modifier.clickable { page.intValue = 1 - it }
                            )
                        }
                    }
                }
            }
        }
        compose.runOnIdle { assertTrue(distance * trailingSign > 0) }
        compose.onNodeWithText("Overview").performClick()
        compose.onNodeWithText("Detail").assertIsDisplayed()
        compose.onNodeWithText("Overview").assertDoesNotExist()

        compose.onNodeWithText("Detail").performClick()
        compose.onNodeWithText("Overview").assertIsDisplayed()
        compose.onNodeWithText("Detail").assertDoesNotExist()
    }
}
