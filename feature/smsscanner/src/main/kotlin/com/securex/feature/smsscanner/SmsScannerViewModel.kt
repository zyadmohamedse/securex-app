package com.securex.feature.smsscanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.sms.AnalyzeSmsUseCase
import com.securex.core.domain.sms.InvalidSmsReason
import com.securex.core.domain.sms.SmsAnalysisOutcome
import com.securex.core.domain.sms.SmsTextNormalizer
import com.securex.core.model.SmsAnalysisResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SmsScannerUiState {
    data object Idle : SmsScannerUiState
    data object Loading : SmsScannerUiState
    data class Success(val result: SmsAnalysisResult) : SmsScannerUiState
    data class Error(val reason: InvalidSmsReason? = null, val invalidShare: Boolean = false) :
        SmsScannerUiState
}

@HiltViewModel
class SmsScannerViewModel @Inject constructor(private val analyzeSms: AnalyzeSmsUseCase) :
    ViewModel() {
    private val _input = MutableStateFlow("")
    val input = _input.asStateFlow()
    private val _uiState = MutableStateFlow<SmsScannerUiState>(SmsScannerUiState.Idle)
    val uiState = _uiState.asStateFlow()
    private var job: Job? = null
    private var requestGeneration = 0L

    fun onInputChanged(text: String) {
        requestGeneration++
        job?.cancel()
        _input.value = text.take(SmsTextNormalizer.MAX_LENGTH + 1)
        _uiState.value = SmsScannerUiState.Idle
    }

    fun analyze() {
        val generation = ++requestGeneration
        job?.cancel()
        val message = _input.value
        job = viewModelScope.launch {
            _uiState.value = SmsScannerUiState.Loading
            val outcome = analyzeSms(message)
            currentCoroutineContext().ensureActive()
            if (generation != requestGeneration) return@launch
            _uiState.value = when (outcome) {
                is SmsAnalysisOutcome.Success -> SmsScannerUiState.Success(outcome.result)
                is SmsAnalysisOutcome.InvalidInput -> SmsScannerUiState.Error(outcome.reason)
            }
        }
    }

    fun acceptExternal(text: String?) {
        clear()
        if (text == null) {
            _uiState.value = SmsScannerUiState.Error(invalidShare = true)
        } else {
            onInputChanged(text)
        }
    }

    fun clear() = onInputChanged("")
}
