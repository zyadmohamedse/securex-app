package com.securex.feature.applock

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXSymbol
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.AppLockConfiguration
import com.securex.core.domain.applock.LockMethod
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Each scenario is synthetic. No real inventory or credential is captured. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ProtectionGalleryTest {
    @get:Rule val compose = createComposeRule()

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabic() = render("ar", true)

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-mdpi")
    fun english() = render("en", false)

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun largeArabic() = render("large-ar", true, 2f)

    @Test
    @Config(qualifiers = "en-w320dp-h640dp-mdpi")
    fun narrowEnglish() = render("narrow-en", false, 1.6f)

    @Test
    @Config(qualifiers = "ar-w800dp-h360dp-land-mdpi")
    fun landscape() = render("wide-ar", true)

    private fun render(prefix: String, rtl: Boolean, scale: Float = 1f) {
        val screen = mutableStateOf("consent")
        val dark = mutableStateOf(true)
        val cases = listOf("consent", "pin", "pattern", "challenge", "manage", "reset", "disable")
        val extra =
            listOf(
                "privacy",
                "confirm",
                "wrong",
                "cooldown",
                "blocked",
                "activation",
                "denied",
                "options",
                "methods",
                "code",
                "unreadable",
                "disconnected"
            )
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalDensity provides Density(density.density, scale)
            ) {
                SecureXTheme(darkTheme = dark.value) {
                    key(screen.value, dark.value) { SampleScreen(screen.value, rtl) }
                }
            }
        }
        for (night in listOf(true, false)) {
            val theme = if (night) "dark" else "light"
            for (case in if (prefix in listOf("ar", "en")) cases + extra else cases) {
                compose.runOnIdle {
                    screen.value = case
                    dark.value = night
                }
                val name = "$prefix-$theme-$case"

                when (case) {
                    "options", "methods", "privacy" -> {
                        val label = when (case) {
                            "options" -> R.string.lock_protection_options
                            "methods" -> R.string.lock_methods_heading
                            else -> R.string.lock_privacy_fold
                        }
                        compose.onNodeWithText(text(label)).performScrollTo().performClick()
                        if (case == "options") {
                            compose.onNodeWithText(text(R.string.lock_gallery_disable_entry))
                                .performScrollTo()
                        }
                        if (case == "privacy") {
                            compose.onNodeWithText(text(R.string.lock_privacy_storage))
                                .performScrollTo()
                        }
                    }
                }
                capture(name)
                if (case == "manage") {
                    val filter = compose.onNodeWithText(text(R.string.lock_not_selected))
                    filter.performScrollTo().assertIsDisplayed().performClick()
                    compose.onNodeWithText(if (rtl) "الصور" else "Photos").assertDoesNotExist()
                    val remaining = if (rtl) "المحادثات" else "Messages"
                    compose.onNodeWithText(remaining).performScrollTo().assertIsDisplayed()
                    capture("$name-filter")
                }
                val action = when (case) {
                    "consent" -> R.string.lock_decline
                    "disable" -> R.string.lock_gallery_disable_confirm
                    "manage" -> R.string.lock_gallery_disable_entry
                    "reset" -> R.string.lock_cancel
                    "challenge" -> R.string.lock_forgot
                    else -> null
                }
                if (action != null) {
                    compose.onNodeWithText(text(action)).performScrollTo().assertIsDisplayed()
                    if (case == "consent" || case == "disable") capture("$name-actions")
                }
            }
        }
    }

    @Composable
    private fun SampleScreen(case: String, rtl: Boolean) {
        if (case == "activation" || case == "denied") {
            LockServiceGuide(false, false, false, case == "denied", {}, {})
            return
        }
        val stage = when (case) {
            "consent", "privacy" -> LockStage.DISCLOSURE
            "pin", "pattern" -> LockStage.CREATE
            "confirm" -> LockStage.CONFIRM
            "challenge", "cooldown", "wrong" -> LockStage.AUTHENTICATE
            "code" -> LockStage.RECOVERY_CODE
            "reset" -> LockStage.RESET
            "disable" -> LockStage.DISABLE
            else -> LockStage.MANAGE
        }
        val app = InspectedApp(
            packageName = "example.photos",
            displayName = if (rtl) "الصور" else "Photos",
            grantedClusters = emptySet(),
            declaredSpecialAccess = emptySet(),
            installSource = InstallSourceStatus.UNKNOWN
        )
        val config = AppLockConfiguration(
            loading = false,
            readFailed = case == "unreadable",
            configured = true,
            biometrics = true,
            recoveryReady = true,
            selectedPackages = setOf(app.packageName)
        )
        val state = AppLockUiState(
            configuration = config,
            stage = stage,
            method = if (case == "pattern") LockMethod.PATTERN else LockMethod.PIN,
            message = if (case == "wrong") LockMessage.WRONG else LockMessage.NONE,
            retrySeconds = if (case == "cooldown") 30 else 0,
            recoveryCode = if (case == "code") "DEADBEAF00000000DEADBEAF00000000" else "",
            apps = listOf(
                app,
                app.copy(
                    packageName = "example.chat",
                    displayName = if (rtl) "المحادثات" else "Messages"
                )
            )
        )
        AppLockScreen(
            state, serviceEnabled = case != "disconnected",
            biometricAvailable = true, targetLabel = app.displayName, excludedPackages = emptySet(),
            targetPackage = app.packageName, onAction = {}, onDigit = {}, onNode = {},
            onSelect = { _, _ -> }, serviceAccessGranted = true,
            serviceLaunchBlocked = case == "blocked",
            appIcon = {
                SecureXSymbol(
                    if (it == app.packageName) {
                        Art.drawable.sx_solar_media
                    } else {
                        Art.drawable.sx_solar_chat
                    }
                )
            }
        )
    }

    private fun text(id: Int) = RuntimeEnvironment.getApplication().getString(id)

    private fun capture(name: String) {
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }.first { File(it, "settings.gradle.kts").isFile }
        val out = File(root, "output/graduation-stage-4a/device").apply { mkdirs() }
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        try {
            File(out, "$name.png").outputStream().use {
                check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally {
            image.recycle()
        }
    }
}
