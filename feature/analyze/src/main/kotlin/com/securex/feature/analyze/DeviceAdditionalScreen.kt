package com.securex.feature.analyze

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.designsystem.component.SecureXGuideSteps
import com.securex.core.designsystem.component.SecureXManualAccordion
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.R as UiR
import kotlinx.serialization.Serializable

@Serializable
data object DeviceAdditionalDestination

fun NavGraphBuilder.deviceAdditionalScreen(onBack: () -> Unit) {
    composable<DeviceAdditionalDestination> {
        DeviceAdditionalScreen(onBack)
    }
}

@androidx.compose.runtime.Composable
internal fun DeviceAdditionalScreen(onBack: () -> Unit) {
    val title = stringResource(R.string.device_additional_title)
    SecureXGalleryPage(title = title, onBack = onBack, separateBackRow = true) {
        val colors = SecureXTheme.colors
        Box(
            Modifier.fillMaxWidth().heightIn(
                min = 128.dp
            ).background(colors.amberSoft, SecureXShapes.card),
            contentAlignment = Alignment.Center
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Icon(
                    painterResource(SecureXIcons.DevicePhone),
                    null,
                    Modifier.size(72.dp),
                    tint = colors.ink
                )
                Icon(
                    painterResource(SecureXIcons.Clock),
                    null,
                    Modifier.size(
                        29.dp
                    ).background(colors.gold, androidx.compose.foundation.shape.CircleShape),
                    tint = colors.onGold
                )
            }
        }
        SecureXSectionTitle(stringResource(R.string.device_update_title))
        Text(
            stringResource(R.string.device_update_intro),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted
        )
        SecureXGuideSteps(
            listOf(
                stringResource(R.string.device_open_settings),
                stringResource(R.string.device_update_find),
                stringResource(R.string.device_update_install)
            )
        )
        val expanded = stringResource(UiR.string.redesign_expanded)
        val collapsed = stringResource(UiR.string.redesign_collapsed)
        SecureXManualAccordion(
            stringResource(R.string.device_screen_lock_title),
            expanded,
            collapsed,
            SecureXIcons.Lock,
            flat = true
        ) {
            SecureXGuideSteps(
                listOf(
                    stringResource(R.string.device_open_settings),
                    stringResource(R.string.device_screen_lock_find),
                    stringResource(R.string.device_screen_lock_choose)
                )
            )
        }
        HorizontalDivider(color = colors.line)
        SecureXManualAccordion(
            stringResource(R.string.device_developer_title),
            expanded,
            collapsed,
            SecureXIcons.Settings,
            flat = true
        ) {
            SecureXGuideSteps(
                listOf(
                    stringResource(R.string.device_developer_open),
                    stringResource(R.string.device_developer_disable),
                    stringResource(R.string.device_recheck)
                )
            )
        }
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.device_manual_scope))
    }
}
