package io.github.version.ops.plugins.tagging

import io.github.version.ops.plugins.tagging.extensions.VersionTaggingExtension
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.eclipse.jgit.api.Git
import org.gradle.testfixtures.ProjectBuilder
import java.io.File
import java.nio.file.Files

class VersionTaggingPluginTest : FunSpec({

    test("sets tag version and strips leading v by default when working tree is clean") {
        val repoDir = Files.createTempDirectory("git-test-clean").toFile()
        try {
            Git.init().setDirectory(repoDir).call().use { git ->
                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
                git.add().addFilepattern(".gitignore").call()

                val sampleFile = File(repoDir, "file.txt")
                sampleFile.writeText("hello")
                git.add().addFilepattern("file.txt").call()
                git.commit().setMessage("Initial commit").call()

                git.tag().setName("v1.0.0").call()
            }

            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
            project.plugins.apply("version-ops-tagging")
            (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

            project.version shouldBe "1.0.0"
        } finally {
            repoDir.deleteRecursively()
        }
    }

    test("retains leading v when stripVPrefix is false") {
        val repoDir = Files.createTempDirectory("git-test-keep-v").toFile()
        try {
            Git.init().setDirectory(repoDir).call().use { git ->
                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
                git.add().addFilepattern(".gitignore").call()

                val sampleFile = File(repoDir, "file.txt")
                sampleFile.writeText("hello")
                git.add().addFilepattern("file.txt").call()
                git.commit().setMessage("Initial commit").call()

                git.tag().setName("v1.0.0").call()
            }

            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
            project.plugins.apply("version-ops-tagging")
            val ext = project.extensions.getByType(VersionTaggingExtension::class.java)
            ext.stripVPrefix.set(false)

            (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

            project.version shouldBe "v1.0.0"
        } finally {
            repoDir.deleteRecursively()
        }
    }

    test("increments patch to 1.0.1-SNAPSHOT when working tree is dirty after v1.0.0 tag") {
        val repoDir = Files.createTempDirectory("git-test-dirty").toFile()
        try {
            Git.init().setDirectory(repoDir).call().use { git ->
                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
                git.add().addFilepattern(".gitignore").call()

                val sampleFile = File(repoDir, "file.txt")
                sampleFile.writeText("hello")
                git.add().addFilepattern("file.txt").call()
                git.commit().setMessage("Initial commit").call()

                git.tag().setName("v1.0.0").call()

                // Modify tracked file (making working tree dirty)
                sampleFile.writeText("dirty change")
            }

            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
            project.plugins.apply("version-ops-tagging")
            (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

            project.version shouldBe "1.0.1-SNAPSHOT"
        } finally {
            repoDir.deleteRecursively()
        }
    }

    test("finds latest tag on branch history") {
        val repoDir = Files.createTempDirectory("git-test-branch").toFile()
        try {
            Git.init().setDirectory(repoDir).call().use { git ->
                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
                git.add().addFilepattern(".gitignore").call()

                val sampleFile = File(repoDir, "file.txt")
                sampleFile.writeText("v1 content")
                git.add().addFilepattern("file.txt").call()
                git.commit().setMessage("v1 commit").call()
                git.tag().setName("1.0.0").call()

                sampleFile.writeText("v2 content")
                git.add().addFilepattern("file.txt").call()
                git.commit().setMessage("v2 commit").call()
                git.tag().setName("2.0.0").call()
            }

            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
            project.plugins.apply("version-ops-tagging")
            (project as org.gradle.api.internal.project.ProjectInternal).evaluate()

            project.version shouldBe "2.0.0"
        } finally {
            repoDir.deleteRecursively()
        }
    }

    test("fallbacks to defaultVersion 0.0.0 when clean and 0.0.1-SNAPSHOT when dirty") {
        val repoDir = Files.createTempDirectory("git-test-notags").toFile()
        try {
            Git.init().setDirectory(repoDir).call().use { git ->
                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
                git.add().addFilepattern(".gitignore").call()

                val sampleFile = File(repoDir, "file.txt")
                sampleFile.writeText("hello")
                git.add().addFilepattern("file.txt").call()
                git.commit().setMessage("Initial commit").call()
            }

            val cleanProject = ProjectBuilder.builder().withProjectDir(repoDir).build()
            cleanProject.plugins.apply("version-ops-tagging")
            (cleanProject as org.gradle.api.internal.project.ProjectInternal).evaluate()
            cleanProject.version shouldBe "0.0.0"

            // Make dirty
            File(repoDir, "file.txt").writeText("dirty change")

            val dirtyProject = ProjectBuilder.builder().withProjectDir(repoDir).build()
            dirtyProject.plugins.apply("version-ops-tagging")
            (dirtyProject as org.gradle.api.internal.project.ProjectInternal).evaluate()
            dirtyProject.version shouldBe "0.0.1-SNAPSHOT"
        } finally {
            repoDir.deleteRecursively()
        }
    }

    test("works when applied to Settings") {
        val repoDir = Files.createTempDirectory("git-test-settings").toFile()
        try {
            Git.init().setDirectory(repoDir).call().use { git ->
                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
                git.add().addFilepattern(".gitignore").call()

                val sampleFile = File(repoDir, "file.txt")
                sampleFile.writeText("hello")
                git.add().addFilepattern("file.txt").call()
                git.commit().setMessage("Initial commit").call()

                git.tag().setName("v2.1.0").call()
            }

            val mockSettings = io.mockk.mockk<org.gradle.api.initialization.Settings>(relaxed = true)
            io.mockk.every { mockSettings.rootDir } returns repoDir

            val dummyProject = ProjectBuilder.builder().build()
            val extension = dummyProject.objects.newInstance(VersionTaggingExtension::class.java)
            val extensionsContainer = io.mockk.mockk<org.gradle.api.plugins.ExtensionContainer>(relaxed = true)
            io.mockk.every { mockSettings.extensions } returns extensionsContainer
            io.mockk.every { extensionsContainer.findByType(VersionTaggingExtension::class.java) } returns extension

            val mockGradle = io.mockk.mockk<org.gradle.api.invocation.Gradle>(relaxed = true)
            io.mockk.every { mockSettings.gradle } returns mockGradle

            val slot = io.mockk.slot<org.gradle.api.Action<in org.gradle.api.initialization.Settings>>()
            io.mockk.every { mockGradle.settingsEvaluated(capture(slot)) } answers {
                slot.captured.execute(mockSettings)
            }

            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
            val projectSlot = io.mockk.slot<org.gradle.api.Action<in org.gradle.api.Project>>()
            io.mockk.every { mockGradle.allprojects(capture(projectSlot)) } answers {
                projectSlot.captured.execute(project)
            }

            val plugin = VersionTaggingPlugin()
            plugin.apply(mockSettings)

            project.version shouldBe "2.1.0"
        } finally {
            repoDir.deleteRecursively()
        }
    }
})
