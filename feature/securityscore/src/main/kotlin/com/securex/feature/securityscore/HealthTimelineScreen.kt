package com.securex.feature.securityscore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXObservation
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDate
import com.securex.core.domain.health.HealthRepository
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.health.HealthChange
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthTimelineEvent
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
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
    ResultPage(stringResource(R.string.gallery_timeline_title), onBack) {
        when {
            state.loading -> SecureXScopeCaption(
                SecureXIcons.Clock,
                stringResource(R.string.timeline_loading)
            )

            state.failed -> {
                ResultNotice(Art.drawable.sx_art_error, stringResource(HealthR.string.health_error))
                SecureXPrimaryButton(stringResource(HealthR.string.health_retry), onRetry)
            }

            state.events.isEmpty() -> ResultNotice(
                Art.drawable.sx_art_neutral,
                stringResource(R.string.result_empty_title),
                stringResource(R.string.result_empty_note)
            )

            else -> {
                SecureXScopeCaption(
                    SecureXIcons.Clock,
                    stringResource(R.string.gallery_timeline_observed)
                )
                val days = state.events.groupBy { secureXDate(it.assessedAtMillis) }
                days.values.forEach { events ->
                    SecureXSectionTitle(
                        deviceReviewDay(events.first().assessedAtMillis, includeTodayDate = true)
                    )
                    events.groupBy {
                        it.assessedAtMillis to it.policyVersion
                    }.forEach { (scan, changes) ->
                        key(scan) { ChangeGroup(scan.first, scan.second, changes) }
                    }
                }
            }
        }
        ResultFold(stringResource(R.string.result_history_info), SecureXIcons.History) {
            ResultCaption(stringResource(R.string.timeline_limits))
        }
    }
}

@Composable
private fun ChangeGroup(time: Long, policy: String, changes: List<HealthTimelineEvent>) {
    val colors = SecureXTheme.colors
    Column(
        Modifier.fillMaxWidth().background(
            colors.paper,
            SecureXShapes.card
        ).padding(horizontal = 16.dp)
    ) {
        Row(
            Modifier.padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                painterResource(SecureXIcons.History),
                null,
                Modifier.size(18.dp),
                tint = colors.blueText
            )
            Text(
                deviceReviewTime(time),
                style = MaterialTheme.typography.labelLarge,
                color = colors.blueText
            )
        }
        changes.forEachIndexed { index, event ->
            val (caption, tone) = event.presentation()
            SecureXObservation(
                icon = event.checkId.resultIcon,
                tone = tone,
                first = index == 0,
                last = index == changes.lastIndex
            ) {
                Text(
                    stringResource(event.checkId.titleRes),
                    style = MaterialTheme.typography.titleSmall
                )
                ResultCaption(stringResource(caption), tone.colors().accent)
            }
        }
        if (policy != RunSecurityHealthRefresh.POLICY_VERSION) {
            Column(Modifier.padding(bottom = 14.dp)) {
                ResultCaption(stringResource(R.string.result_legacy, policy))
            }
        }
    }
}

internal fun HealthTimelineEvent.presentation(): Pair<Int, Tone> = when {
    checkId.domain == SecurityDomain.PRIVACY ||
        checkId.domain == SecurityDomain.APPLICATION_TRUST ->
        R.string.result_legacy_event to Tone.NEUTRAL

    checkId.domain == SecurityDomain.NETWORK && change != HealthChange.FINDING_OPENED ->
        HealthR.string.health_network_change to Tone.INFO

    change == HealthChange.CHECK_CHANGED ->
        R.string.gallery_timeline_changed_caption to
            Tone.NEUTRAL

    change == HealthChange.FINDING_CLEARED && checkId == HealthCheckId.SECURE_LOCK ->
        R.string.gallery_timeline_verified_caption to Tone.POSITIVE

    change == HealthChange.FINDING_CLEARED ->
        R.string.gallery_timeline_changed_caption to
            Tone.NEUTRAL

    checkId == HealthCheckId.USB_DEBUGGING || checkId == HealthCheckId.DEVELOPER_OPTIONS ->
        R.string.result_optional_event to Tone.INFO

    checkId == HealthCheckId.CAPTIVE_PORTAL || checkId == HealthCheckId.VALIDATED_CONNECTIVITY ->
        R.string.result_help_event to Tone.INFO

    else -> R.string.gallery_timeline_finding_caption to Tone.CAUTION
}
