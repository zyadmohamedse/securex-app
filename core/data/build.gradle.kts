// core:data: adapters for local storage and platform settings. Implements domain ports.
plugins {
    alias(libs.plugins.securex.android.library)
    alias(libs.plugins.securex.hilt)
}

android {
    namespace = "com.securex.core.data"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.appcompat)
    implementation(libs.kotlinx.coroutines.core)
}
