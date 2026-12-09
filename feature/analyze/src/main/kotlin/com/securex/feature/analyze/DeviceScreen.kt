package com.securex.feature.analyze

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXGalleryTheme
import kotlinx.serialization.Serializable
@Serializable data object DeviceDestination

fun NavGraphBuilder.deviceScreen(
    onPermissions: () -> Unit,
    onAppLock: () -> Unit = {},
    refreshContent: @Composable () -> Unit = {},
    lockContent: (@Composable () -> Unit)? = null,
    permissionIcons: @Composable () -> Unit = {},
    permissionCaption: (@Composable () -> String)? = null,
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
    permissionCaption: (@Composable () -> String)? = null,
    onAdditional: (() -> Unit)? = null,
    onFindings: (() -> Unit)? = null,
    onGuide: (() -> Unit)? = null
) {
    SecureXGalleryTheme {
        SecureXPage(
            stringResource(R.string.device_title),
            horizontalPadding = 18.dp,
            itemSpacing = 11.dp,
            showWordmark = true
        ) {
            refreshContent()
            SecureXSectionTitle(stringResource(R.string.device_tools))
            SecureXListGroup(framed = false) {
                SecureXNavRow(
                    SecureXIcons.Apps,
                    stringResource(R.string.device_permissions_title),
                    supporting = permissionCaption?.invoke()
                        ?: stringResource(R.string.device_permissions_caption),
                    onClick = onPermissions,
                    compact = true,
                    plainIcon = true,
                    trailing = permissionIcons
                )
                SecureXListDivider()
                if (lockContent != null) {
                    lockContent()
                } else {
                    SecureXNavRow(
                        SecureXIcons.Lock,
                        stringResource(R.string.device_app_lock),
                        onClick = onAppLock,
                        compact = true,
                        plainIcon = true
                    )
                }
                SecureXListDivider()
                SecureXNavRow(
                    SecureXIcons.Shield,
                    stringResource(R.string.device_additional_title),
                    supporting = stringResource(R.string.device_additional_caption),
                    onClick = onAdditional,
                    compact = true,
                    plainIcon = true
                )
                onFindings?.let {
                    SecureXListDivider()
                    SecureXNavRow(
                        SecureXIcons.List,
                        stringResource(R.string.device_findings),
                        onClick = it,
                        compact = true,
                        plainIcon = true
                    )
                }
                onGuide?.let {
                    SecureXListDivider()
                    SecureXNavRow(
                        SecureXIcons.Book,
                        stringResource(R.string.device_guide),
                        onClick = it,
                        compact = true,
                        plainIcon = true
                    )
                }
            }
        }
    }
}
