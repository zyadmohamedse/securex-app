package com.securex.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.illustrationColors

/** The backdrop contains only the orbit. Let the live copy determine the panel height. */
@Composable
fun SecureXIllustratedLead(
    title: String,
    artwork: Int,
    prioritizeOutcome: Boolean,
    scanning: Boolean = false,
    compactArtwork: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val density = LocalDensity.current
    val windowHeight = with(density) { LocalWindowInfo.current.containerSize.height.toDp() }
    val compact = compactArtwork || windowHeight < 700.dp || density.fontScale > 1.3f
    val shape = RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp)
    BoxWithConstraints(
        Modifier.fillMaxWidth().clip(shape).background(illustrationColors.background)
    ) {
        val artHeight = if (compact) 98.dp else (maxWidth * 0.49f).coerceIn(144.dp, 200.dp)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.zIndex(1f)) {
                SecureXRootMasthead(title, onIllustration = true, isHeading = !prioritizeOutcome)
            }
            Box(Modifier.fillMaxWidth().height(artHeight), contentAlignment = Alignment.Center) {
                // The orbit centre is at y=198 in a 412 × 490 source. Keep it behind
                // the object regardless of line wrapping, font scale or window width.
                Image(
                    painterResource(illustrationColors.orbit),
                    contentDescription = null,
                    modifier = Modifier.offset(y = artHeight * 0.235f)
                        .requiredSize(artHeight * 2.06f, artHeight * 2.45f)
                )
                Image(
                    painterResource(artwork),
                    contentDescription = null,
                    modifier = Modifier.requiredSize(artHeight * 1.12f)
                )
                if (scanning) {
                    SecureXScanSweep(Modifier.size(artHeight), illustrationColors.highlight)
                }
            }
            Column(
                Modifier.fillMaxWidth().padding(horizontal = SecureXSpacing.page)
                    .padding(top = 5.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                content = content
            )
        }
    }
}

@Composable
fun SecureXLeadAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Int? = null,
    primary: Boolean = true
) {
    val colors = SecureXTheme.colors
    val ink = if (primary) colors.onGold else illustrationColors.title
    val surface = if (primary) {
        Modifier.background(
            Brush.verticalGradient(listOf(illustrationColors.actionHighlight, colors.gold))
        )
    } else {
        Modifier.background(illustrationColors.secondary)
            .border(1.dp, illustrationColors.outline, SecureXShapes.control)
    }
    Row(
        modifier.heightIn(min = 52.dp).clip(SecureXShapes.control).then(surface)
            .clickable(
                role = Role.Button,
                onClick = onClick
            ).padding(horizontal = 6.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        if (icon != null) Icon(painterResource(icon), null, Modifier.size(21.dp), tint = ink)
        Text(
            text,
            color = ink,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            textAlign = TextAlign.Center
        )
    }
}
