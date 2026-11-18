package com.securex.feature.urlscanner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

/** The approved compact rationale, without issuing a permission request during composition. */
@Composable
internal fun QrPermissionRationale() {
    SecureXCard {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(40.dp).background(SecureXTheme.colors.sky, SecureXShapes.control),
                Alignment.Center
            ) {
                Icon(
                    painterResource(SecureXIcons.Camera),
                    null,
                    Modifier.size(24.dp),
                    tint = SecureXTheme.colors.blueText
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.qr_fidelity_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = SecureXTheme.colors.ink
                )
                Text(
                    stringResource(R.string.qr_fidelity_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecureXTheme.colors.muted
                )
            }
        }
    }
}
