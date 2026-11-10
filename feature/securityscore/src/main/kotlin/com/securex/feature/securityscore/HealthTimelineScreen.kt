package com.securex.feature.securityscore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.domain.health.HealthRepository
import com.securex.core.model.health.HealthChange
import com.securex.core.model.health.HealthTimelineEvent
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthScaffold
import com.securex.core.ui.health.titleRes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable data object HealthTimelineDestination

data class HealthTimelineUiState(
    val loading: Boolean = true,
    val failed: Boolean = false,
    val events: List<HealthTimelineEvent> = emptyList()
)

@HiltViewModel
class HealthTimelineViewModel @Inject constructor(private val repository: HealthRepository) :
    ViewModel() {
    private val mutable = MutableStateFlow(HealthTimelineUiState())
    val state = mutable.asStateFlow()
    private var observer: Job? = null
    init {
        retry()
    }
    fun retry() {
        observer?.cancel()
        mutable.value = HealthTimelineUiState()
        observer = viewModelScope.launch {
            try {
                repository.timeline.collect {
                    mutable.value =
                        HealthTimelineUiState(loading = false, events = it)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutable.value = HealthTimelineUiState(loading = false, failed = true)
            }
        }
    }
}

fun NavGraphBuilder.healthTimelineScreen(onBack: () -> Unit) {
    composable<HealthTimelineDestination> {
        val viewModel: HealthTimelineViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        HealthTimelineScreen(state, onBack, viewModel::retry)
    }
}

@Composable
fun InlineHealthTimeline() {
    val viewModel: HealthTimelineViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    androidx.compose.runtime.CompositionLocalProvider(
        com.securex.core.designsystem.component.LocalSecureXInlineContent provides true
    ) { HealthTimelineScreen(state, {}, viewModel::retry) }
}

@Composable
internal fun HealthTimelineScreen(
    state: HealthTimelineUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    HealthScaffold(title = stringResource(R.string.timeline_title), onBack = onBack) {
        SecureXNote(SecureXIcons.Info, stringResource(R.string.timeline_limits))
        when {
            state.loading -> SecureXNote(
                SecureXIcons.Info,
                stringResource(R.string.timeline_loading)
            )

            state.failed -> {
                SecureXNote(SecureXIcons.Alert, stringResource(HealthR.string.health_error))
                SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
            }

            state.events.isEmpty() -> SecureXNote(
                SecureXIcons.Info,
                stringResource(R.string.timeline_empty)
            )

            else -> state.events.forEach { event ->
                val change = when (event.change) {
                    HealthChange.FINDING_OPENED -> R.string.timeline_opened
                    HealthChange.FINDING_CLEARED -> R.string.timeline_cleared
                    HealthChange.CHECK_CHANGED -> R.string.timeline_changed
                }
                SecureXNavRow(
                    SecureXIcons.Book,
                    stringResource(event.checkId.titleRes),
                    supporting =
                        stringResource(change) + "\n" +
                            stringResource(
                                HealthR.string.health_checked_at,
                                "\u2066${secureXDateTime(event.assessedAtMillis)}\u2069"
                            ) +
                            "\n" + stringResource(R.string.timeline_policy, event.policyVersion)
                )
            }
        }
    }
}
