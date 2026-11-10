package com.securex.feature.permissioninspector

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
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
                PermissionInspectorScreen(state.value, false, {}, {}, { selected = it }, {})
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
            if (count == 50) {
                compose.onNode(hasScrollAction()).performScrollToNode(hasText("Camera"))
                compose.onNodeWithText("Camera").performClick()
            }
            val row = hasText(label) and hasClickAction() and !hasSetTextAction()
            compose.onNode(hasScrollAction()).performScrollToNode(row)
            compose.onNode(row).performClick()
            compose.onNode(hasScrollAction()).performScrollToNode(
                hasText("Open app settings to review permissions")
            )
            compose.onNodeWithText("Open app settings to review permissions").performClick()
            compose.onNodeWithText(apps.last().packageName, substring = true).assertDoesNotExist()
            compose.runOnIdle { assertEquals(apps.last().packageName, selected) }
        }
    }

    @Test fun nestedPermissionKeepsScopePartialReadWarningAndPackageIdentityVisible() {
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
        compose.onNodeWithText(
            "Some visible apps could not be read",
            substring = true
        ).assertExists()
        compose.onNodeWithText("\u2066example.reader\u2069").assertExists()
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
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Inspect visible apps"))
        compose.onNodeWithText("Inspect visible apps").assertIsNotEnabled()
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
        compose.onNodeWithText("Source and details").performScrollTo().performClick()
        compose.onNodeWithText("Unknown; not a trust verdict", substring = true).assertExists()
        compose.onNodeWithText(
            "Reported enabled special access (absence is unassessed): Accessibility services",
            substring = true
        ).assertExists()
        compose.onNodeWithText(
            "Open app settings to review permissions"
        ).performScrollTo().performClick()
        compose.runOnIdle { assertEquals("example.app", selected) }
    }

    @Test fun permissionGroupsStartCollapsedAndNeverListAnAppWithoutThatGrant() {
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
        compose.setContent {
            SecureXTheme {
                PermissionInspectorScreen(
                    InspectorUiState(
                        report = AppInspection(listOf(access, plain), false)
                    ),
                    false,
                    {
                    },
                    {},
                    {},
                    {}
                )
            }
        }
        compose.onNodeWithText("Photo app").assertDoesNotExist()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Camera"))
        compose.onNodeWithText("Camera").performClick()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Photo app"))
        compose.onNodeWithText("Photo app").assertExists()
        compose.onNodeWithText("Plain app").assertDoesNotExist()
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
        compose.onNodeWithText("2 · Choose Camera").performScrollTo().assertExists()
        compose.onNodeWithText(
            "Open app settings to review permissions"
        ).performScrollTo().performClick()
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
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("فحص التطبيقات الظاهرة"))
        compose.onNodeWithText("فحص التطبيقات الظاهرة").performClick()
        compose.runOnIdle { assertEquals(1, refreshed) }
    }

    @Test fun permissionCategoriesAreUnassessedBeforeInspection() {
        compose.setContent {
            SecureXTheme { PermissionInspectorScreen(InspectorUiState(), false, {}, {}, {}, {}) }
        }
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Camera"))
        val camera = compose.onNodeWithText("Camera").fetchSemanticsNode()
        assertTrue(camera.config[SemanticsProperties.StateDescription].contains("Not assessed"))
        compose.onNodeWithText("0").assertDoesNotExist()
        compose.onNodeWithText("Camera").performClick()
        compose.onNodeWithText("None observed").assertDoesNotExist()
    }
}
