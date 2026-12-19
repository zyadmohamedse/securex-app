package com.securex.feature.permissioninspector

import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.AppInspection
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.PermissionCluster
import com.securex.core.model.SpecialAccess
import com.securex.core.testing.FakeAppInspector
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthRepository
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
@OptIn(ExperimentalCoroutinesApi::class)
class PermissionInspectorViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()
    private fun createViewModel(inspector: FakeAppInspector): PermissionInspectorViewModel {
        val repository = FakeHealthRepository()
        return PermissionInspectorViewModel(
            inspector,
            repository,
            CalculateSecurityHealth(),
            RunSecurityHealthRefresh(
                emptySet(),
                repository,
                FakeHealthClock()
            )
        )
    }
    private fun app(name: String) =
        InspectedApp(name, emptySet(), emptySet(), InstallSourceStatus.UNKNOWN)

    @Test fun groupAndAppOpenTheSameGrantAndRefreshCanRemoveIt() = runTest {
        val camera = PermissionCluster.CAMERA
        val app = app("example.reader").copy(grantedClusters = setOf(camera))
        val inspector = FakeAppInspector().apply {
            report = AppInspection(listOf(app), false)
        }
        val vm = createViewModel(inspector)
        vm.refresh()
        advanceUntilIdle()
        vm.select(app.packageName)
        vm.focus(camera)
        val fromApp = vm.state.value
        vm.select(null)
        vm.openGrant(app.packageName, camera)
        assertEquals(fromApp.copy(fromGroup = true), vm.state.value)
        vm.select(null)
        assertFalse(vm.state.value.fromGroup)
        assertNull(vm.state.value.selectedPackage)
        vm.openGrant(app.packageName, camera)
        val requested = app.copy(grantedClusters = emptySet(), requestedClusters = setOf(camera))
        inspector.report = AppInspection(listOf(requested), false)
        vm.refresh()
        advanceUntilIdle()
        assertEquals(camera, vm.state.value.focusedCluster)
        assertEquals(R.string.access_requested, requested.status(camera))
        assertEquals(
            R.string.access_unknown,
            requested.copy(unknownGrantClusters = setOf(camera)).status(camera)
        )
        assertEquals(R.string.gallery_permission_granted, app.status(camera))
    }

    @Test fun enabledAccessFilterUsesReportedGrantsAndSearchesLabels() = runTest {
        val camera = app(
            "example.camera"
        ).copy(
            grantedClusters = setOf(
                PermissionCluster.CAMERA,
                PermissionCluster.MICROPHONE,
                PermissionCluster.MEDIA
            ),
            displayName = "Document reader"
        )
        val declared = app(
            "example.declared"
        ).copy(declaredSpecialAccess = setOf(SpecialAccess.OVERLAY))
        val enabled = app("example.enabled").copy(
            reportedEnabledSpecialAccess = setOf(SpecialAccess.NOTIFICATION_LISTENER),
            displayName = "Notification helper"
        )
        val inspector = FakeAppInspector().apply {
            report = AppInspection(listOf(camera, declared, enabled, app("example.plain")), true)
        }
        val vm = createViewModel(inspector)
        vm.refresh()
        advanceUntilIdle()
        assertEquals(4, vm.state.value.visibleApps().size)
        vm.filter(true)
        assertEquals(listOf(enabled), vm.state.value.visibleApps())
        vm.search("DOCUMENT")
        assertTrue(vm.state.value.visibleApps().isEmpty())
        vm.search("HELPER")
        assertEquals(listOf(enabled), vm.state.value.visibleApps())
        vm.filter(false)
        vm.search("DOCUMENT")
        assertEquals(listOf(camera), vm.state.value.visibleApps())
        vm.search("")
        assertEquals(4, vm.state.value.visibleApps().size)
        vm.select(camera.packageName)
        vm.focus(com.securex.core.model.PermissionCluster.CAMERA)
        inspector.failure = IllegalStateException()
        vm.refresh()
        advanceUntilIdle()
        assertEquals(camera.packageName, vm.state.value.selectedPackage)
        assertEquals(com.securex.core.model.PermissionCluster.CAMERA, vm.state.value.focusedCluster)
        assertTrue(vm.state.value.failed)
        inspector.failure = null
        inspector.report = AppInspection(emptyList(), true)
        vm.refresh()
        advanceUntilIdle()
        assertNull(vm.state.value.selectedPackage)
        assertNull(vm.state.value.focusedCluster)
        assertEquals(
            inspector.latest.value,
            createViewModel(inspector).state.value.report
        )
    }

    @Test fun explicitReadGuardsRepeatedTapsAndDetectsVisibilityOnlyWithinSession() = runTest {
        val inspector = FakeAppInspector().apply { delayMillis = 1000 }
        val viewModel = createViewModel(inspector)
        assertEquals(0, inspector.calls)
        inspector.report = AppInspection(listOf(app("example.one")), false)
        viewModel.refresh()
        viewModel.refresh()
        advanceUntilIdle()
        assertEquals(1, inspector.calls)
        assertTrue(viewModel.state.value.newlyVisible.isEmpty())
        inspector.report = AppInspection(listOf(app("example.one"), app("example.two")), false)
        viewModel.refresh()
        advanceUntilIdle()
        assertEquals(setOf("example.two"), viewModel.state.value.newlyVisible)
        assertEquals(
            inspector.latest.value,
            createViewModel(inspector).state.value.report
        )
    }

    @Test fun errorRetainsPreviousDetailsAndRetryRecovers() = runTest {
        val inspector = FakeAppInspector()
        val viewModel = createViewModel(inspector)
        viewModel.refresh()
        advanceUntilIdle()
        val previous = viewModel.state.value.report
        inspector.failure = IllegalStateException()
        viewModel.refresh()
        advanceUntilIdle()
        assertTrue(viewModel.state.value.failed)
        assertEquals(previous, viewModel.state.value.report)
        inspector.failure = null
        viewModel.refresh()
        advanceUntilIdle()
        assertFalse(viewModel.state.value.failed)
    }

    @Test fun cancellationDoesNotBecomeFailureOrSuccessfulReport() = runTest {
        val inspector = FakeAppInspector().apply { failure = CancellationException() }
        val viewModel = createViewModel(inspector)
        viewModel.refresh()
        advanceUntilIdle()
        assertFalse(viewModel.state.value.failed)
        assertFalse(viewModel.state.value.busy)
        assertNull(viewModel.state.value.report)
    }

    @Test fun timeoutIsRecoverableAndDoesNotPublishPartialSuccess() = runTest {
        val inspector = FakeAppInspector().apply { delayMillis = 20_000 }
        val viewModel = createViewModel(inspector)
        viewModel.refresh()
        advanceUntilIdle()
        assertTrue(viewModel.state.value.failed)
        assertNull(viewModel.state.value.report)
        inspector.delayMillis = 0
        viewModel.refresh()
        advanceUntilIdle()
        assertFalse(viewModel.state.value.failed)
    }

    @Test fun explicitReportSurvivesRouteRecreationInSessionWithoutASecondRead() = runTest {
        val inspector = FakeAppInspector().apply {
            report =
                AppInspection(listOf(app("org.example.app")), false)
        }
        val first = createViewModel(inspector)
        first.refresh()
        advanceUntilIdle()
        inspector.failure = IllegalStateException()
        val second = createViewModel(inspector)
        advanceUntilIdle()
        assertEquals(first.state.value.report, second.state.value.report)
        assertFalse(second.state.value.failed)
        second.refresh()
        advanceUntilIdle()
        assertTrue(second.state.value.failed)
        assertEquals(first.state.value.report, second.state.value.report)
    }
}
