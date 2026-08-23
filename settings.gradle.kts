pluginManagement {
    includeBuild("plugins/conventions") { name = "included-conventions" }
    includeBuild("plugins/version-tagging") { name = "included-version-tagging" }
    includeBuild("plugins/version-updates") { name = "included-version-updates" }
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("version-ops-conventions")
    id("version-ops-tagging")
}

rootProject.name = "version-plugins"

include("conventions", "version-tagging", "version-updates")

project(":conventions").projectDir = file("plugins/conventions")
project(":version-tagging").projectDir = file("plugins/version-tagging")
project(":version-updates").projectDir = file("plugins/version-updates")

conventions {
    applyKtsBuildFileNames.set(true)
}

versionOpsTagging {
    defaultVersion.set("0.0.0")
    strictSemVer.set(true)
    logVersion.set(true)
}
