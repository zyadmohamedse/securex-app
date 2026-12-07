import java.io.File
import org.gradle.testkit.runner.GradleRunner
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ArchitectureGuardTest {
    @get:Rule val directory = TemporaryFolder()

    private fun runEdge(
        owner: String,
        destination: String,
        configuration: String,
        allowed: Boolean
    ) {
        val root = directory.newFolder()
        File(root, "settings.gradle").writeText(
            "rootProject.name = 'guard-contract'\ninclude '$owner', '$destination'\n"
        )
        File(root, "gradle.properties").writeText(
            "org.gradle.jvmargs=-Xmx256m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC\n"
        )
        val ownerDirectory = File(root, owner.trim(':').replace(':', '/')).apply { mkdirs() }
        File(root, destination.trim(':').replace(':', '/')).mkdirs()
        File(ownerDirectory, "build.gradle").writeText(
            """
            plugins { id 'securex.architecture' }
            configurations { $configuration }
            dependencies { $configuration project('$destination') }
            """.trimIndent()
        )
        val runner = GradleRunner.create().withProjectDir(root).withPluginClasspath()
            .withTestKitDir(File(System.getProperty("java.io.tmpdir"), "securex-guard-testkit"))
            .withArguments("help", "--offline", "--no-configuration-cache", "--max-workers=1")
        if (allowed) {
            runner.build()
        } else {
            val result = runner.buildAndFail()
            assertTrue(
                result.output,
                result.output.contains(
                    "Forbidden production dependency: $owner -> $destination ($configuration)"
                )
            )
        }
    }

    @Test fun allowedDomainEdge() = runEdge(":core:domain", ":core:model", "implementation", true)

    @Test fun allowedFeatureUiEdge() = runEdge(":feature:home", ":core:ui", "implementation", true)

    @Test fun allowedAppLockDesignEdge() =
        runEdge(":feature:applock", ":core:designsystem", "implementation", true)

    @Test fun forbiddenAppLockAdapterEdge() =
        runEdge(":feature:applock", ":core:data", "releaseImplementation", false)

    @Test fun allowedTestingFixture() =
        runEdge(":feature:home", ":core:testing", "testImplementation", true)

    @Test fun forbiddenFeatureEdge() =
        runEdge(":feature:home", ":feature:settings", "implementation", false)

    @Test fun forbiddenAdapterVariant() =
        runEdge(":feature:home", ":core:data", "debugImplementation", false)

    @Test fun forbiddenProductionFixture() = runEdge(
        ":app",
        ":core:testing",
        "implementation",
        false
    )

    @Test fun forbiddenProductionBenchmark() =
        runEdge(":app", ":benchmark", "releaseImplementation", false)
}
