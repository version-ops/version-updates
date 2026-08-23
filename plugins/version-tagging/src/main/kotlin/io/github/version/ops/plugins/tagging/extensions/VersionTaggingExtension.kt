package io.github.version.ops.plugins.tagging.extensions

import org.gradle.api.provider.Property

abstract class VersionTaggingExtension {
    /**
     * Default base version when no Git tags are found on the current branch.
     * Defaults to "0.0.0".
     */
    abstract val defaultVersion: Property<String>

    /**
     * Strips leading 'v' or 'V' from Git tag names for strict SemVer compatibility.
     * Defaults to true.
     */
    abstract val stripVPrefix: Property<Boolean>

    /**
     * Enables printing ">> Version: <calculatedVersion>" lifecycle log to console.
     * Defaults to true.
     */
    abstract val logVersion: Property<Boolean>

    init {
        defaultVersion.convention("0.0.0")
        stripVPrefix.convention(true)
        logVersion.convention(true)
    }
}
