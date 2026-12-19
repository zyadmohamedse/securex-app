package com.securex.feature.wifianalyzer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.network.EgressDetails
import com.securex.core.domain.network.EndpointSpeed
import com.securex.core.domain.network.NetworkDiagnostics
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class DiagnosticsUi(
    val busy: Boolean = false,
    val failed: Boolean = false,
    val speed: EndpointSpeed? = null,
    val egress: EgressDetails? = null
)

@HiltViewModel
internal class DiagnosticsViewModel @Inject constructor(
    private val diagnostics: NetworkDiagnostics
) : ViewModel() {
    val host = diagnostics.host
    private val mutable = MutableStateFlow(DiagnosticsUi())
    val state = mutable.asStateFlow()
    private var job: Job? = null

    fun run(speed: Boolean) {
        if (host == null || job?.isActive == true) return
        mutable.value = DiagnosticsUi(busy = true)
        job = viewModelScope.launch {
            val rate = if (speed) diagnosticRead(null) { diagnostics.speed() } else null
            val egress = if (speed) null else diagnosticRead(null) { diagnostics.publicIp() }
            mutable.value =
                DiagnosticsUi(
                    failed = rate == null && egress == null,
                    speed = rate,
                    egress = egress
                )
        }
    }

    fun clear() {
        job?.cancel()
        job = null
        mutable.value = DiagnosticsUi()
    }
}
