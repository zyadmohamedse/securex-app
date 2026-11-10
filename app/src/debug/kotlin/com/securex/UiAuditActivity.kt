package com.securex
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.feature.analyze.AnalyzeDestination
import com.securex.feature.analyze.DeviceDestination
import com.securex.feature.home.HomeDestination
import com.securex.feature.onboarding.navigation.OnboardingGraph
import com.securex.feature.permissioninspector.PermissionInspectorDestination
import com.securex.feature.securityscore.ActionsDestination
import com.securex.feature.settings.navigation.SettingsDestination
import com.securex.feature.smsscanner.SmsScannerDestination
import com.securex.feature.urlscanner.navigation.UrlScannerDestination
import com.securex.feature.wifianalyzer.WifiAnalyzerDestination
import com.securex.ui.SecureXNavigationShell
import java.util.Locale

/** Nonexported, debug-only gallery. Does not bind Hilt, read repositories or request camera. */
class UiAuditActivity : ComponentActivity() {
    private val screen = mutableStateOf("home")
    private var mode = "ar-light"
    override fun onCreate(savedInstanceState: Bundle?) {
        mode = intent.getStringExtra("auditConfig") ?: "ar-light"
        require(mode in configurations)
        super.onCreate(savedInstanceState)
        requestedOrientation =
            if (mode.contains(
                    "landscape"
                )
            ) {
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        enableEdgeToEdge()
        setContent {
            val configuration = Configuration(resources.configuration).apply {
                setLocale(Locale.forLanguageTag(mode.substringBefore('-')))
            }
            val localized = createConfigurationContext(configuration)
            CompositionLocalProvider(
                LocalContext provides localized,
                LocalConfiguration provides configuration,
                LocalLayoutDirection provides
                    if (mode.startsWith("ar")) LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalDensity provides
                    Density(
                        resources.displayMetrics.density,
                        if (mode.contains("large")) 2f else 1f
                    )
            ) {
                SecureXTheme(darkTheme = mode.contains("dark")) {
                    Box(
                        if (mode.contains(
                                "narrow"
                            )
                        ) {
                            Modifier.width(320.dp)
                        } else {
                            Modifier.fillMaxSize()
                        }
                    ) {
                        key(screen.value) { Gallery(screen.value) }
                    }
                }
            }
        }
    }
    fun show(name: String) {
        require(name in screens)
        screen.value = name
    }
    companion object {
        val configurations =
            listOf(
                "ar-light",
                "ar-dark",
                "en-light",
                "en-dark",
                "ar-dark-large",
                "en-light-large",
                "ar-light-narrow",
                "en-dark-narrow",
                "ar-dark-landscape",
                "en-light-landscape"
            )
        val screens =
            listOf(
                "home",
                "app-lock-apps",
                "app-lock-pattern",
                "app-lock-pattern-error",
                "app-lock-pin-error",
                "app-lock-reset",
                "app-lock-recovery",
                "home-loading",
                "home-error",
                "device",
                "device-populated",
                "content",
                "network",
                "network-loading",
                "network-error",
                "network-settings-error",
                "actions",
                "actions-finding",
                "actions-error",
                "assessment",
                "assessment-finding",
                "issue",
                "timeline",
                "timeline-error",
                "apps",
                "apps-list",
                "apps-loading",
                "apps-error",
                "url",
                "url-input",
                "url-loading",
                "url-error",
                "url-result",
                "sms",
                "sms-loading",
                "sms-error",
                "sms-result",
                "qr-permission",
                "qr-error",
                "settings",
                "settings-error",
                "language",
                "appearance",
                "history",
                "history-list",
                "data",
                "data-on",
                "url-phishing-result",
                "url-no-risk-result",
                "data-error",
                "data-busy",
                "data-confirm",
                "privacy",
                "capabilities",
                "about",
                "awareness",
                "welcome",
                "setup",
                "setup-error"
            )
    }
}

@Composable internal fun Gallery(name: String) {
    if (name.startsWith("app-lock-")) {
        AppLockRepairFixture(name)
        return
    }
    val nav = rememberNavController()
    val destination: Any = when {
        name.startsWith("home") -> HomeDestination
        name.startsWith("device") -> DeviceDestination
        name.startsWith("apps") -> PermissionInspectorDestination
        name == "content" -> AnalyzeDestination
        name.startsWith("network") -> WifiAnalyzerDestination
        name.startsWith("actions") -> ActionsDestination
        name.startsWith("url") || name.startsWith("qr") -> UrlScannerDestination()
        name.startsWith("sms") -> SmsScannerDestination
        name == "welcome" || name.startsWith("setup") -> OnboardingGraph
        else -> SettingsDestination
    }
    SecureXNavigationShell(nav) { modifier ->
        NavHost(navController = nav, startDestination = destination, modifier = modifier) {
            composable<HomeDestination> { RenderFixture(name) }
            composable<DeviceDestination> { RenderFixture(name) }
            composable<PermissionInspectorDestination> {
                RenderFixture(name)
            }
            composable<AnalyzeDestination> { RenderFixture(name) }
            composable<WifiAnalyzerDestination> { RenderFixture(name) }
            composable<ActionsDestination> { RenderFixture(name) }
            composable<UrlScannerDestination> { RenderFixture(name) }
            composable<SmsScannerDestination> { RenderFixture(name) }
            composable<OnboardingGraph> { RenderFixture(name) }
            composable<SettingsDestination> { RenderFixture(name) }
        }
    }
}

@Composable private fun RenderFixture(name: String) {
    when {
        name.startsWith("home") -> com.securex.feature.home.RenderHomeAudit(name)

        name == "device-populated" -> RepairDeviceFixture()

        name == "device" -> com.securex.feature.analyze.RenderAnalyzeAudit(name)

        name == "content" || name.startsWith("url") || name.startsWith("qr") ||
            name.startsWith("sms") -> {
            androidx.compose.runtime.CompositionLocalProvider(
                com.securex.core.designsystem.component.LocalSecureXWorkspaceHeader provides {
                    com.securex.ui.ContentWorkspaceHeader(
                        if (name.startsWith("sms")) {
                            2
                        } else if (name.startsWith("qr")) {
                            1
                        } else {
                            0
                        },
                        {}
                    )
                }
            ) {
                if (name.startsWith("sms")) {
                    com.securex.feature.smsscanner.RenderSmsscannerAudit(name)
                } else {
                    com.securex.feature.urlscanner.RenderUrlscannerAudit(
                        if (name ==
                            "content"
                        ) {
                            "url"
                        } else {
                            name
                        }
                    )
                }
            }
        }

        name.startsWith("network") -> com.securex.feature.wifianalyzer.RenderWifianalyzerAudit(name)

        name.startsWith("actions") || name.startsWith("assessment") || name == "issue" ||
            name.startsWith(
                "timeline"
            ) -> com.securex.feature.securityscore.RenderSecurityscoreAudit(name)

        name.startsWith(
            "apps"
        ) -> com.securex.feature.permissioninspector.RenderPermissioninspectorAudit(name)

        name.startsWith(
            "url"
        ) || name.startsWith("qr") -> com.securex.feature.urlscanner.RenderUrlscannerAudit(name)

        name.startsWith("sms") -> com.securex.feature.smsscanner.RenderSmsscannerAudit(name)

        name == "welcome" || name.startsWith(
            "setup"
        ) -> com.securex.feature.onboarding.RenderOnboardingAudit(name)

        name == "awareness" -> com.securex.feature.awareness.RenderAwarenessAudit(name)

        else -> com.securex.feature.settings.RenderSettingsAudit(name, reviewContent = {
            com.securex.feature.securityscore.RenderInlineReviewAudit()
        })
    }
}
