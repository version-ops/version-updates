plugins {
    `java-gradle-plugin`
    `maven-publish`
    kotlin("jvm")
    idea
}

dependencies {
    implementation(libs.jgit)
    api(libs.vOpsKandyCore)
    api(libs.vOpsSemVer)
    api(libs.kotlinLogging)

    testImplementation(gradleApi())
    testImplementation(libs.bundles.kotest)
    testImplementation("org.jetbrains.kotlin:kotlin-test")
    testImplementation("io.mockk:mockk:1.13.9")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(17)
}

gradlePlugin {
    plugins.create("version-ops-tagging") {
        id = "version-ops-tagging"
        implementationClass = "io.github.version.ops.plugins.tagging.VersionTaggingPlugin"
    }
    plugins.create("version-ops-settings-tagging") {
        id = "version-ops-settings-tagging"
        implementationClass = "io.github.version.ops.plugins.tagging.VersionTaggingPlugin"
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
