// Local verification helper for machines with limited Windows commit/pagefile space.
allprojects {
    tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
        minHeapSize = "32m"
        maxHeapSize = "256m"
        jvmArgs("-XX:ActiveProcessorCount=2", "-XX:+UseSerialGC")
    }
}
