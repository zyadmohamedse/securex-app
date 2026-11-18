package com.securex.feature.permissioninspector
import androidx.compose.runtime.Composable
import com.securex.core.model.AppInspection
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.PermissionCluster
/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderPermissioninspectorAudit(name: String) {
    val report = if (name ==
        "apps-list"
    ) {
        AppInspection(
            listOf(
                InspectedApp(
                    packageName = "org.example.synthetic",
                    displayName = "Synthetic Reader",
                    grantedClusters = setOf(PermissionCluster.CAMERA),
                    declaredSpecialAccess = emptySet(),
                    installSource = InstallSourceStatus.UNKNOWN
                )
            ),
            incomplete = true
        )
    } else {
        null
    }
    PermissionInspectorScreen(
        InspectorUiState(
            report = report,
            busy = name == "apps-loading",
            failed =
                name == "apps-error"
        ),
        false,
        {},
        {},
        {},
        {}
    )
}
