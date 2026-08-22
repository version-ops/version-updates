pluginManagement {
    includeBuild("plugins/functional-test")
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "update-versions-plugin"
include(
    "plugins:version-updates",
)

fun ProjectDescriptor.applyGradleKtsBuildFileNames() {
    children.forEach { subproject ->
        subproject.buildFileName = "${subproject.name}.gradle.kts"
        subproject.applyGradleKtsBuildFileNames()
    }
}

rootProject.applyGradleKtsBuildFileNames()

