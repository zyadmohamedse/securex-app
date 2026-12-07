package com.securex.core.ui.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.contentHighlight
import com.securex.core.designsystem.theme.contentSubtle
import com.securex.core.ui.R

@Composable
fun ContentResultHero(
    icon: Int,
    title: String,
    description: String,
    tone: Tone,
    cameraRationale: Boolean = false
) {
    val colors = SecureXTheme.colors
    val status = tone.colors()
    val seal: @Composable () -> Unit = {
        Box(
            Modifier.size(76.dp)
                .rotate(if (cameraRationale) 0f else -8f)
                .background(
                    if (cameraRationale) colors.contentHighlight else status.container,
                    if (cameraRationale) CircleShape else RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(icon),
                null,
                Modifier.size(37.dp).rotate(if (cameraRationale) 0f else 8f),
                tint = if (cameraRationale) colors.ink else status.accent
            )
        }
    }
    val copy: @Composable (Modifier, Boolean) -> Unit = { modifier, centered ->
        val align = if (centered) TextAlign.Center else TextAlign.Start
        Column(
            modifier,
            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                title,
                Modifier.semantics {
                    heading()
                },
                style = MaterialTheme.typography.headlineMedium,
                color = colors.ink,
                textAlign = align
            )
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                textAlign = align
            )
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
        if (maxWidth >= 560.dp) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                seal()
                copy(Modifier.weight(1f), false)
            }
        } else {
            Column(
                Modifier.fillMaxWidth().padding(
                    top = if (cameraRationale) 10.dp else 26.dp,
                    bottom = 22.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                seal()
                copy(Modifier, true)
            }
        }
    }
}

/** Labels mirror with the page. Technical values remain LTR and can wrap without ellipsis. */
@Composable
fun ContentSubject(value: String, label: String? = null, forceLtr: Boolean = true) {
    val colors = SecureXTheme.colors
    val centered = label == null
    Column(Modifier.fillMaxWidth()) {
        HorizontalDivider(color = colors.line)
        Row(
            Modifier.fillMaxWidth()
                .background(if (centered) colors.canvas else colors.paper)
                .heightIn(min = if (centered) 62.dp else 92.dp)
                .padding(vertical = 18.dp).padding(start = 2.dp, end = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (label != null) {
                Icon(
                    painterResource(SecureXIcons.Globe),
                    null,
                    Modifier.size(36.dp),
                    tint = colors.blueText
                )
            }
            Column(Modifier.weight(1f)) {
                if (label != null) {
                    Text(label, style = MaterialTheme.typography.bodySmall, color = colors.muted)
                }
                Text(
                    value,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = if (forceLtr) {
                            FontFamily.SansSerif
                        } else {
                            MaterialTheme.typography.headlineMedium.fontFamily
                        },
                        fontSize = if (centered) 21.sp else 25.sp,
                        fontWeight = FontWeight.Bold,
                        lineBreak = LineBreak.Simple,
                        textDirection = if (forceLtr) TextDirection.Ltr else TextDirection.Content
                    ),
                    textAlign = when {
                        centered -> TextAlign.Center
                        LocalLayoutDirection.current == LayoutDirection.Rtl -> TextAlign.Right
                        else -> TextAlign.Left
                    },
                    color = colors.ink
                )
            }
        }
        HorizontalDivider(color = colors.line)
    }
}

@Composable
fun ContentNote(icon: Int, text: String, tone: Tone = Tone.NEUTRAL, filled: Boolean = false) {
    val colors = SecureXTheme.colors
    val status = tone.colors()
    val tinted = tone != Tone.NEUTRAL
    val ink = if (tinted) status.accent else colors.muted
    val modifier = if (tinted || filled) {
        Modifier.background(
            if (tinted) status.container else colors.contentSubtle,
            SecureXShapes.control
        )
            .padding(horizontal = 12.dp)
    } else {
        Modifier.padding(horizontal = 2.dp)
    }
    Row(
        Modifier.fillMaxWidth().then(modifier).padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(painterResource(icon), null, Modifier.size(17.dp), tint = ink)
        Text(text, style = MaterialTheme.typography.bodySmall, color = ink)
    }
}

@Composable
fun ContentSectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        title,
        modifier = modifier.padding(top = 5.dp).semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
        color = SecureXTheme.colors.ink
    )
}

@Composable
fun ContentRow(
    icon: Int,
    title: String,
    supporting: String? = null,
    tone: Tone = Tone.NEUTRAL,
    modifier: Modifier = Modifier,
    iconTile: Boolean = false,
    technicalTitle: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = SecureXTheme.colors
    val iconColor = if (tone == Tone.NEUTRAL) colors.ink else tone.colors().accent
    Row(
        modifier.fillMaxWidth().heightIn(min = 53.dp).padding(
            horizontal = if (iconTile) 13.dp else 4.dp,
            vertical = 9.dp
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (leading != null) {
            leading()
        } else {
            if (iconTile) {
                Box(
                    Modifier.size(37.dp).background(colors.contentSubtle, SecureXShapes.control),
                    Alignment.Center
                ) {
                    Icon(painterResource(icon), null, Modifier.size(22.dp), tint = iconColor)
                }
            } else {
                Icon(painterResource(icon), null, Modifier.size(24.dp), tint = iconColor)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall.copy(
                    textDirection = if (technicalTitle) TextDirection.Ltr else TextDirection.Content
                ),
                color = colors.ink
            )
            supporting?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = colors.muted)
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun ContentDivider() = HorizontalDivider(color = SecureXTheme.colors.line)

@Composable
fun ContentDisclosure(
    title: String,
    supporting: String? = null,
    icon: Int = SecureXIcons.List,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val state =
        stringResource(if (expanded) R.string.redesign_expanded else R.string.redesign_collapsed)
    Column(Modifier.fillMaxWidth()) {
        ContentRow(
            icon,
            title,
            supporting,
            modifier = Modifier.semantics { stateDescription = state }
                .clickable(role = Role.Button) { expanded = !expanded },
            trailing = {
                Icon(
                    painterResource(SecureXIcons.ChevronDown),
                    null,
                    Modifier.size(16.dp).rotate(if (expanded) 180f else 0f),
                    tint = SecureXTheme.colors.muted
                )
            }
        )
        if (expanded) {
            ContentDivider()
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content
            )
        }
    }
}
