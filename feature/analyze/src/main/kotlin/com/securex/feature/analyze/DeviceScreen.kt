package com.securex.feature.analyze

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import kotlinx.serialization.Serializable
@Serializable data object DeviceDestination

fun NavGraphBuilder.deviceScreen(
    onPermissions: () -> Unit,
    onAppLock: () -> Unit = {},
    refreshContent: @Composable () -> Unit = {},
    lockContent: (@Composable () -> Unit)? = null,
    permissionIcons: @Composable () -> Unit = {},
    permissionCaption: (@Composable () -> Unit)? = null,
    onAdditional: (() -> Unit)? = null,
    onFindings: (() -> Unit)? = null,
    onGuide: (() -> Unit)? = null
) {
    composable<DeviceDestination> {
        DeviceScreen(
            onPermissions = onPermissions,
            onAppLock = onAppLock,
            refreshContent = refreshContent,
            lockContent = lockContent,
            permissionIcons = permissionIcons,
            permissionCaption = permissionCaption,
            onAdditional = onAdditional,
            onFindings = onFindings,
            onGuide = onGuide
        )
    }
}

/** Tools only: visiting this category never starts an assessment or inventory read. */
@Composable
fun DeviceScreen(
    onPermissions: () -> Unit,
    onAppLock: () -> Unit = {},
    refreshContent: @Composable () -> Unit = {},
    lockContent: (@Composable () -> Unit)? = null,
    permissionIcons: @Composable () -> Unit = {},
    permissionCaption: (@Composable () -> Unit)? = null,
    onAdditional: (() -> Unit)? = null,
    onFindings: (() -> Unit)? = null,
    onGuide: (() -> Unit)? = null
) {
    SecureXPage(stringResource(R.string.device_title), itemSpacing = 10.dp, showWordmark = true) {
        refreshContent()
        onFindings?.let {
            SecureXNavRow(SecureXIcons.List, stringResource(R.string.device_findings), onClick = it)
        }
        if (lockContent != null) {
            lockContent()
        } else {
            SecureXNavRow(
                SecureXIcons.Lock,
                stringResource(R.string.device_app_lock),
                onClick = onAppLock
            )
        }
        SecureXCard(contentPadding = 12.dp) {
            androidx.compose.foundation.layout.Row(
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(
                    com.securex.core.designsystem.theme.SecureXSpacing.sm
                )
            ) {
                androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.device_permissions_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (permissionCaption != null) {
                        permissionCaption()
                    } else {
                        Text(
                            stringResource(R.string.device_permissions_caption),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                permissionIcons()
            }
            SecureXSecondaryButton(
                stringResource(R.string.device_review_permissions),
                onPermissions
            )
        }
        SecureXNavRow(
            SecureXIcons.Shield,
            stringResource(R.string.device_additional_title),
            supporting = stringResource(R.string.device_additional_caption),
            tone = Tone.CAUTION,
            onClick = onAdditional
        )
        onGuide?.let {
            SecureXNavRow(SecureXIcons.Book, stringResource(R.string.device_guide), onClick = it)
        }
    }
}
