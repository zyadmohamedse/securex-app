package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun DiagnosticBanner(text: String, complete: Boolean = false) {
    val c = SecureXTheme.colors
    val surface = if (complete) c.mint else c.line.copy(alpha = .40f)
    val ink = if (complete) c.greenText else c.muted
    Row(
        Modifier.fillMaxWidth().background(surface, SecureXShapes.control).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(if (complete) SecureXIcons.Check else SecureXIcons.Info),
            null,
            Modifier.size(22.dp),
            tint = ink
        )
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = ink)
    }
}
