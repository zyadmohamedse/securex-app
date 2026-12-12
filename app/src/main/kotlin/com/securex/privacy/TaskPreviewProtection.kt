package com.securex.privacy

import android.app.Activity
import android.os.Build
import android.view.WindowManager

/** Older Android has no Recents-only switch. Protect the window while paused, best effort. */
internal class TaskPreviewProtection(private val activity: Activity) {
    private val flag = WindowManager.LayoutParams.FLAG_SECURE
    private var addedFlag = false

    fun install() {
        if (Build.VERSION.SDK_INT >= 33) activity.setRecentsScreenshotEnabled(false)
    }

    fun pause() {
        if (Build.VERSION.SDK_INT < 33 && activity.window.attributes.flags and flag == 0) {
            activity.window.addFlags(flag)
            addedFlag = true
        }
    }

    fun resume() {
        if (addedFlag) {
            activity.window.clearFlags(flag)
            addedFlag = false
        }
    }
}
