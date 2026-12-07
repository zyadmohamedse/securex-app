package com.securex.feature.settings

import androidx.compose.runtime.Composable
import com.securex.core.model.Confidence
import com.securex.core.model.EngineKind
import com.securex.core.model.UrlHistoryEntry
import com.securex.core.model.Verdict
import com.securex.core.model.preferences.ThemeMode
import java.time.LocalDate
import java.time.ZoneId

/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderSettingsAudit(name: String) {
    val settings = SettingsUiState(
        loading = name == "settings-loading",
        error = when (name) {
            "settings-error" -> SettingsError.READ_FAILED
            "settings-save-error" -> SettingsError.WRITE_FAILED
            else -> null
        }
    )
    val history = HistoryUiState(
        enabled = name == "data-on",
        loading = name == "history-loading",
        failed = name == "data-error",
        busy = name == "data-busy",
        confirmClear = name == "data-confirm",
        entries = if (name == "history-list") sampleHistory() else emptyList()
    )
    when (name) {
        "language" -> LanguageScreen(null, {}, {})

        "appearance" -> AppearanceScreen(ThemeMode.SYSTEM, {}, {})

        "privacy" -> PrivacyScreen({})

        "about" -> AboutScreen({})

        "capabilities" -> CapabilitiesScreen({})

        "history", "history-list", "history-loading" -> HistoryScreen(history, {}, {}, {}, {}, {})

        "data", "data-on", "data-error", "data-busy", "data-confirm", "health-confirm" -> {
            DataControlsScreen(
                state = history,
                onBack = {},
                onEnabled = {},
                onClear = {},
                onConfirm = {},
                onCancel = {},
                onRetry = {},
                health = HealthDataControls(
                    state = HealthDataState(
                        loading = false,
                        hasData = true,
                        confirm =
                            name == "health-confirm"
                    ),
                    onClear = {},
                    onConfirm = {},
                    onCancel = {},
                    onRetry = {}
                )
            )
        }

        else -> SettingsScreen(settings, SettingsActions())
    }
}

private fun sampleHistory(): List<UrlHistoryEntry> {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    return listOf(
        sampleEntry(3, "account.example", today, 10, 18, zone, Verdict.PHISHING),
        sampleEntry(2, "menu.example", today, 9, 42, zone, Verdict.UNCERTAIN),
        sampleEntry(1, "help.example", today.minusDays(1), 18, 10, zone, Verdict.UNCERTAIN)
    )
}

private fun sampleEntry(
    id: Long,
    host: String,
    day: LocalDate,
    hour: Int,
    minute: Int,
    zone: ZoneId,
    verdict: Verdict
) = UrlHistoryEntry(
    id = id,
    host = host,
    checkedAtMillis = day.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli(),
    verdict = verdict,
    confidence = if (verdict == Verdict.PHISHING) Confidence.HIGH else Confidence.LOW,
    engineKind = EngineKind.UNAVAILABLE,
    engineVersion = "ui-fixture",
    policyVersion = "ui-fixture"
)
