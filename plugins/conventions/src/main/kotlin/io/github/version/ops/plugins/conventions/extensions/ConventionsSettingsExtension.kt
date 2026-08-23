package io.github.version.ops.plugins.conventions.extensions

import org.gradle.api.provider.Property

abstract class ConventionsSettingsExtension {
    /**
     * Enables automatically setting subproject `buildFileName` to `${subproject.name}.gradle.kts`.
     * Defaults to true.
     */
    abstract val applyKtsBuildFileNames: Property<Boolean>

    init {
        applyKtsBuildFileNames.convention(true)
    }
}
