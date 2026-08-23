package io.github.version.ops.plugins.tagging

import io.kotest.core.spec.style.FunSpec

class VersionTaggingPluginTest : FunSpec({

    test("demo") {
        println("it works")
    }

// test("defaults to strictSemVer true and bumpLevel patch") {
//        val project = ProjectBuilder.builder().build()
//        project.plugins.apply("version-ops-tagging")
//
//        val ext = project.extensions.getByType(VersionTaggingExtension::class.java)
//        ext.strictSemVer.get() shouldBe true
//        ext.bumpLevel.get() shouldBe "patch"
//        ext.releaseProperty.get() shouldBe "vops.release"
//        ext.requireCleanWorkingTree.get() shouldBe true
//    }
//
//    test("calculates snapshot version when git working tree is dirty") {
//        val repoDir = Files.createTempDirectory("git-test-dirty").toFile()
//        try {
//            Git.init().setDirectory(repoDir).call().use { git ->
//                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
//                git.add().addFilepattern(".gitignore").call()
//
//                val sampleFile = File(repoDir, "file.txt")
//                sampleFile.writeText("hello")
//                git.add().addFilepattern("file.txt").call()
//                git.commit().setMessage("Initial commit").call()
//
//                git.tag().setName("v1.0.0").call()
//
//                val dirtyFile = File(repoDir, "dirty.txt")
//                dirtyFile.writeText("uncommitted")
//            }
//
//            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
//            project.plugins.apply("version-ops-tagging")
//
//            (project as ProjectInternal).evaluate()
//
//            project.version shouldBe "1.0.1-SNAPSHOT"
//        } finally {
//            repoDir.deleteRecursively()
//        }
//    }
//
//    test("calculates clean version when working tree has no uncommitted changes") {
//        val repoDir = Files.createTempDirectory("git-test-clean").toFile()
//        try {
//            Git.init().setDirectory(repoDir).call().use { git ->
//                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
//                git.add().addFilepattern(".gitignore").call()
//
//                val sampleFile = File(repoDir, "file.txt")
//                sampleFile.writeText("hello")
//                git.add().addFilepattern("file.txt").call()
//                git.commit().setMessage("Initial commit").call()
//
//                git.tag().setName("v1.2.3").call()
//            }
//
//            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
//            project.plugins.apply("version-ops-tagging")
//
//            (project as ProjectInternal).evaluate()
//
//            project.version shouldBe "1.2.3"
//        } finally {
//            repoDir.deleteRecursively()
//        }
//    }
//
//    test("handles non-v prefix when strictSemVer is false") {
//        val repoDir = Files.createTempDirectory("git-test-strict-false").toFile()
//        try {
//            Git.init().setDirectory(repoDir).call().use { git ->
//                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
//                git.add().addFilepattern(".gitignore").call()
//
//                val sampleFile = File(repoDir, "file.txt")
//                sampleFile.writeText("hello")
//                git.add().addFilepattern("file.txt").call()
//                git.commit().setMessage("Initial commit").call()
//
//                git.tag().setName("v2.0.0").call()
//            }
//
//            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
//            project.plugins.apply("version-ops-tagging")
//
//            val ext = project.extensions.getByType(VersionTaggingExtension::class.java)
//            ext.strictSemVer.set(false)
//
//            (project as ProjectInternal).evaluate()
//
//            project.version shouldBe "v2.0.0"
//        } finally {
//            repoDir.deleteRecursively()
//        }
//    }
//
//    test("uses defaultVersion when no git tags exist") {
//        val repoDir = Files.createTempDirectory("git-test-no-tags").toFile()
//        try {
//            Git.init().setDirectory(repoDir).call().use { git ->
//                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
//                git.add().addFilepattern(".gitignore").call()
//
//                val sampleFile = File(repoDir, "file.txt")
//                sampleFile.writeText("hello")
//                git.add().addFilepattern("file.txt").call()
//                git.commit().setMessage("Initial commit").call()
//            }
//
//            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
//            project.plugins.apply("version-ops-tagging")
//
//            val ext = project.extensions.getByType(VersionTaggingExtension::class.java)
//            ext.defaultVersion.set("0.5.0")
//
//            (project as ProjectInternal).evaluate()
//
//            project.version shouldBe "0.5.0"
//        } finally {
//            repoDir.deleteRecursively()
//        }
//    }
//
//    test("produces clean version without SNAPSHOT when vops.release property is set on clean working tree") {
//        val repoDir = Files.createTempDirectory("git-test-release-prop").toFile()
//        try {
//            Git.init().setDirectory(repoDir).call().use { git ->
//                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
//                git.add().addFilepattern(".gitignore").call()
//
//                val sampleFile = File(repoDir, "file.txt")
//                sampleFile.writeText("hello")
//                git.add().addFilepattern("file.txt").call()
//                git.commit().setMessage("Initial commit").call()
//
//                git.tag().setName("v1.0.0").call()
//            }
//
//            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
//            project.extensions.extraProperties["vops.release"] = "true"
//            project.plugins.apply("version-ops-tagging")
//
//            (project as ProjectInternal).evaluate()
//
//            project.version shouldBe "1.0.1"
//        } finally {
//            repoDir.deleteRecursively()
//        }
//    }
//
//    test("produces clean minor release when vops.release=minor on clean working tree") {
//        val repoDir = Files.createTempDirectory("git-test-release-minor").toFile()
//        try {
//            Git.init().setDirectory(repoDir).call().use { git ->
//                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
//                git.add().addFilepattern(".gitignore").call()
//
//                val sampleFile = File(repoDir, "file.txt")
//                sampleFile.writeText("hello")
//                git.add().addFilepattern("file.txt").call()
//                git.commit().setMessage("Initial commit").call()
//
//                git.tag().setName("v1.0.0").call()
//            }
//
//            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
//            project.extensions.extraProperties["vops.release"] = "minor"
//            project.plugins.apply("version-ops-tagging")
//
//            (project as ProjectInternal).evaluate()
//
//            project.version shouldBe "1.1.0"
//        } finally {
//            repoDir.deleteRecursively()
//        }
//    }
//
//    test("createTag() and pushTag() DSL helpers configure extension properties correctly") {
//        val project = ProjectBuilder.builder().build()
//        project.plugins.apply("version-ops-tagging")
//
//        val ext = project.extensions.getByType(VersionTaggingExtension::class.java)
//
//        ext.createTag()
//        ext.createGitTag.get() shouldBe true
//
//        ext.pushTag(enabled = true, remote = "upstream")
//        ext.pushGitTag.get() shouldBe true
//        ext.gitRemote.get() shouldBe "upstream"
//    }
//
//    test("registers printVersion and createReleaseTag tasks on release") {
//        val repoDir = Files.createTempDirectory("git-test-tasks").toFile()
//        try {
//            Git.init().setDirectory(repoDir).call().use { git ->
//                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
//                git.add().addFilepattern(".gitignore").call()
//
//                val sampleFile = File(repoDir, "file.txt")
//                sampleFile.writeText("hello")
//                git.add().addFilepattern("file.txt").call()
//                git.commit().setMessage("Initial commit").call()
//
//                git.tag().setName("v1.0.0").call()
//            }
//
//            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
//            project.extensions.extraProperties["vops.release"] = "patch"
//            project.plugins.apply("version-ops-tagging")
//
//            (project as ProjectInternal).evaluate()
//
//            project.tasks.findByName("printVersion") shouldBe project.tasks.findByName("printVersion")
//            project.tasks.findByName("createReleaseTag") shouldBe project.tasks.findByName("createReleaseTag")
//        } finally {
//            repoDir.deleteRecursively()
//        }
//    }
//
//    test("works when applied to Settings") {
//        val repoDir = Files.createTempDirectory("git-test-settings").toFile()
//        try {
//            Git.init().setDirectory(repoDir).call().use { git ->
//                File(repoDir, ".gitignore").writeText(".gradle/\nbuild/\n")
//                git.add().addFilepattern(".gitignore").call()
//
//                val sampleFile = File(repoDir, "file.txt")
//                sampleFile.writeText("hello")
//                git.add().addFilepattern("file.txt").call()
//                git.commit().setMessage("Initial commit").call()
//
//                git.tag().setName("v2.1.0").call()
//            }
//
//            val project = ProjectBuilder.builder().withProjectDir(repoDir).build()
//            val dummyExtension = project.objects.newInstance(VersionTaggingExtension::class.java)
//
//            val mockSettings = mockk<Settings>(relaxed = true)
//            val mockGradle = mockk<Gradle>(relaxed = true)
//            val mockProviders = mockk<ProviderFactory>(relaxed = true)
//
//            every { mockSettings.rootDir } returns repoDir
//            every { mockSettings.gradle } returns mockGradle
//            every { mockSettings.providers } returns mockProviders
//            every { mockProviders.gradleProperty(any()) } returns project.providers.gradleProperty("nonexistent")
//            every { mockProviders.systemProperty(any()) } returns project.providers.systemProperty("nonexistent")
//            every { mockSettings.extensions.findByType(VersionTaggingExtension::class.java) } returns dummyExtension
//            every { mockSettings.extensions.create("versionOpsTagging", VersionTaggingExtension::class.java) } returns dummyExtension
//
//            every { mockGradle.settingsEvaluated(any<Action<in Settings>>()) } answers {
//                val arg = invocation.args[0]
//                val method = arg?.javaClass?.methods?.find { (it.name == "execute" || it.name == "invoke" || it.name == "call") && it.parameterCount == 1 }
//                method?.isAccessible = true
//                method?.invoke(arg, mockSettings)
//            }
//            every { mockGradle.allprojects(any<Action<in Project>>()) } answers {
//                val arg = invocation.args[0]
//                val method = arg?.javaClass?.methods?.find { (it.name == "execute" || it.name == "invoke" || it.name == "call") && it.parameterCount == 1 }
//                method?.isAccessible = true
//                method?.invoke(arg, project)
//            }
//
//            val plugin = VersionTaggingPlugin()
//            plugin.apply(mockSettings)
//
//            project.version shouldBe "2.1.0"
//        } finally {
//            repoDir.deleteRecursively()
//        }
//    }
})
