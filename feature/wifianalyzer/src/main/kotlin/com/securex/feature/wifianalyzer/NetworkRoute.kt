package com.securex.feature.wifianalyzer

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.VpnService
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.LocalSecureXCompactPage
import com.securex.core.designsystem.component.LocalSecureXWorkspaceHeader
import com.securex.core.designsystem.component.SecureXPageTransition
import com.securex.core.designsystem.theme.SecureXNetworkTheme
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallStatus
import kotlin.reflect.KClass
import kotlinx.serialization.Serializable

@Serializable
data object WifiAnalyzerDestination

fun NavController.navigateToWifiAnalyzer() = navigate(WifiAnalyzerDestination)

fun NavGraphBuilder.wifiAnalyzerScreen(
    onBack: (() -> Unit)?,
    onIssue: (String) -> Unit,
    onSettings: () -> Boolean,
    onFocusChanged: (Boolean) -> Unit = {},
    onNetworkSettings: () -> Boolean = onSettings,
    route: KClass<out Any> = WifiAnalyzerDestination::class
) {
    composable(route) {
        val viewModel: NetworkPostureViewModel = hiltViewModel()
        val internet: InternetAccessViewModel = hiltViewModel()
        val trafficModel: NetworkTrafficViewModel = hiltViewModel()
        val traffic by trafficModel.state.collectAsStateWithLifecycle()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val session by viewModel.session.collectAsStateWithLifecycle()
        val firewall by internet.firewallState.collectAsStateWithLifecycle()
        val access by internet.ui.collectAsStateWithLifecycle()
        LaunchedEffect(internet) { internet.restore() }
        val context = LocalContext.current
        var panel by rememberSaveable { mutableStateOf(NetworkPanel.HUB) }
        var rootPanel by rememberSaveable { mutableStateOf(NetworkPanel.HUB) }
        var activityApp by remember { mutableStateOf<FirewallApp?>(null) }
        var appsParent by rememberSaveable { mutableStateOf(NetworkPanel.HUB) }
        var additionalParent by rememberSaveable { mutableStateOf(NetworkPanel.HUB) }
        var requestScan by remember { mutableStateOf(false) }
        var settingsFailed by rememberSaveable { mutableStateOf(false) }
        var showPrivateDns by rememberSaveable { mutableStateOf(false) }
        var showScanOptions by rememberSaveable { mutableStateOf(false) }
        var showFirewallConsent by rememberSaveable { mutableStateOf(false) }
        val permission =
            rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode == Activity.RESULT_OK) {
                    internet.start()
                } else {
                    internet.consentDenied()
                }
            }
        var trafficSettingsFailed by remember { mutableStateOf(false) }
        val usageSettings =
            rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (panel in
                    setOf(NetworkPanel.ACTIVITY, NetworkPanel.APP_ACTIVITY)
                ) {
                    trafficModel.load(access.apps)
                }
            }
        val openUsageSettings: () -> Unit = {
            try {
                usageSettings.launch(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                trafficSettingsFailed = false
            } catch (_: ActivityNotFoundException) {
                trafficSettingsFailed = true
            } catch (_: SecurityException) {
                trafficSettingsFailed = true
            }
        }
        val sampleTraffic = panel == NetworkPanel.HUB || panel == NetworkPanel.ACTIVITY
        val activityFlow = panel in setOf(NetworkPanel.ACTIVITY, NetworkPanel.APP_ACTIVITY) ||
            (panel == NetworkPanel.APPS && appsParent == NetworkPanel.APP_ACTIVITY)
        LifecycleEventEffect(Lifecycle.Event.ON_START) {
            if (sampleTraffic) trafficModel.sampleWhileVisible()
        }
        LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
            viewModel.stopActiveTests()
            trafficModel.stop()
        }
        LaunchedEffect(sampleTraffic, activityFlow) {
            if (sampleTraffic) trafficModel.sampleWhileVisible() else trafficModel.stopSampling()
            if (!activityFlow) trafficModel.clearUsage()
        }
        LaunchedEffect(panel, access.loaded, access.failed) {
            if (panel == NetworkPanel.ACTIVITY && access.loaded && !access.failed &&
                traffic.usage == null
            ) {
                trafficModel.load(access.apps)
            }
        }
        DisposableEffect(viewModel, trafficModel) {
            onDispose {
                viewModel.stopActiveTests()
                trafficModel.stop()
            }
        }
        val back = {
            if (panel == NetworkPanel.SCANS) {
                requestScan = false
                viewModel.stopActiveTests()
            }
            panel = when (panel) {
                NetworkPanel.APPS -> appsParent
                NetworkPanel.APP_ACTIVITY -> NetworkPanel.ACTIVITY
                NetworkPanel.ADDITIONAL -> additionalParent
                NetworkPanel.HUB, NetworkPanel.ACTIVITY, NetworkPanel.TOOLS -> NetworkPanel.HUB
                else -> rootPanel
            }
            if (panel.isRoot) rootPanel = panel
        }
        BackHandler(panel != NetworkPanel.HUB, onBack = back)
        LaunchedEffect(panel) {
            if (panel in setOf(NetworkPanel.APPS, NetworkPanel.ACTIVITY) &&
                !access.loaded
            ) {
                internet.load()
            }
            if (panel == NetworkPanel.APP_ACTIVITY &&
                activityApp == null
            ) {
                panel = NetworkPanel.ACTIVITY
            }
        }
        DisposableEffect(panel, onFocusChanged) {
            onFocusChanged(!panel.isRoot)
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
                    val disclosure = if (firewall.mode == FirewallMode.BLOCK_SELECTED) {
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
        val selectRoot: (NetworkPanel) -> Unit = {
            rootPanel = it
            panel = it
        }
        val options: () -> Unit = {
            requestScan = false
            showScanOptions = true
            panel = NetworkPanel.SCANS
        }
        SecureXNetworkTheme {
            SecureXPageTransition(
                panel,
                label = "network-workspace",
                depth = NetworkPanel::depth
            ) { visiblePanel ->
                val header: (@Composable () -> Unit)? = if (visiblePanel.isRoot) {
                    { NetworkGalleryHeader(visiblePanel, selectRoot, onBack) }
                } else {
                    null
                }
                CompositionLocalProvider(
                    LocalSecureXWorkspaceHeader provides header,
                    LocalSecureXCompactPage provides true
                ) {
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

                        NetworkPanel.APP_ACTIVITY -> activityApp?.let { app ->
                            AppTrafficScreen(
                                app, traffic, back, onRefresh = {
                                    trafficModel.load(access.apps)
                                },
                                onUsageSettings = openUsageSettings,
                                usageSettingsFailed = trafficSettingsFailed,
                                blocked = { internet.watchBlocked(app.packageName) },
                                isBlocked = firewall.status == FirewallStatus.ACTIVE &&
                                    (
                                        (app.packageName in firewall.selectedPackages) ==
                                            (firewall.mode == FirewallMode.BLOCK_SELECTED)
                                        ),
                                blockEnabled =
                                    access.loaded && !access.saving && !access.failed &&
                                        firewall.status in setOf(
                                            FirewallStatus.ACTIVE,
                                            FirewallStatus.OFF,
                                            FirewallStatus.FAILED
                                        ),
                                onRange = { trafficModel.load(access.apps, it) },
                                actionFailed = access.saveFailed || access.consentFailed ||
                                    firewall.status == FirewallStatus.FAILED
                            ) {
                                internet.blockApp(app.packageName) { showFirewallConsent = true }
                            }
                        }

                        NetworkPanel.ACTIVITY -> InternetActivityScreen(
                            firewall, back,
                            traffic = traffic, apps = access.apps,
                            appsReady =
                                access.loaded && !access.failed,
                            onLoadUsage = { trafficModel.load(access.apps, it) },
                            onRetryApps = internet::load, appsFailed = access.failed,
                            onUsageSettings = openUsageSettings,
                            usageSettingsFailed = trafficSettingsFailed,
                            onAppActivity = { app ->
                                activityApp = app
                                panel = NetworkPanel.APP_ACTIVITY
                            }
                        ) {
                            appsParent = NetworkPanel.ACTIVITY
                            panel = NetworkPanel.APPS
                        }

                        NetworkPanel.ADDITIONAL -> NetworkAdditionalScreen(
                            showPrivateDns = showPrivateDns,
                            onOpenPrivateDns = onNetworkSettings,
                            onBack = back
                        )

                        NetworkPanel.TOOLS -> NetworkTools(
                            go = { panel = it },
                            options = options,
                            guide = { dns ->
                                additionalParent = NetworkPanel.TOOLS
                                showPrivateDns = dns
                                panel = NetworkPanel.ADDITIONAL
                            }
                        )

                        NetworkPanel.SPEED, NetworkPanel.PUBLIC_IP -> NetworkMeasurementScreen(
                            speed = visiblePanel == NetworkPanel.SPEED,
                            back = back
                        )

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
                            }, onActivity = { selectRoot(NetworkPanel.ACTIVITY) },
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
                            onTools = { selectRoot(NetworkPanel.TOOLS) },
                            onDevices = { panel = NetworkPanel.DEVICES },
                            settingsFailed = settingsFailed,
                            firewallConsentFailed = access.consentFailed,
                            firewallReady = access.restored && !access.saving,
                            onScanOptions = options,
                            trafficRate = traffic.rate,
                            trafficRateUnavailable = traffic.rateUnavailable
                        )

                        NetworkPanel.SCANS -> WifiAnalyzerScreen(
                            state = state, settingsFailed = settingsFailed, onBack = back,
                            onRefresh = {
                                viewModel.refresh(basicOnly = true)
                            }, onRetry = viewModel::reload,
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
    }
}

private val NetworkPanel.depth: Int
    get() = when {
        isRoot -> 0
        this == NetworkPanel.APP_ACTIVITY -> 2
        else -> 1
    }
