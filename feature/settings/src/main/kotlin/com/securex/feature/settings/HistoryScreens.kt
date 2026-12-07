package com.securex.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.withLatinDigits
import com.securex.core.model.UrlHistoryEntry
import com.securex.core.model.Verdict
import java.text.DateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

@Composable
internal fun HistoryRoute(onBack: () -> Unit, viewModel: HistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(
        state,
        onBack,
        viewModel::requestClear,
        viewModel::confirmClear,
        viewModel::cancelClear,
        viewModel::retry
    )
}

@Composable
internal fun HistoryScreen(
    state: HistoryUiState,
    onBack: () -> Unit,
    onClear: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit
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
    var expanded by rememberSaveable { mutableStateOf<Long?>(null) }

    SettingsScaffold(stringResource(R.string.history_title), onBack) {
        SettingsFeature(
            stringResource(R.string.gallery_history_local),
            stringResource(R.string.gallery_history_scope),
            SecureXIcons.Clock
        )
        HistoryStatus(state, onRetry)
        if (!state.loading && !state.failed && state.entries.isEmpty()) {
            SettingsNote(SecureXIcons.Info, stringResource(R.string.history_empty_body))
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
        SettingsNote(SecureXIcons.Info, stringResource(R.string.gallery_history_retention))
        if (state.entries.isNotEmpty()) {
            SettingsRow(
                SecureXIcons.Trash,
                stringResource(R.string.history_clear),
                enabled = !state.busy && !state.failed && !state.loading,
                onClick = onClear
            )
        }
    }
}

@Composable
private fun HistoryRow(entry: UrlHistoryEntry, expanded: Boolean, onExpand: () -> Unit) {
    val colors = SecureXTheme.colors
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
    val tint = when (entry.verdict) {
        Verdict.UNCERTAIN -> colors.blueText
        Verdict.SUSPICIOUS -> colors.amberText
        Verdict.PHISHING -> colors.coralText
        Verdict.NO_SIGNIFICANT_RISK -> colors.greenText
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
    SettingsRow(
        SecureXIcons.Link,
        title = "\u2066${entry.host}\u2069",
        supporting = observation + details,
        titleStyle = MaterialTheme.typography.titleSmall.copy(textDirection = TextDirection.Ltr),
        iconColor = tint,
        onClick = onExpand,
        trailing = {}
    )
}

@Composable
private fun historyDate(millis: Long): String = DateFormat.getDateInstance(
    DateFormat.MEDIUM,
    LocalConfiguration.current.locales[0].withLatinDigits()
)
    .format(Date(millis))
