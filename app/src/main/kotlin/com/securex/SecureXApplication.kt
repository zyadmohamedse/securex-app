package com.securex

import android.app.Application
import com.securex.core.data.apk.AndroidApkInspector
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** App entry point. @HiltAndroidApp starts Hilt's dependency container for the whole app. */
@HiltAndroidApp
class SecureXApplication : Application() {
    @Inject lateinit var apkInspector: AndroidApkInspector

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            apkInspector.clearInterruptedInspection()
        }
    }
}
