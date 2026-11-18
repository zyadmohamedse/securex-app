package com.securex.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.DarkSecureXColors
import com.securex.core.designsystem.theme.LightSecureXColors
import com.securex.core.designsystem.theme.SecureXTheme
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DefaultIconContrastTest {
    @get:Rule(order = 0)
    val testActivity = object : org.junit.rules.ExternalResource() {
        override fun before() {
            val context = org.robolectric.RuntimeEnvironment.getApplication()
            org.robolectric.Shadows.shadowOf(context.packageManager).addOrUpdateActivity(
                android.content.pm.ActivityInfo().apply {
                    name = androidx.activity.ComponentActivity::class.java.name
                    packageName = context.packageName
                    applicationInfo = context.applicationInfo
                    exported = false
                }
            )
        }
    }

    @get:Rule(order = 1)
    val compose = createComposeRule()

    @Test fun defaultIconRendersWithThemeInkAndNestedSurfacesKeepTheirOwnForeground() {
        val dark = mutableStateOf(false)
        var rootColor = Color.Unspecified
        var surfaceColor = Color.Unspecified
        var iconColor = Color.Unspecified
        compose.setContent {
            SecureXTheme(darkTheme = dark.value) {
                val palette = SecureXTheme.colors
                val root = LocalContentColor.current
                SideEffect { rootColor = root }
                Column {
                    IconButton(onClick = {}, modifier = Modifier.testTag("default-icon")) {
                        val actualIconColor = LocalContentColor.current
                        SideEffect { iconColor = actualIconColor }
                        Icon(painterResource(SecureXIcons.ArrowBack), null)
                    }
                    Surface(color = palette.gold, contentColor = palette.onGold) {
                        val nested = LocalContentColor.current
                        SideEffect { surfaceColor = nested }
                    }
                }
            }
        }
        for (palette in listOf(LightSecureXColors, DarkSecureXColors)) {
            compose.runOnIdle { dark.value = palette.isDark }
            compose.waitForIdle()
            assertEquals(palette.ink, rootColor)
            assertEquals(palette.onGold, surfaceColor)
            assertTrue(contrast(rootColor, palette.canvas) >= 4.5)
            assertTrue(contrast(rootColor, palette.paper) >= 4.5)
            assertTrue(contrast(iconColor, palette.canvas) >= 4.5)
            assertTrue(contrast(iconColor, palette.paper) >= 4.5)
            assertTrue(contrast(surfaceColor, palette.gold) >= 4.5)
            val pixels = compose.onNodeWithTag("default-icon").captureToImage().toPixelMap()
            var visibleInk = false
            for (y in 0 until pixels.height) {
                for (x in 0 until pixels.width) {
                    val pixel = pixels[x, y]
                    if (pixel.alpha > .95f && abs(pixel.red - iconColor.red) < .03f &&
                        abs(pixel.green - iconColor.green) < .03f &&
                        abs(pixel.blue - iconColor.blue) < .03f
                    ) {
                        visibleInk = true
                    }
                }
            }
            assertTrue("Actual default IconButton icon must use visible ink", visibleInk)
        }
    }

    private fun contrast(foreground: Color, background: Color): Double {
        fun luminance(color: Color): Double {
            fun linear(channel: Float): Double = channel.toDouble().let {
                if (it <= .04045) it / 12.92 else ((it + .055) / 1.055).pow(2.4)
            }
            return .2126 * linear(color.red) + .7152 * linear(color.green) +
                .0722 * linear(color.blue)
        }
        val a = luminance(foreground)
        val b = luminance(background)
        return (max(a, b) + .05) / (min(a, b) + .05)
    }
}
