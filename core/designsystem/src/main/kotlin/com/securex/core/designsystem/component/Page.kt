package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
val LocalSecureXInlineContent = staticCompositionLocalOf { false }

val LocalSecureXWorkspaceHeader = staticCompositionLocalOf<(@Composable () -> Unit)?> {
    null
}

/** One theme-independent shell: stable header and independently scrolling content. */
@Composable
fun SecureXPage(
    title: String,
    onBack: (() -> Unit)? = null,
    itemSpacing: Dp = 14.dp,
    footer: @Composable (() -> Unit)? = null,
    titleIcon: Int? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (LocalSecureXInlineContent.current) {
        Column(verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm), content = content)
        return
    }
    Column(Modifier.fillMaxSize().background(SecureXTheme.colors.canvas)) {
        val workspace = LocalSecureXWorkspaceHeader.current
        if (workspace != null) workspace()
        else SecureXMasthead(title = title, onBack = onBack, titleIcon = titleIcon)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(
                start = SecureXSpacing.page,
                end = SecureXSpacing.page,
                top = 5.dp,
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
            content = content
        )
        footer?.invoke()
    }
}

@Composable
fun SecureXLazyPage(
    title: String,
    onBack: (() -> Unit)? = null,
    itemSpacing: Dp = 14.dp,
    quietBack: Boolean = false,
    content: LazyListScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().background(SecureXTheme.colors.canvas)) {
        val workspace = LocalSecureXWorkspaceHeader.current
        if (workspace != null) workspace() else SecureXMasthead(title = title, onBack = onBack, quietBack = quietBack)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 5.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
            content = content
        )
    }
}
