package com.securex

import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthUiState
import com.securex.feature.home.HomeDestination
import com.securex.feature.home.RenderHomeAudit
import com.securex.ui.SecureXNavigationShell
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The B2 sample in the real tab shell at the reference density, without system chrome. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [28],
    qualifiers = "ar-w412dp-h892dp-xxhdpi",
    application = android.app.Application::class
)
class HomeReferenceTest {
    @get:Rule(order = 0)
    val activity = object : ExternalResource() {
        override fun before() {
            val context = RuntimeEnvironment.getApplication()
            shadowOf(context.packageManager).addOrUpdateActivity(
                ActivityInfo().apply {
                    name = ComponentActivity::class.java.name
                    packageName = context.packageName
                    applicationInfo = context.applicationInfo
                    exported = false
                }
            )
        }
    }

    @get:Rule(order = 1)
    val compose = createComposeRule()

    @Test fun approvedArabicReference() {
        val sample = runBlocking {
            GraduationHealthFixture().scan(lock = false, wifi = WifiSecurityType.PERSONAL)
        }
        val time = 1_797_324_000_000L
        val saved = sample.copy(
            checkedAtMillis = time,
            issues = sample.issues.map { it.copy(observedAtMillis = time) }
        )
        val state = HealthUiState(saved, CalculateSecurityHealth()(saved), loading = false)
        val dark = mutableStateOf(true)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SecureXTheme(darkTheme = dark.value) {
                    val controller = rememberNavController()
                    SecureXNavigationShell(controller) { modifier ->
                        NavHost(
                            controller,
                            startDestination = HomeDestination,
                            modifier = modifier
                        ) {
                            composable<HomeDestination> { RenderHomeAudit("home", state) }
                        }
                    }
                }
            }
        }
        val dir = File(requireNotNull(System.getProperty("user.dir")))
        val root = generateSequence(dir) { it.parentFile }
            .first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/graduation-stage-4a/native").apply { mkdirs() }
        for (night in listOf(true, false)) {
            compose.runOnIdle { dark.value = night }
            val expected = listOf(
                "توجد نتائج تحتاج إلى مراجعة.",
                "كل النتائج",
                "ملف تطبيق",
                "الإعدادات"
            )
            for (text in expected) {
                compose.onNodeWithText(text).assertIsDisplayed()
            }
            val image = compose.onRoot().captureToImage().asAndroidBitmap()
            try {
                assertEquals(1236, image.width)
                assertEquals(2676, image.height)
                val name = if (night) "dark" else "light"
                File(output, "SecureX-Home-$name.png").outputStream().use {
                    check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            } finally {
                image.recycle()
            }
        }
    }
}
