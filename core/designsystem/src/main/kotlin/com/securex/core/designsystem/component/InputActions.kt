package com.securex.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

/** Input utilities are sibling controls, not navigation destinations. */
@Composable
fun SecureXInputActions(
    pasteLabel: String,
    clearLabel: String,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    enabled: Boolean = true
) {
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(pasteLabel to onPaste, clearLabel to onClear).forEach { (label, action) ->
            Surface(
                onClick = action,
                enabled = enabled,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                color = SecureXTheme.colors.paper,
                contentColor = if (enabled) SecureXTheme.colors.ink else SecureXTheme.colors.muted,
                shape = SecureXShapes.control,
                border = BorderStroke(1.dp, SecureXTheme.colors.line)
            ) {
                Text(
                    label,
                    Modifier.padding(12.dp),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
