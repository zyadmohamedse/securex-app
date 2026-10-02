package com.securex.core.domain.preferences

import com.securex.core.model.preferences.AppLanguage

/**
 * PORT: reads and changes the app's language. Implemented in core:data with Android's
 * per-app language API, which also stores the choice and shows it in Android 13+ system settings.
 */
interface AppLanguageController {
    /** The language explicitly chosen in SecureX, or null when the app follows the device. */
    fun selectedLanguage(): AppLanguage?

    /** Applies the language. Android recreates the screen in the new language and direction. */
    fun setLanguage(language: AppLanguage)
}
