package com.securex.feature.permissioninspector

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.model.InspectedApp
import com.securex.core.model.PermissionCluster
import com.securex.core.ui.InstalledAppIcon

/** The connector represents the last inspection, never permission-use history. */
@Composable
internal fun PermissionRelationship(
    app: InspectedApp,
    cluster: PermissionCluster,
    permission: String,
    purpose: String
) {
    val status = app.status(cluster)
    val (marker, tint) = when (status) {
        R.string.gallery_permission_granted -> Art.drawable.sx_solar_key to ToolTint.LINK
        R.string.access_requested -> Art.drawable.sx_solar_letter to ToolTint.MESSAGE
        else -> Art.drawable.sx_solar_question to ToolTint.INCONCLUSIVE
    }
    val palette = illustrationColors
    Column(
        Modifier.fillMaxWidth().background(
            Brush.linearGradient(listOf(tint.start, palette.background)),
            SecureXShapes.card
        ).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InstalledAppIcon(
                app.packageName,
                Modifier.size(54.dp).background(palette.secondary, SecureXShapes.control)
            )
            HorizontalDivider(Modifier.weight(1f), color = palette.outline)
            Icon(painterResource(marker), null, Modifier.size(24.dp), tint = palette.highlight)
            HorizontalDivider(Modifier.weight(1f), color = palette.outline)
            Box(Modifier.size(54.dp).background(palette.secondary, CircleShape), Alignment.Center) {
                Icon(
                    painterResource(cluster.galleryIcon),
                    null,
                    Modifier.size(32.dp),
                    tint = palette.glyph
                )
            }
        }
        Text(
            app.displayName ?: app.packageName,
            style = MaterialTheme.typography.titleMedium,
            color = palette.supporting
        )
        Text(
            if (status == R.string.gallery_permission_granted) {
                stringResource(R.string.gallery_permission_can_use, permission)
            } else {
                stringResource(status)
            },
            style = MaterialTheme.typography.titleLarge,
            color = palette.title
        )
        Text(purpose, style = MaterialTheme.typography.bodyMedium, color = palette.supporting)
        Text(
            stringResource(R.string.access_history),
            style = MaterialTheme.typography.labelMedium,
            color = palette.metadata
        )
    }
}
