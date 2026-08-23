package io.github.version.ops.plugins.conventions

import io.github.version.ops.plugins.conventions.extensions.ConventionsSettingsExtension
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings
import org.gradle.api.initialization.ProjectDescriptor

@Suppress("Unused")
class ConventionsPlugin : Plugin<Settings> {
    override fun apply(settings: Settings) {
        val extension = settings.extensions.findByType(ConventionsSettingsExtension::class.java)
            ?: settings.extensions.create("conventions", ConventionsSettingsExtension::class.java)

        settings.gradle.settingsEvaluated {
            if (extension.applyKtsBuildFileNames.get()) {
                applyBuildFileNames(settings.rootProject)
            }
        }

        settings.gradle.allprojects { project ->
            project.pluginManager.apply(ConventionProjectPlugin::class.java)
        }
    }

    private fun applyBuildFileNames(projectDescriptor: ProjectDescriptor) {
        projectDescriptor.children.forEach { subproject ->
            val ktsName = "${subproject.name}.gradle.kts"
            val groovyName = "${subproject.name}.gradle"

            val ktsFile = subproject.projectDir.resolve(ktsName)
            val groovyFile = subproject.projectDir.resolve(groovyName)
            val defaultKtsFile = subproject.projectDir.resolve("build.gradle.kts")
            val defaultGroovyFile = subproject.projectDir.resolve("build.gradle")

            when {
                ktsFile.exists() -> subproject.buildFileName = ktsName
                groovyFile.exists() -> subproject.buildFileName = groovyName
                defaultKtsFile.exists() -> subproject.buildFileName = "build.gradle.kts"
                defaultGroovyFile.exists() -> subproject.buildFileName = "build.gradle"
                subproject.children.isNotEmpty() -> { /* Parent container folder like :plugins */ }
                else -> {
                    System.err.println(
                        "WARNING: Neither '$ktsName', '$groovyName', 'build.gradle.kts', nor 'build.gradle' found in subproject '${subproject.name}' (${subproject.projectDir})"
                    )
                }
            }

            applyBuildFileNames(subproject)
        }
    }
}
