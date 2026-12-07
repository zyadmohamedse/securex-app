package com.securex.feature.applock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.LockMethod

@Composable
internal fun LockMethodChoices(
    method: LockMethod,
    enabled: Boolean,
    onAction: (LockAction) -> Unit
) {
    val colors = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().background(colors.line, RoundedCornerShape(11.dp)).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf(LockMethod.PIN, LockMethod.PATTERN).forEach { choice ->
            val selected = method == choice
            Surface(
                modifier = Modifier.weight(1f).selectable(
                    selected,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = {
                        onAction(
                            if (choice ==
                                LockMethod.PIN
                            ) {
                                LockAction.PIN
                            } else {
                                LockAction.PATTERN
                            }
                        )
                    }
                ),
                shape = RoundedCornerShape(11.dp),
                color = if (selected) colors.gold else colors.line
            ) {
                Row(
                    Modifier.heightIn(min = 48.dp).padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(
                            if (choice ==
                                LockMethod.PIN
                            ) {
                                R.string.lock_pin
                            } else {
                                R.string.lock_pattern
                            }
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) {
                            colors.onGold
                        } else if (enabled) {
                            colors.ink
                        } else {
                            colors.muted
                        }
                    )
                }
            }
        }
    }
}
