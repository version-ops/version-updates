package io.github.version.ops.plugins.versions.extensions

import javax.inject.Inject
import org.gradle.api.Named
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property

abstract class GitHubExtension @Inject constructor(
    private val name: String
) : Named, Group {
    override fun getName(): String = name

    abstract override val updateMajor: Property<Boolean>
    abstract override val updateMinor: Property<Boolean>
    abstract override val updatePatch: Property<Boolean>
    abstract override val updatePrerelease: Property<Boolean>
    abstract override val doNotUpdate: ListProperty<String>

    abstract val gitHubUrl: Property<String>

    init {
        setGroupConventions()
        gitHubUrl.convention("https://github.com/$name")
    }

}
