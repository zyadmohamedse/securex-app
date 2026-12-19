package com.securex.feature.analyze.apk

import com.securex.core.domain.apk.ApkInspectionStage
import com.securex.core.domain.apk.ApkInspector
import com.securex.core.model.apk.ApkInspection
import com.securex.core.model.apk.ApkMalwareCheck
import com.securex.core.model.apk.ApkReference
import com.securex.core.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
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

    @Test
    fun progressKeepsTheSelectedPublisherAndCancelClearsTheFile() = runTest {
        var received: ApkReference? = null
        val inspector = object : ApkInspector {
            override suspend fun inspect(documentUri: String, reference: ApkReference?) =
                error("Screen should observe the reported inspection stage")

            override suspend fun inspect(
                documentUri: String,
                reference: ApkReference?,
                onProgress: suspend (ApkInspectionStage, String?) -> Unit
            ): ApkInspection {
                received = reference
                onProgress(ApkInspectionStage.FINGERPRINT, "sample.apk")
                awaitCancellation()
            }
        }
        val viewModel = ApkInspectionViewModel(inspector)
        viewModel.selectReference(ApkReference.SIGNAL_WEBSITE)
        assertTrue(viewModel.beginPicking())
        viewModel.selectFile("content://example.test/selected")
        testScheduler.runCurrent()
        assertEquals(ApkReference.SIGNAL_WEBSITE, received)
        assertEquals("sample.apk", viewModel.state.value.displayName)
        assertEquals(ApkInspectionStage.FINGERPRINT, viewModel.state.value.stage)
        assertFalse(viewModel.beginPicking())
        viewModel.selectReference(null)
        viewModel.cancel()
        testScheduler.runCurrent()
        assertEquals(ApkUiState(reference = ApkReference.SIGNAL_WEBSITE), viewModel.state.value)
    }

    @Test
    fun anotherFileReplacesReadFailureAndDoesNotOptIntoPublisherComparison() = runTest {
        var next: ApkInspection = ApkInspection.TooLarge
        val viewModel = viewModel { next }
        assertTrue(viewModel.beginPicking())
        viewModel.selectFile("content://example.test/large")
        testScheduler.runCurrent()
        assertEquals(ApkInspection.TooLarge, viewModel.state.value.result)
        next = ApkInspection.Report(
            malware = ApkMalwareCheck.NoKnownMatch(referenceCount = 12, version = "fixture"),
            manifest = null
        )
        assertTrue(viewModel.beginPicking())
        viewModel.selectFile("content://example.test/another")
        testScheduler.runCurrent()
        assertEquals(ApkUiState(result = next), viewModel.state.value)
    }

    @Test fun lateProgressAfterCancellationCannotRenameTheNextFile() = runTest {
        val release = CompletableDeferred<Unit>()
        val inspector = object : ApkInspector {
            override suspend fun inspect(documentUri: String, reference: ApkReference?) =
                error("Use the progress callback")

            override suspend fun inspect(
                documentUri: String,
                reference: ApkReference?,
                onProgress: suspend (ApkInspectionStage, String?) -> Unit
            ): ApkInspection {
                if (documentUri.endsWith("old")) {
                    withContext(NonCancellable) {
                        release.await()
                        onProgress(ApkInspectionStage.FINGERPRINT, "old.apk")
                    }
                } else {
                    onProgress(ApkInspectionStage.READING, "new.apk")
                }
                return ApkInspection.Unreadable
            }
        }
        val model = ApkInspectionViewModel(inspector)
        model.beginPicking()
        model.selectFile("content://example.test/old")
        testScheduler.runCurrent()
        model.cancel()
        model.beginPicking()
        model.selectFile("content://example.test/new")
        testScheduler.runCurrent()
        release.complete(Unit)
        testScheduler.runCurrent()
        assertEquals("new.apk", model.state.value.displayName)
        assertEquals(ApkInspectionStage.READING, model.state.value.stage)
        assertEquals(ApkInspection.Unreadable, model.state.value.result)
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
