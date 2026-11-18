plugins {
    alias(libs.plugins.securex.android.library.compose)
}

android {
    namespace = "com.securex.core.ui"
}

dependencies {
    api(project(":core:designsystem"))
    implementation(project(":core:model"))
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(project(":core:testing"))
}
