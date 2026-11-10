// Resolve every selected classpath even when compilation/tests are already up to date.
gradle.projectsEvaluated {
    rootProject.tasks.register("resolveLockedClasspaths") {
        notCompatibleWithConfigurationCache("Explicit dependency lock maintenance walks projects")
        doLast {
            rootProject.allprojects.forEach { project ->
                project.configurations.filter { configuration ->
                    configuration.isCanBeResolved && configuration.name.lowercase().let {
                        it.endsWith("compileclasspath") || it.endsWith("runtimeclasspath") ||
                            it in setOf("ktlint", "jacocoagent", "jacocoant")
                    }
                }.forEach { configuration ->
                    val failures = configuration.incoming.resolutionResult.allDependencies
                        .filterIsInstance<org.gradle.api.artifacts.result.UnresolvedDependencyResult>()
                    check(failures.isEmpty()) {
                        "Unresolved dependency in ${project.path}:${configuration.name}"
                    }
                    logger.lifecycle("Resolved ${project.path}:${configuration.name}")
                }
            }
        }
    }
}
