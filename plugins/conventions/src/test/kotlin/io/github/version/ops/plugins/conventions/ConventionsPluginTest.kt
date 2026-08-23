package io.github.version.ops.plugins.conventions

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.gradle.plugin.devel.GradlePluginDevelopmentExtension
import org.gradle.plugins.ide.idea.model.IdeaModel
import org.gradle.testfixtures.ProjectBuilder

class ConventionsPluginTest : FunSpec({

    test("plugin creates testFunctional source set and task when java plugin applied") {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("java")
        project.plugins.apply("version-ops-project-conventions")
        (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

        val javaExtension = project.extensions.getByType(JavaPluginExtension::class.java)
        val sourceSet = javaExtension.sourceSets.findByName("testFunctional")
        sourceSet.shouldNotBeNull()

        val task = project.tasks.findByName("testFunctional") as? Test
        task.shouldNotBeNull()
        task.group shouldBe LifecycleBasePlugin.VERIFICATION_GROUP
        task.description shouldBe "Runs the functional tests."
        task.testClassesDirs shouldBe sourceSet.output.classesDirs
        task.classpath shouldBe sourceSet.runtimeClasspath

        val implConfig = project.configurations.getByName("testFunctionalImplementation")
        val testImpl = project.configurations.getByName("testImplementation")
        implConfig.extendsFrom shouldContain testImpl

        val runtimeConfig = project.configurations.getByName("testFunctionalRuntimeOnly")
        val testRuntime = project.configurations.getByName("testRuntimeOnly")
        runtimeConfig.extendsFrom shouldContain testRuntime
    }

    test("check task depends on testFunctional") {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("java")
        project.plugins.apply("version-ops-project-conventions")
        (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

        val checkTask = project.tasks.getByName(LifecycleBasePlugin.CHECK_TASK_NAME)
        val testFunctionalTask = project.tasks.getByName("testFunctional")
        checkTask.taskDependencies.getDependencies(checkTask) shouldContain testFunctionalTask
    }

    test("integrates with java-gradle-plugin") {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("java")
        project.plugins.apply("java-gradle-plugin")
        project.plugins.apply("version-ops-project-conventions")
        (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

        val gradlePlugin = project.extensions.getByType(GradlePluginDevelopmentExtension::class.java)
        val javaExtension = project.extensions.getByType(JavaPluginExtension::class.java)
        val sourceSet = javaExtension.sourceSets.getByName("testFunctional")

        gradlePlugin.testSourceSets shouldContain sourceSet
    }

    test("integrates with idea plugin") {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("java")
        project.plugins.apply("idea")
        project.plugins.apply("version-ops-project-conventions")
        (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

        val idea = project.extensions.getByType(IdeaModel::class.java)
        val javaExtension = project.extensions.getByType(JavaPluginExtension::class.java)
        val sourceSet = javaExtension.sourceSets.getByName("testFunctional")

        sourceSet.allSource.srcDirs.forEach { dir ->
            idea.module.testSources.files shouldContain dir
        }
    }

    test("supports custom functionalTestName via versionOps extension") {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("java")
        project.plugins.apply("version-ops-project-conventions")

        val extension = project.extensions.getByType(io.github.version.ops.plugins.conventions.extensions.ConventionsExtension::class.java)
        extension.functionalTestName.set("testFunctionalCustom")

        (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

        val javaExtension = project.extensions.getByType(JavaPluginExtension::class.java)
        val sourceSet = javaExtension.sourceSets.findByName("testFunctionalCustom")
        sourceSet.shouldNotBeNull()

        val task = project.tasks.findByName("testFunctionalCustom") as? Test
        task.shouldNotBeNull()
    }

    test("automatically adds junit-platform-launcher dependency when useJUnitPlatform is true") {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("java")
        project.plugins.apply("version-ops-project-conventions")
        (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

        val testRuntimeConfig = project.configurations.getByName("testRuntimeOnly")
        val launcherDep = testRuntimeConfig.dependencies.find { it.group == "org.junit.platform" && it.name == "junit-platform-launcher" }
        launcherDep.shouldNotBeNull()
    }

    test("skips junit-platform-launcher dependency when useJUnitPlatform is false") {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("java")
        project.plugins.apply("version-ops-project-conventions")
        val extension = project.extensions.getByType(io.github.version.ops.plugins.conventions.extensions.ConventionsExtension::class.java)
        extension.useJUnitPlatform.set(false)

        (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

        val testRuntimeConfig = project.configurations.getByName("testRuntimeOnly")
        val launcherDep = testRuntimeConfig.dependencies.find { it.group == "org.junit.platform" && it.name == "junit-platform-launcher" }
        launcherDep shouldBe null
    }

    test("disables functional test source set creation when enableFunctionalTestSourceSet is false") {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("version-ops-project-conventions")
        val extension = project.extensions.getByType(io.github.version.ops.plugins.conventions.extensions.ConventionsExtension::class.java)
        extension.enableFunctionalTestSourceSet.set(false)
        project.plugins.apply("java")

        (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

        val javaExtension = project.extensions.getByType(JavaPluginExtension::class.java)
        javaExtension.sourceSets.findByName("testFunctional") shouldBe null
    }

    test("automatically creates functional test source directories when createSourceDirectories is true") {
        val tempDir = java.nio.file.Files.createTempDirectory("create-src-dir-test").toFile()
        try {
            val project = ProjectBuilder.builder().withProjectDir(tempDir).build()
            project.plugins.apply("java")
            project.plugins.apply("version-ops-project-conventions")

            (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

            val javaExtension = project.extensions.getByType(JavaPluginExtension::class.java)
            val sourceSet = javaExtension.sourceSets.getByName("testFunctional")
            sourceSet.java.srcDirs.first().exists() shouldBe true
        } finally {
            tempDir.deleteRecursively()
        }
    }

    test("runs testFunctional task via GradleRunner") {
        val tempDir = java.nio.file.Files.createTempDirectory("functional-test-plugin-test").toFile()
        try {
            tempDir.resolve("settings.gradle.kts").writeText("")
            tempDir.resolve("build.gradle.kts").writeText(
                """
                plugins {
                    java
                    id("version-ops-project-conventions")
                }
                repositories {
                    mavenCentral()
                }
                dependencies {
                    testFunctionalImplementation("org.junit.jupiter:junit-jupiter-api:5.10.2")
                    testFunctionalRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.2")
                    testFunctionalRuntimeOnly("org.junit.platform:junit-platform-launcher")
                }
                """.trimIndent()
            )
            val functionalTestDir = tempDir.resolve("src/testFunctional/java")
            functionalTestDir.mkdirs()
            functionalTestDir.resolve("SampleTest.java").writeText(
                """
                import org.junit.jupiter.api.Test;
                public class SampleTest {
                    @Test
                    void sample() {
                        System.out.println("Hello from functional test!");
                    }
                }
                """.trimIndent()
            )

            val result = org.gradle.testkit.runner.GradleRunner.create()
                .withProjectDir(tempDir)
                .withPluginClasspath()
                .withArguments("testFunctional", "--info")
                .forwardOutput()
                .build()

            result.task(":testFunctional")?.outcome shouldBe org.gradle.testkit.runner.TaskOutcome.SUCCESS
        } finally {
            tempDir.deleteRecursively()
        }
    }
})
