package com.securex.feature.urlscanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.history.UrlHistoryRepository
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.domain.url.InvalidUrlReason
import com.securex.core.domain.url.UrlAnalysisOutcome
import com.securex.core.domain.url.UrlParseOutcome
import com.securex.core.domain.url.UrlParser
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
/**
 * Holds the URL screen's state and survives screen rotation.
 *
 * It contains no security logic: it calls the use case and translates the outcome into
 * [UrlScannerUiState]. It does not know which detector (fake or ML) is behind the use case.
 * The URL is never logged.
 */
@HiltViewModel
class UrlScannerViewModel @Inject constructor(
    private val analyzeUrl: AnalyzeUrlUseCase,
    private val history: UrlHistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UrlScannerUiState>(UrlScannerUiState.Idle)
    val uiState: StateFlow<UrlScannerUiState> = _uiState.asStateFlow()
    private val _input = MutableStateFlow("")
    val input = _input.asStateFlow()
    private val _scanning = MutableStateFlow(false)
    val scanning = _scanning.asStateFlow()

    private var analysisJob: Job? = null
    private var requestGeneration = 0L
    private var initializedMode = false
    fun initializeMode(qr: Boolean) {
        if (initializedMode) return
        initializedMode = true
        if (qr) startQr()
    }

    fun analyze(input: String) {
        val generation = ++requestGeneration
        analysisJob?.cancel() // A new request replaces an unfinished one.
        analysisJob = viewModelScope.launch {
            _uiState.value = UrlScannerUiState.Loading
            val outcome = analyzeUrl(input)
            currentCoroutineContext().ensureActive()
            if (generation != requestGeneration) return@launch
            var historyFailed = false
            if (outcome is UrlAnalysisOutcome.Success) {
                try {
                    history.record(outcome.result)
                } catch (
                    e: CancellationException
                ) {
                    throw e
                } catch (_: Exception) {
                    historyFailed = true
                }
            }
            currentCoroutineContext().ensureActive()
            if (generation != requestGeneration) return@launch
            _uiState.value = if (outcome is UrlAnalysisOutcome.Success) {
                UrlScannerUiState.Success(outcome.result, historyFailed)
            } else {
                outcome.toUiState()
            }
        }
    }

    /** Editing the URL after an error clears the error message. */
    fun onInputChanged(input: String = _input.value) {
        requestGeneration++
        analysisJob?.cancel()
        _input.value = input.take(UrlParser.MAX_LENGTH + 1)
        _uiState.value = UrlScannerUiState.Idle
    }

    fun startQr() {
        requestGeneration++
        analysisJob?.cancel()
        _uiState.value = UrlScannerUiState.Idle
        _scanning.value =
            true
    }
    fun stopQr() {
        _scanning.value = false
    }

    fun acceptExternal(input: String?, fromQr: Boolean = false) {
        stopQr()
        requestGeneration++
        analysisJob?.cancel()
        val parsed = input?.let { UrlParser().parse(it) }
        if (parsed is UrlParseOutcome.Valid) {
            onInputChanged(parsed.url.original)
            if (fromQr) _uiState.value = UrlScannerUiState.Decoded(parsed.url.asciiHost)
        } else {
            _input.value = ""
            _uiState.value =
                UrlScannerUiState.Error(
                    if (fromQr) UrlScannerError.NON_URL_QR else UrlScannerError.INVALID_SHARE
                )
        }
    }

    private fun UrlAnalysisOutcome.toUiState(): UrlScannerUiState = when (this) {
        is UrlAnalysisOutcome.Success -> UrlScannerUiState.Success(result)

        UrlAnalysisOutcome.AnalysisFailed -> UrlScannerUiState.Error(
            UrlScannerError.ANALYSIS_FAILED
        )

        is UrlAnalysisOutcome.InvalidInput -> UrlScannerUiState.Error(
            when (reason) {
                InvalidUrlReason.EMPTY -> UrlScannerError.EMPTY_INPUT
                InvalidUrlReason.NOT_A_URL -> UrlScannerError.NOT_A_URL
                InvalidUrlReason.UNSUPPORTED_SCHEME -> UrlScannerError.UNSUPPORTED_SCHEME
                InvalidUrlReason.TOO_LONG -> UrlScannerError.TOO_LONG
            }
        )
    }
}
