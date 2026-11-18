package com.securex.feature.awareness

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.ui.health.HealthScaffold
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
    HealthScaffold(title = stringResource(R.string.awareness_title), onBack = onBack) {
        SecureXNote(SecureXIcons.Book, stringResource(R.string.awareness_local))
        SecureXNote(
            SecureXIcons.Link,
            stringResource(R.string.awareness_link_title),
            body = stringResource(R.string.awareness_link_body),
            tone = Tone.CAUTION
        )
        SecureXNote(
            SecureXIcons.Message,
            stringResource(R.string.awareness_message_title),
            body = stringResource(R.string.awareness_message_body),
            tone = Tone.CAUTION
        )
        SecureXNote(
            SecureXIcons.Shield,
            stringResource(R.string.awareness_health_title),
            body = stringResource(R.string.awareness_health_body)
        )
        SecureXNote(
            SecureXIcons.Apps,
            stringResource(R.string.awareness_apps_title),
            body = stringResource(R.string.awareness_apps_body)
        )
        SecureXNote(
            SecureXIcons.Wifi,
            stringResource(R.string.awareness_network_title),
            body = stringResource(R.string.awareness_network_body)
        )
    }
}
