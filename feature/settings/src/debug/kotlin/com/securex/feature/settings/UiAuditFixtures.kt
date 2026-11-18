package com.securex.feature.settings
import androidx.compose.runtime.Composable
import com.securex.core.model.Confidence
import com.securex.core.model.EngineKind
import com.securex.core.model.UrlHistoryEntry
import com.securex.core.model.Verdict
import com.securex.core.model.preferences.ThemeMode
/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderSettingsAudit(name: String, reviewContent: @Composable () -> Unit = {}) {
    val settings = SettingsUiState(
        loading = name == "settings-loading",
        error = if (name ==
            "settings-error"
        ) {
            SettingsError.READ_FAILED
        } else {
            null
        }
    )
    val history =
        HistoryUiState(
            enabled = name == "data-on",
            loading = name == "history-loading",
            failed = name == "data-error",
            busy =
                name == "data-busy",
            confirmClear = name == "data-confirm",
            entries = if (name ==
                "history-list"
            ) {
                listOf(
                    UrlHistoryEntry(
                        id = 1,
                        host = "example.com",
                        checkedAtMillis = 1791763200000,
                        verdict = Verdict.UNCERTAIN,
                        confidence = Confidence.LOW,
                        engineKind = EngineKind.UNAVAILABLE,
                        engineVersion = "ui-fixture",
                        policyVersion = "ui-fixture"
                    )
                )
            } else {
                emptyList()
            }
        )
    when (name) {
        "language" -> LanguageScreen(null, {}, {})

        "appearance" -> AppearanceScreen(ThemeMode.SYSTEM, {}, {})

        "privacy" -> PrivacyScreen({})

        "about" -> AboutScreen({})

        "capabilities" -> CapabilitiesScreen({})

        "history", "history-list", "history-loading" -> HistoryScreen(history, {}, {}, {}, {}, {})

        "data", "data-on", "data-error", "data-busy", "data-confirm" -> {
            DataControlsScreen(history, {
            }, {
            }, {
            }, {
            }, {
            }, {
            }, healthControls = {
                HealthDataSection(
                    HealthDataState(
                        loading = false,
                        hasData = true
                    ),
                    {
                    },
                    {},
                    {},
                    {}
                )
            })
        }

        else -> SettingsScreen(
            settings,
            SettingsActions({
            }, {}, {}, {}, {}, {}, {}),
            reviewContent = reviewContent
        )
    }
}
