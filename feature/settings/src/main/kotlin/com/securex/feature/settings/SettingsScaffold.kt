package com.securex.feature.settings

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.model.preferences.AppLanguage

@Composable
internal fun SettingsScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    SecureXPage(
        title = title,
        onBack = onBack,
        itemSpacing = if (onBack == null) 7.dp else 10.dp,
        showWordmark = onBack == null,
        content = content
    )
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
