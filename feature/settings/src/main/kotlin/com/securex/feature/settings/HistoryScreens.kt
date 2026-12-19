package com.securex.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDirection
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.withLatinDigits
import com.securex.core.model.UrlHistoryEntry
import com.securex.core.model.Verdict
import com.securex.core.ui.R as UiR
import java.text.DateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

@Composable
internal fun HistoryRoute(
    onBack: () -> Unit,
    onDataControls: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(
        state,
        onBack,
        viewModel::requestClear,
        viewModel::confirmClear,
        viewModel::cancelClear,
        viewModel::retry,
        onDataControls
    )
}

@Composable
internal fun HistoryScreen(
    state: HistoryUiState,
    onBack: () -> Unit,
    onClear: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onDataControls: (() -> Unit)? = null
) {
    if (state.confirmClear) {
        DeletionPage(DeletionScope.LINKS, onConfirm, onCancel)
        return
    }
    val zone = ZoneId.systemDefault()
    val grouped = remember(state.entries, zone) {
        state.entries.groupBy {
            Instant.ofEpochMilli(it.checkedAtMillis).atZone(zone).toLocalDate()
        }
    }
    val today = LocalDate.now(zone)
    var expanded by rememberSaveable(state.entries.isEmpty()) { mutableStateOf<Long?>(null) }

    SettingsScaffold(stringResource(R.string.history_title), onBack) {
        HistoryStatus(state, onRetry)
        if (state.loading || state.failed) return@SettingsScaffold
        if (state.entries.isEmpty()) {
            SecureXDevicePanel(
                title = stringResource(
                    if (state.enabled) {
                        R.string.history_empty_title
                    } else {
                        R.string.settings_history_off
                    }
                ),
                description = stringResource(R.string.gallery_history_retention),
                artwork = if (state.enabled) {
                    Art.drawable.sx_art_link
                } else {
                    Art.drawable.sx_art_shield
                },
                tint = if (state.enabled) ToolTint.LINK else ToolTint.INCONCLUSIVE
            )
        } else {
            if (!state.enabled) {
                SettingsNote(
                    Art.drawable.sx_solar_history,
                    stringResource(R.string.settings_history_paused)
                )
            }
        }
        for ((day, entries) in grouped) {
            SettingsSectionTitle(
                when (day) {
                    today -> stringResource(R.string.gallery_history_today)
                    today.minusDays(1) -> stringResource(R.string.gallery_history_yesterday)
                    else -> historyDate(entries.first().checkedAtMillis)
                }
            )
            Column {
                entries.forEachIndexed { index, entry ->
                    if (index > 0) SettingsDivider()
                    HistoryRow(entry, expanded == entry.id) {
                        expanded = if (expanded == entry.id) null else entry.id
                    }
                }
            }
        }
        if (state.entries.isNotEmpty()) {
            SettingsNote(
                Art.drawable.sx_solar_info,
                stringResource(R.string.gallery_history_retention)
            )
            SettingsRow(
                SecureXIcons.Trash,
                stringResource(R.string.history_clear),
                tone = Tone.REVIEW,
                enabled = state.canEdit,
                onClick = onClear,
                trailing = { SettingsEndIcon(SecureXIcons.ChevronForward) }
            )
        }
        SettingsRow(
            Art.drawable.sx_solar_tuning,
            stringResource(R.string.data_title),
            onClick = onDataControls
        )
    }
}

@Composable
private fun HistoryRow(entry: UrlHistoryEntry, expanded: Boolean, onExpand: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0].withLatinDigits()
    val time = DateFormat.getTimeInstance(
        DateFormat.SHORT,
        locale
    ).format(Date(entry.checkedAtMillis))
    val label = when (entry.verdict) {
        Verdict.UNCERTAIN -> R.string.history_uncertain
        Verdict.SUSPICIOUS -> R.string.history_suspicious
        Verdict.PHISHING -> R.string.history_phishing
        Verdict.NO_SIGNIFICANT_RISK -> R.string.history_no_risk
    }
    val tone = when (entry.verdict) {
        Verdict.UNCERTAIN -> Tone.INFO
        Verdict.SUSPICIOUS -> Tone.CAUTION
        Verdict.PHISHING -> Tone.REVIEW
        Verdict.NO_SIGNIFICANT_RISK -> Tone.POSITIVE
    }
    val observation = stringResource(
        R.string.gallery_history_observation,
        "\u2066$time\u2069",
        stringResource(label)
    )
    val details = if (expanded) {
        "\n" + stringResource(R.string.history_versions, entry.engineVersion, entry.policyVersion)
    } else {
        ""
    }
    val expansion = stringResource(
        if (expanded) UiR.string.redesign_expanded else UiR.string.redesign_collapsed
    )
    SettingsRow(
        when (entry.verdict) {
            Verdict.PHISHING -> Art.drawable.sx_solar_warning
            Verdict.SUSPICIOUS -> Art.drawable.sx_solar_eye
            Verdict.UNCERTAIN -> Art.drawable.sx_solar_question
            Verdict.NO_SIGNIFICANT_RISK -> Art.drawable.sx_solar_done
        },
        modifier = Modifier.semantics { stateDescription = expansion },
        title = "\u2066${entry.host}\u2069",
        supporting = observation + details,
        titleStyle = MaterialTheme.typography.titleSmall.copy(textDirection = TextDirection.Ltr),
        tone = tone,
        onClick = onExpand,
        trailing = { SettingsExpansionIcon(expanded) }
    )
}

@Composable
private fun historyDate(millis: Long): String = DateFormat.getDateInstance(
    DateFormat.MEDIUM,
    LocalConfiguration.current.locales[0].withLatinDigits()
)
    .format(Date(millis))
