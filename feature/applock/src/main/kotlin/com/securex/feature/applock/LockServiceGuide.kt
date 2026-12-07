package com.securex.feature.applock

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.designsystem.component.SecureXGuideSteps
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.galleryHighlight

@Composable
internal fun LockServiceGuide(
    connected: Boolean,
    accessGranted: Boolean,
    launchBlocked: Boolean,
    launchFailed: Boolean,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val large = LocalDensity.current.fontScale > 1.3f
    BoxWithConstraints {
        val pinAction = maxHeight >= 580.dp && !large
        val action: @Composable () -> Unit = {
            SecureXPrimaryButton(
                stringResource(
                    if (accessGranted) R.string.lock_service_review else R.string.lock_guide_open
                ),
                onOpenSettings,
                icon = R.drawable.lock_ic_external
            )
        }
        SecureXGalleryPage(
            stringResource(R.string.lock_guide_title),
            onBack,
            footer = if (pinAction) {
                { Box(Modifier.padding(start = 18.dp, end = 18.dp, bottom = 10.dp)) { action() } }
            } else {
                null
            }
        ) {
            val colors = SecureXTheme.colors
            val status = when {
                launchBlocked -> R.string.lock_service_launch_blocked
                connected -> R.string.lock_service_on
                accessGranted -> R.string.lock_service_reconnecting
                else -> R.string.lock_guide_waiting
            }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(58.dp).background(colors.galleryHighlight, SecureXShapes.card),
                    Alignment.Center
                ) {
                    Icon(
                        painterResource(SecureXIcons.Lock),
                        null,
                        Modifier.size(29.dp),
                        tint = colors.ink
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.lock_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink
                    )
                    Text(
                        stringResource(status),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
            Text(
                stringResource(R.string.lock_guide_why),
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink
            )
            Text(
                stringResource(R.string.lock_guide_explanation),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
            Text(
                stringResource(R.string.lock_guide_android),
                Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink
            )
            SecureXGuideSteps(
                listOf(
                    R.string.lock_guide_step_1,
                    R.string.lock_guide_step_2,
                    R.string.lock_guide_step_3
                )
                    .map { stringResource(it) }
            )
            if (launchFailed) {
                SecureXNote(
                    SecureXIcons.Alert,
                    stringResource(R.string.lock_guide_launch_failed),
                    tone = Tone.CAUTION
                )
            }
            if (!pinAction) action()
        }
    }
}
