package com.securex.feature.securityscore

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
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.Severity
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityDomain
import com.securex.core.model.health.SecurityIssue
import com.securex.core.ui.health.HealthUiState
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [28],
    qualifiers = "en-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DeviceGalleryRenderTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun realReadStateSwitchesDialAndSavingCannotShowAResult() {
        val state = mutableStateOf(running(HealthCheckId.SECURE_LOCK, emptyList()))
        val finding = finding()
        var opened: String? = null
        compose.setContent {
            SecureXTheme { DeviceAssessmentScreen(state.value, {}, {}, {}, { opened = it }, {}) }
        }
        compose.onNodeWithText("Stage 1 of 3").assertExists()
        compose.runOnIdle {
            state.value = running(
                HealthCheckId.WIFI_SECURITY,
                listOf(check(HealthCheckId.SECURE_LOCK, CheckOutcome.PASS))
            )
        }
        compose.onNodeWithText("Stage 2 of 3").assertExists()
        compose.runOnIdle {
            state.value =
                state.value.copy(
                    progress = HealthRefreshProgress(emptySet(), emptyList(), 0, saving = true)
                )
        }
        compose.onNodeWithText("Saving the assessment").assertExists()
        compose.onNodeWithText("Phone scan result").assertDoesNotExist()
        compose.runOnIdle { state.value = HealthUiState(snapshot = finding, loading = false) }
        compose.onNodeWithText("Review finding").assertDoesNotExist()
        compose.onNodeWithText("Optional review").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(HealthCheckId.USB_DEBUGGING.name, opened) }
    }

    @Test
    fun failedSaveWithAnEarlierSnapshotExposesRetryAndWithholdsTheResult() {
        var retries = 0
        compose.setContent {
            SecureXTheme {
                DeviceAssessmentScreen(
                    HealthUiState(snapshot = finding(), loading = false, writeFailed = true),
                    {},
                    {},
                    { retries++ },
                    {},
                    {}
                )
            }
        }
        compose.onNodeWithText("Phone scan result").assertDoesNotExist()
        compose.onNodeWithText("Retry").performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test
    @Config(qualifiers = "ar-w390dp-h793dp-mdpi")
    fun arabicAssessmentAndProtectionRenders() {
        val scenario = mutableStateOf("entry")
        val dark = mutableStateOf(false)
        val saved = HealthUiState(snapshot = finding(), loading = false)
        val checks = saved.snapshot?.checks.orEmpty().filter {
            it.id.domain ==
                SecurityDomain.DEVICE_PROTECTION
        }
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SecureXTheme(darkTheme = dark.value) {
                    when (scenario.value) {
                        "entry" -> DeviceAssessmentCard(HealthUiState(loading = false), {}, {})

                        "protection" -> DeviceProtectionGallery(saved, {}, {}, {}, {})

                        "result" -> DeviceAssessmentScreen(saved, {}, {}, {}, {}, {})

                        else -> DeviceAssessmentScreen(
                            when (scenario.value) {
                                "settings" -> running(HealthCheckId.SECURE_LOCK, emptyList())

                                "connection" -> running(HealthCheckId.WIFI_SECURITY, checks)

                                else -> running(
                                    HealthCheckId.APP_PERMISSION_GRANTS,
                                    saved.snapshot?.checks.orEmpty().filter {
                                        it.id.domain == SecurityDomain.DEVICE_PROTECTION ||
                                            it.id.domain == SecurityDomain.NETWORK
                                    }
                                )
                            },
                            {},
                            {},
                            {},
                            {},
                            {},
                            animateScan = false
                        )
                    }
                }
            }
        }
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }
            .first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/device-phase-3/native").apply { mkdirs() }
        for (name in listOf("entry", "settings", "connection", "apps", "result", "protection")) {
            for (night in listOf(false, true)) {
                compose.runOnIdle {
                    scenario.value = name
                    dark.value = night
                }
                val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
                val theme = if (night) "dark" else "light"
                try {
                    File(output, "ar-$theme-$name.png").outputStream().use {
                        check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                    }
                } finally {
                    bitmap.recycle()
                }
            }
        }
    }

    private fun finding(): HealthSnapshot {
        val usb = HealthCheckId.USB_DEBUGGING
        val time = 1_795_350_120_000L
        return HealthSnapshot(
            time,
            RunSecurityHealthRefresh.POLICY_VERSION,
            HealthCheckId.entries.map { id ->
                when (id) {
                    usb -> check(id, CheckOutcome.WARNING)

                    HealthCheckId.ANDROID_VERSION -> check(id, CheckOutcome.NOT_ASSESSED).copy(
                        observation = HealthObservation.INFORMATION,
                        number = 34
                    )

                    HealthCheckId.PATCH_AGE -> check(id, CheckOutcome.NOT_ASSESSED).copy(
                        observation = HealthObservation.INFORMATION,
                        number = 51
                    )

                    HealthCheckId.PRIVATE_DNS -> check(id, CheckOutcome.NOT_ASSESSED).copy(
                        observation = HealthObservation.UNKNOWN,
                        availability = CapabilityAvailability.UNAVAILABLE
                    )

                    else -> check(id, CheckOutcome.PASS)
                }
            },
            listOf(
                SecurityIssue(
                    id = usb.name,
                    domain = usb.domain,
                    severity = Severity.LOW,
                    evidence = emptyList(),
                    status = IssueStatus.OPEN,
                    checkId = usb,
                    observedAtMillis = time
                )
            )
        )
    }

    private fun check(id: HealthCheckId, outcome: CheckOutcome) = HealthCheck(
        id = id,
        availability = CapabilityAvailability.AVAILABLE,
        outcome = outcome,
        observation = HealthObservation.ENABLED
    )

    private fun running(id: HealthCheckId, checks: List<HealthCheck>) = HealthUiState(
        loading = false,
        busy = true,
        progress = HealthRefreshProgress(setOf(id), checks, HealthCheckId.entries.size)
    )
}
