plugins {
    alias(libs.plugins.securex.android.feature)
}

android {
    namespace = "com.securex.feature.settings"
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.compose.ui.test.manifest)
}
