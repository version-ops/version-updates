pluginManagement {
    includeBuild("plugins/conventions")
    includeBuild("plugins/version-tagging")
    includeBuild("plugins/version-updates")
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("version-ops-settings-conventions")
    id("version-ops-tagging")
}

rootProject.name = "update-versions-plugin"

conventions {
    applyKtsBuildFileNames.set(true)
}

versionOps {
    defaultVersion.set("0.0.0")
    stripVPrefix.set(true)
    logVersion.set(true)
}
