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
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.preferences.AppLanguage

/** Common layout of every Settings screen: masthead on top, scrolling content below. */
@Composable
internal fun SettingsScaffold(
    title: String,
    eyebrow: String,
    subtitle: String,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SecureXTheme.colors.canvas)
            .verticalScroll(rememberScrollState()),
    ) {
        SecureXMasthead(title = title, eyebrow = eyebrow, subtitle = subtitle, onBack = onBack)
        Column(
            modifier = Modifier.padding(SecureXSpacing.page),
            verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm),
            content = content,
        )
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
