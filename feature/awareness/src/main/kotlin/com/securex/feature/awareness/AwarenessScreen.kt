package com.securex.feature.awareness

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXObservation
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.SecureXSymbol
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.R as UiR
import kotlinx.serialization.Serializable

/** Type-safe route of this feature. */
@Serializable
data object AwarenessDestination

fun NavController.navigateToAwareness() = navigate(AwarenessDestination)

fun NavGraphBuilder.awarenessScreen(onBack: () -> Unit) {
    composable<AwarenessDestination> { AwarenessScreen(onBack = onBack) }
}

/** Bundled guidance tied to current capabilities; no feed, account or network dependency. */
@Composable
internal fun AwarenessScreen(onBack: () -> Unit) {
    SecureXPage(stringResource(R.string.gallery_safety_guide), onBack) {
        val colors = SecureXTheme.colors
        SecureXDevicePanel(
            stringResource(R.string.gallery_link_where),
            stringResource(R.string.gallery_link_explain),
            artwork = Art.drawable.sx_art_link
        )
        val host = stringResource(R.string.gallery_sample_host)
        val path = stringResource(R.string.gallery_sample_path)
        SecureXCard {
            Text(
                buildAnnotatedString {
                    append(stringResource(R.string.gallery_sample_prefix))
                    withStyle(
                        SpanStyle(
                            background = colors.amberSoft,
                            color = colors.amberText,
                            fontWeight = FontWeight.Bold
                        )
                    ) { append(host) }
                    append(path)
                },
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr)
            )
            HorizontalDivider(color = colors.line)
            Column {
                AddressPart(Art.drawable.sx_solar_globe, R.string.gallery_link_host, host, true)
                AddressPart(Art.drawable.sx_solar_layers, R.string.guide_page_path, path, false)
            }
        }
        SecureXSectionTitle(stringResource(R.string.gallery_daily_situations))
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                R.string.gallery_urgent_title to R.string.gallery_urgent_message,
                R.string.gallery_device_change_title to R.string.gallery_device_change,
                R.string.gallery_camera_title to R.string.gallery_permission_request,
                R.string.gallery_network_change_title to R.string.gallery_network_change
            ).forEachIndexed { index, (title, body) ->
                val icon = listOf(
                    Art.drawable.sx_solar_chat,
                    Art.drawable.sx_solar_device_selected,
                    Art.drawable.sx_solar_camera,
                    Art.drawable.sx_solar_network_selected
                )[index]
                var expanded by remember { mutableStateOf(false) }
                SecureXDisclosure(
                    stringResource(title),
                    expanded,
                    { expanded = !expanded },
                    stringResource(
                        if (expanded) {
                            UiR.string.redesign_expanded
                        } else {
                            UiR.string.redesign_collapsed
                        }
                    ),
                    leading = {
                        SecureXSymbol(
                            icon,
                            listOf(
                                Tone.CAUTION,
                                Tone.INFO,
                                Tone.BRAND,
                                Tone.POSITIVE
                            )[index]
                        )
                    }
                ) {
                    Text(stringResource(body), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun AddressPart(icon: Int, label: Int, value: String, site: Boolean) {
    val tone = if (site) Tone.CAUTION else Tone.INFO
    SecureXObservation(icon, tone, first = site, last = !site) {
        Text(
            stringResource(label),
            color = SecureXTheme.colors.muted,
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            value,
            color = SecureXTheme.colors.ink,
            style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr)
        )
    }
}
