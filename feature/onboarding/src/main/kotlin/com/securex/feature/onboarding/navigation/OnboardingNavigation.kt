package com.securex.feature.onboarding.navigation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
            val viewModel: OnboardingViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            WelcomeScreen(
                onStart = { navController.navigate(SetupDestination) },
                onSkip = { viewModel.completeOnboarding(onSaved = onFinished) },
                state = state
            )
        }
        composable<SetupDestination> {
            val viewModel: OnboardingViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            fun cameraIsGranted() = ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
            var cameraGranted by remember(context) { mutableStateOf(cameraIsGranted()) }
            val cameraPermission = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { cameraGranted = cameraIsGranted() }
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { cameraGranted = cameraIsGranted() }
            SetupScreen(
                onContinue = { viewModel.completeOnboarding(onSaved = onFinished) },
                onBack = { navController.popBackStack() },
                state = state,
                cameraGranted = cameraGranted,
                onAllowCamera = { cameraPermission.launch(Manifest.permission.CAMERA) }
            )
        }
    }
}
