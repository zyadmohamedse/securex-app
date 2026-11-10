// core:data: adapters for local storage and platform settings. Implements domain ports.
plugins {
    alias(libs.plugins.securex.android.library)
    alias(libs.plugins.securex.hilt)
}

android {
    namespace = "com.securex.core.data"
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
