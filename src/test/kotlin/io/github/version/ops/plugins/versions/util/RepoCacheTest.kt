package io.github.version.ops.plugins.versions.util

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.gradle.api.logging.Logging
import java.io.File
import java.nio.file.Files

class RepoCacheTest : FunSpec({
    val logger = Logging.getLogger(RepoCacheTest::class.java)

    test("records hits, misses, and unmapped keys, then saves to YAML") {
        val tempDir = Files.createTempDirectory("repo-cache-test").toFile()
        try {
            val cacheFile = File(tempDir, "repo-cache.yml")
            val repos = listOf("https://repo.maven.apache.org/maven2", "file:/Users/kurtg/work/m2/repository")

            val cache = RepoCache(cacheFile, repos, logger)
            cache.recordHit("io.github.version-ops:kandy-core", "file:/Users/kurtg/work/m2/repository")
            cache.recordMiss("com.example:unlisted-lib")
            cache.recordUnmappedKey("unusedVersionKey")
            cache.save()

            cacheFile.exists() shouldBe true

            // Read back with a new RepoCache instance
            val newCache = RepoCache(cacheFile, repos, logger)
            newCache.hits["io.github.version-ops:kandy-core"] shouldBe "file:/Users/kurtg/work/m2/repository"
            newCache.misses.contains("com.example:unlisted-lib") shouldBe true
            newCache.unmappedVersionKeys.contains("unusedVersionKey") shouldBe true
        } finally {
            tempDir.deleteRecursively()
        }
    }

    test("invalidates cache when configured repos change") {
        val tempDir = Files.createTempDirectory("repo-cache-invalidation-test").toFile()
        try {
            val cacheFile = File(tempDir, "repo-cache.yml")
            val initialRepos = listOf("https://repo.maven.apache.org/maven2")

            val cache = RepoCache(cacheFile, initialRepos, logger)
            cache.recordHit("io.github.version-ops:kandy-core", "https://repo.maven.apache.org/maven2")
            cache.recordMiss("com.example:unlisted-lib")
            cache.save()

            // Pass a NEW list of repos (e.g. added repo)
            val updatedRepos = listOf("https://repo.maven.apache.org/maven2", "file:/Users/kurtg/work/m2/repository")
            val newCache = RepoCache(cacheFile, updatedRepos, logger)

            // Cache should be invalidated and empty
            newCache.hits.isEmpty() shouldBe true
            newCache.misses.isEmpty() shouldBe true
        } finally {
            tempDir.deleteRecursively()
        }
    }
})
