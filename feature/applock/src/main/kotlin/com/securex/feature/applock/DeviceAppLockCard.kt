package com.securex.feature.applock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.AppLockRepository
import com.securex.core.ui.InstalledAppIcon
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
    val working = accessGranted && connected && !blocked &&
        configuration.configured && !configuration.readFailed
    SecureXCard(contentPadding = 12.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.device_lock_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    when {
                        configuration.loading -> stringResource(R.string.device_lock_loading)

                        configuration.readFailed -> stringResource(R.string.device_lock_read_failed)

                        !configuration.configured -> stringResource(R.string.device_lock_setup)

                        !accessGranted -> stringResource(R.string.device_lock_access_off)

                        !working -> stringResource(R.string.device_lock_disconnected)

                        else -> pluralStringResource(
                            R.plurals.device_locked_count,
                            configuration.selectedPackages.size,
                            configuration.selectedPackages.size
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SecureXTheme.colors.muted
                )
            }
            if (working && configuration.selectedPackages.isNotEmpty()) {
                FlowRow(
                    maxItemsInEachRow = 4,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    configuration.selectedPackages.take(4).forEach { packageName ->
                        InstalledAppIcon(packageName, Modifier.size(28.dp), showFallback = false)
                    }
                }
            }
        }
        SecureXPrimaryButton(stringResource(R.string.device_lock_choose), onOpen)
    }
}
