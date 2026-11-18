package com.securex

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.securex.core.domain.applock.AppLockConfiguration
import com.securex.core.domain.applock.LockMethod
import com.securex.core.domain.applock.LockSecrets
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.feature.applock.AppLockScreen
import com.securex.feature.applock.AppLockUiState
import com.securex.feature.applock.LockAction
import com.securex.feature.applock.LockMessage
import com.securex.feature.applock.LockStage

/** Synthetic, non-enforcing fixture only. Never reads a credential or the phone's real app list. */
@Composable
internal fun AppLockRepairFixture(name: String) {
    var search by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(setOf("org.example.notes")) }
    var nodes by remember { mutableStateOf(emptyList<Int>()) }
    var message by remember {
        mutableStateOf(if (name.endsWith("-error")) LockMessage.WRONG else LockMessage.NONE)
    }
    val method = if (name == "app-lock-pin-error") LockMethod.PIN else LockMethod.PATTERN
    val stage = when (name) {
        "app-lock-pattern", "app-lock-pattern-error", "app-lock-pin-error" -> LockStage.AUTHENTICATE
        "app-lock-reset" -> LockStage.RESET
        "app-lock-recovery" -> LockStage.RECOVERY_CODE
        else -> LockStage.MANAGE
    }
    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
        AppLockScreen(
            state = AppLockUiState(
                configuration = AppLockConfiguration(
                    loading = false,
                    configured = true,
                    method = method,
                    recoveryReady = true,
                    selectedPackages = selected,
                    biometrics = true
                ),
                stage = stage,
                method = method,
                nodes = nodes,
                message = message,
                search = search,
                recoveryCode = "0123456789ABCDEF0123456789ABCDEF",
                apps = listOf("notes" to "Notes", "gallery" to "Gallery", "browser" to "Browser")
                    .map { (id, label) ->
                        InspectedApp(
                            packageName = "org.example.$id",
                            displayName = label,
                            grantedClusters = emptySet(),
                            declaredSpecialAccess = emptySet(),
                            installSource = InstallSourceStatus.UNKNOWN
                        )
                    }
            ),
            serviceEnabled = true, biometricAvailable = true, targetLabel = null,
            excludedPackages = emptySet(), onAction = {
                if (it == LockAction.SUBMIT) {
                    message = LockMessage.WRONG
                    nodes = emptyList()
                }
            }, onDigit = {}, onNode = {
                nodes = LockSecrets.appendNode(nodes, it)
                message =
                    LockMessage.NONE
            },
            appIcon = {
                androidx.compose.material3.Icon(
                    androidx.compose.ui.res.painterResource(
                        com.securex.core.designsystem.icon.SecureXIcons.Apps
                    ),
                    null,
                    Modifier.size(32.dp),
                    com.securex.core.designsystem.theme.SecureXTheme.colors.blueText
                )
            },
            onSearch = { search = it }, onSelect = { id, enabled ->
                selected = if (enabled) selected + id else selected - id
            }
        )
    }
}
