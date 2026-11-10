import com.android.build.api.dsl.ApplicationExtension
import com.securex.buildlogic.SecureXBuildConfig
import com.securex.buildlogic.installArchitectureGuard
import com.securex.buildlogic.lib
import com.securex.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Recipe for the single `app` module: Android application + Compose. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        installArchitectureGuard()
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        extensions.configure<ApplicationExtension> {
            compileSdk = SecureXBuildConfig.COMPILE_SDK
            defaultConfig {
                minSdk = SecureXBuildConfig.MIN_SDK
                targetSdk = SecureXBuildConfig.TARGET_SDK
            }
            compileOptions {
                sourceCompatibility = SecureXBuildConfig.JAVA_VERSION
                targetCompatibility = SecureXBuildConfig.JAVA_VERSION
            }
            buildFeatures {
                compose = true
            }
        }

        dependencies {
            val bom = libs.lib("androidx-compose-bom")
            add("implementation", platform(bom))
            add("implementation", libs.lib("androidx-compose-ui-tooling-preview"))
            add("debugImplementation", libs.lib("androidx-compose-ui-tooling"))
        }
    }
}
