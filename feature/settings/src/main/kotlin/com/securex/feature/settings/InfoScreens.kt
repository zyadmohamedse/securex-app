package com.securex.feature.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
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
        onBack = onBack,
    ) {
        SecureXSectionTitle(stringResource(R.string.capabilities_when_needed))
        SecureXListGroup {
            SecureXNavRow(SecureXIcons.Camera, stringResource(R.string.capabilities_camera), supporting = stringResource(R.string.capabilities_camera_body), tone = Tone.NEUTRAL)
            SecureXListDivider()
            SecureXNavRow(SecureXIcons.Wifi, stringResource(R.string.capabilities_network), supporting = stringResource(R.string.capabilities_network_body), tone = Tone.INFO)
            SecureXListDivider()
            SecureXNavRow(SecureXIcons.Apps, stringResource(R.string.capabilities_apps), supporting = stringResource(R.string.capabilities_apps_body), tone = Tone.POSITIVE)
        }
        SecureXSectionTitle(stringResource(R.string.capabilities_never))
        SecureXNote(SecureXIcons.Message, stringResource(R.string.capabilities_never_sms), body = stringResource(R.string.capabilities_never_sms_body), tone = Tone.CAUTION)
        SecureXNote(SecureXIcons.Lock, stringResource(R.string.capabilities_never_internet), body = stringResource(R.string.capabilities_never_internet_body), tone = Tone.POSITIVE)
    }
}

/** "How SecureX works" (design: about.png). */
@Composable
internal fun AboutScreen(onBack: () -> Unit) {
    SettingsScaffold(
        title = stringResource(R.string.about_title),
        eyebrow = stringResource(R.string.about_eyebrow),
        subtitle = stringResource(R.string.about_subtitle),
        onBack = onBack,
    ) {
        SecureXLeadCard {
            Text(stringResource(R.string.about_rule_label), style = MaterialTheme.typography.labelMedium, color = SecureXTheme.colors.onGold)
            Text(stringResource(R.string.about_rule), style = MaterialTheme.typography.titleMedium, color = SecureXTheme.colors.onGold)
        }
        SecureXSectionTitle(stringResource(R.string.about_sources))
        SecureXListGroup {
            SecureXNavRow(SecureXIcons.Link, stringResource(R.string.about_source_link), supporting = stringResource(R.string.about_source_link_body), tone = Tone.BRAND)
            SecureXListDivider()
            SecureXNavRow(SecureXIcons.Message, stringResource(R.string.about_source_message), supporting = stringResource(R.string.about_source_message_body), tone = Tone.REVIEW)
            SecureXListDivider()
            SecureXNavRow(SecureXIcons.Shield, stringResource(R.string.about_source_device), supporting = stringResource(R.string.about_source_device_body), tone = Tone.POSITIVE)
        }
        SecureXNote(SecureXIcons.Help, stringResource(R.string.about_uncertain_title), body = stringResource(R.string.about_uncertain_body), tone = Tone.CAUTION)
    }
}

/** Local history (design: history.png). Empty until Phase 3 stores redacted result summaries. */
@Composable
internal fun HistoryScreen(onBack: () -> Unit) {
    SettingsScaffold(
        title = stringResource(R.string.history_title),
        eyebrow = stringResource(R.string.history_eyebrow),
        subtitle = stringResource(R.string.history_subtitle),
        onBack = onBack,
    ) {
        SecureXNote(SecureXIcons.List, stringResource(R.string.history_empty_title), body = stringResource(R.string.history_empty_body), tone = Tone.NEUTRAL)
        SecureXNote(SecureXIcons.Lock, stringResource(R.string.history_minimal_title), body = stringResource(R.string.history_minimal_body), tone = Tone.POSITIVE)
    }
}

/** Data controls (design: data_controls.png): exactly what is, and is not, stored on the device. */
@Composable
internal fun DataControlsScreen(onBack: () -> Unit) {
    SettingsScaffold(
        title = stringResource(R.string.data_title),
        eyebrow = stringResource(R.string.data_eyebrow),
        subtitle = stringResource(R.string.data_subtitle),
        onBack = onBack,
    ) {
        SecureXNote(SecureXIcons.Lock, stringResource(R.string.data_on_device_title), body = stringResource(R.string.data_on_device_body), tone = Tone.POSITIVE)
        SecureXSectionTitle(stringResource(R.string.data_stored))
        SecureXListGroup {
            SecureXNavRow(SecureXIcons.Clock, stringResource(R.string.data_results), supporting = stringResource(R.string.data_results_body), tone = Tone.CAUTION)
            SecureXListDivider()
            SecureXNavRow(SecureXIcons.Message, stringResource(R.string.data_messages), supporting = stringResource(R.string.data_messages_body), tone = Tone.POSITIVE)
            SecureXListDivider()
            SecureXNavRow(SecureXIcons.Link, stringResource(R.string.data_links), supporting = stringResource(R.string.data_links_body), tone = Tone.INFO)
            SecureXListDivider()
            SecureXNavRow(SecureXIcons.Settings, stringResource(R.string.data_preferences), supporting = stringResource(R.string.data_preferences_body), tone = Tone.NEUTRAL)
        }
        SecureXNote(SecureXIcons.Info, stringResource(R.string.data_delete_title), body = stringResource(R.string.data_delete_body), tone = Tone.INFO)
    }
}

@Preview(locale = "ar")
@Composable
private fun DataControlsPreview() {
    SecureXTheme { DataControlsScreen {} }
}
