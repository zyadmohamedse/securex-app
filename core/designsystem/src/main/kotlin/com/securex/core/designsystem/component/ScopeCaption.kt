package com.securex.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.theme.SecureXTheme

/** Routine scope information has no enclosing card. Errors and critical advice keep their notes. */
@Composable
fun SecureXScopeCaption(icon: Int, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
        Icon(
            painterResource(icon),
            null,
            Modifier.padding(top = 2.dp).size(17.dp),
            tint = SecureXTheme.colors.muted
        )
        Text(
            text,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = SecureXTheme.colors.muted
        )
    }
}
