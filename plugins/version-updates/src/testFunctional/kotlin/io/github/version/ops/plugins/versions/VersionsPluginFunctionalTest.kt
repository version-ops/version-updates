package io.github.version.ops.plugins.versions

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.string.shouldContain
import java.io.File
import org.gradle.testkit.runner.GradleRunner
import kotlin.io.path.Path
import kotlin.io.path.createDirectory
import kotlin.io.path.div
import kotlin.io.path.exists

class VersionsPluginFunctionalTest : FunSpec({

    lateinit var projectDir: File
    lateinit var buildFile: File
    lateinit var settingsFile: File
    lateinit var tomlFile: File

    beforeTest {
        val projectPath = Path("/tmp/simple-gradle")
        if (!projectPath.exists()) projectPath.createDirectory()
        val gradleDir = projectPath / "gradle"
        if (!gradleDir.exists()) gradleDir.createDirectory()

        projectDir = projectPath.toFile()
        buildFile = projectDir.resolve("build.gradle.kts")
        settingsFile = projectDir.resolve("settings.gradle.kts")
        tomlFile = projectDir.resolve("gradle/libs.versions.toml")
    }

    afterTest {
//        projectDir.deleteRecursively()
    }

    test("Simple update") {
        // Set up the test build
        settingsFile.writeText("")
        buildFile.writeText(
            """
            plugins {
                java
                id("version-ops-updates")
            }

            repositories {
                mavenCentral()
            }

            dependencies {
               testImplementation(libs.slf4j.simple)
            }
        """.trimIndent()
        )
        tomlFile.writeText(
            """
            [versions]
            slf4j = "1.7.35"

            [libraries]
            slf4j-simple = { module = "org.slf4j:slf4j-simple", version.ref = "slf4j" }
        """.trimIndent()
        )

        // Run the build
        val runner = GradleRunner.create()
        runner.forwardOutput()
        runner.withPluginClasspath()
        runner.withArguments("updateDependencies")
        runner.withProjectDir(projectDir)
        val result = runner.build()

        result.output shouldContain "[libs.versions.toml] slf4j: \uD83D\uDE80 1.7.35 ->"
    }
})