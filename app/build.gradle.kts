plugins {
    alias(libs.plugins.securex.android.application)
    alias(libs.plugins.securex.hilt)
    alias(libs.plugins.kotlin.serialization)
}

// Robolectric's API 37 file descriptor interceptor uses SharedSecrets on recent JDKs.
// Limit the export to host test processes. Android builds do not receive this flag.
tasks.withType<Test>().configureEach {
    jvmArgs("--add-exports=java.base/jdk.internal.access=ALL-UNNAMED")
}

android {
    namespace = "com.securex"
    if (providers.gradleProperty("securex.smsDeviceTest").orNull == "true") {
        buildTypes.getByName("debug").applicationIdSuffix = ".sms124"
    }

    defaultConfig {
        // Permanent once published on Google Play. Finalize before the first upload (ROADMAP D6).
        applicationId = "com.securex.app"
        versionCode = 1
        versionName = "0.2.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    androidResources {
        // Lists our languages (ar, en) for Android 13+ per-app language settings.
        generateLocaleConfig = true
    }
    // Both in-app choices must remain available offline after Play installs the bundle.
    bundle { language { enableSplit = false } }
    testOptions { unitTests.isIncludeAndroidResources = true }

    if (providers.gradleProperty("securex.privateApkCatalog").orNull == "true") {
        val privateAssets = rootProject.layout.projectDirectory
            .dir("output/tmp/apk-catalog-private/assets")
        check(privateAssets.file("apk_malware/catalog.bin").asFile.isFile) {
            "Generate the private APK catalog before building. See docs/engineering/phase-9-apk-malware.md."
        }
        sourceSets.getByName("debug").assets.directories.add(privateAssets.asFile.absolutePath)
        buildTypes.getByName("debug").applicationIdSuffix = ".privatecatalog"
    }

    // Opt in explicitly. Ordinary CI remains unsigned; secrets never belong in source files.
    if (providers.gradleProperty("securex.signRelease").orNull == "true") {
        check(!gradle.startParameter.isConfigurationCacheRequested) {
            "Signed builds require --no-configuration-cache to avoid caching signing credentials."
        }
        val requiredNames =
            listOf(
                "SECUREX_KEYSTORE_PATH",
                "SECUREX_KEYSTORE_PASSWORD",
                "SECUREX_KEY_ALIAS",
                "SECUREX_KEY_PASSWORD"
            )
        val signingValues = requiredNames.associateWith { providers.environmentVariable(it).orNull }
        check(signingValues.values.all { !it.isNullOrBlank() }) {
            "Signed release requires all four SECUREX signing environment variables. See docs/release/signing-and-tracks.md."
        }
        val keyFile = file(signingValues.getValue("SECUREX_KEYSTORE_PATH")!!)
        check(keyFile.isFile) {
            "Upload keystore is unavailable. No unsigned fallback for a requested signed release."
        }
        val upload = signingConfigs.create("upload") {
            storeFile = keyFile
            storePassword = signingValues.getValue("SECUREX_KEYSTORE_PASSWORD")
            keyAlias = signingValues.getValue("SECUREX_KEY_ALIAS")
            keyPassword = signingValues.getValue("SECUREX_KEY_PASSWORD")
        }
        buildTypes.getByName("release").signingConfig = upload
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        // A locally installable release-like target for external Macrobenchmark tests.
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
            isDebuggable = false
            // Collect source method names before R8 maps the profile into the real release.
            isMinifyEnabled = false
            isShrinkResources = false
        }
    }
}

dependencies {
    // Debug-only populated render fixtures; no additional production module edge.
    debugImplementation(project(":core:ui"))
    implementation(project(":feature:applock"))
    // The app shell knows every feature so it can build the navigation graph.
    implementation(project(":feature:onboarding"))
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
    // Adapters: the app includes them only so Hilt can see their bindings (DetectorModule, DataModule).
    implementation(project(":core:ml"))
    implementation(project(":core:data"))
    implementation(project(":core:domain"))
    implementation(project(":core:model"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(project(":core:testing"))
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.room.runtime)
    androidTestImplementation(libs.androidx.datastore.preferences)
    "benchmarkImplementation"(libs.androidx.profileinstaller)
}
