// Included builds have their own lock state. Keep plugin compile/test graphs reproducible too.
allprojects {
    dependencyLocking { lockMode.set(LockMode.STRICT) }
    configurations.configureEach {
        if (name.lowercase().let {
                it.endsWith("compileclasspath") || it.endsWith("runtimeclasspath")
            }
        ) {
            resolutionStrategy.activateDependencyLocking()
        }
    }
}
