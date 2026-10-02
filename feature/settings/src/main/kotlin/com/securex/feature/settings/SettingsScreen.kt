package com.securex.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import kotlinx.serialization.Serializable

/** Top-level route of the Settings tab. */
@Serializable
data object SettingsDestination

fun NavGraphBuilder.settingsScreen() {
    composable<SettingsDestination> { SettingsScreen() }
}

/** Settings placeholder. Language, appearance and data controls arrive in Phase 2. */
@Composable
internal fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SecureXTheme.colors.canvas)
            .verticalScroll(rememberScrollState()),
    ) {
        SecureXMasthead(
            title = stringResource(R.string.settings_title),
            eyebrow = stringResource(R.string.settings_eyebrow),
            subtitle = stringResource(R.string.settings_subtitle),
        )
        Column(
            modifier = Modifier.padding(SecureXSpacing.page),
            verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm),
        ) {
            SecureXSectionTitle(stringResource(R.string.settings_section_general))
            SecureXListGroup {
                SecureXNavRow(SecureXIcons.Settings, stringResource(R.string.settings_language), supporting = stringResource(R.string.settings_coming_phase_2), tone = Tone.NEUTRAL)
                SecureXListDivider()
                SecureXNavRow(SecureXIcons.Eye, stringResource(R.string.settings_appearance), supporting = stringResource(R.string.settings_coming_phase_2), tone = Tone.NEUTRAL)
                SecureXListDivider()
                SecureXNavRow(SecureXIcons.Clock, stringResource(R.string.settings_history), supporting = stringResource(R.string.settings_coming_phase_2), tone = Tone.NEUTRAL)
            }

            SecureXSectionTitle(stringResource(R.string.settings_section_detection))
            SecureXNote(
                icon = SecureXIcons.Info,
                title = stringResource(R.string.settings_engine_title),
                body = stringResource(R.string.settings_engine_body),
                tone = Tone.INFO,
            )
            SecureXNote(
                icon = SecureXIcons.Lock,
                title = stringResource(R.string.settings_offline_title),
                body = stringResource(R.string.settings_offline_body),
                tone = Tone.POSITIVE,
            )
        }
    }
}

@Preview(locale = "ar")
@Composable
private fun SettingsScreenPreview() {
    SecureXTheme { SettingsScreen() }
}
