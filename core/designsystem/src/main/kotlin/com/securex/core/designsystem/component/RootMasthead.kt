package com.securex.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.illustration

/** Brand and title occupy fixed physical sides while text keeps its locale direction. */
@Composable
fun SecureXRootMasthead(title: String, onIllustration: Boolean = false, isHeading: Boolean = true) {
    val colors = SecureXTheme.colors
    val direction = LocalLayoutDirection.current
    val largeText = LocalDensity.current.fontScale > 1.3f
    val wordmark: @Composable () -> Unit = {
        SecureXWordmark(
            Modifier.size(width = 92.dp, height = 28.dp),
            onDarkSurface = colors.isDark
        )
    }
    val heading: @Composable (Modifier) -> Unit = { modifier ->
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Text(
                title,
                modifier.semantics { if (isHeading) heading() },
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 21.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = if (onIllustration) colors.illustration.title else colors.ink,
                textAlign = TextAlign.Right
            )
        }
    }
    BoxWithConstraints(
        Modifier.fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .absolutePadding(
                left = 20.dp,
                right = 20.dp,
                top = 6.dp,
                bottom = if (onIllustration) 6.dp else 14.dp
            )
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            if (maxWidth < 266.dp || largeText) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    wordmark()
                    heading(Modifier.fillMaxWidth())
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    horizontalArrangement = Arrangement.spacedBy(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    wordmark()
                    heading(Modifier.weight(1f))
                }
            }
        }
    }
}
