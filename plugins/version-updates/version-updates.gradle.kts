plugins {
    `java-gradle-plugin`
    `maven-publish`
    kotlin("jvm")
    idea
    id("version-ops-functional-test")
}

dependencies {
    api(libs.vOpsKandyCore)
    api(libs.vOpsSemVer)
    api(libs.kotlinLogging)

    testImplementation(gradleApi())
    testImplementation(libs.bundles.kotest)
    testImplementation("org.jetbrains.kotlin:kotlin-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(17)
}

gradlePlugin {
    plugins.create("version-ops-updates") {
        id = "version-ops-updates"
        implementationClass = "io.github.version.ops.plugins.versions.VersionsPlugin"
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}





