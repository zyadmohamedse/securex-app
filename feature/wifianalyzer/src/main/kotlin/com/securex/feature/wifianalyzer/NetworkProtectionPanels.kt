package com.securex.feature.wifianalyzer

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXManualAccordion
import com.securex.core.designsystem.component.SecureXManualSteps
import com.securex.core.designsystem.component.SecureXPrimaryButton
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
    val title = if (showPrivateDns) {
        R.string.gallery_dns_steps_title
    } else {
        R.string.network_additional_title
    }
    HealthScaffold(title = stringResource(title), onBack = onBack) {
        if (showPrivateDns) PrivateDnsGuide(onOpenPrivateDns)
        if (!showPrivateDns) {
            ManualAccordion(
                R.string.network_dns_setup,
                SecureXIcons.Lock,
                initiallyOpen = false
            ) {
                PrivateDnsGuide(onOpenPrivateDns)
            }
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
    }
}

@Composable
private fun PrivateDnsGuide(onOpenSettings: () -> Boolean) {
    val c = SecureXTheme.colors
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var google by rememberSaveable { mutableStateOf(true) }
    val hostname =
        stringResource(
            if (google) R.string.network_dns_example_host else R.string.gallery_cloudflare_host
        )
    val clipboardLabel = stringResource(R.string.network_dns_setup)
    var settingsFailed by rememberSaveable { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    Text(
        stringResource(R.string.gallery_provider_choice),
        style = MaterialTheme.typography.titleMedium,
        color = c.ink
    )
    Row(
        Modifier.fillMaxWidth().border(1.dp, c.line, SecureXShapes.control)
            .background(c.paper, SecureXShapes.control).padding(4.dp).selectableGroup()
    ) {
        for (isGoogle in listOf(true, false)) {
            val selected = google == isGoogle
            Text(
                stringResource(
                    if (isGoogle) R.string.gallery_google else R.string.gallery_cloudflare
                ),
                Modifier.weight(1f).clip(SecureXShapes.control)
                    .background(if (selected) c.gold else c.paper)
                    .selectable(selected, role = Role.RadioButton, onClick = {
                        google = isGoogle
                        copied = false
                    })
                    .padding(vertical = 13.dp, horizontal = 2.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) c.onGold else c.ink
            )
        }
    }
    SecureXCard(contentPadding = 12.dp, itemSpacing = 0.dp) {
        DnsStep(1, R.string.gallery_copy) {
            Row(
                Modifier.fillMaxWidth().heightIn(
                    min = 52.dp
                ).background(c.canvas, SecureXShapes.control)
                    .border(1.dp, c.line, SecureXShapes.control).padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    hostname,
                    Modifier.weight(1f).padding(horizontal = 5.dp),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        textDirection = TextDirection.Ltr
                    ),
                    textAlign = if (LocalLayoutDirection.current ==
                        LayoutDirection.Rtl
                    ) {
                        TextAlign.Right
                    } else {
                        TextAlign.Left
                    },
                    color = c.ink
                )
                TextButton(onClick = {
                    scope.launch {
                        clipboard.setClipEntry(
                            ClipEntry(ClipData.newPlainText(clipboardLabel, hostname))
                        )
                        copied = true
                    }
                }) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painterResource(R.drawable.network_ic_copy),
                            null,
                            Modifier.size(16.dp),
                            tint = c.ink
                        )
                        Text(
                            stringResource(R.string.network_dns_copy_short),
                            style = MaterialTheme.typography.labelMedium,
                            color = c.ink
                        )
                    }
                }
            }
            if (copied) ManualNote(R.string.network_dns_copied)
        }
        DnsStep(2, R.string.gallery_open) {
            SecureXPrimaryButton(
                text = stringResource(R.string.network_dns_open_settings),
                onClick = { settingsFailed = !onOpenSettings() },
                containerColor = c.ink,
                contentColor = c.paper
            )
            if (settingsFailed) ManualNote(HealthR.string.health_settings_failed)
        }
        DnsStep(3, R.string.gallery_paste, last = true) {
            Text(
                stringResource(R.string.network_dns_step2),
                style = MaterialTheme.typography.bodySmall,
                color = c.muted
            )
        }
    }
    DiagnosticBanner(stringResource(R.string.network_dns_recovery))
}

@Composable
private fun DnsStep(
    number: Int,
    title: Int,
    last: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.width(32.dp).fillMaxHeight()) {
            if (!last) {
                Box(
                    Modifier.align(Alignment.TopCenter).padding(
                        top = if (number ==
                            1
                        ) {
                            15.dp
                        } else {
                            0.dp
                        }
                    )
                        .fillMaxHeight().width(2.dp).background(c.gold)
                )
            }
            Box(
                Modifier.align(Alignment.TopCenter).size(30.dp).background(c.gold, CircleShape),
                Alignment.Center
            ) {
                Text(
                    number.toString(),
                    color = c.onGold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        Column(
            Modifier.weight(1f).padding(top = 4.dp, bottom = if (last) 3.dp else 19.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium, color = c.ink)
            content()
        }
    }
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
