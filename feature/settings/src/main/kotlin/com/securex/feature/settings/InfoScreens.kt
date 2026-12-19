package com.securex.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint

@Composable
internal fun CapabilitiesScreen(
    onBack: () -> Unit,
    onCamera: (() -> Unit)? = null,
    onApps: (() -> Unit)? = null,
    onNetwork: (() -> Unit)? = null,
    onAppLock: (() -> Unit)? = null
) {
    SettingsScaffold(stringResource(R.string.capabilities_title), onBack) {
        SecureXDevicePanel(
            stringResource(R.string.gallery_capabilities_lead),
            stringResource(R.string.gallery_capabilities_caption),
            artwork = Art.drawable.sx_art_phone,
            tint = ToolTint.MESSAGE
        )
        Column {
            SettingsRow(
                Art.drawable.sx_solar_camera,
                stringResource(R.string.capabilities_camera),
                stringResource(R.string.capabilities_camera_body),
                onClick = onCamera
            )
            SettingsDivider()
            SettingsRow(
                Art.drawable.sx_solar_apps,
                stringResource(R.string.capabilities_apps),
                stringResource(R.string.capabilities_apps_body),
                tone = Tone.BRAND,
                onClick = onApps
            )
            SettingsDivider()
            SettingsRow(
                Art.drawable.sx_solar_shield_network,
                stringResource(R.string.gallery_capabilities_vpn),
                stringResource(R.string.gallery_capabilities_vpn_body),
                onClick = onNetwork
            )
            SettingsDivider()
            SettingsRow(
                Art.drawable.sx_solar_fingerprint,
                stringResource(R.string.gallery_capabilities_accessibility),
                stringResource(R.string.gallery_capabilities_accessibility_body),
                tone = Tone.CAUTION,
                onClick = onAppLock
            )
        }
        SettingsNote(
            Art.drawable.sx_solar_chat,
            stringResource(R.string.capabilities_never_sms_body)
        )
    }
}

@Composable
internal fun AboutScreen(onBack: () -> Unit) {
    SettingsScaffold(stringResource(R.string.about_title), onBack) {
        SecureXDevicePanel(
            stringResource(R.string.gallery_about_lead),
            stringResource(R.string.gallery_about_caption),
            artwork = Art.drawable.sx_art_neutral
        )
        Column {
            SettingsRow(
                Art.drawable.sx_solar_globe,
                stringResource(R.string.gallery_about_link),
                stringResource(R.string.gallery_about_link_body)
            )
            SettingsDivider()
            SettingsRow(
                Art.drawable.sx_solar_chat,
                stringResource(R.string.gallery_about_message),
                stringResource(R.string.about_source_message_body),
                tone = Tone.BRAND
            )
            SettingsDivider()
            SettingsRow(
                Art.drawable.sx_solar_device,
                stringResource(R.string.gallery_about_device),
                stringResource(R.string.about_source_device_body),
                tone = Tone.CAUTION
            )
        }
        SettingsNote(
            Art.drawable.sx_solar_question,
            stringResource(R.string.about_uncertain_body),
            SecureXTheme.colors.sky,
            SecureXTheme.colors.blueText
        )
    }
}
