package io.github.version.ops.plugins.versions.util

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SyncedPropertiesTest : FunSpec({

    test("read and write a gradle file") {
        val lines = """
            # Build settings
            org.gradle.jvmargs=-Xmx2g
            org.gradle.parallel=true

            # Project version info
            my.lib.version = 1.1.0
            kotlin.code.style=official
        """.trimIndent().split("\n")

        val p = SyncedProperties(lines)
        p.get("org.gradle.jvmargs") shouldBe "-Xmx2g"
        p.get("my.lib.version") shouldBe "1.1.0"
        p.set("my.lib.version", "1.1.1")

        p.lines.find { it.contains("my.lib.version") }?.contains("1.1.1") shouldBe true
    }
})