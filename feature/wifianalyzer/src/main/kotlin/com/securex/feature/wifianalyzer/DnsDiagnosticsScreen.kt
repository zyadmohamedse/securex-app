package com.securex.feature.wifianalyzer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXLeadAction
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScanSweep
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSymbol
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.domain.network.ResolverNetworkFacts
import com.securex.core.domain.network.ResolverObservation
import com.securex.core.domain.network.ResolverOutcome
import com.securex.core.ui.R as UiR

@Composable
internal fun DnsDiagnosticsScreen(
    onBack: () -> Unit,
    onOpenWifiSettings: () -> Boolean,
    onPrivateDnsGuide: () -> Unit
) {
    val model: DnsDiagnosticsViewModel = hiltViewModel()
    val state by model.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { model.refresh() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { model.cancel() }
    DisposableEffect(model) { onDispose { model.cancel() } }

    DnsDiagnosticsContent(
        state,
        onBack,
        onOpenWifiSettings,
        onPrivateDnsGuide,
        model::test,
        model::cancel
    )
}

@Composable
internal fun DnsDiagnosticsContent(
    state: DnsDiagnosticsUiState,
    onBack: () -> Unit,
    onOpenWifiSettings: () -> Boolean,
    onPrivateDnsGuide: () -> Unit,
    onTest: () -> Unit,
    onCancel: () -> Unit
) {
    var consent by remember { mutableStateOf(false) }
    var settingsFailed by remember { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { consent = false }
    val c = SecureXTheme.colors
    val observation = state.observation
    val title = when {
        consent || state.running -> R.string.resolver_run
        observation != null -> R.string.resolver_result_title
        else -> R.string.resolver_title
    }
    val back: () -> Unit = {
        when {
            consent -> consent = false
            state.running || observation != null -> onCancel()
            else -> onBack()
        }
    }
    BackHandler(enabled = consent || state.running || observation != null, onBack = back)
    SecureXPage(stringResource(title), onBack = back, itemSpacing = 10.dp, footer = {
        Column(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when {
                consent -> {
                    SecureXPrimaryButton(
                        text = stringResource(R.string.resolver_start_lookup),
                        onClick = {
                            consent = false
                            onTest()
                        },
                        enabled = state.facts.canTest && !state.loading,
                        containerColor = c.gold,
                        contentColor = c.onGold,
                        icon = Art.drawable.sx_solar_globe
                    )
                    SecureXSecondaryButton(stringResource(R.string.resolver_cancel), back)
                }

                state.running -> NetworkCancelButton(
                    stringResource(R.string.resolver_cancel),
                    onCancel
                )

                observation != null -> SecureXPrimaryButton(
                    text = stringResource(R.string.measure_repeat),
                    onClick = { consent = true },
                    enabled = state.facts.canTest && !state.loading,
                    containerColor = c.gold,
                    contentColor = c.onGold,
                    icon = Art.drawable.sx_solar_refresh
                )

                else -> {
                    if (state.facts.canTest && !state.loading) {
                        SecureXPrimaryButton(
                            stringResource(R.string.resolver_run),
                            { consent = true },
                            containerColor = c.gold,
                            contentColor = c.onGold,
                            icon = Art.drawable.sx_solar_globe
                        )
                    }
                    SecureXSecondaryButton(
                        stringResource(R.string.network_dns_setup),
                        onPrivateDnsGuide
                    )
                }
            }
        }
    }) {
        when {
            consent -> {
                SecureXDevicePanel(
                    title = stringResource(R.string.resolver_consent_title),
                    description = stringResource(R.string.resolver_current_scope),
                    symbol = Art.drawable.sx_solar_globe
                )
                Text(
                    stringResource(R.string.resolver_test_hostname),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.ink
                )
                ResolverHostname()
                DiagnosticBanner(stringResource(R.string.resolver_disclosure))
            }

            state.loading -> SecureXWorkIndicator(
                stringResource(R.string.resolver_loading),
                Art.drawable.sx_solar_globe
            )

            state.running -> {
                ResolverRequest()
                ResolverHostname()
            }

            observation != null -> ResolverResult(observation)

            else -> {
                val signIn = state.facts.captivePortal == true
                SecureXDevicePanel(
                    title = stringResource(
                        if (signIn) R.string.tools_sign_in else R.string.resolver_current
                    ),
                    description = stringResource(
                        if (signIn) {
                            R.string.tools_sign_in_scope
                        } else {
                            R.string.resolver_current_scope
                        }
                    ),
                    artwork = Art.drawable.sx_art_router
                ) {
                    if (signIn) {
                        SecureXLeadAction(
                            text = stringResource(R.string.resolver_open_wifi),
                            onClick = { settingsFailed = !onOpenWifiSettings() },
                            modifier = Modifier.fillMaxWidth(),
                            icon = Art.drawable.sx_solar_settings
                        )
                    }
                }
                if (settingsFailed && signIn) {
                    Text(stringResource(UiR.string.health_settings_failed), color = c.amberText)
                }
                if (!state.facts.canTest) {
                    SecureXNote(
                        Art.drawable.sx_solar_info,
                        stringResource(R.string.resolver_unavailable),
                        tone = Tone.NEUTRAL
                    )
                }
                ResolverFacts(state.facts)
            }
        }
    }
}

@Composable
private fun ResolverFacts(facts: ResolverNetworkFacts) {
    if (!facts.connectionObserved) {
        DiagnosticBanner(stringResource(R.string.resolver_no_connection_facts))
        return
    }
    SecureXListGroup {
        ResolverFact(
            Art.drawable.sx_solar_network,
            R.string.resolver_internet,
            if (facts.validated == true) {
                R.string.resolver_validated
            } else {
                R.string.resolver_validation_unknown
            },
            facts.validated == true
        )
        SecureXListDivider()
        ResolverFact(
            Art.drawable.sx_solar_lock,
            R.string.resolver_private_dns,
            when (facts.privateDns) {
                true -> R.string.resolver_private_active
                false -> R.string.resolver_private_inactive
                null -> R.string.resolver_private_unknown
            }
        )
        if (facts.captivePortal != true) {
            SecureXListDivider()
            ResolverFact(
                Art.drawable.sx_solar_globe,
                R.string.gallery_portal,
                if (facts.captivePortal == false) {
                    R.string.resolver_no_portal_report
                } else {
                    R.string.resolver_portal_unknown
                }
            )
        }
    }
}

@Composable
private fun ResolverFact(icon: Int, label: Int, detail: Int, positive: Boolean = false) {
    val c = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SecureXSymbol(icon, if (positive) Tone.POSITIVE else Tone.INFO)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(label), style = MaterialTheme.typography.titleMedium, color = c.ink)
            Text(
                stringResource(detail),
                style = MaterialTheme.typography.bodySmall,
                color = c.muted
            )
        }
    }
}

