package com.securex.feature.home

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustration
import com.securex.core.designsystem.theme.toolBase

private data class Tool(val title: Int, val art: Int, val tint: ToolTint, val onClick: () -> Unit)

@Composable
internal fun HomeQuickChecks(
    onAll: () -> Unit,
    onLink: () -> Unit,
    onQr: () -> Unit,
    onSms: () -> Unit,
    onApk: () -> Unit
) {
    val tools = listOf(
        Tool(R.string.home_tool_link, Art.drawable.sx_art_link, ToolTint.LINK, onLink),
        Tool(R.string.home_tool_qr, Art.drawable.sx_art_qr, ToolTint.QR, onQr),
        Tool(R.string.home_tool_message, Art.drawable.sx_art_message, ToolTint.MESSAGE, onSms),
        Tool(R.string.home_tool_apk, Art.drawable.sx_art_box, ToolTint.PACKAGE, onApk)
    )
    val colors = SecureXTheme.colors
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val scale = LocalDensity.current.fontScale
        val columns = if (maxWidth < 320.dp || scale > 1.1f) 2 else 4
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.home_gallery_quick),
                    Modifier.weight(1f).semantics { heading() },
                    color = colors.ink,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp)
                )
                Row(
                    Modifier.heightIn(min = 48.dp).clip(SecureXShapes.control)
                        .clickable(role = Role.Button, onClick = onAll),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        stringResource(R.string.home_all_tools),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.blueText
                    )
                    Icon(
                        painterResource(SecureXIcons.ChevronForward),
                        null,
                        Modifier.size(16.dp),
                        tint = colors.blueText
                    )
                }
            }
            tools.chunked(columns).forEach { group ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    group.forEach { tool -> ToolTile(tool, Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun ToolTile(tool: Tool, modifier: Modifier) {
    val colors = SecureXTheme.colors
    val shape = RoundedCornerShape(23.dp)
    Column(
        modifier.clip(SecureXShapes.card).clickable(role = Role.Button, onClick = tool.onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier.size(73.dp, 69.dp)
                .background(Brush.linearGradient(listOf(tool.tint.start, colors.toolBase)), shape)
                .border(1.dp, colors.illustration.title.copy(alpha = 0.14f), shape),
            contentAlignment = Alignment.Center
        ) {
            Image(painterResource(tool.art), null, Modifier.size(64.dp))
        }
        Text(
            stringResource(tool.title),
            color = colors.ink,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun HomeRecheck(onClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.home_scope),
            color = SecureXTheme.colors.muted,
            style = MaterialTheme.typography.bodySmall
        )
        SecureXSecondaryButton(
            stringResource(R.string.home_gallery_check_again),
            onClick,
            icon = SecureXIcons.Retry
        )
    }
}

@Composable
internal fun HomeSupportingLinks(
    onGuide: () -> Unit,
    onAppAccess: () -> Unit,
    onDevice: () -> Unit,
    onNetwork: () -> Unit
) {
    val colors = SecureXTheme.colors
    Column {
        UtilityLink(SecureXIcons.Book, R.string.home_guide_title, onGuide)
        HorizontalDivider(color = colors.line)
        UtilityLink(SecureXIcons.Apps, R.string.home_domain_apps, onAppAccess)
        HorizontalDivider(color = colors.line)
        UtilityLink(
            Art.drawable.sx_solar_device,
            R.string.home_domain_device,
            onDevice,
            stringResource(R.string.home_summary_open_device)
        )
        HorizontalDivider(color = colors.line)
        UtilityLink(
            Art.drawable.sx_solar_network,
            R.string.home_domain_network,
            onNetwork,
            stringResource(R.string.home_summary_open_network)
        )
    }
}

@Composable
private fun UtilityLink(icon: Int, title: Int, onClick: () -> Unit, action: String? = null) {
    val colors = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClickLabel = action, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(icon), null, Modifier.size(24.dp), tint = colors.blueText)
        Text(
            stringResource(title),
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            color = colors.ink
        )
        Icon(
            painterResource(SecureXIcons.ChevronForward),
            null,
            Modifier.size(18.dp),
            tint = colors.muted
        )
    }
}
