// core:testing: shared fakes and test rules, used only from test source sets (testImplementation).
plugins {
    alias(libs.plugins.securex.jvm.library)
}

dependencies {
    api(project(":core:domain"))
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
