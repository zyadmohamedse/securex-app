package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

/** Indeterminate activity only while actual work is running. No artificial phases or percentage. */
@Composable
fun SecureXWorkIndicator(label: String, icon: Int = SecureXIcons.Scan) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp).semantics {
            liveRegion =
                LiveRegionMode.Polite
        },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(48.dp), Alignment.Center) {
            Box(
                Modifier.size(38.dp).background(SecureXTheme.colors.sky, CircleShape),
                Alignment.Center
            ) {
                Icon(
                    painterResource(icon),
                    null,
                    Modifier.size(20.dp),
                    tint = SecureXTheme.colors.blueText
                )
            }
            CircularProgressIndicator(
                Modifier.size(46.dp),
                color = SecureXTheme.colors.blueText,
                strokeWidth = 2.dp
            )
        }
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SecureXTheme.colors.ink)
    }
}
