package io.github.version.ops.plugins.conventions

import io.github.version.ops.plugins.conventions.extensions.ConventionsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.gradle.plugin.devel.GradlePluginDevelopmentExtension
import org.gradle.plugins.ide.idea.model.IdeaModel

@Suppress("Unused")
class ConventionProjectPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.findByType(ConventionsExtension::class.java)
            ?: project.extensions.create("conventions", ConventionsExtension::class.java)

        fun setupFunctionalTest(name: String) {
            val javaExtension = project.extensions.getByType(JavaPluginExtension::class.java)
            val functionalTestSourceSet = javaExtension.sourceSets.maybeCreate(name)

            if (extension.createSourceDirectories.get()) {
                functionalTestSourceSet.allSource.srcDirs.forEach { dir ->
                    if (!dir.exists()) {
                        dir.mkdirs()
                    }
                }
            }

            project.configurations.named(functionalTestSourceSet.implementationConfigurationName).configure {
                project.configurations.findByName(JavaPlugin.TEST_IMPLEMENTATION_CONFIGURATION_NAME)?.let { testImpl ->
                    it.extendsFrom(testImpl)
                }
            }

            project.configurations.named(functionalTestSourceSet.runtimeOnlyConfigurationName).configure {
                project.configurations.findByName(JavaPlugin.TEST_RUNTIME_ONLY_CONFIGURATION_NAME)?.let { testRuntime ->
                    it.extendsFrom(testRuntime)
                }
            }

            if (project.tasks.findByName(name) == null) {
                val testFunctionalTask = project.tasks.register(name, Test::class.java) { task ->
                    task.group = LifecycleBasePlugin.VERIFICATION_GROUP
                    task.description = "Runs the functional tests."
                    task.testClassesDirs = functionalTestSourceSet.output.classesDirs
                    task.classpath = functionalTestSourceSet.runtimeClasspath
                }

                project.tasks.matching { it.name == LifecycleBasePlugin.CHECK_TASK_NAME }.configureEach { checkTask ->
                    checkTask.dependsOn(testFunctionalTask)
                }
            }

            project.pluginManager.withPlugin("java-gradle-plugin") {
                val gradlePlugin = project.extensions.findByType(GradlePluginDevelopmentExtension::class.java)
                gradlePlugin?.testSourceSets(functionalTestSourceSet)
            }

            if (extension.configureIdea.get()) {
                project.pluginManager.apply("idea")
                project.pluginManager.withPlugin("idea") {
                    val idea = project.extensions.findByType(IdeaModel::class.java)
                    idea?.module?.testSources?.from(functionalTestSourceSet.allSource.srcDirs)
                    idea?.module?.testResources?.from(functionalTestSourceSet.resources.srcDirs)
                }
            }
        }

        // Only set up conventions when java (or kotlin-jvm / java-library) plugin is applied
        project.pluginManager.withPlugin("java") {
            // Configure all Test tasks to use JUnit Platform if enabled
            project.tasks.withType(Test::class.java).configureEach { task ->
                if (extension.useJUnitPlatform.get()) {
                    task.useJUnitPlatform()
                }
            }

            // Apply for default name ("testFunctional") immediately if enabled
            if (extension.enableFunctionalTestSourceSet.get()) {
                setupFunctionalTest("testFunctional")
            }

            project.afterEvaluate {
                if (extension.useJUnitPlatform.get()) {
                    project.dependencies.add(
                        JavaPlugin.TEST_RUNTIME_ONLY_CONFIGURATION_NAME,
                        "org.junit.platform:junit-platform-launcher"
                    )
                }

                if (extension.enableFunctionalTestSourceSet.get()) {
                    val configuredName = extension.functionalTestName.get()
                    if (configuredName != "testFunctional") {
                        setupFunctionalTest(configuredName)
                    }
                }
            }
        }
    }
}
