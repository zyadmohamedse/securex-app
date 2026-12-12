package com.securex.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.securex.R
import com.securex.share.SharedAnalysisInput
import com.securex.share.SharedAnalysisKind
import com.securex.core.designsystem.component.SecureXBottomBar
import com.securex.core.designsystem.component.SecureXBottomBarItem
import com.securex.core.designsystem.component.SecureXDestinationRow
import com.securex.core.designsystem.component.SecureXNavigationRail
import com.securex.core.designsystem.component.SecureXNavigationRailItem
import com.securex.core.designsystem.component.SecureXReveal
import com.securex.core.designsystem.component.SecureXToolbarAction
import com.securex.core.designsystem.component.SecureXUtilityRow
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXContentTheme
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.feature.onboarding.navigation.OnboardingGraph
import com.securex.feature.smsscanner.SmsScannerDestination
import com.securex.feature.urlscanner.navigation.UrlScannerDestination
import com.securex.navigation.SecureXNavHost
import com.securex.navigation.TopLevelDestination
import com.securex.navigation.navigateToTopLevel
/** Five labeled categories; only coded navigation state is saveable. Tool text stays transient. */
@Composable
fun SecureXApp(
    startWithOnboarding: Boolean,
    sharedInput: SharedAnalysisInput? = null,
    onShareConsumed: () -> Unit = {}
) {
    val navController = rememberNavController()
    var networkFocused by remember { mutableStateOf(false) }
    var contentFocused by remember { mutableStateOf(false) }
    val showOnboarding by rememberSaveable { mutableStateOf(startWithOnboarding) }
    SecureXNavigationShell(
        navController,
        sharedInput,
        networkFocused = networkFocused,
        contentFocused = contentFocused
    ) { modifier ->
        SecureXNavHost(
            navController = navController,
            startWithOnboarding = showOnboarding,
            sharedInput = sharedInput,
            onShareConsumed = onShareConsumed,
            modifier = modifier,
            onNetworkFocusChanged = { networkFocused = it },
            onContentFocusChanged = { contentFocused = it }
        )
    }
}

/** Separates shell behavior from feature injection so navigation semantics can be tested. */
@Composable
internal fun SecureXNavigationShell(
    navController: NavHostController,
    sharedInput: SharedAnalysisInput? = null,
    networkFocused: Boolean = false,
    contentFocused: Boolean = false,
    content: @Composable (Modifier) -> Unit
) {
    val entry by navController.currentBackStackEntryAsState()
    val destination = entry?.destination
    val inOnboarding = destination?.hierarchy?.any { it.hasRoute(OnboardingGraph::class) } == true
    val primary = TopLevelDestination.visible.firstOrNull {
        destination?.hasRoute(it.route::class) ==
            true
    }
    var selectedTab by rememberSaveable { mutableStateOf(TopLevelDestination.HOME) }
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(primary) { if (primary == null) menuOpen = false }

    val inContentTool = destination?.hasRoute(UrlScannerDestination::class) == true ||
        destination?.hasRoute(SmsScannerDestination::class) == true
    val inDeviceTool = destination?.hasRoute(
        com.securex.feature.permissioninspector.PermissionInspectorDestination::class
    ) == true ||
        destination?.hasRoute(com.securex.feature.analyze.DeviceAdditionalDestination::class) ==
        true
    LaunchedEffect(primary, inContentTool, inDeviceTool) {
        if (inContentTool) {
            selectedTab = TopLevelDestination.CONTENT
        } else if (inDeviceTool) {
            selectedTab = TopLevelDestination.DEVICE
        } else {
            primary?.let { selectedTab = it }
        }
    }
    // Use share event IDs, not destination changes: back must not reopen consumed input.
    LaunchedEffect(sharedInput?.id, inOnboarding, destination != null) {
        if (sharedInput != null && !inOnboarding && destination != null) {
            selectedTab = TopLevelDestination.CONTENT
            val alreadyInTool = when (sharedInput.kind) {
                SharedAnalysisKind.URL -> destination.hasRoute(UrlScannerDestination::class)
                SharedAnalysisKind.SMS -> destination.hasRoute(SmsScannerDestination::class)
            }
            if (!alreadyInTool) {
                navController.navigateToTopLevel(TopLevelDestination.CONTENT)
                when (sharedInput.kind) {
                    SharedAnalysisKind.URL -> navController.navigate(UrlScannerDestination()) {
                        launchSingleTop =
                            true
                    }

                    SharedAnalysisKind.SMS -> navController.navigate(SmsScannerDestination) {
                        launchSingleTop =
                            true
                    }
                }
            }
        }
    }

    BoxWithConstraints {
        val adaptive = maxWidth < 360.dp || LocalDensity.current.fontScale > 1.3f
        val showNavigation = !networkFocused && !inOnboarding &&
            (primary != null || inDeviceTool) &&
            !(primary == TopLevelDestination.CONTENT && contentFocused)
        Scaffold(
            containerColor = SecureXTheme.colors.canvas,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                SecureXReveal(showNavigation, from = Alignment.Bottom) {
                    val navigation: @Composable () -> Unit = {
                        if (adaptive) {
                            SecureXUtilityRow(
                                SecureXIcons.List,
                                stringResource(R.string.nav_menu),
                                modifier = Modifier.navigationBarsPadding(),
                                onClick = {
                                    menuOpen = true
                                }
                            )
                        } else {
                            SecureXBottomBar {
                                TopLevelDestination.visible.forEach { tab ->
                                    SecureXBottomBarItem(
                                        selected = tab == selectedTab,
                                        onClick = {
                                            if (tab !=
                                                primary
                                            ) {
                                                navController.navigateToTopLevel(tab)
                                            }
                                        },
                                        icon = tab.icon,
                                        label = stringResource(tab.label)
                                    )
                                }
                            }
                        }
                    }
                    if (primary ==
                        TopLevelDestination.CONTENT
                    ) {
                        SecureXContentTheme(navigation)
                    } else {
                        navigation()
                    }
                }
            }
        ) { padding ->
            Row(Modifier.padding(padding).consumeWindowInsets(padding).imePadding()) {
                content(Modifier.weight(1f).navigationBarsPadding())
            }
        }
        if (menuOpen && showNavigation) {
            AlertDialog(
                onDismissRequest = { menuOpen = false },
                title = { Text(stringResource(R.string.nav_menu)) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        TopLevelDestination.visible.forEach { tab ->
                            SecureXDestinationRow(
                                icon = tab.icon,
                                label = stringResource(tab.label),
                                selected =
                                    tab == selectedTab,
                                onClick = {
                                    menuOpen = false
                                    navController.navigateToTopLevel(tab)
                                }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { menuOpen = false }) {
                        Text(stringResource(R.string.nav_close))
                    }
                }
            )
        }
    }
}
