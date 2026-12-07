package com.securex.feature.applock

import android.graphics.Bitmap
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.AppLockConfiguration
import com.securex.core.domain.applock.LockMethod
import com.securex.core.model.InstallSourceStatus
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Synthetic credentials for host screenshots only; not a runtime enforcement test. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [28],
    qualifiers = "en-w390dp-h844dp-mdpi",
    application = android.app.Application::class
)
class ConsumerLockRenderTest {
    @get:Rule val compose = createComposeRule()

    @Test fun englishLockStates() = render("en", LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicLockStates() = render("ar", LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = "ar-w390dp-h844dp-mdpi")
    fun arabicServiceGuide() {
        val dark = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SecureXTheme(darkTheme = dark.value) {
                    LockServiceGuide(
                        connected = false,
                        accessGranted = false,
                        launchBlocked = false,
                        launchFailed = false,
                        onOpenSettings = {},
                        onBack = {}
                    )
                }
            }
        }
        val output = File(projectRoot(), "output/settings-gallery/native").apply { mkdirs() }
        for (theme in listOf(false, true)) {
            compose.runOnIdle { dark.value = theme }
            val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
            try {
                File(
                    output,
                    "ar-${if (theme) "dark" else "light"}-app-lock-service.png"
                ).outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            } finally {
                bitmap.recycle()
            }
        }
    }

    private fun render(locale: String, direction: LayoutDirection) {
        val stage = mutableStateOf(LockStage.AUTHENTICATE)
        val method = mutableStateOf(LockMethod.PATTERN)
        val dark = mutableStateOf(false)
        val feedbackMessage = mutableStateOf(LockMessage.NONE)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SecureXTheme(darkTheme = dark.value) {
                    AppLockScreen(
                        state = AppLockUiState(
                            configuration = AppLockConfiguration(
                                loading = false,
                                configured = true,
                                biometrics = true,
                                recoveryReady = true,
                                selectedPackages = setOf("org.example.one")
                            ),
                            stage = stage.value,
                            message = feedbackMessage.value,
                            recoveryCode = "A12604C8B39EEF52602FCC31989AD145",
                            apps = listOf("Notes", "Gallery", "Browser").mapIndexed { index, name ->
                                com.securex.core.model.InspectedApp(
                                    packageName = if (index ==
                                        0
                                    ) {
                                        "org.example.one"
                                    } else {
                                        "org.example.app$index"
                                    },
                                    grantedClusters = emptySet(),
                                    declaredSpecialAccess = emptySet(),
                                    installSource = InstallSourceStatus.UNKNOWN,
                                    displayName = name
                                )
                            },
                            method = method.value,
                            digits = when {
                                feedbackMessage.value != LockMessage.NONE ||
                                    method.value != LockMethod.PIN -> 0

                                stage.value == LockStage.CREATE -> 3

                                stage.value == LockStage.CONFIRM -> 5

                                stage.value == LockStage.AUTHENTICATE -> 2

                                else -> 0
                            },
                            nodes = if (method.value ==
                                LockMethod.PATTERN && feedbackMessage.value == LockMessage.NONE
                            ) {
                                listOf(1, 2, 5, 6)
                            } else {
                                emptyList()
                            }
                        ),
                        serviceEnabled = true, biometricAvailable = true,
                        resetBiometricAvailable = true,
                        targetLabel = if (stage.value ==
                            LockStage.AUTHENTICATE
                        ) {
                            "Facebook"
                        } else {
                            null
                        },
                        excludedPackages = emptySet(), onAction = {
                        }, onDigit = {}, onNode = {}, onSelect = { _, _ -> },
                        appIcon = {
                            androidx.compose.material3.Icon(
                                androidx.compose.ui.res.painterResource(
                                    com.securex.core.designsystem.icon.SecureXIcons.Apps
                                ),
                                null,
                                Modifier.size(32.dp),
                                SecureXTheme.colors.blueText
                            )
                        }
                    )
                }
            }
        }
        val output = File(projectRoot(), "output/consumer-fidelity/native").apply { mkdirs() }
        val cases = listOf(
            Triple("app-lock-disclosure", LockStage.DISCLOSURE, LockMethod.PIN),
            Triple("app-lock-pin-create", LockStage.CREATE, LockMethod.PIN),
            Triple("app-lock-pin-confirm", LockStage.CONFIRM, LockMethod.PIN),
            Triple("app-lock-disable", LockStage.DISABLE, LockMethod.PIN),
            Triple("app-lock-pattern", LockStage.AUTHENTICATE, LockMethod.PATTERN),
            Triple("app-lock-pin", LockStage.AUTHENTICATE, LockMethod.PIN),
            Triple("app-lock-pattern-setup", LockStage.CREATE, LockMethod.PATTERN),
            Triple("app-lock-reset-confirm", LockStage.RESET, LockMethod.PIN),
            Triple("app-lock-apps", LockStage.MANAGE, LockMethod.PIN),
            Triple("app-lock-recovery-code", LockStage.RECOVERY_CODE, LockMethod.PIN),
            Triple("app-lock-pattern-error", LockStage.AUTHENTICATE, LockMethod.PATTERN),
            Triple("app-lock-pin-error", LockStage.AUTHENTICATE, LockMethod.PIN),
            Triple("app-lock-pattern-empty", LockStage.AUTHENTICATE, LockMethod.PATTERN)
        )
        for ((name, currentStage, currentMethod) in cases) {
            for (theme in listOf(false, true)) {
                compose.runOnIdle {
                    stage.value = currentStage
                    feedbackMessage.value = when {
                        name.endsWith("-error") -> LockMessage.WRONG
                        name.endsWith("-empty") -> LockMessage.EMPTY
                        else -> LockMessage.NONE
                    }
                    method.value = currentMethod
                    dark.value =
                        theme
                }
                if (currentStage == LockStage.RESET && direction == LayoutDirection.Rtl) {
                    val label = RuntimeEnvironment.getApplication().getString(
                        R.string.lock_recovery_code
                    )
                    val labelBounds = compose.onNodeWithText(
                        label,
                        useUnmergedTree = true
                    ).getUnclippedBoundsInRoot()
                    val rootBounds = compose.onRoot().getUnclippedBoundsInRoot()
                    assertTrue(labelBounds.left > (rootBounds.left + rootBounds.right) / 2)
                }
                val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
                val path = File(
                    output,
                    "$locale-${if (theme) "dark" else "light"}-$name.png"
                )
                try {
                    path.outputStream().use {
                        check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                    }
                } finally {
                    bitmap.recycle()
                }
            }
        }
    }

    private fun projectRoot(): File =
        generateSequence(File(requireNotNull(System.getProperty("user.dir")))) {
            it.parentFile
        }.take(6).first { File(it, "settings.gradle.kts").isFile }
}
