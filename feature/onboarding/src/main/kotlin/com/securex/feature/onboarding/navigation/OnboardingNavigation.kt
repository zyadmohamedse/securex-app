package com.securex.feature.onboarding.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.securex.feature.onboarding.OnboardingViewModel
import com.securex.feature.onboarding.SetupScreen
import com.securex.feature.onboarding.WelcomeScreen
import kotlinx.serialization.Serializable

/** The onboarding flow as one nested graph, so it can be removed from history in one step. */
@Serializable
data object OnboardingGraph

@Serializable internal data object WelcomeDestination
@Serializable internal data object SetupDestination

/**
 * First-run flow: Welcome → Setup → [onFinished]. The app decides where "finished" leads
 * (Home), so this feature never references another feature.
 */
fun NavGraphBuilder.onboardingSection(navController: NavController, onFinished: () -> Unit) {
    navigation<OnboardingGraph>(startDestination = WelcomeDestination) {
        composable<WelcomeDestination> {
            WelcomeScreen(onStart = { navController.navigate(SetupDestination) })
        }
        composable<SetupDestination> {
            val viewModel: OnboardingViewModel = hiltViewModel()
            SetupScreen(
                onContinue = { viewModel.completeOnboarding(onSaved = onFinished) },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
