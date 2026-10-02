package com.securex.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.securex.feature.analyze.analyzeScreen
import com.securex.feature.awareness.awarenessScreen
import com.securex.feature.awareness.navigateToAwareness
import com.securex.feature.home.HomeDestination
import com.securex.feature.onboarding.navigation.OnboardingGraph
import com.securex.feature.onboarding.navigation.onboardingSection
import com.securex.feature.home.homeScreen
import com.securex.feature.permissioninspector.navigateToPermissionInspector
import com.securex.feature.permissioninspector.permissionInspectorScreen
import com.securex.feature.securityscore.navigateToSecurityScore
import com.securex.feature.securityscore.securityScoreScreen
import com.securex.feature.settings.navigation.settingsSection
import com.securex.feature.smsscanner.navigateToSmsScanner
import com.securex.feature.smsscanner.smsScannerScreen
import com.securex.feature.urlscanner.navigation.navigateToUrlScanner
import com.securex.feature.urlscanner.navigation.urlScannerScreen
import com.securex.feature.wifianalyzer.navigateToWifiAnalyzer
import com.securex.feature.wifianalyzer.wifiAnalyzerScreen

/** Brand-kit motion: about 240 ms, ease-out by default. */
private const val TRANSITION_MS = 240

/**
 * The app's navigation graph: every screen and how screens connect.
 *
 * Features never navigate to each other directly (Phase 0, D-11). They only expose callbacks
 * like `onOpenUrlScanner`, and this file, in the app shell, decides where each one goes.
 */
@Composable
fun SecureXNavHost(
    navController: NavHostController,
    startWithOnboarding: Boolean,
    modifier: Modifier = Modifier,
) {
    val back: () -> Unit = { navController.popBackStack() }

    NavHost(
        navController = navController,
        startDestination = if (startWithOnboarding) OnboardingGraph else HomeDestination,
        modifier = modifier,
        enterTransition = { fadeIn(tween(TRANSITION_MS)) },
        exitTransition = { fadeOut(tween(TRANSITION_MS)) },
    ) {
        onboardingSection(
            navController = navController,
            // Finishing onboarding removes it from history, so Back never returns to it.
            onFinished = {
                navController.navigate(HomeDestination) { popUpTo<OnboardingGraph> { inclusive = true } }
            },
        )
        homeScreen(
            onOpenSecurityScore = navController::navigateToSecurityScore,
            onOpenPermissions = navController::navigateToPermissionInspector,
            onOpenNetwork = navController::navigateToWifiAnalyzer,
            onOpenUrlScanner = navController::navigateToUrlScanner,
            onOpenAwareness = navController::navigateToAwareness,
        )
        analyzeScreen(
            onOpenUrlScanner = navController::navigateToUrlScanner,
            onOpenSmsScanner = navController::navigateToSmsScanner,
            onOpenNetwork = navController::navigateToWifiAnalyzer,
            onOpenPermissions = navController::navigateToPermissionInspector,
        )
        settingsSection(navController)

        urlScannerScreen(onBack = back)
        smsScannerScreen(onBack = back)
        wifiAnalyzerScreen(onBack = back)
        permissionInspectorScreen(onBack = back)
        securityScoreScreen(onBack = back)
        awarenessScreen(onBack = back)
    }
}
