package com.securex.feature.smsscanner

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXPageTransition
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.sms.InvalidSmsReason
import com.securex.core.domain.sms.SmsTextNormalizer
import com.securex.core.ui.content.ContentArt
import com.securex.core.ui.content.ContentButton
import com.securex.core.ui.content.ContentButtonStyle
import com.securex.core.ui.content.ContentCheckProgress
import com.securex.core.ui.content.ContentCheckStep
import com.securex.core.ui.content.ContentDivider
import com.securex.core.ui.content.ContentField
import com.securex.core.ui.content.ContentIllustration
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
    onShareConsumed: () -> Unit = {}
) {
    composable<SmsScannerDestination> { SmsScannerRoute(onBack, sharedInput, onShareConsumed) }
}

@Composable
private fun SmsScannerRoute(
    onBack: () -> Unit,
    sharedInput: SharedSmsInput?,
    onShareConsumed: () -> Unit,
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
        onSelectLink = viewModel::selectLink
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
    animateScan: Boolean = true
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
                onBack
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
        is SmsScannerUiState.Success -> 2
        else -> 0
    }

@Composable
private fun SmsInputPage(
    input: String,
    error: SmsScannerUiState.Error?,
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
                SecureXIcons.Search,
                onAnalyze,
                enabled = input.isNotBlank()
            )
        }
    ) {
        val colors = SecureXTheme.colors
        Row(
            Modifier.fillMaxWidth().heightIn(min = 127.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.content_message_prompt),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                Text(
                    stringResource(R.string.smsscanner_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink
                )
            }
            ContentIllustration(ContentArt.MESSAGE, Modifier.size(105.dp, 100.dp))
        }
        ContentDivider()
        ContentField(
            value = input,
            onValueChange = onInputChanged,
            label = stringResource(R.string.sms_input),
            placeholder = stringResource(R.string.content_message_hint),
            errorMessage = error?.let { stringResource(it.messageRes) }
        )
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
        ContentNote(SecureXIcons.Lock, stringResource(R.string.content_message_scope))
    }
}

@Composable
private fun SmsProgressPage(
    state: SmsScannerUiState.Loading,
    onBack: () -> Unit,
    animate: Boolean
) {
    ContentToolPage(title = stringResource(R.string.smsscanner_title), onBack = onBack) {
        ContentCheckProgress(
            art = ContentArt.MESSAGE,
            subject = stringResource(R.string.content_message_subject),
            subjectIcon = SecureXIcons.Message,
            steps = listOf(
                ContentCheckStep(
                    SecureXIcons.Message,
                    stringResource(R.string.content_message_check_text),
                    stringResource(R.string.content_message_check_text_body)
                ),
                ContentCheckStep(
                    SecureXIcons.Link,
                    stringResource(R.string.content_message_check_links),
                    stringResource(R.string.content_message_check_links_body)
                )
            ),
            activeIndex = state.stage.ordinal,
            animate = animate
        )
        ContentNote(SecureXIcons.Info, stringResource(R.string.content_message_on_phone))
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
