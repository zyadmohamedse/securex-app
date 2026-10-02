// core:ml is the ONLY module allowed to depend on an ML runtime (LiteRT) in the future.
// Feature modules cannot see it; the app module includes it so Hilt can find the bindings.
plugins {
    alias(libs.plugins.securex.android.library)
    alias(libs.plugins.securex.hilt)
}

android {
    namespace = "com.securex.core.ml"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(libs.kotlinx.coroutines.core)
}
