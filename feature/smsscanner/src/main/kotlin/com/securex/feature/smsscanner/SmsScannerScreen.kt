package com.securex.feature.smsscanner

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.sms.InvalidSmsReason
import com.securex.core.domain.sms.SmsTextNormalizer
import com.securex.core.model.SmsLinkStatus
import com.securex.core.ui.R as UiR
import com.securex.core.ui.verdict.RiskVerdictView
import com.securex.core.ui.verdict.UrlDestinationView
import kotlinx.serialization.Serializable
/** Type-safe route of this feature. */
@Serializable
data object SmsScannerDestination

fun NavController.navigateToSmsScanner() = navigate(SmsScannerDestination)

data class SharedSmsInput(val id: Long, val text: String?)

fun NavGraphBuilder.smsScannerScreen(
    onBack: () -> Unit,
    sharedInput: SharedSmsInput? = null,
    onShareConsumed: () -> Unit = {
    }
) {
    composable<SmsScannerDestination> { SmsScannerRoute(onBack, sharedInput, onShareConsumed) }
}

@Composable
internal fun SmsScannerRoute(
    onBack: () -> Unit,
    sharedInput: SharedSmsInput?,
    onShareConsumed: () -> Unit,
    viewModel: SmsScannerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val input by viewModel.input.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var clipboardEmpty by remember { mutableStateOf(false) }
    LaunchedEffect(sharedInput) {
        if (sharedInput != null) {
            viewModel.acceptExternal(sharedInput.text)
            onShareConsumed()
        }
    }
    SmsScannerScreen(
        state,
        input,
        clipboardEmpty,
        viewModel::analyze,
        {
            clipboardEmpty = false
            viewModel.onInputChanged(it)
        },
        onPaste = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val text = try {
                clipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text
            } catch (
                _: SecurityException
            ) {
                null
            }
            clipboardEmpty = text.isNullOrEmpty()
            if (!clipboardEmpty) {
                viewModel.onInputChanged(text!!.take(SmsTextNormalizer.MAX_LENGTH + 1).toString())
            }
        },
        onClear = {
            clipboardEmpty = false
            viewModel.clear()
        },
        onBack = onBack
    )
}

/** Stateless presentation. Sensitive strings never enter saved state or route arguments. */
@Composable
internal fun SmsScannerScreen(
    state: SmsScannerUiState,
    input: String,
    clipboardEmpty: Boolean,
    onAnalyze: () -> Unit,
    onInputChanged: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    SecureXPage(
        stringResource(
            if (state is SmsScannerUiState.Success) {
                R.string.sms_result
            } else {
                R.string.smsscanner_title
            }
        ),
        onBack
    ) {
        if (state is SmsScannerUiState.Loading) {
            SecureXNavRow(
                SecureXIcons.ArrowBack,
                stringResource(android.R.string.cancel),
                onClick = { onInputChanged(input) }
            )
        }
        if (state is SmsScannerUiState.Success) {
            RiskVerdictView(
                state.result.verdict,
                rulesCoverage = stringResource(R.string.sms_coverage)
            )
            var messageExpanded by remember(state.result) { mutableStateOf(false) }
            SecureXDisclosure(
                stringResource(R.string.redesign_message),
                messageExpanded,
                {
                    messageExpanded =
                        !messageExpanded
                },
                stringResource(
                    if (messageExpanded) {
                        UiR.string.redesign_expanded
                    } else {
                        UiR.string.redesign_collapsed
                    }
                )
            ) {
                Text(
                    state.result.message,
                    style = MaterialTheme.typography.bodyMedium.merge(
                        TextStyle(textDirection = TextDirection.Content)
                    ),
                    color = SecureXTheme.colors.ink
                )
            }
            if (state.result.detectorFailed) {
                SecureXNote(
                    SecureXIcons.Alert,
                    stringResource(R.string.sms_detector_failed),
                    tone = Tone.CAUTION
                )
            }
            SecureXSectionTitle(stringResource(R.string.sms_links))
            if (state.result.links.isEmpty()) {
                SecureXNote(
                    SecureXIcons.Info,
                    stringResource(R.string.sms_no_links),
                    tone = Tone.NEUTRAL
                )
            }
            state.result.links.forEach { link ->
                val linkResult = link.result
                if (linkResult != null) {
                    UrlDestinationView(linkResult)
                    RiskVerdictView(linkResult.verdict, compact = true)
                } else {
                    Text(
                        link.url,
                        style = MaterialTheme.typography.bodyMedium.merge(
                            TextStyle(textDirection = TextDirection.Ltr)
                        ),
                        color = SecureXTheme.colors.ink
                    )
                    SecureXNote(
                        SecureXIcons.Alert,
                        stringResource(
                            if (link.status ==
                                SmsLinkStatus.INVALID
                            ) {
                                R.string.sms_link_invalid
                            } else {
                                R.string.sms_link_failed
                            }
                        ),
                        tone = Tone.CAUTION
                    )
                }
            }
            if (state.result.omittedLinkCount > 0) {
                SecureXNote(
                    SecureXIcons.Info,
                    pluralStringResource(
                        R.plurals.sms_links_omitted,
                        state.result.omittedLinkCount,
                        state.result.omittedLinkCount
                    ),
                    tone = Tone.CAUTION
                )
            }
            SecureXPrimaryButton(stringResource(R.string.sms_edit), { onInputChanged(input) })
        } else {
            SecureXTextField(
                input,
                onInputChanged,
                stringResource(R.string.sms_input),
                singleLine = false,
                minLines = 5,
                enabled = state !is SmsScannerUiState.Loading,
                errorText = (state as? SmsScannerUiState.Error)?.let {
                    stringResource(it.messageRes)
                }
            )
            com.securex.core.designsystem.component.SecureXInputActions(
                stringResource(R.string.sms_paste),
                stringResource(R.string.sms_clear),
                onPaste,
                onClear,
                enabled = state !is SmsScannerUiState.Loading
            )
            if (clipboardEmpty) {
                SecureXNote(
                    SecureXIcons.Info,
                    stringResource(R.string.sms_clipboard_empty),
                    tone = Tone.NEUTRAL
                )
            }
            com.securex.core.designsystem.component.SecureXScanButton(
                stringResource(R.string.sms_analyze),
                onAnalyze,
                enabled = state !is SmsScannerUiState.Loading,
                busy = state is SmsScannerUiState.Loading,
                icon = SecureXIcons.Message
            )
            if (state is SmsScannerUiState.Loading) {
                com.securex.core.designsystem.component.SecureXWorkIndicator(
                    stringResource(UiR.string.health_visual_message_working),
                    SecureXIcons.Message
                )
            }
        }
        if (state is SmsScannerUiState.Success) {
            SecureXNavRow(SecureXIcons.Trash, stringResource(R.string.sms_clear), onClick = onClear)
        }
        com.securex.core.designsystem.component.SecureXScopeCaption(
            SecureXIcons.Lock,
            stringResource(R.string.sms_privacy) + " " +
                stringResource(R.string.sms_privacy_body)
        )
    }
}

private val SmsScannerUiState.Error.messageRes: Int get() = if (invalidShare) {
    R.string.sms_share_invalid
} else {
    when (reason) {
        InvalidSmsReason.EMPTY -> R.string.sms_empty
        InvalidSmsReason.TOO_LONG -> R.string.sms_too_long
        InvalidSmsReason.INVALID_TEXT -> R.string.sms_invalid_text
        null -> R.string.sms_invalid_text
    }
}
