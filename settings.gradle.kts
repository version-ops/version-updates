pluginManagement {
    includeBuild("plugins/conventions")
    includeBuild("plugins/version-tagging")
    repositories {
        maven { url = uri("/Users/kurtg/work/m2/repository") }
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

include(
    "plugins:version-updates",
)

conventions {
    applyKtsBuildFileNames.set(true)
}

versionOps {
    defaultVersion.set("0.0.0")
    stripVPrefix.set(true)
    logVersion.set(true)
}
