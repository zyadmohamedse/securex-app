package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.MinTouchTarget
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme

/** Same labeled destinations on wide windows; scrolls rather than clipping large text. */
@Composable
fun SecureXNavigationRail(content: @Composable () -> Unit) {
    Column(
        Modifier.width(112.dp).fillMaxHeight().background(SecureXTheme.colors.paper)
            .verticalScroll(rememberScrollState()).selectableGroup()
    ) { content() }
}

@Composable
fun SecureXNavigationRailItem(selected: Boolean, onClick: () -> Unit, icon: Int, label: String) {
    val colors = SecureXTheme.colors
    val pair = navigationColors(colors, selected, rail = true)
    Column(
        Modifier.fillMaxWidth().heightIn(min = MinTouchTarget)
            .background(pair.surface)
            .semantics(mergeDescendants = true) {}
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(SecureXSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = pair.text,
            modifier = Modifier.size(22.dp)
        )
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = pair.text,
            textAlign = TextAlign.Center
        )
    }
}
