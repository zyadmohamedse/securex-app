package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.R
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
/**
 * Shared paper-surface header with a physical-left wordmark and locale-aware title/Back.
 * It includes the status-bar inset. Legacy eyebrow/subtitle arguments remain source-compatible;
 * important supporting information belongs in the page body rather than the compact header.
 */
@Composable
fun SecureXMasthead(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    quietBack: Boolean = false,
    titleIcon: Int? = null,
    showWordmark: Boolean = false,
    titleStyle: TextStyle = MaterialTheme.typography.headlineLarge.copy(
        fontSize = if (showWordmark) 18.sp else 21.sp
    )
) {
    val colors = SecureXTheme.colors
    val direction = LocalLayoutDirection.current
    val large = LocalDensity.current.fontScale > 1.3f
    Column(
        Modifier.fillMaxWidth().background(
            colors.canvas
        ).windowInsetsPadding(WindowInsets.statusBars)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier.fillMaxWidth().heightIn(
                    min = if (showWordmark) 76.dp else 56.dp
                ).padding(
                    start = SecureXSpacing.page,
                    end = SecureXSpacing.page,
                    top = if (showWordmark) 10.dp else 4.dp,
                    bottom = if (showWordmark) 14.dp else 4.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showWordmark) {
                    SecureXWordmark()
                    Spacer(Modifier.width(16.dp))
                }
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    BoxWithConstraints(Modifier.weight(1f)) {
                        val back = @Composable {
                            if (onBack != null) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = if (quietBack ||
                                        !showWordmark
                                    ) {
                                        Modifier
                                    } else {
                                        Modifier.background(
                                            colors.paper,
                                            RoundedCornerShape(
                                                14.dp
                                            )
                                        )
                                            .border(
                                                1.dp,
                                                colors.line,
                                                RoundedCornerShape(
                                                    14.dp
                                                )
                                            )
                                    }
                                ) {
                                    Icon(
                                        painterResource(SecureXIcons.ArrowBack),
                                        contentDescription = stringResource(
                                            R.string.designsystem_back
                                        ),
                                        tint = colors.ink,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                        val heading = @Composable {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (titleIcon != null) {
                                    Icon(
                                        painterResource(titleIcon),
                                        contentDescription = null,
                                        tint = colors.ink,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    title,
                                    style = titleStyle,
                                    color = colors.ink,
                                    modifier = Modifier.semantics { heading() }
                                )
                            }
                        }
                        if (showWordmark && (large || maxWidth < 160.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                back()
                                heading()
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                back()
                                Box(Modifier.weight(1f)) {
                                    heading()
                                }
                            }
                        }
                    }
                }
            }
        }
        // Consumer header has no enclosing surface or divider.
    }
}

@Preview(locale = "ar")
@Composable
private fun MastheadPreview() {
    SecureXTheme {
        SecureXMasthead(
            title = "أمان هاتفك، بصورة أوضح.",
            eyebrow = "مساحة الأمان",
            subtitle = "نصيحة قصيرة"
        )
    }
}
