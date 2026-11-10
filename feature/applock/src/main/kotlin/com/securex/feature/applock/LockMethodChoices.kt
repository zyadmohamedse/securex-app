package com.securex.feature.applock

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.LockMethod

@Composable
internal fun LockMethodChoices(
    method: LockMethod,
    enabled: Boolean,
    onAction: (LockAction) -> Unit
) {
    val colors = SecureXTheme.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                color = if (selected) colors.sky else colors.paper,
                border = BorderStroke(
                    if (selected) 2.dp else 1.dp,
                    if (selected) colors.ink else colors.line
                )
            ) {
                Row(
                    Modifier.heightIn(min = 56.dp).padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(
                        9.dp,
                        Alignment.CenterHorizontally
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painterResource(
                            if (choice ==
                                LockMethod.PIN
                            ) {
                                SecureXIcons.Lock
                            } else {
                                SecureXIcons.Apps
                            }
                        ),
                        null,
                        Modifier.size(22.dp),
                        tint = if (enabled) colors.ink else colors.muted
                    )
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
                        color = if (enabled) colors.ink else colors.muted
                    )
                }
            }
        }
    }
}
