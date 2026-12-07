package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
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

    val link = rememberNetworkLinkDetails().value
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
                TextButton(onClick = onClear) { Text(stringResource(R.string.discovery_cancel)) }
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
                    icon = R.drawable.network_ic_refresh
                )
            }
        }
    }) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(painterResource(SecureXIcons.Wifi), null, tint = c.ink)
            Text(link.name ?: stringResource(R.string.network_link_unavailable), color = c.ink)
        }
        if (ui.result !is DeviceDiscoveryResult.Complete) {
            Text(
                stringResource(R.string.discovery_scope),
                style = MaterialTheme.typography.bodyMedium,
                color = c.muted
            )
        }
        if (ui.running) {
            SecureXWorkIndicator(stringResource(R.string.discovery_running))
        }
        when (val result = ui.result) {
            DeviceDiscoveryResult.Unavailable -> Text(
                stringResource(R.string.discovery_unavailable)
            )

            DeviceDiscoveryResult.NetworkChanged -> Text(stringResource(R.string.discovery_changed))

            is DeviceDiscoveryResult.Complete -> {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(
                            R.string.gallery_device_count,
                            (
                                result.devices.size +
                                    (
                                        if (result.localAddress ==
                                            null
                                        ) {
                                            0
                                        } else {
                                            1
                                        }
                                        )
                                ).toString()
                        ),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall,
                        color = c.ink
                    )
                    Text(
                        stringResource(R.string.discovery_local),
                        Modifier.background(
                            c.mint,
                            com.securex.core.designsystem.theme.SecureXShapes.control
                        ).padding(6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = c.greenText
                    )
                }
                Text(
                    stringResource(R.string.discovery_scope),
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.muted
                )
                if (result.partial) Text(stringResource(R.string.discovery_partial))
                if (result.devices.isEmpty() &&
                    result.localAddress == null
                ) {
                    Text(stringResource(R.string.discovery_empty))
                }
                result.localAddress?.let {
                    DiscoveredDeviceRow(
                        stringResource(R.string.discovery_this_phone),
                        it,
                        SecureXIcons.DevicePhone,
                        local = true
                    )
                }
                for (device in result.devices) {
                    DiscoveredDeviceRow(
                        device.advertisedName ?: stringResource(R.string.gallery_unnamed),
                        device.address,
                        if (device.advertisedName ==
                            null
                        ) {
                            SecureXIcons.Help
                        } else {
                            R.drawable.network_ic_laptop
                        }
                    )
                }
            }

            null -> Unit
        }
    }
    if (ui.consent) {
        AlertDialog(
            onDismissRequest = onClear,
            title = { Text(stringResource(R.string.discovery_title)) },
            text = { Text(stringResource(R.string.discovery_consent)) },
            confirmButton = {
                TextButton(onClick = onStart) { Text(stringResource(R.string.discovery_start)) }
            },
            dismissButton = {
                TextButton(onClick = onClear) { Text(stringResource(R.string.discovery_cancel)) }
            }
        )
    }
}

@Composable
private fun DiscoveredDeviceRow(label: String, address: String, icon: Int, local: Boolean = false) {
    val c = SecureXTheme.colors
    SecureXCard(contentPadding = 13.dp) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(painterResource(icon), null, Modifier.size(30.dp), tint = c.ink)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(label, style = MaterialTheme.typography.titleMedium, color = c.ink)
                Text(
                    address,
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDirection = TextDirection.Ltr
                    ),
                    color = c.muted
                )
            }
            if (local) {
                Text(
                    stringResource(R.string.discovery_your_device),
                    Modifier.background(
                        c.mint,
                        SecureXShapes.control
                    ).padding(horizontal = 8.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = c.greenText
                )
            }
        }
    }
}
