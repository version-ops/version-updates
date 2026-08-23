plugins {
    `java-gradle-plugin`
    `maven-publish`
    kotlin("jvm") version libs.versions.kotlin.get()
    idea
}

dependencies {
    testImplementation(libs.bundles.kotest)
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
    plugins.create("version-ops-settings-conventions") {
        id = "version-ops-settings-conventions"
        implementationClass = "io.github.version.ops.plugins.conventions.ConventionsSettingsPlugin"
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
