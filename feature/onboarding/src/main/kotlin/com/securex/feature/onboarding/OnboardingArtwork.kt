package com.securex.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.illustrationColors

@Composable
internal fun WelcomeArtwork() {
    Box(
        Modifier.widthIn(max = 396.dp).fillMaxWidth().aspectRatio(1.18f)
            .clip(SecureXShapes.card).background(illustrationColors.background),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painterResource(illustrationColors.orbit),
            null,
            Modifier.matchParentSize(),
            contentScale = ContentScale.Crop
        )
        Image(painterResource(Art.drawable.sx_art_neutral), null, Modifier.fillMaxHeight(.74f))
        Image(
            painterResource(Art.drawable.sx_art_message),
            null,
            Modifier.align(Alignment.TopEnd).padding(12.dp).fillMaxWidth(.24f)
        )
        Image(
            painterResource(Art.drawable.sx_art_router),
            null,
            Modifier.align(Alignment.BottomStart).padding(12.dp).fillMaxWidth(.29f)
        )
    }
}
