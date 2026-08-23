package io.github.version.ops.plugins.tagging

import io.github.version.ops.plugins.tagging.extensions.VersionTaggingExtension
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.Constants
import org.eclipse.jgit.lib.ObjectId
import org.eclipse.jgit.revwalk.RevCommit
import org.eclipse.jgit.revwalk.RevWalk
import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.initialization.Settings
import org.gradle.api.plugins.PluginAware
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.UntrackedTask
import java.io.File

@UntrackedTask(because = "Always print version to console output on build execution")
abstract class PrintVersionTask : DefaultTask() {
    @get:Input
    abstract val versionString: Property<String>

    @TaskAction
    fun printVersion() {
        logger.lifecycle(">> Version: ${versionString.get()}")
    }
}

@Suppress("Unused")
class VersionTaggingPlugin : Plugin<PluginAware> {
    override fun apply(target: PluginAware) {
        when (target) {
            is Settings -> applySettings(target)
            is Project -> applyProject(target)
            else -> throw IllegalArgumentException("VersionTaggingPlugin cannot be applied to target of type ${target.javaClass.name}")
        }
    }

    private fun applySettings(settings: Settings) {
        val extension = settings.extensions.findByType(VersionTaggingExtension::class.java)
            ?: settings.extensions.create("versionOps", VersionTaggingExtension::class.java)

        settings.gradle.settingsEvaluated {
            val rootDir = settings.rootDir
            val logger = org.gradle.api.logging.Logging.getLogger(VersionTaggingPlugin::class.java)

            val defaultVer = extension.defaultVersion.get()
            val stripV = extension.stripVPrefix.get()
            val logVer = extension.logVersion.get()

            val calculatedVersion = calculateVersion(rootDir, defaultVer, stripV, logger)

            settings.gradle.allprojects { project ->
                project.version = calculatedVersion
                if (logVer && project == project.rootProject) {
                    registerVersionLogging(project, calculatedVersion)
                }
            }
        }
    }

    private fun applyProject(project: Project) {
        val extension = project.extensions.findByType(VersionTaggingExtension::class.java)
            ?: project.extensions.create("versionOps", VersionTaggingExtension::class.java)

        project.afterEvaluate {
            val defaultVer = extension.defaultVersion.get()
            val stripV = extension.stripVPrefix.get()
            val logVer = extension.logVersion.get()

            val calculatedVersion = calculateVersion(project.rootDir, defaultVer, stripV, project.logger)
            project.version = calculatedVersion
            if (logVer && project == project.rootProject) {
                registerVersionLogging(project, calculatedVersion)
            }
        }
    }

    private fun calculateVersion(rootDir: File, defaultVer: String, stripV: Boolean, logger: org.gradle.api.logging.Logger): String {
        val gitDir = findGitDir(rootDir) ?: run {
            logger.info("VersionTaggingPlugin: No .git directory found starting from $rootDir")
            return "${incrementPatch(defaultVer)}-SNAPSHOT"
        }

        return try {
            Git.open(gitDir).use { git ->
                val repo = git.repository
                val status = git.status().call()

                val hasTrackedChanges = status.hasUncommittedChanges()
                val untrackedProjectFiles = status.untracked.filterNot { path ->
                    path.startsWith(".gradle") || path.startsWith("build") || path.contains("userHome")
                }
                val isClean = !hasTrackedChanges && untrackedProjectFiles.isEmpty()

                val headId = repo.resolve(Constants.HEAD)
                val rawTag = findLatestTagOnBranch(git, headId)

                val baseVersion = if (rawTag != null) {
                    if (stripV) {
                        rawTag.removePrefix("v").removePrefix("V")
                    } else {
                        rawTag
                    }
                } else {
                    defaultVer
                }

                if (isClean) {
                    baseVersion
                } else {
                    "${incrementPatch(baseVersion)}-SNAPSHOT"
                }
            }
        } catch (e: Exception) {
            logger.warn("VersionTaggingPlugin: Could not determine version from Git: ${e.message}")
            "${defaultVer}-SNAPSHOT"
        }
    }

    private fun registerVersionLogging(project: Project, calculatedVersion: String) {
        // Print during evaluation phase
        project.logger.lifecycle(">> Version: $calculatedVersion")

        // Register printVersion task to guarantee console output even when Gradle Configuration Cache is reused
        if (project.tasks.findByName("printVersion") == null) {
            val printTask = project.tasks.register("printVersion", PrintVersionTask::class.java) { task ->
                task.versionString.set(calculatedVersion)
            }

            project.tasks.matching { it.name in listOf("build", "check", "assemble", "compileKotlin", "compileJava", "jar", "publishToMavenLocal") }.configureEach { task ->
                task.dependsOn(printTask)
            }
        }
    }

    private fun incrementPatch(versionStr: String): String {
        val cleanVer = versionStr.removePrefix("v").removePrefix("V")
        val parts = cleanVer.split(".")
        if (parts.size >= 3) {
            val patchDigits = parts[2].takeWhile { it.isDigit() }
            val patchNum = patchDigits.toIntOrNull()
            if (patchNum != null) {
                val nextPatch = patchNum + 1
                val suffix = parts[2].substring(patchDigits.length)
                val prefix = if (versionStr.startsWith("v") || versionStr.startsWith("V")) versionStr.first().toString() else ""
                return "$prefix${parts[0]}.${parts[1]}.$nextPatch$suffix"
            }
        }
        return versionStr
    }

    private fun findGitDir(startDir: File): File? {
        var current: File? = startDir
        while (current != null) {
            val gitFile = File(current, ".git")
            if (gitFile.exists()) {
                return if (gitFile.isDirectory) gitFile else current
            }
            current = current.parentFile
        }
        return null
    }

    private fun findLatestTagOnBranch(git: Git, headId: ObjectId?): String? {
        if (headId == null) return null

        val repo = git.repository
        val commitToTagMap = mutableMapOf<ObjectId, String>()

        RevWalk(repo).use { walk ->
            for (ref in git.tagList().call()) {
                val targetObject = walk.parseAny(ref.objectId)
                val targetCommit = walk.peel(targetObject) as? RevCommit ?: (targetObject as? RevCommit)
                if (targetCommit != null) {
                    val tagName = ref.name.removePrefix(Constants.R_TAGS)
                    commitToTagMap[targetCommit.id] = tagName
                }
            }

            if (commitToTagMap.isEmpty()) return null

            val headCommit = walk.parseCommit(headId)
            walk.markStart(headCommit)
            for (commit in walk) {
                val tag = commitToTagMap[commit.id]
                if (tag != null) {
                    return tag
                }
            }
        }

        return null
    }
}
