// Negative architecture probe only. A failed Gradle configuration is the expected result.
// ./gradlew help -I tools/phase-9-forbidden-edge.init.gradle.kts --no-configuration-cache
gradle.beforeProject {
    if (path == ":feature:settings") {
        pluginManager.withPlugin("securex.android.feature") {
            dependencies.add("implementation", project(":benchmark"))
        }
    }
}
