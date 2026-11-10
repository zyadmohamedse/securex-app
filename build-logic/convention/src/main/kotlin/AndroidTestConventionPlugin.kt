import com.android.build.api.dsl.TestExtension
import com.securex.buildlogic.SecureXBuildConfig
import com.securex.buildlogic.installArchitectureGuard
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Out-of-process device tests. This APK is never a production app dependency. */
class AndroidTestConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.test")
        installArchitectureGuard()
        extensions.configure<TestExtension> {
            compileSdk = SecureXBuildConfig.COMPILE_SDK
            defaultConfig {
                minSdk = 28
                targetSdk = SecureXBuildConfig.TARGET_SDK
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            compileOptions {
                sourceCompatibility = SecureXBuildConfig.JAVA_VERSION
                targetCompatibility = SecureXBuildConfig.JAVA_VERSION
            }
        }
    }
}
