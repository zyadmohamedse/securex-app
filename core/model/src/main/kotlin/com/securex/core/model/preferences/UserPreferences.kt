package com.securex.core.model.preferences

/**
 * Small, non-sensitive settings stored on the device (DataStore).
 * Nothing here describes the user's security data.
 */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val onboardingCompleted: Boolean = false,
)

/** Appearance choice from the Appearance screen. SYSTEM follows Android's dark-mode setting. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

/** Languages SecureX ships. Arabic is the default (brand kit). */
enum class AppLanguage(val tag: String) {
    ARABIC("ar"),
    ENGLISH("en"),
}
