package com.securex.feature.wifianalyzer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.TrafficPeriod
import com.securex.core.domain.network.TrafficRate
import com.securex.core.domain.network.TrafficReadings
import com.securex.core.domain.network.TrafficUsage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal data class NetworkTrafficUi(
    val rate: TrafficRate? = null,
    val rateUnavailable: Boolean = false,
    val usage: TrafficUsage? = null,
    val loading: Boolean = false,
    val period: TrafficPeriod = TrafficPeriod.HOUR
)

@HiltViewModel
internal class NetworkTrafficViewModel @Inject constructor(private val readings: TrafficReadings) :
    ViewModel() {
    private val mutable = MutableStateFlow(NetworkTrafficUi())
    val state = mutable.asStateFlow()
    private var sampler: Job? = null
    private var query: Job? = null

    fun sampleWhileVisible() {
        if (sampler?.isActive == true) return
        sampler = viewModelScope.launch {
            var previous = diagnosticRead(null) { readings.sample() }
            while (isActive) {
                delay(2_000)
                val sample = diagnosticRead(null) { readings.sample() }
                val rate = previous?.let { sample?.rateSince(it) }
                val current = mutable.value
                mutable.value = current.copy(
                    rate = rate,
                    rateUnavailable = sample == null
                )
                previous = sample
            }
        }
    }

    fun load(apps: List<FirewallApp>, period: TrafficPeriod = mutable.value.period) {
        if (query?.isActive == true && mutable.value.period == period) return
        query?.cancel()
        mutable.value = mutable.value.copy(usage = null, loading = true, period = period)
        query = viewModelScope.launch {
            val usage = diagnosticRead(TrafficUsage.Unavailable) {
                readings.usage(apps.map { it.packageName }.toSet(), period)
            }
            mutable.value = mutable.value.copy(usage = usage, loading = false)
        }
    }

    fun clearUsage() {
        query?.cancel()
        mutable.value = mutable.value.copy(usage = null, loading = false)
    }

    fun stopSampling() {
        sampler?.cancel()
        sampler = null
        mutable.value = mutable.value.copy(rate = null, rateUnavailable = false)
    }

    fun stop() {
        stopSampling()
        clearUsage()
        mutable.value = NetworkTrafficUi()
    }
}
