package com.securex.core.data.preferences

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.securex.core.domain.preferences.AppLanguageController
import com.securex.core.model.preferences.AppLanguage
import javax.inject.Inject

/**
 * ADAPTER: Android's per-app language API (AppCompat).
 *
 * On Android 13+ the system stores the choice and shows it in system settings; on older versions
 * AppCompat stores it (see the AppLocalesMetadataHolderService entry in the app manifest).
 */
class AppCompatLanguageController @Inject constructor() : AppLanguageController {

    override fun selectedLanguage(): AppLanguage? {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty) return null
        val language = locales[0]?.language ?: return null
        return AppLanguage.entries.firstOrNull { it.tag == language }
    }

    override fun setLanguage(language: AppLanguage) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
    }
}
