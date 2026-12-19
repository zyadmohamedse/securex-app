package com.securex.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

internal enum class DeletionScope { LINKS, HEALTH }

/** Presents confirmation on the current route so both system Back and Cancel discard it. */
@Composable
internal fun DeletionPage(scope: DeletionScope, onConfirm: () -> Unit, onCancel: () -> Unit) {
    BackHandler(onBack = onCancel)
    val health = scope == DeletionScope.HEALTH
    val button = if (health) R.string.gallery_health_clear else R.string.gallery_clear_history
    val title = if (health) R.string.gallery_health_clear_title else R.string.history_title
    val question = if (health) {
        R.string.gallery_health_question
    } else {
        R.string.gallery_clear_history_question
    }
    // One scroll owner keeps the last disclosure, Cancel and Confirm reachable together at 2×.
    SettingsScaffold(title = stringResource(title), onBack = onCancel) {
        DeletionPrompt(stringResource(question))
        Column {
            if (health) {
                SettingsRow(
                    Art.drawable.sx_solar_device,
                    stringResource(R.string.gallery_health_snapshot),
                    stringResource(R.string.gallery_health_will_delete),
                    tone = Tone.REVIEW
                )
                SettingsDivider()
                SettingsRow(
                    Art.drawable.sx_solar_layers,
                    stringResource(R.string.gallery_health_changes),
                    stringResource(R.string.gallery_health_will_delete),
                    tone = Tone.REVIEW
                )
            } else {
                SettingsRow(
                    Art.drawable.sx_solar_history,
                    stringResource(R.string.gallery_history_delete_summary),
                    tone = Tone.REVIEW
                )
            }
        }
        SettingsNote(
            Art.drawable.sx_solar_lock,
            stringResource(
                if (health) R.string.gallery_health_keep_links else R.string.history_clear_body
            ),
            SecureXTheme.colors.sky,
            SecureXTheme.colors.blueText
        )
        SecureXPrimaryButton(stringResource(R.string.history_cancel), onCancel)
        SecureXPrimaryButton(
            text = stringResource(button),
            onClick = onConfirm,
            containerColor = SecureXTheme.colors.coralSoft,
            contentColor = SecureXTheme.colors.coralText,
            icon = SecureXIcons.Trash
        )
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
            style = MaterialTheme.typography.titleLarge,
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
