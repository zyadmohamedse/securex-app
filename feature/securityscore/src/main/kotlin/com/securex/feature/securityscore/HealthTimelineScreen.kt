package com.securex.feature.securityscore

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.secureXDate
import com.securex.core.domain.health.HealthRepository
import com.securex.core.model.health.HealthChange
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthTimelineEvent
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.icon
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
    SecureXGalleryPage(
        title = stringResource(R.string.gallery_timeline_title),
        onBack = onBack,
        separateBackRow = true
    ) {
        if (state.events.isNotEmpty()) {
            DeviceReviewLead(
                stringResource(R.string.gallery_timeline_latest),
                stringResource(R.string.gallery_timeline_observed),
                SecureXIcons.Clock
            )
        }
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

            else -> state.events.groupBy {
                secureXDate(it.assessedAtMillis)
            }.values.forEach { events ->
                SecureXSectionTitle(
                    deviceReviewDay(events.first().assessedAtMillis, includeTodayDate = true),
                    Modifier.padding(top = 8.dp)
                )
                SecureXListGroup {
                    events.forEachIndexed { index, event ->
                        if (index > 0) SecureXListDivider()
                        val (badge, caption, tone) = when (event.change) {
                            HealthChange.FINDING_OPENED -> Triple(
                                R.string.gallery_timeline_finding,
                                R.string.gallery_timeline_finding_caption,
                                Tone.CAUTION
                            )

                            HealthChange.FINDING_CLEARED -> Triple(
                                R.string.gallery_timeline_verified,
                                R.string.gallery_timeline_verified_caption,
                                Tone.POSITIVE
                            )

                            HealthChange.CHECK_CHANGED -> Triple(
                                R.string.gallery_timeline_changed,
                                R.string.gallery_timeline_changed_caption,
                                Tone.NEUTRAL
                            )
                        }
                        val usb = event.checkId == HealthCheckId.USB_DEBUGGING
                        val title = if (usb && event.change == HealthChange.FINDING_OPENED) {
                            R.string.gallery_usb_enabled
                        } else {
                            event.checkId.titleRes
                        }
                        SecureXNavRow(
                            if (usb) R.drawable.device_ic_usb else event.checkId.icon,
                            stringResource(title),
                            supporting = stringResource(
                                R.string.gallery_review_day_time,
                                deviceReviewTime(event.assessedAtMillis),
                                stringResource(caption)
                            ),
                            tone = tone,
                            compact = true,
                            trailing = { DeviceReviewStatus(stringResource(badge), tone) }
                        )
                    }
                }
            }
        }
        SecureXScopeCaption(
            SecureXIcons.Database,
            stringResource(R.string.gallery_timeline_storage)
        )
    }
}
