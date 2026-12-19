package com.securex.feature.analyze

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.designsystem.theme.toolBase

@Composable
fun ContentOtherTools(
    onOpenSms: () -> Unit,
    onOpenApk: () -> Unit,
    onOpenQr: () -> Unit,
    onGuide: () -> Unit
) {
    SecureXSectionTitle(stringResource(R.string.content_other_tools))
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stack = maxWidth < 320.dp || LocalDensity.current.fontScale > 1.2f
        val tools = @Composable {
            ToolRow(
                R.string.analyze_sms_title,
                Art.drawable.sx_art_message,
                ToolTint.MESSAGE,
                onOpenSms
            )
            ToolRow(R.string.apk_check_title, Art.drawable.sx_art_box, ToolTint.QR, onOpenApk)
        }
        val gap = Arrangement.spacedBy(10.dp)
        if (stack) {
            Column(verticalArrangement = gap) {
                ToolRow(R.string.analyze_qr_title, Art.drawable.sx_art_qr, null, onOpenQr)
                tools()
            }
        } else {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = gap) {
                Column(
                    Modifier.weight(.85f).fillMaxHeight().clip(SecureXShapes.card)
                        .background(SecureXTheme.colors.gold)
                        .clickable(role = Role.Button, onClick = onOpenQr).padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(painterResource(Art.drawable.sx_art_qr), null, Modifier.size(104.dp))
                    Text(
                        stringResource(R.string.analyze_qr_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = SecureXTheme.colors.onGold
                    )
                }
                Column(Modifier.weight(1.15f), verticalArrangement = gap) { tools() }
            }
        }
    }
    HostExample(onGuide)
}

@Composable
private fun ToolRow(title: Int, art: Int, tint: ToolTint?, onClick: () -> Unit) {
    val colors = SecureXTheme.colors
    val background = if (tint == null) {
        Modifier.background(colors.gold)
    } else {
        Modifier.background(Brush.linearGradient(listOf(tint.start, colors.toolBase)))
    }
    Row(
        Modifier.fillMaxWidth().clip(SecureXShapes.card).then(background)
            .clickable(role = Role.Button, onClick = onClick).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Image(painterResource(art), null, Modifier.size(60.dp))
        Text(
            stringResource(title),
            style = MaterialTheme.typography.titleSmall,
            color = if (tint == null) colors.onGold else illustrationColors.title
        )
    }
}

@Composable
private fun HostExample(onClick: () -> Unit) {
    val colors = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().clip(SecureXShapes.card)
            .background(colors.gold.copy(alpha = .12f))
            .clickable(role = Role.Button, onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(R.string.content_host_tip),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.ink
            )
            Text(
                stringResource(R.string.content_example_host),
                style = MaterialTheme.typography.titleMedium.copy(
                    textDirection = TextDirection.Ltr
                ),
                color = colors.ink
            )
        }
        Icon(painterResource(SecureXIcons.ChevronForward), null, Modifier.size(20.dp), colors.ink)
    }
}
