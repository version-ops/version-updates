package io.github.version.ops.plugins.tagging.extensions

import org.gradle.api.provider.Property

abstract class VersionTaggingExtension {
    /**
     * Default base version when no Git tags are found on the current branch.
     * Defaults to "0.0.0".
     */
    abstract val defaultVersion: Property<String>

    /**
     * Enforces strict SemVer formatting (e.g. stripping leading 'v' or 'V' from Git tag names).
     * Defaults to true.
     */
    abstract val strictSemVer: Property<Boolean>

    /**
     * Enables printing ">> Version: <calculatedVersion>" lifecycle log to console.
     * Defaults to true.
     */
    abstract val logVersion: Property<Boolean>

    /**
     * The SemVer segment to increment when uncommitted changes or post-tag commits are present.
     * Options: "patch", "minor", "major". Defaults to "patch".
     */
    abstract val bumpLevel: Property<String>

    /**
     * Gradle property name used to trigger a release (e.g. -Pvops.release or -Pvops.release=minor).
     * Defaults to "vops.release".
     */
    abstract val releaseProperty: Property<String>

    /**
     * Whether a clean working tree (no uncommitted files) is required when performing a release.
     * Defaults to true.
     */
    abstract val requireCleanWorkingTree: Property<Boolean>

    /**
     * Whether to create a local Git tag on release.
     * Defaults to true.
     */
    abstract val createGitTag: Property<Boolean>

    /**
     * Whether to push the created Git tag to remote on release.
     * Defaults to false.
     */
    abstract val pushGitTag: Property<Boolean>

    /**
     * Git remote name to push release tags to.
     * Defaults to "origin".
     */
    abstract val gitRemote: Property<String>

    /** DSL Helper: Enables or disables local Git tag creation on release. */
    fun createTag(enabled: Boolean = true) {
        createGitTag.set(enabled)
    }

    /** DSL Helper: Enables or disables pushing release Git tag to remote. */
    fun pushTag(enabled: Boolean = true, remote: String = "origin") {
        pushGitTag.set(enabled)
        createGitTag.set(enabled)
        gitRemote.set(remote)
    }

    init {
        defaultVersion.convention("0.0.0")
        strictSemVer.convention(true)
        logVersion.convention(true)
        bumpLevel.convention("patch")
        releaseProperty.convention("vops.release")
        requireCleanWorkingTree.convention(true)
        createGitTag.convention(true)
        pushGitTag.convention(false)
        gitRemote.convention("origin")
    }
}
