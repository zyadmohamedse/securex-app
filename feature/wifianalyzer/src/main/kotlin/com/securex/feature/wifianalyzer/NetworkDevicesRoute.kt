package com.securex.feature.wifianalyzer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSymbol
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.illustrationColors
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
        mutableState.value = if (request != null) {
            DevicesUi(consent = true)
        } else {
            DevicesUi(result = DeviceDiscoveryResult.Unavailable)
        }
    }

    fun start() {
        val scope = request ?: return
        request = null
        mutableState.value = DevicesUi(running = true)
        job = viewModelScope.launch {
            val result = diagnosticRead(DeviceDiscoveryResult.Unavailable) {
                discovery.discover(scope)
            }
            mutableState.value = DevicesUi(result = result)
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

    val link = rememberNetworkLinkDetails(onConnectionChanged = model::clear).value
    NetworkDevicesScreen(ui, link, onBack, model::ask, model::start, model::clear)
}

@Composable
internal fun NetworkDevicesScreen(
    ui: DevicesUi,
    link: NetworkLinkDetails,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onStart: () -> Unit,
    onClear: () -> Unit
) {
    val c = SecureXTheme.colors
    SecureXPage(title = stringResource(R.string.discovery_title), onBack = onBack, footer = {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            if (ui.running) {
                NetworkCancelButton(stringResource(R.string.discovery_cancel), onClear)
            } else {
                SecureXPrimaryButton(
                    stringResource(
                        if (ui.result is DeviceDiscoveryResult.Complete) {
                            R.string.discovery_again
                        } else {
                            R.string.discovery_start
                        }
                    ),
                    onSearch,
                    containerColor = c.gold,
                    contentColor = c.onGold,
                    icon = Art.drawable.sx_solar_refresh
                )
            }
        }
    }) {
        when (val result = ui.result) {
            DeviceDiscoveryResult.Unavailable -> SecureXDevicePanel(
                title = stringResource(R.string.tools_devices_error),
                description = stringResource(R.string.discovery_unavailable),
                symbol = Art.drawable.sx_solar_info
            )

            DeviceDiscoveryResult.NetworkChanged -> SecureXDevicePanel(
                title = stringResource(R.string.tools_devices_changed),
                description = stringResource(R.string.tools_devices_retry),
                symbol = Art.drawable.sx_solar_refresh
            )

            is DeviceDiscoveryResult.Complete -> VisibleDevices(result)

            null -> if (ui.running) {
                DiscoveryProgress()
            } else {
                SecureXDevicePanel(
                    title = stringResource(R.string.tools_devices_intro),
                    badge = link.name,
                    badgeIcon = Art.drawable.sx_solar_network,
                    artwork = Art.drawable.sx_art_router
                ) {
                    Text(
                        stringResource(R.string.tools_devices_scope),
                        style = MaterialTheme.typography.bodyMedium,
                        color = illustrationColors.supporting
                    )
                }
            }
        }
    }
    if (ui.consent) {
        NetworkPermissionPrompt(
            title = stringResource(R.string.discovery_title),
            body = stringResource(R.string.discovery_consent),
            icon = Art.drawable.sx_solar_network,
            confirm = stringResource(R.string.discovery_start),
            cancel = stringResource(R.string.discovery_cancel),
            onConfirm = onStart,
            onCancel = onClear
        )
    }
}

@Composable
private fun VisibleDevices(result: DeviceDiscoveryResult.Complete) {
    val others = result.devices.filterNot { it.address == result.localAddress }
    SecureXDevicePanel(
        title = if (others.isEmpty()) {
            stringResource(R.string.discovery_empty)
        } else {
            stringResource(R.string.gallery_device_count, secureXNumber(others.size))
        },
        description = stringResource(R.string.tools_devices_scope),
        artwork = Art.drawable.sx_art_router
    )
    if (result.partial) {
        SecureXNote(
            Art.drawable.sx_solar_info,
            stringResource(R.string.tools_devices_partial),
            tone = Tone.CAUTION
        )
    }
    if (others.isNotEmpty()) {
        SecureXListGroup {
            others.forEachIndexed { index, device ->
                if (index > 0) SecureXListDivider()
                DiscoveredDeviceRow(
                    device.advertisedName ?: stringResource(R.string.gallery_unnamed),
                    device.address,
                    Art.drawable.sx_solar_network
                )
            }
        }
    }
    SecureXNote(
        Art.drawable.sx_solar_network,
        stringResource(R.string.discovery_router_list),
        tone = Tone.INFO
    )
    result.localAddress?.let {
        SecureXListGroup {
            DiscoveredDeviceRow(
                stringResource(R.string.discovery_this_phone),
                it,
                Art.drawable.sx_solar_device
            )
        }
    }
}

@Composable
private fun DiscoveredDeviceRow(label: String, address: String, icon: Int) {
    val c = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(14.dp).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SecureXSymbol(icon)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = c.ink)
            Text(
                address,
                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                color = c.muted
            )
        }
    }
}
