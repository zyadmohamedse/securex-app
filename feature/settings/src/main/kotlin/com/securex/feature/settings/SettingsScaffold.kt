package com.securex.feature.settings

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.model.preferences.AppLanguage

@Composable
internal fun SettingsScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    footer: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    SecureXGalleryPage(title, onBack, footer, showWordmark = onBack == null, content = content)
}

/**
 * The language actually on screen: the explicit choice, or (when following the device)
 * whichever of our two languages Android picked.
 */
@Composable
internal fun effectiveLanguage(selected: AppLanguage?): AppLanguage {
    if (selected != null) return selected
    val current = LocalConfiguration.current.locales[0].language
    return if (current == AppLanguage.ENGLISH.tag) AppLanguage.ENGLISH else AppLanguage.ARABIC
}
