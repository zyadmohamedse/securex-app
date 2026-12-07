package com.securex.core.ui.content

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.R as DesignR
import com.securex.core.designsystem.component.LocalSecureXCompactPage
import com.securex.core.designsystem.component.LocalSecureXWorkspaceHeader
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXWordmark
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXContentTheme
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.contentSubtle

private val ContentGutter = 19.dp

/** Fixed page context and actions, with a body that scrolls independently of the footer. */
@Composable
fun ContentToolPage(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable (() -> Unit)? = null,
    showWordmark: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    SecureXContentTheme {
        CompositionLocalProvider(
            LocalSecureXWorkspaceHeader provides { ContentHeader(title, onBack, showWordmark) },
            LocalSecureXCompactPage provides false
        ) {
            SecureXPage(
                title = title,
                horizontalPadding = ContentGutter,
                itemSpacing = 11.dp,
                footer = actions?.let { footer ->
                    {
                        Column(
                            Modifier.padding(
                                horizontal = ContentGutter
                            ).padding(top = 5.dp, bottom = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) { footer() }
                    }
                },
                content = content
            )
        }
    }
}

@Composable
private fun ContentHeader(title: String, onBack: (() -> Unit)?, showWordmark: Boolean) {
    val colors = SecureXTheme.colors
    val heading: @Composable (Modifier) -> Unit = { modifier ->
        Text(
            title,
            modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            color = colors.ink
        )
    }
    BoxWithConstraints(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = ContentGutter)
    ) {
        val wide = maxWidth >= 560.dp
        Column {
            Box(Modifier.fillMaxWidth().heightIn(min = 55.dp)) {
                if (showWordmark) {
                    SecureXWordmark(
                        Modifier.align(
                            AbsoluteAlignment.CenterLeft
                        ).size(width = 105.dp, height = 28.dp)
                    )
                }
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                        Icon(
                            painterResource(SecureXIcons.ArrowBack),
                            stringResource(DesignR.string.designsystem_back),
                            Modifier.size(24.dp),
                            tint = colors.ink
                        )
                    }
                }
                if (wide) {
                    heading(
                        Modifier.align(
                            Alignment.Center
                        ).fillMaxWidth().padding(horizontal = 126.dp, vertical = 6.dp)
                    )
                }
            }
            if (!wide) heading(Modifier.padding(top = 10.dp, bottom = 14.dp))
        }
    }
}

enum class ContentButtonStyle { GOLD, SOLID, OUTLINE, TEXT }

@Composable
fun ContentButton(
    label: String,
    icon: Int,
    onClick: () -> Unit,
    style: ContentButtonStyle = ContentButtonStyle.GOLD,
    enabled: Boolean = true
) {
    val colors = SecureXTheme.colors
    val background = when {
        !enabled -> colors.contentSubtle
        style == ContentButtonStyle.GOLD -> colors.gold
        style == ContentButtonStyle.SOLID -> colors.brand
        else -> Color.Transparent
    }
    val foreground = when {
        !enabled -> colors.muted
        style == ContentButtonStyle.GOLD -> colors.onGold
        style == ContentButtonStyle.SOLID -> colors.onBrand
        else -> colors.ink
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = SecureXShapes.control,
        color = background,
        contentColor = foreground,
        border = if (style == ContentButtonStyle.OUTLINE) BorderStroke(1.dp, colors.line) else null,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics { role = Role.Button }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(icon), null, Modifier.size(21.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}

/** The label stays inside the panel while the platform handles selection and keyboard input. */
@Composable
fun ContentField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    errorMessage: String? = null,
    url: Boolean = false,
    inset: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val colors = SecureXTheme.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var focused by remember { mutableStateOf(false) }
    val border = when {
        errorMessage != null -> colors.coralText
        focused -> colors.goldText
        else -> colors.line
    }
    val textStyle = MaterialTheme.typography.bodyLarge.copy(
        color = colors.ink,
        fontSize = 16.sp,
        lineHeight = 1.65.em,
        fontFamily = if (url) {
            FontFamily.SansSerif
        } else {
            MaterialTheme.typography.bodyLarge.fontFamily
        },
        fontWeight = if (url && value.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
        textDirection = if (url) TextDirection.Ltr else TextDirection.Content,
        textAlign = if (rtl) TextAlign.Right else TextAlign.Left
    )
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }.semantics {
            contentDescription = label
            errorMessage?.let { error(it) }
        },
        textStyle = textStyle,
        cursorBrush = SolidColor(colors.goldText),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        minLines = if (url) 1 else 2,
        maxLines = if (url) 3 else 8,
        decorationBox = { editor ->
            val shape = SecureXShapes.control
            Column(
                Modifier.background(if (inset) colors.canvas else colors.paper, shape)
                    .border(1.dp, border, shape)
                    .heightIn(min = if (url) 76.dp else 102.dp)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
            ) {
                Text(label, color = colors.muted, style = MaterialTheme.typography.bodySmall)
                Box(Modifier.fillMaxWidth()) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            Modifier.fillMaxWidth(),
                            style = textStyle.copy(color = colors.muted)
                        )
                    }
                    editor()
                }
                errorMessage?.let {
                    Text(it, color = colors.coralText, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    )
}
