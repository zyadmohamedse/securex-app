// Local verification helper for machines with limited Windows commit/pagefile space.
allprojects {
    // The app suite loads four Android SDKs and renders Compose galleries in one JVM.
    val testHeap = if (path == ":app") "640m" else "256m"
    tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
        minHeapSize = "32m"
        maxHeapSize = testHeap
        jvmArgs("-XX:ActiveProcessorCount=2", "-XX:+UseSerialGC")
    }
}
