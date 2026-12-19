package com.securex.feature.urlscanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.history.UrlHistoryRepository
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.domain.url.InvalidUrlReason
import com.securex.core.domain.url.UrlAnalysisOutcome
import com.securex.core.domain.url.UrlParseOutcome
import com.securex.core.domain.url.UrlParser
import com.securex.core.model.UrlLookupQuota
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
    private val _inputHost = MutableStateFlow<String?>(null)
    val inputHost = _inputHost.asStateFlow()
    private val _scanning = MutableStateFlow(false)
    val scanning = _scanning.asStateFlow()
    private val inputParser = UrlParser()

    val onlineConfigured = analyzeUrl.onlineConfigured
    private val _quota = MutableStateFlow<UrlLookupQuota?>(null)
    val quota = _quota.asStateFlow()
    private var quotaJob: Job? = null
    private var analysisJob: Job? = null
    private var requestGeneration = 0L
    private var initializedMode = false
    private var draftState: UrlScannerUiState = UrlScannerUiState.Idle
    fun initializeMode(qr: Boolean) {
        if (initializedMode) return
        initializedMode = true
        if (qr) startQr()
    }

    fun refreshQuota() {
        if (!onlineConfigured || quotaJob?.isActive == true || analysisJob?.isActive == true) return
        quotaJob = viewModelScope.launch {
            val current = analyzeUrl.onlineQuota()
            currentCoroutineContext().ensureActive()
            if (current != null) _quota.value = current
        }
    }

    fun analyze(input: String) {
        if (analysisJob?.isActive == true) return
        quotaJob?.cancel()
        val generation = ++requestGeneration
        analysisJob?.cancel() // A new request replaces an unfinished one.
        analysisJob = viewModelScope.launch {
            _uiState.value = UrlScannerUiState.Loading()
            val outcome = analyzeUrl(input, online = true, cachedQuota = _quota.value) { progress ->
                if (generation ==
                    requestGeneration
                ) {
                    _uiState.value = UrlScannerUiState.Loading(progress)
                }
            }
            currentCoroutineContext().ensureActive()
            if (generation != requestGeneration) return@launch
            var historyFailed = false
            if (outcome is UrlAnalysisOutcome.Success) {
                // A lookup can return a limit without counters. Never reuse a previous allowance.
                if (!outcome.result.lookupWithheld) {
                    outcome.result.reputation?.let { _quota.value = it.quota }
                }
                val progress = _uiState.value as UrlScannerUiState.Loading
                _uiState.value = progress.copy(saving = true)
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
        draftState = UrlScannerUiState.Idle
        setDraft(input.take(UrlParser.MAX_LENGTH + 1))
        _uiState.value = UrlScannerUiState.Idle
    }

    fun returnToDraft() {
        requestGeneration++
        analysisJob?.cancel()
        _uiState.value = draftState
    }

    fun startQr() {
        onInputChanged("")
        _scanning.value = true
    }
    fun stopQr() {
        _scanning.value = false
    }

    fun acceptExternal(input: String?, fromQr: Boolean = false) {
        stopQr()
        requestGeneration++
        analysisJob?.cancel()
        draftState = UrlScannerUiState.Idle
        val parsed = input?.let(inputParser::parse)
        if (parsed is UrlParseOutcome.Valid) {
            _input.value = parsed.url.original
            _inputHost.value = parsed.url.asciiHost
            draftState = if (fromQr) {
                UrlScannerUiState.Decoded(parsed.url.asciiHost, parsed.url.analytical)
            } else {
                UrlScannerUiState.Shared
            }
            _uiState.value = draftState
        } else {
            setDraft("")
            _uiState.value =
                UrlScannerUiState.Error(
                    if (fromQr) UrlScannerError.NON_URL_QR else UrlScannerError.INVALID_SHARE
                )
        }
    }

    private fun setDraft(text: String) {
        _input.value = text
        _inputHost.value = (inputParser.parse(text) as? UrlParseOutcome.Valid)?.url?.asciiHost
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
