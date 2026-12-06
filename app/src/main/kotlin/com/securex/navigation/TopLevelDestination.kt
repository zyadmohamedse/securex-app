package com.securex.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation.NavController
import com.securex.R
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.feature.analyze.AnalyzeDestination
import com.securex.feature.analyze.DeviceDestination
import com.securex.feature.home.HomeDestination
import com.securex.feature.wifianalyzer.WifiAnalyzerDestination

/** ADR-0011: five labeled destinations. In Arabic, Settings sits on the left. */
enum class TopLevelDestination(
    val route: Any,
    @DrawableRes val icon: Int,
    @StringRes val label: Int
) {
    HOME(HomeDestination, SecureXIcons.Home, R.string.nav_home),
    DEVICE(DeviceDestination, SecureXIcons.DevicePhone, R.string.nav_device),
    NETWORK(WifiAnalyzerDestination, SecureXIcons.Wifi, R.string.nav_network),
    CONTENT(AnalyzeDestination, SecureXIcons.Layers, R.string.nav_content),

    SETTINGS(
        com.securex.feature.settings.navigation.SettingsDestination,
        SecureXIcons.SettingsGear,
        R.string.nav_settings
    );

    companion object {
        val visible = entries
    }
}

/**
 * Switch to a category root and release the previous tool session. Navigation restoration
 * contains route codes only; raw content is never a navigation argument or a saved back stack.
 */
fun NavController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        // Home is the root of the app once onboarding is done.
        popUpTo<HomeDestination> { inclusive = false }
        launchSingleTop = true
    }
}
