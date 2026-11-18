import com.securex.buildlogic.SecureXBuildConfig
import com.securex.buildlogic.installArchitectureGuard
import com.securex.buildlogic.lib
import com.securex.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/**
 * Recipe for pure Kotlin modules (core:model, core:domain).
 *
 * These modules have NO access to the Android framework: an `import android.*` there does not
 * compile. That is how the project guarantees the domain stays independent of Android.
 */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        installArchitectureGuard()

        extensions.configure<JavaPluginExtension> {
            sourceCompatibility = SecureXBuildConfig.JAVA_VERSION
            targetCompatibility = SecureXBuildConfig.JAVA_VERSION
        }
        extensions.configure<KotlinJvmProjectExtension> {
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_17)
            }
        }

        dependencies {
            add("testImplementation", libs.lib("junit"))
            add("testImplementation", libs.lib("kotlinx-coroutines-test"))
        }
    }
}
