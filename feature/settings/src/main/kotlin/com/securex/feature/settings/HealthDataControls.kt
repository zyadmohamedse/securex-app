package com.securex.feature.settings

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.domain.health.HealthRepository
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.ui.R as HealthR
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class HealthDataState(
    val loading: Boolean = true,
    val busy: Boolean = false,
    val failed: Boolean = false,
    val hasData: Boolean = false,
    val confirm: Boolean = false
)

@HiltViewModel
internal class HealthDataViewModel @Inject constructor(
    private val repository: HealthRepository,
    private val refresh: RunSecurityHealthRefresh
) : ViewModel() {
    private val mutable = MutableStateFlow(HealthDataState())
    val state = mutable.asStateFlow()
    private var observer: Job? = null
    init {
        retry()
    }
    fun retry() {
        observer?.cancel()
        mutable.update { it.copy(loading = true, failed = false, confirm = false) }
        observer = viewModelScope.launch {
            try {
                repository.snapshot.collect { snapshot ->
                    mutable.update { it.copy(loading = false, hasData = snapshot != null) }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutable.update { it.copy(loading = false, failed = true) }
            }
        }
    }
    fun requestClear() {
        val current = mutable.value
        if (!current.loading && !current.busy && !current.failed && current.hasData) {
            mutable.update { it.copy(confirm = true) }
        }
    }
    fun cancelClear() {
        mutable.update { it.copy(confirm = false) }
    }
    fun confirmClear() {
        val current = mutable.value
        if (!current.confirm || current.busy || current.loading || current.failed ||
            !current.hasData
        ) {
            return
        }
        mutable.update { it.copy(confirm = false, busy = true) }
        viewModelScope.launch {
            try {
                refresh.clearSavedResults()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutable.update { it.copy(failed = true) }
            } finally {
                mutable.update { it.copy(busy = false) }
            }
        }
    }
}

@Composable
internal fun HealthDataSection(
    state: HealthDataState,
    onClear: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit
) {
    if (state.loading || state.busy) CircularProgressIndicator()
    SecureXNote(
        SecureXIcons.Lock,
        stringResource(HealthR.string.health_local_data),
        body = stringResource(HealthR.string.health_storage)
    )
    SecureXPrimaryButton(
        stringResource(HealthR.string.health_clear),
        onClear,
        enabled = state.hasData && !state.loading && !state.busy && !state.failed
    )
    if (state.failed) {
        SecureXNote(SecureXIcons.Alert, stringResource(HealthR.string.health_error))
        SecureXPrimaryButton(
            stringResource(HealthR.string.health_retry),
            onRetry,
            enabled = !state.busy
        )
    }
    if (state.confirm) {
        AlertDialog(
            onDismissRequest = onCancel,
            title = { Text(stringResource(HealthR.string.health_clear_title)) },
            text = { Text(stringResource(HealthR.string.health_clear_body)) },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(stringResource(HealthR.string.health_clear))
                }
            },
            dismissButton = {
                TextButton(onClick = onCancel) {
                    Text(stringResource(HealthR.string.health_cancel))
                }
            }
        )
    }
}
