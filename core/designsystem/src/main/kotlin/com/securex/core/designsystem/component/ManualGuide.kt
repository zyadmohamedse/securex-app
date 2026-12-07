package com.securex.core.designsystem.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
fun SecureXManualBadge(text: String, modifier: Modifier = Modifier) {
    val colors = SecureXTheme.colors
    Text(
        text,
        modifier.clip(SecureXShapes.control).border(1.dp, colors.goldText, SecureXShapes.control)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        color = colors.goldText,
        style = MaterialTheme.typography.labelMedium
    )
}

@Composable
fun SecureXManualAccordion(
    title: String,
    expandedLabel: String,
    collapsedLabel: String,
    icon: Int,
    initiallyOpen: Boolean = false,
    flat: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = SecureXTheme.colors
    var expanded by rememberSaveable(title) { mutableStateOf(initiallyOpen) }
    val state = if (expanded) expandedLabel else collapsedLabel
    val turn = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -90f else 90f
    val surface = if (flat) {
        Modifier
    } else {
        Modifier.clip(SecureXShapes.control).background(
            Brush.verticalGradient(listOf(c.amberSoft.copy(alpha = .32f), c.paper))
        )
            .border(1.dp, c.line, SecureXShapes.control)
    }
    Column(Modifier.fillMaxWidth().then(surface).animateContentSize()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).semantics { stateDescription = state }
                .clickable(role = Role.Button) { expanded = !expanded }.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(painterResource(icon), null, Modifier.size(24.dp), tint = c.goldText)
            Text(
                title,
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = c.ink
            )
            Icon(
                painterResource(SecureXIcons.ChevronForward),
                null,
                Modifier.size(20.dp).rotate(if (expanded) turn else 0f),
                tint = c.ink
            )
        }
        if (expanded) {
            HorizontalDivider(color = c.line)
            Column(
                Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        }
    }
}

@Composable
fun SecureXManualSteps(steps: List<String>) {
    val c = SecureXTheme.colors
    Column {
        steps.forEachIndexed { index, step ->
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    Modifier.width(28.dp).fillMaxHeight().drawBehind {
                        if (index < steps.lastIndex) {
                            drawLine(
                                c.gold.copy(alpha = .5f),
                                Offset(size.width / 2, 13.dp.toPx()),
                                Offset(size.width / 2, size.height + 13.dp.toPx()),
                                3.dp.toPx()
                            )
                        }
                    }
                ) {
                    Box(
                        Modifier.size(28.dp).background(c.amberSoft, CircleShape),
                        Alignment.Center
                    ) {
                        Text(
                            (index + 1).toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = c.amberText
                        )
                    }
                }
                Text(
                    step,
                    Modifier.weight(1f).padding(
                        bottom = if (index <
                            steps.lastIndex
                        ) {
                            14.dp
                        } else {
                            0.dp
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.ink
                )
            }
        }
    }
}

@Composable
fun SecureXGuideSteps(steps: List<String>) {
    val colors = SecureXTheme.colors
    Column {
        steps.forEachIndexed { index, step ->
            if (index > 0) HorizontalDivider(color = colors.line)
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    (index + 1).toString().padStart(2, '0'),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.goldText
                )
                Text(
                    step,
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink
                )
            }
        }
    }
}
