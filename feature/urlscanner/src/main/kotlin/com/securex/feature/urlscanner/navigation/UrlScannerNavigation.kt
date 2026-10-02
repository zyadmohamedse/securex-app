package com.securex.feature.urlscanner.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.feature.urlscanner.UrlScannerRoute
import kotlinx.serialization.Serializable

/** Type-safe route: the "address" of the URL scanner screen. */
@Serializable
data object UrlScannerDestination

fun NavController.navigateToUrlScanner() = navigate(UrlScannerDestination)

/** Registers the screen in the app's navigation graph. Called by the app module. */
fun NavGraphBuilder.urlScannerScreen(onBack: () -> Unit) {
    composable<UrlScannerDestination> {
        UrlScannerRoute(onBack = onBack)
    }
}
