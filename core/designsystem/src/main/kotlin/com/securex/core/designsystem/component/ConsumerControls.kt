package com.securex.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.gallerySubtle

/** One open scan silhouette across device, network and content tools. No nested button. */
@Composable
fun SecureXScanButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Int = SecureXIcons.Scan,
    busy: Boolean = false
) {
    val c = SecureXTheme.colors
    Surface(
        onClick = onClick,
        enabled = enabled && !busy,
        color = if (enabled || busy) c.gold else c.line,
        contentColor = if (enabled || busy) c.onGold else c.muted,
        shape = RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 11.dp,
            bottomEnd = 28.dp,
            bottomStart = 11.dp
        ),
        modifier = modifier.fillMaxWidth().heightIn(min = 76.dp)
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(46.dp).drawBehind {
                    drawCircle(
                        c.onGold.copy(alpha = .23f),
                        radius =
                            size.minDimension / 2 - 2.dp.toPx(),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        c.onGold.copy(alpha = .35f),
                        radius =
                            size.minDimension / 2 - 8.dp.toPx(),
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(3.dp.toPx(), 3.dp.toPx())
                            )
                        )
                    )
                },
                Alignment.Center
            ) {
                if (busy) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(25.dp),
                        color = c.onGold,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(painterResource(icon), null, Modifier.size(25.dp))
                }
            }
            Text(text, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Icon(painterResource(SecureXIcons.ChevronForward), null, Modifier.size(20.dp))
        }
    }
}

/** Compact visual overview; state is supplied by the source owner, never inferred here. */
@Composable
fun SecureXOverviewTile(
    icon: Int,
    title: String,
    status: String,
    detail: String,
    tone: Tone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    unassessed: Boolean = false,
    statusValue: String? = null
) {
    val c = SecureXTheme.colors
    val t = tone.colors()
    Surface(
        onClick = onClick,
        modifier = modifier,
        color = c.paper,
        shape = RoundedCornerShape(17.dp),
        border = BorderStroke(
            1.dp,
            if (tone == Tone.REVIEW ||
                tone == Tone.POSITIVE
            ) {
                t.accent
            } else {
                c.line
            }
        )
    ) {
        Column(
            Modifier.heightIn(min = 140.dp).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(44.dp).background(t.container, RoundedCornerShape(14.dp)),
                    Alignment.Center
                ) {
                    Icon(painterResource(icon), null, Modifier.size(27.dp), tint = t.accent)
                }
                Box(
                    Modifier.size(30.dp).background(t.container, CircleShape).drawBehind {
                        if (unassessed) {
                            drawCircle(
                                t.accent,
                                radius =
                                    size.minDimension / 2 - 1.dp.toPx(),
                                style = Stroke(
                                    width = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(
                                        floatArrayOf(3.dp.toPx(), 2.dp.toPx())
                                    )
                                )
                            )
                        }
                    },
                    Alignment.Center
                ) {
                    if (statusValue != null) {
                        Text(
                            statusValue,
                            style = MaterialTheme.typography.titleMedium,
                            color = t.accent
                        )
                    } else {
                        Icon(
                            painterResource(
                                if (unassessed) {
                                    SecureXIcons.Clock
                                } else if (tone ==
                                    Tone.POSITIVE
                                ) {
                                    SecureXIcons.Check
                                } else if (tone == Tone.REVIEW || tone == Tone.CAUTION) {
                                    SecureXIcons.Alert
                                } else {
                                    SecureXIcons.Info
                                }
                            ),
                            null,
                            Modifier.size(18.dp),
                            tint = t.accent
                        )
                    }
                }
            }
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.ink)
            Text(status, style = MaterialTheme.typography.labelLarge, color = t.accent)
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = c.muted
            )
        }
    }
}

data class SecureXSegment(val label: String, val icon: Int? = null)

/** Wrap-safe selected controls; every option has a label, role, selected state and 48dp target. */
@Composable
fun SecureXSegments(
    options: List<SecureXSegment>,
    selected: Int,
    onSelect: (Int) -> Unit,
    enabled: Boolean = true,
    accentSelection: Boolean = false,
    galleryStyle: Boolean = false
) {
    val colors = SecureXTheme.colors
    val background = if (galleryStyle) colors.gallerySubtle else colors.canvas
    androidx.compose.foundation.layout.FlowRow(
        Modifier.fillMaxWidth().background(background, RoundedCornerShape(15.dp))
            .border(
                1.dp,
                colors.line,
                RoundedCornerShape(15.dp)
            ).padding(if (galleryStyle) 4.dp else 5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        options.forEachIndexed { index, option ->
            val active = index == selected
            Row(
                Modifier.weight(1f).heightIn(min = 48.dp)
                    .background(
                        if (active && galleryStyle) {
                            colors.gold
                        } else if (active && accentSelection) {
                            SecureXTheme.colors.garnetSoft
                        } else if (active) {
                            SecureXTheme.colors.paper
                        } else {
                            background
                        },
                        RoundedCornerShape(11.dp)
                    )
                    .then(
                        Modifier.selectableSegment(active, enabled) {
                            onSelect(index)
                        }
                    ).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                option.icon?.let {
                    Icon(
                        painterResource(it),
                        null,
                        Modifier.size(20.dp),
                        tint = if (active && galleryStyle) {
                            colors.onGold
                        } else if (active) {
                            SecureXTheme.colors.garnetText
                        } else {
                            SecureXTheme.colors.muted
                        }
                    )
                }
                Text(
                    option.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active && galleryStyle) {
                        colors.onGold
                    } else if (active) {
                        SecureXTheme.colors.garnetText
                    } else {
                        SecureXTheme.colors.muted
                    }
                )
            }
        }
    }
}

private fun Modifier.selectableSegment(
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
): Modifier = this.then(
    Modifier.selectable(
        selected = selected,
        enabled = enabled,
        role = Role.Tab,
        onClick = onClick
    )
)
