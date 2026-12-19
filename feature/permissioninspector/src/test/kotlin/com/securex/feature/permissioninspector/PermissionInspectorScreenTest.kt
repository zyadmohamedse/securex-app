package com.securex.feature.permissioninspector

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.AppInspection
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.PermissionCluster
import com.securex.core.model.SpecialAccess
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en", application = android.app.Application::class)
class PermissionInspectorScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun scanReviewSeparatesGrantsFromDeclarationsAndHandlesLostSession() {
        val app = InspectedApp(
            packageName = "example.notes",
            grantedClusters = setOf(PermissionCluster.MICROPHONE),
            declaredSpecialAccess = setOf(SpecialAccess.OVERLAY),
            installSource = InstallSourceStatus.UNKNOWN,
            requestedClusters = setOf(PermissionCluster.CAMERA),
            unknownGrantClusters = setOf(PermissionCluster.LOCATION)
        )
        val report = mutableStateOf<AppInspection?>(AppInspection(listOf(app), true))
        val opened = mutableListOf<AccessReviewDestination>()
        var apps = 0
        compose.setContent {
            SecureXTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    AccessReviewContent(report.value, { apps++ }) { opened += it }
                }
            }
        }
        compose.onNodeWithText("Partial app list", substring = true).assertExists()
        compose.onNodeWithText("Camera").assertDoesNotExist()
        compose.onNodeWithText("Location").assertDoesNotExist()
        compose.onNodeWithText("Active special access").assertDoesNotExist()
        compose.onNodeWithText("Microphone").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(listOf(AccessReviewDestination("MICROPHONE")), opened)
            val active = app.copy(
                reportedEnabledSpecialAccess = setOf(SpecialAccess.DEVICE_ADMIN),
                grantedClusters = PermissionCluster.entries.toSet()
            )
            report.value = AppInspection(listOf(active), false)
        }
        compose.onNodeWithText("Active special access").performScrollTo().performClick()
        compose.onNodeWithText("Show all granted permissions").performScrollTo().performClick()
        compose.onNodeWithText("Location").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(AccessReviewDestination(), opened[1])
            assertEquals(AccessReviewDestination("LOCATION"), opened[2])
            report.value = null
        }
        compose.onNodeWithText("Microphone").assertDoesNotExist()
        compose.onNodeWithText("Review by app").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, apps) }
    }

    @Test fun savedOverviewIsExplicitAndDisabledWhileAnotherAssessmentRuns() {
        val assessment = mutableStateOf(
            com.securex.core.ui.health.HealthUiState(loading = false)
        )
        var updates = 0
        compose.setContent {
            SecureXTheme {
                PermissionInspectorScreen(
                    InspectorUiState(report = AppInspection(emptyList(), false)),
                    false,
                    {},
                    {},
                    {},
                    {},
                    assessment = assessment.value,
                    onUpdateOverview = { updates++ }
                )
            }
        }
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Update phone overview"))
        compose.onNodeWithText("Update phone overview").performClick()
        compose.runOnIdle {
            assertEquals(1, updates)
            assessment.value = assessment.value.copy(busy = true)
        }
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Updating phone overview"))
        compose.onNodeWithText("Updating phone overview").assertIsNotEnabled()
    }

    @Test fun boundedInventoriesSearchAndManageGoDirectlyToTheSelectedApp() {
        val state = mutableStateOf(InspectorUiState(report = AppInspection(emptyList(), false)))
        var selected: String? = null
        compose.setContent {
            SecureXTheme {
                PermissionInspectorScreen(
                    state.value,
                    false,
                    {},
                    {},
                    { selected = it },
                    {},
                    onSelect = { packageName ->
                        state.value =
                            state.value.copy(selectedPackage = packageName)
                    }
                )
            }
        }
        for (count in listOf(50, 200)) {
            val apps =
                List(count) { index ->
                    InspectedApp(
                        "example.synthetic$index",
                        setOf(PermissionCluster.CAMERA),
                        emptySet(),
                        InstallSourceStatus.UNKNOWN,
                        displayName = "Synthetic $index"
                    )
                }
            val label = "Synthetic ${count - 1}"
            compose.runOnIdle {
                state.value =
                    InspectorUiState(report = AppInspection(apps, false), query = label)
            }
            val row = hasText(label) and hasClickAction() and !hasSetTextAction()
            compose.onNode(hasScrollAction()).performScrollToNode(row)
            compose.onNode(row).performClick()
            compose.onNodeWithText("Open $label settings").performClick()
            compose.onNodeWithText(apps.last().packageName, substring = true).assertDoesNotExist()
            compose.runOnIdle { assertEquals(apps.last().packageName, selected) }
        }
    }

    @Test fun nestedPermissionShowsCompactScopeWithoutTheTechnicalPackageName() {
        val app = InspectedApp(
            packageName = "example.reader",
            grantedClusters = setOf(PermissionCluster.CAMERA),
            declaredSpecialAccess = emptySet(),
            installSource = InstallSourceStatus.UNKNOWN,
            displayName = "Reader"
        )
        compose.setContent {
            SecureXTheme {
                PermissionInspectorScreen(
                    InspectorUiState(
                        report = AppInspection(listOf(app), true),
                        selectedPackage = app.packageName,
                        focusedCluster = PermissionCluster.CAMERA
                    ),
                    false,
                    {},
                    {},
                    {},
                    {}
                )
            }
        }
        compose.onNodeWithText("Visible apps only · partial coverage").assertExists()
        compose.onNodeWithText("Reader").assertExists()
        compose.onNodeWithText(
            "Some visible apps could not be read",
            substring = true
        ).assertDoesNotExist()
        compose.onNodeWithText("\u2066example.reader\u2069").assertDoesNotExist()
    }

    @Test fun emptyObservationIsDistinctFromAFilteredList() {
        compose.setContent {
            SecureXTheme {
                PermissionInspectorScreen(
                    InspectorUiState(report = AppInspection(emptyList(), false)),
                    false,
                    {},
                    {},
                    {},
                    {}
                )
            }
        }
        compose.onNode(hasScrollAction()).performScrollToNode(
            hasText("No readable launcher apps observed.", substring = true)
        )
        compose.onNodeWithText(
            "No readable launcher apps observed.",
            substring = true
        ).assertExists()
    }

    @Test fun specialAccessShowsReportedAccessAndKeepsOrdinaryAppsInAll() {
        val ordinary = InspectedApp(
            packageName = "example.notes",
            grantedClusters = setOf(PermissionCluster.MICROPHONE, PermissionCluster.MEDIA),
            declaredSpecialAccess = setOf(SpecialAccess.OVERLAY),
            installSource = InstallSourceStatus.UNKNOWN,
            displayName = "Voice notes"
        )
        val enabled = ordinary.copy(
            packageName = "example.helper",
            displayName = "Notification helper",
            reportedEnabledSpecialAccess = setOf(SpecialAccess.NOTIFICATION_LISTENER)
        )
        val state =
            mutableStateOf(
                InspectorUiState(report = AppInspection(listOf(ordinary, enabled), false))
            )
        compose.setContent {
            SecureXTheme {
                PermissionInspectorScreen(
                    state.value,
                    false,
                    {},
                    {},
                    {},
                    {},
                    onFilter = { state.value = state.value.copy(enabledSpecialAccessOnly = it) }
                )
            }
        }
        val scroll = compose.onNode(hasScrollAction())
        val enabledFilter = hasText("Enabled special access") and hasClickAction()
        scroll.performScrollToNode(hasText("Voice notes"))
        compose.onNodeWithText("Voice notes").assertIsDisplayed()
        compose.onNodeWithText("To review").assertDoesNotExist()
        scroll.performScrollToNode(enabledFilter)
        compose.onNode(enabledFilter).performClick()
        scroll.performScrollToNode(hasText("Notification helper"))
        compose.onNodeWithText("Reported enabled: Notification access").assertExists()
        compose.onNodeWithText("Voice notes").assertDoesNotExist()
    }

    @Test fun busyRefreshCannotRepeatAndSpecialSettingsUsesFixedCategory() {
        var selected: SpecialAccess? = null
        compose.setContent {
            SecureXTheme {
                PermissionInspectorScreen(InspectorUiState(busy = true), false, {}, {}, {}, {
                    selected =
                        it
                })
            }
        }
        compose.onNodeWithText("Inspect visible apps").assertIsDisplayed().assertIsNotEnabled()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Special access"))
        compose.onNodeWithText("Special access").performClick()
        compose.onNodeWithText("Accessibility services").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(SpecialAccess.ACCESSIBILITY, selected) }
    }

    @Test fun reportShowsGrantScopeUnknownInstallerAndAppSettingsAction() {
        var selected: String? = null
        val app = InspectedApp(
            "example.app",
            setOf(PermissionCluster.CAMERA),
            setOf(SpecialAccess.OVERLAY),
            InstallSourceStatus.UNKNOWN,
            reportedEnabledSpecialAccess = setOf(SpecialAccess.ACCESSIBILITY)
        )
        compose.setContent {
            SecureXTheme {
                PermissionInspectorScreen(
                    InspectorUiState(
                        report = AppInspection(listOf(app), true),
                        selectedPackage = app.packageName
                    ),
                    true,
                    {},
                    {},
                    { selected = it },
                    {}
                )
            }
        }
        compose.onNodeWithText("Installation source").performScrollTo().performClick()
        compose.onNodeWithText("\u2066example.app\u2069").assertExists()
        compose.onNodeWithText("Unknown; not a trust verdict", substring = true).assertExists()
        compose.onNodeWithText("Special access").performScrollTo().performClick()
        compose.onNodeWithText("Reported enabled by Android").assertExists()
        compose.onNodeWithText("Accessibility services").assertExists()
        compose.onNodeWithText("Declared capabilities").assertExists()
        compose.onNodeWithText(
            "Open Application settings"
        ).performClick()
        compose.runOnIdle { assertEquals("example.app", selected) }
    }

    @Test fun permissionGroupsOnlyOpenObservedGrantsAndReturnToThatGroup() {
        val access =
            InspectedApp(
                "example.camera",
                setOf(PermissionCluster.CAMERA),
                emptySet(),
                InstallSourceStatus.UNKNOWN,
                displayName = "Photo app"
            )
        val plain =
            InspectedApp(
                "example.plain",
                emptySet(),
                emptySet(),
                InstallSourceStatus.UNKNOWN,
                displayName = "Plain app"
            )
        val state = mutableStateOf(
            InspectorUiState(report = AppInspection(listOf(access, plain), false))
        )
        var settings: String? = null
        compose.setContent {
            SecureXTheme {
                PermissionInspectorScreen(
                    state.value,
                    false,
                    onBack = {
                        state.value =
                            state.value.copy(selectedPackage = null, focusedCluster = null)
                    },
                    onRefresh = {},
                    onAppSettings = { settings = it },
                    onSpecialSettings = {},
                    onOpenGrant = { name, cluster ->
                        state.value = state.value.copy(
                            selectedPackage = name,
                            focusedCluster = cluster,
                            fromGroup = true
                        )
                    }
                )
            }
        }
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Browse by permission"))
        compose.onNodeWithText("Browse by permission").performClick()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Photo app"))
        compose.onNodeWithText("Photo app").assertExists()
        compose.onNodeWithText("Plain app").assertDoesNotExist()
        compose.onNodeWithText("Photo app").performClick()
        compose.onNodeWithText("Camera permission").assertExists()
        compose.runOnIdle { assertEquals(null, settings) }
        compose.onNodeWithText("Open Photo app settings").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(access.packageName, settings) }
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Photo app"))
        compose.onNodeWithText("Browse by permission").assertExists()
    }

    @Test fun busyAppSettingsRowKeepsDisabledButtonSemantics() {
        val app = InspectedApp("example.app", emptySet(), emptySet(), InstallSourceStatus.UNKNOWN)
        compose.setContent { SecureXTheme { InspectorAppRow(app, false, false, {}) } }
        compose.onNodeWithText("Application").assertIsNotEnabled()
    }

    @Test fun cameraGuidanceHasCorrectStepsAndTargetsTheSelectedPackage() {
        val app = InspectedApp(
            "example.reader",
            setOf(PermissionCluster.CAMERA),
            emptySet(),
            InstallSourceStatus.UNKNOWN,
            displayName = "Document reader"
        )
        var selected: String? = null
        compose.setContent {
            SecureXTheme {
                PermissionInspectorScreen(
                    InspectorUiState(
                        report = AppInspection(listOf(app), true),
                        selectedPackage = app.packageName,
                        focusedCluster = PermissionCluster.CAMERA
                    ),
                    false,
                    {},
                    {},
                    { selected = it },
                    {}
                )
            }
        }
        compose.onNodeWithText("Choose Permissions, then Camera.").assertDoesNotExist()
        compose.onNodeWithText("Change permission").performScrollTo().performClick()
        compose.onNodeWithText("Choose Permissions, then Camera.").performScrollTo().assertExists()
        compose.onNodeWithText(
            "Open Document reader settings"
        ).performClick()
        compose.runOnIdle { assertEquals(app.packageName, selected) }
        compose.onNodeWithText("Microphone").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "ar")
    fun arabicDarkLargeTextRefreshIsReachable() {
        var refreshed = 0
        compose.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(1f, fontScale = 2f)
            ) {
                SecureXTheme(darkTheme = true) {
                    PermissionInspectorScreen(InspectorUiState(), false, {
                    }, { refreshed++ }, {}, {})
                }
            }
        }
        compose.onNodeWithText("فحص التطبيقات الظاهرة").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, refreshed) }
    }

    @Test fun permissionCategoriesAreUnassessedBeforeInspection() {
        compose.setContent {
            SecureXTheme { PermissionInspectorScreen(InspectorUiState(), false, {}, {}, {}, {}) }
        }
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Browse by permission"))
        compose.onNodeWithText("Browse by permission").performClick()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Camera"))
        val camera = compose.onNodeWithText("Camera").fetchSemanticsNode()
        assertTrue(camera.config[SemanticsProperties.StateDescription].contains("Not assessed"))
        compose.onNodeWithText("0").assertDoesNotExist()
        compose.onNodeWithText("Camera").performClick()
        compose.onNodeWithText("None observed").assertDoesNotExist()
    }
}
