package com.securex.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.securex.core.designsystem.component.SecureXBottomBar
import com.securex.core.designsystem.component.SecureXBottomBarItem
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.feature.onboarding.navigation.OnboardingGraph
import com.securex.navigation.SecureXNavHost
import com.securex.navigation.TopLevelDestination
import com.securex.navigation.navigateToTopLevel

/**
 * The app shell: navigation host plus the persistent three-tab bottom bar.
 *
 * @param startWithOnboarding true on first launch. Decided once, so finishing onboarding
 * (which changes the stored preference) does not rebuild the navigation graph.
 */
@Composable
fun SecureXApp(startWithOnboarding: Boolean) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val showOnboarding by rememberSaveable { mutableStateOf(startWithOnboarding) }

    val destination = backStackEntry?.destination
    val inOnboarding = destination?.hierarchy?.any { it.hasRoute(OnboardingGraph::class) } == true

    // The highlighted tab follows the last top-level screen the user visited, so it stays
    // correct while a detail screen (e.g. the URL scanner) is open on top of it.
    var selectedTab by rememberSaveable { mutableStateOf(TopLevelDestination.HOME) }
    LaunchedEffect(destination) {
        TopLevelDestination.entries
            .firstOrNull { tab -> destination?.hasRoute(tab.route::class) == true }
            ?.let { selectedTab = it }
    }

    Scaffold(
        containerColor = SecureXTheme.colors.canvas,
        contentWindowInsets = WindowInsets(0), // Screens handle the status bar themselves.
        bottomBar = {
            if (!inOnboarding && destination != null) {
                SecureXBottomBar {
                    TopLevelDestination.entries.forEach { tab ->
                        SecureXBottomBarItem(
                            selected = tab == selectedTab,
                            onClick = { navController.navigateToTopLevel(tab) },
                            icon = tab.icon,
                            label = stringResource(tab.label),
                        )
                    }
                }
            }
        },
    ) { padding ->
        SecureXNavHost(
            navController = navController,
            startWithOnboarding = showOnboarding,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(), // Keep text fields visible above the keyboard.
        )
    }
}
