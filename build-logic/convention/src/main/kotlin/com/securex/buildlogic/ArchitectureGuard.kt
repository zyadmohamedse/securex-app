package com.securex.buildlogic

import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency

/** Reject forbidden production edges at configuration time, including variant configurations. */
internal fun Project.installArchitectureGuard() {
    val allowed = when {
        path == ":benchmark" -> emptySet()

        // External test APK uses package/UI, no app/core imports.
        path == ":app" -> null

        // Composition root may wire features and adapters.
        // ADR-0013: App Lock presentation has the same explicit feature-only edges.
        path == ":feature:applock" -> setOf(
            ":core:model",
            ":core:domain",
            ":core:ui",
            ":core:designsystem"
        )

        path.startsWith(
            ":feature:"
        ) -> setOf(":core:model", ":core:domain", ":core:ui", ":core:designsystem")

        path == ":core:model" || path == ":core:designsystem" -> emptySet()

        path == ":core:domain" -> setOf(":core:model")

        path == ":core:ui" -> setOf(":core:model", ":core:designsystem")

        path == ":core:data" -> setOf(":core:domain", ":core:security")

        path == ":core:ml" || path == ":core:security" || path == ":core:testing" -> setOf(
            ":core:domain"
        )

        else -> throw GradleException("Declare an architecture rule before adding module $path")
    }
    val ownerPath = path
    configurations.configureEach {
        val configurationName = name
        if (!configurationName.contains("test", ignoreCase = true)) {
            dependencies.all {
                if (this is ProjectDependency) {
                    val destination = path
                    if (destination == ":benchmark" || destination == ":core:testing" ||
                        (allowed != null && destination !in allowed)
                    ) {
                        throw GradleException(
                            "Forbidden production dependency: $ownerPath -> $destination ($configurationName)"
                        )
                    }
                }
            }
        }
    }
}
