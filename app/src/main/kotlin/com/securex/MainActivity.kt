package com.securex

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
import com.securex.ui.SecureXApp
import dagger.hilt.android.AndroidEntryPoint

/**
 * The single Activity. Every screen is a Compose destination inside it.
 *
 * It is an AppCompatActivity because Android's per-app language API (used by the Language
 * screen) needs AppCompat on Android 12 and older.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Show the brand splash until preferences (theme, onboarding) are loaded,
        // so the user never sees a flash of the wrong theme or screen.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value is MainUiState.Loading }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val ready = uiState as? MainUiState.Ready ?: return@setContent

            val darkTheme = when (ready.preferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // System bars: light icons over the dark masthead; navigation bar follows the theme.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                )
                onDispose {}
            }

            SecureXTheme(darkTheme = darkTheme) {
                SecureXApp(startWithOnboarding = !ready.preferences.onboardingCompleted)
            }
        }
    }
}
