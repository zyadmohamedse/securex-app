package com.securex.feature.wifianalyzer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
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
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.ResolverNetworkFacts
import com.securex.core.domain.network.ResolverObservation
import com.securex.core.domain.network.ResolverOutcome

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
                        icon = R.drawable.network_ic_search
                    )
                    SecureXSecondaryButton(stringResource(R.string.resolver_cancel), back)
                }

                state.running -> NetworkCancelButton(
                    stringResource(R.string.resolver_cancel),
                    onCancel
                )

                observation != null -> SecureXSecondaryButton(
                    stringResource(R.string.measure_repeat),
                    { consent = true },
                    enabled =
                        state.facts.canTest && !state.loading
                )

                else -> {
                    if (state.facts.canTest && !state.loading) {
                        SecureXPrimaryButton(
                            stringResource(R.string.resolver_run),
                            { consent = true },
                            containerColor = c.gold,
                            contentColor = c.onGold,
                            icon = R.drawable.network_ic_search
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
                ResolverEmblem(
                    SecureXIcons.Globe,
                    c.navActive,
                    c.onGold,
                    R.string.resolver_consent_title,
                    R.string.resolver_test_hostname
                )
                ResolverHostname()
                DiagnosticBanner(stringResource(R.string.resolver_disclosure))
            }

            state.loading -> Text(stringResource(R.string.resolver_loading))

            state.running -> {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NetworkWorkDial(1, 2, dns = true)
                    Text(
                        stringResource(R.string.resolver_wait_answer),
                        Modifier.semantics {
                            liveRegion =
                                LiveRegionMode.Polite
                        },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        stringResource(R.string.gallery_step, "2", "2"),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted
                    )
                    Row(
                        Modifier.padding(vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            painterResource(SecureXIcons.Globe),
                            null,
                            Modifier.size(17.dp),
                            tint = c.muted
                        )
                        Text(
                            stringResource(R.string.gallery_dns_host),
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDirection = TextDirection.Ltr
                            ),
                            color = c.muted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    NetworkWorkRow(
                        R.string.resolver_query_started,
                        active = false,
                        completed = true,
                        detail = R.string.resolver_query_target,
                        icon = SecureXIcons.Globe
                    )
                    SecureXListDivider()
                    NetworkWorkRow(
                        R.string.resolver_wait_answer,
                        active = true,
                        completed = false,
                        detail = R.string.resolver_wait_note,
                        icon = SecureXIcons.List
                    )
                }
            }

            observation != null -> ResolverResult(observation)

            else -> {
                ResolverFacts(state.facts)
                if (state.facts.captivePortal == true) {
                    SecureXSecondaryButton(stringResource(R.string.resolver_open_wifi), {
                        settingsFailed = !onOpenWifiSettings()
                    })
                }
                if (settingsFailed) {
                    Text(
                        stringResource(com.securex.core.ui.R.string.health_settings_failed),
                        color = c.amberText
                    )
                }
                if (!state.facts.canTest) {
                    SecureXNote(
                        SecureXIcons.Info,
                        stringResource(R.string.resolver_unavailable),
                        tone = Tone.NEUTRAL
                    )
                }
            }
        }
    }
}

@Composable
private fun ResolverFacts(facts: ResolverNetworkFacts) {
    val c = SecureXTheme.colors
    SecureXCard(containerColor = c.navActive) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.resolver_current),
                    color = c.onGold,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    stringResource(R.string.resolver_current_scope),
                    color = c.onGold,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            ConnectionIllustration()
        }
    }
    if (!facts.connectionObserved) {
        SecureXNote(
            SecureXIcons.Info,
            stringResource(R.string.resolver_no_connection_facts),
            tone = Tone.NEUTRAL
        )
        return
    }
    SecureXListGroup {
        ResolverFact(
            SecureXIcons.Wifi,
            R.string.resolver_internet,
            if (facts.validated ==
                true
            ) {
                R.string.resolver_validated
            } else {
                R.string.resolver_validation_unknown
            },
            facts.validated == true
        )
        SecureXListDivider()
        ResolverFact(
            SecureXIcons.Lock,
            R.string.resolver_private_dns,
            when (facts.privateDns) {
                true -> R.string.resolver_private_active
                false -> R.string.resolver_private_inactive
                null -> R.string.resolver_private_unknown
            }
        )
        SecureXListDivider()
        ResolverFact(
            SecureXIcons.Globe,
            R.string.gallery_portal,
            when (facts.captivePortal) {
                true -> R.string.resolver_sign_in_required
                false -> R.string.resolver_no_portal_report
                null -> R.string.resolver_portal_unknown
            }
        )
    }
}

