package com.securex.feature.urlscanner

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.domain.url.UrlParser
import com.securex.feature.urlscanner.qr.QrScannerRoute
import kotlinx.coroutines.delay

@Composable
fun UrlScannerRoute(
    onBack: () -> Unit,
    sharedInput: SharedUrlInput? = null,
    onShareConsumed: () -> Unit = {},
    initialQr: Boolean = false,
    onSelectQr: (() -> Unit)? = null,
    viewModel: UrlScannerViewModel = hiltViewModel(),
    otherChecks: (@Composable () -> Unit)? = null,
    onFocusChanged: (Boolean) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val input by viewModel.input.collectAsStateWithLifecycle()
    val inputHost by viewModel.inputHost.collectAsStateWithLifecycle()
    val scanning by viewModel.scanning.collectAsStateWithLifecycle()
    val quota by viewModel.quota.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    var clipboardEmpty by remember { mutableStateOf(false) }
    // A replacement share must not inherit the last draft's scroll position or selection.
    var shareRevision by remember { mutableIntStateOf(0) }
    val root = otherChecks != null
    val focused = state is UrlScannerUiState.Loading || state is UrlScannerUiState.Success
    val notifyFocus by rememberUpdatedState(onFocusChanged)
    LaunchedEffect(root, focused) { if (root) notifyFocus(focused) }
    DisposableEffect(root) { onDispose { if (root) notifyFocus(false) } }
    LaunchedEffect(viewModel) {
        viewModel.refreshQuota()
        viewModel.initializeMode(initialQr)
    }
    LaunchedEffect(quota?.resetEpochSeconds) {
        val reset = quota?.resetEpochSeconds ?: return@LaunchedEffect
        delay((reset * 1000 - System.currentTimeMillis()).coerceAtLeast(1000))
        viewModel.refreshQuota()
    }
    LaunchedEffect(sharedInput) {
        if (sharedInput != null) {
            focus.clearFocus()
            clipboardEmpty = false
            viewModel.acceptExternal(sharedInput.text)
            shareRevision++
            onShareConsumed()
        }
    }
    BackHandler(enabled = focused && !scanning, onBack = viewModel::returnToDraft)
    if (scanning) {
        QrScannerRoute(
            onDecoded = { viewModel.acceptExternal(it, fromQr = true) },
            onBack = if (initialQr) onBack else viewModel::stopQr,
            onManual = viewModel::stopQr
        )
    } else {
        key(shareRevision) {
            UrlScannerScreen(
                uiState = state,
                input = input,
                clipboardEmpty = clipboardEmpty,
                onAnalyze = {
                    focus.clearFocus()
                    viewModel.analyze(input)
                },
                onInputChanged = {
                    clipboardEmpty = false
                    viewModel.onInputChanged(it)
                },
                onPaste = {
                    val text = plainClipboardText(context)
                    clipboardEmpty = text.isNullOrEmpty()
                    if (!text.isNullOrEmpty()) {
                        viewModel.onInputChanged(text.take(UrlParser.MAX_LENGTH + 1).toString())
                    }
                },
                onScanQr = if (root) onSelectQr ?: viewModel::startQr else viewModel::startQr,
                onBack = if (focused) viewModel::returnToDraft else onBack,
                otherChecks = otherChecks,
                onlineConfigured = viewModel.onlineConfigured,
                quota = quota,
                inputHost = inputHost
            )
        }
    }
}

private fun plainClipboardText(context: Context): CharSequence? = try {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    // Clipboard access is explicit. Intents and content URIs are never coerced to text.
    clipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text
} catch (_: SecurityException) {
    null
}
