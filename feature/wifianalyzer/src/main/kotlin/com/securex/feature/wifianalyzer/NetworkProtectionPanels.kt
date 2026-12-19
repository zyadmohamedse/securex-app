package com.securex.feature.wifianalyzer

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXManualAccordion
import com.securex.core.designsystem.component.SecureXManualSteps
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSegment
import com.securex.core.designsystem.component.SecureXSegments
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
        SecureXDevicePanel(
            title = stringResource(R.string.tools_optional),
            description = stringResource(
                if (showPrivateDns) R.string.tools_dns_setup_scope else R.string.tools_guide_scope
            ),
            symbol = if (showPrivateDns) Art.drawable.sx_solar_lock else Art.drawable.sx_solar_guide
        )
        if (showPrivateDns) PrivateDnsGuide(onOpenPrivateDns)
        if (!showPrivateDns) {
            ManualAccordion(
                R.string.network_dns_setup,
                Art.drawable.sx_solar_lock,
                initiallyOpen = false
            ) {
                PrivateDnsGuide(onOpenPrivateDns)
            }
        }
        ManualAccordion(
            R.string.network_router_encryption,
            Art.drawable.sx_solar_network,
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
        ManualAccordion(R.string.network_router_updates, Art.drawable.sx_solar_refresh) {
            NumberedManualSteps(
                listOf(
                    R.string.network_ref_update_step1,
                    R.string.network_ref_update_step2,
                    R.string.network_ref_update_step3
                )
            )
        }
        ManualAccordion(R.string.network_router_admin, Art.drawable.sx_solar_lock) {
            NumberedManualSteps(
                listOf(
                    R.string.network_ref_admin_step1,
                    R.string.network_ref_admin_step2,
                    R.string.network_ref_admin_step3
                )
            )
        }
        ManualAccordion(R.string.network_ref_router_services, Art.drawable.sx_solar_lock) {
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
    var copied by remember(hostname) { mutableStateOf(false) }
    Text(
        stringResource(R.string.gallery_provider_choice),
        style = MaterialTheme.typography.titleMedium,
        color = c.ink
    )
    SecureXSegments(
        options = listOf(
            SecureXSegment(stringResource(R.string.gallery_google)),
            SecureXSegment(stringResource(R.string.gallery_cloudflare))
        ),
        selected = if (google) 0 else 1,
        onSelect = { google = it == 0 }
    )
    SecureXCard(contentPadding = 14.dp, itemSpacing = 12.dp) {
        DnsStep(1, R.string.gallery_copy)
        Text(
            hostname,
            Modifier.fillMaxWidth().background(c.canvas, SecureXShapes.control).padding(12.dp),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                textDirection = TextDirection.Ltr
            ),
            textAlign = TextAlign.Center,
            color = c.ink
        )
        SecureXSecondaryButton(
            text = stringResource(R.string.network_dns_copy_short),
            onClick = {
                scope.launch {
                    val clip = ClipData.newPlainText(clipboardLabel, hostname)
                    clipboard.setClipEntry(ClipEntry(clip))
                    copied = true
                }
            }
        )
        if (copied) {
            Text(
                stringResource(R.string.network_dns_copied),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium,
                color = c.greenText
            )
        }
        SecureXListDivider()
        DnsStep(2, R.string.gallery_open)
        Text(
            stringResource(R.string.network_dns_step1),
            style = MaterialTheme.typography.bodyMedium,
            color = c.muted
        )
        SecureXPrimaryButton(
            text = stringResource(R.string.network_dns_open_settings),
            onClick = { settingsFailed = !onOpenSettings() },
            containerColor = c.gold,
            contentColor = c.onGold,
            icon = Art.drawable.sx_solar_settings
        )
        if (settingsFailed) ManualNote(HealthR.string.health_settings_failed)
        SecureXListDivider()
        DnsStep(3, R.string.gallery_paste)
        Text(
            stringResource(R.string.tools_dns_paste),
            style = MaterialTheme.typography.bodyMedium,
            color = c.muted
        )
    }
    DiagnosticBanner(stringResource(R.string.network_dns_recovery))
}

@Composable
private fun DnsStep(number: Int, title: Int) {
    val c = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier.background(c.sky, CircleShape).sizeIn(minWidth = 32.dp, minHeight = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                number.toString(),
                Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                color = c.blueText,
                style = MaterialTheme.typography.labelLarge
            )
        }
        Text(
            stringResource(title),
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            color = c.ink
        )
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
        Icon(
            painterResource(Art.drawable.sx_solar_info),
            null,
            Modifier.size(20.dp),
            tint = c.muted
        )
        Text(
            stringResource(text),
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = c.ink
        )
    }
}
