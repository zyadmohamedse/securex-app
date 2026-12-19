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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
val LocalSecureXCompactPage = staticCompositionLocalOf { false }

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
    showWordmark: Boolean = false,
    horizontalPadding: Dp? = null,
    containerColor: Color = SecureXTheme.colors.canvas,
    content: @Composable ColumnScope.() -> Unit
) {
    if (LocalSecureXInlineContent.current) {
        Column(verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm), content = content)
        return
    }
    val compact = LocalSecureXCompactPage.current
    val gutter = horizontalPadding ?: if (compact) 16.dp else SecureXSpacing.page
    Column(Modifier.fillMaxSize().background(containerColor)) {
        val workspace = LocalSecureXWorkspaceHeader.current
        if (workspace != null) {
            workspace()
        } else if (showWordmark && onBack == null) {
            SecureXRootMasthead(title)
        } else {
            SecureXMasthead(
                title = title,
                onBack = onBack,
                titleIcon = titleIcon,
                showWordmark = showWordmark
            )
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(
                start = gutter,
                end = gutter,
                top = 5.dp,
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(
                if (compact) minOf(itemSpacing, 10.dp) else itemSpacing
            ),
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
    horizontalPadding: Dp? = null,
    footer: @Composable (() -> Unit)? = null,
    listState: androidx.compose.foundation.lazy.LazyListState =
        androidx.compose.foundation.lazy.rememberLazyListState(),
    content: LazyListScope.() -> Unit
) {
    val compact = LocalSecureXCompactPage.current
    val gutter = horizontalPadding ?: if (compact) 16.dp else SecureXSpacing.page
    Column(Modifier.fillMaxSize().background(SecureXTheme.colors.canvas)) {
        val workspace = LocalSecureXWorkspaceHeader.current
        if (workspace !=
            null
        ) {
            workspace()
        } else {
            SecureXMasthead(title = title, onBack = onBack, quietBack = quietBack)
        }
        LazyColumn(
            Modifier.weight(1f),
            state = listState,
            contentPadding = PaddingValues(
                start = gutter,
                end = gutter,
                top = 5.dp,
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(
                if (compact) minOf(itemSpacing, 10.dp) else itemSpacing
            ),
            content = content
        )
        footer?.invoke()
    }
}
