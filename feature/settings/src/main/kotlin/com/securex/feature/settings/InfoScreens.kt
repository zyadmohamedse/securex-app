package com.securex.feature.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXLeadCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
/*
 * Information screens. They describe the app's real behavior today; nothing here is
 * placeholder data. When later phases add history or permissions, these screens get real state.
 */

/** "What can SecureX check?" (design: capabilities.png). Lists permissions asked only when needed. */
@Composable
internal fun CapabilitiesScreen(onBack: () -> Unit) {
    SettingsScaffold(
        title = stringResource(R.string.capabilities_title),
        eyebrow = stringResource(R.string.capabilities_eyebrow),
        subtitle = stringResource(R.string.capabilities_subtitle),
        onBack = onBack
    ) {
        SecureXSectionTitle(stringResource(R.string.capabilities_when_needed))
        SecureXListGroup {
            SecureXNavRow(
                SecureXIcons.Camera,
                stringResource(R.string.capabilities_camera),
                supporting = stringResource(R.string.capabilities_camera_body),
                tone = Tone.NEUTRAL
            )
            SecureXListDivider()
            SecureXNavRow(
                SecureXIcons.Wifi,
                stringResource(R.string.capabilities_network),
                supporting = stringResource(R.string.capabilities_network_body),
                tone = Tone.INFO
            )
            SecureXListDivider()
            SecureXNavRow(
                SecureXIcons.Apps,
                stringResource(R.string.capabilities_apps),
                supporting = stringResource(R.string.capabilities_apps_body),
                tone = Tone.POSITIVE
            )
        }
        SecureXSectionTitle(stringResource(R.string.capabilities_never))
        SecureXNote(
            SecureXIcons.Message,
            stringResource(R.string.capabilities_never_sms),
            body = stringResource(R.string.capabilities_never_sms_body),
            tone = Tone.CAUTION
        )
        SecureXNote(
            SecureXIcons.Lock,
            stringResource(R.string.capabilities_never_internet),
            body = stringResource(R.string.capabilities_never_internet_body),
            tone = Tone.POSITIVE
        )
    }
}

/** "How SecureX works" (design: about.png). */
@Composable
internal fun AboutScreen(onBack: () -> Unit) {
    SettingsScaffold(
        title = stringResource(R.string.about_title),
        eyebrow = stringResource(R.string.about_eyebrow),
        subtitle = stringResource(R.string.about_subtitle),
        onBack = onBack
    ) {
        SecureXCard {
            Text(
                stringResource(R.string.about_rule_label),
                style = MaterialTheme.typography.labelMedium,
                color = SecureXTheme.colors.ink
            )
            Text(
                stringResource(R.string.about_rule),
                style = MaterialTheme.typography.titleMedium,
                color = SecureXTheme.colors.ink
            )
        }
        SecureXSectionTitle(stringResource(R.string.about_sources))
        SecureXListGroup {
            SecureXNavRow(
                SecureXIcons.Link,
                stringResource(R.string.about_source_link),
                supporting = stringResource(R.string.about_source_link_body),
                tone = Tone.BRAND
            )
            SecureXListDivider()
            SecureXNavRow(
                SecureXIcons.Message,
                stringResource(R.string.about_source_message),
                supporting = stringResource(R.string.about_source_message_body),
                tone = Tone.REVIEW
            )
            SecureXListDivider()
            SecureXNavRow(
                SecureXIcons.Shield,
                stringResource(R.string.about_source_device),
                supporting = stringResource(R.string.about_source_device_body),
                tone = Tone.POSITIVE
            )
        }
        SecureXNote(
            SecureXIcons.Help,
            stringResource(R.string.about_uncertain_title),
            body = stringResource(R.string.about_uncertain_body),
            tone = Tone.CAUTION
        )
    }
}
