package com.securex.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.MinTouchTarget
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

internal enum class DeletionScope { LINKS, HEALTH }

/** Presents confirmation on the current route so both system Back and Cancel discard it. */
@Composable
internal fun DeletionPage(scope: DeletionScope, onConfirm: () -> Unit, onCancel: () -> Unit) {
    BackHandler(onBack = onCancel)
    val health = scope == DeletionScope.HEALTH
    val button = if (health) R.string.gallery_health_clear else R.string.gallery_clear_history
    val title = if (health) R.string.gallery_health_clear_title else R.string.gallery_clear_history
    val question = if (health) {
        R.string.gallery_health_question
    } else {
        R.string.gallery_clear_history_question
    }
    val controls: @Composable () -> Unit = { DeletionButtons(button, onConfirm, onCancel) }
    val defaultText = LocalDensity.current.fontScale <= 1.3f
    BoxWithConstraints {
        val fixedFooter = maxHeight >= 580.dp && defaultText
        SettingsScaffold(
            title = stringResource(title),
            onBack = onCancel,
            footer = if (fixedFooter) {
                {
                    Box(Modifier.padding(start = 18.dp, end = 18.dp, top = 5.dp, bottom = 10.dp)) {
                        controls()
                    }
                }
            } else {
                null
            }
        ) {
            DeletionPrompt(stringResource(question))
            if (health) {
                Column {
                    SettingsRow(
                        SecureXIcons.DevicePhone,
                        stringResource(R.string.gallery_health_snapshot),
                        stringResource(R.string.gallery_health_will_delete)
                    )
                    SettingsDivider()
                    SettingsRow(
                        SecureXIcons.Clock,
                        stringResource(R.string.gallery_health_changes),
                        stringResource(R.string.gallery_health_will_delete)
                    )
                }
            }
            SettingsNote(
                SecureXIcons.Info,
                stringResource(
                    if (health) R.string.gallery_health_keep_links else R.string.history_clear_body
                )
            )
            if (!fixedFooter) controls()
        }
    }
}

@Composable
private fun DeletionPrompt(question: String) {
    val colors = SecureXTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(top = 25.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(76.dp), Alignment.Center) {
            Box(
                Modifier.matchParentSize().rotate(
                    -8f
                ).background(colors.coralSoft, RoundedCornerShape(24.dp))
            )
            Icon(
                painterResource(SecureXIcons.Trash),
                null,
                Modifier.size(37.dp),
                tint = colors.coralText
            )
        }
        Text(
            question,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.gallery_clear_irreversible),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DeletionButtons(button: Int, onConfirm: () -> Unit, onCancel: () -> Unit) {
    val colors = SecureXTheme.colors
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Button(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            shape = SecureXShapes.control,
            colors = ButtonDefaults.buttonColors(colors.brand, colors.onBrand)
        ) {
            Text(
                stringResource(R.string.history_cancel),
                style = MaterialTheme.typography.labelLarge
            )
        }
        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            shape = SecureXShapes.control,
            colors = ButtonDefaults.buttonColors(colors.coralSoft, colors.coralText)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(SecureXIcons.Trash), null, Modifier.size(21.dp))
                Text(
                    stringResource(button),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
