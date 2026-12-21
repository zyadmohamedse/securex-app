package com.securex.feature.settings.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.feature.settings.AboutScreen
import com.securex.feature.settings.AppearanceRoute
import com.securex.feature.settings.CapabilitiesScreen
import com.securex.feature.settings.DataControlsRoute
import com.securex.feature.settings.HistoryRoute
import com.securex.feature.settings.LanguageRoute
import com.securex.feature.settings.PrivacyScreen
import com.securex.feature.settings.SettingsActions
import com.securex.feature.settings.SettingsRoute
import kotlinx.serialization.Serializable

/** Top-level route of the Settings tab. */
@Serializable
data object SettingsDestination

@Serializable internal data object LanguageDestination

@Serializable internal data object AppearanceDestination

@Serializable internal data object HistoryDestination

@Serializable internal data object DataControlsDestination

@Serializable internal data object CapabilitiesDestination

@Serializable internal data object AboutDestination

@Serializable internal data object PrivacyDestination

/**
 * Registers the Settings tab and its sub-screens. Moving between Settings screens stays inside
 * this feature, so it receives the NavController; it never navigates to another feature.
 */
fun NavGraphBuilder.settingsSection(
    navController: NavController,
    onReplayIntroduction: () -> Unit = {},
    onOpenTimeline: () -> Unit = {},
    onOpenAssessment: () -> Unit = {},
    onCamera: (() -> Unit)? = null,
    onApps: (() -> Unit)? = null,
    onNetwork: (() -> Unit)? = null,
    onAppLock: (() -> Unit)? = null
) {
    val back: () -> Unit = { navController.popBackStack() }

    composable<SettingsDestination> {
        SettingsRoute(
            SettingsActions(
                onOpenLanguage = { navController.navigate(LanguageDestination) },
                onOpenAppearance = { navController.navigate(AppearanceDestination) },
                onOpenHistory = { navController.navigate(HistoryDestination) },
                onOpenDataControls = { navController.navigate(DataControlsDestination) },
                onOpenCapabilities = { navController.navigate(CapabilitiesDestination) },
                onOpenAbout = { navController.navigate(AboutDestination) },
                onOpenPrivacy = { navController.navigate(PrivacyDestination) },
                onOpenTimeline = onOpenTimeline,
                onOpenAssessment = onOpenAssessment,
                onReplayIntroduction = onReplayIntroduction
            )
        )
    }
    composable<LanguageDestination> { LanguageRoute(onBack = back) }
    composable<AppearanceDestination> { AppearanceRoute(onBack = back) }
    composable<HistoryDestination> {
        HistoryRoute(
            onBack = back,
            onDataControls = { navController.navigate(DataControlsDestination) }
        )
    }
    composable<DataControlsDestination> { DataControlsRoute(onBack = back) }
    composable<CapabilitiesDestination> {
        CapabilitiesScreen(back, onCamera, onApps, onNetwork, onAppLock)
    }
    composable<AboutDestination> { AboutScreen(onBack = back) }
    composable<PrivacyDestination> { PrivacyScreen(onBack = back) }
}
