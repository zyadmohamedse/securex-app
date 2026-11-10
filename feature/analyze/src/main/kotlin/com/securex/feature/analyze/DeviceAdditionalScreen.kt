package com.securex.feature.analyze

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXManualAccordion
import com.securex.core.designsystem.component.SecureXManualBadge
import com.securex.core.designsystem.component.SecureXManualSteps
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthScaffold
import kotlinx.serialization.Serializable

@Serializable
data object DeviceAdditionalDestination

fun NavGraphBuilder.deviceAdditionalScreen(onBack: () -> Unit) {
    composable<DeviceAdditionalDestination> {
        val title = stringResource(R.string.device_additional_title)
        HealthScaffold(title = title, onBack = onBack) {
            SecureXCard {
                SecureXManualBadge(
                    stringResource(R.string.device_additional_manual),
                    modifier = Modifier.align(Alignment.End)
                )
                Text(
                    title,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Text(
                    stringResource(R.string.device_additional_caption),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    textAlign = TextAlign.Center
                )
                val expanded = stringResource(UiR.string.redesign_expanded)
                val collapsed = stringResource(UiR.string.redesign_collapsed)
                SecureXManualAccordion(
                    stringResource(R.string.device_update_title),
                    expanded, collapsed, SecureXIcons.Clock, initiallyOpen = true
                ) {
                    Text(stringResource(R.string.device_update_intro))
                    SecureXManualSteps(
                        listOf(
                            stringResource(R.string.device_open_settings),
                            stringResource(R.string.device_update_find),
                            stringResource(R.string.device_update_install)
                        )
                    )
                    SecureXNote(SecureXIcons.Info, stringResource(R.string.device_oem_names))
                }
                SecureXManualAccordion(
                    stringResource(R.string.device_screen_lock_title),
                    expanded, collapsed, SecureXIcons.Lock
                ) {
                    SecureXManualSteps(
                        listOf(
                            stringResource(R.string.device_open_settings),
                            stringResource(R.string.device_screen_lock_find),
                            stringResource(R.string.device_screen_lock_choose)
                        )
                    )
                }
                SecureXManualAccordion(
                    stringResource(R.string.device_developer_title),
                    expanded, collapsed, SecureXIcons.Settings
                ) {
                    SecureXManualSteps(
                        listOf(
                            stringResource(R.string.device_developer_open),
                            stringResource(R.string.device_developer_disable),
                            stringResource(R.string.device_recheck)
                        )
                    )
                }
                SecureXNote(SecureXIcons.Info, stringResource(R.string.device_manual_scope))
            }
        }
    }
}
