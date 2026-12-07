package com.securex.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.MinTouchTarget
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
/**
 * The main "next step" button: full width, label plus a direction-aware arrow.
 * Pass a matching pair: e.g. `containerColor = deep, contentColor = onDeep`.
 */
@Composable
fun SecureXPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = SecureXTheme.colors.brand,
    contentColor: Color = SecureXTheme.colors.onBrand,
    icon: Int? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = SecureXShapes.control,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = SecureXTheme.colors.line,
            disabledContentColor = SecureXTheme.colors.muted
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) Icon(painterResource(icon), null, Modifier.size(22.dp))
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Spacer-sized gap used between stacked sections. */
val SectionGap = SecureXSpacing.md

/** Secondary actions stay controls rather than being presented as navigation cards. */
@Composable
fun SecureXSecondaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    icon: Int? = null
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = SecureXShapes.control,
        color = SecureXTheme.colors.paper,
        border = androidx.compose.foundation.BorderStroke(1.dp, SecureXTheme.colors.line),
        contentColor = if (enabled) SecureXTheme.colors.ink else SecureXTheme.colors.muted
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            if (icon != null) Icon(painterResource(icon), null, Modifier.size(20.dp))
            Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}
