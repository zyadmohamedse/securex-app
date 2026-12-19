package com.securex.feature.smsscanner

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXPageTransition
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.domain.sms.InvalidSmsReason
import com.securex.core.domain.sms.SmsAnalysisStage
import com.securex.core.domain.sms.SmsTextNormalizer
import com.securex.core.ui.content.ContentButton
import com.securex.core.ui.content.ContentButtonStyle
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.content.ContentToolPage
import kotlinx.serialization.Serializable

@Serializable
data object SmsScannerDestination

fun NavController.navigateToSmsScanner() = navigate(SmsScannerDestination) {
    launchSingleTop = true
}

data class SharedSmsInput(val id: Long, val text: String?)

fun NavGraphBuilder.smsScannerScreen(
    onBack: () -> Unit,
    sharedInput: SharedSmsInput? = null,
    onShareConsumed: () -> Unit = {},
    onReviewLink: (String) -> Unit
) {
    composable<SmsScannerDestination> {
        SmsScannerRoute(onBack, sharedInput, onShareConsumed, onReviewLink)
    }
}

@Composable
private fun SmsScannerRoute(
    onBack: () -> Unit,
    sharedInput: SharedSmsInput?,
    onShareConsumed: () -> Unit,
    onReviewLink: (String) -> Unit,
    viewModel: SmsScannerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val input by viewModel.input.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    val context = LocalContext.current
    var clipboardEmpty by remember { mutableStateOf(false) }
    LaunchedEffect(sharedInput) {
        if (sharedInput != null) {
            clipboardEmpty = false
            viewModel.acceptExternal(sharedInput.text)
            onShareConsumed()
        }
    }
    val localBack = when (val current = state) {
        is SmsScannerUiState.Success -> if (current.selectedLink != null) {
            { viewModel.selectLink(null) }
        } else {
            { viewModel.onInputChanged(input) }
        }

        is SmsScannerUiState.Loading -> {
            { viewModel.onInputChanged(input) }
        }

        else -> null
    }
    BackHandler(enabled = localBack != null, onBack = localBack ?: onBack)
    SmsScannerScreen(
        state = state,
        input = input,
        clipboardEmpty = clipboardEmpty,
        onAnalyze = {
            focus.clearFocus()
            viewModel.analyze()
        },
        onInputChanged = {
            clipboardEmpty = false
            viewModel.onInputChanged(it)
        },
        onPaste = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val text = try {
                clipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text
            } catch (_: SecurityException) {
                null
            }
            clipboardEmpty = text.isNullOrEmpty()
            if (!text.isNullOrEmpty()) {
                viewModel.onInputChanged(text.take(SmsTextNormalizer.MAX_LENGTH + 1).toString())
            }
        },
        onClear = {
            clipboardEmpty = false
            viewModel.clear()
        },
        onBack = localBack ?: onBack,
        onSelectLink = viewModel::selectLink,
        onReviewLink = onReviewLink
    )
}

/** Sensitive input and selected link state come exclusively from the active session. */
@Composable
internal fun SmsScannerScreen(
    state: SmsScannerUiState,
    input: String,
    clipboardEmpty: Boolean,
    onAnalyze: () -> Unit,
    onInputChanged: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit,
    onSelectLink: (Int) -> Unit = {},
    animateScan: Boolean = true,
    onReviewLink: ((String) -> Unit)? = null
) {
    SecureXPageTransition(
        state,
        label = "message-check-pages",
        depth = SmsScannerUiState::pageDepth,
        contentKey = SmsScannerUiState::pageDepth
    ) { visibleState ->
        when (visibleState) {
            is SmsScannerUiState.Loading -> SmsProgressPage(visibleState, onBack, animateScan)

            is SmsScannerUiState.Success -> SmsResultPage(
                visibleState,
                onSelectLink,
                onClear,
                onBack,
                onReviewLink
            )

            else -> SmsInputPage(
                input,
                visibleState as? SmsScannerUiState.Error,
                clipboardEmpty,
                onInputChanged,
                onAnalyze,
                onPaste,
                onBack
            )
        }
    }
}

