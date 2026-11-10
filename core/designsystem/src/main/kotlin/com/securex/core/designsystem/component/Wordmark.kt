package com.securex.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R
import com.securex.core.designsystem.theme.SecureXTheme

/** Approved artwork: the X stays gold; only the word's foreground follows the surface. */
@Composable
fun SecureXWordmark(
    modifier: Modifier = Modifier,
    onDarkSurface: Boolean = SecureXTheme.colors.isDark
) {
    Image(
        painter = painterResource(
            if (onDarkSurface) R.drawable.sx_wordmark_on_dark else R.drawable.sx_wordmark_on_light
        ),
        contentDescription = stringResource(R.string.designsystem_brand_name),
        modifier = modifier.size(width = 112.dp, height = 32.dp)
    )
}
