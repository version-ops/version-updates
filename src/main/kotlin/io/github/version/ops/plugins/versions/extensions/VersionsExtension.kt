package io.github.version.ops.plugins.versions.extensions

import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property

abstract class VersionsExtension @Inject constructor(
    layout: ProjectLayout,
    objects: ObjectFactory
) : Group {
    abstract override val updateMajor: Property<Boolean>
    abstract override val updateMinor: Property<Boolean>
    abstract override val updatePatch: Property<Boolean>
    abstract override val updatePrerelease: Property<Boolean>
    abstract override val doNotUpdate: ListProperty<String>

    /** Minimum age in hours for a release on public repositories before it can be applied. Defaults to 24 hours. */
    abstract val minAgeHours: Property<Int>

    /** List of repository URLs or domain substrings that bypass maturation rules. `file:` repositories are always bypassed. */
    abstract val ignoreMaturationForRepos: ListProperty<String>

    /** List of version catalog keys (e.g. "jgit", "kotest") that bypass maturation rules for immediate upgrades. */
    abstract val bypassMaturationForKeys: ListProperty<String>

    /** The Gradle version catalog TOML file(s) to read and update. Defaults to just gradle/libs.versions.toml. */
    abstract val tomlFiles: ConfigurableFileCollection
    abstract val gradleProperties: RegularFileProperty
    abstract val gitProperties: RegularFileProperty
    abstract val cacheFile: RegularFileProperty

    /** Configured version update groups. */
    val github: NamedDomainObjectContainer<GitHubExtension> = objects.domainObjectContainer(GitHubExtension::class.java)

    /** Configures the version update [groups]. */
    fun groups(action: Action<NamedDomainObjectContainer<GitHubExtension>>) {
        action.execute(github)
    }

    init {
        setGroupConventions()

        minAgeHours.convention(24)
        ignoreMaturationForRepos.convention(emptyList())
        bypassMaturationForKeys.convention(emptyList())
        tomlFiles.from(layout.projectDirectory.file("gradle/libs.versions.toml"))
        gradleProperties.convention(layout.projectDirectory.file("gradle.properties"))
        cacheFile.convention(layout.projectDirectory.file(".gradle/version-ops/repo-cache.yml"))
    }
}