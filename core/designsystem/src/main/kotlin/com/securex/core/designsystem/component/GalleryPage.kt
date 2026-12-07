package com.securex.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXGalleryTheme
import com.securex.core.designsystem.theme.SecureXTheme

private val GalleryGutter = 18.dp

/** The gallery palette and spacing with the shared SecureX title and Back controls. */
@Composable
fun SecureXGalleryPage(
    title: String,
    onBack: (() -> Unit)? = null,
    footer: @Composable (() -> Unit)? = null,
    separateBackRow: Boolean = false,
    itemSpacing: Dp = 11.dp,
    showWordmark: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    GalleryFrame(title, onBack, separateBackRow, showWordmark) {
        SecureXPage(
            title = title,
            horizontalPadding = GalleryGutter,
            itemSpacing = itemSpacing,
            footer = footer,
            content = content
        )
    }
}

@Composable
fun SecureXLazyGalleryPage(
    title: String,
    onBack: () -> Unit,
    footer: @Composable (() -> Unit)? = null,
    itemSpacing: Dp = 8.dp,
    content: LazyListScope.() -> Unit
) {
    GalleryFrame(title, onBack, separateBackRow = true) {
        SecureXLazyPage(
            title,
            itemSpacing = itemSpacing,
            horizontalPadding = GalleryGutter,
            footer = footer,
            content = content
        )
    }
}

@Composable
private fun GalleryFrame(
    title: String,
    onBack: (() -> Unit)?,
    separateBackRow: Boolean,
    showWordmark: Boolean = false,
    content: @Composable () -> Unit
) {
    SecureXGalleryTheme {
        CompositionLocalProvider(
            LocalSecureXWorkspaceHeader provides {
                if (onBack == null || separateBackRow) {
                    SecureXGalleryHeading(title, onBack, showWordmark)
                } else {
                    SecureXMasthead(
                        title,
                        onBack = onBack,
                        titleStyle = MaterialTheme.typography.headlineLarge
                    )
                }
            },
            content = content
        )
    }
}

/** Align the title with page content. Focused boards can give Back its own row. */
@Composable
private fun SecureXGalleryHeading(title: String, onBack: (() -> Unit)?, showWordmark: Boolean) {
    Column(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars)) {
        if (showWordmark) {
            Box(
                Modifier.fillMaxWidth().heightIn(min = 55.dp).padding(horizontal = GalleryGutter),
                contentAlignment = AbsoluteAlignment.CenterLeft
            ) {
                SecureXWordmark()
            }
        }
        if (onBack != null) {
            Box(
                Modifier.fillMaxWidth().heightIn(min = 55.dp).padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painterResource(SecureXIcons.ArrowBack),
                        contentDescription = stringResource(R.string.designsystem_back),
                        tint = SecureXTheme.colors.ink,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        Text(
            title,
            modifier = Modifier.fillMaxWidth().padding(
                start = GalleryGutter,
                end = GalleryGutter,
                top = if (onBack == null) 20.dp else 10.dp,
                bottom = if (onBack == null) 14.dp else 5.dp
            ).semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            color = SecureXTheme.colors.ink
        )
    }
}
