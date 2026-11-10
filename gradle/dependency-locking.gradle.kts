// AGP's ProjectGraph model copies runtime classpaths and substitutes external modules with
// project dependencies. Those transient copies inherit locking, but have no saved lock ID.
// DEFAULT still enforces existing locks; require real classpath state explicitly during sync.
// Ordinary builds/CI retain STRICT, including its missing-state check.
allprojects {
    val ideModel = listOf("android.injected.build.model.only", "android.injected.build.model.v2")
        .any { providers.gradleProperty(it).orNull == "true" }
    val recordedConfigurations = if (ideModel) {
        providers.fileContents(layout.projectDirectory.file("gradle.lockfile")).asText.orElse("")
            .get().lineSequence()
            .filter { it.isNotBlank() && !it.startsWith("#") && '=' in it }
            .flatMap { it.substringAfter('=').split(',').asSequence() }
            .filter { it.isNotBlank() }
            .toSet()
    } else {
        emptySet()
    }

    dependencyLocking { lockMode.set(if (ideModel) LockMode.DEFAULT else LockMode.STRICT) }
    configurations.configureEach {
        val stableClasspath = name.lowercase().let {
            it.endsWith("compileclasspath") || it.endsWith("runtimeclasspath") ||
                it in setOf("ktlint", "jacocoagent", "jacocoant")
        }
        if (stableClasspath) {
            resolutionStrategy.activateDependencyLocking()
            if (ideModel) {
                val classpathName = name
                incoming.beforeResolve {
                    check(classpathName in recordedConfigurations) {
                        "Missing dependency lock state for $classpathName; " +
                            "generate reviewed locks from the command line before IDE sync."
                    }
                }
            }
        }
    }
}
