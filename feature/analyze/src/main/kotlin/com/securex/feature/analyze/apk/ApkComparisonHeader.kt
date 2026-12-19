package com.securex.feature.analyze.apk

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.model.apk.ApkMalwareCheck
import com.securex.feature.analyze.R

/** The comparison and the selected file stay together. A miss has no clearance mark. */
@Composable
internal fun ApkComparisonHeader(
    title: String,
    summary: String,
    file: String?,
    check: ApkMalwareCheck
) {
    val palette = illustrationColors
    val tint = when (check) {
        is ApkMalwareCheck.KnownMatch -> ToolTint.CONCERN
        is ApkMalwareCheck.NoKnownMatch -> ToolTint.PACKAGE
        ApkMalwareCheck.Unavailable -> ToolTint.INCONCLUSIVE
    }
    val artwork = when (check) {
        is ApkMalwareCheck.KnownMatch -> Art.drawable.sx_art_apk_warning
        is ApkMalwareCheck.NoKnownMatch -> Art.drawable.sx_art_inspection
        ApkMalwareCheck.Unavailable -> Art.drawable.sx_art_unknown
    }
    Column(
        Modifier.fillMaxWidth().clip(SecureXShapes.card)
            .background(Brush.linearGradient(listOf(tint.start, palette.background)))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val compact = maxWidth < 298.dp || LocalDensity.current.fontScale > 1.3f
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        title,
                        Modifier.semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.title
                    )
                    Text(
                        summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.supporting
                    )
                }
                if (!compact) Image(painterResource(artwork), null, Modifier.size(124.dp))
            }
        }
        Row(
            Modifier.fillMaxWidth().background(palette.inset, SecureXShapes.control)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                painterResource(Art.drawable.sx_solar_box),
                null,
                Modifier.size(21.dp),
                tint = palette.glyph
            )
            Text(
                file ?: stringResource(R.string.content_apk_selected),
                color = palette.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    textDirection = if (file == null) TextDirection.Content else TextDirection.Ltr
                )
            )
        }
    }
}
