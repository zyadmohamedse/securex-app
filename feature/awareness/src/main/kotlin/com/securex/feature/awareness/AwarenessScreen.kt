package com.securex.feature.awareness

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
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
    SecureXGalleryPage(
        title = stringResource(R.string.gallery_safety_guide),
        onBack = onBack,
        separateBackRow = true
    ) {
        val colors = SecureXTheme.colors
        Text(
            stringResource(R.string.gallery_link_where),
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            stringResource(R.string.gallery_link_explain),
            color = colors.muted,
            style = MaterialTheme.typography.bodyMedium
        )
        val host = stringResource(R.string.gallery_sample_host)
        SecureXCard {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(SecureXIcons.Globe),
                    null,
                    Modifier.size(29.dp),
                    tint = colors.blueText
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        stringResource(R.string.gallery_link_host),
                        color = colors.muted,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        host,
                        style = MaterialTheme.typography.titleLarge.copy(
                            textDirection = TextDirection.Ltr
                        )
                    )
                }
            }
        }
        Text(
            buildAnnotatedString {
                append(stringResource(R.string.gallery_sample_prefix))
                withStyle(
                    SpanStyle(
                        background = colors.amberSoft,
                        color = colors.ink,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(host)
                }
                append(stringResource(R.string.gallery_sample_path))
            },
            modifier = Modifier.fillMaxWidth().padding(bottom = 15.dp),
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)
        )
        SecureXSectionTitle(stringResource(R.string.gallery_daily_situations))
        Column(Modifier.fillMaxWidth()) {
            listOf(
                R.string.gallery_urgent_title to R.string.gallery_urgent_message,
                R.string.gallery_device_change_title to R.string.gallery_device_change,
                R.string.gallery_camera_title to R.string.gallery_permission_request,
                R.string.gallery_network_change_title to R.string.gallery_network_change
            ).forEachIndexed { index, (title, body) ->
                if (index > 0) HorizontalDivider(color = colors.line)
                Column(Modifier.padding(vertical = 12.dp)) {
                    Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        stringResource(body),
                        Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }
    }
}
