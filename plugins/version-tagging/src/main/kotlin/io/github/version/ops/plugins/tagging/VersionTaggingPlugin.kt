package io.github.version.ops.plugins.tagging

import io.github.version.ops.plugins.tagging.extensions.VersionTaggingExtension
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.Constants
import org.eclipse.jgit.lib.ObjectId
import org.eclipse.jgit.revwalk.RevCommit
import org.eclipse.jgit.revwalk.RevWalk
import org.eclipse.jgit.transport.RefSpec
import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.initialization.Settings
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.plugins.PluginAware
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

@UntrackedTask(because = "Creates and optionally pushes git tags on release execution")
abstract class CreateReleaseTagTask : DefaultTask() {
    @get:Input
    abstract val versionString: Property<String>

    @get:Input
    abstract val strictSemVer: Property<Boolean>

    @get:Input
    abstract val createGitTag: Property<Boolean>

    @get:Input
    abstract val pushGitTag: Property<Boolean>

    @get:Input
    abstract val gitRemote: Property<String>

    @TaskAction
    fun createTag() {
        if (!createGitTag.get()) {
            logger.debug(">> Git tag creation is disabled.")
            return
        }

        val ver = versionString.get()
        val tagName = if (strictSemVer.get()) ver else if (ver.startsWith("v") || ver.startsWith("V")) ver else "v$ver"
        val gitDir = findGitDir(project.rootDir) ?: throw IllegalStateException("No .git repository found.")

        Git.open(gitDir).use { git ->
            val existingTag = git.tagList().call().find { it.name.endsWith("/$tagName") }
            if (existingTag != null) {
                logger.lifecycle(">> Git tag '$tagName' already exists.")
            } else {
                git.tag().setName(tagName).setMessage("Release $tagName").call()
                logger.lifecycle(">> Created Git tag '$tagName'")
            }

            if (pushGitTag.get()) {
                try {
                    val remote = gitRemote.get()
                    val refSpec = RefSpec("refs/tags/$tagName:refs/tags/$tagName")
                    git.push().setRemote(remote).setRefSpecs(refSpec).call()
                    logger.lifecycle(">> Pushed Git tag '$tagName' to remote '$remote'")
                } catch (e: Exception) {
                    logger.warn(">> Could not push Git tag '$tagName' to remote '${gitRemote.get()}': ${e.message}")
                }
            }
        }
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
            ?: settings.extensions.create("versionOpsTagging", VersionTaggingExtension::class.java)

        settings.gradle.settingsEvaluated {
            val rootDir = settings.rootDir
            val logger = org.gradle.api.logging.Logging.getLogger(VersionTaggingPlugin::class.java)

            val defaultVer = extension.defaultVersion.get()
            val stripV = extension.strictSemVer.get()
            val logVer = extension.logVersion.get()
            val bump = extension.bumpLevel.get()
            val propName = extension.releaseProperty.get()
            val cleanRequired = extension.requireCleanWorkingTree.get()

            val releasePropValue = getReleaseProperty(settings, propName)
            val isRelease = releasePropValue != null
            val effectiveBump = parseBumpLevel(releasePropValue, bump)

            val calculatedVersion = calculateVersion(rootDir, defaultVer, stripV, effectiveBump, isRelease, cleanRequired, logger)

            settings.gradle.allprojects { project ->
                project.version = calculatedVersion
                if (logVer && project == project.rootProject) {
                    registerVersionLogging(project, calculatedVersion)
                }
                if (isRelease && project == project.rootProject) {
                    registerTagTask(project, calculatedVersion, extension)
                }
            }
        }
    }

    private fun applyProject(project: Project) {
        val extension = project.extensions.findByType(VersionTaggingExtension::class.java)
            ?: project.extensions.create("versionOpsTagging", VersionTaggingExtension::class.java)

        project.afterEvaluate {
            val defaultVer = extension.defaultVersion.get()
            val stripV = extension.strictSemVer.get()
            val logVer = extension.logVersion.get()
            val bump = extension.bumpLevel.get()
            val propName = extension.releaseProperty.get()
            val cleanRequired = extension.requireCleanWorkingTree.get()

            val releasePropValue = getReleaseProperty(project, propName)
            val isRelease = releasePropValue != null
            val effectiveBump = parseBumpLevel(releasePropValue, bump)

            val calculatedVersion = calculateVersion(project.rootDir, defaultVer, stripV, effectiveBump, isRelease, cleanRequired, project.logger)
            project.version = calculatedVersion
            if (logVer && project == project.rootProject) {
                registerVersionLogging(project, calculatedVersion)
            }
            if (isRelease && project == project.rootProject) {
                registerTagTask(project, calculatedVersion, extension)
            }
        }
    }

