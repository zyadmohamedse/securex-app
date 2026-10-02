package com.securex.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.feature.analyze.AnalyzeDestination
import com.securex.feature.home.HomeDestination
import com.securex.feature.settings.SettingsDestination
import com.securex.feature.analyze.R as AnalyzeR
import com.securex.feature.home.R as HomeR
import com.securex.feature.settings.R as SettingsR

/** The three bottom tabs (Phase 0, D-08). In Arabic, HOME sits on the right. */
enum class TopLevelDestination(
    val route: Any,
    @DrawableRes val icon: Int,
    @StringRes val label: Int,
) {
    HOME(HomeDestination, SecureXIcons.Home, HomeR.string.home_tab),
    ANALYZE(AnalyzeDestination, SecureXIcons.Scan, AnalyzeR.string.analyze_tab),
    SETTINGS(SettingsDestination, SecureXIcons.Settings, SettingsR.string.settings_tab),
}

/**
 * Switch tab while keeping each tab's own history: going back to a tab restores where the
 * user was, and tapping the current tab does not stack duplicate screens.
 */
fun NavController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
