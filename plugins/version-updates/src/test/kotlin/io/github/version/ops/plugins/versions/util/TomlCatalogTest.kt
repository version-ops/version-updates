package io.github.version.ops.plugins.versions.util

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class TomlCatalogTest : FunSpec({

    test("can parse toml catalog versions and libraries") {
        val sampleToml = """
            [versions]
            kotlin = "2.0.0"
            slf4j = "1.7.35"
            
            [libraries]
            slf4j-simple = { module = "org.slf4j:slf4j-simple", version.ref = "slf4j" }
            kotlin-stdlib = { module = "org.jetbrains.kotlin:kotlin-stdlib", version.ref = "kotlin" }
        """.trimIndent().lines()

        val catalog = TomlCatalog.parse(sampleToml)

        catalog.versionEntries.size shouldBe 2
        val slf4jEntry = catalog.versionEntries["slf4j"]
        slf4jEntry shouldNotBe null
        slf4jEntry?.currentVersion shouldBe "1.7.35"

        val kotlinEntry = catalog.versionEntries["kotlin"]
        kotlinEntry shouldNotBe null
        kotlinEntry?.currentVersion shouldBe "2.0.0"

        catalog.coordinatesByVersionKey.size shouldBe 2
        catalog.coordinatesByVersionKey["slf4j"] shouldBe Coordinate("org.slf4j", "slf4j-simple")
        catalog.coordinatesByVersionKey["kotlin"] shouldBe Coordinate("org.jetbrains.kotlin", "kotlin-stdlib")
    }

    test("replaceQuotedValue updates version accurately") {
        val line = "slf4j = \"1.7.35\""
        val updated = TomlCatalog.replaceQuotedValue(line, "1.7.35", "2.0.18")
        updated shouldBe "slf4j = \"2.0.18\""
    }
})
