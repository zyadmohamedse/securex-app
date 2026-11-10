package com.securex.feature.wifianalyzer

import android.app.Activity
import android.net.VpnService
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object WifiAnalyzerDestination

fun NavController.navigateToWifiAnalyzer() = navigate(WifiAnalyzerDestination)

private enum class NetworkPanel { HUB, SCANS, APPS, ACTIVITY, ADDITIONAL }

fun NavGraphBuilder.wifiAnalyzerScreen(
    onBack: (() -> Unit)?,
    onIssue: (String) -> Unit,
    onSettings: () -> Boolean,
    onFocusChanged: (Boolean) -> Unit = {},
    onNetworkSettings: () -> Boolean = onSettings
) {
    composable<WifiAnalyzerDestination> {
        val viewModel: NetworkPostureViewModel = hiltViewModel()
        val internet: InternetAccessViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val session by viewModel.session.collectAsStateWithLifecycle()
        val firewall by internet.firewallState.collectAsStateWithLifecycle()
        val access by internet.ui.collectAsStateWithLifecycle()
        LaunchedEffect(internet) { internet.restore() }
        val context = LocalContext.current
        var panel by rememberSaveable { mutableStateOf(NetworkPanel.HUB) }
        var appsParent by rememberSaveable { mutableStateOf(NetworkPanel.HUB) }
        var additionalParent by rememberSaveable { mutableStateOf(NetworkPanel.HUB) }
        var requestScan by androidx.compose.runtime.remember { mutableStateOf(false) }
        var settingsFailed by rememberSaveable { mutableStateOf(false) }
        var showPrivateDns by rememberSaveable { mutableStateOf(false) }
        val permission =
            rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode ==
                    Activity.RESULT_OK
                ) {
                    internet.start()
                } else {
                    internet.consentDenied()
                    if (panel !=
                        NetworkPanel.APPS
                    ) {
                        appsParent = NetworkPanel.HUB
                        panel =
                            NetworkPanel.APPS
                    }
                }
            }
        LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.stopActiveTests() }
        DisposableEffect(viewModel) { onDispose { viewModel.stopActiveTests() } }
        val back = {
            if (panel == NetworkPanel.SCANS) {
                requestScan = false
                viewModel.stopActiveTests()
            }
            panel = when (panel) {
                NetworkPanel.APPS -> appsParent
                NetworkPanel.ADDITIONAL -> additionalParent
                else -> NetworkPanel.HUB
            }
        }
        BackHandler(panel != NetworkPanel.HUB, onBack = back)
        LaunchedEffect(panel) {
            if (panel == NetworkPanel.APPS && !access.loaded) internet.load()
        }
        DisposableEffect(panel, onFocusChanged) {
            onFocusChanged(panel != NetworkPanel.HUB)
            onDispose { onFocusChanged(false) }
        }
        val activateFirewall: () -> Unit = {
            try {
                val request = VpnService.prepare(context)
                if (request == null) internet.start() else permission.launch(request)
            } catch (_: RuntimeException) {
                internet.consentDenied()
                if (panel !=
                    NetworkPanel.APPS
                ) {
                    appsParent = NetworkPanel.HUB
                    panel = NetworkPanel.APPS
                }
            }
        }
        Crossfade(targetState = panel, label = "network-workspace") { visiblePanel ->
            when (visiblePanel) {
                NetworkPanel.APPS -> InternetAccessScreen(
                    ui = access, firewall = firewall, onBack = back,
                    onSelect = internet::select,
                    onQuery = internet::search,
                    onMore = internet::more,
                    onReload = internet::load,
                    onStart = activateFirewall,
                    onStop = internet::stop,
                    onFilter = internet::filter,
                    onModeChange = internet::changeMode
                )

                NetworkPanel.ACTIVITY -> InternetActivityScreen(
                    firewall,
                    back,
                    onStop = internet::stop
                ) {
                    appsParent = NetworkPanel.ACTIVITY
                    panel = NetworkPanel.APPS
                }

                NetworkPanel.ADDITIONAL -> NetworkAdditionalScreen(
                    showPrivateDns = showPrivateDns,
                    onOpenPrivateDns = onNetworkSettings,
                    onBack = back
                )

                NetworkPanel.HUB -> NetworkHubScreen(
                    state, session, firewall, onBack,
                    onApps = {
                        appsParent = NetworkPanel.HUB
                        panel = NetworkPanel.APPS
                    }, onActivity = { panel = NetworkPanel.ACTIVITY },
                    onScan = {
                        requestScan = true
                        panel = NetworkPanel.SCANS
                    }, onAdditional = {
                        showPrivateDns = false
                        additionalParent = NetworkPanel.HUB
                        panel = NetworkPanel.ADDITIONAL
                    },
                    onSettings = { settingsFailed = !onSettings() }, onIssue = onIssue,
                    onStop = internet::stop,
                    onEnable = {
                        if (access.loaded && !access.failed && firewall.startedAtMillis != null &&
                            access.selection == firewall.selectedPackages &&
                            access.mode == firewall.mode
                        ) {
                            activateFirewall()
                        } else {
                            appsParent = NetworkPanel.HUB
                            panel = NetworkPanel.APPS
                        }
                    }, onLatest = {
                        requestScan = false
                        panel =
                            NetworkPanel.SCANS
                    },
                    settingsFailed = settingsFailed
                )

                NetworkPanel.SCANS -> WifiAnalyzerScreen(
                    state = state, settingsFailed = settingsFailed, onBack = back,
                    onRefresh = { viewModel.refresh(online = false) }, onRetry = viewModel::reload,
                    onIssue = onIssue, onSettings = { settingsFailed = !onSettings() },
                    session = session, onScan = viewModel::refresh,
                    onOnlineChange = viewModel::setOnlineEnabled,
                    onRouterChange = viewModel::setRouterEnabled,
                    onCancel = viewModel::cancel,
                    onAdditional = {
                        showPrivateDns = false
                        additionalParent = NetworkPanel.SCANS
                        panel =
                            NetworkPanel.ADDITIONAL
                    },
                    requestScan = requestScan, onRequestConsumed = { requestScan = false },
                    firewallStatus = firewall.status, onStopFirewall = internet::stop,
                    onPrivateDnsGuide = {
                        showPrivateDns = true
                        additionalParent = NetworkPanel.SCANS
                        panel = NetworkPanel.ADDITIONAL
                    }
                )
            }
        }
    }
}
