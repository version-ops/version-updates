plugins {
    `java-gradle-plugin`
    `maven-publish`
    kotlin("jvm") version "2.3.21"
    idea
}

dependencies {
    implementation("org.eclipse.jgit:org.eclipse.jgit:6.9.0.202403050737-r")
    api("io.github.version-ops:kandy-core:0.3.0-SNAPSHOT")
    api("io.github.version-ops:semantic-version:0.2.0-SNAPSHOT")
    api("io.github.oshai:kotlin-logging:8.0.4")

    testImplementation(gradleApi())
    testImplementation("io.kotest:kotest-assertions-core:6.2.3")
    testImplementation("io.kotest:kotest-runner-junit5:6.2.3")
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
