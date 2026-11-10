package com.securex.feature.wifianalyzer

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceCheck
import com.securex.core.domain.health.RouterServiceResult
import com.securex.core.domain.health.SecureConnectionResult
import com.securex.core.model.health.WifiSecurityType
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Actual Compose code and existing domain codes; no network requests or phone acceptance. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [28],
    qualifiers = "ar-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class NetworkCodePreviewTest {
    @get:Rule val compose = createComposeRule()

    @Test fun nativeCodeRendersAndUsesActualActionCallbacks() {
        val page = mutableStateOf(CodeNetworkPage.READY)
        val dark = mutableStateOf(false)
        var settingsRequests = 0
        val state = networkFixture(WifiSecurityType.OPEN)
        val working = NetworkTestSession(
            work = NetworkWork.ROUTER,
            routerAuthorized = true,
            routerActive = RouterService.FTP,
            routerResults = listOf(
                RouterServiceCheck(RouterService.TELNET, RouterServiceResult.NOT_REACHABLE)
            )
        )
        val completed =
            NetworkTestSession(
                result = SecureConnectionResult.VERIFIED,
                checkedAtMillis = 1793145600000
            )
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SecureXTheme(darkTheme = dark.value) {
                    NetworkCodePreview(
                        page.value, state,
                        if (page.value == CodeNetworkPage.WORKING) working else completed,
                        onScan = { page.value = CodeNetworkPage.WORKING },
                        onSettings = { settingsRequests++ },
                        onCancel = { page.value = CodeNetworkPage.READY },
                        onAdditional = { page.value = CodeNetworkPage.ADDITIONAL },
                        onDetails = { page.value = CodeNetworkPage.DETAILS },
                        onBack = { page.value = CodeNetworkPage.RESULT }
                    )
                }
            }
        }
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/network-code-preview/native").apply { mkdirs() }
        for (theme in listOf(false, true)) {
            for (screen in listOf(
                CodeNetworkPage.READY,
                CodeNetworkPage.WORKING,
                CodeNetworkPage.RESULT,
                CodeNetworkPage.ADDITIONAL
            )) {
                compose.runOnIdle {
                    page.value = screen
                    dark.value = theme
                }
                val image = compose.onRoot().captureToImage().asAndroidBitmap()
                File(
                    output,
                    "ar-${if (theme) "dark" else "light"}-${screen.name.lowercase()}.png"
                ).outputStream().use {
                    check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            }
        }
        compose.runOnIdle { page.value = CodeNetworkPage.RESULT }
        compose.onNodeWithText("اختيار اتصال آخر").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, settingsRequests) }
        compose.onNodeWithText("حماية إضافية").performScrollTo().performClick()
        compose.onNodeWithText("اختر WPA3 إن كان متاحًا.", substring = true).assertExists()
        compose.onNodeWithText("تقوية تشفير Wi-Fi").performScrollTo().performClick()
        compose.onNodeWithText("اختر WPA3 إن كان متاحًا.", substring = true).assertDoesNotExist()
    }
}
