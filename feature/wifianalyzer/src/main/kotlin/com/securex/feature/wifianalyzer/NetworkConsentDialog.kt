package com.securex.feature.wifianalyzer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSymbol
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

/** No work starts on dismissal. The caller owns session-only authorization and optional scan. */
@Composable
internal fun NetworkConsentDialog(
    title: Int,
    body: Int,
    confirm: Int,
    onConfirm: () -> Unit,
    onKeepLocal: () -> Unit,
    onDismiss: () -> Unit
) {
    NetworkPermissionPrompt(
        title = stringResource(title),
        body = stringResource(body),
        icon = if (body == R.string.network_action_router_body) {
            Art.drawable.sx_solar_server
        } else {
            Art.drawable.sx_solar_lock
        },
        timing = stringResource(R.string.network_consent_timing),
        confirm = stringResource(confirm),
        cancel = stringResource(R.string.network_keep_disabled),
        onConfirm = onConfirm,
        onCancel = onKeepLocal,
        onDismiss = onDismiss
    )
}

/** Keep the disclosure and both decisions reachable even on short or enlarged layouts. */
@Composable
internal fun NetworkPermissionPrompt(
    title: String,
    body: String,
    icon: Int,
    confirm: String,
    cancel: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit = onCancel,
    timing: String? = null
) {
    val colors = SecureXTheme.colors
    NetworkDecisionWindow(onDismiss) {
        Surface(shape = SecureXShapes.card, color = colors.paper, contentColor = colors.ink) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecureXSymbol(icon)
                Text(
                    title,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge
                )
                Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                if (timing != null) {
                    SecureXNote(Art.drawable.sx_solar_clock, timing)
                }
                SecureXPrimaryButton(
                    confirm,
                    onConfirm,
                    containerColor = colors.gold,
                    contentColor = colors.onGold
                )
                SecureXSecondaryButton(cancel, onCancel)
            }
        }
    }
}

/** Android creates a separate window. Keep the calling screen's per-app reading order. */
@Composable
private fun NetworkDecisionWindow(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val direction = LocalLayoutDirection.current
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides direction, content = content)
    }
}
