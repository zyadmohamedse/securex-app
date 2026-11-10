import com.securex.buildlogic.installArchitectureGuard
import org.gradle.api.Plugin
import org.gradle.api.Project

/** The same dependency guard is usable without an Android SDK in contract tests. */
class ArchitectureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.installArchitectureGuard()
}
