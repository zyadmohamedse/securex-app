package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme
/** Shared by every destination selection: theme changes color, never these bounds. */
@Composable
fun SecureXNavigationIndicator(selected: Boolean, icon: Int) {
    Box(
        Modifier.testTag("navigation-indicator").width(
            64.dp
        ).height(
            32.dp
        ).background(
            if (selected) SecureXTheme.colors.gold else Color.Transparent,
            RoundedCornerShape(16.dp)
        ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(icon),
            null,
            tint = if (selected) SecureXTheme.colors.onGold else SecureXTheme.colors.muted,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun SecureXDestinationRow(selected: Boolean, onClick: () -> Unit, icon: Int, label: String) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp)
            .selectable(selected, role = Role.Tab, onClick = onClick).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SecureXNavigationIndicator(selected, icon)
        Text(label, color = SecureXTheme.colors.ink, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
fun SecureXUtilityRow(
    icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp).background(SecureXTheme.colors.paper)
            .clickable(
                role = Role.Button,
                onClick = onClick
            ).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            painterResource(icon),
            null,
            tint = SecureXTheme.colors.ink,
            modifier = Modifier.size(24.dp)
        )
        Text(label, color = SecureXTheme.colors.ink, style = MaterialTheme.typography.bodySmall)
    }
}
