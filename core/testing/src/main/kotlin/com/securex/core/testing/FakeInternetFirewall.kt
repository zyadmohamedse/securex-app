package com.securex.core.testing

import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.domain.network.InternetFirewall
import kotlinx.coroutines.flow.MutableStateFlow

class FakeInternetFirewall : InternetFirewall {
    override val state = MutableStateFlow(FirewallState())
    var apps = emptyList<FirewallApp>()
    var failure: Exception? = null
    var starts = 0
    var stops = 0
    override suspend fun saveRules(selectedPackages: Set<String>, mode: FirewallMode) {
        failure?.let { throw it }
        state.value = state.value.copy(selectedPackages = selectedPackages, mode = mode)
    }
    override suspend fun visibleApps(): List<FirewallApp> {
        failure?.let { throw it }
        return apps
    }
    override fun start(
        selectedPackages: Set<String>,
        mode: com.securex.core.domain.network.FirewallMode
    ) {
        starts++
        state.value =
            FirewallState(
                status = FirewallStatus.STARTING,
                selectedPackages = selectedPackages,
                mode = mode
            )
    }
    override fun stop() {
        stops++
        state.value = state.value.copy(status = FirewallStatus.OFF)
    }
}
