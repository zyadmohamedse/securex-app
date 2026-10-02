package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme

/**
 * The dark header at the top of every SecureX screen (brand kit "dark masthead").
 * It draws behind the status bar, so it pads itself by the status-bar height.
 */
@Composable
fun SecureXMasthead(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
) {
    val colors = SecureXTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.deep)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = SecureXSpacing.page)
            .padding(top = SecureXSpacing.xs, bottom = SecureXSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(SecureXSpacing.xxs),
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.padding(bottom = SecureXSpacing.xxs)) {
                Icon(
                    painter = painterResource(SecureXIcons.ArrowBack),
                    contentDescription = stringResource(R.string.designsystem_back),
                    tint = colors.onDeep,
                    modifier = Modifier.size(22.dp),
                )
            }
        } else {
            Text(
                text = stringResource(R.string.designsystem_brand_name),
                style = MaterialTheme.typography.titleSmall,
                color = colors.onDeep,
                modifier = Modifier.padding(vertical = SecureXSpacing.sm),
            )
        }
        if (eyebrow != null) {
            Text(text = eyebrow, style = MaterialTheme.typography.labelMedium, color = colors.gold)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = colors.onDeep,
            modifier = Modifier.semantics { heading() },
        )
        if (subtitle != null) {
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onDeepMuted)
        }
    }
}

@Preview(locale = "ar")
@Composable
private fun MastheadPreview() {
    SecureXTheme {
        SecureXMasthead(title = "أمان هاتفك، بصورة أوضح.", eyebrow = "مساحة الأمان", subtitle = "نصيحة قصيرة")
    }
}
