package com.securex.feature.urlscanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.domain.url.InvalidUrlReason
import com.securex.core.domain.url.UrlAnalysisOutcome
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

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
) : ViewModel() {

    private val _uiState = MutableStateFlow<UrlScannerUiState>(UrlScannerUiState.Idle)
    val uiState: StateFlow<UrlScannerUiState> = _uiState.asStateFlow()

    private var analysisJob: Job? = null

    fun analyze(input: String) {
        analysisJob?.cancel() // A new request replaces an unfinished one.
        analysisJob = viewModelScope.launch {
            _uiState.value = UrlScannerUiState.Loading
            _uiState.value = analyzeUrl(input).toUiState()
        }
    }

    /** Editing the URL after an error clears the error message. */
    fun onInputChanged() {
        if (_uiState.value is UrlScannerUiState.Error) _uiState.value = UrlScannerUiState.Idle
    }

    private fun UrlAnalysisOutcome.toUiState(): UrlScannerUiState = when (this) {
        is UrlAnalysisOutcome.Success -> UrlScannerUiState.Success(result)
        UrlAnalysisOutcome.AnalysisFailed -> UrlScannerUiState.Error(UrlScannerError.ANALYSIS_FAILED)
        is UrlAnalysisOutcome.InvalidInput -> UrlScannerUiState.Error(
            when (reason) {
                InvalidUrlReason.EMPTY -> UrlScannerError.EMPTY_INPUT
                InvalidUrlReason.NOT_A_URL -> UrlScannerError.NOT_A_URL
                InvalidUrlReason.UNSUPPORTED_SCHEME -> UrlScannerError.UNSUPPORTED_SCHEME
                InvalidUrlReason.TOO_LONG -> UrlScannerError.TOO_LONG
            },
        )
    }
}
