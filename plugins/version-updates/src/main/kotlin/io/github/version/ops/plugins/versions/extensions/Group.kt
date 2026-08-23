package io.github.version.ops.plugins.versions.extensions

import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property

interface Group {
    val updateMajor: Property<Boolean>
    val updateMinor: Property<Boolean>
    val updatePatch: Property<Boolean>
    val updatePrerelease: Property<Boolean>
    val doNotUpdate: ListProperty<String>

    fun setGroupConventions() {
        updateMajor.convention(false)
        updateMinor.convention(true)
        updatePatch.convention(true)
        updatePrerelease.convention(false)
        doNotUpdate.convention(emptyList())
    }

    fun updateConventions(that: Group) {
        updateMajor.set(that.updateMajor)
        updateMinor.set(that.updateMinor)
        updatePatch.set(that.updatePatch)
        updatePrerelease.set(that.updatePrerelease)
        doNotUpdate.set(that.doNotUpdate)
    }
}