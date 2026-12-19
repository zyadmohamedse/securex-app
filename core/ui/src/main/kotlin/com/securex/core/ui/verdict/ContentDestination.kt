package com.securex.core.ui.verdict

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.ui.R

/** The parser supplies the host. It always gets its own full-width LTR paragraph. */
@Composable
fun ContentDestination(host: String, announce: Boolean = false) {
    Column(
        Modifier.fillMaxWidth().background(illustrationColors.inset, SecureXShapes.control)
            .padding(horizontal = 13.dp, vertical = 9.dp).semantics {
                if (announce) liveRegion = LiveRegionMode.Polite
            },
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            stringResource(R.string.ui_destination_host),
            color = illustrationColors.metadata,
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            host,
            Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Ltr),
            color = illustrationColors.glyph,
            textAlign = TextAlign.Left
        )
    }
}
