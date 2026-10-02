package com.securex.feature.urlscanner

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.verdict.RiskVerdictView

/**
 * Stateful entry point: gets the ViewModel from Hilt and observes its state.
 * Everything below it is a plain function of that state.
 */
@Composable
internal fun UrlScannerRoute(
    onBack: () -> Unit,
    viewModel: UrlScannerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    UrlScannerScreen(
        uiState = uiState,
        onAnalyze = viewModel::analyze,
        onInputChanged = viewModel::onInputChanged,
        onBack = onBack,
    )
}

/** Stateless screen: draws [uiState] and reports user actions. No business logic here. */
@Composable
internal fun UrlScannerScreen(
    uiState: UrlScannerUiState,
    onAnalyze: (String) -> Unit,
    onInputChanged: () -> Unit,
    onBack: () -> Unit,
) {
    // The text being typed is pure UI state, so it lives here (and survives rotation).
    var input by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onAnalyze(input)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SecureXTheme.colors.canvas)
            .verticalScroll(rememberScrollState()),
    ) {
        SecureXMasthead(
            title = stringResource(R.string.urlscanner_title),
            eyebrow = stringResource(R.string.urlscanner_eyebrow),
            subtitle = stringResource(R.string.urlscanner_subtitle),
            onBack = onBack,
        )
        Column(
            modifier = Modifier.padding(SecureXSpacing.page),
            verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm),
        ) {
            SecureXTextField(
                value = input,
                onValueChange = {
                    input = it
                    onInputChanged()
                },
                label = stringResource(R.string.urlscanner_input_label),
                placeholder = "https://example.com",
                errorText = (uiState as? UrlScannerUiState.Error)?.reason?.let { stringResource(it.messageRes) },
                enabled = uiState !is UrlScannerUiState.Loading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { submit() }),
            )
            SecureXNote(
                icon = SecureXIcons.Info,
                title = stringResource(R.string.urlscanner_privacy_title),
                body = stringResource(R.string.urlscanner_privacy_body),
                tone = Tone.CAUTION,
            )
            SecureXPrimaryButton(
                text = stringResource(R.string.urlscanner_analyze),
                onClick = submit,
                enabled = uiState !is UrlScannerUiState.Loading,
            )

            when (uiState) {
                UrlScannerUiState.Idle, is UrlScannerUiState.Error -> Unit
                UrlScannerUiState.Loading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SecureXSpacing.lg),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = SecureXTheme.colors.brand)
                }
                is UrlScannerUiState.Success -> RiskVerdictView(uiState.result.verdict)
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
    }

@Preview(locale = "ar")
@Composable
private fun UrlScannerIdlePreview() {
    SecureXTheme { UrlScannerScreen(UrlScannerUiState.Idle, onAnalyze = {}, onInputChanged = {}, onBack = {}) }
}

@Preview(locale = "en")
@Composable
private fun UrlScannerErrorPreview() {
    SecureXTheme {
        UrlScannerScreen(UrlScannerUiState.Error(UrlScannerError.NOT_A_URL), onAnalyze = {}, onInputChanged = {}, onBack = {})
    }
}
