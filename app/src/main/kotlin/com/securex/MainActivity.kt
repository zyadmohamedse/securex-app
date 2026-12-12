package com.securex

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.preferences.ThemeMode
import com.securex.privacy.TaskPreviewProtection
import com.securex.share.SharedAnalysisIntake
import com.securex.ui.SecureXApp
import com.securex.ui.StartupErrorScreen
import dagger.hilt.android.AndroidEntryPoint
/**
 * The single Activity. Every screen is a Compose destination inside it.
 *
 * It is an AppCompatActivity because Android's per-app language API (used by the Language
 * screen) needs AppCompat on Android 12 and older.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @javax.inject.Inject
    lateinit var appLockRepository: com.securex.core.domain.applock.AppLockRepository

    private val viewModel: MainActivityViewModel by viewModels()
    private val previews by lazy { TaskPreviewProtection(this) }

    override fun onPause() {
        previews.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        previews.resume()
        // The private lock activity must preserve its target; ordinary SecureX UI ends app grants.
        appLockRepository.foregroundChanged(packageName)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Show the brand splash until preferences (theme, onboarding) are loaded,
        // so the user never sees a flash of the wrong theme or screen.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        previews.install()
        SharedAnalysisIntake.read(intent, restoringActivity = savedInstanceState != null)
            ?.let(viewModel::enqueueShare)
        // Remove raw external extras before Activity saved-state processing.
        setIntent(Intent(this, MainActivity::class.java))
        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value is MainUiState.Loading }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val sharedInput by viewModel.sharedInput.collectAsStateWithLifecycle()
            if (uiState is MainUiState.Loading) return@setContent
            val ready = uiState as? MainUiState.Ready

            val darkTheme = when (ready?.preferences?.themeMode ?: ThemeMode.SYSTEM) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // System bars: light icons over the dark masthead; navigation bar follows the theme.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            SecureXTheme(darkTheme = darkTheme) {
                if (ready == null) {
                    StartupErrorScreen(onRetry = viewModel::retryPreferences)
                } else {
                    SecureXApp(
                        startWithOnboarding = !ready.preferences.onboardingCompleted,
                        sharedInput = sharedInput,
                        onShareConsumed = viewModel::consumeShare
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        SharedAnalysisIntake.read(intent)?.let(viewModel::enqueueShare)
        setIntent(Intent(this, MainActivity::class.java))
    }
}
