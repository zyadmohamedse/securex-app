package com.securex.feature.securityscore

import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.WifiSecurityType
import com.securex.core.testing.GraduationHealthFixture
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.HealthVerification
import java.io.File
import kotlinx.coroutines.runBlocking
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
class VerificationScreenTest {
    @get:Rule val compose = createComposeRule()
    private val lock = HealthCheckId.SECURE_LOCK
    private val fixture = GraduationHealthFixture()

    private fun HealthSnapshot.state(before: HealthSnapshot? = null) = HealthUiState(
        snapshot = this,
        summary = CalculateSecurityHealth()(this),
        loading = false,
        verification = before?.let {
            HealthVerification(
                lock,
                it.checks.single { check -> check.id == lock },
                it.checkedAtMillis,
                this
            )
        }
    )

    @Test fun returnAloneIsNotProofAndTheSavedResultKeepsItsLimitation() {
        val initial = runBlocking { fixture.scan(lock = false, wifi = WifiSecurityType.PERSONAL) }
        val time = 1_797_324_000_000L
        val before = initial.copy(
            checkedAtMillis = time,
            issues = initial.issues.map { it.copy(observedAtMillis = time) }
        )
        val after = runBlocking { fixture.scan(wifi = WifiSecurityType.PERSONAL) }
            .copy(checkedAtMillis = time + 120_000)
        val state = mutableStateOf(before.state())
        var attempts = 0
        var settings = 0
        var backs = 0
        compose.setContent {
            SecureXTheme {
                IssueDetailScreen(
                    id = lock.name,
                    state = state.value,
                    onBack = { backs++ },
                    onAction = { settings++ },
                    onVerify = {
                        assertEquals(lock, it)
                        attempts++
                        state.value = before.state().copy(
                            busy = true,
                            progress = HealthRefreshProgress(setOf(lock), emptyList(), 14)
                        )
                    }
                )
            }
        }
        capture("01-finding")
        compose.onNodeWithText("Open system settings").performScrollTo().performClick()
        compose.onNodeWithText("Screen lock is now enabled").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(1, settings)
            assertEquals(0, attempts)
        }
        val button = compose.onNodeWithText("Check again to confirm").performScrollTo()
        button.performClick()
        compose.onNodeWithText("Check again to confirm").assertDoesNotExist()
        capture("02-recheck")
        compose.runOnIdle { state.value = after.state(before) }
        compose.onNodeWithText("Screen lock is now enabled").assertExists()
        compose.onNodeWithText("Still unanswered · Wi-Fi encryption").assertExists()
        capture("03-saved")
        compose.onNodeWithText("Back to results").performScrollTo().performClick()
        compose.runOnIdle { state.value = after.state() }
        compose.onNodeWithText("Screen lock is now enabled").assertDoesNotExist()
        compose.onNodeWithText("Secure screen lock").assertExists()
        compose.runOnIdle {
            assertEquals(1, attempts)
            assertEquals(1, backs)
        }
    }

    @Test fun scopedNextExcludesCurrentAndNeverClaimsAnUnknownLockWasFixed() {
        val before = runBlocking { fixture.scan(lock = false, wifi = WifiSecurityType.OPEN) }
        val unchanged = runBlocking { fixture.scan(lock = false, wifi = WifiSecurityType.OPEN) }
        val unknown = runBlocking { fixture.scan(lock = null, wifi = WifiSecurityType.OPEN) }
        val state = mutableStateOf(unchanged.state(before))
        val filter = mutableStateOf<HealthPresentationCategory?>(null)
        var opened: String? = null
        compose.setContent {
            SecureXTheme {
                IssueDetailScreen(
                    lock.name,
                    state.value,
                    {},
                    {},
                    category = filter.value,
                    onNext = { opened = it }
                )
            }
        }
        compose.onNodeWithText("Screen lock is still off").assertExists()
        compose.onNodeWithText("Next · Wi-Fi encryption").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(HealthCheckId.WIFI_SECURITY.name, opened)
            filter.value = HealthPresentationCategory.DEVICE
            state.value = unknown.state(before)
        }
        compose.onNodeWithText("Could not verify this finding").assertExists()
        compose.onNodeWithText("Screen lock is now enabled").assertDoesNotExist()
        compose.onNodeWithText("Next · Wi-Fi encryption").assertDoesNotExist()
        compose.onNodeWithText("Back to results").assertExists()
    }

    private fun capture(name: String) {
        val root = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }.first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/graduation-stage-3").apply { mkdirs() }
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        File(output, "$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