    private fun getReleaseProperty(target: PluginAware, propName: String): String? {
        val providers = when (target) {
            is Settings -> target.providers
            is Project -> target.providers
            else -> null
        }
        val prop = providers?.gradleProperty(propName)?.orNull
            ?: providers?.systemProperty(propName)?.orNull
            ?: (target as? ExtensionAware)?.extensions?.extraProperties?.let { if (it.has(propName)) it.get(propName)?.toString() else null }
        if (prop != null) return prop
        return if (providers?.gradleProperty(propName)?.isPresent == true || providers?.systemProperty(propName)?.isPresent == true) "true" else null
    }

    private fun parseBumpLevel(propValue: String?, defaultBump: String): String {
        if (propValue.isNullOrBlank() || propValue == "true") return defaultBump
        return when (propValue.lowercase()) {
            "major" -> "major"
            "minor" -> "minor"
            "patch" -> "patch"
            else -> defaultBump
        }
    }

    private fun calculateVersion(
        rootDir: File,
        defaultVer: String,
        stripV: Boolean,
        bump: String,
        isRelease: Boolean,
        cleanRequired: Boolean,
        logger: org.gradle.api.logging.Logger
    ): String {
        val gitDir = findGitDir(rootDir) ?: run {
            logger.info("VersionTaggingPlugin: No .git directory found starting from $rootDir")
            return if (isRelease) incrementVersion(defaultVer, bump) else "${incrementVersion(defaultVer, bump)}-SNAPSHOT"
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

                if (isRelease && cleanRequired && !isClean) {
                    throw IllegalStateException("Cannot perform release versioning: working tree has uncommitted changes.")
                }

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

                if (isRelease) {
                    incrementVersion(baseVersion, bump)
                } else {
                    if (isClean) {
                        baseVersion
                    } else {
                        "${incrementVersion(baseVersion, bump)}-SNAPSHOT"
                    }
                }
            }
        } catch (e: IllegalStateException) {
            throw e
        } catch (e: Exception) {
            logger.warn("VersionTaggingPlugin: Could not determine version from Git: ${e.message}")
            if (isRelease) incrementVersion(defaultVer, bump) else "${defaultVer}-SNAPSHOT"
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

            project.tasks.matching { it.name in listOf("build", "check", "assemble", "compileKotlin", "compileJava", "jar", "publishToMavenLocal", "publish") }.configureEach { task ->
                task.dependsOn(printTask)
            }
        }
    }

    private fun registerTagTask(project: Project, calculatedVersion: String, extension: VersionTaggingExtension) {
        if (project.tasks.findByName("createReleaseTag") == null) {
            val tagTask = project.tasks.register("createReleaseTag", CreateReleaseTagTask::class.java) { task ->
                task.group = "version-ops"
                task.description = "Creates and optionally pushes a Git tag for the calculated release version ($calculatedVersion)."
                task.versionString.set(calculatedVersion)
                task.strictSemVer.set(extension.strictSemVer)
                task.createGitTag.set(extension.createGitTag)
                task.pushGitTag.set(extension.pushGitTag)
                task.gitRemote.set(extension.gitRemote)
            }

            project.tasks.matching { it.name in listOf("publishToMavenLocal", "publish") }.configureEach { task ->
                task.finalizedBy(tagTask)
            }
        }
    }

    private fun incrementVersion(versionStr: String, bumpLevel: String): String {
        val cleanVer = versionStr.removePrefix("v").removePrefix("V")
        val parts = cleanVer.split(".")
        val prefix = if (versionStr.startsWith("v") || versionStr.startsWith("V")) versionStr.first().toString() else ""

        val major = parts.getOrNull(0)?.takeWhile { it.isDigit() }?.toIntOrNull() ?: 0
        val minor = parts.getOrNull(1)?.takeWhile { it.isDigit() }?.toIntOrNull() ?: 0
        val patchDigits = parts.getOrNull(2)?.takeWhile { it.isDigit() } ?: "0"
        val patchNum = patchDigits.toIntOrNull() ?: 0
        val suffix = if (parts.size >= 3) parts[2].substring(patchDigits.length) else ""

        return when (bumpLevel.lowercase()) {
            "major" -> "$prefix${major + 1}.0.0$suffix"
            "minor" -> "$prefix$major.${minor + 1}.0$suffix"
            else -> "$prefix$major.$minor.${patchNum + 1}$suffix"
        }
    }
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