@Composable
private fun ResolverResult(result: ResolverObservation) {
    val c = SecureXTheme.colors
    val answered = result.outcome == ResolverOutcome.ANSWERS
    val outcome = when (result.outcome) {
        ResolverOutcome.ANSWERS -> R.string.tools_dns_answer
        ResolverOutcome.NO_ANSWERS -> R.string.resolver_empty
        ResolverOutcome.NAME_NOT_FOUND -> R.string.resolver_name_not_found
        ResolverOutcome.TIMEOUT -> R.string.resolver_timeout
        ResolverOutcome.NETWORK_CHANGED -> R.string.resolver_network_changed
        ResolverOutcome.BUSY -> R.string.resolver_busy
        ResolverOutcome.UNAVAILABLE -> R.string.resolver_unavailable
    }
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        SecureXDevicePanel(
            title = stringResource(outcome),
            description = stringResource(R.string.tools_dns_scope),
            artwork = if (answered) Art.drawable.sx_art_router else Art.drawable.sx_art_unknown,
            tint = if (answered) ToolTint.CONFIRMED else ToolTint.INCONCLUSIVE
        )
    }
    ResolverHostname()
    if (answered) {
        var details by remember(result) { mutableStateOf(false) }
        SecureXDisclosure(
            title = stringResource(R.string.tools_dns_details),
            expanded = details,
            onToggle = { details = !details },
            stateLabel = stringResource(
                if (details) UiR.string.redesign_expanded else UiR.string.redesign_collapsed
            ),
            icon = Art.drawable.sx_solar_server,
            compact = true
        ) {
            NetworkMetricPair(
                R.string.resolver_answer_count,
                result.answerCount.toString(),
                R.string.resolver_elapsed,
                result.elapsedMillis?.toString() ?: stringResource(R.string.gallery_unavailable)
            )
            Text(
                stringResource(R.string.tools_dns_limit),
                style = MaterialTheme.typography.bodyMedium,
                color = c.muted
            )
        }
    }
}

@Composable
private fun ResolverHostname() {
    val c = SecureXTheme.colors
    Text(
        stringResource(R.string.gallery_dns_host),
        Modifier.fillMaxWidth().background(
            c.line.copy(alpha = .4f),
            SecureXShapes.control
        ).padding(12.dp),
        style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr),
        color = c.ink,
        textAlign = TextAlign.Center
    )
}

/** A request in flight. No invented stages, elapsed time or claimed external response. */
@Composable
private fun ResolverRequest() {
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        SecureXDevicePanel(
            title = stringResource(R.string.resolver_wait_answer),
            description = stringResource(R.string.resolver_current_scope)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ResolverEndpoint(Art.drawable.sx_solar_device)
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    SecureXScanSweep(
                        Modifier.size(42.dp).progressSemantics(),
                        illustrationColors.highlight
                    )
                }
                ResolverEndpoint(Art.drawable.sx_solar_server)
            }
        }
    }
}

@Composable
private fun ResolverEndpoint(icon: Int) {
    Box(
        Modifier.size(54.dp).background(illustrationColors.background, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), null, Modifier.size(32.dp), tint = illustrationColors.glyph)
    }
}
