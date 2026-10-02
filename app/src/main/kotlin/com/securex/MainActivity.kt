package com.securex

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.ui.SecureXApp
import dagger.hilt.android.AndroidEntryPoint

/** The single Activity. Every screen is a Compose destination inside it. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Draw behind the system bars: light status-bar icons over the dark masthead.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            SecureXTheme {
                SecureXApp()
            }
        }
    }
}
