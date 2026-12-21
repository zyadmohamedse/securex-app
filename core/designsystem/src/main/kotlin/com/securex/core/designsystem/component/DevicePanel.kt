package com.securex.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors

/** Illustrated panel shared by both themes. Text and controls determine its height. */
@Composable
fun SecureXDevicePanel(
    title: String,
    description: String? = null,
    artwork: Int? = null,
    symbol: Int? = null,
    badge: String? = null,
    badgeIcon: Int = Art.drawable.sx_solar_clock,
    tint: ToolTint = ToolTint.LINK,
    onClick: (() -> Unit)? = null,
    scanning: Boolean = false,
    animateScan: Boolean = true,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    val action = if (onClick == null) {
        Modifier
    } else {
        Modifier.clickable(
            role = Role.Button,
            onClick = onClick
        )
    }
    Column(
        Modifier.fillMaxWidth().clip(SecureXShapes.card)
            .background(Brush.linearGradient(listOf(tint.start, illustrationColors.background)))
            .then(action).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val compact = maxWidth < 292.dp || LocalDensity.current.fontScale > 1.3f
            // Keep a compact viewfinder above long copy when there is no room beside it.
            if (compact && scanning && artwork != null) {
                ScanArtwork(artwork, animateScan, Modifier.align(Alignment.TopCenter).size(76.dp))
            }
            val top = if (compact && scanning && artwork != null) 86.dp else 0.dp
            Row(Modifier.padding(top = top), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (badge != null) {
                        Row(
                            Modifier.background(
                                illustrationColors.badge,
                                SecureXShapes.control
                            ).padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                painterResource(badgeIcon),
                                null,
                                Modifier.size(15.dp),
                                tint = illustrationColors.supporting
                            )
                            Text(
                                badge,
                                style = MaterialTheme.typography.labelMedium,
                                color = illustrationColors.title
                            )
                        }
                    }
                    Text(
                        title,
                        modifier = if (scanning) {
                            Modifier.progressSemantics().semantics {
                                heading()
                                liveRegion = LiveRegionMode.Polite
                            }
                        } else {
                            Modifier.semantics { if (onClick == null) heading() }
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = illustrationColors.title
                    )
                    if (description != null) {
                        Text(
                            description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = illustrationColors.supporting
                        )
                    }
                }
                if (!compact && scanning && artwork != null) {
                    ScanArtwork(artwork, animateScan, Modifier.size(108.dp))
                } else if (!compact && artwork != null) {
                    Box(Modifier.size(108.dp), Alignment.Center) {
                        Image(painterResource(artwork), null, Modifier.requiredSize(132.dp))
                    }
                } else if (!compact && symbol != null) {
                    val fingerprint = symbol == Art.drawable.sx_solar_fingerprint
                    // Keep the full fingerprint inside the panel, including the outer ridges.
                    Box(Modifier.size(if (fingerprint) 108.dp else 86.dp), Alignment.Center) {
                        Icon(
                            painterResource(symbol),
                            null,
                            Modifier.matchParentSize(),
                            tint = if (fingerprint) {
                                illustrationColors.glyph.copy(alpha = .7f)
                            } else {
                                illustrationColors.glyph
                            }
                        )
                    }
                }
            }
        }
        content()
    }
}

@Composable
private fun ScanArtwork(artwork: Int, animate: Boolean, modifier: Modifier) {
    Box(modifier, Alignment.Center) {
        Image(painterResource(artwork), null, Modifier.matchParentSize())
        SecureXScanSweep(Modifier.matchParentSize(), illustrationColors.highlight, animate)
    }
}

@Composable
fun SecureXSymbol(icon: Int, tone: Tone = Tone.INFO) {
    val colors = tone.colors()
    Box(
        Modifier.size(38.dp).background(colors.container, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), null, Modifier.size(22.dp), tint = colors.accent)
    }
}
