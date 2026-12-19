package com.securex.feature.applock

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.domain.applock.AppLockConfiguration
import com.securex.core.domain.applock.AppLockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
internal class DeviceAppLockViewModel @Inject constructor(repository: AppLockRepository) :
    ViewModel() {
    val configuration = repository.configuration

    init {
        if (configuration.value.loading) viewModelScope.launch { repository.load() }
    }
}

@Composable
fun DeviceAppLockCard(
    connected: Boolean,
    blocked: Boolean,
    accessGranted: Boolean,
    onOpen: () -> Unit
) {
    val viewModel: DeviceAppLockViewModel = hiltViewModel()
    val configuration by viewModel.configuration.collectAsStateWithLifecycle()
    DeviceAppLockCardContent(configuration, connected, blocked, accessGranted, onOpen)
}

@Composable
internal fun DeviceAppLockCardContent(
    configuration: AppLockConfiguration,
    connected: Boolean,
    blocked: Boolean,
    accessGranted: Boolean,
    onOpen: () -> Unit
) {
    val working = accessGranted && connected && !blocked &&
        configuration.configured && !configuration.readFailed
    val status = when {
        configuration.loading -> stringResource(R.string.device_lock_loading)

        configuration.readFailed -> stringResource(R.string.device_lock_read_failed)

        !configuration.configured -> stringResource(R.string.device_lock_setup)

        !accessGranted -> stringResource(R.string.device_lock_access_off)

        blocked -> stringResource(R.string.device_lock_blocked)

        !working -> stringResource(R.string.device_lock_disconnected)

        else -> pluralStringResource(
            R.plurals.device_locked_count,
            configuration.selectedPackages.size,
            configuration.selectedPackages.size
        )
    }
    SecureXDevicePanel(
        stringResource(R.string.device_lock_title),
        status,
        symbol = Art.drawable.sx_solar_fingerprint,
        badge = stringResource(
            if (configuration.configured || configuration.readFailed ||
                configuration.loading
            ) {
                R.string.device_manage_lock
            } else {
                R.string.device_set_lock
            }
        ),
        badgeIcon = Art.drawable.sx_solar_key,
        onClick = onOpen
    )
}
