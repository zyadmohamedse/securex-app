package com.securex.feature.smsscanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.sms.AnalyzeSmsUseCase
import com.securex.core.domain.sms.InvalidSmsReason
import com.securex.core.domain.sms.SmsAnalysisOutcome
import com.securex.core.domain.sms.SmsAnalysisStage
import com.securex.core.domain.sms.SmsTextNormalizer
import com.securex.core.domain.url.UrlParseOutcome
import com.securex.core.domain.url.UrlParser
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
    data class Loading(val stage: SmsAnalysisStage = SmsAnalysisStage.TEXT) : SmsScannerUiState
    data class Success(
        val result: SmsAnalysisResult,
        val hosts: List<String?> = emptyList(),
        val selectedLink: Int? = null
    ) : SmsScannerUiState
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
    private val urlParser = UrlParser()

    fun onInputChanged(text: String) {
        requestGeneration++
        job?.cancel()
        _input.value = text.take(SmsTextNormalizer.MAX_LENGTH + 1)
        _uiState.value = SmsScannerUiState.Idle
    }

    fun analyze() {
        if (job?.isActive == true) return
        val generation = ++requestGeneration
        job?.cancel()
        val message = _input.value
        job = viewModelScope.launch {
            _uiState.value = SmsScannerUiState.Loading()
            val outcome = analyzeSms(message) { stage ->
                if (generation ==
                    requestGeneration
                ) {
                    _uiState.value = SmsScannerUiState.Loading(stage)
                }
            }
            currentCoroutineContext().ensureActive()
            if (generation != requestGeneration) return@launch
            _uiState.value = when (outcome) {
                is SmsAnalysisOutcome.Success -> SmsScannerUiState.Success(
                    outcome.result,
                    outcome.result.links.map { link ->
                        link.result?.host?.takeIf(String::isNotEmpty)
                            ?: (urlParser.parse(link.url) as? UrlParseOutcome.Valid)?.url?.asciiHost
                    }
                )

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

    fun selectLink(index: Int?) {
        val current = _uiState.value as? SmsScannerUiState.Success ?: return
        if (index == null || index in current.result.links.indices) {
            _uiState.value = current.copy(selectedLink = index)
        }
    }
}
