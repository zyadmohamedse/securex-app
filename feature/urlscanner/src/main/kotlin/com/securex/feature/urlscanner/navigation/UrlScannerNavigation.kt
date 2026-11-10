package com.securex.feature.urlscanner.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.securex.feature.urlscanner.SharedUrlInput
import com.securex.feature.urlscanner.UrlScannerRoute
import kotlinx.serialization.Serializable

/** Type-safe route: the "address" of the URL scanner screen. */
@Serializable
data class UrlScannerDestination(val scanQr: Boolean = false)

fun NavController.navigateToUrlScanner() = navigate(UrlScannerDestination())
fun NavController.navigateToQrScanner() = navigate(UrlScannerDestination(scanQr = true))

/** Registers the screen in the app's navigation graph. Called by the app module. */
fun NavGraphBuilder.urlScannerScreen(
    onBack: () -> Unit,
    sharedInput: SharedUrlInput? = null,
    onShareConsumed: () -> Unit = {},
    onSelectQr: (() -> Unit)? = null,
    onSelectLink: (() -> Unit)? = null
) {
    composable<UrlScannerDestination> { entry ->
        UrlScannerRoute(
            onBack = onBack,
            sharedInput = sharedInput,
            onShareConsumed = onShareConsumed,
            initialQr = entry.toRoute<UrlScannerDestination>().scanQr,
            onSelectQr = onSelectQr,
            onSelectLink = onSelectLink
        )
    }
}
