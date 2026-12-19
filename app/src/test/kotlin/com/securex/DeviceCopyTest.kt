package com.securex

import com.securex.feature.analyze.R as Guide
import com.securex.feature.securityscore.R as Device
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class DeviceCopyTest {
    @Test
    @Config(qualifiers = "ar")
    fun arabic() = checkCopy("إعادة الفحص", "ارجع إلى SecureX وأعد الفحص لتأكيد الحالة.")

    @Test
    @Config(qualifiers = "en")
    fun english() =
        checkCopy("Check again", "Return to SecureX and scan again to confirm the change.")

    @Test
    @Config(qualifiers = "ar")
    fun arabicResults() = checkResultLabels("كل النتائج", "مراجعة قفل الشاشة", "الخطوات اليدوية")

    @Test
    @Config(qualifiers = "en")
    fun englishResults() = checkResultLabels("All results", "Review screen lock", "Manual steps")

    private fun checkResultLabels(title: String, review: String, manual: String) {
        val resources = RuntimeEnvironment.getApplication().resources
        assertEquals(title, resources.getString(com.securex.core.ui.R.string.health_breakdown))
        assertEquals(review, resources.getString(Device.string.result_review_lock))
        assertEquals(manual, resources.getString(Device.string.result_manual))
    }

    private fun checkCopy(action: String, instruction: String) {
        val resources = RuntimeEnvironment.getApplication().resources
        assertEquals(action, resources.getString(Device.string.device_recheck))
        assertEquals(instruction, resources.getString(Guide.string.device_recheck_instruction))
    }
}
