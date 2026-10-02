plugins {
    alias(libs.plugins.securex.android.application)
    alias(libs.plugins.securex.hilt)
}

android {
    namespace = "com.securex"

    defaultConfig {
        // Permanent once published on Google Play. Finalize before the first upload (ROADMAP D6).
        applicationId = "com.securex.app"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    // The app shell knows every feature so it can build the navigation graph.
    implementation(project(":feature:home"))
    implementation(project(":feature:analyze"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:urlscanner"))
    implementation(project(":feature:smsscanner"))
    implementation(project(":feature:wifianalyzer"))
    implementation(project(":feature:permissioninspector"))
    implementation(project(":feature:securityscore"))
    implementation(project(":feature:awareness"))

    implementation(project(":core:designsystem"))
    // Only needed so Hilt can see the detector bindings (DetectorModule). No app code uses it directly.
    implementation(project(":core:ml"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
}
