package com.securex.feature.applock

import android.graphics.Bitmap
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.AppLockConfiguration
import com.securex.core.domain.applock.LockMethod
import com.securex.core.model.InstallSourceStatus
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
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
                                recoveryReady = true,
                                selectedPackages = setOf("org.example.one")
                            ),
                            stage = stage.value,
                            message = feedbackMessage.value,
                            recoveryCode = "0123456789ABCDEF0123456789ABCDEF",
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
                            nodes = if (method.value ==
                                LockMethod.PATTERN && feedbackMessage.value == LockMessage.NONE
                            ) {
                                listOf(1, 2, 6, 8)
                            } else {
                                emptyList()
                            }
                        ),
                        serviceEnabled = true, biometricAvailable = true,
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
        val root = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .take(6).first { File(it, "settings.gradle.kts").isFile }
        val output = File(root, "output/consumer-fidelity/native").apply { mkdirs() }
        val cases = listOf(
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
                val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
                File(
                    output,
                    "$locale-${if (theme) "dark" else "light"}-$name.png"
                ).outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            }
        }
    }
}