private val SmsScannerUiState.pageDepth: Int
    get() = when (this) {
        is SmsScannerUiState.Loading -> 1
        is SmsScannerUiState.Success -> if (selectedLink == null) 2 else 3
        else -> 0
    }

@Composable
private fun SmsInputPage(
    input: String,
    inputError: SmsScannerUiState.Error?,
    clipboardEmpty: Boolean,
    onInputChanged: (String) -> Unit,
    onAnalyze: () -> Unit,
    onPaste: () -> Unit,
    onBack: () -> Unit
) {
    ContentToolPage(
        title = stringResource(R.string.smsscanner_title),
        onBack = onBack,
        actions = {
            ContentButton(
                stringResource(R.string.sms_analyze),
                Art.drawable.sx_solar_chat,
                onAnalyze,
                enabled = input.isNotBlank()
            )
        }
    ) {
        val colors = SecureXTheme.colors
        SecureXDevicePanel(
            title = stringResource(R.string.content_message_prompt),
            description = stringResource(R.string.content_message_scope),
            artwork = Art.drawable.sx_art_message,
            tint = ToolTint.MESSAGE
        )
        val validation = inputError?.let { stringResource(it.messageRes) }
        OutlinedTextField(
            value = input,
            onValueChange = onInputChanged,
            modifier = Modifier.fillMaxWidth().semantics {
                if (validation != null) error(validation)
            },
            label = { Text(stringResource(R.string.sms_input)) },
            placeholder = { Text(stringResource(R.string.content_message_hint)) },
            minLines = 5,
            maxLines = 9,
            shape = SecureXShapes.control,
            isError = validation != null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.paper,
                unfocusedContainerColor = colors.paper,
                errorContainerColor = colors.paper,
                unfocusedBorderColor = colors.muted,
                focusedBorderColor = colors.blueText,
                focusedLabelColor = colors.blueText
            )
        )
        if (validation != null) {
            ContentNote(SecureXIcons.Alert, validation, Tone.CAUTION)
        }
        if (input.isBlank()) {
            ContentButton(
                stringResource(R.string.sms_paste),
                SecureXIcons.Clipboard,
                onPaste,
                ContentButtonStyle.OUTLINE
            )
        }
        if (clipboardEmpty) {
            ContentNote(
                SecureXIcons.Info,
                stringResource(R.string.sms_clipboard_empty),
                Tone.CAUTION
            )
        }
    }
}

@Composable
private fun SmsProgressPage(
    state: SmsScannerUiState.Loading,
    onBack: () -> Unit,
    animate: Boolean
) {
    ContentToolPage(title = stringResource(R.string.smsscanner_title), onBack = onBack) {
        val textStage = state.stage == SmsAnalysisStage.TEXT
        val label = if (textStage) {
            R.string.content_message_check_text
        } else {
            R.string.content_message_check_links
        }
        val body = if (textStage) {
            R.string.content_message_check_text_body
        } else {
            R.string.content_message_check_links_body
        }
        Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
            SecureXDevicePanel(
                title = stringResource(label),
                description = stringResource(body),
                artwork = Art.drawable.sx_art_message,
                tint = ToolTint.MESSAGE,
                badge = stringResource(R.string.content_message_on_phone),
                badgeIcon = Art.drawable.sx_solar_lock
            ) {
                if (animate) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = illustrationColors.highlight,
                        trackColor = illustrationColors.outline
                    )
                }
            }
        }
    }
}

private val SmsScannerUiState.Error.messageRes: Int
    get() = if (invalidShare) {
        R.string.sms_share_invalid
    } else {
        when (reason) {
            InvalidSmsReason.EMPTY -> R.string.sms_empty
            InvalidSmsReason.TOO_LONG -> R.string.sms_too_long
            InvalidSmsReason.INVALID_TEXT, null -> R.string.sms_invalid_text
        }
    }
