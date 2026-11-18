package com.securex.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

/** Two endpoints illustrate Android-reported scope, not a discovered router or tested path. */
@Composable
fun SecureXConnectionMap(
    labels: List<String>,
    connectionIcon: Int = SecureXIcons.Globe,
    busy: Boolean = false
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.take(2).forEachIndexed { index, label ->
            if (index == 1) {
                Row(
                    Modifier.padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(3) {
                        if (busy) {
                            androidx.compose.material3.CircularProgressIndicator(
                                Modifier.size(8.dp),
                                color = SecureXTheme.colors.blueText,
                                strokeWidth = 1.dp
                            )
                        } else {
                            Box(
                                Modifier.size(
                                    4.dp
                                ).background(SecureXTheme.colors.line, RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(
                    Modifier.size(62.dp).background(
                        if (index == 0) SecureXTheme.colors.canvas else SecureXTheme.colors.sky,
                        RoundedCornerShape(20.dp)
                    ).border(1.dp, SecureXTheme.colors.line, RoundedCornerShape(20.dp)),
                    Alignment.Center
                ) {
                    Icon(
                        painterResource(
                            if (index ==
                                0
                            ) {
                                SecureXIcons.DevicePhone
                            } else {
                                connectionIcon
                            }
                        ),
                        null,
                        Modifier.size(28.dp),
                        tint = if (index ==
                            0
                        ) {
                            SecureXTheme.colors.ink
                        } else {
                            SecureXTheme.colors.blueText
                        }
                    )
                }
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = SecureXTheme.colors.blueText
                )
            }
        }
    }
}
