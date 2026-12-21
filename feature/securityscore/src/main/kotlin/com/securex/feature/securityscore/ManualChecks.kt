package com.securex.feature.securityscore

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.ui.R as HealthR

/** User-requested shortcuts only. These have no saved status and never change coverage. */
enum class ManualCheck { UPDATES, DISPLAY, CLOCK }

@Composable
internal fun ManualChecks(open: (ManualCheck) -> Boolean) {
    SecureXSectionTitle(stringResource(R.string.manual_title))
    ResultCaption(stringResource(R.string.manual_scope))
    Column {
        var failed by rememberSaveable { mutableStateOf<ManualCheck?>(null) }
        for (item in ManualCheck.entries) {
            val (title, hint, icon) = when (item) {
                ManualCheck.UPDATES -> Triple(
                    R.string.manual_updates,
                    R.string.review_updates,
                    Art.drawable.sx_solar_refresh
                )

                ManualCheck.DISPLAY -> Triple(
                    R.string.manual_display,
                    R.string.manual_display_hint,
                    Art.drawable.sx_solar_device
                )

                ManualCheck.CLOCK -> Triple(
                    R.string.manual_clock,
                    R.string.manual_clock_hint,
                    SecureXIcons.History
                )
            }
            SecureXNavRow(
                icon,
                stringResource(title),
                supporting = stringResource(hint),
                plainIcon = true,
                endIcon = SecureXIcons.External,
                onClick = { failed = if (open(item)) null else item }
            )
            if (failed == item) {
                SecureXNote(
                    SecureXIcons.Alert,
                    stringResource(HealthR.string.health_settings_failed)
                )
            }
        }
    }
}
