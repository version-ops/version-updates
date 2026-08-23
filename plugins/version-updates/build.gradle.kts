plugins {
    `java-gradle-plugin`
    `maven-publish`
    kotlin("jvm") version "2.3.21"
    idea
}

dependencies {
    api("io.github.version-ops:kandy-core:0.3.0-SNAPSHOT")
    api("io.github.version-ops:semantic-version:0.2.0-SNAPSHOT")
    api("io.github.oshai:kotlin-logging:8.0.4")

    testImplementation(gradleApi())
    testImplementation("io.kotest:kotest-assertions-core:6.2.3")
    testImplementation("io.kotest:kotest-runner-junit5:6.2.3")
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
