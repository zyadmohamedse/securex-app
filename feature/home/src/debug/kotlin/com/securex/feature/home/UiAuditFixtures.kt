package com.securex.feature.home
import androidx.compose.runtime.Composable
import com.securex.core.ui.health.HealthUiState
/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderHomeAudit(
    name: String,
    state: HealthUiState = HealthUiState(
        loading = name == "home-loading",
        readFailed = name == "home-error"
    )
) {
    HomeScreen(
        {},
        {},
        {},
        {},
        {},
        state = state
    )
}
