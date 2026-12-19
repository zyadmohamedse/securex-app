package com.securex.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.securex.core.designsystem.component.secureXDetailOffset
import com.securex.core.designsystem.component.secureXPageEnter
import com.securex.core.designsystem.component.secureXPageExit
import com.securex.core.domain.health.HealthPresentationCategory
import com.securex.core.model.health.HealthAction
import com.securex.feature.analyze.ContentOtherTools
import com.securex.feature.analyze.DeviceAdditionalDestination
import com.securex.feature.analyze.DeviceDestination
import com.securex.feature.analyze.apk.ApkInspectionRoute
import com.securex.feature.analyze.deviceAdditionalScreen
import com.securex.feature.analyze.deviceScreen
import com.securex.feature.awareness.awarenessScreen
import com.securex.feature.awareness.navigateToAwareness
import com.securex.feature.home.HomeDestination
import com.securex.feature.home.homeScreen
import com.securex.feature.onboarding.navigation.OnboardingGraph
import com.securex.feature.onboarding.navigation.onboardingSection
import com.securex.feature.permissioninspector.ScanAccessReview
import com.securex.feature.permissioninspector.navigateToPermissionInspector
import com.securex.feature.permissioninspector.permissionInspectorScreen
import com.securex.feature.securityscore.DeviceAssessmentDestination
import com.securex.feature.securityscore.HealthTimelineDestination
import com.securex.feature.securityscore.IssueDetailDestination
import com.securex.feature.securityscore.SecurityScoreDestination
import com.securex.feature.securityscore.actionCenterScreen
import com.securex.feature.securityscore.deviceAssessmentScreen
import com.securex.feature.securityscore.healthTimelineScreen
import com.securex.feature.securityscore.issueDetailScreen
import com.securex.feature.securityscore.navigateToDeviceProtection
import com.securex.feature.securityscore.navigateToIssueDetail
import com.securex.feature.securityscore.navigateToSecurityScore
import com.securex.feature.securityscore.securityScoreScreen
import com.securex.feature.settings.navigation.settingsSection
import com.securex.feature.smsscanner.SharedSmsInput
import com.securex.feature.smsscanner.navigateToSmsScanner
import com.securex.feature.smsscanner.smsScannerScreen
import com.securex.feature.urlscanner.SharedUrlInput
import com.securex.feature.urlscanner.navigation.navigateToQrScanner
import com.securex.feature.urlscanner.navigation.navigateToUrlScanner
import com.securex.feature.urlscanner.navigation.urlScannerScreen
import com.securex.feature.wifianalyzer.wifiAnalyzerScreen
import com.securex.share.SharedAnalysisInput
import com.securex.share.SharedAnalysisKind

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
    onNetworkFocusChanged: (Boolean) -> Unit = {},
    onContentFocusChanged: (Boolean) -> Unit = {}
) {
    val back: () -> Unit = { navController.popBackStack() }
    val context = LocalContext.current
    val reviewTools: @Composable () -> Unit = {
        ScanAccessReview(
            onApps = navController::navigateToPermissionInspector,
            onReview = { review -> navController.navigate(review) { launchSingleTop = true } }
        )
    }
    // Single-use handoff. Never put a link in route arguments or saved instance state.
    val draft = remember { mutableStateOf<SharedUrlInput?>(null) }
    val messageLink = draft.value
    val detailOffset = secureXDetailOffset()
    val openAppLock: () -> Unit = {
        context.startActivity(
            android.content.Intent(context, com.securex.applock.AppLockActivity::class.java)
        )
    }
    val openUrl: () -> Unit = {
        navController.navigateToTopLevel(TopLevelDestination.CONTENT)
        navController.navigateToUrlScanner()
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
        modifier = modifier.clipToBounds(),
        enterTransition = {
            secureXPageEnter(if (targetState.destination.isWorkspace()) 0 else detailOffset)
        },
        exitTransition = {
            secureXPageExit(if (targetState.destination.isWorkspace()) 0 else detailOffset)
        },
        popEnterTransition = {
            secureXPageEnter(if (initialState.destination.isWorkspace()) 0 else -detailOffset)
        },
        popExitTransition = {
            secureXPageExit(if (initialState.destination.isWorkspace()) 0 else -detailOffset)
        }
    ) {
        onboardingSection(
            navController = navController,
            // Finishing onboarding removes it from history, so Back never returns to it.
            onFinished = { finishIntroduction(navController) },
            onFirewallSetup = {
                navController.navigate(FirstRunNetworkDestination) {
                    launchSingleTop =
                        true
                }
            },
            onAppLockSetup = openAppLock
        ) {
            wifiAnalyzerScreen(
                onBack = back,
                onIssue = {
                    navController.navigateToIssueDetail(it, HealthPresentationCategory.NETWORK)
                },
                onSettings = { openWifiSettings(context) },
                onNetworkSettings = { openPrivateDnsSetup(context) },
                route = FirstRunNetworkDestination::class
            )
        }
        homeScreen(
            onOpenSecurityScore = navController::navigateToSecurityScore,
            onOpenFinding = { navController.navigateToIssueDetail(it) },
            onOpenPermissions = {
                navController.navigateToTopLevel(TopLevelDestination.DEVICE)
                navController.navigateToPermissionInspector()
            },
            onOpenNetwork = { navController.navigateToTopLevel(TopLevelDestination.NETWORK) },
            onOpenUrlScanner = openUrl,
            onOpenAwareness = navController::navigateToAwareness,
            onOpenQrScanner = openQr,
            onOpenSmsScanner = openSms,
            onOpenDevice = { navController.navigateToTopLevel(TopLevelDestination.DEVICE) },
            onOpenContent = { navController.navigateToTopLevel(TopLevelDestination.CONTENT) },
            onOpenApk = {
                navController.navigateToTopLevel(TopLevelDestination.CONTENT)
                navController.navigate(ApkCheckDestination) { launchSingleTop = true }
            },
            onOpenTimeline = { navController.navigate(HealthTimelineDestination) }
        )
        deviceScreen(
            refreshContent = {
                com.securex.feature.securityscore.DeviceRefreshControl(
                    onDetails = navController::navigateToDeviceProtection,
                    onIssue = {
                        navController.navigateToIssueDetail(
                            it,
                            HealthPresentationCategory.DEVICE
                        )
                    },
                    onAssessment = {
                        navController.navigate(DeviceAssessmentDestination) {
                            launchSingleTop = true
                        }
                    }
                )
            },
            onPermissions = navController::navigateToPermissionInspector,
            onSpecial = {
                navController.navigate(
                    com.securex.feature.permissioninspector.SpecialAccessDestination
                )
            },
            permissionIcons = { com.securex.feature.permissioninspector.DevicePermissionIcons() },
            permissionCaption = { com.securex.feature.securityscore.DevicePermissionCaption() },
            onAdditional = { navController.navigate(DeviceAdditionalDestination) },
            onFindings = {
                navController.navigate(com.securex.feature.securityscore.ActionsDestination)
            },
            onGuide = navController::navigateToAwareness,
            lockContent = {
                com.securex.applock.DeviceAppLockCard(openAppLock)
            }
        )
        deviceAssessmentScreen(
            assessmentOwner = { navController.getBackStackEntry(DeviceDestination) },
            onBack = back,
            onIssue = { navController.navigateToIssueDetail(it) },
            onProtection = navController::navigateToDeviceProtection
        )
        deviceAdditionalScreen(onBack = back)
        composable<com.securex.feature.analyze.AnalyzeDestination> {
            com.securex.feature.urlscanner.UrlScannerRoute(
                onBack = back,
                onSelectQr = navController::navigateToQrScanner,
                otherChecks = {
                    ContentOtherTools(
                        onOpenSms = navController::navigateToSmsScanner,
                        onOpenQr = navController::navigateToQrScanner,
                        onGuide = navController::navigateToAwareness,
                        onOpenApk = {
                            navController.navigate(ApkCheckDestination) {
                                launchSingleTop =
                                    true
                            }
                        }
                    )
                },
                onFocusChanged = onContentFocusChanged
            )
        }
        composable<ApkCheckDestination> { ApkInspectionRoute(onBack = back) }
        actionCenterScreen(
            reviewTools = reviewTools,
            onBack = back,
            onIssue = navController::navigateToIssueDetail,
            onAssessment = navController::navigateToSecurityScore,
            onContent = { navController.navigateToTopLevel(TopLevelDestination.CONTENT) },
            onTimeline = { navController.navigate(HealthTimelineDestination) }
        )
        healthTimelineScreen(onBack = back)
        settingsSection(
            navController = navController,
            onOpenTimeline = { navController.navigate(HealthTimelineDestination) },
            onCamera = navController::navigateToQrScanner,
            onApps = navController::navigateToPermissionInspector,
            onNetwork = { navController.navigateToTopLevel(TopLevelDestination.NETWORK) },
            onAppLock = openAppLock,
            onReplayIntroduction = {
                navController.navigate(OnboardingGraph) {
                    launchSingleTop =
                        true
                }
            }
        )

        urlScannerScreen(
            onBack = back,
            sharedInput = sharedInput?.takeIf {
                it.kind ==
                    SharedAnalysisKind.URL
            }
                ?.let { SharedUrlInput(it.id, it.text) } ?: messageLink,
            onShareConsumed = {
                draft.value = null
                if (sharedInput?.kind == SharedAnalysisKind.URL) onShareConsumed()
            }
        )
        smsScannerScreen(
            onBack = back,
            onReviewLink = { url ->
                if (draft.value == null && sharedInput == null) {
                    draft.value = SharedUrlInput(-1L, url)
                    navController.navigateToUrlScanner()
                }
            },
            sharedInput = sharedInput?.takeIf {
                it.kind ==
                    SharedAnalysisKind.SMS
            }
                ?.let { SharedSmsInput(it.id, it.text) },
            onShareConsumed = onShareConsumed
        )
        wifiAnalyzerScreen(
            onBack = null,
            onIssue = {
                navController.navigateToIssueDetail(it, HealthPresentationCategory.NETWORK)
            },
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
            onManualCheck = { openManualCheck(context, it) },
            reviewTools = reviewTools,
            onBack = back,
            onIssue = navController::navigateToIssueDetail
        )
        issueDetailScreen(
            onBack = back,
            onAction = {
                if (it == HealthAction.DEVELOPER_SETTINGS) {
                    openDeveloperOptions(context)
                } else {
                    openHealthSettings(context, it)
                }
            },
            onNext = navController::showNextFinding,
            onResults = navController::showScanResults,
            onAll = {
                navController.navigate(com.securex.feature.securityscore.ActionsDestination) {
                    popUpTo<IssueDetailDestination> { inclusive = true }
                }
            }
        )
        awarenessScreen(onBack = back)
    }
}

internal fun NavHostController.showScanResults() {
    if (previousBackStackEntry?.destination?.hasRoute<SecurityScoreDestination>() == true &&
        previousBackStackEntry?.toRoute<SecurityScoreDestination>()?.deviceProtectionOnly == false
    ) {
        popBackStack()
    } else {
        navigate(SecurityScoreDestination()) {
            popUpTo<IssueDetailDestination> { inclusive = true }
        }
    }
}

internal fun NavHostController.showNextFinding(id: String, category: HealthPresentationCategory?) {
    navigate(IssueDetailDestination(id, category?.name)) {
        popUpTo<IssueDetailDestination> { inclusive = true }
    }
}

private fun NavDestination.isWorkspace(): Boolean =
    TopLevelDestination.visible.any { hasRoute(it.route::class) }
