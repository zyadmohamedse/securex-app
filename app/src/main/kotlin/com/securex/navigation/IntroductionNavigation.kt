package com.securex.navigation

import androidx.navigation.NavHostController
import com.securex.feature.home.HomeDestination
import com.securex.feature.onboarding.navigation.OnboardingGraph
import kotlinx.serialization.Serializable

@Serializable
internal data object FirstRunNetworkDestination

/** Replay keeps all stored choices; finishing removes the intro without duplicating Home. */
internal fun finishIntroduction(controller: NavHostController) {
    val hasHome = try {
        controller.getBackStackEntry<HomeDestination>()
        true
    } catch (_: IllegalArgumentException) {
        false
    }
    if (hasHome) {
        controller.navigateToTopLevel(TopLevelDestination.HOME)
    } else {
        controller.navigate(HomeDestination) {
            popUpTo<OnboardingGraph> { inclusive = true }
            launchSingleTop = true
        }
    }
}
