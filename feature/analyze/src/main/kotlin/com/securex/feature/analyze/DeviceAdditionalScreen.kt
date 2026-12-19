package com.securex.feature.analyze

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXGuideSteps
import com.securex.core.designsystem.component.SecureXManualAccordion
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.icon.SecureXIcons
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
    SecureXPage(title = title, onBack = onBack) {
        SecureXDevicePanel(
            stringResource(R.string.device_update_title),
            stringResource(R.string.device_update_intro),
            artwork = Art.drawable.sx_art_phone,
            badge = stringResource(R.string.device_additional_manual),
            badgeIcon = Art.drawable.sx_solar_tuning
        )
        SecureXCard {
            SecureXGuideSteps(
                listOf(
                    stringResource(R.string.device_open_settings),
                    stringResource(R.string.device_update_find),
                    stringResource(R.string.device_update_install)
                )
            )
            SecureXScopeCaption(
                Art.drawable.sx_solar_info,
                stringResource(R.string.device_oem_names)
            )
        }
        val expanded = stringResource(UiR.string.redesign_expanded)
        val collapsed = stringResource(UiR.string.redesign_collapsed)
        SecureXManualAccordion(
            stringResource(R.string.device_screen_lock_title),
            expanded,
            collapsed,
            Art.drawable.sx_solar_lock,
            flat = false
        ) {
            SecureXGuideSteps(
                listOf(
                    stringResource(R.string.device_open_settings),
                    stringResource(R.string.device_screen_lock_find),
                    stringResource(R.string.device_screen_lock_choose)
                )
            )
        }
        SecureXManualAccordion(
            stringResource(R.string.device_developer_title),
            expanded,
            collapsed,
            Art.drawable.sx_solar_tuning,
            flat = false
        ) {
            SecureXGuideSteps(
                listOf(
                    stringResource(R.string.device_developer_open),
                    stringResource(R.string.device_developer_disable),
                    stringResource(R.string.device_recheck_instruction)
                )
            )
        }
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.device_manual_scope))
    }
}