@Composable
private fun ConnectionIllustration() {
    val c = SecureXTheme.colors
    Canvas(Modifier.size(width = 86.dp, height = 76.dp)) {
        val outline = if (c.isDark) c.ink else c.onGold
        scale(size.width / 86f, pivot = Offset.Zero) {
            drawCircle(c.gold.copy(alpha = .50f), 35f, Offset(42f, 39f))
            val shell = Offset(6f, 14f)
            drawRoundRect(c.paper, shell, Size(62f, 49f), CornerRadius(6f))
            drawRoundRect(outline, shell, Size(62f, 49f), CornerRadius(6f), style = Stroke(2f))
            drawLine(outline.copy(alpha = .45f), Offset(7f, 25f), Offset(67f, 25f), 1.5f)
            for (x in listOf(
                13f,
                19f,
                25f
            )) {
                drawCircle(outline.copy(alpha = .55f), 1.1f, Offset(x, 19.5f))
            }
            drawGlobe(outline, Offset(28f, 42f), 9f, 1.6f)
            val badge = Offset(50f, 42f)
            drawRoundRect(c.gold, badge, Size(29f, 28f), CornerRadius(6f))
            drawRoundRect(c.onGold, badge, Size(29f, 28f), CornerRadius(6f), style = Stroke(2f))
            drawGlobe(c.onGold, Offset(64.5f, 56f), 6.5f, 1.3f)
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
        Box(
            Modifier.size(
                40.dp
            ).background(if (positive) c.mint else c.line.copy(alpha = .4f), SecureXShapes.control),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(icon), null, tint = if (positive) c.greenText else c.ink)
        }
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
    ResolverEmblem(
        if (answered) SecureXIcons.Check else SecureXIcons.Info,
        if (answered) c.mint else c.line.copy(alpha = .4f),
        if (answered) c.greenText else c.muted,
        when (result.outcome) {
            ResolverOutcome.ANSWERS -> R.string.resolver_answered
            ResolverOutcome.NO_ANSWERS -> R.string.resolver_empty
            ResolverOutcome.NAME_NOT_FOUND -> R.string.resolver_name_not_found
            ResolverOutcome.TIMEOUT -> R.string.resolver_timeout
            ResolverOutcome.NETWORK_CHANGED -> R.string.resolver_network_changed
            ResolverOutcome.BUSY -> R.string.resolver_busy
            ResolverOutcome.UNAVAILABLE -> R.string.resolver_unavailable
        },
        R.string.resolver_result_scope
    )
    ResolverHostname()
    if (answered) {
        Row(
            Modifier.fillMaxWidth().background(
                c.line.copy(alpha = .4f),
                SecureXShapes.control
            ).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ResolverMetric(
                result.answerCount.toString(),
                R.string.resolver_answer_count,
                Modifier.weight(1f)
            )
            ResolverMetric(
                result.elapsedMillis?.toString() ?: stringResource(R.string.gallery_unavailable),
                R.string.resolver_elapsed,
                Modifier.weight(1f)
            )
        }
        DiagnosticBanner(stringResource(R.string.resolver_cached))
    }
}

@Composable
private fun ResolverMetric(value: String, caption: Int, modifier: Modifier) {
    val c = SecureXTheme.colors
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall,
            color = c.ink,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(caption),
            style = MaterialTheme.typography.bodySmall,
            color = c.muted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ResolverEmblem(
    icon: Int,
    surface: androidx.compose.ui.graphics.Color,
    foreground: androidx.compose.ui.graphics.Color,
    title: Int,
    detail: Int
) {
    val c = SecureXTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier.size(76.dp).background(surface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(icon), null, Modifier.size(36.dp), tint = foreground)
        }
        Text(
            stringResource(title),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.headlineSmall,
            color = c.ink,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(detail),
            style = MaterialTheme.typography.bodyMedium,
            color = c.muted,
            textAlign = TextAlign.Center
        )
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
