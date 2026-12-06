package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme

data class SecureXQuickAction(
    val icon: Int,
    val label: String,
    val onClick: () -> Unit,
    val caption: String? = null,
    val artwork: (@Composable () -> Unit)? = null
)

@Composable
fun SecureXQuickActions(
    actions: List<SecureXQuickAction>,
    iconContainerColor: Color = lerp(SecureXTheme.colors.paper, SecureXTheme.colors.line, 0.42f)
) {
    val large = LocalDensity.current.fontScale > 1.3f
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stacked = large || maxWidth < 320.dp
        SecureXListGroup {
            if (stacked) {
                actions.forEach { action ->
                    SecureXNavRow(
                        action.icon,
                        action.label,
                        supporting = action.caption,
                        onClick = action.onClick,
                        leading = action.artwork
                    )
                }
            } else {
                Row(
                    Modifier.padding(SecureXSpacing.xxs),
                    horizontalArrangement = Arrangement.spacedBy(SecureXSpacing.xxs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    actions.forEachIndexed { index, action ->
                        if (index > 0) {
                            VerticalDivider(
                                Modifier.height(52.dp),
                                color = SecureXTheme.colors.line
                            )
                        }
                        QuickActionTile(action, iconContainerColor, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    action: SecureXQuickAction,
    iconContainerColor: Color,
    modifier: Modifier
) {
    val colors = SecureXTheme.colors
    Column(
        modifier.heightIn(min = 85.dp).clip(SecureXShapes.control)
            .clickable(role = Role.Button, onClick = action.onClick)
            .padding(horizontal = SecureXSpacing.xxs, vertical = SecureXSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
    ) {
        if (action.artwork != null) {
            action.artwork.invoke()
        } else {
            Box(
                Modifier.size(42.dp).background(iconContainerColor, SecureXShapes.control),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(action.icon), null, Modifier.size(25.dp), tint = colors.ink)
            }
        }
        Text(
            action.label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            textAlign = TextAlign.Center,
            color = colors.ink
        )
        action.caption?.let { caption ->
            Text(
                caption,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = colors.muted
            )
        }
    }
}
