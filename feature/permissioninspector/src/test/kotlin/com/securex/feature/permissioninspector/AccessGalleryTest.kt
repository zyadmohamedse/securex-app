package com.securex.feature.permissioninspector

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.AppInspection
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.PermissionCluster
import com.securex.core.model.SpecialAccess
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
class AccessGalleryTest {
    @get:Rule val compose = createComposeRule()

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabic() = render("ar", true)

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun securityArabic() = securityReview(true)

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-mdpi")
    fun securityEnglish() = securityReview(false)

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun securityLargeArabic() = securityReview(true, 1.6f)

    private fun securityReview(rtl: Boolean, scale: Float = 1f) {
        val app = InspectedApp(
            packageName = "example.reader",
            displayName = if (rtl) "قارئ الكتب" else "Reader",
            grantedClusters = emptySet(),
            declaredSpecialAccess = emptySet(),
            reportedEnabledSpecialAccess = setOf(
                SpecialAccess.ACCESSIBILITY,
                SpecialAccess.NOTIFICATION_LISTENER
            ),
            installSource = InstallSourceStatus.UNKNOWN
        )
        val debug = app.copy(
            packageName = "example.notes",
            displayName = if (rtl) "الملاحظات" else "Notes",
            reportedEnabledSpecialAccess = emptySet(),
            reportedDebuggableBuild = true
        )
        val report = AppInspection(listOf(app, debug), false, 1797777300000L)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalDensity provides Density(density.density, scale)
            ) {
                SecureXTheme(darkTheme = rtl) {
                    AppSecurityPage(InspectorUiState(report = report), false, {}, {}, {}, {})
                }
            }
        }
        capture("security-" + if (rtl) "ar-$scale" else "en")
    }

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-mdpi")
    fun english() = render("en", false)

    @Test
    @Config(sdk = [33], qualifiers = "en-w390dp-h844dp-mdpi")
    fun notificationFilter() {
        compose.setContent {
            SecureXTheme { SampleScreen("notifications", false) }
        }
        capture("en-light-notifications")
    }

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun largeArabic() = render("large-ar", true, 2f)

    @Test
    @Config(qualifiers = "en-w320dp-h640dp-mdpi")
    fun narrowEnglish() = render("narrow-en", false, 1.6f)

    @Test
    @Config(qualifiers = "ar-w800dp-h360dp-land-mdpi")
    fun landscape() = render("wide-ar", true)

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-mdpi")
    fun scanAccessEnglish() = scanAccess("en", 1f, LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar-w320dp-h640dp-mdpi")
    fun scanAccessArabic() = scanAccess("ar", 2f, LayoutDirection.Rtl)

    private fun scanAccess(locale: String, scale: Float, direction: LayoutDirection) {
        val dark = mutableStateOf(false)
        val app = InspectedApp(
            packageName = "sample.notes",
            grantedClusters = PermissionCluster.entries.toSet(),
            declaredSpecialAccess = emptySet(),
            reportedEnabledSpecialAccess = setOf(SpecialAccess.ACCESSIBILITY),
            installSource = InstallSourceStatus.REPORTED
        )
        val report = AppInspection(listOf(app), incomplete = false)
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides direction,
                LocalDensity provides Density(LocalDensity.current.density, scale)
            ) {
                SecureXTheme(darkTheme = dark.value) {
                    key(dark.value) {
                        Column(
                            Modifier.fillMaxSize().background(SecureXTheme.colors.canvas)
                                .verticalScroll(rememberScrollState()).padding(16.dp)
                        ) {
                            AccessReviewContent(report, {}, {})
                        }
                    }
                }
            }
        }
        for (night in listOf(false, true)) {
            compose.runOnIdle { dark.value = night }
            val theme = if (night) "dark" else "light"
            capture("stage4b-$locale-$theme")
            compose.onNodeWithText(text(R.string.scan_more)).performScrollTo().performClick()
            compose.onNodeWithText(text(R.string.scan_less)).performScrollTo().performClick()
            compose.onNodeWithText(text(R.string.scan_access_all)).performScrollTo().performClick()
        }
    }

    private fun render(prefix: String, rtl: Boolean, scale: Float = 1f) {
        val screen = mutableStateOf("access")
        val dark = mutableStateOf(true)
        val cases = listOf("access", "app", "camera", "groups")
        val extra =
            listOf(
                "uninspected",
                "special",
                "source",
                "declarations",
                "steps",
                "requested",
                "unknown",
                "empty",
                "failed",
                "no-match",
                "no-access"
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
                    "groups" -> {
                        val label = text(R.string.gallery_apps_groups)
                        compose.onNodeWithText(label).performClick()
                    }

                    "source", "declarations" -> {
                        val label = if (case == "source") {
                            R.string.gallery_install_source
                        } else {
                            R.string.gallery_special_title
                        }
                        compose.onNodeWithText(text(label)).performScrollTo().performClick()
                        compose.onNodeWithText(text(R.string.inspector_refresh)).performScrollTo()
                    }
                }
                capture(name)
            }
        }
    }

    @Composable
    private fun SampleScreen(case: String, rtl: Boolean) {
        val app = InspectedApp(
            packageName = "example.notes",
            displayName = if (rtl) "دفتر الصور" else "Photo notes",
            grantedClusters = setOf(
                PermissionCluster.CAMERA,
                PermissionCluster.PHOTOS,
                PermissionCluster.NOTIFICATIONS
            ),
            requestedClusters = setOf(PermissionCluster.MICROPHONE),
            unknownGrantClusters = setOf(PermissionCluster.LOCATION),
            declaredSpecialAccess = setOf(SpecialAccess.OVERLAY),
            installSource = InstallSourceStatus.REPORTED,
            installerPackageName = "example.store"
        )
        val apps = listOf(
            app,
            app.copy(
                packageName = "example.reader",
                displayName = if (rtl) "قارئ الكتب" else "Reader",
                grantedClusters = setOf(PermissionCluster.MEDIA)
            )
        )
        val focus = when (case) {
            "camera", "steps" -> PermissionCluster.CAMERA
            "requested" -> PermissionCluster.MICROPHONE
            "unknown" -> PermissionCluster.LOCATION
            else -> null
        }
        val selected = focus != null || case in listOf("app", "source", "declarations")
        if (case == "special") {
            SpecialAccessGallery(false, {}, {})
            return
        }
        val report = when (case) {
            "uninspected", "failed" -> null
            "empty" -> AppInspection(emptyList(), true)
            else -> AppInspection(apps, false)
        }
        PermissionInspectorScreen(
            InspectorUiState(
                report = report,
                selectedPackage = app.packageName.takeIf { selected },
                focusedCluster = focus,
                failed = case == "failed",
                enabledSpecialAccessOnly = case == "no-access",
                query = if (case == "no-match") "Maps" else ""
            ),
            case == "steps",
            {},
            {},
            {},
            {},
            initialCluster = PermissionCluster.NOTIFICATIONS.takeIf { case == "notifications" }
        )
    }

    private fun text(id: Int) = RuntimeEnvironment.getApplication().getString(id)

    private fun capture(name: String) {
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }.first { File(it, "settings.gradle.kts").isFile }
        val directory = if (name.startsWith("stage4b-")) {
            "output/stage-4b"
        } else {
            "output/graduation-stage-4a/device"
        }
        val out = File(root, directory).apply { mkdirs() }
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
