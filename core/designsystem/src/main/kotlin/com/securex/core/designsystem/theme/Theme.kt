package com.securex.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalSecureXColors = staticCompositionLocalOf { SecureXColors() }

/**
 * Wraps every screen. Provides Material 3 (mapped to SecureX tokens) plus the full SecureX
 * palette through [SecureXTheme.colors].
 *
 * Light only for now: the brand kit defines no dark palette yet (planned for Phase 2).
 * Dynamic "Material You" color is intentionally off so the brand stays consistent.
 */
@Composable
fun SecureXTheme(content: @Composable () -> Unit) {
    val colors = SecureXColors()
    val scheme = lightColorScheme(
        primary = colors.brand,
        onPrimary = colors.paper,
        secondary = colors.deep,
        onSecondary = colors.onDeep,
        tertiary = colors.garnet,
        background = colors.canvas,
        onBackground = colors.ink,
        surface = colors.paper,
        onSurface = colors.ink,
        surfaceVariant = colors.canvas,
        onSurfaceVariant = colors.muted,
        outline = colors.line,
        outlineVariant = colors.line,
        error = colors.coralText,
    )
    CompositionLocalProvider(LocalSecureXColors provides colors) {
        MaterialTheme(colorScheme = scheme, typography = SecureXTypography, content = content)
    }
}

object SecureXTheme {
    val colors: SecureXColors
        @Composable @ReadOnlyComposable
        get() = LocalSecureXColors.current
}
