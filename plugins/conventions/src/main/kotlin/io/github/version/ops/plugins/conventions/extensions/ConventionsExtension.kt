package io.github.version.ops.plugins.conventions.extensions

import org.gradle.api.provider.Property

abstract class ConventionsExtension {
    /**
     * Enables functional test source set creation, task registration, and plugin development integration.
     * Defaults to true.
     */
    abstract val enableFunctionalTestSourceSet: Property<Boolean>

    /**
     * The name of the functional test source set and task.
     * Defaults to "testFunctional" so that main, test, and testFunctional sort alphabetically in the IDE.
     */
    abstract val functionalTestName: Property<String>

    /**
     * Enables automatic creation of functional test source directories on disk if missing.
     * Defaults to true.
     */
    abstract val createSourceDirectories: Property<Boolean>

    /**
     * Enables automatic JUnit Platform configuration (`useJUnitPlatform()`) for all `Test` tasks
     * and adds `org.junit.platform:junit-platform-launcher` dependency to `testRuntimeOnly`.
     * Defaults to true.
     */
    abstract val useJUnitPlatform: Property<Boolean>

    /**
     * Enables automatic configuration of test sources for IntelliJ IDEA (`idea`).
     * Defaults to true.
     */
    abstract val configureIdea: Property<Boolean>

    init {
        enableFunctionalTestSourceSet.convention(true)
        functionalTestName.convention("testFunctional")
        createSourceDirectories.convention(true)
        useJUnitPlatform.convention(true)
        configureIdea.convention(true)
    }
}
