package com.securex.benchmark

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.util.regex.Pattern

internal const val APP_PACKAGE = "com.securex.app"

/** Fixed synthetic journey: no refresh, camera, content, consent or inventory read. */
internal fun primaryNavigation(device: UiDevice) {
    // Onboarding is a prerequisite handled manually; collection never writes setup/consent.
    val home = Pattern.compile("Home|الرئيسية")
    check(device.wait(Until.hasObject(By.text(home)), 10_000)) {
        "Complete onboarding on the dedicated test device before profile collection."
    }
    for (label in listOf(
        "Device|الجهاز",
        "Network|الشبكة",
        "Content|المحتوى",
        "Settings|الإعدادات",
        "Home|الرئيسية"
    )) {
        val pattern = Pattern.compile(label)
        val node = device.wait(Until.findObject(By.text(pattern)), 5_000)
        checkNotNull(node) { "Primary destination label unavailable" }
        // Android exposes the label as a child; click/selected belong to its tab parent.
        val tab = if (node.isClickable) node else node.parent
        checkNotNull(tab) { "Primary destination tab unavailable" }
        check(tab.isClickable || tab.isSelected) { "Primary destination is not an actionable tab" }
        if (!tab.isSelected) tab.click()
        device.waitForIdle()
        check(
            device.wait(Until.hasObject(By.selected(true).hasDescendant(By.text(pattern))), 5_000)
        ) {
            "Primary destination did not become selected"
        }
    }
}
