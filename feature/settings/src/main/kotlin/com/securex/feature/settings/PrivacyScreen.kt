package com.securex.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.R as UiR

/** Bundled disclosure. The overview and detailed policy are available offline. */
@Composable
internal fun PrivacyScreen(onBack: () -> Unit) {
    SettingsScaffold(stringResource(R.string.privacy_title), onBack) {
        SecureXDevicePanel(
            stringResource(R.string.gallery_privacy_lead),
            stringResource(R.string.gallery_privacy_caption),
            artwork = Art.drawable.sx_art_shield
        )
        Column {
            SettingsRow(
                Art.drawable.sx_solar_globe,
                stringResource(R.string.gallery_privacy_url),
                stringResource(R.string.gallery_privacy_url_body)
            )
            SettingsDivider()
            SettingsRow(
                Art.drawable.sx_solar_chat,
                stringResource(R.string.gallery_privacy_local),
                stringResource(R.string.gallery_privacy_local_body),
                tone = Tone.BRAND
            )
            SettingsDivider()
            SettingsRow(
                Art.drawable.sx_solar_history,
                stringResource(R.string.gallery_privacy_history),
                stringResource(R.string.gallery_privacy_history_body)
            )
            SettingsDivider()
            SettingsRow(
                Art.drawable.sx_solar_network,
                stringResource(R.string.gallery_privacy_network),
                stringResource(R.string.gallery_privacy_network_body),
                tone = Tone.CAUTION
            )
        }
        DetailedPolicy()
    }
}

@Composable
private fun DetailedPolicy() {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val stateLabel = stringResource(
        if (expanded) UiR.string.redesign_expanded else UiR.string.redesign_collapsed
    )
    Column {
        SettingsDivider()
        SettingsRow(
            Art.drawable.sx_solar_guide,
            stringResource(R.string.gallery_privacy_full),
            modifier = Modifier.semantics { stateDescription = stateLabel },
            onClick = { expanded = !expanded },
            trailing = { SettingsExpansionIcon(expanded) }
        )
        if (expanded) {
            Column(
                Modifier.padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    stringResource(R.string.privacy_date),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecureXTheme.colors.muted
                )
                PolicySection(R.string.privacy_local_title, R.string.privacy_local_body)
                PolicySection(R.string.privacy_content_title, R.string.privacy_content_body)
                PolicySection(R.string.privacy_storage_title, R.string.privacy_storage_body)
                PolicySection(
                    R.string.privacy_observations_title,
                    R.string.privacy_observations_body
                )
                PolicySection(R.string.privacy_permissions_title, R.string.privacy_permissions_body)
                PolicySection(R.string.privacy_controls_title, R.string.privacy_controls_body)
                PolicySection(R.string.privacy_limits_title, R.string.privacy_limits_body)
            }
        }
    }
}

@Composable
private fun PolicySection(title: Int, body: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SettingsSectionTitle(stringResource(title))
        Text(
            stringResource(body),
            style = MaterialTheme.typography.bodyMedium,
            color = SecureXTheme.colors.ink
        )
    }
}
