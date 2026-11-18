// Invocation-only temp directory, captured while configuring tasks for configuration-cache safety.
val verificationTemp = System.getProperty("java.io.tmpdir")
allprojects {
    tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
        systemProperty("java.io.tmpdir", verificationTemp)
        environment("TEMP", verificationTemp)
        environment("TMP", verificationTemp)
    }
}
