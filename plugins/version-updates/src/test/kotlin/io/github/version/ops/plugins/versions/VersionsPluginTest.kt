package io.github.version.ops.plugins.versions

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.gradle.testfixtures.ProjectBuilder
import kotlin.test.DefaultAsserter.fail

/**
 * A simple unit test for the 'org.example.greeting' plugin.
 */
class VersionsPluginTest : FunSpec({

    test("plugin registers task with defaults") {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("version-ops-updates")

        val task = project.tasks.findByName("updateDependencies") ?: fail("null task found")
        val checkTask = task as UpdateVersionsTask
        checkTask.updateMajor.get() shouldBe false
        checkTask.updateMinor.get() shouldBe true
        checkTask.updatePatch.get() shouldBe true
        checkTask.updatePrerelease.get() shouldBe false
    }
//
//    test("extension allows configuring groups") {
//        val project = ProjectBuilder.builder().build()
//        project.plugins.apply("waveskimmer-versions")
//
//        val extension =
//            project.extensions.getByType(io.github.version.ops.plugins.versions.extensions.VersionsExtension::class.java)
//        extension.groups.create("spring") { group ->
//            group.includes.set(listOf("org.springframework.*"))
//            group.updateMajor.set(true)
//            group.updateMinor.set(true)
//        }
//
//        extension.groups.size shouldBe 1
//        val springGroup = extension.groups.getByName("spring")
//        springGroup.name shouldBe "spring"
//        springGroup.includes.get() shouldBe listOf("org.springframework.*")
//        springGroup.updateMajor.get() shouldBe true
//        springGroup.updateMinor.get() shouldBe true
//    }
})