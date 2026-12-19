package com.securex.feature.analyze

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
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
    onSpecial: (() -> Unit)? = null,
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
            onSpecial = onSpecial,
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
    onSpecial: (() -> Unit)? = null,
    onGuide: (() -> Unit)? = null
) {
    SecureXPage(
        stringResource(R.string.device_title),
        horizontalPadding = 18.dp,
        itemSpacing = 9.dp,
        showWordmark = true
    ) {
        refreshContent()
        SecureXSectionTitle(stringResource(R.string.device_fidelity_access))
        SecureXListGroup {
            SecureXNavRow(
                Art.drawable.sx_solar_apps,
                stringResource(R.string.device_permissions_title),
                supporting = permissionCaption?.invoke()
                    ?: stringResource(R.string.device_permissions_caption),
                onClick = onPermissions,
                tone = Tone.INFO,
                compact = true,
                trailing = permissionIcons
            )
            onSpecial?.let {
                SecureXListDivider()
                SecureXNavRow(
                    Art.drawable.sx_solar_profile,
                    stringResource(R.string.device_special),
                    supporting = stringResource(R.string.device_special_caption),
                    tone = Tone.BRAND,
                    onClick = it,
                    compact = true
                )
            }
        }
        if (lockContent != null) {
            lockContent()
        } else {
            SecureXDevicePanel(
                stringResource(R.string.device_app_lock),
                stringResource(R.string.device_app_lock_body),
                symbol = Art.drawable.sx_solar_fingerprint,
                onClick = onAppLock
            )
        }
        SecureXSectionTitle(stringResource(R.string.device_management))
        SecureXListGroup {
            onFindings?.let {
                SecureXNavRow(
                    Art.drawable.sx_solar_checklist,
                    stringResource(R.string.device_findings),
                    tone = Tone.CAUTION,
                    onClick = it,
                    compact = true
                )
                SecureXListDivider()
            }
            SecureXNavRow(
                Art.drawable.sx_solar_tuning,
                stringResource(R.string.device_additional_title),
                supporting = stringResource(R.string.device_manual_tasks),
                onClick = onAdditional,
                tone = Tone.POSITIVE,
                compact = true
            )
            onGuide?.let {
                SecureXListDivider()
                SecureXNavRow(
                    Art.drawable.sx_solar_guide,
                    stringResource(R.string.device_guide),
                    tone = Tone.INFO,
                    onClick = it,
                    compact = true
                )
            }
        }
    }
}
