package com.securex.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import java.text.NumberFormat
@Composable
fun SecureXCard(
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color = SecureXTheme.colors.paper,
    contentPadding: androidx.compose.ui.unit.Dp = SecureXSpacing.md,
    itemSpacing: androidx.compose.ui.unit.Dp = SecureXSpacing.sm,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier.fillMaxWidth().background(containerColor, SecureXShapes.card)
            .border(1.dp, SecureXTheme.colors.line, SecureXShapes.card).padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(itemSpacing),
        content = content
    )
}

data class SecureXMetric(val value: String, val label: String, val tone: Tone = Tone.NEUTRAL)

@Composable
fun secureXNumber(value: Int): String =
    NumberFormat.getIntegerInstance(LocalConfiguration.current.locales[0]).format(value)

@Composable
fun SecureXMetrics(metrics: List<SecureXMetric>) {
    val large = LocalDensity.current.fontScale > 1.3f
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (large || maxWidth < 320.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                metrics.forEach { Metric(it, Modifier.fillMaxWidth()) }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                metrics.forEach { Metric(it, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Metric(metric: SecureXMetric, modifier: Modifier) {
    val tone = metric.tone.colors()
    Column(
        modifier.background(tone.container, SecureXShapes.control).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            metric.value,
            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 28.sp),
            color = tone.accent
        )
        Text(metric.label, style = MaterialTheme.typography.bodySmall, color = tone.accent)
    }
}

/** State stays with its owner; critical warnings must be outside the collapsible content. */
@Composable
fun SecureXDisclosure(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    stateLabel: String,
    icon: Int = SecureXIcons.Info,
    supporting: String? = null,
    leading: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    insetSurface: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = SecureXTheme.colors
    val shape = if (insetSurface) SecureXShapes.control else SecureXShapes.card
    val turn = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -90f else 90f
    val chevron by animateFloatAsState(if (expanded) turn else 0f, tween(150), label = "disclosure")
    Column(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (insetSurface) colors.line.copy(alpha = 0.48f) else colors.paper)
            .then(if (insetSurface) Modifier else Modifier.border(1.dp, colors.line, shape))
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(
                min = if (insetSurface) {
                    48.dp
                } else if (compact) {
                    52.dp
                } else {
                    64.dp
                }
            )
                .semantics { stateDescription = stateLabel }
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(
                    horizontal = if (compact) 12.dp else 14.dp,
                    vertical = if (compact) 8.dp else 14.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) {
                leading()
            } else {
                Icon(
                    painterResource(icon),
                    null,
                    Modifier.size(24.dp),
                    tint = colors.blueText
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = colors.ink)
                if (supporting != null) {
                    Text(
                        supporting,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
            trailing?.invoke()
            Icon(
                painterResource(SecureXIcons.ChevronForward),
                null,
                Modifier.size(20.dp).rotate(chevron),
                tint = colors.muted
            )
        }
        SecureXReveal(expanded) {
            Column(
                Modifier.fillMaxWidth()
            ) {
                androidx.compose.material3.HorizontalDivider(color = colors.line)
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm),
                    content = content
                )
            }
        }
    }
}
