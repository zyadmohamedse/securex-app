package com.securex.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.preferences.AppLanguage
internal val LocalInlineSettings = androidx.compose.runtime.staticCompositionLocalOf { false }

/** Focused pages and inline Settings sections use the same content tree. */
@Composable
internal fun SettingsScaffold(
    title: String,
    eyebrow: String,
    subtitle: String,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (LocalInlineSettings.current) {
        Column(verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm), content = content)
    } else {
        SecureXPage(title, onBack, content = content)
    }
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
