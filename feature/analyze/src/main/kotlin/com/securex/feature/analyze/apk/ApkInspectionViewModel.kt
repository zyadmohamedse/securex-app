package com.securex.feature.analyze.apk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.apk.ApkInspectionStage
import com.securex.core.domain.apk.ApkInspector
import com.securex.core.model.apk.ApkInspection
import com.securex.core.model.apk.ApkReference
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class ApkUiState(
    val reference: ApkReference? = null,
    val picking: Boolean = false,
    val working: Boolean = false,
    val stage: ApkInspectionStage = ApkInspectionStage.READING,
    val displayName: String? = null,
    val result: ApkInspection? = null,
    val pickerUnavailable: Boolean = false,
    val officialSourceUnavailable: Boolean = false
)

@HiltViewModel
class ApkInspectionViewModel @Inject constructor(private val inspector: ApkInspector) :
    ViewModel() {
    private val mutableState = MutableStateFlow(ApkUiState())
    internal val state = mutableState.asStateFlow()
    private var job: Job? = null

    fun selectReference(reference: ApkReference?) {
        val current = mutableState.value
        if (current.working || current.picking || current.reference == reference) return
        mutableState.value = ApkUiState(reference = reference)
    }

    fun beginPicking(): Boolean {
        val current = mutableState.value
        if (current.working || current.picking) return false
        mutableState.value = current.copy(picking = true, pickerUnavailable = false)
        return true
    }

    fun pickerUnavailable() {
        mutableState.value = mutableState.value.copy(picking = false, pickerUnavailable = true)
    }

    fun selectFile(documentUri: String?) {
        val current = mutableState.value
        if (!current.picking) return
        if (documentUri == null) {
            mutableState.value = current.copy(picking = false)
            return
        }
        mutableState.value = ApkUiState(reference = current.reference, working = true)
        job = viewModelScope.launch {
            val request = currentCoroutineContext()
            val result = inspector.inspect(documentUri, current.reference) { stage, name ->
                withContext(Dispatchers.Main.immediate) {
                    // A provider can finish a callback after cancellation. Check the
                    // original request even when the callback uses a different context.
                    request.ensureActive()
                    mutableState.value = mutableState.value.copy(stage = stage, displayName = name)
                }
            }
            currentCoroutineContext().ensureActive()
            mutableState.value = mutableState.value.copy(working = false, result = result)
        }
    }

    fun cancel() {
        job?.cancel()
        mutableState.value = ApkUiState(reference = mutableState.value.reference)
    }

    fun setOfficialSourceUnavailable(unavailable: Boolean) {
        mutableState.value = mutableState.value.copy(officialSourceUnavailable = unavailable)
    }
}
