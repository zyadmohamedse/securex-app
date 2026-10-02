package com.securex.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = SecureXShapes.control,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = SecureXTheme.colors.line,
            disabledContentColor = SecureXTheme.colors.muted,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MinTouchTarget),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, style = MaterialTheme.typography.labelLarge)
            Icon(painterResource(SecureXIcons.ArrowForward), contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

/** Spacer-sized gap used between stacked sections. */
val SectionGap = SecureXSpacing.md
