package com.securex.feature.urlscanner

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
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
import com.securex.core.domain.url.UrlParser
import com.securex.core.ui.R as UiR
import com.securex.core.ui.verdict.RiskVerdictView
import com.securex.core.ui.verdict.UrlDestinationView
@Composable
fun UrlScannerRoute(
    onBack: () -> Unit,
    sharedInput: SharedUrlInput? = null,
    onShareConsumed: () -> Unit = {},
    initialQr: Boolean = false,
    onSelectQr: (() -> Unit)? = null,
    onSelectLink: (() -> Unit)? = null,
    viewModel: UrlScannerViewModel = hiltViewModel(),
    otherCheck: (@Composable () -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val input by viewModel.input.collectAsStateWithLifecycle()
    val scanning by viewModel.scanning.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var clipboardEmpty by remember { mutableStateOf(false) }
    LaunchedEffect(viewModel) { viewModel.initializeMode(initialQr) }
    LaunchedEffect(sharedInput) {
        if (sharedInput != null) {
            viewModel.acceptExternal(sharedInput.text)
            onShareConsumed()
        }
    }
    if (scanning) {
        QrScannerRoute(onDecoded = {
            viewModel.acceptExternal(it, fromQr = true)
        }, onBack = onSelectLink ?: viewModel::stopQr)
    } else {
        UrlScannerScreen(
            state,
            input,
            clipboardEmpty,
            onAnalyze = { viewModel.analyze(input) },
            onInputChanged = {
                clipboardEmpty = false
                viewModel.onInputChanged(it)
            },
            onPaste = {
                val clipboard = context.getSystemService(
                    Context.CLIPBOARD_SERVICE
                ) as ClipboardManager
                // Do not coerce URIs or intents: only user-requested plain text is accepted.
                val text = try {
                    clipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text
                } catch (
                    _: SecurityException
                ) {
                    null
                }
                if (text == null || text.isEmpty()) {
                    clipboardEmpty = true
                } else {
                    clipboardEmpty = false
                    viewModel.onInputChanged(text.take(UrlParser.MAX_LENGTH + 1).toString())
                }
            },
            onScanQr = onSelectQr ?: viewModel::startQr,
            onBack = onBack,
            otherCheck = otherCheck
        )
    }
}

/** Complete URLs live in ViewModel memory, never rememberSaveable or navigation arguments. */
@Composable
internal fun UrlScannerScreen(
    uiState: UrlScannerUiState,
    input: String,
    clipboardEmpty: Boolean,
    onAnalyze: () -> Unit,
    onInputChanged: (String) -> Unit,
    onPaste: () -> Unit,
    onScanQr: () -> Unit,
    onBack: () -> Unit,
    otherCheck: (@Composable () -> Unit)? = null
) {
    SecureXPage(
        stringResource(
            when (uiState) {
                is UrlScannerUiState.Decoded -> R.string.redesign_qr_destination
                is UrlScannerUiState.Success -> R.string.urlscanner_result
                else -> R.string.urlscanner_title
            }
        ),
        onBack
    ) {
        if (uiState is UrlScannerUiState.Loading) {
            SecureXNavRow(
                SecureXIcons.ArrowBack,
                stringResource(R.string.redesign_cancel),
                onClick = { onInputChanged(input) }
            )
        }
        if (uiState is UrlScannerUiState.Success) {
            UrlDestinationView(uiState.result)
            RiskVerdictView(uiState.result.verdict)
            if (uiState.historyFailed) {
                SecureXNote(
                    SecureXIcons.Info,
                    stringResource(R.string.urlscanner_history_failed),
                    tone = Tone.CAUTION
                )
            }
            SecureXPrimaryButton(stringResource(R.string.urlscanner_edit), onClick = {
                onInputChanged("")
            })
            SecureXNavRow(
                SecureXIcons.Link,
                stringResource(
                    R.string.redesign_url_edit
                ),
                onClick = {
                    onInputChanged(input)
                }
            )
        } else {
            if (uiState is UrlScannerUiState.Decoded) {
                SecureXCard {
                    Text(
                        stringResource(UiR.string.ui_destination_host),
                        style = MaterialTheme.typography.bodySmall,
                        color = SecureXTheme.colors.muted
                    )
                    Text(
                        uiState.host,
                        style = MaterialTheme.typography.headlineSmall.merge(
                            TextStyle(textDirection = TextDirection.Ltr)
                        ),
                        color = SecureXTheme.colors.ink
                    )
                    SecureXNote(
                        SecureXIcons.Info,
                        stringResource(R.string.redesign_qr_unchecked)
                    )
                }
            }
            SecureXTextField(
                value = input, onValueChange = onInputChanged,
                label = stringResource(
                    R.string.urlscanner_input_label
                ),
                textDirection = TextDirection.Ltr,
                placeholder = stringResource(R.string.urlscanner_example),
                errorText = (uiState as? UrlScannerUiState.Error)?.reason?.let {
                    stringResource(it.messageRes)
                },
                enabled = uiState !is UrlScannerUiState.Loading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go
                ),
                keyboardActions = KeyboardActions(onGo = { onAnalyze() })
            )
            com.securex.core.designsystem.component.SecureXInputActions(
                stringResource(R.string.urlscanner_clipboard),
                stringResource(R.string.redesign_clear),
                onPaste,
                { onInputChanged("") },
                enabled = uiState !is UrlScannerUiState.Loading
            )
            if (clipboardEmpty) {
                SecureXNote(
                    SecureXIcons.Info,
                    stringResource(R.string.urlscanner_clipboard_empty),
                    tone = Tone.NEUTRAL
                )
            }
            com.securex.core.designsystem.component.SecureXScanButton(
                stringResource(R.string.urlscanner_analyze),
                onAnalyze,
                enabled = uiState !is UrlScannerUiState.Loading,
                busy = uiState is UrlScannerUiState.Loading,
                icon = SecureXIcons.Link
            )
            com.securex.core.designsystem.component.SecureXScopeCaption(
                SecureXIcons.Lock,
                stringResource(R.string.urlscanner_privacy_title) + " " +
                    stringResource(R.string.urlscanner_privacy_body)
            )
            if (uiState is UrlScannerUiState.Loading) {
                com.securex.core.designsystem.component.SecureXWorkIndicator(
                    stringResource(UiR.string.health_visual_link_working),
                    SecureXIcons.Link
                )
            }
            if (uiState !is UrlScannerUiState.Loading && uiState !is UrlScannerUiState.Decoded) {
                otherCheck?.invoke()
            }
        }
    }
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
