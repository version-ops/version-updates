package io.github.version.ops.plugins.versions.util

import io.github.version.ops.plugins.versions.util.GradleRepositories.findRepositories
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.io.File
import java.net.URI
import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.testfixtures.ProjectBuilder
import kotlin.test.DefaultAsserter

/**
 * A simple unit test for the 'org.example.greeting' plugin.
 */
class GradleRepositoriesTest : FunSpec({

    test("plugin registers task with defaults") {
        val simplePath = object {}.javaClass.getResource("/simple")?.path ?: DefaultAsserter.fail("unexpected")
        val simpleDir = File(simplePath)
        val project = ProjectBuilder.builder()
            .withProjectDir(simpleDir)
            .build()
        project.plugins.apply("version-ops-updates")
        project.repositories.mavenLocal()
        project.repositories.mavenCentral()

        val repos = findRepositories(project, MavenArtifactRepository::class.java)
        repos.size shouldBe 2

        val urls = repos.map { it.url.toString() }
        urls.size shouldBe 2
    }

    test("can find repos in subprojects") {
        val rootProject = ProjectBuilder.builder()
            .build()
        rootProject.plugins.apply("version-ops-updates")
        rootProject.repositories.mavenLocal()
        rootProject.repositories.mavenCentral()

        val subProjectA = ProjectBuilder.builder()
            .withName("core")
            .withParent(rootProject)
            .build()
        subProjectA.repositories.maven {
            it.url = URI.create("https://myorg.com/maven2")
        }
        val repos = findRepositories(rootProject, MavenArtifactRepository::class.java)
        repos.size shouldBe 3

        val urls = repos.map { it.url.toString() }
        urls.size shouldBe 3
        urls.find { it == "https://myorg.com/maven2" } shouldNotBe null
    }

    test("bad repositories") {
        val rootProject = ProjectBuilder.builder()
            .build()
        rootProject.plugins.apply("version-ops-updates")
        rootProject.repositories.maven { it.url = URI.create("https://myorg.com") }

        val repos = findRepositories(rootProject, MavenArtifactRepository::class.java)
        repos.first().url shouldBe URI.create("https://myorg.com")
    }

})