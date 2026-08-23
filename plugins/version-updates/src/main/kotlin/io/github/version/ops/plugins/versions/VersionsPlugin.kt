package io.github.version.ops.plugins.versions

import io.github.version.ops.plugins.versions.extensions.VersionsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.Delete

@Suppress("Unused")
class VersionsPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.findByType(VersionsExtension::class.java)
            ?: project.extensions.create("versionOps", VersionsExtension::class.java)

        project.tasks.register("updateDependencies", UpdateVersionsTask::class.java) { task ->
            task.group = "version-ops"
            task.description = "report and update versions contained in the toml file"
            task.updateConventions(extension)
            task.minAgeHours.convention(extension.minAgeHours)
            task.ignoreMaturationForRepos.convention(extension.ignoreMaturationForRepos)
            task.bypassMaturationForKeys.convention(extension.bypassMaturationForKeys)
            task.tomlFiles.setFrom(extension.tomlFiles)
            task.gradleProperties.set(extension.gradleProperties)
            task.cacheFile.set(extension.cacheFile)
            task.outputs.upToDateWhen { false }
        }

        project.tasks.register("cleanVersionCache", Delete::class.java) { task ->
            task.group = "version-ops"
            task.description = "Deletes the repository hit/miss cache file."
            task.delete(extension.cacheFile)
        }
    }
}
