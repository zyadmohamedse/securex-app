package com.securex.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalSecureXColors = staticCompositionLocalOf { LightSecureXColors }

/**
 * Wraps every screen. Provides Material 3 (mapped to SecureX tokens) plus the full SecureX
 * palette through [SecureXTheme.colors].
 *
 * [darkTheme] is decided by the app from the user's Appearance choice (device / light / dark).
 * Dynamic "Material You" color is intentionally off so the brand stays consistent.
 */
@Composable
fun SecureXTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkSecureXColors else LightSecureXColors
    CompositionLocalProvider(LocalSecureXColors provides colors) {
        MaterialTheme(colorScheme = colors.toMaterial(), typography = SecureXTypography, content = content)
    }
}

private fun SecureXColors.toMaterial(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = brand,
        onPrimary = onBrand,
        secondary = deep,
        onSecondary = onDeep,
        tertiary = garnet,
        onTertiary = onGarnet,
        background = canvas,
        onBackground = ink,
        surface = paper,
        onSurface = ink,
        surfaceVariant = canvas,
        onSurfaceVariant = muted,
        outline = line,
        outlineVariant = line,
        error = coralText,
    )
}

object SecureXTheme {
    val colors: SecureXColors
        @Composable @ReadOnlyComposable
        get() = LocalSecureXColors.current
}
