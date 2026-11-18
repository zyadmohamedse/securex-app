package com.securex.feature.wifianalyzer

import android.app.Activity
import android.net.VpnService
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.icon.SecureXIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.res.stringResource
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

private enum class NetworkPanel { HUB, SCANS, APPS, ACTIVITY, ADDITIONAL, TOOLS, DEVICES, DNS }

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
        var showScanOptions by rememberSaveable { mutableStateOf(false) }
        var showFirewallConsent by rememberSaveable { mutableStateOf(false) }
        val permission =
            rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode == Activity.RESULT_OK) internet.start()
                else internet.consentDenied()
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
                NetworkPanel.DEVICES, NetworkPanel.DNS -> NetworkPanel.TOOLS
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

            }
        }
        if (showFirewallConsent) {
            AlertDialog(
                onDismissRequest = { showFirewallConsent = false },
                title = { Text(stringResource(R.string.firewall_start)) },
                text = {
                    val disclosure = if (firewall.mode == com.securex.core.domain.network.FirewallMode.BLOCK_SELECTED) {
                        R.string.firewall_block_selected_disclosure
                    } else {
                        R.string.firewall_disclosure
                    }
                    Text(stringResource(disclosure))
                },
                confirmButton = {
                    TextButton(onClick = {
                        showFirewallConsent = false
                        activateFirewall()
                    }) { Text(stringResource(R.string.firewall_start)) }
                },
                dismissButton = {
                    TextButton(onClick = { showFirewallConsent = false }) {
                        Text(stringResource(R.string.firewall_cancel))
                    }
                }
            )
        }
        Crossfade(targetState = panel, label = "network-workspace") { visiblePanel ->
            when (visiblePanel) {
                NetworkPanel.APPS -> InternetAccessScreen(
                    ui = access, firewall = firewall, onBack = back,
                    onSelect = internet::select,
                    onQuery = internet::search,
                    onMore = internet::more,
                    onReload = internet::load,
                    onSave = internet::save,
                    onFilter = internet::filter,
                    onModeChange = internet::changeMode
                )

                NetworkPanel.ACTIVITY -> InternetActivityScreen(
                    firewall,
                    back
                ) {
                    appsParent = NetworkPanel.ACTIVITY
                    panel = NetworkPanel.APPS
                }

                NetworkPanel.ADDITIONAL -> NetworkAdditionalScreen(
                    showPrivateDns = showPrivateDns,
                    onOpenPrivateDns = onNetworkSettings,
                    onBack = back
                )

                NetworkPanel.TOOLS -> SecureXPage(
                    title = stringResource(R.string.network_tools_title),
                    onBack = back,
                    titleIcon = SecureXIcons.Settings
                ) {
                    SecureXNavRow(
                        icon = SecureXIcons.DevicePhone,
                        title = stringResource(R.string.network_tools_devices),
                        onClick = { panel = NetworkPanel.DEVICES }
                    )
                    SecureXNavRow(
                        icon = SecureXIcons.Wifi,
                        title = stringResource(R.string.network_tools_dns),
                        onClick = { panel = NetworkPanel.DNS }
                    )
                    SecureXNavRow(
                        icon = SecureXIcons.Lock,
                        title = stringResource(R.string.network_dns_setup),
                        onClick = {
                            additionalParent = NetworkPanel.TOOLS
                            showPrivateDns = true
                            panel = NetworkPanel.ADDITIONAL
                        }
                    )
                }

                NetworkPanel.DEVICES -> NetworkDevicesRoute(onBack = back)

                NetworkPanel.DNS -> DnsDiagnosticsScreen(
                    onBack = back,
                    onOpenWifiSettings = onSettings,
                    onPrivateDnsGuide = {
                        additionalParent = NetworkPanel.DNS
                        showPrivateDns = true
                        panel = NetworkPanel.ADDITIONAL
                    }
                )

                NetworkPanel.HUB -> NetworkHubScreen(
                    state, session, firewall, onBack,
                    onApps = {
                        appsParent = NetworkPanel.HUB
                        panel = NetworkPanel.APPS
                    }, onActivity = { panel = NetworkPanel.ACTIVITY },
                    onScan = {
                        showScanOptions = false
                        requestScan = true
                        panel = NetworkPanel.SCANS
                    }, onAdditional = {
                        showPrivateDns = true
                        additionalParent = NetworkPanel.HUB
                        panel = NetworkPanel.ADDITIONAL
                    },
                    onSettings = { settingsFailed = !onSettings() }, onIssue = onIssue,
                    onStop = internet::stop,
                    onEnable = {
                        if (internet.canActivate) {
                            showFirewallConsent = true
                        } else {
                            appsParent = NetworkPanel.HUB
                            panel = NetworkPanel.APPS
                        }
                    }, onLatest = {
                        showScanOptions = false
                        requestScan = false
                        panel =
                            NetworkPanel.SCANS
                    },
                    onTools = { panel = NetworkPanel.TOOLS },
                    settingsFailed = settingsFailed,
                    firewallConsentFailed = access.consentFailed,
                    firewallReady = access.restored && !access.saving,
                    onScanOptions = {
                        requestScan = false
                        showScanOptions = true
                        panel = NetworkPanel.SCANS
                    }
                )

                NetworkPanel.SCANS -> WifiAnalyzerScreen(
                    state = state, settingsFailed = settingsFailed, onBack = back,
                    onRefresh = { viewModel.refresh(basicOnly = true) }, onRetry = viewModel::reload,
                    onIssue = onIssue, onSettings = { settingsFailed = !onSettings() },
                    session = session,
                    onScan = { online ->
                        showScanOptions = false
                        viewModel.refresh(online)
                    },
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
                    firewallStatus = firewall.status, onStopFirewall = back,
                    firewallActionLabel = R.string.network_back_to_controls,
                    initiallyShowOptions = showScanOptions,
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
