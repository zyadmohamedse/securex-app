pluginManagement {
    // Our own convention plugins (shared build recipes) live in build-logic/.
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "SecureX"

include(":app")

include(":core:model")
include(":core:domain")
include(":core:ml")
include(":core:data")
include(":core:designsystem")
include(":core:ui")
include(":core:testing")

include(":feature:onboarding")
include(":feature:home")
include(":feature:analyze")
include(":feature:settings")
include(":feature:urlscanner")
include(":feature:smsscanner")
include(":feature:wifianalyzer")
include(":feature:permissioninspector")
include(":feature:securityscore")
include(":feature:awareness")
