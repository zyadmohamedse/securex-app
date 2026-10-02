package com.securex

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** App entry point. @HiltAndroidApp starts Hilt's dependency container for the whole app. */
@HiltAndroidApp
class SecureXApplication : Application()
