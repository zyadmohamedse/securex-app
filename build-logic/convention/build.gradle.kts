plugins {
    `kotlin-dsl`
}

group = "com.securex.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    testImplementation(gradleTestKit())
    testImplementation(libs.junit)
}

tasks.test {
    maxHeapSize = "256m"
    maxParallelForks = 1
}

gradlePlugin {
    plugins {
        register("architecture") {
            id = "securex.architecture"
            implementationClass = "ArchitectureConventionPlugin"
        }
        register("androidTest") {
            id = "securex.android.test"
            implementationClass = "AndroidTestConventionPlugin"
        }
        register("androidApplication") {
            id = "securex.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "securex.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "securex.android.library.compose"
            implementationClass = "AndroidLibraryComposeConventionPlugin"
        }
        register("androidFeature") {
            id = "securex.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("hilt") {
            id = "securex.hilt"
            implementationClass = "HiltConventionPlugin"
        }
        register("jvmLibrary") {
            id = "securex.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
    }
}
