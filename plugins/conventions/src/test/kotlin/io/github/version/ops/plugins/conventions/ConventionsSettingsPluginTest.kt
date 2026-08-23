package io.github.version.ops.plugins.conventions

import io.github.version.ops.plugins.conventions.extensions.ConventionsSettingsExtension
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.gradle.api.Action
import org.gradle.api.initialization.ProjectDescriptor
import org.gradle.api.initialization.Settings
import org.gradle.api.invocation.Gradle
import java.io.File
import java.lang.reflect.Proxy
import java.nio.file.Files

class ConventionsSettingsPluginTest : FunSpec({

    test("auto-detects subproject.name.gradle.kts") {
        val tempDir = Files.createTempDirectory("settings-auto-detect-test-1").toFile()
        try {
            val sub1Dir = File(tempDir, "sub1").apply { mkdirs() }
            File(sub1Dir, "sub1.gradle.kts").writeText("// custom build file")

            var setBuildFileName: String? = null

            val subproject = Proxy.newProxyInstance(
                ProjectDescriptor::class.java.classLoader,
                arrayOf(ProjectDescriptor::class.java)
            ) { _, method, args ->
                when (method.name) {
                    "getName" -> "sub1"
                    "getPath" -> ":sub1"
                    "getProjectDir" -> sub1Dir
                    "getChildren" -> emptySet<ProjectDescriptor>()
                    "setBuildFileName" -> {
                        setBuildFileName = args[0] as String
                        null
                    }
                    else -> null
                }
            } as ProjectDescriptor

            val rootProject = Proxy.newProxyInstance(
                ProjectDescriptor::class.java.classLoader,
                arrayOf(ProjectDescriptor::class.java)
            ) { _, method, _ ->
                when (method.name) {
                    "getChildren" -> setOf(subproject)
                    else -> null
                }
            } as ProjectDescriptor

            var settingsEvaluatedAction: Action<Settings>? = null

            val gradleMock = Proxy.newProxyInstance(
                Gradle::class.java.classLoader,
                arrayOf(Gradle::class.java)
            ) { _, method, args ->
                when (method.name) {
                    "settingsEvaluated" -> {
                        @Suppress("UNCHECKED_CAST")
                        settingsEvaluatedAction = args[0] as Action<Settings>
                        null
                    }
                    else -> null
                }
            } as Gradle

            val extensionsContainer = org.gradle.testfixtures.ProjectBuilder.builder().build().extensions

            val settings = Proxy.newProxyInstance(
                Settings::class.java.classLoader,
                arrayOf(Settings::class.java)
            ) { _, method, _ ->
                when (method.name) {
                    "getRootProject" -> rootProject
                    "getRootDir" -> tempDir
                    "getGradle" -> gradleMock
                    "getExtensions" -> extensionsContainer
                    else -> null
                }
            } as Settings

            val plugin = ConventionsSettingsPlugin()
            plugin.apply(settings)

            settingsEvaluatedAction?.execute(settings)

            setBuildFileName shouldBe "sub1.gradle.kts"
        } finally {
            tempDir.deleteRecursively()
        }
    }

    test("auto-detects build.gradle.kts when module named build file does not exist") {
        val tempDir = Files.createTempDirectory("settings-auto-detect-test-2").toFile()
        try {
            val sub2Dir = File(tempDir, "sub2").apply { mkdirs() }
            File(sub2Dir, "build.gradle.kts").writeText("// default build file")

            var setBuildFileName: String? = null

            val subproject = Proxy.newProxyInstance(
                ProjectDescriptor::class.java.classLoader,
                arrayOf(ProjectDescriptor::class.java)
            ) { _, method, args ->
                when (method.name) {
                    "getName" -> "sub2"
                    "getPath" -> ":sub2"
                    "getProjectDir" -> sub2Dir
                    "getChildren" -> emptySet<ProjectDescriptor>()
                    "setBuildFileName" -> {
                        setBuildFileName = args[0] as String
                        null
                    }
                    else -> null
                }
            } as ProjectDescriptor

            val rootProject = Proxy.newProxyInstance(
                ProjectDescriptor::class.java.classLoader,
                arrayOf(ProjectDescriptor::class.java)
            ) { _, method, _ ->
                when (method.name) {
                    "getChildren" -> setOf(subproject)
                    else -> null
                }
            } as ProjectDescriptor

            var settingsEvaluatedAction: Action<Settings>? = null

            val gradleMock = Proxy.newProxyInstance(
                Gradle::class.java.classLoader,
                arrayOf(Gradle::class.java)
            ) { _, method, args ->
                when (method.name) {
                    "settingsEvaluated" -> {
                        @Suppress("UNCHECKED_CAST")
                        settingsEvaluatedAction = args[0] as Action<Settings>
                        null
                    }
                    else -> null
                }
            } as Gradle

            val extensionsContainer = org.gradle.testfixtures.ProjectBuilder.builder().build().extensions

            val settings = Proxy.newProxyInstance(
                Settings::class.java.classLoader,
                arrayOf(Settings::class.java)
            ) { _, method, _ ->
                when (method.name) {
                    "getRootProject" -> rootProject
                    "getRootDir" -> tempDir
                    "getGradle" -> gradleMock
                    "getExtensions" -> extensionsContainer
                    else -> null
                }
            } as Settings

            val plugin = ConventionsSettingsPlugin()
            plugin.apply(settings)

            settingsEvaluatedAction?.execute(settings)

            setBuildFileName shouldBe "build.gradle.kts"
        } finally {
            tempDir.deleteRecursively()
        }
    }

    test("does not change buildFileName when flag is set to false") {
        val tempDir = Files.createTempDirectory("settings-auto-detect-test-3").toFile()
        try {
            val sub3Dir = File(tempDir, "sub3").apply { mkdirs() }
            File(sub3Dir, "sub3.gradle.kts").writeText("// custom build file")

            var setBuildFileName: String? = null

            val subproject = Proxy.newProxyInstance(
                ProjectDescriptor::class.java.classLoader,
                arrayOf(ProjectDescriptor::class.java)
            ) { _, method, args ->
                when (method.name) {
                    "getName" -> "sub3"
                    "getPath" -> ":sub3"
                    "getProjectDir" -> sub3Dir
                    "getChildren" -> emptySet<ProjectDescriptor>()
                    "setBuildFileName" -> {
                        setBuildFileName = args[0] as String
                        null
                    }
                    else -> null
                }
            } as ProjectDescriptor

            val rootProject = Proxy.newProxyInstance(
                ProjectDescriptor::class.java.classLoader,
                arrayOf(ProjectDescriptor::class.java)
            ) { _, method, _ ->
                when (method.name) {
                    "getChildren" -> setOf(subproject)
                    else -> null
                }
            } as ProjectDescriptor

            var settingsEvaluatedAction: Action<Settings>? = null

            val gradleMock = Proxy.newProxyInstance(
                Gradle::class.java.classLoader,
                arrayOf(Gradle::class.java)
            ) { _, method, args ->
                when (method.name) {
                    "settingsEvaluated" -> {
                        @Suppress("UNCHECKED_CAST")
                        settingsEvaluatedAction = args[0] as Action<Settings>
                        null
                    }
                    else -> null
                }
            } as Gradle

            val extensionsContainer = org.gradle.testfixtures.ProjectBuilder.builder().build().extensions

            val settings = Proxy.newProxyInstance(
                Settings::class.java.classLoader,
                arrayOf(Settings::class.java)
            ) { _, method, _ ->
                when (method.name) {
                    "getRootProject" -> rootProject
                    "getRootDir" -> tempDir
                    "getGradle" -> gradleMock
                    "getExtensions" -> extensionsContainer
                    else -> null
                }
            } as Settings

            val plugin = ConventionsSettingsPlugin()
            plugin.apply(settings)

            val ext = settings.extensions.getByType(ConventionsSettingsExtension::class.java)
            ext.applyKtsBuildFileNames.set(false)

            settingsEvaluatedAction?.execute(settings)

            setBuildFileName shouldBe null
        } finally {
            tempDir.deleteRecursively()
        }
    }
})
