package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.securex.core.designsystem.theme.SecureXTheme

/** Matches the masthead and the app's light status-bar icons in both themes. */
@Composable
fun SecureXToolbarAction(label: String, icon: Int, onClick: () -> Unit) {
    val pair = toolbarColors(SecureXTheme.colors)
    Row(Modifier.fillMaxWidth().background(pair.surface).statusBarsPadding()) {
        TextButton(onClick = onClick) {
            Icon(painterResource(icon), contentDescription = null, tint = pair.text)
            Text(label, color = pair.text)
        }
    }
}
