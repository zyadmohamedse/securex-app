package com.securex.core.data.apk

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class InterruptedInspectionTest {
    @Test fun startupRemovesOnlyStaleInspectionAndCanRepeat() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val directory = File(context.cacheDir, "selected-apk").apply { mkdirs() }
        val stale = File(directory, "selection.apk").apply { writeText("fixture") }
        val other = File(directory, "unrelated").apply { writeText("preserve") }
        val inspector = AndroidApkInspector(context)
        repeat(2) { inspector.clearInterruptedInspection() }
        assertFalse(stale.exists())
        assertTrue(other.exists())
        other.delete()
        inspector.clearInterruptedInspection()
        assertFalse(directory.exists())
    }
}
