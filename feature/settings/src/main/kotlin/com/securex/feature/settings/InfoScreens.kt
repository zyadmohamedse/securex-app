package com.securex.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun CapabilitiesScreen(onBack: () -> Unit) {
    SettingsScaffold(stringResource(R.string.capabilities_title), onBack) {
        SettingsFeature(
            stringResource(R.string.gallery_capabilities_lead),
            stringResource(R.string.gallery_capabilities_caption),
            SecureXIcons.Eye
        )
        Column {
            SettingsRow(
                SecureXIcons.Camera,
                stringResource(R.string.capabilities_camera),
                stringResource(R.string.capabilities_camera_body)
            )
            SettingsDivider()
            SettingsRow(
                SecureXIcons.Apps,
                stringResource(R.string.capabilities_apps),
                stringResource(R.string.capabilities_apps_body)
            )
            SettingsDivider()
            SettingsRow(
                SecureXIcons.Wifi,
                stringResource(R.string.gallery_capabilities_vpn),
                stringResource(R.string.gallery_capabilities_vpn_body)
            )
            SettingsDivider()
            SettingsRow(
                SecureXIcons.Lock,
                stringResource(R.string.gallery_capabilities_accessibility),
                stringResource(R.string.gallery_capabilities_accessibility_body)
            )
        }
        SettingsNote(SecureXIcons.Message, stringResource(R.string.capabilities_never_sms_body))
    }
}

@Composable
internal fun AboutScreen(onBack: () -> Unit) {
    SettingsScaffold(stringResource(R.string.about_title), onBack) {
        SettingsFeature(
            stringResource(R.string.gallery_about_lead),
            stringResource(R.string.gallery_about_caption),
            SecureXIcons.Book,
            SettingsScene.BOOK
        )
        Column {
            SettingsRow(
                SecureXIcons.Link,
                stringResource(R.string.gallery_about_link),
                stringResource(R.string.gallery_about_link_body)
            )
            SettingsDivider()
            SettingsRow(
                SecureXIcons.Message,
                stringResource(R.string.gallery_about_message),
                stringResource(R.string.about_source_message_body)
            )
            SettingsDivider()
            SettingsRow(
                SecureXIcons.DevicePhone,
                stringResource(R.string.gallery_about_device),
                stringResource(R.string.about_source_device_body)
            )
        }
        SettingsNote(
            SecureXIcons.Help,
            stringResource(R.string.about_uncertain_body),
            SecureXTheme.colors.sky,
            SecureXTheme.colors.blueText
        )
    }
}
