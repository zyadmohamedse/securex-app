// Root build file. It only declares plugin versions ("apply false" = make available, don't apply).
// Each module applies what it needs, usually through a SecureX convention plugin.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}

apply(from = "gradle/dependency-locking.gradle.kts")

// Run the isolated CLI rather than bind another compiler plugin to the app's Kotlin version.
val ktlint = configurations.create("ktlint") {
    attributes.attribute(
        org.gradle.api.attributes.Bundling.BUNDLING_ATTRIBUTE,
        objects.named(org.gradle.api.attributes.Bundling.EXTERNAL)
    )
    attributes.attribute(
        org.gradle.api.attributes.Usage.USAGE_ATTRIBUTE,
        objects.named(org.gradle.api.attributes.Usage.JAVA_RUNTIME)
    )
}
dependencies {
    ktlint(libs.ktlint.cli) {
        artifact { classifier = "all" }
        isTransitive = false
    }
}

val kotlinStylePatterns = listOf(
    "app/**/*.kt", "core/**/*.kt", "feature/**/*.kt", "build-logic/**/*.kt", "benchmark/**/*.kt",
    "*.gradle.kts", "app/*.gradle.kts", "core/**/*.gradle.kts", "feature/**/*.gradle.kts",
    "gradle/**/*.gradle.kts",
    "build-logic/**/*.gradle.kts", "!**/build/**", "!**/.gradle/**"
)
tasks.register<JavaExec>("ktlintCheck") {
    val baselineFile = layout.projectDirectory.file("config/ktlint-baseline.xml").asFile
    group = "verification"
    description =
        "Reject new Kotlin style debt; existing debt is recorded in config/ktlint-baseline.xml."
    classpath = ktlint
    mainClass.set("com.pinterest.ktlint.Main")
    maxHeapSize = "256m"
    args("--relative", "--baseline=config/ktlint-baseline.xml")
    args(kotlinStylePatterns)
    doFirst {
        check(baselineFile.isFile) {
            "Style baseline missing. Checks must not silently generate a baseline."
        }
    }
}
tasks.register<JavaExec>("ktlintReport") {
    group = "verification"
    description =
        "Report all style debt without the baseline; expected to fail until legacy debt is fixed."
    classpath = ktlint
    mainClass.set("com.pinterest.ktlint.Main")
    maxHeapSize = "256m"
    args("--relative", "--reporter=checkstyle,output=build/reports/ktlint/all.xml")
    args(kotlinStylePatterns)
}
tasks.register<JavaExec>("ktlintCreateBaseline") {
    group = "verification"
    description =
        "Explicit one-time baseline creation; never part of CI. Review any baseline change."
    classpath = ktlint
    mainClass.set("com.pinterest.ktlint.Main")
    maxHeapSize = "256m"
    // CLI returns 1 when recording existing violations. A subsequent ktlintCheck must still pass.
    isIgnoreExitValue = true
    args("--relative", "--baseline=config/ktlint-baseline.xml")
    args(kotlinStylePatterns)
    doFirst {
        check(!file("config/ktlint-baseline.xml").exists()) {
            "Refusing to overwrite style debt baseline."
        }
    }
    doLast {
        check(file("config/ktlint-baseline.xml").isFile) { "CLI did not create a style baseline." }
    }
}
tasks.register<JavaExec>("ktlintFormatPhase9") {
    group = "formatting"
    description =
        "Format only the new Phase 9 handwritten Kotlin files; review changes before running gates."
    classpath = ktlint
    mainClass.set("com.pinterest.ktlint.Main")
    maxHeapSize = "256m"
    args(
        "--format",
        "benchmark/src/**/*.kt",
        "app/src/androidTest/**/*.kt",
        "app/src/debug/**/*.kt",
        "feature/*/src/debug/**/*.kt",
        "core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/SecureXSwitchIndicator.kt",
        "core/designsystem/src/test/kotlin/com/securex/core/designsystem/component/ToneContrastTest.kt",
        "feature/settings/src/main/kotlin/com/securex/feature/settings/HistoryScreens.kt",
        "app/src/test/kotlin/com/securex/navigation/HealthSettingsNavigatorTest.kt",
        "build-logic/convention/src/main/kotlin/AndroidTestConventionPlugin.kt",
        "feature/settings/src/main/kotlin/com/securex/feature/settings/PrivacyScreen.kt",
        "feature/settings/src/test/kotlin/com/securex/feature/settings/PrivacyScreenTest.kt"
    )
}
