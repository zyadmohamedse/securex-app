package com.securex.feature.wifianalyzer

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.material3.MaterialTheme
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.ui.health.HealthScaffold
import com.securex.core.domain.network.DeviceDiscoveryResult
import com.securex.core.domain.network.DiscoveryScope
import com.securex.core.domain.network.LocalDeviceDiscovery
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class DevicesUi(
    val consent: Boolean = false,
    val running: Boolean = false,
    val result: DeviceDiscoveryResult? = null
)

@HiltViewModel
internal class NetworkDevicesViewModel @Inject constructor(
    private val discovery: LocalDeviceDiscovery
) : ViewModel() {
    private val mutableState = MutableStateFlow(DevicesUi())
    val state = mutableState.asStateFlow()
    private var request: DiscoveryScope? = null
    private var job: Job? = null

    fun ask() {
        if (mutableState.value.running || mutableState.value.consent) return
        request = discovery.currentScope()
        mutableState.value = if (request != null) DevicesUi(consent = true)
        else DevicesUi(result = DeviceDiscoveryResult.Unavailable)
    }

    fun start() {
        val scope = request ?: return
        request = null
        mutableState.value = DevicesUi(running = true)
        job = viewModelScope.launch {
            mutableState.value = DevicesUi(result = discovery.discover(scope))
        }
    }

    fun clear() {
        job?.cancel()
        job = null
        request = null
        mutableState.value = DevicesUi()
    }
}

@Composable
internal fun NetworkDevicesRoute(onBack: () -> Unit) {
    val model: NetworkDevicesViewModel = hiltViewModel()
    val ui by model.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { model.clear() }
    DisposableEffect(model) { onDispose { model.clear() } }

    HealthScaffold(title = stringResource(R.string.discovery_title), onBack = onBack) {
        Text(stringResource(R.string.discovery_scope))
        if (ui.running) {
            SecureXWorkIndicator(stringResource(R.string.discovery_running))
            TextButton(onClick = model::clear) { Text(stringResource(R.string.discovery_cancel)) }
        } else {
            SecureXPrimaryButton(stringResource(R.string.discovery_start), model::ask)
        }
        when (val result = ui.result) {
            DeviceDiscoveryResult.Unavailable -> Text(stringResource(R.string.discovery_unavailable))
            DeviceDiscoveryResult.NetworkChanged -> Text(stringResource(R.string.discovery_changed))
            is DeviceDiscoveryResult.Complete -> {
                if (result.partial) Text(stringResource(R.string.discovery_partial))
                if (result.devices.isEmpty()) Text(stringResource(R.string.discovery_empty))
                for (device in result.devices) {
                    SecureXCard {
                        device.advertisedName?.let { Text(it) }
                        Text(
                            device.address,
                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)
                        )
                    }
                }
            }
            null -> Unit
        }
    }
    if (ui.consent) {
        AlertDialog(
            onDismissRequest = model::clear,
            title = { Text(stringResource(R.string.discovery_title)) },
            text = { Text(stringResource(R.string.discovery_consent)) },
            confirmButton = {
                TextButton(onClick = model::start) { Text(stringResource(R.string.discovery_start)) }
            },
            dismissButton = {
                TextButton(onClick = model::clear) { Text(stringResource(R.string.discovery_cancel)) }
            }
        )
    }
}
