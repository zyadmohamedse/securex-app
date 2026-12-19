package com.securex.feature.urlscanner

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.model.UrlLookupQuota
import com.securex.core.ui.verdict.ContentDestination

@Composable
internal fun LinkInputPage(
    input: String,
    host: String?,
    error: UrlScannerError?,
    clipboardEmpty: Boolean,
    onAnalyze: () -> Unit,
    onInputChanged: (String) -> Unit,
    onPaste: () -> Unit,
    shared: Boolean,
    onBack: () -> Unit,
    onlineConfigured: Boolean,
    quota: UrlLookupQuota?,
    otherChecks: (@Composable () -> Unit)?
) {
    val root = otherChecks != null
    val problem = error?.let { stringResource(it.messageRes) }
    SecureXPage(
        title = stringResource(if (root) R.string.content_title else R.string.urlscanner_title),
        onBack = if (root) null else onBack,
        showWordmark = root
    ) {
        SecureXDevicePanel(
            title = stringResource(
                if (shared) R.string.content_link_review else R.string.content_link_prompt
            ),
            artwork = Art.drawable.sx_art_link,
            tint = ToolTint.MESSAGE,
            badge = if (shared) stringResource(R.string.content_shared_link) else null,
            badgeIcon = Art.drawable.sx_solar_letter
        ) {
            LinkField(input, onInputChanged, onPaste, problem)
            val message = problem ?: if (clipboardEmpty) {
                stringResource(R.string.urlscanner_clipboard_empty)
            } else {
                null
            }
            if (message != null) {
                Text(
                    message,
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = illustrationColors.highlight,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (host != null) ContentDestination(host)
            // On large-text phones reserve the empty state for the other tools.
            // Keep the field stationary and reveal the disclosure with the submit action.
            if (!root || input.isNotBlank() || LocalDensity.current.fontScale <= 1.3f) {
                LinkSubmission(onlineConfigured, quota, onAnalyze, enabled = input.isNotBlank())
            }
        }
        otherChecks?.invoke()
    }
}

@Composable
private fun LinkField(
    input: String,
    onInputChanged: (String) -> Unit,
    onPaste: () -> Unit,
    problem: String?
) {
    val label = stringResource(R.string.urlscanner_input_label)
    val focus = LocalFocusManager.current
    val style = MaterialTheme.typography.bodyLarge.copy(
        textDirection = TextDirection.Ltr,
        textAlign = TextAlign.Left
    )
    OutlinedTextField(
        value = input,
        onValueChange = onInputChanged,
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = label
            problem?.let { error(it) }
        },
        textStyle = style,
        placeholder = { Text(stringResource(R.string.content_link_placeholder), style = style) },
        trailingIcon = {
            IconButton(onClick = onPaste) {
                Icon(
                    painterResource(SecureXIcons.Clipboard),
                    contentDescription = stringResource(R.string.urlscanner_clipboard),
                    modifier = Modifier.size(24.dp),
                    tint = illustrationColors.highlight
                )
            }
        },
        shape = SecureXShapes.control,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = illustrationColors.inset,
            unfocusedContainerColor = illustrationColors.inset,
            focusedTextColor = illustrationColors.title,
            unfocusedTextColor = illustrationColors.title,
            focusedPlaceholderColor = illustrationColors.metadata,
            unfocusedPlaceholderColor = illustrationColors.metadata,
            focusedBorderColor = illustrationColors.highlight,
            unfocusedBorderColor = if (problem == null) {
                illustrationColors.metadata
            } else {
                illustrationColors.highlight
            },
            cursorColor = illustrationColors.highlight
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Uri,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { focus.clearFocus() })
    )
}

private val UrlScannerError.messageRes: Int
    get() = when (this) {
        UrlScannerError.EMPTY_INPUT -> R.string.urlscanner_error_empty
        UrlScannerError.NOT_A_URL -> R.string.urlscanner_error_not_a_url
        UrlScannerError.UNSUPPORTED_SCHEME -> R.string.urlscanner_error_unsupported_scheme
        UrlScannerError.TOO_LONG -> R.string.urlscanner_error_too_long
        UrlScannerError.ANALYSIS_FAILED -> R.string.urlscanner_error_analysis_failed
        UrlScannerError.NON_URL_QR -> R.string.qr_not_url
        UrlScannerError.INVALID_SHARE -> R.string.share_invalid
    }
