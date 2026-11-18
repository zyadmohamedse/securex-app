package com.securex.feature.wifianalyzer

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.domain.network.ResolverOutcome
import com.securex.core.ui.health.HealthScaffold

@Composable
internal fun DnsDiagnosticsScreen(
    onBack: () -> Unit,
    onOpenWifiSettings: () -> Boolean,
    onPrivateDnsGuide: () -> Unit
) {
    val model: DnsDiagnosticsViewModel = hiltViewModel()
    val state by model.state.collectAsStateWithLifecycle()
    var consent by remember { mutableStateOf(false) }
    var settingsFailed by remember { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { model.refresh() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { model.cancel() }
    DisposableEffect(model) { onDispose { model.cancel() } }

    HealthScaffold(title = stringResource(R.string.resolver_title), onBack = onBack) {
        if (state.loading) {
            Text(stringResource(R.string.resolver_loading))
            return@HealthScaffold
        }
        val facts = state.facts
        if (facts.connectionObserved) {
            if (facts.captivePortal == true) {
                SecureXNote(SecureXIcons.Info, stringResource(R.string.resolver_sign_in_required))
                SecureXSecondaryButton(stringResource(R.string.resolver_open_wifi), {
                    settingsFailed = !onOpenWifiSettings()
                })
            } else {
                Text(stringResource(R.string.resolver_no_portal_report))
            }
            if (facts.validated == true) Text(stringResource(R.string.resolver_validated))
            Text(stringResource(when (facts.privateDns) {
                true -> R.string.resolver_private_active
                false -> R.string.resolver_private_inactive
                null -> R.string.resolver_private_unknown
            }))
        } else {
            Text(stringResource(R.string.resolver_no_connection_facts))
        }
        SecureXSecondaryButton(stringResource(R.string.network_dns_setup), onPrivateDnsGuide)
        if (settingsFailed) Text(stringResource(com.securex.core.ui.R.string.health_settings_failed))
        if (state.running) {
            Text(stringResource(R.string.resolver_testing))
            SecureXSecondaryButton(stringResource(R.string.resolver_cancel), model::cancel)
        } else if (facts.canTest) {
            SecureXPrimaryButton(stringResource(R.string.resolver_run), { consent = true })
        } else {
            Text(stringResource(R.string.resolver_unavailable))
        }
        state.observation?.let { observation ->
            Text(
                if (observation.outcome == ResolverOutcome.ANSWERS) {
                    stringResource(R.string.resolver_answers, observation.answerCount.toString())
                } else {
                    stringResource(when (observation.outcome) {
                        ResolverOutcome.NO_ANSWERS -> R.string.resolver_empty
                        ResolverOutcome.NAME_NOT_FOUND -> R.string.resolver_name_not_found
                        ResolverOutcome.TIMEOUT -> R.string.resolver_timeout
                        ResolverOutcome.NETWORK_CHANGED -> R.string.resolver_network_changed
                        ResolverOutcome.BUSY -> R.string.resolver_testing
                        else -> R.string.resolver_unavailable
                    })
                }
            )
            if (observation.outcome == ResolverOutcome.ANSWERS) {
                observation.elapsedMillis?.let { elapsed ->
                    Text(stringResource(R.string.resolver_duration, elapsed.toString()))
                }
            }
        }
    }
    if (consent) {
        NetworkConsentDialog(
            title = R.string.resolver_title,
            body = R.string.resolver_disclosure,
            confirm = R.string.resolver_run,
            onConfirm = {
                consent = false
                model.test()
            },
            onKeepLocal = { consent = false },
            onDismiss = { consent = false }
        )
    }
}
