package com.securex.feature.analyze.apk

import com.securex.core.domain.apk.ApkInspector
import com.securex.core.model.apk.ApkInspection
import com.securex.core.model.apk.ApkReference
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ApkInspectionViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun cancellingPickerKeepsReferenceAndAllowsRetry() {
        val viewModel = viewModel()
        viewModel.selectReference(ApkReference.SIGNAL_WEBSITE)

        assertTrue(viewModel.beginPicking())
        assertFalse(viewModel.beginPicking())
        viewModel.selectReference(null)
        viewModel.selectFile(null)

        assertEquals(ApkReference.SIGNAL_WEBSITE, viewModel.state.value.reference)
        assertFalse(viewModel.state.value.working)
        assertTrue(viewModel.beginPicking())
    }

    @Test
    fun pickerFailureCanBeRetried() {
        val viewModel = viewModel()
        assertTrue(viewModel.beginPicking())
        viewModel.pickerUnavailable()

        assertTrue(viewModel.state.value.pickerUnavailable)
        assertTrue(viewModel.beginPicking())
        assertFalse(viewModel.state.value.pickerUnavailable)
    }

    @Test
    fun unreadableFileLeavesRetryAvailable() = runTest {
        val viewModel = viewModel { ApkInspection.Unreadable }
        assertTrue(viewModel.beginPicking())
        viewModel.selectFile("content://example.test/unreadable")
        testScheduler.runCurrent()

        assertEquals(ApkInspection.Unreadable, viewModel.state.value.result)
        assertFalse(viewModel.state.value.working)
        assertTrue(viewModel.beginPicking())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun cancellingAnActiveCheckDoesNotPublishAResult() = runTest {
        var cancelled = false
        val viewModel = viewModel {
            try {
                awaitCancellation()
            } finally {
                cancelled = true
            }
        }
        assertTrue(viewModel.beginPicking())
        viewModel.selectFile("content://example.test/pending")
        runCurrent()
        assertTrue(viewModel.state.value.working)

        viewModel.cancel()
        runCurrent()

        assertTrue(cancelled)
        assertFalse(viewModel.state.value.working)
        assertEquals(null, viewModel.state.value.result)
    }

    private fun viewModel(
        inspect: suspend () -> ApkInspection = {
            error("Cancelling the picker must not inspect a file")
        }
    ) = ApkInspectionViewModel(object : ApkInspector {
        override suspend fun inspect(documentUri: String, reference: ApkReference?): ApkInspection =
            inspect()
    })
}
