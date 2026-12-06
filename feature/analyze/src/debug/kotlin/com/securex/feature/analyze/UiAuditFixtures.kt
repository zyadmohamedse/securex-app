package com.securex.feature.analyze
import androidx.compose.runtime.Composable

/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderAnalyzeAudit(name: String) {
    if (name == "device-guidance") {
        DeviceAdditionalScreen({})
        return
    }
    if (name == "device") {
        DeviceScreen({}, {}, refreshContent = {
            com.securex.core.designsystem.component.SecureXScanButton(
                androidx.compose.ui.res.stringResource(
                    com.securex.core.ui.R.string.health_refresh
                ),
                {
                }
            )
        })
    } else {
        AnalyzeScreen({}, {}, {})
    }
}
