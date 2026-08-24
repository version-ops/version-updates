pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("version-ops-conventions") version "0.1.0-SNAPSHOT"
    id("version-ops-tagging") version "0.0.1-SNAPSHOT"
}

dependencyResolutionManagement {
    repositories {
        mavenLocal()
        mavenCentral()
    }
}

rootProject.name = "version-updates"
