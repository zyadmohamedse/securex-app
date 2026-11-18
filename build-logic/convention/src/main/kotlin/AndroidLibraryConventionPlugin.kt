import com.android.build.api.dsl.LibraryExtension
import com.securex.buildlogic.SecureXBuildConfig
import com.securex.buildlogic.installArchitectureGuard
import com.securex.buildlogic.lib
import com.securex.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Recipe for an Android library module without UI (for example core:ml). */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")
        installArchitectureGuard()

        extensions.configure<LibraryExtension> {
            compileSdk = SecureXBuildConfig.COMPILE_SDK
            defaultConfig {
                minSdk = SecureXBuildConfig.MIN_SDK
            }
            compileOptions {
                sourceCompatibility = SecureXBuildConfig.JAVA_VERSION
                targetCompatibility = SecureXBuildConfig.JAVA_VERSION
            }
        }

        dependencies {
            add("testImplementation", libs.lib("junit"))
            add("testImplementation", libs.lib("kotlinx-coroutines-test"))
        }
    }
}
