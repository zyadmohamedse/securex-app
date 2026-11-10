package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
data class SecureXQuickAction(
    val icon: Int,
    val label: String,
    val onClick: () -> Unit,
    val caption: String? = null
)

@Composable
fun SecureXQuickActions(actions: List<SecureXQuickAction>) {
    val large = LocalDensity.current.fontScale > 1.3f
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (large || maxWidth < 320.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                actions.forEach {
                    SecureXNavRow(it.icon, it.label, supporting = it.caption, onClick = it.onClick)
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                actions.forEachIndexed { index, action ->
                    Column(
                        Modifier.weight(1f).heightIn(min = 100.dp).clip(SecureXShapes.card)
                            .background(SecureXTheme.colors.paper)
                            .border(1.dp, SecureXTheme.colors.line, SecureXShapes.card)
                            .clickable(role = Role.Button, onClick = action.onClick)
                            .padding(horizontal = 5.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                    ) {
                        val tone = listOf(Tone.BRAND, Tone.INFO, Tone.POSITIVE)[index % 3].colors()
                        Box(
                            Modifier.size(34.dp).background(tone.container, SecureXShapes.control),
                            Alignment.Center
                        ) {
                            Icon(
                                painterResource(action.icon),
                                null,
                                tint = tone.accent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Text(
                            action.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = SecureXTheme.colors.ink
                        )
                        action.caption?.let { caption ->
                            Text(
                                caption,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = SecureXTheme.colors.muted
                            )
                        }
                    }
                }
            }
        }
    }
}
