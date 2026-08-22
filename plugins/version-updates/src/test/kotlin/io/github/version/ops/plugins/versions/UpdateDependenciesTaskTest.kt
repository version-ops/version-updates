package io.github.version.ops.plugins.versions

import io.github.version.ops.plugins.versions.extensions.VersionsExtension
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.io.File
import org.gradle.testfixtures.ProjectBuilder
import kotlin.test.DefaultAsserter.fail

/**
 * A simple unit test for the 'org.example.greeting' plugin.
 */
class UpdateDependenciesTaskTest : FunSpec({

    test("plugin registers task with defaults") {
        val simplePath = object {}.javaClass.getResource("/simple")?.path ?: fail("unexpected")
        val simpleDir = File(simplePath)
        val project = ProjectBuilder.builder()
            .withProjectDir(simpleDir)
            .build()
        project.plugins.apply("version-ops-updates")
        project.repositories.mavenCentral()

        val extension = project.extensions.getByType(VersionsExtension::class.java)

        val task = project.tasks.findByName("updateDependencies") as? UpdateVersionsTask ?: fail("null task found")
        task.updateMajor.get() shouldBe false
        task.updateMinor.get() shouldBe true
        task.updatePatch.get() shouldBe true
        task.updatePrerelease.get() shouldBe false

        task.tomlFiles.files.map { it.name } shouldBe listOf("libs.versions.toml")

        task.run()
    }

})