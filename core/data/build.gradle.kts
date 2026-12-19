// core:data: adapters for local storage and platform settings. Implements domain ports.
plugins {
    alias(libs.plugins.securex.android.library)
    alias(libs.plugins.securex.hilt)
}

val diagnosticsOrigin = providers.gradleProperty(
    "securex.networkDiagnosticsOrigin"
).orElse("").get()
require(diagnosticsOrigin.isEmpty() || Regex("https://[A-Za-z0-9.-]+").matches(diagnosticsOrigin)) {
    "Use a fixed HTTPS hostname for securex.networkDiagnosticsOrigin."
}

require(!diagnosticsOrigin.equals("https://speed.cloudflare.com", ignoreCase = true)) {
    "The public measurement operator is reserved for the graduation debug build."
}

android {
    namespace = "com.securex.core.data"
    buildFeatures { resValues = true }
    defaultConfig { resValue("string", "network_diagnostics_origin", diagnosticsOrigin) }
    buildTypes.named("debug") {
        // ADR-0020. Only an unconfigured graduation debug build uses the public operator.
        if (diagnosticsOrigin.isEmpty()) {
            resValue("string", "network_diagnostics_origin", "https://speed.cloudflare.com")
        }
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:security"))
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(project(":core:testing"))
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.core)
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }

val healthSchemaDirectory = layout.projectDirectory.dir("schemas").asFile.absolutePath
tasks.withType<Test>().configureEach {
    systemProperty("securex.health.schemaDirectory", healthSchemaDirectory)
}
