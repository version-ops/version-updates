plugins {
    `java-gradle-plugin`
    `maven-publish`
    kotlin("jvm") version "2.3.21"
    idea
}

dependencies {
    testImplementation("io.kotest:kotest-assertions-core:6.2.3")
    testImplementation("io.kotest:kotest-runner-junit5:6.2.3")
    testImplementation("org.jetbrains.kotlin:kotlin-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(17)
}

gradlePlugin {
    plugins.create("version-ops-conventions") {
        id = "version-ops-conventions"
        implementationClass = "io.github.version.ops.plugins.conventions.ConventionsPlugin"
    }
    plugins.create("version-ops-project-conventions") {
        id = "version-ops-project-conventions"
        implementationClass = "io.github.version.ops.plugins.conventions.ConventionProjectPlugin"
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
