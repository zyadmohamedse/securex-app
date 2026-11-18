package com.securex.feature.permissioninspector

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.AppInspection
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.PermissionCluster
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Host-rendered Compose review artifact, not a device acceptance result. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [28],
    qualifiers = "en-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class ConsumerAccessRenderTest {
    @get:Rule val compose = createComposeRule()

    @Test fun englishHostRenders() = render("en", LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicHostRenders() = render("ar", LayoutDirection.Rtl)

    private fun render(locale: String, direction: LayoutDirection) {
        val dark = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme(darkTheme = dark.value) {
                    PermissionInspectorScreen(
                        InspectorUiState(
                            report = AppInspection(
                                listOf(
                                    InspectedApp(
                                        packageName = "example.photo",
                                        displayName = "Photo notes",
                                        grantedClusters = setOf(
                                            PermissionCluster.CAMERA
                                        ),
                                        declaredSpecialAccess = emptySet(),
                                        installSource = InstallSourceStatus.UNKNOWN
                                    )
                                ),
                                false
                            )
                        ),
                        false,
                        {
                        },
                        {},
                        {},
                        {}
                    )
                }
            }
        }
        val root = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/consumer-native-renders").apply { mkdirs() }
        for (theme in listOf(false, true)) {
            compose.runOnIdle { dark.value = theme }
            val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
            File(
                output,
                "$locale-${if (theme) "dark" else "light"}-permissioninspector.png"
            ).outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
    }
}
