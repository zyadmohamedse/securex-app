package com.securex.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.securex.SharedAnalysisInput
import com.securex.SharedAnalysisKind
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.model.health.HealthAction
import com.securex.feature.analyze.DeviceAdditionalDestination
import com.securex.feature.analyze.apk.ApkInspectionRoute
import com.securex.feature.analyze.deviceAdditionalScreen
import com.securex.feature.analyze.deviceScreen
import com.securex.feature.awareness.awarenessScreen
import com.securex.feature.awareness.navigateToAwareness
import com.securex.feature.home.HomeDestination
import com.securex.feature.home.homeScreen
import com.securex.feature.onboarding.navigation.OnboardingGraph
import com.securex.feature.onboarding.navigation.onboardingSection
import com.securex.feature.permissioninspector.navigateToPermissionInspector
import com.securex.feature.permissioninspector.permissionInspectorScreen
import com.securex.feature.securityscore.HealthTimelineDestination
import com.securex.feature.securityscore.actionCenterScreen
import com.securex.feature.securityscore.healthTimelineScreen
import com.securex.feature.securityscore.issueDetailScreen
import com.securex.feature.securityscore.navigateToDeviceProtection
import com.securex.feature.securityscore.navigateToIssueDetail
import com.securex.feature.securityscore.navigateToSecurityScore
import com.securex.feature.securityscore.securityScoreScreen
import com.securex.feature.settings.navigation.SettingsDestination
import com.securex.feature.settings.navigation.settingsSection
import com.securex.feature.smsscanner.SharedSmsInput
import com.securex.feature.smsscanner.navigateToSmsScanner
import com.securex.feature.smsscanner.smsScannerScreen
import com.securex.feature.urlscanner.SharedUrlInput
import com.securex.feature.urlscanner.navigation.navigateToQrScanner
import com.securex.feature.urlscanner.navigation.navigateToUrlScanner
import com.securex.feature.urlscanner.navigation.urlScannerScreen
import com.securex.feature.wifianalyzer.wifiAnalyzerScreen
import com.securex.feature.analyze.R as AnalyzeR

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
    sharedInput: SharedAnalysisInput? = null,
    onShareConsumed: () -> Unit = {},
    onNetworkFocusChanged: (Boolean) -> Unit = {}
) {
    val back: () -> Unit = { navController.popBackStack() }
    val context = LocalContext.current
    val openUrl: () -> Unit = {
        navController.navigateToTopLevel(TopLevelDestination.CONTENT)
    }
    val openQr: () -> Unit = {
        navController.navigateToTopLevel(TopLevelDestination.CONTENT)
        navController.navigateToQrScanner()
    }
    val openSms: () -> Unit = {
        navController.navigateToTopLevel(TopLevelDestination.CONTENT)
        navController.navigateToSmsScanner()
    }

    NavHost(
        navController = navController,
        startDestination = if (startWithOnboarding) OnboardingGraph else HomeDestination,
        modifier = modifier,
        enterTransition = { fadeIn(tween(TRANSITION_MS)) },
        exitTransition = { fadeOut(tween(TRANSITION_MS)) }
    ) {
        onboardingSection(
            navController = navController,
            // Finishing onboarding removes it from history, so Back never returns to it.
            onFinished = { finishIntroduction(navController) }
        )
        homeScreen(
            onOpenSecurityScore = navController::navigateToSecurityScore,
            onOpenPermissions = {
                navController.navigateToTopLevel(TopLevelDestination.DEVICE)
                navController.navigateToPermissionInspector()
            },
            onOpenNetwork = { navController.navigateToTopLevel(TopLevelDestination.NETWORK) },
            onOpenUrlScanner = openUrl,
            onOpenAwareness = navController::navigateToAwareness,
            onOpenQrScanner = openQr,
            onOpenSmsScanner = openSms,
            onOpenActions = { navController.navigate(SettingsDestination) { launchSingleTop = true } },
            onOpenSettings = {
                navController.navigate(SettingsDestination) { launchSingleTop = true }
            },
            onOpenDevice = { navController.navigateToTopLevel(TopLevelDestination.DEVICE) }
        )
        deviceScreen(
            refreshContent = {
                com.securex.feature.securityscore.DeviceRefreshControl(
                    onDetails = navController::navigateToDeviceProtection
                )
            },
            onPermissions = navController::navigateToPermissionInspector,
            permissionIcons = { com.securex.feature.permissioninspector.DevicePermissionIcons() },
            permissionCaption = { com.securex.feature.securityscore.DevicePermissionCaption() },
            onAdditional = { navController.navigate(DeviceAdditionalDestination) },
            lockContent = {
                com.securex.applock.DeviceAppLockCard {
                    context.startActivity(
                        android.content.Intent(context, com.securex.applock.AppLockActivity::class.java)
                    )
                }
            }
        )
        deviceAdditionalScreen(onBack = back)
        composable<com.securex.feature.analyze.AnalyzeDestination> {
            com.securex.feature.urlscanner.UrlScannerRoute(
                onBack = back,
                onSelectQr = openQr,
                otherCheck = {
                    SecureXNavRow(
                        SecureXIcons.Apps,
                        stringResource(AnalyzeR.string.apk_check_title),
                        supporting = stringResource(AnalyzeR.string.apk_entry_body),
                        onClick = { navController.navigate(ApkCheckDestination) { launchSingleTop = true } }
                    )
                }
            )
        }
        composable<ApkCheckDestination> { ApkInspectionRoute(onBack = back) }
        actionCenterScreen(
            onBack = back,
            onIssue = navController::navigateToIssueDetail,
            onAssessment = navController::navigateToSecurityScore,
            onContent = { navController.navigateToTopLevel(TopLevelDestination.CONTENT) },
            onTimeline = { navController.navigate(HealthTimelineDestination) },
            onAction = { openHealthSettings(context, it) }
        )
        healthTimelineScreen(onBack = back)
        settingsSection(
            navController = navController,
            timelineContent = { com.securex.feature.securityscore.InlineHealthTimeline() },
            onReplayIntroduction = {
                navController.navigate(OnboardingGraph) {
                    launchSingleTop =
                        true
                }
            },
            onOpenActions = {
                navController.navigate(com.securex.feature.securityscore.ActionsDestination)
            },
            reviewContent = {
                com.securex.feature.securityscore.ActionCenterPanel(
                    navController::navigateToIssueDetail,
                    navController::navigateToSecurityScore,
                    { navController.navigateToTopLevel(TopLevelDestination.CONTENT) },
                    { navController.navigate(HealthTimelineDestination) },
                    { openHealthSettings(context, it) }
                )
            }
        )

        urlScannerScreen(
            onBack = back,
            onSelectQr = openQr,
            onSelectLink = openUrl,
            sharedInput = sharedInput?.takeIf {
                it.kind ==
                    SharedAnalysisKind.URL
            }
                ?.let { SharedUrlInput(it.id, it.text) },
            onShareConsumed = onShareConsumed
        )
        smsScannerScreen(
            onBack = back,
            sharedInput = sharedInput?.takeIf {
                it.kind ==
                    SharedAnalysisKind.SMS
            }
                ?.let { SharedSmsInput(it.id, it.text) },
            onShareConsumed = onShareConsumed
        )
        wifiAnalyzerScreen(
            onBack = null,
            onIssue = navController::navigateToIssueDetail,
            onSettings = { openWifiSettings(context) },
            onFocusChanged = onNetworkFocusChanged,
            onNetworkSettings = { openPrivateDnsSetup(context) }
        )
        permissionInspectorScreen(
            onBack = back,
            onAppSettings = { openInspectedAppSettings(context, it) },
            onSpecialSettings = { openSpecialAccessSettings(context, it) }
        )
        securityScoreScreen(
            onBack = back,
            onIssue = navController::navigateToIssueDetail,
            onAction = { openHealthSettings(context, it) }
        )
        issueDetailScreen(
            onBack = back,
            onAction = { openHealthSettings(context, it) },
            onApplications = navController::navigateToPermissionInspector
        )
        awarenessScreen(onBack = back)
    }
}
