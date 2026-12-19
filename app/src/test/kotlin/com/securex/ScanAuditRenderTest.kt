package com.securex

import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.model.Severity
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.model.health.SecurityIssue
import com.securex.feature.home.RenderHomeAudit
import com.securex.feature.wifianalyzer.RenderWifianalyzerAudit
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Actual native result components with synthetic inputs, not live phone or model evidence. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [28],
    qualifiers = "en-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class ScanAuditRenderTest {
    @get:Rule(order = 0)
    val testActivity = object : ExternalResource() {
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

    @Test fun englishResults() = render("en", LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicResults() = render("ar", LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = "ar-w320dp-h700dp-mdpi")
    fun arabicNarrowLargeResults() = render("ar-large", LayoutDirection.Rtl, 1.6f)

    private fun render(locale: String, direction: LayoutDirection, fontScale: Float = 1f) {
        val scenario = mutableStateOf("home-retained")
        val dark = mutableStateOf(false)
        val baseline = repairHealthFixture()
        val snapshot = requireNotNull(baseline.snapshot).copy(
            issues = listOf(
                SecurityIssue(
                    id = "special",
                    domain = SecurityDomain.APPLICATION_TRUST,
                    severity = Severity.LOW,
                    evidence = emptyList(),
                    status = IssueStatus.OPEN,
                    checkId = HealthCheckId.APP_SPECIAL_CAPABILITIES,
                    observedAtMillis = 1_699_913_600_000L
                )
            )
        )
        val retained = snapshot.copy(
            checks = snapshot.checks.filter { it.id != HealthCheckId.SECURE_LOCK },
            issues = listOf(
                snapshot.issues.single().copy(
                    id = HealthCheckId.SECURE_LOCK.name,
                    checkId = HealthCheckId.SECURE_LOCK,
                    domain = SecurityDomain.DEVICE_PROTECTION,
                    severity = Severity.HIGH
                )
            )
        )
        val saved = baseline.copy(
            snapshot = snapshot,
            summary = CalculateSecurityHealth()(snapshot)
        )
        val reviewSnapshot = snapshot.copy(
            checks = snapshot.checks.map {
                when (it.id) {
                    HealthCheckId.SECURE_LOCK -> it.copy(
                        outcome = CheckOutcome.FAIL,
                        observation = HealthObservation.DISABLED
                    )

                    HealthCheckId.WIFI_SECURITY -> it.copy(
                        outcome = CheckOutcome.WARNING,
                        observation = HealthObservation.WIFI_OPEN
                    )

                    else -> it
                }
            },
            issues = snapshot.issues + listOf(
                snapshot.issues.single().copy(
                    id = "lock",
                    domain = SecurityDomain.DEVICE_PROTECTION,
                    severity = Severity.HIGH,
                    checkId = HealthCheckId.SECURE_LOCK,
                    observedAtMillis = snapshot.checkedAtMillis
                ),
                snapshot.issues.single().copy(
                    id = "wifi",
                    domain = SecurityDomain.NETWORK,
                    checkId = HealthCheckId.WIFI_SECURITY,
                    observedAtMillis = snapshot.checkedAtMillis
                )
            )
        )
        val reviewState = saved.copy(
            snapshot = reviewSnapshot,
            summary = CalculateSecurityHealth()(reviewSnapshot)
        )
        val dir = File(requireNotNull(System.getProperty("user.dir")))
        val root = generateSequence(dir) { it.parentFile }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/scan-usability-audit/native").apply { mkdirs() }
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides direction,
                LocalDensity provides Density(1f, fontScale)
            ) {
                SecureXTheme(darkTheme = dark.value) {
                    // Keep the theme change in the same composition, as on the phone.
                    key(scenario.value) {
                        val state = when (scenario.value) {
                            "home-progress", "network-progress" -> saved.copy(
                                busy = true,
                                progress = HealthRefreshProgress(
                                    setOf(HealthCheckId.WIFI_SECURITY),
                                    snapshot.checks.filter {
                                        it.id.domain == SecurityDomain.DEVICE_PROTECTION
                                    },
                                    HealthCheckId.entries.size
                                )
                            )

                            "home-save-failed" -> saved.copy(writeFailed = true)

                            "home-retained" -> baseline.copy(
                                snapshot = retained,
                                summary = CalculateSecurityHealth()(retained)
                            )

                            "home-review" -> reviewState

                            "home-clear" -> baseline

                            "home-not-checked" -> com.securex.core.ui.health.HealthUiState(
                                loading = false
                            )

                            else -> saved
                        }
                        if (scenario.value.startsWith("network")) {
                            RenderWifianalyzerAudit("network", state)
                        } else {
                            RenderHomeAudit("home", state)
                        }
                    }
                }
            }
        }
        for (name in listOf(
            "home-retained",
            "home-areas",
            "home-review",
            "home-clear",
            "home-not-checked",
            "home-progress",
            "home-save-failed",
            "network-result",
            "network-progress"
        )) {
            for (theme in listOf(false, true)) {
                compose.runOnIdle {
                    scenario.value = name
                    dark.value = theme
                }
                if (name == "home-progress") {
                    compose.onNodeWithText(
                        RuntimeEnvironment.getApplication().getString(
                            com.securex.feature.home.R.string.home_check_network
                        )
                    ).assertExists()
                }
                if (name == "home-areas") {
                    val resources = RuntimeEnvironment.getApplication()
                    compose.onNodeWithText(
                        resources.getString(com.securex.core.ui.R.string.health_app_special)
                    ).assertDoesNotExist()
                    compose.onNodeWithText(
                        resources.getString(com.securex.feature.home.R.string.home_gallery_review)
                    ).assertDoesNotExist()
                    compose.onNodeWithText(
                        resources.getString(com.securex.feature.home.R.string.home_domain_device)
                    ).performScrollTo().assertExists()
                }
                val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
                try {
                    File(output, "$locale-${if (theme) "dark" else "light"}-$name.png")
                        .outputStream().use {
                            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                        }
                } finally {
                    bitmap.recycle()
                }
            }
        }
    }
}
