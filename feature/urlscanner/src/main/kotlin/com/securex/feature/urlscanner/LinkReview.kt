package com.securex.feature.urlscanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.model.UrlLookupQuota

/** Keep disclosure and the explicit action together in the same scrollable flow. */
@Composable
internal fun LinkSubmission(
    onlineConfigured: Boolean,
    quota: UrlLookupQuota?,
    onAnalyze: () -> Unit,
    enabled: Boolean = true,
    retry: Boolean = false
) {
    val colors = SecureXTheme.colors
    val supporting = if (retry) colors.muted else illustrationColors.supporting
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            painterResource(
                if (onlineConfigured) Art.drawable.sx_solar_globe else Art.drawable.sx_solar_lock
            ),
            null,
            Modifier.size(19.dp),
            tint = supporting
        )
        Text(
            stringResource(
                if (onlineConfigured) {
                    R.string.urlscanner_combined_disclosure
                } else {
                    R.string.urlscanner_privacy_body
                }
            ),
            color = supporting,
            style = MaterialTheme.typography.bodySmall
        )
    }
    if (quota != null) {
        Text(
            stringResource(R.string.urlscanner_online_remaining, quota.remaining, quota.limit),
            color = supporting,
            style = MaterialTheme.typography.bodySmall
        )
    }
    SecureXPrimaryButton(
        text = stringResource(
            if (retry) R.string.content_retry_link else R.string.urlscanner_analyze
        ),
        onClick = onAnalyze,
        enabled = enabled,
        containerColor = colors.gold,
        contentColor = colors.onGold,
        icon = if (retry) Art.drawable.sx_solar_refresh else Art.drawable.sx_solar_content
    )
}
