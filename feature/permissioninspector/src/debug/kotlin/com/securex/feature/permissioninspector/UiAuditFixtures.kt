package com.securex.feature.permissioninspector
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.model.AppInspection
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.PermissionCluster
/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderPermissioninspectorAudit(name: String) {
    if (name == "apps-special") {
        SpecialAccessGallery(settingsFailed = false, onBack = {}, onSettings = {})
        return
    }
    val selected = name == "apps-detail" || name == "apps-camera"
    val reader = InspectedApp(
        packageName = "org.example.synthetic",
        displayName = stringResource(R.string.audit_permission_chat),
        grantedClusters = setOf(PermissionCluster.CAMERA, PermissionCluster.MICROPHONE),
        declaredSpecialAccess = emptySet(),
        installSource = InstallSourceStatus.UNKNOWN
    )
    val report = if (name == "apps-list" || selected) {
        AppInspection(
            listOf(
                reader,
                reader.copy(
                    packageName = "org.example.messages",
                    displayName = stringResource(R.string.audit_permission_messages),
                    grantedClusters = setOf(PermissionCluster.CONTACTS)
                ),
                reader.copy(
                    packageName = "org.example.calendar",
                    displayName = stringResource(R.string.audit_permission_calendar),
                    grantedClusters = emptySet()
                ),
                reader.copy(
                    packageName = "org.example.camera",
                    displayName = stringResource(R.string.audit_permission_camera),
                    grantedClusters = emptySet()
                )
            ),
            incomplete = false
        )
    } else {
        null
    }
    PermissionInspectorScreen(
        InspectorUiState(
            report = report,
            selectedPackage = if (selected) "org.example.synthetic" else null,
            focusedCluster = if (name == "apps-camera") PermissionCluster.CAMERA else null,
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
