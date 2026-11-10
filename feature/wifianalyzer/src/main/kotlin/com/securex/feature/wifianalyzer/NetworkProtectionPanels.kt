package com.securex.feature.wifianalyzer

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXManualAccordion
import com.securex.core.designsystem.component.SecureXManualBadge
import com.securex.core.designsystem.component.SecureXManualSteps
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthScaffold
import kotlinx.coroutines.launch

@Composable
internal fun NetworkAdditionalScreen(
    showPrivateDns: Boolean = false,
    onOpenPrivateDns: () -> Boolean = { false },
    onBack: () -> Unit
) {
    val c = SecureXTheme.colors
    HealthScaffold(title = stringResource(R.string.network_additional_title), onBack = onBack) {
        SecureXCard {
            SecureXManualBadge(stringResource(R.string.network_ref_diy), Modifier.align(Alignment.End))
            Text(
                stringResource(R.string.network_additional_title),
                Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall,
                color = c.ink
            )
            Text(
                stringResource(R.string.network_ref_optional_steps),
                Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = c.ink
            )
            ManualAccordion(
                R.string.network_dns_setup,
                SecureXIcons.Lock,
                initiallyOpen = showPrivateDns
            ) {
                PrivateDnsGuide(onOpenPrivateDns)
            }
            ManualAccordion(
                R.string.network_router_encryption,
                SecureXIcons.Wifi,
                initiallyOpen = !showPrivateDns
            ) {
                Text(
                    stringResource(R.string.network_ref_manual_encryption_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.ink
                )
                NumberedManualSteps(
                    listOf(
                        R.string.network_ref_manual_step1,
                        R.string.network_ref_manual_step2,
                        R.string.network_ref_manual_step3
                    )
                )
                ManualNote(R.string.network_ref_manual_fallback)
            }
            ManualAccordion(R.string.network_router_updates, SecureXIcons.DevicePhone) {
                NumberedManualSteps(
                    listOf(
                        R.string.network_ref_update_step1,
                        R.string.network_ref_update_step2,
                        R.string.network_ref_update_step3
                    )
                )
            }
            ManualAccordion(R.string.network_router_admin, SecureXIcons.Lock) {
                NumberedManualSteps(
                    listOf(
                        R.string.network_ref_admin_step1,
                        R.string.network_ref_admin_step2,
                        R.string.network_ref_admin_step3
                    )
                )
            }
            ManualAccordion(R.string.network_ref_router_services, SecureXIcons.Lock) {
                NumberedManualSteps(
                    listOf(
                        R.string.network_router_services_step_1,
                        R.string.network_router_services_step_2,
                        R.string.network_router_services_step_3
                    )
                )
            }
            ManualNote(R.string.network_ref_manual_exclusion)
        }
    }
}

@Composable
private fun PrivateDnsGuide(onOpenSettings: () -> Boolean) {
    val c = SecureXTheme.colors
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val hostname = stringResource(R.string.network_dns_example_host)
    val clipboardLabel = stringResource(R.string.network_dns_setup)
    var settingsFailed by rememberSaveable { mutableStateOf(false) }
    Text(
        stringResource(R.string.network_dns_scope),
        style = MaterialTheme.typography.bodyMedium,
        color = c.ink
    )
    NumberedManualSteps(
        listOf(R.string.network_dns_step1, R.string.network_dns_step2, R.string.network_dns_step3)
    )
    Column(
        Modifier.fillMaxWidth().background(c.amberSoft, SecureXShapes.control).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            stringResource(R.string.network_dns_example_label),
            style = MaterialTheme.typography.labelMedium,
            color = c.amberText
        )
        Text(
            hostname,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                textDirection = TextDirection.Ltr
            ),
            color = c.amberText
        )
    }
    SecureXSecondaryButton(
        text = stringResource(R.string.network_dns_copy),
        onClick = {
            scope.launch {
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(clipboardLabel, hostname)))
            }
        }
    )
    ManualNote(R.string.network_dns_recovery)
    SecureXSecondaryButton(
        text = stringResource(R.string.network_dns_open_settings),
        onClick = { settingsFailed = !onOpenSettings() }
    )
    if (settingsFailed) ManualNote(HealthR.string.health_settings_failed)
}

@Composable
private fun ManualAccordion(
    title: Int,
    icon: Int,
    initiallyOpen: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    SecureXManualAccordion(
        title = stringResource(title),
        expandedLabel = stringResource(HealthR.string.redesign_expanded),
        collapsedLabel = stringResource(HealthR.string.redesign_collapsed),
        icon = icon,
        initiallyOpen = initiallyOpen,
        content = content
    )
}

@Composable
private fun NumberedManualSteps(steps: List<Int>) {
    SecureXManualSteps(steps.map { stringResource(it) })
}

@Composable
private fun ManualNote(text: Int) {
    val c = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().background(c.canvas, SecureXShapes.control).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(painterResource(SecureXIcons.Info), null, Modifier.size(20.dp), tint = c.muted)
        Text(
            stringResource(text),
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = c.ink
        )
    }
}
