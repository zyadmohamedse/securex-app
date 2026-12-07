package com.securex.feature.onboarding.navigation

import android.Manifest
import android.app.AppOpsManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
 * Welcome and optional access setup can each complete the introduction and open Home.
 */
fun NavGraphBuilder.onboardingSection(
    navController: NavController,
    onFinished: () -> Unit,
    onFirewallSetup: () -> Unit,
    onAppLockSetup: () -> Unit,
    setupDestinations: NavGraphBuilder.() -> Unit
) {
    navigation<OnboardingGraph>(startDestination = WelcomeDestination) {
        setupDestinations()
        composable<WelcomeDestination> {
            val viewModel: OnboardingViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            WelcomeScreen(
                onContinue = { viewModel.completeOnboarding(onSaved = onFinished) },
                onExploreSetup = {
                    navController.navigate(SetupDestination) { launchSingleTop = true }
                },
                state = state
            )
        }
        composable<SetupDestination> {
            val viewModel: OnboardingViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            fun hasCameraAccess() = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
            var cameraGranted by remember(context) { mutableStateOf(hasCameraAccess()) }
            var cameraDenied by rememberSaveable { mutableStateOf(false) }
            var usageGranted by remember(context) { mutableStateOf(hasUsageAccess(context)) }
            var usageSettingsFailed by rememberSaveable { mutableStateOf(false) }
            val cameraPermission = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                cameraGranted = granted
                cameraDenied = !granted
            }
            val usageSettings = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { usageGranted = hasUsageAccess(context) }
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                cameraGranted = hasCameraAccess()
                usageGranted = hasUsageAccess(context)
            }
            SetupScreen(
                onContinue = { viewModel.completeOnboarding(onSaved = onFinished) },
                onBack = { navController.popBackStack() },
                state = state,
                cameraGranted = cameraGranted,
                cameraDenied = cameraDenied,
                usageGranted = usageGranted,
                usageSettingsFailed = usageSettingsFailed,
                onAllowCamera = { cameraPermission.launch(Manifest.permission.CAMERA) },
                onUsageSettings = {
                    try {
                        usageSettings.launch(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        usageSettingsFailed = false
                    } catch (_: ActivityNotFoundException) {
                        usageSettingsFailed = true
                    } catch (_: SecurityException) {
                        usageSettingsFailed = true
                    }
                },
                onFirewallSetup = onFirewallSetup,
                onAppLockSetup = onAppLockSetup
            )
        }
    }
}

private fun hasUsageAccess(context: Context): Boolean {
    val operations = context.getSystemService(AppOpsManager::class.java) ?: return false
    return try {
        operations.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        ) ==
            AppOpsManager.MODE_ALLOWED
    } catch (_: SecurityException) {
        false
    }
}
